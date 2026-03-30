package com.wesleyng.citizenapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.wesleyng.citizenapp.data.model.local.ProgressEntity
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressDao {

    @Query("SELECT * FROM progress WHERE questionId = :id AND version = :version")
    suspend fun getProgress(id: Int, version: CivicVersion): ProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(progress: ProgressEntity)

    @Query("SELECT * FROM progress")
    fun observeAllProgress(): Flow<List<ProgressEntity>>

    @Query("SELECT * FROM progress WHERE version = :version")
    suspend fun getAllProgressByVersion(version: CivicVersion): List<ProgressEntity>

    @Query("SELECT COUNT(*) FROM progress WHERE version = :version AND mastered = 1")
    suspend fun getMasteredCount(version: CivicVersion): Int

    @Query("SELECT COUNT(*) FROM progress WHERE version = :version")
    suspend fun getAttemptedCount(version: CivicVersion): Int

    @Query("SELECT SUM(correctCount) FROM progress WHERE version = :version")
    suspend fun getTotalCorrectAnswers(version: CivicVersion): Int?

    @Query("SELECT SUM(incorrectCount) FROM progress WHERE version = :version")
    suspend fun getTotalIncorrectAnswers(version: CivicVersion): Int?
}