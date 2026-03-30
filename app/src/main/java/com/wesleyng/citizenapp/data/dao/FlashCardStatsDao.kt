package com.wesleyng.citizenapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.wesleyng.citizenapp.data.model.local.FlashcardStats
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import kotlinx.coroutines.flow.Flow

@Dao
interface FlashcardStatsDao {

    // Insert or update
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(stats: FlashcardStats)

    // Insert list (optional but useful)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(stats: List<FlashcardStats>)

    // Get stats for one question
    @Query(
        """
        SELECT * FROM flashcard_stats 
        WHERE questionId = :questionId 
        AND version = :version
        LIMIT 1
    """
    )
    suspend fun getStats(
        questionId: Int,
        version: CivicVersion
    ): FlashcardStats?

    // Get all stats (optional)
    @Query("SELECT * FROM flashcard_stats WHERE version = :version")
    suspend fun getAllStats(version: CivicVersion): List<FlashcardStats>

    // Observe all stats for real-time updates
    @Query("SELECT * FROM flashcard_stats WHERE version = :version")
    fun observeAllStats(version: CivicVersion): Flow<List<FlashcardStats>>

    // Get only cards that are DUE to review now
    @Query(
        """
        SELECT * FROM flashcard_stats 
        WHERE version = :version
        AND nextReviewAt <= :currentTime
        ORDER BY nextReviewAt ASC
    """
    )
    suspend fun getDueCards(
        version: CivicVersion,
        currentTime: Long = System.currentTimeMillis()
    ): List<FlashcardStats>

    // Update spacing after review
    @Update
    suspend fun update(stats: FlashcardStats)

    // Clear a single card (optional)
    @Query(
        """
        DELETE FROM flashcard_stats 
        WHERE questionId = :questionId 
        AND version = :version
    """
    )
    suspend fun deleteCard(
        questionId: Int,
        version: CivicVersion
    )

    // Dashboard queries
    @Query("SELECT COUNT(*) FROM flashcard_stats WHERE version = :version")
    suspend fun getTotalCardsCount(version: CivicVersion): Int

    @Query(
        """
        SELECT COUNT(*) FROM flashcard_stats 
        WHERE version = :version 
        AND nextReviewAt <= :currentTime
    """
    )
    suspend fun getDueCardsCount(version: CivicVersion, currentTime: Long): Int

    @Query("SELECT AVG(easeFactor) FROM flashcard_stats WHERE version = :version")
    suspend fun getAverageEaseFactor(version: CivicVersion): Double?

    @Query("SELECT AVG(intervalDays) FROM flashcard_stats WHERE version = :version")
    suspend fun getAverageInterval(version: CivicVersion): Double?

    // Get total count of reviewed cards (cards that have been reviewed at least once)
    @Query("SELECT COUNT(*) FROM flashcard_stats WHERE version = :version AND reviewCount > 0")
    suspend fun getTotalReviewedCards(version: CivicVersion): Int
}