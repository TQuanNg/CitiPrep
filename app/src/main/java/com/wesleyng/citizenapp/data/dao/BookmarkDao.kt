package com.wesleyng.citizenapp.data.dao

import androidx.room.*
import com.wesleyng.citizenapp.data.model.local.BookmarkEntity
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import kotlinx.coroutines.flow.Flow

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM bookmarks ORDER BY createAt DESC")
    fun getAllBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addBookmark(bookmark: BookmarkEntity)

    @Delete
    suspend fun removeBookmark(bookmark: BookmarkEntity)

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE itemId = :id AND version = :version)")
    suspend fun isBookmarked(id: Int, version: CivicVersion): Boolean

    @Query("SELECT itemId FROM bookmarks WHERE itemId IN (:ids) AND version = :version")
    suspend fun getBookmarkedIds(ids: List<Int>, version: CivicVersion): List<Int>
}

