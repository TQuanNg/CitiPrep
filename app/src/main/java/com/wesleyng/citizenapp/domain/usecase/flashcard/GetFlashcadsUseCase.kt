package com.wesleyng.citizenapp.domain.usecase.flashcard

import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.model.enums.LanguageCode
import com.wesleyng.citizenapp.data.repository.CivicsRepository
import com.wesleyng.citizenapp.data.repository.FlashcardStatsRepository
import javax.inject.Inject

class GetFlashcadsUseCase @Inject constructor(
    private val civicsRepository: CivicsRepository,
    private val statsRepository: FlashcardStatsRepository,
    private val scheduleFlashcards: ScheduleFlashcardsUseCase,
) {
    suspend operator fun invoke(
        version: CivicVersion,
        language: LanguageCode
    ): List<Flashcard> {
        // Get all questions for the version
        val questions = civicsRepository.getQuestionsByVersion(version)
        
        // Get all stats for this version
        val stats = statsRepository.getAllStats(version)
        val statsMap = stats.associateBy { it.questionId }

        // Map questions to flashcards with their stats
        val cards = questions.mapNotNull { question ->
            // Get translation for the selected language
            val translation = question.translations.firstOrNull { it.language == language }
            
            if (translation != null) {
                // Collect all translations for this question
                val questionTranslationMap = question.translations.associate { trans ->
                    trans.language.name to trans.question
                }
                val answerTranslationMap = question.translations.associate { trans ->
                    trans.language.name to (trans.flashcard ?: trans.answerTemplate ?: "")
                }

                Flashcard(
                    id = question.id,
                    version = version,
                    question = translation.question,
                    answer = translation.flashcard ?: translation.answerTemplate ?: "",
                    stats = statsMap[question.id],
                    questionTranslations = questionTranslationMap,
                    answerTranslations = answerTranslationMap
                )
            } else {
                null
            }
        }

        // Schedule/sort the cards based on their review status
        val scheduledCards = scheduleFlashcards(cards, statsMap)

        // Persist any new stats that were created during scheduling
        scheduledCards.forEach { card ->
            if (card.stats != null && !statsMap.containsKey(card.id)) {
                // This is a new card with newly assigned stats, persist it
                statsRepository.upsertStats(card.stats)
            }
        }

        return scheduledCards
    }
}
