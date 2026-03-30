package com.wesleyng.citizenapp.data.model.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.model.enums.ReviewQuality

/**
 * Lightweight append-only log of flashcard review events.
 *
 * This is intentionally capped (pruned) to prevent unbounded growth.
 */
@Entity(tableName = "flashcard_reviews")
data class FlashcardReviewEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val questionId: Int,
    val version: CivicVersion,
    val quality: ReviewQuality,
    val reviewedAt: Long = System.currentTimeMillis()
)

