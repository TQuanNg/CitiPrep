package com.wesleyng.citizenapp.ui.screen.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.model.enums.ColorScheme
import com.wesleyng.citizenapp.data.model.enums.LanguageCode
import com.wesleyng.citizenapp.data.model.enums.PlaybackSpeed
import com.wesleyng.citizenapp.data.model.enums.Theme
import com.wesleyng.citizenapp.data.model.preferences.UserPreferences
import com.wesleyng.citizenapp.data.repository.UserPreferencesRepository
import com.wesleyng.citizenapp.data.model.remote.StateInfo
import com.wesleyng.citizenapp.data.util.resolver.StateDataProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val stateDataProvider: StateDataProvider
) : ViewModel() {

    /**
     * User preferences as StateFlow for UI observation
     * Using Eagerly to start collecting immediately and avoid blocking on first access
     */
    val userPreferences: StateFlow<UserPreferences> =
        userPreferencesRepository.userPreferences
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.Companion.Eagerly, // Start immediately to cache the value
                initialValue = UserPreferences() // Provide default to avoid blocking
            )

    /**
     * Update theme preference
     */
    fun updateTheme(theme: Theme) {
        viewModelScope.launch {
            userPreferencesRepository.updateTheme(theme)
        }
    }

    /**
     * Update language preference
     * Automatically applies the language change via Android's per-app language support
     */
    fun updateLanguage(language: LanguageCode) {
        viewModelScope.launch {
            userPreferencesRepository.updateLanguage(language)
        }
    }

    /**
     * Update version preference
     */
    fun updateVersion(version: CivicVersion) {
        viewModelScope.launch {
            userPreferencesRepository.updateVersion(version)
        }
    }

    /**
     * Update zipcode preference
     */
    fun updateZipcode(zipcode: String) {
        viewModelScope.launch {
            userPreferencesRepository.updateZipcode(zipcode)
        }
    }

    /**
     * Update color scheme preference
     */
    fun updateColorScheme(colorScheme: ColorScheme) {
        viewModelScope.launch {
            userPreferencesRepository.updateColorScheme(colorScheme)
        }
    }

    fun updateFlashcardAudioMuted(isMuted: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.updateFlashcardAudioMuted(isMuted)
        }
    }

    fun updatePlaybackSpeed(speed: PlaybackSpeed) {
        viewModelScope.launch {
            userPreferencesRepository.updatePlaybackSpeed(speed)
        }
    }

    /**
     * Reset all preferences to defaults
     */
    fun resetPreferences() {
        viewModelScope.launch {
            userPreferencesRepository.resetPreferences()
        }
    }

    private val _stateInfo = MutableStateFlow<StateInfo?>(null)
    val stateInfo = _stateInfo.asStateFlow()

    private var lastZipcode: String? = null

    init {
        viewModelScope.launch {
            userPreferencesRepository.userPreferences.collect { prefs ->
                if (prefs.zipcode != lastZipcode) {
                    lastZipcode = prefs.zipcode
                    loadStateInfo(prefs.zipcode)
                }
            }
        }
    }

    private fun loadStateInfo(zipcode: String) {
        if (zipcode.length != 5 || !zipcode.all { it.isDigit() }) {
            _stateInfo.update { null }
            return
        }
        viewModelScope.launch {
            _stateInfo.update { stateDataProvider.getStateByZipcode(zipcode) }
        }
    }
}