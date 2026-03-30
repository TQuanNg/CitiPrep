package com.wesleyng.citizenapp.data.repository

import com.wesleyng.citizenapp.data.model.local.BookmarkEntity
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.model.enums.FeatureType
import kotlinx.coroutines.flow.Flow

interface BookmarkRepository {
    fun getAllBookmarks(): Flow<List<BookmarkEntity>>
    suspend fun addBookmark(itemId: Int, version: CivicVersion, featureType: FeatureType)
    suspend fun removeBookmark(itemId: Int, version: CivicVersion, featureType: FeatureType)
    suspend fun isBookmarked(itemId: Int, version: CivicVersion, featureType: FeatureType): Boolean
    suspend fun toggleBookmark(itemId: Int, version: CivicVersion, featureType: FeatureType)
    suspend fun getBookmarkedIds(itemIds: List<Int>, version: CivicVersion): List<Int>
}

