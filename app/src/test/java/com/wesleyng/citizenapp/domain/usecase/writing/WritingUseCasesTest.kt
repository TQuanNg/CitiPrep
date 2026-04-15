package com.wesleyng.citizenapp.domain.usecase.writing

import com.wesleyng.citizenapp.data.model.WritingTestSentence
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.model.local.WritingTestResultEntity
import com.wesleyng.citizenapp.data.repository.UserPreferencesRepository
import com.wesleyng.citizenapp.data.repository.WritingTestRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class GenerateWritingTestUseCaseTest {

    private lateinit var repository: WritingTestRepository
    private lateinit var useCase: GenerateWritingTestUseCase

    @Before
    fun setup() {
        repository = mockk()
        useCase = GenerateWritingTestUseCase(repository)
    }

    @Test
    fun `invoke returns correct number of sentences`() = runTest {
        // Given
        val mockSentences = createMockSentences(10)
        coEvery { repository.getRandomSentences(10) } returns mockSentences

        // When
        val result = useCase(10)

        // Then
        assertEquals(10, result.size)
        coVerify(exactly = 1) { repository.getRandomSentences(10) }
    }

    @Test
    fun `invoke with different counts`() = runTest {
        // Given
        val sentences20 = createMockSentences(20)
        val sentences5 = createMockSentences(5)
        coEvery { repository.getRandomSentences(20) } returns sentences20
        coEvery { repository.getRandomSentences(5) } returns sentences5

        // When
        val result20 = useCase(20)
        val result5 = useCase(5)

        // Then
        assertEquals(20, result20.size)
        assertEquals(5, result5.size)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `invoke throws exception for zero count`() = runTest {
        // When/Then
        useCase(0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `invoke throws exception for negative count`() = runTest {
        // When/Then
        useCase(-1)
    }

    @Test
    fun `invoke handles empty repository result`() = runTest {
        // Given
        coEvery { repository.getRandomSentences(10) } returns emptyList()

        // When
        val result = useCase(10)

        // Then
        assertTrue(result.isEmpty())
    }

    private fun createMockSentences(count: Int): List<WritingTestSentence> {
        return (1..count).map { id ->
            WritingTestSentence(
                id = id,
                en = "Sentence $id",
                vn = "Câu $id"
            )
        }
    }
}

class SaveWritingTestResultUseCaseTest {

    private lateinit var repository: WritingTestRepository
    private lateinit var userPreferencesRepository: UserPreferencesRepository
    private lateinit var useCase: SaveWritingTestResultUseCase

    @Before
    fun setup() {
        repository = mockk(relaxed = true)
        userPreferencesRepository = mockk(relaxed = true)
        useCase = SaveWritingTestResultUseCase(repository, userPreferencesRepository)
    }

    @Test
    fun `invoke saves result to repository`() = runTest {
        // Given
        val version = CivicVersion.VERSION_2025
        val questionCount = 10
        val correctAnswers = 8
        val incorrectAnswers = 2
        val timeSpentSeconds = 300
        val resultSlot = slot<WritingTestResultEntity>()
        coEvery { repository.saveTestResult(capture(resultSlot)) } returns Unit

        // When
        useCase(version, questionCount, correctAnswers, incorrectAnswers, timeSpentSeconds)

        // Then
        coVerify(exactly = 1) { repository.saveTestResult(any()) }
        coVerify(exactly = 1) { userPreferencesRepository.markWritingCompletedToday() }
        val capturedResult = resultSlot.captured
        assertEquals(version, capturedResult.version)
        assertEquals(questionCount, capturedResult.questionCount)
        assertEquals(correctAnswers, capturedResult.correctAnswers)
        assertEquals(incorrectAnswers, capturedResult.incorrectAnswers)
        assertEquals(80.0, capturedResult.score, 0.01)
        assertEquals(timeSpentSeconds, capturedResult.timeSpentSeconds)
    }

    @Test
    fun `invoke saves perfect score`() = runTest {
        // Given
        val resultSlot = slot<WritingTestResultEntity>()
        coEvery { repository.saveTestResult(capture(resultSlot)) } returns Unit

        // When
        useCase(CivicVersion.VERSION_2025, 10, 10, 0, 300)

        // Then
        coVerify(exactly = 1) { repository.saveTestResult(any()) }
        assertEquals(100.0, resultSlot.captured.score, 0.01)
    }

    @Test
    fun `invoke saves zero score`() = runTest {
        // Given
        val resultSlot = slot<WritingTestResultEntity>()
        coEvery { repository.saveTestResult(capture(resultSlot)) } returns Unit

        // When
        useCase(CivicVersion.VERSION_2025, 10, 0, 10, 300)

        // Then
        coVerify(exactly = 1) { repository.saveTestResult(any()) }
        assertEquals(0.0, resultSlot.captured.score, 0.01)
    }
}

class GetWritingTestStatsUseCaseTest {

    private lateinit var repository: WritingTestRepository
    private lateinit var useCase: GetWritingTestStatsUseCase

    @Before
    fun setup() {
        repository = mockk()
        useCase = GetWritingTestStatsUseCase(repository)
    }

    @Test
    fun `invoke returns stats from repository`() = runTest {
        // Given
        val version = CivicVersion.VERSION_2025
        val expectedResults = listOf(
            WritingTestResultEntity(
                id = 1,
                version = version,
                questionCount = 10,
                correctAnswers = 8,
                incorrectAnswers = 2,
                score = 80.0,
                timeSpentSeconds = 300,
                completedAt = System.currentTimeMillis()
            ),
            WritingTestResultEntity(
                id = 2,
                version = version,
                questionCount = 10,
                correctAnswers = 9,
                incorrectAnswers = 1,
                score = 90.0,
                timeSpentSeconds = 250,
                completedAt = System.currentTimeMillis()
            )
        )
        coEvery { repository.getTotalTestsCount(version) } returns 2
        coEvery { repository.getAverageScore(version) } returns 85.0
        coEvery { repository.getLatestResult(version) } returns expectedResults.last()
        coEvery { repository.getAllResults(version) } returns expectedResults

        // When
        val result = useCase(version)

        // Then
        assertEquals(2, result.totalTests)
        assertEquals(85.0, result.averageScore, 0.01)
        assertEquals(90.0, result.bestScore, 0.01)
        assertEquals(2, result.allResults.size)
        coVerify(exactly = 1) { repository.getAllResults(version) }
    }

    @Test
    fun `invoke returns empty stats when no results`() = runTest {
        // Given
        val version = CivicVersion.VERSION_2025
        coEvery { repository.getTotalTestsCount(version) } returns 0
        coEvery { repository.getAverageScore(version) } returns 0.0
        coEvery { repository.getLatestResult(version) } returns null
        coEvery { repository.getAllResults(version) } returns emptyList()

        // When
        val result = useCase(version)

        // Then
        assertEquals(0, result.totalTests)
        assertEquals(0.0, result.averageScore, 0.01)
        assertNull(result.latestResult)
        assertTrue(result.allResults.isEmpty())
    }

    @Test
    fun `invoke handles multiple results`() = runTest {
        // Given
        val version = CivicVersion.VERSION_2025
        val results = (1..5).map { id ->
            WritingTestResultEntity(
                id = id,
                version = version,
                questionCount = 10,
                correctAnswers = 6 + id,
                incorrectAnswers = 4 - id,
                score = (60.0 + id * 10),
                timeSpentSeconds = 300,
                completedAt = System.currentTimeMillis() - (id * 1000L)
            )
        }
        coEvery { repository.getTotalTestsCount(version) } returns 5
        coEvery { repository.getAverageScore(version) } returns 80.0
        coEvery { repository.getLatestResult(version) } returns results.first()
        coEvery { repository.getAllResults(version) } returns results

        // When
        val result = useCase(version)

        // Then
        assertEquals(5, result.totalTests)
        assertEquals(5, result.allResults.size)
        assertEquals(110.0, result.bestScore, 0.01)
    }
}
