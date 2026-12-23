package com.typolock.data.focus

import android.content.Context
import androidx.room.withTransaction
import com.typolock.database.TypoLockDatabase
import com.typolock.database.entity.AllowlistItem
import com.typolock.database.entity.BlockRule
import com.typolock.database.entity.Mode
import com.typolock.domain.model.AppEntry
import com.typolock.domain.model.FocusMode
import com.typolock.domain.repository.FocusRepository
import com.typolock.platform.InstalledApps
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID

/** Room-backed [FocusRepository]. Modes map to entities; apps to package rows. */
class FocusRepositoryImpl(
    private val database: TypoLockDatabase,
    private val context: Context,
) : FocusRepository {

    override fun observeModes(): Flow<List<FocusMode>> =
        database.modeDao().observeAll().map { modes -> modes.map { it.toDomain() } }

    override suspend fun getMode(id: String): FocusMode? =
        database.modeDao().getById(id)?.toDomain()

    override suspend fun createMode(mode: FocusMode): FocusMode {
        val withId = if (mode.id.isBlank()) mode.copy(id = "custom-${UUID.randomUUID()}", isBuiltIn = false) else mode
        database.modeDao().upsert(withId.toEntity())
        return withId
    }

    override suspend fun updateMode(mode: FocusMode) {
        database.modeDao().upsert(mode.toEntity())
    }

    override suspend fun deleteMode(id: String): Boolean {
        val existing = database.modeDao().getById(id) ?: return false
        if (existing.isBuiltIn) return false
        database.withTransaction {
            database.blockRuleDao().deleteAllForMode(id)
            database.allowlistDao().deleteAllForMode(id)
            database.modeDao().deleteById(id)
        }
        return true
    }

    override fun observeAllowlist(modeId: String): Flow<List<AppEntry>> =
        database.allowlistDao().observeForMode(modeId).map { items ->
            items.map { AppEntry(it.packageName, it.label) }
        }

    override suspend fun setAllowlist(modeId: String, entries: List<AppEntry>) {
        require(entries.size <= FocusRepository.MAX_ALLOWLIST) {
            "Suitcase holds at most $FocusRepository.MAX_ALLOWLIST apps"
        }
        database.withTransaction {
            database.allowlistDao().deleteAllForMode(modeId)
            database.allowlistDao().insertAll(
                entries.map { AllowlistItem(packageName = it.packageName, label = it.label, modeId = modeId) },
            )
        }
    }

    override fun observeBlocklist(modeId: String): Flow<List<AppEntry>> =
        database.blockRuleDao().observeForMode(modeId).map { rules ->
            rules.map { AppEntry(it.packageName, it.label) }
        }

    override suspend fun setBlocklist(modeId: String, entries: List<AppEntry>) {
        database.withTransaction {
            database.blockRuleDao().deleteAllForMode(modeId)
            database.blockRuleDao().insertAll(
                entries.map { BlockRule(packageName = it.packageName, label = it.label, modeId = modeId) },
            )
        }
    }

    override suspend fun getInstalledApps(): List<AppEntry> = withContext(Dispatchers.IO) {
        InstalledApps.load(context).map { AppEntry(it.packageName, it.label) }
    }

    private fun Mode.toDomain(): FocusMode = FocusMode(
        id = id, name = name, iconKey = iconKey,
        defaultDurationMin = defaultDurationMin, strictDefault = strictDefault,
        frictionType = frictionType, isBuiltIn = isBuiltIn, createdAt = createdAt,
    )

    private fun FocusMode.toEntity(): Mode = Mode(
        id = id, name = name, iconKey = iconKey,
        defaultDurationMin = defaultDurationMin, strictDefault = strictDefault,
        frictionType = frictionType, isBuiltIn = isBuiltIn, createdAt = createdAt,
    )
}
