package com.wesleyng.citizenapp.domain.usecase.flashcard

import com.wesleyng.citizenapp.data.model.local.FlashcardStats
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import javax.inject.Inject

class ScheduleFlashcardsUseCase @Inject constructor() {
    companion object {
        private const val CARDS_PER_DAY = 10
        private const val MILLISECONDS_PER_DAY = 24 * 60 * 60 * 1000L
    }

    operator fun invoke(
        cards: List<Flashcard>,
        statsMap: Map<Int, FlashcardStats>
    ): List<Flashcard> {
        val now = System.currentTimeMillis()

        // Separate new cards from reviewed cards
        val (newCards, reviewedCards) = cards.partition { card ->
            statsMap[card.id] == null
        }

        // Schedule new cards with staggered due dates (10 per day)
        val scheduledNewCards = newCards.mapIndexed { index, card ->
            val daysFromNow = index / CARDS_PER_DAY
            val scheduledTime = now + (daysFromNow * MILLISECONDS_PER_DAY)
            card.copy(
                stats = FlashcardStats(
                    questionId = card.id,
                    version = card.version,
                    intervalDays = 1,
                    easeFactor = 2.5,
                    nextReviewAt = scheduledTime
                )
            )
        }

        // Combine all cards
        val allCards = scheduledNewCards + reviewedCards

        // Filter to show ONLY due cards (nextReviewAt <= now)
        val dueCards = allCards.filter { card ->
            card.stats?.nextReviewAt ?: now <= now
        }

        // Sort due cards: cards due long ago first (highest priority)
        return dueCards.sortedWith(compareBy { card ->
            card.stats?.nextReviewAt ?: now
        })
    }
}

data class Flashcard(
    val id: Int,
    val version: CivicVersion,
    val question: String,
    val answer: String,
    val stats: FlashcardStats?,
    val questionTranslations: Map<String, String> = emptyMap(), // Language code -> translated question
    val answerTranslations: Map<String, String> = emptyMap() // Language code -> translated answer
)
