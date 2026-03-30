package com.wesleyng.citizenapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.model.local.FlashcardReviewEntity

@Dao
interface FlashcardReviewDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(review: FlashcardReviewEntity)

    @Query(
        """
        DELETE FROM flashcard_reviews
        WHERE version = :version
          AND id NOT IN (
              SELECT id FROM flashcard_reviews
              WHERE version = :version
              ORDER BY reviewedAt DESC
              LIMIT :keep
          )
        """
    )
    suspend fun pruneToLastN(version: CivicVersion, keep: Int)

    @Query("SELECT COUNT(*) FROM flashcard_reviews WHERE version = :version")
    suspend fun count(version: CivicVersion): Int
}

