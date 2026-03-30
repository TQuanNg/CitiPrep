package com.wesleyng.citizenapp.domain.usecase.flashcard

import com.wesleyng.citizenapp.data.model.local.FlashcardStats
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.model.enums.ReviewQuality
import com.wesleyng.citizenapp.domain.usecase.progress.CalculateQuestionMasteryUseCase
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class UpdateFlashcardReviewUseCaseTest {

    private val calculateQuestionMastery = mockk<CalculateQuestionMasteryUseCase>()

    private lateinit var useCase: UpdateFlashcardReviewUseCase

    @Before
    fun setup() {
        // Mock the calculate mastery to return a fixed value
        every { calculateQuestionMastery.invoke(any(), any()) } returns 0.5
        useCase = UpdateFlashcardReviewUseCase(calculateQuestionMastery)
    }

    @Test
    fun `AGAIN reduces ease factor and resets interval to 1`() {
        // Given
        val initialStats = createStats(easeFactor = 2.5, intervalDays = 7)

        // When
        val result = useCase(initialStats, ReviewQuality.AGAIN)

        // Then
        assertEquals(2.25, result.easeFactor, 0.01) // 2.5 - 0.25
        assertEquals(1, result.intervalDays) // Reset to 1
        assertTrue(result.nextReviewAt > System.currentTimeMillis())
    }

    @Test
    fun `HARD reduces ease factor and resets interval to 1`() {
        // Given
        val initialStats = createStats(easeFactor = 2.5, intervalDays = 7)

        // When
        val result = useCase(initialStats, ReviewQuality.HARD)

        // Then
        assertEquals(2.35, result.easeFactor, 0.01) // 2.5 - 0.15
        assertEquals(1, result.intervalDays) // Reset to 1
    }

    @Test
    fun `GOOD maintains ease factor and increases interval`() {
        // Given
        val initialStats = createStats(easeFactor = 2.5, intervalDays = 1)

        // When
        val result = useCase(initialStats, ReviewQuality.GOOD)

        // Then
        assertEquals(2.5, result.easeFactor, 0.01) // Unchanged
        assertEquals(2, result.intervalDays) // 1 * 2.5 = 2.5 -> 2
    }

    @Test
    fun `EASY increases ease factor and interval significantly`() {
        // Given
        val initialStats = createStats(easeFactor = 2.5, intervalDays = 1)

        // When
        val result = useCase(initialStats, ReviewQuality.EASY)

        // Then
        assertEquals(2.65, result.easeFactor, 0.01) // 2.5 + 0.15
        assertEquals(3, result.intervalDays) // 1 * 2.5 * 1.3 = 3.25 -> 3
    }

    @Test
    fun `ease factor has minimum of 1_3`() {
        // Given
        val initialStats = createStats(easeFactor = 1.4, intervalDays = 1)

        // When - Select AGAIN twice to reduce below 1.3
        val result1 = useCase(initialStats, ReviewQuality.AGAIN)
        val result2 = useCase(result1, ReviewQuality.AGAIN)

        // Then - should not go below 1.3
        assertTrue(result2.easeFactor >= 1.3)
    }

    @Test
    fun `interval cannot be less than 1`() {
        // Given
        val initialStats = createStats(easeFactor = 1.3, intervalDays = 1)

        // When
        val result = useCase(initialStats, ReviewQuality.GOOD)

        // Then
        assertTrue(result.intervalDays >= 1)
    }

    @Test
    fun `nextReviewAt is calculated correctly for 1 day interval`() {
        // Given
        val now = System.currentTimeMillis()
        val initialStats = createStats(easeFactor = 2.5, intervalDays = 7)

        // When
        val result = useCase(initialStats, ReviewQuality.AGAIN)

        // Then
        val expectedNextReview = now + 1 * 24L * 60 * 60 * 1000 // 1 day
        val tolerance = 1000L // 1 second tolerance
        assertTrue(Math.abs(result.nextReviewAt - expectedNextReview) < tolerance)
    }

    @Test
    fun `nextReviewAt is calculated correctly for multiple days`() {
        // Given
        val now = System.currentTimeMillis()
        val initialStats = createStats(easeFactor = 2.0, intervalDays = 2)

        // When
        val result = useCase(initialStats, ReviewQuality.GOOD)

        // Then
        // interval = 2 * 2.0 = 4 days
        val expectedNextReview = now + 4 * 24L * 60 * 60 * 1000
        val tolerance = 1000L // 1 second tolerance
        assertTrue(Math.abs(result.nextReviewAt - expectedNextReview) < tolerance)
    }

    @Test
    fun `progressive learning increases interval geometrically`() {
        // Given
        var stats = createStats(easeFactor = 2.5, intervalDays = 1)

        // When - Review as GOOD multiple times
        stats = useCase(stats, ReviewQuality.GOOD) // Day 1 -> ~2
        stats = useCase(stats, ReviewQuality.GOOD) // Day 2 -> ~5
        stats = useCase(stats, ReviewQuality.GOOD) // Day 5 -> ~12

        // Then - interval should increase significantly
        assertTrue(stats.intervalDays > 10)
    }

    @Test
    fun `forgetting and relearning pattern`() {
        // Given
        var stats = createStats(easeFactor = 2.5, intervalDays = 10)

        // When - Forget the card
        stats = useCase(stats, ReviewQuality.AGAIN)

        // Then - should reset
        assertEquals(1, stats.intervalDays)
        assertTrue(stats.easeFactor < 2.5)

        // When - Relearn
        stats = useCase(stats, ReviewQuality.GOOD)
        stats = useCase(stats, ReviewQuality.GOOD)

        // Then - should build back up
        assertTrue(stats.intervalDays > 1)
    }

    @Test
    fun `EASY accelerates learning`() {
        // Given
        val statsGood = createStats(easeFactor = 2.5, intervalDays = 2)
        val statsEasy = createStats(easeFactor = 2.5, intervalDays = 2)

        // When
        val resultGood = useCase(statsGood, ReviewQuality.GOOD)
        val resultEasy = useCase(statsEasy, ReviewQuality.EASY)

        // Then - EASY should have longer interval and higher ease
        assertTrue(resultEasy.intervalDays > resultGood.intervalDays)
        assertTrue(resultEasy.easeFactor > resultGood.easeFactor)
    }

    @Test
    fun `multiple HARD reviews gradually decrease ease`() {
        // Given
        var stats = createStats(easeFactor = 2.5, intervalDays = 5)

        // When
        stats = useCase(stats, ReviewQuality.HARD)
        val easeAfterFirst = stats.easeFactor
        stats = useCase(stats, ReviewQuality.HARD)
        val easeAfterSecond = stats.easeFactor

        // Then
        assertTrue(easeAfterFirst < 2.5)
        assertTrue(easeAfterSecond < easeAfterFirst)
        assertTrue(easeAfterSecond >= 1.3) // Still respects minimum
    }

    @Test
    fun `stats retain original questionId and version`() {
        // Given
        val initialStats = FlashcardStats(
            questionId = 42,
            version = CivicVersion.VERSION_2008,
            intervalDays = 1,
            easeFactor = 2.5,
            nextReviewAt = System.currentTimeMillis()
        )

        // When
        val result = useCase(initialStats, ReviewQuality.GOOD)

        // Then
        assertEquals(42, result.questionId)
        assertEquals(CivicVersion.VERSION_2008, result.version)
    }

    @Test
    fun `extreme interval stays reasonable with EASY`() {
        // Given
        var stats = createStats(easeFactor = 2.5, intervalDays = 1)

        // When - Mark as EASY many times
        repeat(10) {
            stats = useCase(stats, ReviewQuality.EASY)
        }

        // Then - should have very long interval but still reasonable
        assertTrue(stats.intervalDays > 100)
        assertTrue(stats.easeFactor > 3.0)
    }

    @Test
    fun `new card starts with sensible defaults`() {
        // Given
        val newStats = createStats(easeFactor = 2.5, intervalDays = 1)

        // When - First review as GOOD
        val result = useCase(newStats, ReviewQuality.GOOD)

        // Then
        assertEquals(2, result.intervalDays) // Should be 2-3 days
        assertEquals(2.5, result.easeFactor, 0.01)
    }

    // Helper function
    private fun createStats(
        questionId: Int = 1,
        version: CivicVersion = CivicVersion.VERSION_2025,
        easeFactor: Double = 2.5,
        intervalDays: Int = 1
    ): FlashcardStats {
        return FlashcardStats(
            questionId = questionId,
            version = version,
            intervalDays = intervalDays,
            easeFactor = easeFactor,
            nextReviewAt = System.currentTimeMillis()
        )
    }
}

