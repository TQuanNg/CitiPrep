package com.wesleyng.citizenapp.domain.model

/**
 * Comprehensive dashboard data for the app
 */
data class DashboardData(
    val quizStats: QuizStats,
    val flashcardStats: FlashcardStats,
    val categoryMastery: List<CategoryMastery>
)

/**
 * Overall quiz statistics
 */
data class QuizStats(
    val totalQuestions: Int,
    val attemptedQuestions: Int,
    val masteredQuestions: Int,
    val totalCorrect: Int,
    val totalIncorrect: Int,
    val overallAccuracy: Double, // Percentage 0-100
    val totalAttempts: Int
)

/**
 * Flashcard progress statistics
 */
data class FlashcardStats(
    val totalCards: Int,
    val dueCards: Int,
    val reviewedCards: Int,
    val masteryProgress: Double, // Percentage 0-100
    val averageEaseFactor: Double,
    val averageIntervalDays: Int
)

/**
 * Mastery level for each category
 */
data class CategoryMastery(
    val category: String,
    val totalQuestions: Int,
    val attemptedQuestions: Int,
    val masteredQuestions: Int,
    val correctAnswers: Int,
    val totalAnswers: Int,
    val masteryPercentage: Double // Percentage 0-100
)

