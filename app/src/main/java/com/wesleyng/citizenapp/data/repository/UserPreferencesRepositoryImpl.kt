package com.wesleyng.citizenapp.data.repository

import com.wesleyng.citizenapp.data.datastore.UserPreferencesDataStore
import com.wesleyng.citizenapp.data.model.preferences.UserPreferences
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.model.enums.ColorScheme
import com.wesleyng.citizenapp.data.model.enums.LanguageCode
import com.wesleyng.citizenapp.data.model.enums.Theme
import com.wesleyng.citizenapp.data.model.enums.PlaybackSpeed
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserPreferencesRepositoryImpl @Inject constructor(
    private val dataStore: UserPreferencesDataStore
) : UserPreferencesRepository {

    override val userPreferences: Flow<UserPreferences> = dataStore.userPreferencesFlow

    override suspend fun updateTheme(theme: Theme) {
        dataStore.updateTheme(theme)
    }

    override suspend fun updateColorScheme(colorScheme: ColorScheme) {
        dataStore.updateColorScheme(colorScheme)
    }

    override suspend fun updateVersion(version: CivicVersion) {
        dataStore.updateVersion(version)
    }

    override suspend fun updateLanguage(language: LanguageCode) {
        dataStore.updateLanguage(language)
    }

    override suspend fun updateZipcode(zipcode: String) {
        dataStore.updateZipcode(zipcode)
    }

    override suspend fun updateAllPreferences(preferences: UserPreferences) {
        dataStore.updatePreferences(preferences)
    }

    override suspend fun resetPreferences() {
        dataStore.clearPreferences()
    }

    override suspend fun incrementCardsReviewedToday() {
        dataStore.incrementCardsReviewedToday()
    }

    override suspend fun markQuizCompletedToday() {
        dataStore.markQuizCompletedToday()
    }

    override suspend fun markWritingCompletedToday() {
        dataStore.markWritingCompletedToday()
    }

    override suspend fun updateFlashcardAudioMuted(isMuted: Boolean) {
        dataStore.updateFlashcardAudioMuted(isMuted)
    }

    override suspend fun updatePlaybackSpeed(speed: PlaybackSpeed) {
        dataStore.updatePlaybackSpeed(speed)
    }

    override suspend fun updateLastStreakNotificationDate(date: String) {
        dataStore.updateLastStreakNotificationDate(date)
    }
}
