package com.typolock.data.datastore

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.typolock.domain.model.AppLanguage
import com.typolock.domain.model.FrictionType
import com.typolock.domain.model.Settings
import com.typolock.domain.model.SoundPack
import com.typolock.domain.model.ThemeMode
import com.typolock.domain.model.WidgetStyle
import com.typolock.domain.repository.SettingsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "typolock_settings",
)

/** DataStore (Preferences) implementation of [SettingsRepository]. */
class SettingsRepositoryImpl(
    private val dataStore: DataStore<Preferences>,
) : SettingsRepository {

    constructor(context: Context) : this(context.applicationContext.settingsDataStore)

    override val settings: Flow<Settings> = dataStore.data
        .catch { exception ->
            if (exception is CancellationException) throw exception
            // A damaged preferences file must not prevent the app from opening.
            // Defaults are used for this session; the next explicit settings
            // write creates a fresh preferences file.
            Log.w(TAG, "Could not read settings; using safe defaults", exception)
            emit(emptyPreferences())
        }
        .map { prefs -> decode(prefs) }

    override suspend fun update(transform: (Settings) -> Settings) {
        dataStore.edit { prefs ->
            val current = decode(prefs)
            encode(prefs, transform(current))
        }
    }

    override suspend fun resetAll() {
        dataStore.edit { it.clear() }
    }

    private companion object {
        private const val TAG = "TypoLockSettings"
        private val KEY_THEME = stringPreferencesKey("theme_mode")
        private val KEY_SOUND_PACK = stringPreferencesKey("sound_pack")
        private val KEY_SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        private val KEY_HAPTICS = booleanPreferencesKey("haptics_enabled")
        private val KEY_STRICT = booleanPreferencesKey("strict_default")
        private val KEY_FRICTION = stringPreferencesKey("friction_type")
        private val KEY_LANGUAGE = stringPreferencesKey("language")
        private val KEY_ONBOARDING = booleanPreferencesKey("onboarding_completed")
        private val KEY_GOALS = stringPreferencesKey("goals")
        private val KEY_PARACHUTES = intPreferencesKey("parachutes_per_month")
        private val KEY_DEFAULT_DURATION = intPreferencesKey("default_duration_min")
        private val KEY_DEFAULT_MODE = stringPreferencesKey("default_mode_id")
        private val KEY_USER_NAME = stringPreferencesKey("user_name")
        private val KEY_WIDGET_STYLE = stringPreferencesKey("widget_style")

        private fun decode(prefs: Preferences): Settings = Settings(
            themeMode = prefs[KEY_THEME]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM,
            soundPack = prefs[KEY_SOUND_PACK]?.let { runCatching { SoundPack.valueOf(it) }.getOrNull() } ?: SoundPack.CLASSIC,
            soundEnabled = prefs[KEY_SOUND_ENABLED] ?: false,
            hapticsEnabled = prefs[KEY_HAPTICS] ?: true,
            strictDefault = prefs[KEY_STRICT] ?: false,
            frictionType = prefs[KEY_FRICTION]?.let { runCatching { FrictionType.valueOf(it) }.getOrNull() } ?: FrictionType.BREATHING,
            language = prefs[KEY_LANGUAGE]?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() } ?: AppLanguage.EN,
            onboardingCompleted = prefs[KEY_ONBOARDING] ?: false,
            goals = prefs[KEY_GOALS]?.split(',')?.filter { it.isNotBlank() } ?: emptyList(),
            defaultDurationMin = prefs[KEY_DEFAULT_DURATION] ?: 45,
            defaultModeId = prefs[KEY_DEFAULT_MODE] ?: "study",
            parachutesPerMonth = prefs[KEY_PARACHUTES] ?: 2,
            userName = prefs[KEY_USER_NAME] ?: "",
            widgetStyle = prefs[KEY_WIDGET_STYLE]?.let { runCatching { WidgetStyle.valueOf(it) }.getOrNull() } ?: WidgetStyle.PAPER,
        )

        private fun encode(prefs: MutablePreferences, settings: Settings) {
            prefs[KEY_THEME] = settings.themeMode.name
            prefs[KEY_SOUND_PACK] = settings.soundPack.name
            prefs[KEY_SOUND_ENABLED] = settings.soundEnabled
            prefs[KEY_HAPTICS] = settings.hapticsEnabled
            prefs[KEY_STRICT] = settings.strictDefault
            prefs[KEY_FRICTION] = settings.frictionType.name
            prefs[KEY_LANGUAGE] = settings.language.name
            prefs[KEY_ONBOARDING] = settings.onboardingCompleted
            prefs[KEY_GOALS] = settings.goals.joinToString(",")
            prefs[KEY_PARACHUTES] = settings.parachutesPerMonth
            prefs[KEY_DEFAULT_DURATION] = settings.defaultDurationMin
            prefs[KEY_DEFAULT_MODE] = settings.defaultModeId
            prefs[KEY_USER_NAME] = settings.userName
            prefs[KEY_WIDGET_STYLE] = settings.widgetStyle.name
        }
    }
}
