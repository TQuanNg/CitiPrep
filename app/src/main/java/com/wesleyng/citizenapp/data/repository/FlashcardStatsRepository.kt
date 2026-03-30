package com.wesleyng.citizenapp.data.repository

import com.wesleyng.citizenapp.data.model.local.FlashcardStats
import com.wesleyng.citizenapp.data.model.enums.CivicVersion

interface FlashcardStatsRepository {
    suspend fun getStats(questionId: Int, version: CivicVersion): FlashcardStats?
    suspend fun upsertStats(stats: FlashcardStats)
    suspend fun getAllStats(version: CivicVersion): List<FlashcardStats>
    suspend fun getDueCards(version: CivicVersion): List<FlashcardStats>
    suspend fun deleteCard(questionId: Int, version: CivicVersion)
}
