package com.wesleyng.citizenapp.data.repository

import com.wesleyng.citizenapp.data.model.local.ProgressEntity
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import kotlinx.coroutines.flow.Flow

interface ProgressRepository {
    // Data access methods
    suspend fun getProgress(questionId: Int, version: CivicVersion): ProgressEntity?
    suspend fun updateProgress(progress: ProgressEntity)
    fun observeAllProgress(): Flow<List<ProgressEntity>>
}

data class ProgressStats(
    val totalQuestions: Int,
    val masteredCount: Int,
    val attemptedCount: Int,
    val correctAnswers: Int,
    val incorrectAnswers: Int,
    val accuracy: Double
)

