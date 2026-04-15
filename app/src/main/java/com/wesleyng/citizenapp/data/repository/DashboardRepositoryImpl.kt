package com.wesleyng.citizenapp.data.repository

import com.wesleyng.citizenapp.data.dao.FlashcardStatsDao
import com.wesleyng.citizenapp.data.dao.ProgressDao
import com.wesleyng.citizenapp.data.dao.QuizResultDao
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.model.local.FlashcardStats
import com.wesleyng.citizenapp.data.model.local.ProgressEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DashboardRepositoryImpl @Inject constructor(
    private val progressDao: ProgressDao,
    private val flashcardStatsDao: FlashcardStatsDao,
    private val quizResultDao: QuizResultDao
) : DashboardRepository {

    // Pure data access methods - no business logic

    override suspend fun getTotalCorrectAnswers(version: CivicVersion): Int? {
        return quizResultDao.getTotalCorrectAnswers(version)
    }

    override suspend fun getTotalIncorrectAnswers(version: CivicVersion): Int? {
        return quizResultDao.getTotalIncorrectAnswers(version)
    }

    override suspend fun getTotalQuizzesCount(version: CivicVersion): Int {
        return quizResultDao.getTotalQuizzesCount(version)
    }

    override suspend fun getAllProgress(version: CivicVersion): List<ProgressEntity> {
        return progressDao.getAllProgressByVersion(version)
    }

    override suspend fun getAllFlashcardStats(version: CivicVersion): List<FlashcardStats> {
        return flashcardStatsDao.getAllStats(version)
    }

    override suspend fun getDueCardsCount(version: CivicVersion, currentTime: Long): Int {
        return flashcardStatsDao.getDueCardsCount(version, currentTime)
    }

    override suspend fun getAverageEaseFactor(version: CivicVersion): Double? {
        return flashcardStatsDao.getAverageEaseFactor(version)
    }

    override suspend fun getAverageInterval(version: CivicVersion): Double? {
        return flashcardStatsDao.getAverageInterval(version)
    }

    override fun observeDashboardDataFlow(version: CivicVersion): Flow<Unit> {
        // Combine all data sources to trigger updates when any change
        return combine(
            progressDao.observeAllProgress(),
            flashcardStatsDao.observeAllStats(version),
            quizResultDao.observeAllResults(version)
        ) { _, _, _ ->
            Unit // Just emit Unit to signal that data changed
        }
    }
}

