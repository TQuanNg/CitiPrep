package com.wesleyng.citizenapp.domain.usecase.dashboard

import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.repository.DashboardRepository
import com.wesleyng.citizenapp.domain.model.CategoryMastery
import com.wesleyng.citizenapp.domain.model.DashboardData
import com.wesleyng.citizenapp.domain.model.FlashcardStats
import com.wesleyng.citizenapp.domain.model.QuizStats
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class GetDashboardDataUseCaseTest {

    private lateinit var repository: DashboardRepository
    private lateinit var useCase: GetDashboardDataUseCase

    @Before
    fun setup() {
        repository = mockk()
        useCase = GetDashboardDataUseCase(repository)
    }

    @Test
    fun `invoke returns dashboard data from repository`() = runTest {
        // Given
        val expectedData = createMockDashboardData()
        coEvery { repository.getDashboardData(CivicVersion.VERSION_2025) } returns expectedData

        // When
        val result = useCase(CivicVersion.VERSION_2025)

        // Then
        assertEquals(expectedData, result)
        coVerify(exactly = 1) { repository.getDashboardData(CivicVersion.VERSION_2025) }
    }

    @Test
    fun `invoke works with VERSION_2008`() = runTest {
        // Given
        val expectedData = createMockDashboardData()
        coEvery { repository.getDashboardData(CivicVersion.VERSION_2008) } returns expectedData

        // When
        val result = useCase(CivicVersion.VERSION_2008)

        // Then
        assertEquals(expectedData, result)
        coVerify(exactly = 1) { repository.getDashboardData(CivicVersion.VERSION_2008) }
    }

    @Test
    fun `observe returns flow from repository`() = runTest {
        // Given
        val expectedData = createMockDashboardData()
        val flow = flowOf(expectedData)
        coEvery { repository.observeDashboardData(CivicVersion.VERSION_2025) } returns flow

        // When
        val resultFlow = useCase.observe(CivicVersion.VERSION_2025)
        var result: DashboardData? = null
        resultFlow.collect { result = it }

        // Then
        assertEquals(expectedData, result)
        coVerify(exactly = 1) { repository.observeDashboardData(CivicVersion.VERSION_2025) }
    }

    private fun createMockDashboardData(): DashboardData {
        return DashboardData(
            quizStats = QuizStats(
                totalQuestions = 100,
                attemptedQuestions = 50,
                masteredQuestions = 20,
                totalCorrect = 40,
                totalIncorrect = 10,
                overallAccuracy = 80.0,
                totalAttempts = 50
            ),
            flashcardStats = FlashcardStats(
                totalCards = 100,
                dueCards = 15,
                reviewedCards = 30,
                masteryProgress = 30.0,
                averageEaseFactor = 2.5,
                averageIntervalDays = 5
            ),
            categoryMastery = listOf(
                CategoryMastery(
                    category = "Government",
                    totalQuestions = 30,
                    attemptedQuestions = 20,
                    masteredQuestions = 10,
                    correctAnswers = 15,
                    totalAnswers = 20,
                    masteryPercentage = 33.3
                )
            )
        )
    }
}

class GetCategoryMasteryUseCaseTest {

    private lateinit var repository: DashboardRepository
    private lateinit var useCase: GetCategoryMasteryUseCase

    @Before
    fun setup() {
        repository = mockk()
        useCase = GetCategoryMasteryUseCase(repository)
    }

    @Test
    fun `invoke returns category mastery list from repository`() = runTest {
        // Given
        val expectedMastery = listOf(
            CategoryMastery(
                category = "Government",
                totalQuestions = 30,
                attemptedQuestions = 20,
                masteredQuestions = 10,
                correctAnswers = 15,
                totalAnswers = 20,
                masteryPercentage = 33.3
            ),
            CategoryMastery(
                category = "History",
                totalQuestions = 40,
                attemptedQuestions = 25,
                masteredQuestions = 15,
                correctAnswers = 20,
                totalAnswers = 25,
                masteryPercentage = 37.5
            )
        )
        coEvery { repository.getCategoryMastery(CivicVersion.VERSION_2025) } returns expectedMastery

        // When
        val result = useCase(CivicVersion.VERSION_2025)

        // Then
        assertEquals(expectedMastery, result)
        coVerify(exactly = 1) { repository.getCategoryMastery(CivicVersion.VERSION_2025) }
    }

