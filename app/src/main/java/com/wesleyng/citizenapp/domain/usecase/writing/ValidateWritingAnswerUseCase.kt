package com.wesleyng.citizenapp.domain.usecase.writing

import javax.inject.Inject

/**
 * Use case to validate user's written answer against correct answer
 */
class ValidateWritingAnswerUseCase @Inject constructor() {

    /**
     * Validate a writing answer with flexible matching
     * @param userAnswer The answer written by the user
     * @param correctAnswer The correct answer
     * @return ValidationResult with isCorrect flag and similarity score
     */
    operator fun invoke(userAnswer: String, correctAnswer: String): ValidationResult {
        if (userAnswer.isBlank()) {
            return ValidationResult(
                isCorrect = false,
                similarityScore = 0.0,
                feedback = "Answer is empty"
            )
        }

        // Normalize both answers for comparison
        val normalizedUser = normalizeText(userAnswer)
        val normalizedCorrect = normalizeText(correctAnswer)

        // Exact match (case-insensitive, punctuation-insensitive)
        if (normalizedUser == normalizedCorrect) {
            return ValidationResult(
                isCorrect = true,
                similarityScore = 1.0,
                feedback = "Perfect!"
            )
        }

        // Calculate similarity score
        val similarity = calculateSimilarity(normalizedUser, normalizedCorrect)

        // Consider it correct if similarity is above threshold (90%)
        val isCorrect = similarity >= 0.9

        val feedback = when {
            similarity >= 0.9 -> "Excellent!"
            similarity >= 0.7 -> "Good, but check your spelling"
            similarity >= 0.5 -> "Close, but needs improvement"
            else -> "Incorrect, please try again"
        }

        return ValidationResult(
            isCorrect = isCorrect,
            similarityScore = similarity,
            feedback = feedback
        )
    }

    /**
     * Normalize text by removing extra spaces, converting to lowercase,
     * and removing punctuation
     */
    private fun normalizeText(text: String): String {
        return text.trim()
            .lowercase()
            .replace(Regex("[.,!?;:]"), "") // Remove punctuation
            .replace(Regex("\\s+"), " ") // Replace multiple spaces with single space
    }

    /**
     * Calculate similarity between two strings using Levenshtein distance
     */
    private fun calculateSimilarity(s1: String, s2: String): Double {
        val longer = if (s1.length > s2.length) s1 else s2
        val shorter = if (s1.length > s2.length) s2 else s1

        if (longer.isEmpty()) return 1.0

        val editDistance = levenshteinDistance(longer, shorter)
        return (longer.length - editDistance).toDouble() / longer.length
    }

    /**
     * Calculate Levenshtein distance between two strings
     */
    private fun levenshteinDistance(s1: String, s2: String): Int {
        val costs = IntArray(s2.length + 1)
        for (i in 0..s1.length) {
            var lastValue = i
            for (j in 0..s2.length) {
                if (i == 0) {
                    costs[j] = j
                } else if (j > 0) {
                    var newValue = costs[j - 1]
                    if (s1[i - 1] != s2[j - 1]) {
                        newValue = minOf(
                            minOf(newValue, lastValue),
                            costs[j]
                        ) + 1
                    }
                    costs[j - 1] = lastValue
                    lastValue = newValue
                }
            }
            if (i > 0) {
                costs[s2.length] = lastValue
            }
        }
        return costs[s2.length]
    }
}

/**
 * Result of answer validation
 */
data class ValidationResult(
    val isCorrect: Boolean,
    val similarityScore: Double,
    val feedback: String
)

