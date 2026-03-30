package com.wesleyng.citizenapp.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.wesleyng.citizenapp.data.dao.BookmarkDao
import com.wesleyng.citizenapp.data.dao.FlashcardReviewDao
import com.wesleyng.citizenapp.data.dao.FlashcardStatsDao
import com.wesleyng.citizenapp.data.dao.ProgressDao
import com.wesleyng.citizenapp.data.dao.QuizResultDao
import com.wesleyng.citizenapp.data.dao.WritingTestResultDao
import com.wesleyng.citizenapp.data.model.local.BookmarkEntity
import com.wesleyng.citizenapp.data.model.local.FlashcardReviewEntity
import com.wesleyng.citizenapp.data.model.local.FlashcardStats
import com.wesleyng.citizenapp.data.model.local.ProgressEntity
import com.wesleyng.citizenapp.data.model.local.QuizResultEntity
import com.wesleyng.citizenapp.data.model.local.WritingTestResultEntity

@Database(
    entities = [
        BookmarkEntity::class,
        ProgressEntity::class,
        FlashcardStats::class,
        QuizResultEntity::class,
        WritingTestResultEntity::class,
        FlashcardReviewEntity::class
    ],
    version = 8, // Incremented for flashcard_reviews table addition
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class CitizenDatabase : RoomDatabase() {
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun progressDao(): ProgressDao
    abstract fun flashcardStatsDao(): FlashcardStatsDao
    abstract fun quizResultDao(): QuizResultDao
    abstract fun writingTestResultDao(): WritingTestResultDao
    abstract fun flashcardReviewDao(): FlashcardReviewDao
}
