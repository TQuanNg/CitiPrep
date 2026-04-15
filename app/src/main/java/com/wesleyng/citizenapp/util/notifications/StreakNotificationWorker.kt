package com.wesleyng.citizenapp.util.notifications

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.wesleyng.citizenapp.data.datastore.UserPreferencesDataStore
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class StreakNotificationWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val preferencesDataStore: UserPreferencesDataStore,
    private val notificationHelper: StreakNotificationHelper
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val today = preferencesDataStore.getCurrentDateForWorker()
        val preferences = preferencesDataStore.getUserPreferencesSnapshot()

        if (!preferences.isOnboardingCompleted) {
            return Result.success()
        }

        val hasCompletedToday = preferences.lastStreakCompletedDate == today
        val alreadyNotified = preferences.lastStreakNotificationDate == today

        if (!hasCompletedToday && !alreadyNotified) {
            notificationHelper.showDailyReminder()
            preferencesDataStore.updateLastStreakNotificationDate(today)
        }

        return Result.success()
    }
}

