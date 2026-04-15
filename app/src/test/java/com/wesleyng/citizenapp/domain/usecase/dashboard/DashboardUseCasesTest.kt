package com.wesleyng.citizenapp.domain.usecase.dashboard

import com.wesleyng.citizenapp.data.model.CitizenshipQuestion
import com.wesleyng.citizenapp.data.model.QuestionTranslation
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.model.enums.LanguageCode
import com.wesleyng.citizenapp.data.model.enums.QuestionType
import com.wesleyng.citizenapp.data.model.local.FlashcardStats
import com.wesleyng.citizenapp.data.model.local.ProgressEntity
import com.wesleyng.citizenapp.data.model.preferences.UserPreferences
import com.wesleyng.citizenapp.data.repository.CivicsRepository
import com.wesleyng.citizenapp.data.repository.DashboardRepository
import com.wesleyng.citizenapp.data.repository.UserPreferencesRepository
import com.wesleyng.citizenapp.domain.model.CategoryMastery
import com.wesleyng.citizenapp.domain.model.DashboardData
import com.wesleyng.citizenapp.domain.model.FlashcardStats as FlashcardStatsSummary
import com.wesleyng.citizenapp.domain.model.QuizStats
import com.wesleyng.citizenapp.domain.usecase.progress.CalculateQuestionMasteryUseCase
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class GetDashboardDataUseCaseTest {

    private lateinit var repository: DashboardRepository
    private lateinit var getQuizStatsUseCase: GetQuizStatsUseCase
    private lateinit var getFlashcardStatsUseCase: GetFlashcardStatsUseCase
    private lateinit var getCategoryMasteryUseCase: GetCategoryMasteryUseCase
    private lateinit var useCase: GetDashboardDataUseCase

    @Before
    fun setup() {
        repository = mockk()
        getQuizStatsUseCase = mockk()
        getFlashcardStatsUseCase = mockk()
        getCategoryMasteryUseCase = mockk()
        useCase = GetDashboardDataUseCase(
            repository,
            getQuizStatsUseCase,
            getFlashcardStatsUseCase,
            getCategoryMasteryUseCase
        )
    }

    @Test
    fun `invoke returns dashboard data from dependent use cases`() = runTest {
        val quizStats = QuizStats(
            totalQuestions = 100,
            attemptedQuestions = 50,
            masteredQuestions = 20,
            totalCorrect = 40,
            totalIncorrect = 10,
            overallAccuracy = 80.0,
            totalAttempts = 50
        )
        val flashcardStats = FlashcardStatsSummary(
            totalCards = 100,
            dueCards = 15,
            reviewedCards = 30,
            masteryProgress = 30.0,
            averageEaseFactor = 2.5,
            averageIntervalDays = 5
        )
        val categoryMastery = listOf(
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

        coEvery { getQuizStatsUseCase(CivicVersion.VERSION_2025) } returns quizStats
        coEvery { getFlashcardStatsUseCase(CivicVersion.VERSION_2025) } returns flashcardStats
        coEvery { getCategoryMasteryUseCase(CivicVersion.VERSION_2025) } returns categoryMastery

        val result = useCase(CivicVersion.VERSION_2025)

        assertEquals(quizStats, result.quizStats)
        assertEquals(flashcardStats, result.flashcardStats)
        assertEquals(categoryMastery, result.categoryMastery)
    }

    @Test
    fun `observe returns flow from repository`() = runTest {
        val quizStats = QuizStats(
            totalQuestions = 10,
            attemptedQuestions = 5,
            masteredQuestions = 2,
            totalCorrect = 4,
            totalIncorrect = 1,
            overallAccuracy = 80.0,
            totalAttempts = 5
        )
        val flashcardStats = FlashcardStatsSummary(
            totalCards = 10,
            dueCards = 2,
            reviewedCards = 3,
            masteryProgress = 25.0,
            averageEaseFactor = 2.5,
            averageIntervalDays = 3
        )
        val categoryMastery = emptyList<CategoryMastery>()

        coEvery { repository.observeDashboardDataFlow(CivicVersion.VERSION_2025) } returns flowOf(Unit)
        coEvery { getQuizStatsUseCase(CivicVersion.VERSION_2025) } returns quizStats
        coEvery { getFlashcardStatsUseCase(CivicVersion.VERSION_2025) } returns flashcardStats
        coEvery { getCategoryMasteryUseCase(CivicVersion.VERSION_2025) } returns categoryMastery

        val result = useCase.observe(CivicVersion.VERSION_2025).first()

        assertEquals(quizStats, result.quizStats)
        assertEquals(flashcardStats, result.flashcardStats)
        assertEquals(categoryMastery, result.categoryMastery)
    }
}

class GetCategoryMasteryUseCaseTest {

    private lateinit var dashboardRepository: DashboardRepository
    private lateinit var civicsRepository: CivicsRepository
    private lateinit var calculateQuestionMasteryUseCase: CalculateQuestionMasteryUseCase
    private lateinit var useCase: GetCategoryMasteryUseCase

    @Before
    fun setup() {
        dashboardRepository = mockk()
        civicsRepository = mockk()
        calculateQuestionMasteryUseCase = mockk()
        useCase = GetCategoryMasteryUseCase(
            dashboardRepository,
            civicsRepository,
            calculateQuestionMasteryUseCase
        )
    }

    @Test
    fun `invoke returns category mastery list from repositories`() = runTest {
        val questions = listOf(
            question(1, "Government"),
            question(2, "Government")
        )
        val progress = listOf(
            ProgressEntity(questionId = 1, version = CivicVersion.VERSION_2025, correctCount = 3, incorrectCount = 1),
            ProgressEntity(questionId = 2, version = CivicVersion.VERSION_2025, correctCount = 1, incorrectCount = 1)
        )
        val flashcards = listOf(
            FlashcardStats(questionId = 1, version = CivicVersion.VERSION_2025, level = 4),
            FlashcardStats(questionId = 2, version = CivicVersion.VERSION_2025, level = 3)
        )

        coEvery { civicsRepository.getQuestionsByVersion(CivicVersion.VERSION_2025) } returns questions
        coEvery { dashboardRepository.getAllProgress(CivicVersion.VERSION_2025) } returns progress
        coEvery { dashboardRepository.getAllFlashcardStats(CivicVersion.VERSION_2025) } returns flashcards
        every { calculateQuestionMasteryUseCase(any(), any()) } returns 0.9

        val result = useCase(CivicVersion.VERSION_2025)

        assertEquals(1, result.size)
        val mastery = result.first()
        assertEquals("Government", mastery.category)
        assertEquals(2, mastery.totalQuestions)
        assertEquals(2, mastery.attemptedQuestions)
        assertEquals(1, mastery.masteredQuestions)
        assertEquals(4, mastery.correctAnswers)
        assertEquals(6, mastery.totalAnswers)
        assertEquals(90.0, mastery.masteryPercentage, 0.01)
    }

    @Test
    fun `invoke returns empty list when no categories`() = runTest {
        coEvery { civicsRepository.getQuestionsByVersion(CivicVersion.VERSION_2025) } returns emptyList()
        coEvery { dashboardRepository.getAllProgress(CivicVersion.VERSION_2025) } returns emptyList()
        coEvery { dashboardRepository.getAllFlashcardStats(CivicVersion.VERSION_2025) } returns emptyList()

        val result = useCase(CivicVersion.VERSION_2025)

        assertTrue(result.isEmpty())
    }
}

class GetQuizStatsUseCaseTest {

    private lateinit var dashboardRepository: DashboardRepository
    private lateinit var civicsRepository: CivicsRepository
    private lateinit var useCase: GetQuizStatsUseCase

    @Before
    fun setup() {
        dashboardRepository = mockk()
        civicsRepository = mockk()
        useCase = GetQuizStatsUseCase(dashboardRepository, civicsRepository)
    }

    @Test
    fun `invoke returns quiz stats from repositories`() = runTest {
        coEvery { civicsRepository.getQuestionsByVersion(CivicVersion.VERSION_2025) } returns listOf(
            question(1, "Government"),
            question(2, "Government"),
            question(3, "History"),
            question(4, "History"),
            question(5, "Geography")
        )
        coEvery { dashboardRepository.getTotalCorrectAnswers(CivicVersion.VERSION_2025) } returns 3
        coEvery { dashboardRepository.getTotalIncorrectAnswers(CivicVersion.VERSION_2025) } returns 1
        coEvery { dashboardRepository.getTotalQuizzesCount(CivicVersion.VERSION_2025) } returns 4

        val result = useCase(CivicVersion.VERSION_2025)

        assertEquals(5, result.totalQuestions)
        assertEquals(4, result.attemptedQuestions)
        assertEquals(3, result.masteredQuestions)
        assertEquals(3, result.totalCorrect)
        assertEquals(1, result.totalIncorrect)
        assertEquals(75.0, result.overallAccuracy, 0.01)
        assertEquals(4, result.totalAttempts)
    }

    @Test
    fun `invoke handles zero attempts correctly`() = runTest {
        coEvery { civicsRepository.getQuestionsByVersion(CivicVersion.VERSION_2025) } returns listOf(
            question(1, "Government")
        )
        coEvery { dashboardRepository.getTotalCorrectAnswers(CivicVersion.VERSION_2025) } returns 0
        coEvery { dashboardRepository.getTotalIncorrectAnswers(CivicVersion.VERSION_2025) } returns 0
        coEvery { dashboardRepository.getTotalQuizzesCount(CivicVersion.VERSION_2025) } returns 0

        val result = useCase(CivicVersion.VERSION_2025)

        assertEquals(0, result.totalAttempts)
        assertEquals(0.0, result.overallAccuracy, 0.01)
    }
}

class GetFlashcardStatsUseCaseTest {

    private lateinit var dashboardRepository: DashboardRepository
    private lateinit var civicsRepository: CivicsRepository
    private lateinit var userPreferencesRepository: UserPreferencesRepository
    private lateinit var useCase: GetFlashcardStatsUseCase

    @Before
    fun setup() {
        dashboardRepository = mockk()
        civicsRepository = mockk()
        userPreferencesRepository = mockk()
        useCase = GetFlashcardStatsUseCase(
            dashboardRepository,
            civicsRepository,
            userPreferencesRepository
        )
    }

    @Test
    fun `invoke returns flashcard stats from repositories`() = runTest {
        coEvery { civicsRepository.getQuestionsByVersion(CivicVersion.VERSION_2025) } returns listOf(
            question(1, "Government"),
            question(2, "Government"),
            question(3, "History"),
            question(4, "History"),
            question(5, "Geography")
        )
        coEvery { userPreferencesRepository.userPreferences } returns flowOf(
            UserPreferences(cardsReviewedToday = 3)
        )
        coEvery { dashboardRepository.getAllFlashcardStats(CivicVersion.VERSION_2025) } returns listOf(
            FlashcardStats(questionId = 1, version = CivicVersion.VERSION_2025, level = 1),
            FlashcardStats(questionId = 2, version = CivicVersion.VERSION_2025, level = 2),
            FlashcardStats(questionId = 3, version = CivicVersion.VERSION_2025, level = 3),
            FlashcardStats(questionId = 4, version = CivicVersion.VERSION_2025, level = 4)
        )
        coEvery { dashboardRepository.getDueCardsCount(CivicVersion.VERSION_2025, any()) } returns 2
        coEvery { dashboardRepository.getAverageEaseFactor(CivicVersion.VERSION_2025) } returns 2.7
        coEvery { dashboardRepository.getAverageInterval(CivicVersion.VERSION_2025) } returns 3.4

        val result = useCase(CivicVersion.VERSION_2025)

        assertEquals(5, result.totalCards)
        assertEquals(2, result.dueCards)
        assertEquals(3, result.reviewedCards)
        assertEquals(62.5, result.masteryProgress, 0.01)
        assertEquals(2.7, result.averageEaseFactor, 0.01)
        assertEquals(3, result.averageIntervalDays)
    }

    @Test
    fun `invoke handles no reviewed cards`() = runTest {
        coEvery { civicsRepository.getQuestionsByVersion(CivicVersion.VERSION_2025) } returns emptyList()
        coEvery { userPreferencesRepository.userPreferences } returns flowOf(UserPreferences(cardsReviewedToday = 0))
        coEvery { dashboardRepository.getAllFlashcardStats(CivicVersion.VERSION_2025) } returns emptyList()
        coEvery { dashboardRepository.getDueCardsCount(CivicVersion.VERSION_2025, any()) } returns 0
        coEvery { dashboardRepository.getAverageEaseFactor(CivicVersion.VERSION_2025) } returns 2.5
        coEvery { dashboardRepository.getAverageInterval(CivicVersion.VERSION_2025) } returns 1.0

        val result = useCase(CivicVersion.VERSION_2025)

        assertEquals(0, result.reviewedCards)
        assertEquals(0.0, result.masteryProgress, 0.01)
    }
}

private fun question(id: Int, category: String): CitizenshipQuestion {
    return CitizenshipQuestion(
        id = id,
        version = CivicVersion.VERSION_2025,
        category = category,
        type = QuestionType.STATIC,
        resolver = null,
        translations = listOf(
            QuestionTranslation(
                language = LanguageCode.EN,
                question = "Question $id",
                answerTemplate = "Answer $id",
                possibleAnswers = listOf("Answer $id"),
                flashcard = "Flashcard $id",
                multipleChoice = null
            )
        )
    )
}
