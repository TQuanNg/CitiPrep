package com.wesleyng.citizenapp.data.repository

import com.wesleyng.citizenapp.data.dao.ProgressDao
import com.wesleyng.citizenapp.data.model.local.ProgressEntity
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProgressRepositoryImpl @Inject constructor(
    private val progressDao: ProgressDao
) : ProgressRepository {

    // Pure data access methods - no business logic

    override suspend fun getProgress(questionId: Int, version: CivicVersion): ProgressEntity? {
        return progressDao.getProgress(questionId, version)
    }

    override suspend fun updateProgress(progress: ProgressEntity) {
        progressDao.upsert(progress)
    }

    override fun observeAllProgress(): Flow<List<ProgressEntity>> {
        return progressDao.observeAllProgress()
    }
}

