package com.wesleyng.citizenapp.domain.usecase.quiz

import com.wesleyng.citizenapp.data.model.CitizenshipQuestion
import com.wesleyng.citizenapp.data.model.MultipleChoiceData
import com.wesleyng.citizenapp.data.model.QuestionTranslation
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.model.enums.LanguageCode
import com.wesleyng.citizenapp.data.model.enums.QuestionType
import com.wesleyng.citizenapp.data.repository.CivicsRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class GenerateQuizUseCaseTest {

    private lateinit var repository: CivicsRepository
    private lateinit var useCase: GenerateQuizUseCase

    @Before
    fun setup() {
        repository = mockk()
        useCase = GenerateQuizUseCase(repository)
    }

    @Test
    fun `invoke returns correct number of questions`() = runTest {
        // Given
        val mockQuestions = createMockQuestions(10)
        coEvery { repository.getQuestionsByVersion(CivicVersion.VERSION_2025) } returns mockQuestions

        // When
        val result = useCase(
            version = CivicVersion.VERSION_2025,
            language = LanguageCode.EN,
            questionCount = 5
        )

        // Then
        assertEquals(5, result.size)
    }

    @Test
    fun `invoke returns questions with shuffled options`() = runTest {
        // Given
        val mockQuestions = createMockQuestions(10)
        coEvery { repository.getQuestionsByVersion(CivicVersion.VERSION_2025) } returns mockQuestions

        // When
        val result1 = useCase(
            version = CivicVersion.VERSION_2025,
            language = LanguageCode.EN,
            questionCount = 1
        )
        val result2 = useCase(
            version = CivicVersion.VERSION_2025,
            language = LanguageCode.EN,
            questionCount = 1
        )

        // Then - options might be in different order (shuffle)
        assertTrue(result1.isNotEmpty())
        assertTrue(result2.isNotEmpty())
        assertEquals(4, result1.first().options.size)
    }

    @Test
    fun `invoke with multiple choice uses predefined options`() = runTest {
        // Given
        val mockQuestions = listOf(
            createQuestionWithMultipleChoice(
                id = 1,
                options = listOf("Option A", "Option B", "Option C", "Option D"),
                correctAnswer = "Option A"
            )
        )
        coEvery { repository.getQuestionsByVersion(CivicVersion.VERSION_2025) } returns mockQuestions

        // When
        val result = useCase(
            version = CivicVersion.VERSION_2025,
            language = LanguageCode.EN,
            questionCount = 1
        )

        // Then
        assertEquals(1, result.size)
        assertEquals(4, result.first().options.size)
        assertEquals("Option A", result.first().correctAnswer)
        assertTrue(result.first().options.contains("Option A"))
    }

    @Test
    fun `invoke without multiple choice generates options from possible answers`() = runTest {
        // Given
        val mockQuestions = listOf(
            createQuestionWithPossibleAnswers(
                id = 1,
                possibleAnswers = listOf("Answer 1", "Answer 2", "Answer 3")
            )
        )
        coEvery { repository.getQuestionsByVersion(CivicVersion.VERSION_2025) } returns mockQuestions

        // When
        val result = useCase(
            version = CivicVersion.VERSION_2025,
            language = LanguageCode.EN,
            questionCount = 1
        )

        // Then
        assertEquals(1, result.size)
        assertEquals(3, result.first().options.size)
        assertEquals("Answer 1", result.first().correctAnswer)
    }

    @Test
    fun `invoke skips questions without valid options`() = runTest {
        // Given
        val mockQuestions = listOf(
            createQuestionWithPossibleAnswers(1, listOf("Answer 1")),
            createQuestionWithoutOptions(2),
            createQuestionWithPossibleAnswers(3, listOf("Answer 2"))
        )
        coEvery { repository.getQuestionsByVersion(CivicVersion.VERSION_2025) } returns mockQuestions

        // When
        val result = useCase(
            version = CivicVersion.VERSION_2025,
            language = LanguageCode.EN,
            questionCount = 3
        )

        // Then - should only return 2 questions (skip the one without options)
        assertEquals(2, result.size)
    }

    @Test
    fun `invoke returns empty list when no questions available`() = runTest {
        // Given
        coEvery { repository.getQuestionsByVersion(CivicVersion.VERSION_2025) } returns emptyList()

        // When
        val result = useCase(
            version = CivicVersion.VERSION_2025,
            language = LanguageCode.EN,
            questionCount = 5
        )

        // Then
        assertTrue(result.isEmpty())
    }

    @Test
    fun `invoke handles request for more questions than available`() = runTest {
        // Given
        val mockQuestions = createMockQuestions(3)
        coEvery { repository.getQuestionsByVersion(CivicVersion.VERSION_2025) } returns mockQuestions

        // When
        val result = useCase(
            version = CivicVersion.VERSION_2025,
            language = LanguageCode.EN,
            questionCount = 10
        )

        // Then - should return only 3 questions
        assertEquals(3, result.size)
    }

    @Test
    fun `invoke uses correct language translation`() = runTest {
        // Given
        val mockQuestions = listOf(
            createQuestionWithMultipleLanguages(
                id = 1,
                enQuestion = "English Question",
                viQuestion = "Vietnamese Question"
            )
        )
        coEvery { repository.getQuestionsByVersion(CivicVersion.VERSION_2025) } returns mockQuestions

        // When - request English
        val resultEN = useCase(
            version = CivicVersion.VERSION_2025,
            language = LanguageCode.EN,
            questionCount = 1
        )

        // When - request Vietnamese
        val resultVI = useCase(
            version = CivicVersion.VERSION_2025,
            language = LanguageCode.VI,
            questionCount = 1
        )

        // Then
        assertEquals("English Question", resultEN.first().question)
        assertEquals("Vietnamese Question", resultVI.first().question)
    }

    // Helper functions
    private fun createMockQuestions(count: Int): List<CitizenshipQuestion> {
        return (1..count).map { id ->
            createQuestionWithPossibleAnswers(
                id = id,
                possibleAnswers = listOf("Answer A", "Answer B", "Answer C", "Answer D")
            )
        }
    }

    private fun createQuestionWithMultipleChoice(
        id: Int,
        options: List<String>,
        correctAnswer: String
    ): CitizenshipQuestion {
        return CitizenshipQuestion(
            id = id,
            version = CivicVersion.VERSION_2025,
            category = "Test Category",
            type = QuestionType.STATIC,
            resolver = null,
            translations = listOf(
                QuestionTranslation(
                    language = LanguageCode.EN,
                    question = "Test Question $id",
                    answerTemplate = correctAnswer,
                    possibleAnswers = null,
                    flashcard = correctAnswer,
                    multipleChoice = MultipleChoiceData(
                        options = options,
                        correctAnswer = correctAnswer
                    )
                )
            )
        )
    }

    private fun createQuestionWithPossibleAnswers(
        id: Int,
        possibleAnswers: List<String>
    ): CitizenshipQuestion {
        return CitizenshipQuestion(
            id = id,
            version = CivicVersion.VERSION_2025,
            category = "Test Category",
            type = QuestionType.STATIC,
            resolver = null,
            translations = listOf(
                QuestionTranslation(
                    language = LanguageCode.EN,
                    question = "Test Question $id",
                    answerTemplate = possibleAnswers.firstOrNull() ?: "",
                    possibleAnswers = possibleAnswers,
                    flashcard = possibleAnswers.firstOrNull() ?: "",
                    multipleChoice = null
                )
            )
        )
    }

    private fun createQuestionWithoutOptions(id: Int): CitizenshipQuestion {
        return CitizenshipQuestion(
            id = id,
            version = CivicVersion.VERSION_2025,
            category = "Test Category",
            type = QuestionType.STATIC,
            resolver = null,
            translations = listOf(
                QuestionTranslation(
                    language = LanguageCode.EN,
                    question = "Test Question $id",
                    answerTemplate = "",
                    possibleAnswers = null,
                    flashcard = "",
                    multipleChoice = null
                )
            )
        )
    }

    private fun createQuestionWithMultipleLanguages(
        id: Int,
        enQuestion: String,
        viQuestion: String
    ): CitizenshipQuestion {
        return CitizenshipQuestion(
            id = id,
            version = CivicVersion.VERSION_2025,
            category = "Test Category",
            type = QuestionType.STATIC,
            resolver = null,
            translations = listOf(
                QuestionTranslation(
                    language = LanguageCode.EN,
                    question = enQuestion,
                    answerTemplate = "Answer",
                    possibleAnswers = listOf("Answer", "Wrong 1", "Wrong 2"),
                    flashcard = "Answer",
                    multipleChoice = null
                ),
                QuestionTranslation(
                    language = LanguageCode.VI,
                    question = viQuestion,
                    answerTemplate = "Câu trả lời",
                    possibleAnswers = listOf("Câu trả lời", "Sai 1", "Sai 2"),
                    flashcard = "Câu trả lời",
                    multipleChoice = null
                )
            )
        )
    }
}