    @Test
    fun `invoke returns empty list when no categories`() = runTest {
        // Given
        coEvery { repository.getCategoryMastery(CivicVersion.VERSION_2025) } returns emptyList()

        // When
        val result = useCase(CivicVersion.VERSION_2025)

        // Then
        assertTrue(result.isEmpty())
    }
}

class GetQuizStatsUseCaseTest {

    private lateinit var repository: DashboardRepository
    private lateinit var useCase: GetQuizStatsUseCase

    @Before
    fun setup() {
        repository = mockk()
        useCase = GetQuizStatsUseCase(repository)
    }

    @Test
    fun `invoke returns quiz stats from repository`() = runTest {
        // Given
        val expectedStats = QuizStats(
            totalQuestions = 100,
            attemptedQuestions = 50,
            masteredQuestions = 20,
            totalCorrect = 40,
            totalIncorrect = 10,
            overallAccuracy = 80.0,
            totalAttempts = 50
        )
        coEvery { repository.getQuizStats(CivicVersion.VERSION_2025) } returns expectedStats

        // When
        val result = useCase(CivicVersion.VERSION_2025)

        // Then
        assertEquals(expectedStats, result)
        coVerify(exactly = 1) { repository.getQuizStats(CivicVersion.VERSION_2025) }
    }

    @Test
    fun `invoke handles zero attempts correctly`() = runTest {
        // Given
        val expectedStats = QuizStats(
            totalQuestions = 100,
            attemptedQuestions = 0,
            masteredQuestions = 0,
            totalCorrect = 0,
            totalIncorrect = 0,
            overallAccuracy = 0.0,
            totalAttempts = 0
        )
        coEvery { repository.getQuizStats(CivicVersion.VERSION_2025) } returns expectedStats

        // When
        val result = useCase(CivicVersion.VERSION_2025)

        // Then
        assertEquals(0, result.totalAttempts)
        assertEquals(0.0, result.overallAccuracy, 0.01)
    }
}

class GetFlashcardStatsUseCaseTest {

    private lateinit var repository: DashboardRepository
    private lateinit var useCase: GetFlashcardStatsUseCase

    @Before
    fun setup() {
        repository = mockk()
        useCase = GetFlashcardStatsUseCase(repository)
    }

    @Test
    fun `invoke returns flashcard stats from repository`() = runTest {
        // Given
        val expectedStats = FlashcardStats(
            totalCards = 100,
            dueCards = 15,
            reviewedCards = 30,
            masteryProgress = 30.0,
            averageEaseFactor = 2.5,
            averageIntervalDays = 5
        )
        coEvery { repository.getFlashcardStats(CivicVersion.VERSION_2025) } returns expectedStats

        // When
        val result = useCase(CivicVersion.VERSION_2025)

        // Then
        assertEquals(expectedStats, result)
        coVerify(exactly = 1) { repository.getFlashcardStats(CivicVersion.VERSION_2025) }
    }

    @Test
    fun `invoke handles no reviewed cards`() = runTest {
        // Given
        val expectedStats = FlashcardStats(
            totalCards = 100,
            dueCards = 0,
            reviewedCards = 0,
            masteryProgress = 0.0,
            averageEaseFactor = 2.5,
            averageIntervalDays = 1
        )
        coEvery { repository.getFlashcardStats(CivicVersion.VERSION_2025) } returns expectedStats

        // When
        val result = useCase(CivicVersion.VERSION_2025)

        // Then
        assertEquals(0, result.reviewedCards)
        assertEquals(0.0, result.masteryProgress, 0.01)
    }
}

