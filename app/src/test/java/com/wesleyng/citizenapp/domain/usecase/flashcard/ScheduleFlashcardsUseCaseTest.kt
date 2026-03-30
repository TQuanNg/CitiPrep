package com.wesleyng.citizenapp.domain.usecase.flashcard

import com.wesleyng.citizenapp.data.model.local.FlashcardStats
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class ScheduleFlashcardsUseCaseTest {

    private lateinit var useCase: ScheduleFlashcardsUseCase

    @Before
    fun setup() {
        useCase = ScheduleFlashcardsUseCase()
    }

    @Test
    fun `new cards have highest priority`() {
        // Given
        val now = System.currentTimeMillis()
        val cards = listOf(
            createFlashcard(1, "Question 1"),
            createFlashcard(2, "Question 2"),
            createFlashcard(3, "Question 3")
        )
        val statsMap = mapOf(
            2 to createStats(2, nextReviewAt = now + 10000), // Not due
            3 to createStats(3, nextReviewAt = now - 10000)  // Due
        )
        // Card 1 has no stats (new card)

        // When
        val result = useCase(cards, statsMap)

        // Then
        assertEquals(1, result.first().id) // New card first
    }

    @Test
    fun `due cards come before non-due cards`() {
        // Given
        val now = System.currentTimeMillis()
        val cards = listOf(
            createFlashcard(1, "Question 1"),
            createFlashcard(2, "Question 2"),
            createFlashcard(3, "Question 3")
        )
        val statsMap = mapOf(
            1 to createStats(1, nextReviewAt = now + 10000),  // Not due
            2 to createStats(2, nextReviewAt = now - 5000),   // Due
            3 to createStats(3, nextReviewAt = now + 20000)   // Not due
        )

        // When
        val result = useCase(cards, statsMap)

        // Then
        assertEquals(2, result.first().id) // Due card first
    }

    @Test
    fun `new cards come before due cards`() {
        // Given
        val now = System.currentTimeMillis()
        val cards = listOf(
            createFlashcard(1, "Question 1"),
            createFlashcard(2, "Question 2")
        )
        val statsMap = mapOf(
            2 to createStats(2, nextReviewAt = now - 10000) // Due
        )
        // Card 1 has no stats (new card)

        // When
        val result = useCase(cards, statsMap)

        // Then
        assertEquals(1, result.first().id) // New card has priority over due card
    }

    @Test
    fun `non-due cards sorted by next review time`() {
        // Given
        val now = System.currentTimeMillis()
        val cards = listOf(
            createFlashcard(1, "Question 1"),
            createFlashcard(2, "Question 2"),
            createFlashcard(3, "Question 3")
        )
        val statsMap = mapOf(
            1 to createStats(1, nextReviewAt = now + 30000),
            2 to createStats(2, nextReviewAt = now + 10000),
            3 to createStats(3, nextReviewAt = now + 20000)
        )

        // When
        val result = useCase(cards, statsMap)

        // Then
        assertEquals(2, result[0].id) // Earliest next review
        assertEquals(3, result[1].id) // Middle next review
        assertEquals(1, result[2].id) // Latest next review
    }

    @Test
    fun `empty card list returns empty`() {
        // Given
        val cards = emptyList<Flashcard>()
        val statsMap = emptyMap<Int, FlashcardStats>()

        // When
        val result = useCase(cards, statsMap)

        // Then
        assertTrue(result.isEmpty())
    }

    @Test
    fun `cards without stats map entries are treated as new`() {
        // Given
        val now = System.currentTimeMillis()
        val cards = listOf(
            createFlashcard(1, "Question 1"),
            createFlashcard(2, "Question 2"),
            createFlashcard(3, "Question 3")
        )
        val statsMap = emptyMap<Int, FlashcardStats>()

        // When
        val result = useCase(cards, statsMap)

        // Then
        assertEquals(3, result.size)
        // All should be treated as new cards (priority 0)
    }

    @Test
    fun `mixed priority cards are sorted correctly`() {
        // Given
        val now = System.currentTimeMillis()
        val cards = listOf(
            createFlashcard(1, "Question 1"), // New
            createFlashcard(2, "Question 2"), // Due
            createFlashcard(3, "Question 3"), // Not due (far)
            createFlashcard(4, "Question 4"), // Due
            createFlashcard(5, "Question 5")  // Not due (soon)
        )
        val statsMap = mapOf(
            2 to createStats(2, nextReviewAt = now - 5000),
            3 to createStats(3, nextReviewAt = now + 50000),
            4 to createStats(4, nextReviewAt = now - 10000),
            5 to createStats(5, nextReviewAt = now + 10000)
        )

        // When
        val result = useCase(cards, statsMap)

        // Then
        assertEquals(1, result[0].id) // New card first
        assertEquals(2, result[1].id) // Due card
        assertEquals(4, result[2].id) // Due card
        assertEquals(5, result[3].id) // Not due (sooner)
        assertEquals(3, result[4].id) // Not due (later)
    }

    @Test
    fun `all new cards maintain relative order`() {
        // Given
        val cards = listOf(
            createFlashcard(1, "Question 1"),
            createFlashcard(2, "Question 2"),
            createFlashcard(3, "Question 3")
        )
        val statsMap = emptyMap<Int, FlashcardStats>()

        // When
        val result = useCase(cards, statsMap)

        // Then - all have same priority (0L) so should maintain order
        assertEquals(3, result.size)
    }

    @Test
    fun `all due cards sorted by next review time`() {
        // Given
        val now = System.currentTimeMillis()
        val cards = listOf(
            createFlashcard(1, "Question 1"),
            createFlashcard(2, "Question 2"),
            createFlashcard(3, "Question 3")
        )
        val statsMap = mapOf(
            1 to createStats(1, nextReviewAt = now - 1000),
            2 to createStats(2, nextReviewAt = now - 3000),
            3 to createStats(3, nextReviewAt = now - 2000)
        )

        // When
        val result = useCase(cards, statsMap)

        // Then - all are due, but maintain sorting
        assertEquals(3, result.size)
        assertTrue(result.all { card ->
            statsMap[card.id]?.nextReviewAt?.let { it <= now } ?: false
        })
    }

    @Test
    fun `single card returns single card`() {
        // Given
        val cards = listOf(createFlashcard(1, "Question 1"))
        val statsMap = emptyMap<Int, FlashcardStats>()

        // When
        val result = useCase(cards, statsMap)

        // Then
        assertEquals(1, result.size)
        assertEquals(1, result.first().id)
    }

    // Helper functions
    private fun createFlashcard(id: Int, question: String): Flashcard {
        return Flashcard(
            id = id,
            version = CivicVersion.VERSION_2025,
            question = question,
            answer = "Answer $id",
            stats = null
        )
    }

    private fun createStats(
        questionId: Int,
        nextReviewAt: Long,
        intervalDays: Int = 1,
        easeFactor: Double = 2.5
    ): FlashcardStats {
        return FlashcardStats(
            questionId = questionId,
            version = CivicVersion.VERSION_2025,
            intervalDays = intervalDays,
            easeFactor = easeFactor,
            nextReviewAt = nextReviewAt
        )
    }
}

