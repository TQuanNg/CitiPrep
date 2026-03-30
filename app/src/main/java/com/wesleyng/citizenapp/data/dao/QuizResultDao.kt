package com.wesleyng.citizenapp.data.dao

import androidx.room.*
import com.wesleyng.citizenapp.data.model.local.QuizResultEntity
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import kotlinx.coroutines.flow.Flow

@Dao
interface QuizResultDao {

    @Insert
    suspend fun insert(result: QuizResultEntity)

    @Query("SELECT * FROM quiz_results WHERE version = :version ORDER BY completedAt DESC")
    suspend fun getAllResults(version: CivicVersion): List<QuizResultEntity>

    @Query("SELECT * FROM quiz_results WHERE version = :version ORDER BY completedAt DESC LIMIT 1")
    suspend fun getLatestResult(version: CivicVersion): QuizResultEntity?

    @Query("SELECT AVG(score) FROM quiz_results WHERE version = :version")
    suspend fun getAverageScore(version: CivicVersion): Double?

    @Query("SELECT COUNT(*) FROM quiz_results WHERE version = :version")
    suspend fun getTotalQuizzesCount(version: CivicVersion): Int

    @Query("SELECT SUM(correctAnswers) FROM quiz_results WHERE version = :version")
    suspend fun getTotalCorrectAnswers(version: CivicVersion): Int?

    @Query("SELECT SUM(incorrectAnswers) FROM quiz_results WHERE version = :version")
    suspend fun getTotalIncorrectAnswers(version: CivicVersion): Int?

    @Query("DELETE FROM quiz_results WHERE version = :version")
    suspend fun deleteAllResults(version: CivicVersion)

    @Query(
        """
        DELETE FROM quiz_results
        WHERE version = :version
          AND id NOT IN (
              SELECT id FROM quiz_results
              WHERE version = :version
              ORDER BY completedAt DESC
              LIMIT :keep
          )
        """
    )
    suspend fun pruneToLastN(version: CivicVersion, keep: Int)

    @Transaction
    suspend fun keepLast200(version: CivicVersion) {
        pruneToLastN(version, 200)
    }

    // ...existing code...

    @Query("SELECT * FROM quiz_results WHERE version = :version ORDER BY completedAt DESC")
    fun observeAllResults(version: CivicVersion): Flow<List<QuizResultEntity>>
}
