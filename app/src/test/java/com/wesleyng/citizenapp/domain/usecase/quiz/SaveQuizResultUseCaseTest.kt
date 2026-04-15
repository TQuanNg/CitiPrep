package com.wesleyng.citizenapp.domain.usecase.quiz

import com.wesleyng.citizenapp.data.dao.QuizResultDao
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.model.local.QuizResultEntity
import com.wesleyng.citizenapp.data.repository.UserPreferencesRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class SaveQuizResultUseCaseTest {

    private lateinit var quizResultDao: QuizResultDao
    private lateinit var userPreferencesRepository: UserPreferencesRepository
    private lateinit var useCase: SaveQuizResultUseCase

    @Before
    fun setup() {
        quizResultDao = mockk(relaxed = true)
        userPreferencesRepository = mockk(relaxed = true)
        useCase = SaveQuizResultUseCase(quizResultDao, userPreferencesRepository)
    }

    @Test
    fun `invoke saves quiz result with correct score calculation`() = runTest {
        // Given
        val version = CivicVersion.VERSION_2025
        val questionCount = 10
        val correctAnswers = 8
        val incorrectAnswers = 2
        val resultSlot = slot<QuizResultEntity>()
        coEvery { quizResultDao.insert(capture(resultSlot)) } returns Unit

        // When
        useCase(version, questionCount, correctAnswers, incorrectAnswers)

        // Then
        coVerify(exactly = 1) { quizResultDao.insert(any()) }
        coVerify(exactly = 1) { userPreferencesRepository.markQuizCompletedToday() }
        val capturedResult = resultSlot.captured
        assertEquals(version, capturedResult.version)
        assertEquals(questionCount, capturedResult.questionCount)
        assertEquals(correctAnswers, capturedResult.correctAnswers)
        assertEquals(incorrectAnswers, capturedResult.incorrectAnswers)
        assertEquals(80.0, capturedResult.score, 0.01)
    }

    @Test
    fun `invoke calculates perfect score correctly`() = runTest {
        // Given
        val resultSlot = slot<QuizResultEntity>()
        coEvery { quizResultDao.insert(capture(resultSlot)) } returns Unit

        // When
        useCase(CivicVersion.VERSION_2025, 10, 10, 0)

        // Then
        assertEquals(100.0, resultSlot.captured.score, 0.01)
    }

    @Test
    fun `invoke calculates zero score correctly`() = runTest {
        // Given
        val resultSlot = slot<QuizResultEntity>()
        coEvery { quizResultDao.insert(capture(resultSlot)) } returns Unit

        // When
        useCase(CivicVersion.VERSION_2025, 10, 0, 10)

        // Then
        assertEquals(0.0, resultSlot.captured.score, 0.01)
    }

    @Test
    fun `invoke handles zero question count without division by zero`() = runTest {
        // Given
        val resultSlot = slot<QuizResultEntity>()
        coEvery { quizResultDao.insert(capture(resultSlot)) } returns Unit

        // When
        useCase(CivicVersion.VERSION_2025, 0, 0, 0)

        // Then
        assertEquals(0.0, resultSlot.captured.score, 0.01)
    }

    @Test
    fun `invoke calculates score for different question counts`() = runTest {
        // Given
        val resultSlot = slot<QuizResultEntity>()
        coEvery { quizResultDao.insert(capture(resultSlot)) } returns Unit

        // When - 20 questions, 15 correct
        useCase(CivicVersion.VERSION_2025, 20, 15, 5)

        // Then
        assertEquals(75.0, resultSlot.captured.score, 0.01)
    }

    @Test
    fun `invoke saves result with VERSION_2008`() = runTest {
        // Given
        val resultSlot = slot<QuizResultEntity>()
        coEvery { quizResultDao.insert(capture(resultSlot)) } returns Unit

        // When
        useCase(CivicVersion.VERSION_2008, 10, 7, 3)

        // Then
        assertEquals(CivicVersion.VERSION_2008, resultSlot.captured.version)
        assertEquals(70.0, resultSlot.captured.score, 0.01)
    }

    @Test
    fun `invoke calculates fractional scores correctly`() = runTest {
        // Given
        val resultSlot = slot<QuizResultEntity>()
        coEvery { quizResultDao.insert(capture(resultSlot)) } returns Unit

        // When - 3 out of 10 = 30%
        useCase(CivicVersion.VERSION_2025, 10, 3, 7)

        // Then
        assertEquals(30.0, resultSlot.captured.score, 0.01)
    }

    @Test
    fun `invoke preserves correct and incorrect answer counts`() = runTest {
        // Given
        val resultSlot = slot<QuizResultEntity>()
        coEvery { quizResultDao.insert(capture(resultSlot)) } returns Unit

        // When
        useCase(CivicVersion.VERSION_2025, 15, 12, 3)

        // Then
        val result = resultSlot.captured
        assertEquals(12, result.correctAnswers)
        assertEquals(3, result.incorrectAnswers)
        assertEquals(15, result.questionCount)
    }

    @Test
    fun `invoke handles single question quiz`() = runTest {
        // Given
        val resultSlot = slot<QuizResultEntity>()
        coEvery { quizResultDao.insert(capture(resultSlot)) } returns Unit

        // When - 1 question correct
        useCase(CivicVersion.VERSION_2025, 1, 1, 0)

        // Then
        assertEquals(100.0, resultSlot.captured.score, 0.01)

        // When - 1 question incorrect
        useCase(CivicVersion.VERSION_2025, 1, 0, 1)

        // Then
        assertEquals(0.0, resultSlot.captured.score, 0.01)
    }
}
