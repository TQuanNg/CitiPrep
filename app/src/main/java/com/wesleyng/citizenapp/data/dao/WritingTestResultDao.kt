package com.wesleyng.citizenapp.data.dao

import androidx.room.*
import com.wesleyng.citizenapp.data.model.local.WritingTestResultEntity
import com.wesleyng.citizenapp.data.model.enums.CivicVersion

@Dao
interface WritingTestResultDao {

    @Insert
    suspend fun insert(result: WritingTestResultEntity)

    @Query("SELECT * FROM writing_test_results WHERE version = :version ORDER BY completedAt DESC")
    suspend fun getAllResults(version: CivicVersion): List<WritingTestResultEntity>

    @Query("SELECT * FROM writing_test_results WHERE version = :version ORDER BY completedAt DESC LIMIT 1")
    suspend fun getLatestResult(version: CivicVersion): WritingTestResultEntity?

    @Query("SELECT AVG(score) FROM writing_test_results WHERE version = :version")
    suspend fun getAverageScore(version: CivicVersion): Double?

    @Query("SELECT COUNT(*) FROM writing_test_results WHERE version = :version")
    suspend fun getTotalTestsCount(version: CivicVersion): Int

    @Query("SELECT SUM(correctAnswers) FROM writing_test_results WHERE version = :version")
    suspend fun getTotalCorrectAnswers(version: CivicVersion): Int?

    @Query("SELECT SUM(incorrectAnswers) FROM writing_test_results WHERE version = :version")
    suspend fun getTotalIncorrectAnswers(version: CivicVersion): Int?

    @Query("DELETE FROM writing_test_results WHERE version = :version")
    suspend fun deleteAllResults(version: CivicVersion)

    @Query(
        """
        DELETE FROM writing_test_results
        WHERE version = :version
          AND id NOT IN (
              SELECT id FROM writing_test_results
              WHERE version = :version
              ORDER BY completedAt DESC
              LIMIT :keep
          )
        """
    )
    suspend fun pruneToLastN(version: CivicVersion, keep: Int)

    @Transaction
    suspend fun keepLast100(version: CivicVersion) {
        pruneToLastN(version, 100)
    }
}
