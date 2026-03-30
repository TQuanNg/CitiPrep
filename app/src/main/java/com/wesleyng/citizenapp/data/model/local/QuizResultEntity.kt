package com.wesleyng.citizenapp.data.model.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.wesleyng.citizenapp.data.model.enums.CivicVersion

/**
 * Entity for storing quiz results in the database
 */
@Entity(tableName = "quiz_results")
data class QuizResultEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val version: CivicVersion,
    val questionCount: Int,
    val correctAnswers: Int,
    val incorrectAnswers: Int,
    val score: Double, // percentage
    val completedAt: Long = System.currentTimeMillis()
)

