package com.wesleyng.citizenapp.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.model.enums.ColorScheme
import com.wesleyng.citizenapp.data.model.enums.LanguageCode
import com.wesleyng.citizenapp.data.model.enums.PlaybackSpeed
import com.wesleyng.citizenapp.data.model.enums.Theme
import com.wesleyng.citizenapp.data.model.preferences.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

@Singleton
class UserPreferencesDataStore @Inject constructor(
    private val context: Context
) {

    companion object {
        private val THEME_KEY = stringPreferencesKey("theme")
        private val COLOR_SCHEME_KEY = stringPreferencesKey("color_scheme")
        private val VERSION_KEY = stringPreferencesKey("version")
        private val LANGUAGE_KEY = stringPreferencesKey("language")
        private val ZIPCODE_KEY = stringPreferencesKey("zipcode")
        private val LAST_REVIEW_DATE_KEY = stringPreferencesKey("last_review_date")
        private val CARDS_REVIEWED_TODAY_KEY = intPreferencesKey("cards_reviewed_today")
        private val LAST_CARD_REVIEW_RESET_DATE_KEY = stringPreferencesKey("last_card_review_reset_date")
        private val IS_ONBOARDING_COMPLETED_KEY = stringPreferencesKey("is_onboarding_completed")
        private val LAST_QUIZ_COMPLETED_DATE_KEY = stringPreferencesKey("last_quiz_completed_date")
        private val LAST_WRITING_COMPLETED_DATE_KEY = stringPreferencesKey("last_writing_completed_date")
        private val LAST_STREAK_COMPLETED_DATE_KEY = stringPreferencesKey("last_streak_completed_date")
        private val LAST_STREAK_NOTIFICATION_DATE_KEY = stringPreferencesKey("last_streak_notification_date")
        private val FLASHCARD_AUDIO_MUTED_KEY = booleanPreferencesKey("flashcard_audio_muted")
        private val PLAYBACK_SPEED_KEY = stringPreferencesKey("playback_speed")
    }

    /**
     * Get user preferences as Flow
     */
    val userPreferencesFlow: Flow<UserPreferences> = context.dataStore.data
        .map { preferences ->
            val today = getCurrentDate()
            val (cardsReviewedToday, resetDate) = resolveCardsReviewedToday(preferences, today)

            UserPreferences(
                theme = preferences[THEME_KEY]?.let {
                    try {
                        Theme.valueOf(it)
                    } catch (_: IllegalArgumentException) {
                        Theme.SYSTEM
                    }
                } ?: Theme.SYSTEM,
                colorScheme = preferences[COLOR_SCHEME_KEY]?.let {
                    try {
                        ColorScheme.valueOf(it)
                    } catch (_: IllegalArgumentException) {
                        ColorScheme.BLUE
                    }
                } ?: ColorScheme.BLUE,
                version = preferences[VERSION_KEY]?.let {
                    try {
                        CivicVersion.valueOf(it)
                    } catch (_: IllegalArgumentException) {
                        CivicVersion.VERSION_2025
                    }
                } ?: CivicVersion.VERSION_2025,
                language = preferences[LANGUAGE_KEY]?.let {
                    try {
                        LanguageCode.valueOf(it)
                    } catch (_: IllegalArgumentException) {
                        LanguageCode.EN
                    }
                } ?: LanguageCode.EN,
                zipcode = preferences[ZIPCODE_KEY] ?: "",
                lastReviewDate = preferences[LAST_REVIEW_DATE_KEY] ?: "",
                cardsReviewedToday = cardsReviewedToday,
                lastCardReviewResetDate = resetDate,
                isOnboardingCompleted = preferences[IS_ONBOARDING_COMPLETED_KEY]?.toBoolean() ?: false,
                lastQuizCompletedDate = preferences[LAST_QUIZ_COMPLETED_DATE_KEY] ?: "",
                lastWritingCompletedDate = preferences[LAST_WRITING_COMPLETED_DATE_KEY] ?: "",
                lastStreakCompletedDate = preferences[LAST_STREAK_COMPLETED_DATE_KEY] ?: "",
                lastStreakNotificationDate = preferences[LAST_STREAK_NOTIFICATION_DATE_KEY] ?: "",
                flashcardAudioMuted = preferences[FLASHCARD_AUDIO_MUTED_KEY] ?: false,
                playbackSpeed = preferences[PLAYBACK_SPEED_KEY]?.let {
                    try {
                        PlaybackSpeed.valueOf(it)
                    } catch (_: IllegalArgumentException) {
                        PlaybackSpeed.NORMAL
                    }
                } ?: PlaybackSpeed.NORMAL
            )
        }

    /**
     * Update theme preference
     */
    suspend fun updateTheme(theme: Theme) {
        context.dataStore.edit { preferences ->
            preferences[THEME_KEY] = theme.name
        }
    }

    /**
     * Update color scheme preference
     */
    suspend fun updateColorScheme(colorScheme: ColorScheme) {
        context.dataStore.edit { preferences ->
            preferences[COLOR_SCHEME_KEY] = colorScheme.name
        }
    }

    /**
     * Update version preference
     */
    suspend fun updateVersion(version: CivicVersion) {
        context.dataStore.edit { preferences ->
            preferences[VERSION_KEY] = version.name
        }
    }

    /**
     * Update language preference
     */
    suspend fun updateLanguage(language: LanguageCode) {
        context.dataStore.edit { preferences ->
            preferences[LANGUAGE_KEY] = language.name
        }
    }

    /**
     * Update zipcode preference
     */
    suspend fun updateZipcode(zipcode: String) {
        context.dataStore.edit { preferences ->
            preferences[ZIPCODE_KEY] = zipcode
        }
    }

    /**
     * Update flashcard audio mute preference
     */
    suspend fun updateFlashcardAudioMuted(isMuted: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[FLASHCARD_AUDIO_MUTED_KEY] = isMuted
        }
    }

    /**
     * Update playback speed preference
     */
    suspend fun updatePlaybackSpeed(speed: PlaybackSpeed) {
        context.dataStore.edit { preferences ->
            preferences[PLAYBACK_SPEED_KEY] = speed.name
        }
    }

    /**
     * Update all preferences at once
     */
    suspend fun updatePreferences(userPreferences: UserPreferences) {
        context.dataStore.edit { preferences ->
            preferences[THEME_KEY] = userPreferences.theme.name
            preferences[COLOR_SCHEME_KEY] = userPreferences.colorScheme.name
            preferences[VERSION_KEY] = userPreferences.version.name
            preferences[LANGUAGE_KEY] = userPreferences.language.name
            preferences[ZIPCODE_KEY] = userPreferences.zipcode
            preferences[LAST_REVIEW_DATE_KEY] = userPreferences.lastReviewDate
            preferences[CARDS_REVIEWED_TODAY_KEY] = userPreferences.cardsReviewedToday
            preferences[LAST_CARD_REVIEW_RESET_DATE_KEY] = userPreferences.lastCardReviewResetDate
            preferences[IS_ONBOARDING_COMPLETED_KEY] = userPreferences.isOnboardingCompleted.toString()
            preferences[LAST_QUIZ_COMPLETED_DATE_KEY] = userPreferences.lastQuizCompletedDate
            preferences[LAST_WRITING_COMPLETED_DATE_KEY] = userPreferences.lastWritingCompletedDate
            preferences[LAST_STREAK_COMPLETED_DATE_KEY] = userPreferences.lastStreakCompletedDate
            preferences[LAST_STREAK_NOTIFICATION_DATE_KEY] = userPreferences.lastStreakNotificationDate
            preferences[FLASHCARD_AUDIO_MUTED_KEY] = userPreferences.flashcardAudioMuted
            preferences[PLAYBACK_SPEED_KEY] = userPreferences.playbackSpeed.name
        }
    }

    /**
     * Mark onboarding as completed
     */
    suspend fun completeOnboarding() {
        context.dataStore.edit { preferences ->
            preferences[IS_ONBOARDING_COMPLETED_KEY] = "true"
        }
    }

    /**
     * Clear all preferences (reset to defaults)
     */
    suspend fun clearPreferences() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }

    /**
     * Increment cards reviewed today counter
     * Automatically resets if it's a new day
     */
    suspend fun incrementCardsReviewedToday() {
        val today = getCurrentDate()
        context.dataStore.edit { preferences ->
            val lastResetDate = preferences[LAST_CARD_REVIEW_RESET_DATE_KEY] ?: ""

            // If it's a new day, reset the counter
            if (lastResetDate != today) {
                preferences[LAST_CARD_REVIEW_RESET_DATE_KEY] = today
                preferences[CARDS_REVIEWED_TODAY_KEY] = 1
            } else {
                // Same day, increment the counter
                val currentCount = preferences[CARDS_REVIEWED_TODAY_KEY] ?: 0
                val newCount = currentCount + 1
                preferences[CARDS_REVIEWED_TODAY_KEY] = newCount
                if (newCount >= 10) {
                    preferences[LAST_STREAK_COMPLETED_DATE_KEY] = today
                }
            }
        }
    }

    /**
     * Mark quiz completion for today
     */
    suspend fun markQuizCompletedToday() {
        val today = getCurrentDate()
        context.dataStore.edit { preferences ->
            preferences[LAST_QUIZ_COMPLETED_DATE_KEY] = today
            preferences[LAST_STREAK_COMPLETED_DATE_KEY] = today
        }
    }

    /**
     * Mark writing test completion for today
     */
    suspend fun markWritingCompletedToday() {
        val today = getCurrentDate()
        context.dataStore.edit { preferences ->
            preferences[LAST_WRITING_COMPLETED_DATE_KEY] = today
            preferences[LAST_STREAK_COMPLETED_DATE_KEY] = today
        }
    }

    /**
     * Update last streak notification date
     */
    suspend fun updateLastStreakNotificationDate(date: String) {
        context.dataStore.edit { preferences ->
            preferences[LAST_STREAK_NOTIFICATION_DATE_KEY] = date
        }
    }

    /**
     * Snapshot user preferences for background work
     */
    suspend fun getUserPreferencesSnapshot(): UserPreferences {
        val preferences = context.dataStore.data.first()
        val today = getCurrentDate()
        val (cardsReviewedToday, resetDate) = resolveCardsReviewedToday(preferences, today)

        return UserPreferences(
            theme = preferences[THEME_KEY]?.let {
                try {
                    Theme.valueOf(it)
                } catch (_: IllegalArgumentException) {
                    Theme.SYSTEM
                }
            } ?: Theme.SYSTEM,
            colorScheme = preferences[COLOR_SCHEME_KEY]?.let {
                try {
                    ColorScheme.valueOf(it)
                } catch (_: IllegalArgumentException) {
                    ColorScheme.BLUE
                }
            } ?: ColorScheme.BLUE,
            version = preferences[VERSION_KEY]?.let {
                try {
                    CivicVersion.valueOf(it)
                } catch (_: IllegalArgumentException) {
                    CivicVersion.VERSION_2025
                }
            } ?: CivicVersion.VERSION_2025,
            language = preferences[LANGUAGE_KEY]?.let {
                try {
                    LanguageCode.valueOf(it)
                } catch (_: IllegalArgumentException) {
                    LanguageCode.EN
                }
            } ?: LanguageCode.EN,
            zipcode = preferences[ZIPCODE_KEY] ?: "",
            lastReviewDate = preferences[LAST_REVIEW_DATE_KEY] ?: "",
            cardsReviewedToday = cardsReviewedToday,
            lastCardReviewResetDate = resetDate,
            isOnboardingCompleted = preferences[IS_ONBOARDING_COMPLETED_KEY]?.toBoolean() ?: false,
            lastQuizCompletedDate = preferences[LAST_QUIZ_COMPLETED_DATE_KEY] ?: "",
            lastWritingCompletedDate = preferences[LAST_WRITING_COMPLETED_DATE_KEY] ?: "",
            lastStreakCompletedDate = preferences[LAST_STREAK_COMPLETED_DATE_KEY] ?: "",
            lastStreakNotificationDate = preferences[LAST_STREAK_NOTIFICATION_DATE_KEY] ?: "",
            flashcardAudioMuted = preferences[FLASHCARD_AUDIO_MUTED_KEY] ?: false,
            playbackSpeed = preferences[PLAYBACK_SPEED_KEY]?.let {
                try {
                    PlaybackSpeed.valueOf(it)
                } catch (_: IllegalArgumentException) {
                    PlaybackSpeed.NORMAL
                }
            } ?: PlaybackSpeed.NORMAL
        )
    }

    fun getCurrentDateForWorker(): String {
        return getCurrentDate()
    }

    /**
     * Get current date in yyyy-MM-dd format
     */
    private fun getCurrentDate(): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return dateFormat.format(Date())
    }

    private fun resolveCardsReviewedToday(
        preferences: Preferences,
        today: String
    ): Pair<Int, String> {
        val lastResetDate = preferences[LAST_CARD_REVIEW_RESET_DATE_KEY] ?: ""

        return if (lastResetDate != today) {
            Pair(0, today)
        } else {
            Pair(preferences[CARDS_REVIEWED_TODAY_KEY] ?: 0, lastResetDate)
        }
    }
}
