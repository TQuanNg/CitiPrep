package com.wesleyng.citizenapp.domain.usecase.quiz

import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.model.enums.LanguageCode
import com.wesleyng.citizenapp.data.repository.CivicsRepository
import javax.inject.Inject

class GenerateQuizUseCase @Inject constructor(
    private val repository: CivicsRepository
) {
    suspend operator fun invoke(
        version: CivicVersion,
        language: LanguageCode,
        questionCount: Int
    ): List<QuizQuestion> {
        // Get all questions for the version
        val allQuestions = repository.getQuestionsByVersion(version)

        // Shuffle and take the requested number of questions
        val selectedQuestions = allQuestions.shuffled().take(questionCount)

        // Map to QuizQuestion with options
        return selectedQuestions.mapNotNull { question ->
            val translation = question.translations.firstOrNull { it.language == language }

            translation?.let {
                // Get multiple choice data if available, otherwise generate from possible answers
                val mcData = it.multipleChoice
                val options: List<String>
                val correctAnswer: String

                if (mcData != null) {
                    // Use pre-defined multiple choice
                    options = mcData.options.shuffled()
                    correctAnswer = mcData.correctAnswer
                } else if (!it.possibleAnswers.isNullOrEmpty()) {
                    // Generate options from possible answers
                    correctAnswer = it.possibleAnswers.first()
                    options = it.possibleAnswers.shuffled()
                } else {
                    // Skip questions without valid options
                    return@mapNotNull null
                }

                // Build translations map with all available languages
                val translationsMap = question.translations.associate { trans ->
                    trans.language to trans.question
                }

                // Build options translations map with all available languages
                val optionsTranslationsMap = question.translations.associate { trans ->
                    val opts = trans.multipleChoice?.options?.shuffled()
                        ?: trans.possibleAnswers?.shuffled()
                        ?: emptyList()
                    trans.language to opts
                }

                // Build correct answer translations map
                val correctAnswerTranslationsMap = question.translations.associate { trans ->
                    val correctAns = trans.multipleChoice?.correctAnswer
                        ?: trans.possibleAnswers?.firstOrNull()
                        ?: ""
                    trans.language to correctAns
                }

                QuizQuestion(
                    id = question.id,
                    question = it.question,
                    questionTranslations = translationsMap,
                    options = options,
                    optionsTranslations = optionsTranslationsMap,
                    correctAnswer = correctAnswer,
                    correctAnswerTranslations = correctAnswerTranslationsMap,
                    category = question.category
                )
            }
        }
    }
}

data class QuizQuestion(
    val id: Int,
    val question: String,
    val questionTranslations: Map<LanguageCode, String> = emptyMap(), // Store all language translations
    val options: List<String>,
    val optionsTranslations: Map<LanguageCode, List<String>> = emptyMap(), // Store options translations
    val correctAnswer: String,
    val correctAnswerTranslations: Map<LanguageCode, String> = emptyMap(), // Store correct answer translations
    val category: String = ""
)