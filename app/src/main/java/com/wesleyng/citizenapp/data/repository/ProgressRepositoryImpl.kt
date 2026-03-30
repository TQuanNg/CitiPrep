package com.wesleyng.citizenapp.data.repository

import com.wesleyng.citizenapp.data.dao.ProgressDao
import com.wesleyng.citizenapp.data.model.local.ProgressEntity
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProgressRepositoryImpl @Inject constructor(
    private val progressDao: ProgressDao,
    private val civicsRepository: CivicsRepository
) : ProgressRepository {

    override suspend fun getProgress(questionId: Int, version: CivicVersion): ProgressEntity? {
        return progressDao.getProgress(questionId, version)
    }

    override suspend fun updateProgress(progress: ProgressEntity) {
        progressDao.upsert(progress)
    }

    override suspend fun recordAnswer(questionId: Int, version: CivicVersion, isCorrect: Boolean) {
        val existing = getProgress(questionId, version)

        val updated = if (existing != null) {
            existing.copy(
                correctCount = if (isCorrect) existing.correctCount + 1 else existing.correctCount,
                incorrectCount = if (!isCorrect) existing.incorrectCount + 1 else existing.incorrectCount,
                lastReviewedAt = System.currentTimeMillis(),
                mastered = if (isCorrect) {
                    // Mark as mastered if correct 3 times in a row
                    existing.correctCount + 1 >= 3 && existing.incorrectCount == 0
                } else {
                    false
                }
            )
        } else {
            ProgressEntity(
                questionId = questionId,
                version = version,
                correctCount = if (isCorrect) 1 else 0,
                incorrectCount = if (!isCorrect) 1 else 0,
                lastReviewedAt = System.currentTimeMillis(),
                mastered = false
            )
        }

        updateProgress(updated)
    }

    override suspend fun markAsMastered(questionId: Int, version: CivicVersion) {
        val existing = getProgress(questionId, version)

        val updated = existing?.copy(mastered = true) ?: ProgressEntity(
            questionId = questionId,
            version = version,
            mastered = true,
            lastReviewedAt = System.currentTimeMillis()
        )

        updateProgress(updated)
    }

    override fun observeAllProgress(): Flow<List<ProgressEntity>> {
        return progressDao.observeAllProgress()
    }

    override suspend fun getProgressStats(version: CivicVersion): ProgressStats {
        val allProgress = observeAllProgress().first()
        val versionProgress = allProgress.filter { it.version == version }

        val totalQuestions = civicsRepository.getQuestionsByVersion(version).size
        val masteredCount = versionProgress.count { it.mastered }
        val attemptedCount = versionProgress.size
        val correctAnswers = versionProgress.sumOf { it.correctCount }
        val incorrectAnswers = versionProgress.sumOf { it.incorrectCount }
        val totalAnswers = correctAnswers + incorrectAnswers
        val accuracy = if (totalAnswers > 0) {
            correctAnswers.toDouble() / totalAnswers * 100
        } else {
            0.0
        }

        return ProgressStats(
            totalQuestions = totalQuestions,
            masteredCount = masteredCount,
            attemptedCount = attemptedCount,
            correctAnswers = correctAnswers,
            incorrectAnswers = incorrectAnswers,
            accuracy = accuracy
        )
    }
}

