package com.wesleyng.citizenapp.data.model.local

import androidx.room.Entity
import com.wesleyng.citizenapp.data.model.enums.CivicVersion

@Entity(
    tableName = "progress",
    primaryKeys = ["questionId", "version"]
)
data class ProgressEntity(
    val questionId: Int,
    val version: CivicVersion,
    val mastered: Boolean = false,
    val correctCount: Int = 0,
    val incorrectCount: Int = 0,
    val lastReviewedAt: Long? = null,
    val writingCorrectCount: Int = 0, // Writing test correct answers
    val writingIncorrectCount: Int = 0, // Writing test incorrect answers
    val masteryScore: Double = 0.0 // Per-question mastery: 0.0 to 1.0
)
