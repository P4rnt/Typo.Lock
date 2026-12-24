package com.typolock.feature.profile

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.typolock.data.profile.BackupExporter
import com.typolock.domain.export.ImportResult
import com.typolock.domain.model.AppLanguage
import com.typolock.domain.model.FrictionType
import com.typolock.domain.model.Settings
import com.typolock.domain.model.SoundPack
import com.typolock.domain.model.ThemeMode
import com.typolock.domain.model.WidgetStyle
import com.typolock.domain.repository.ProfileRepository
import com.typolock.domain.repository.SettingsRepository
import com.typolock.platform.PermissionChecker
import com.typolock.platform.PermissionStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * S16 Settings state (Phase 10). Every row writes through
 * [SettingsRepository.update]; export/delete go through
 * [ProfileRepository].
 */
class SettingsViewModel(
    context: Context,
    private val settingsRepository: SettingsRepository,
    private val profileRepository: ProfileRepository,
) : ViewModel() {

    private val appContext: Context = context.applicationContext

    val settings: StateFlow<Settings> = settingsRepository.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = Settings(),
    )

    var permissions by mutableStateOf(
        PermissionStatus(
            usageAccess = false,
            accessibility = false,
            notifications = false,
            exactAlarms = false,
        ),
    )
        private set

    fun refreshPermissions() {
        permissions = PermissionChecker.checkAll(appContext)
    }

    fun setStrict(enabled: Boolean) = update { it.copy(strictDefault = enabled) }

    fun setFrictionType(type: FrictionType) = update { it.copy(frictionType = type) }

    fun setParachutesPerMonth(count: Int) =
        update { it.copy(parachutesPerMonth = count.coerceIn(1, 5)) }

    fun setThemeMode(mode: ThemeMode) = update { it.copy(themeMode = mode) }

    fun setWidgetStyle(style: WidgetStyle) = update { it.copy(widgetStyle = style) }

    fun setLanguage(language: AppLanguage) = update { it.copy(language = language) }

    /** Phase 14: restore a JSON backup — REPLACES all current data.
     *  Caller (Settings UI) must confirm destructive replace first. */
    suspend fun importBackup(jsonText: String): ImportResult =
        profileRepository.importJson(jsonText)

    fun setHaptics(enabled: Boolean) = update { it.copy(hapticsEnabled = enabled) }

    fun setSoundEnabled(enabled: Boolean) = update { it.copy(soundEnabled = enabled) }

    fun setSoundPack(pack: SoundPack) = update { it.copy(soundPack = pack) }

    private fun update(transform: (Settings) -> Settings) {
        viewModelScope.launch { settingsRepository.update(transform) }
    }

    /** Writes the full JSON backup to cache exports/ and returns the file. */
    suspend fun exportBackupFile(): File {
        val json = profileRepository.exportJson()
        return withContext(Dispatchers.IO) {
            BackupExporter.writeBackup(appContext, json)
        }
    }

    fun deleteEverything(onDone: () -> Unit) {
        viewModelScope.launch {
            profileRepository.deleteEverything()
            onDone()
        }
    }

    class Factory(
        private val context: Context,
        private val settingsRepository: SettingsRepository,
        private val profileRepository: ProfileRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(SettingsViewModel::class.java))
            return SettingsViewModel(context, settingsRepository, profileRepository) as T
        }
    }
}
