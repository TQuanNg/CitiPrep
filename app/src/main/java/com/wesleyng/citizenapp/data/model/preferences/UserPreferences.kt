package com.wesleyng.citizenapp.data.model.preferences

import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.model.enums.ColorScheme
import com.wesleyng.citizenapp.data.model.enums.LanguageCode
import com.wesleyng.citizenapp.data.model.enums.PlaybackSpeed
import com.wesleyng.citizenapp.data.model.enums.Theme

/**
 * User preferences stored in DataStore
 */
data class UserPreferences(
    val theme: Theme = Theme.SYSTEM,
    val colorScheme: ColorScheme = ColorScheme.BLUE,
    val version: CivicVersion = CivicVersion.VERSION_2025,
    val language: LanguageCode = LanguageCode.EN,
    val zipcode: String = "",
    val lastReviewDate: String = "", // Format: "yyyy-MM-dd"
    val cardsReviewedToday: Int = 0,
    val lastCardReviewResetDate: String = "", // Format: "yyyy-MM-dd" - tracks when counter was last reset
    val isOnboardingCompleted: Boolean = false,
    val lastQuizCompletedDate: String = "", // Format: "yyyy-MM-dd"
    val lastWritingCompletedDate: String = "", // Format: "yyyy-MM-dd"
    val lastStreakCompletedDate: String = "", // Format: "yyyy-MM-dd"
    val lastStreakNotificationDate: String = "", // Format: "yyyy-MM-dd"
    val flashcardAudioMuted: Boolean = false,
    val playbackSpeed: PlaybackSpeed = PlaybackSpeed.NORMAL
)
