package com.wesleyng.citizenapp.domain.usecase.dictionary

import com.wesleyng.citizenapp.data.model.QuestionVocab
import com.wesleyng.citizenapp.data.model.WritingVocab
import com.wesleyng.citizenapp.data.repository.DictionaryRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class GetDictionaryUseCaseTest {

    private lateinit var repository: DictionaryRepository
    private lateinit var useCase: GetDictionaryUseCase

    @Before
    fun setup() {
        repository = mockk()
        useCase = GetDictionaryUseCase(repository)
    }

    @Test
    fun `invoke returns vocabulary data from repository`() = runTest {
        // Given
        val writingVocab = listOf(
            WritingVocab(
                id = 1,
                word = "president",
                translation = "tổng thống",
                category = "Government",
                categoryTranslation = "Chính phủ"
            ),
            WritingVocab(
                id = 2,
                word = "freedom",
                translation = "tự do",
                category = "Rights",
                categoryTranslation = "Quyền"
            )
        )
        val questionVocab = listOf(
            QuestionVocab(
                id = 1,
                en = "Congress",
                vi = "Quốc hội",
                category = "Government"
            ),
            QuestionVocab(
                id = 2,
                en = "Senate",
                vi = "Thượng viện",
                category = "Government"
            )
        )
        coEvery { repository.getAllWritingVocab() } returns writingVocab
        coEvery { repository.getAllQuestionVocab() } returns questionVocab

        // When
        val result = useCase()

        // Then
        assertEquals(writingVocab, result.writingVocab)
        assertEquals(questionVocab, result.questionVocab)
        coVerify(exactly = 1) { repository.getAllWritingVocab() }
        coVerify(exactly = 1) { repository.getAllQuestionVocab() }
    }

    @Test
    fun `invoke returns empty lists when no vocabulary`() = runTest {
        // Given
        coEvery { repository.getAllWritingVocab() } returns emptyList()
        coEvery { repository.getAllQuestionVocab() } returns emptyList()

        // When
        val result = useCase()

        // Then
        assertTrue(result.writingVocab.isEmpty())
        assertTrue(result.questionVocab.isEmpty())
    }

    @Test
    fun `invoke combines both vocabulary types`() = runTest {
        // Given
        val writingVocab = listOf(
            WritingVocab(
                id = 1,
                word = "word1",
                translation = "từ 1",
                category = "Category1",
                categoryTranslation = "Thể loại 1"
            )
        )
        val questionVocab = listOf(
            QuestionVocab(
                id = 1,
                en = "word2",
                vi = "từ 2",
                category = "Category2"
            )
        )
        coEvery { repository.getAllWritingVocab() } returns writingVocab
        coEvery { repository.getAllQuestionVocab() } returns questionVocab

        // When
        val result = useCase()

        // Then
        assertEquals(1, result.writingVocab.size)
        assertEquals(1, result.questionVocab.size)
    }

    @Test
    fun `invoke handles large vocabulary lists`() = runTest {
        // Given
        val writingVocab = (1..100).map { id ->
            WritingVocab(
                id = id,
                word = "word$id",
                translation = "từ $id",
                category = "Category$id",
                categoryTranslation = "Thể loại $id"
            )
        }
        val questionVocab = (1..50).map { id ->
            QuestionVocab(
                id = id,
                en = "word$id",
                vi = "từ $id",
                category = "Category$id"
            )
        }
        coEvery { repository.getAllWritingVocab() } returns writingVocab
        coEvery { repository.getAllQuestionVocab() } returns questionVocab

        // When
        val result = useCase()

        // Then
        assertEquals(100, result.writingVocab.size)
        assertEquals(50, result.questionVocab.size)
    }
}

