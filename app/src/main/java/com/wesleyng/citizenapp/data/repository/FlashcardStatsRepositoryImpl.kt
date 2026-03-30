package com.wesleyng.citizenapp.data.repository

import com.wesleyng.citizenapp.data.dao.FlashcardStatsDao
import com.wesleyng.citizenapp.data.model.local.FlashcardStats
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FlashcardStatsRepositoryImpl @Inject constructor(
    private val flashcardStatsDao: FlashcardStatsDao
) : FlashcardStatsRepository {

    override suspend fun getStats(questionId: Int, version: CivicVersion): FlashcardStats? {
        return flashcardStatsDao.getStats(questionId, version)
    }

    override suspend fun upsertStats(stats: FlashcardStats) {
        flashcardStatsDao.upsert(stats)
    }

    override suspend fun getAllStats(version: CivicVersion): List<FlashcardStats> {
        return flashcardStatsDao.getAllStats(version)
    }

    override suspend fun getDueCards(version: CivicVersion): List<FlashcardStats> {
        return flashcardStatsDao.getDueCards(version)
    }

    override suspend fun deleteCard(questionId: Int, version: CivicVersion) {
        flashcardStatsDao.deleteCard(questionId, version)
    }
}

