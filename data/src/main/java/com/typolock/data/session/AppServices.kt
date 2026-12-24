package com.typolock.data.session

import com.typolock.database.TypoLockDatabase
import io.github.jan-tennert.supabase.SupabaseClient
import com.typolock.domain.repository.FocusRepository
import com.typolock.domain.repository.HabitRepository
import com.typolock.domain.repository.NoteRepository
import com.typolock.domain.repository.ProfileRepository
import com.typolock.domain.repository.PlannerRepository
import com.typolock.domain.repository.SettingsRepository

/**
 * Services feature Activities need from the Application — an interface
 * so :feature modules never depend on :app. TypoLockApplication
 * implements it; feature code casts `application` to this interface.
 */
interface AppServices {
    val sessionManager: SessionManager
    val settingsRepository: SettingsRepository
    val focusRepository: FocusRepository
    val plannerRepository: PlannerRepository
    val noteRepository: NoteRepository
    val profileRepository: ProfileRepository
    val habitRepository: HabitRepository
    val database: TypoLockDatabase
    /** Phase 14 cloud foundation; null until SUPABASE_URL/KEY configured. */
    val supabaseClient: SupabaseClient?
}
