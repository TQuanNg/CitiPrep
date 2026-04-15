package com.wesleyng.citizenapp.data.repository

import com.wesleyng.citizenapp.data.model.preferences.UserPreferences
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.model.enums.ColorScheme
import com.wesleyng.citizenapp.data.model.enums.LanguageCode
import com.wesleyng.citizenapp.data.model.enums.Theme
import com.wesleyng.citizenapp.data.model.enums.PlaybackSpeed
import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    /**
     * Observe user preferences
     */
    val userPreferences: Flow<UserPreferences>

    /**
     * Update theme preference
     */
    suspend fun updateTheme(theme: Theme)

    /**
     * Update color scheme preference
     */
    suspend fun updateColorScheme(colorScheme: ColorScheme)

    /**
     * Update version preference
     */
    suspend fun updateVersion(version: CivicVersion)

    /**
     * Update language preference
     */
    suspend fun updateLanguage(language: LanguageCode)

    /**
     * Update zipcode preference
     */
    suspend fun updateZipcode(zipcode: String)

    /**
     * Update all preferences at once
     */
    suspend fun updateAllPreferences(preferences: UserPreferences)

    /**
     * Reset to default preferences
     */
    suspend fun resetPreferences()

    /**
     * Increment the daily cards reviewed counter
     * Automatically resets if it's a new day
     */
    suspend fun incrementCardsReviewedToday()

    /**
     * Mark quiz completion for today
     */
    suspend fun markQuizCompletedToday()

    /**
     * Mark writing test completion for today
     */
    suspend fun markWritingCompletedToday()

    /**
     * Update flashcard audio mute preference
     */
    suspend fun updateFlashcardAudioMuted(isMuted: Boolean)

    /**
     * Update playback speed preference
     */
    suspend fun updatePlaybackSpeed(speed: PlaybackSpeed)

    /**
     * Update last streak notification date
     */
    suspend fun updateLastStreakNotificationDate(date: String)
}
