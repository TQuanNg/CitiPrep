package com.wesleyng.citizenapp.domain.usecase.writing

import com.wesleyng.citizenapp.data.model.local.WritingTestResultEntity
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.repository.WritingTestRepository
import com.wesleyng.citizenapp.data.repository.UserPreferencesRepository
import javax.inject.Inject

/**
 * Use case to save writing test results
 */
class SaveWritingTestResultUseCase @Inject constructor(
    private val repository: WritingTestRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) {
    /**
     * Save a writing test result to the database
     * @param version The civic version (2008 or 2025)
     * @param questionCount Total number of questions
     * @param correctAnswers Number of correct answers
     * @param incorrectAnswers Number of incorrect answers
     * @param timeSpentSeconds Time spent on the test in seconds
     */
    suspend operator fun invoke(
        version: CivicVersion,
        questionCount: Int,
        correctAnswers: Int,
        incorrectAnswers: Int,
        timeSpentSeconds: Int
    ) {
        val score = if (questionCount > 0) {
            (correctAnswers.toDouble() / questionCount.toDouble()) * 100
        } else {
            0.0
        }

        val result = WritingTestResultEntity(
            version = version,
            questionCount = questionCount,
            correctAnswers = correctAnswers,
            incorrectAnswers = incorrectAnswers,
            score = score,
            timeSpentSeconds = timeSpentSeconds
        )

        repository.saveTestResult(result)
        userPreferencesRepository.markWritingCompletedToday()
    }
}
