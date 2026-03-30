package com.wesleyng.citizenapp.domain.usecase.flashcard

import com.wesleyng.citizenapp.data.model.CitizenshipQuestion
import com.wesleyng.citizenapp.data.model.QuestionTranslation
import com.wesleyng.citizenapp.data.model.local.FlashcardStats
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.model.enums.LanguageCode
import com.wesleyng.citizenapp.data.model.enums.QuestionType
import com.wesleyng.citizenapp.data.repository.CivicsRepository
import com.wesleyng.citizenapp.data.repository.FlashcardStatsRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class GetFlashcardsUseCaseTest {

    private lateinit var civicsRepository: CivicsRepository
    private lateinit var statsRepository: FlashcardStatsRepository
    private lateinit var scheduleFlashcards: ScheduleFlashcardsUseCase
    private lateinit var useCase: GetFlashcadsUseCase

    @Before
    fun setup() {
        civicsRepository = mockk()
        statsRepository = mockk()
        scheduleFlashcards = mockk()
        useCase = GetFlashcadsUseCase(civicsRepository, statsRepository, scheduleFlashcards)
    }

    @Test
    fun `invoke returns flashcards with correct language translation`() = runTest {
        // Given
        val questions = listOf(
            createQuestion(1, "Question 1", "Answer 1", "Câu hỏi 1", "Câu trả lời 1")
        )
        val stats = emptyList<FlashcardStats>()
        val expectedFlashcards = listOf(
            Flashcard(1, CivicVersion.VERSION_2025, "Question 1", "Answer 1", null)
        )

        coEvery { civicsRepository.getQuestionsByVersion(CivicVersion.VERSION_2025) } returns questions
        coEvery { statsRepository.getAllStats(CivicVersion.VERSION_2025) } returns stats
        every { scheduleFlashcards(any(), any()) } returns expectedFlashcards

        // When
        val result = useCase(CivicVersion.VERSION_2025, LanguageCode.EN)

        // Then
        assertEquals(1, result.size)
        assertEquals("Question 1", result.first().question)
        assertEquals("Answer 1", result.first().answer)
        coVerify(exactly = 1) { civicsRepository.getQuestionsByVersion(CivicVersion.VERSION_2025) }
        coVerify(exactly = 1) { statsRepository.getAllStats(CivicVersion.VERSION_2025) }
    }

    @Test
    fun `invoke uses Vietnamese translation when requested`() = runTest {
        // Given
        val questions = listOf(
            createQuestion(1, "Question 1", "Answer 1", "Câu hỏi 1", "Câu trả lời 1")
        )
        val stats = emptyList<FlashcardStats>()
        val expectedFlashcards = listOf(
            Flashcard(1, CivicVersion.VERSION_2025, "Câu hỏi 1", "Câu trả lời 1", null)
        )

        coEvery { civicsRepository.getQuestionsByVersion(CivicVersion.VERSION_2025) } returns questions
        coEvery { statsRepository.getAllStats(CivicVersion.VERSION_2025) } returns stats
        every { scheduleFlashcards(any(), any()) } returns expectedFlashcards

        // When
        val result = useCase(CivicVersion.VERSION_2025, LanguageCode.VI)

        // Then
        assertEquals("Câu hỏi 1", result.first().question)
        assertEquals("Câu trả lời 1", result.first().answer)
    }

    @Test
    fun `invoke associates stats with flashcards`() = runTest {
        // Given
        val questions = listOf(
            createQuestion(1, "Question 1", "Answer 1", "Câu hỏi 1", "Câu trả lời 1")
        )
        val statsEntity = FlashcardStats(
            questionId = 1,
            version = CivicVersion.VERSION_2025,
            intervalDays = 5,
            easeFactor = 2.5,
            nextReviewAt = System.currentTimeMillis()
        )
        val stats = listOf(statsEntity)
        val expectedFlashcards = listOf(
            Flashcard(1, CivicVersion.VERSION_2025, "Question 1", "Answer 1", statsEntity)
        )

        coEvery { civicsRepository.getQuestionsByVersion(CivicVersion.VERSION_2025) } returns questions
        coEvery { statsRepository.getAllStats(CivicVersion.VERSION_2025) } returns stats
        every { scheduleFlashcards(any(), any()) } returns expectedFlashcards

        // When
        val result = useCase(CivicVersion.VERSION_2025, LanguageCode.EN)

        // Then
        assertEquals(statsEntity, result.first().stats)
    }

    @Test
    fun `invoke skips questions without requested language translation`() = runTest {
        // Given - question only has English translation
        val questions = listOf(
            CitizenshipQuestion(
                id = 1,
                version = CivicVersion.VERSION_2025,
                category = "Test",
                type = QuestionType.STATIC,
                resolver = null,
                translations = listOf(
                    QuestionTranslation(
                        language = LanguageCode.EN,
                        question = "Question 1",
                        answerTemplate = "Answer 1",
                        possibleAnswers = null,
                        flashcard = "Answer 1",
                        multipleChoice = null
                    )
                )
            )
        )
        val stats = emptyList<FlashcardStats>()

        coEvery { civicsRepository.getQuestionsByVersion(CivicVersion.VERSION_2025) } returns questions
        coEvery { statsRepository.getAllStats(CivicVersion.VERSION_2025) } returns stats
        every { scheduleFlashcards(any(), any()) } returns emptyList()

        // When - Request Vietnamese but only English available
        val result = useCase(CivicVersion.VERSION_2025, LanguageCode.VI)

        // Then - should skip the question
        assertTrue(result.isEmpty())
    }

    @Test
    fun `invoke uses flashcard field when available`() = runTest {
        // Given
        val questions = listOf(
            CitizenshipQuestion(
                id = 1,
                version = CivicVersion.VERSION_2025,
                category = "Test",
                type = QuestionType.STATIC,
                resolver = null,
                translations = listOf(
                    QuestionTranslation(
                        language = LanguageCode.EN,
                        question = "Question 1",
                        answerTemplate = "Answer Template",
                        possibleAnswers = null,
                        flashcard = "Flashcard Answer",
                        multipleChoice = null
                    )
                )
            )
        )
        val stats = emptyList<FlashcardStats>()
        val expectedFlashcards = listOf(
            Flashcard(1, CivicVersion.VERSION_2025, "Question 1", "Flashcard Answer", null)
        )

        coEvery { civicsRepository.getQuestionsByVersion(CivicVersion.VERSION_2025) } returns questions
        coEvery { statsRepository.getAllStats(CivicVersion.VERSION_2025) } returns stats
        every { scheduleFlashcards(any(), any()) } returns expectedFlashcards

        // When
        val result = useCase(CivicVersion.VERSION_2025, LanguageCode.EN)

        // Then - should use flashcard field
        assertEquals("Flashcard Answer", result.first().answer)
    }

    @Test
    fun `invoke falls back to answerTemplate when flashcard is null`() = runTest {
        // Given
        val questions = listOf(
            CitizenshipQuestion(
                id = 1,
                version = CivicVersion.VERSION_2025,
                category = "Test",
                type = QuestionType.STATIC,
                resolver = null,
                translations = listOf(
                    QuestionTranslation(
                        language = LanguageCode.EN,
                        question = "Question 1",
                        answerTemplate = "Answer Template",
                        possibleAnswers = null,
                        flashcard = null,
                        multipleChoice = null
                    )
                )
            )
        )
        val stats = emptyList<FlashcardStats>()
        val expectedFlashcards = listOf(
            Flashcard(1, CivicVersion.VERSION_2025, "Question 1", "Answer Template", null)
        )

        coEvery { civicsRepository.getQuestionsByVersion(CivicVersion.VERSION_2025) } returns questions
        coEvery { statsRepository.getAllStats(CivicVersion.VERSION_2025) } returns stats
        every { scheduleFlashcards(any(), any()) } returns expectedFlashcards

        // When
        val result = useCase(CivicVersion.VERSION_2025, LanguageCode.EN)

        // Then - should use answerTemplate
        assertEquals("Answer Template", result.first().answer)
    }

    @Test
    fun `invoke calls scheduleFlashcards with correct parameters`() = runTest {
        // Given
        val questions = listOf(
            createQuestion(1, "Q1", "A1", "CĐ1", "CT1"),
            createQuestion(2, "Q2", "A2", "CĐ2", "CT2")
        )
        val statsEntity = FlashcardStats(
            questionId = 1,
            version = CivicVersion.VERSION_2025,
            intervalDays = 5,
            easeFactor = 2.5,
            nextReviewAt = System.currentTimeMillis()
        )
        val stats = listOf(statsEntity)
        val statsMap = mapOf(1 to statsEntity)

        coEvery { civicsRepository.getQuestionsByVersion(CivicVersion.VERSION_2025) } returns questions
        coEvery { statsRepository.getAllStats(CivicVersion.VERSION_2025) } returns stats
        every { scheduleFlashcards(any(), statsMap) } returns emptyList()

        // When
        useCase(CivicVersion.VERSION_2025, LanguageCode.EN)

        // Then
        coVerify(exactly = 1) { scheduleFlashcards(any(), statsMap) }
    }

    @Test
    fun `invoke returns empty list when no questions`() = runTest {
        // Given
        coEvery { civicsRepository.getQuestionsByVersion(CivicVersion.VERSION_2025) } returns emptyList()
        coEvery { statsRepository.getAllStats(CivicVersion.VERSION_2025) } returns emptyList()
        every { scheduleFlashcards(any(), any()) } returns emptyList()

        // When
        val result = useCase(CivicVersion.VERSION_2025, LanguageCode.EN)

        // Then
        assertTrue(result.isEmpty())
    }

    @Test
    fun `invoke handles VERSION_2008`() = runTest {
        // Given
        val questions = listOf(
            createQuestion(1, "Question 1", "Answer 1", "Câu hỏi 1", "Câu trả lời 1", CivicVersion.VERSION_2008)
        )
        val stats = emptyList<FlashcardStats>()
        val expectedFlashcards = listOf(
            Flashcard(1, CivicVersion.VERSION_2008, "Question 1", "Answer 1", null)
        )

        coEvery { civicsRepository.getQuestionsByVersion(CivicVersion.VERSION_2008) } returns questions
        coEvery { statsRepository.getAllStats(CivicVersion.VERSION_2008) } returns stats
        every { scheduleFlashcards(any(), any()) } returns expectedFlashcards

        // When
        val result = useCase(CivicVersion.VERSION_2008, LanguageCode.EN)

        // Then
        assertEquals(CivicVersion.VERSION_2008, result.first().version)
    }

    // Helper function
    private fun createQuestion(
        id: Int,
        enQuestion: String,
        enAnswer: String,
        viQuestion: String,
        viAnswer: String,
        version: CivicVersion = CivicVersion.VERSION_2025
    ): CitizenshipQuestion {
        return CitizenshipQuestion(
            id = id,
            version = version,
            category = "Test Category",
            type = QuestionType.STATIC,
            resolver = null,
            translations = listOf(
                QuestionTranslation(
                    language = LanguageCode.EN,
                    question = enQuestion,
                    answerTemplate = enAnswer,
                    possibleAnswers = null,
                    flashcard = enAnswer,
                    multipleChoice = null
                ),
                QuestionTranslation(
                    language = LanguageCode.VI,
                    question = viQuestion,
                    answerTemplate = viAnswer,
                    possibleAnswers = null,
                    flashcard = viAnswer,
                    multipleChoice = null
                )
            )
        )
    }
}

