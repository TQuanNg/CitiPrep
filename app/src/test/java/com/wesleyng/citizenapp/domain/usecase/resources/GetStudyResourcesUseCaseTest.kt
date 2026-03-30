package com.wesleyng.citizenapp.domain.usecase.resources

import com.wesleyng.citizenapp.data.model.QuestionTranslation
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.model.enums.LanguageCode
import com.wesleyng.citizenapp.data.repository.CivicsRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class GetStudyResourcesUseCaseTest {

    private lateinit var repository: CivicsRepository
    private lateinit var useCase: GetStudyResourcesUseCase

    @Before
    fun setup() {
        repository = mockk()
        useCase = GetStudyResourcesUseCase(repository)
    }

    @Test
    fun `invoke returns questions for English language`() = runTest {
        // Given
        val expectedTranslations = listOf(
            createTranslation(LanguageCode.EN, "Question 1", "Answer 1"),
            createTranslation(LanguageCode.EN, "Question 2", "Answer 2")
        )
        coEvery {
            repository.getQuestionByLanguage(CivicVersion.VERSION_2025, LanguageCode.EN)
        } returns expectedTranslations

        // When
        val result = useCase(CivicVersion.VERSION_2025, LanguageCode.EN)

        // Then
        assertEquals(expectedTranslations, result)
        coVerify(exactly = 1) {
            repository.getQuestionByLanguage(CivicVersion.VERSION_2025, LanguageCode.EN)
        }
    }

    @Test
    fun `invoke returns questions for Vietnamese language`() = runTest {
        // Given
        val expectedTranslations = listOf(
            createTranslation(LanguageCode.VI, "Câu hỏi 1", "Câu trả lời 1"),
            createTranslation(LanguageCode.VI, "Câu hỏi 2", "Câu trả lời 2")
        )
        coEvery {
            repository.getQuestionByLanguage(CivicVersion.VERSION_2025, LanguageCode.VI)
        } returns expectedTranslations

        // When
        val result = useCase(CivicVersion.VERSION_2025, LanguageCode.VI)

        // Then
        assertEquals(expectedTranslations, result)
    }

    @Test
    fun `invoke works with VERSION_2008`() = runTest {
        // Given
        val expectedTranslations = listOf(
            createTranslation(LanguageCode.EN, "Question 1", "Answer 1")
        )
        coEvery {
            repository.getQuestionByLanguage(CivicVersion.VERSION_2008, LanguageCode.EN)
        } returns expectedTranslations

        // When
        val result = useCase(CivicVersion.VERSION_2008, LanguageCode.EN)

        // Then
        assertEquals(expectedTranslations, result)
        coVerify(exactly = 1) {
            repository.getQuestionByLanguage(CivicVersion.VERSION_2008, LanguageCode.EN)
        }
    }

    @Test
    fun `invoke returns empty list when no questions`() = runTest {
        // Given
        coEvery {
            repository.getQuestionByLanguage(CivicVersion.VERSION_2025, LanguageCode.EN)
        } returns emptyList()

        // When
        val result = useCase(CivicVersion.VERSION_2025, LanguageCode.EN)

        // Then
        assertTrue(result.isEmpty())
    }

    @Test
    fun `invoke returns large list of translations`() = runTest {
        // Given
        val expectedTranslations = (1..100).map { id ->
            createTranslation(LanguageCode.EN, "Question $id", "Answer $id")
        }
        coEvery {
            repository.getQuestionByLanguage(CivicVersion.VERSION_2025, LanguageCode.EN)
        } returns expectedTranslations

        // When
        val result = useCase(CivicVersion.VERSION_2025, LanguageCode.EN)

        // Then
        assertEquals(100, result.size)
    }

    // Helper function
    private fun createTranslation(
        language: LanguageCode,
        question: String,
        answer: String
    ): QuestionTranslation {
        return QuestionTranslation(
            language = language,
            question = question,
            answerTemplate = answer,
            possibleAnswers = listOf(answer),
            flashcard = answer,
            multipleChoice = null
        )
    }
}

