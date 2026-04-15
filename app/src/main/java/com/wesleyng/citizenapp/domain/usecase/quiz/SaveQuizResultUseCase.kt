package com.wesleyng.citizenapp.domain.usecase.quiz

import com.wesleyng.citizenapp.data.dao.QuizResultDao
import com.wesleyng.citizenapp.data.model.local.QuizResultEntity
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.repository.UserPreferencesRepository
import javax.inject.Inject

class SaveQuizResultUseCase @Inject constructor(
    private val quizResultDao: QuizResultDao,
    private val userPreferencesRepository: UserPreferencesRepository
) {
    suspend operator fun invoke(
        version: CivicVersion,
        questionCount: Int,
        correctAnswers: Int,
        incorrectAnswers: Int
    ) {
        val score = if (questionCount > 0) {
            (correctAnswers.toDouble() / questionCount.toDouble()) * 100
        } else {
            0.0
        }

        val result = QuizResultEntity(
            version = version,
            questionCount = questionCount,
            correctAnswers = correctAnswers,
            incorrectAnswers = incorrectAnswers,
            score = score
        )

        quizResultDao.insert(result)
        quizResultDao.keepLast200(version)
        userPreferencesRepository.markQuizCompletedToday()
    }
}
