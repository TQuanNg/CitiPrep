package com.wesleyng.citizenapp.data.model.local

import androidx.room.Entity
import com.wesleyng.citizenapp.data.model.enums.CivicVersion

@Entity(
    tableName = "flashcard_stats",
    primaryKeys = ["questionId", "version"]
)
data class FlashcardStats(
    val questionId: Int,
    val version: CivicVersion,
    val intervalDays: Int = 1,
    val easeFactor: Double = 2.5,
    val nextReviewAt: Long = System.currentTimeMillis(),
    val reviewCount: Int = 0, // Total times reviewed
    val level: Int = 1, // Flashcard level: 1-4
    val masteryScore: Double = 0.0 // Per-question mastery: 0.0 to 1.0
)
