package com.typolock.app

import android.app.Application
import android.util.Log
import androidx.room.Room
import com.typolock.data.datastore.SettingsRepositoryImpl
import com.typolock.data.focus.FocusRepositoryImpl
import com.typolock.data.habit.HabitRepositoryImpl
import com.typolock.data.notes.NoteRepositoryImpl
import com.typolock.data.cloud.SupabaseClientProvider
import com.typolock.data.profile.ProfileRepositoryImpl
import com.typolock.data.widget.WidgetRefreshScheduler
import com.typolock.data.planner.PlannerRepositoryImpl
import com.typolock.data.seed.DatabaseSeeder
import com.typolock.database.ALL_MIGRATIONS
import com.typolock.database.TypoLockDatabase
import com.typolock.domain.repository.FocusRepository
import com.typolock.domain.repository.HabitRepository
import com.typolock.domain.repository.NoteRepository
import com.typolock.domain.repository.ProfileRepository
import com.typolock.domain.repository.PlannerRepository
import com.typolock.domain.repository.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Phase 3: owns the Room database and runs the first-run seed.
 * Phase 4 replaces manual construction with Hilt modules — the database
 * instance and seed behaviour stay the same.
 */
class TypoLockApplication : Application(), com.typolock.data.session.AppServices {

    override val database: TypoLockDatabase by lazy {
        Room.databaseBuilder(this, TypoLockDatabase::class.java, TypoLockDatabase.DATABASE_NAME)
            .addMigrations(*ALL_MIGRATIONS)
            .build()
    }

    override val settingsRepository: SettingsRepository by lazy {
        SettingsRepositoryImpl(this)
    }

    override val focusRepository: FocusRepository by lazy {
        FocusRepositoryImpl(database, this)
    }

    override val plannerRepository: PlannerRepository by lazy {
        PlannerRepositoryImpl(this, database)
    }

    override val noteRepository: NoteRepository by lazy {
        NoteRepositoryImpl(database)
    }

    override val profileRepository: ProfileRepository by lazy {
        ProfileRepositoryImpl(this, database, settingsRepository)
    }

    override val habitRepository: HabitRepository by lazy {
        HabitRepositoryImpl(this, database)
    }

    val sessionStore: com.typolock.platform.SessionStore by lazy {
        com.typolock.platform.SessionStore(this)
    }

    /** Phase 14: Supabase client or null when unconfigured (offline). */
    override val supabaseClient: io.github.jan.supabase.SupabaseClient? by lazy {
        SupabaseClientProvider.client(BuildConfig.SUPABASE_URL, BuildConfig.SUPABASE_ANON_KEY)
    }

    override val sessionManager: com.typolock.data.session.SessionManager by lazy {
        com.typolock.data.session.SessionManager(this, database, sessionStore)
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        scope.launch {
            // A background seed failure must not kill the process before the
            // launcher activity gets a chance to render. Keep the other
            // optional startup tasks isolated in the same way.
            runCatching {
                DatabaseSeeder(database.modeDao(), database.allowlistDao()).seedIfNeeded()
            }.onFailure { Log.e(TAG, "Could not seed the local database", it) }
            // Phase 8: (re)schedule future Auto-Block alarms on every start.
            runCatching { plannerRepository.rescheduleAutoBlocks() }
                .onFailure { Log.w(TAG, "Could not reschedule Auto-Block alarms", it) }
            // Phase 11: keep home-screen widgets fresh (15-min periodic refresh).
            runCatching { WidgetRefreshScheduler.enqueue(this@TypoLockApplication) }
                .onFailure { Log.w(TAG, "Could not schedule widget refresh", it) }
        }
    }

    private companion object {
        const val TAG = "TypoLockApp"
    }
}
