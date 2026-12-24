package com.typolock.feature.profile

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.typolock.data.profile.BackupExporter
import com.typolock.domain.profile.InsightsCalculator
import com.typolock.domain.profile.ProfileStats
import com.typolock.domain.profile.TowerFloor
import com.typolock.domain.repository.ProfileRepository
import com.typolock.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class ProfileUiState(
    val stats: ProfileStats = ProfileStats(),
    val floors: List<TowerFloor> = emptyList(),
    val isLoading: Boolean = true,
)

/** S15 Profile & Tower state (Phase 10). */
class ProfileViewModel(
    context: Context,
    private val profileRepository: ProfileRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    private val appContext: Context = context.applicationContext

    private val _state = MutableStateFlow(ProfileUiState())
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    /** Phase 14 insights snapshot (loaded on demand by InsightsScreen). */
    var insights: InsightsCalculator.Insights? by mutableStateOf(null)
        private set

    fun refreshInsights() {
        viewModelScope.launch {
            insights = runCatching { profileRepository.insights() }.getOrNull()
        }
    }

    init {
        viewModelScope.launch {
            profileRepository.observeStats().collect { stats ->
                _state.update { it.copy(stats = stats, isLoading = false) }
            }
        }
        viewModelScope.launch {
            profileRepository.observeFloors().collect { floors ->
                _state.update { it.copy(floors = floors) }
            }
        }
    }

    /** Writes the full JSON backup to cache exports/ and returns the file. */
    suspend fun exportBackupFile(): File {
        val json = profileRepository.exportJson()
        return withContext(Dispatchers.IO) {
            BackupExporter.writeBackup(appContext, json)
        }
    }

    fun saveName(name: String) {
        viewModelScope.launch {
            settingsRepository.update { it.copy(userName = name.trim()) }
        }
    }

    class Factory(
        private val context: Context,
        private val profileRepository: ProfileRepository,
        private val settingsRepository: SettingsRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(ProfileViewModel::class.java))
            return ProfileViewModel(context, profileRepository, settingsRepository) as T
        }
    }
}
