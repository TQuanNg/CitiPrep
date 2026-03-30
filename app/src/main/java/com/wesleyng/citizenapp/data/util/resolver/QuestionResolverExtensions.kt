package com.wesleyng.citizenapp.data.util.resolver

import com.wesleyng.citizenapp.data.model.CitizenshipQuestion
import com.wesleyng.citizenapp.data.model.QuestionTranslation
import com.wesleyng.citizenapp.data.model.enums.QuestionType

/**
 * Extension functions to help resolve dynamic questions
 */

/**
 * Resolve a dynamic question translation based on user's zipcode
 * @param zipcode User's zipcode
 * @param resolver DynamicAnswerResolver instance
 * @return Resolved QuestionTranslation with placeholders replaced
 */
suspend fun QuestionTranslation.resolveDynamic(
    question: CitizenshipQuestion,
    zipcode: String,
    resolver: DynamicAnswerResolver
): QuestionTranslation {
    if (question.type != QuestionType.DYNAMIC || question.resolver == null) {
        return this
    }

    return this.copy(
        question = resolver.resolveTemplate(this.question, question.resolver, zipcode),
        answerTemplate = this.answerTemplate?.let {
            resolver.resolveTemplate(it, question.resolver, zipcode)
        },
        possibleAnswers = this.possibleAnswers?.map {
            resolver.resolveTemplate(it, question.resolver, zipcode)
        },
        flashcard = this.flashcard?.let {
            resolver.resolveTemplate(it, question.resolver, zipcode)
        },
        multipleChoice = this.multipleChoice?.let { mc ->
            mc.copy(
                options = mc.options.map { option ->
                    resolver.resolveTemplate(option, question.resolver, zipcode)
                },
                correctAnswer = resolver.resolveTemplate(mc.correctAnswer, question.resolver, zipcode)
            )
        }
    )
}

/**
 * Get resolved translation for a specific language
 * @param languageCode Language code to get translation for
 * @param zipcode User's zipcode for dynamic resolution
 * @param resolver DynamicAnswerResolver instance
 * @return Resolved QuestionTranslation or null if not found
 */
suspend fun CitizenshipQuestion.getResolvedTranslation(
    languageCode: com.wesleyng.citizenapp.data.model.enums.LanguageCode,
    zipcode: String,
    resolver: DynamicAnswerResolver
): QuestionTranslation? {
    val translation = this.translations.find { it.language == languageCode } ?: return null
    return translation.resolveDynamic(this, zipcode, resolver)
}

/**
 * Get all translations resolved with dynamic data
 * @param zipcode User's zipcode for dynamic resolution
 * @param resolver DynamicAnswerResolver instance
 * @return List of resolved QuestionTranslations
 */
suspend fun CitizenshipQuestion.getResolvedTranslations(
    zipcode: String,
    resolver: DynamicAnswerResolver
): List<QuestionTranslation> {
    return this.translations.map { translation ->
        translation.resolveDynamic(this, zipcode, resolver)
    }
}

