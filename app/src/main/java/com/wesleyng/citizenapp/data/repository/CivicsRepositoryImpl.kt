package com.wesleyng.citizenapp.data.repository

import android.content.Context
import com.wesleyng.citizenapp.data.model.CitizenshipQuestion
import com.wesleyng.citizenapp.data.model.QuestionTranslation
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.model.enums.LanguageCode
import com.wesleyng.citizenapp.data.model.enums.QuestionType
import com.wesleyng.citizenapp.data.util.parser.JsonParser
import com.wesleyng.citizenapp.data.util.resolver.DynamicAnswerResolver
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject

class CivicsRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val jsonParser: JsonParser,
    private val dynamicAnswerResolver: DynamicAnswerResolver,
    private val userPreferencesRepository: UserPreferencesRepository
): CivicsRepository {

    private val cache = mutableMapOf<CivicVersion, List<CitizenshipQuestion>>()
    private var lastResolvedZipcode: String = ""

    // ...existing code...

    override suspend fun getQuestionsByVersion(
        version: CivicVersion
    ): List<CitizenshipQuestion> {
        val cachedQuestions = cache[version]
        val currentZipcode = userPreferencesRepository.userPreferences.first().zipcode

        // If cache exists and zipcode hasn't changed, return cached
        if (cachedQuestions != null && lastResolvedZipcode == currentZipcode) {
            return cachedQuestions
        }

        return withContext(Dispatchers.IO) {
            val questions = loadQuestions(version)

            // Resolve dynamic questions
            val resolvedQuestions = questions.map { question ->
                if (question.type == QuestionType.DYNAMIC && question.resolver != null) {
                    resolveDynamicQuestion(question, currentZipcode)
                } else {
                    question
                }
            }

            lastResolvedZipcode = currentZipcode
            cache[version] = resolvedQuestions
            resolvedQuestions
        }
    }

    // ...existing code...

    /**
     * Resolve dynamic question with actual state data
     */
    private suspend fun resolveDynamicQuestion(
        question: CitizenshipQuestion,
        zipcode: String
    ): CitizenshipQuestion {
        val resolver = question.resolver ?: return question

        // Resolve translations
        val resolvedTranslations = question.translations.map { translation ->
            translation.copy(
                question = dynamicAnswerResolver.resolveTemplate(translation.question, resolver, zipcode),
                answerTemplate = dynamicAnswerResolver.resolveTemplate(translation.answerTemplate ?: "", resolver, zipcode),
                possibleAnswers = translation.possibleAnswers?.map { answer ->
                    dynamicAnswerResolver.resolveTemplate(answer, resolver, zipcode)
                } ?: emptyList(),
                flashcard = dynamicAnswerResolver.resolveTemplate(translation.flashcard ?: "", resolver, zipcode),
                multipleChoice = translation.multipleChoice?.let { mc ->
                    mc.copy(
                        options = mc.options.map { option ->
                            dynamicAnswerResolver.resolveTemplate(option, resolver, zipcode)
                        },
                        correctAnswer = dynamicAnswerResolver.resolveTemplate(mc.correctAnswer, resolver, zipcode)
                    )
                }
            )
        }

        return question.copy(translations = resolvedTranslations)
    }

    override suspend fun getAllQuestions(): List<CitizenshipQuestion> {
        return CivicVersion.values().flatMap { getQuestionsByVersion(it) }
    }

    /**
     * ============================
     *  FLASHCARD + QUIZ DETAILS
     * ============================
     *
     * Use case:
     * - When tapping a specific question
     * - When reviewing a bookmarked question
     * - When flashcard wants full question details
     */
    override suspend fun getQuestionById(
        version: CivicVersion,
        id: Int
    ): CitizenshipQuestion? {
        return getQuestionsByVersion(version).find { it.id == id }
    }

    override suspend fun getQuestionByLanguage(
        version: CivicVersion,
        language: LanguageCode
    ): List<QuestionTranslation> {
        return getQuestionsByVersion(version)
            .flatMap { it.translations }
            .filter { it.language == language }
    }

    private suspend fun loadQuestions(version: CivicVersion): List<CitizenshipQuestion> {
        val fileName = when (version) {
            CivicVersion.VERSION_2008 -> "citizenship_questions_2008.json"
            CivicVersion.VERSION_2025 -> "citizenship_questions_2025.json"
        }

        return loadJsonFromAssets(fileName)
    }

    private fun loadJsonFromAssets(fileName: String): List<CitizenshipQuestion> {
        val json = context.assets.open(fileName)
            .bufferedReader()
            .use { it.readText() }

        return jsonParser.parseQuestionData(json)
    }
}
