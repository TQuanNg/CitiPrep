package com.wesleyng.citizenapp.data.model.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.wesleyng.citizenapp.data.model.enums.CivicVersion

/**
 * Entity for storing writing test results in the database
 */
@Entity(tableName = "writing_test_results")
data class WritingTestResultEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val version: CivicVersion,
    val questionCount: Int,
    val correctAnswers: Int,
    val incorrectAnswers: Int,
    val score: Double, // percentage
    val timeSpentSeconds: Int,
    val completedAt: Long = System.currentTimeMillis()
)

