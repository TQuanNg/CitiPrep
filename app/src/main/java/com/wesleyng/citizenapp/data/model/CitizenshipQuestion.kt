package com.wesleyng.citizenapp.data.model

import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.model.enums.LanguageCode
import com.wesleyng.citizenapp.data.model.enums.QuestionType
import com.wesleyng.citizenapp.data.model.enums.Resolver

/**
 * Data class representing the JSON structure of citizenship questions
 */
data class CitizenshipQuestion(
    val id: Int,
    val version: CivicVersion,
    val category: String,
    val type: QuestionType,
    val resolver: Resolver? = null,
    val translations: List<QuestionTranslation>
)

data class QuestionTranslation(
    val language: LanguageCode,
    val question: String,
    val answerTemplate: String?,
    val possibleAnswers: List<String>?,
    val flashcard: String?,
    val multipleChoice: MultipleChoiceData?
)

data class MultipleChoiceData(
    val options: List<String>,
    val correctAnswer: String
)

