package com.wesleyng.citizenapp.data.repository

import com.wesleyng.citizenapp.data.dao.BookmarkDao
import com.wesleyng.citizenapp.data.model.local.BookmarkEntity
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.model.enums.FeatureType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BookmarkRepositoryImpl @Inject constructor(
    private val bookmarkDao: BookmarkDao
) : BookmarkRepository {

    override fun getAllBookmarks(): Flow<List<BookmarkEntity>> {
        return bookmarkDao.getAllBookmarks()
    }

    override suspend fun addBookmark(itemId: Int, version: CivicVersion, featureType: FeatureType) {
        val bookmark = BookmarkEntity(
            itemId = itemId,
            version = version,
            createAt = System.currentTimeMillis(),
            featureType = featureType
        )
        bookmarkDao.addBookmark(bookmark)
    }

    override suspend fun removeBookmark(itemId: Int, version: CivicVersion, featureType: FeatureType) {
        val bookmark = BookmarkEntity(
            itemId = itemId,
            version = version,
            featureType = featureType
        )
        bookmarkDao.removeBookmark(bookmark)
    }

    override suspend fun isBookmarked(itemId: Int, version: CivicVersion, featureType: FeatureType): Boolean {
        return bookmarkDao.isBookmarked(itemId, version)
    }

    override suspend fun toggleBookmark(itemId: Int, version: CivicVersion, featureType: FeatureType) {
        if (isBookmarked(itemId, version, featureType)) {
            removeBookmark(itemId, version, featureType)
        } else {
            addBookmark(itemId, version, featureType)
        }
    }

    override suspend fun getBookmarkedIds(
        itemIds: List<Int>,
        version: CivicVersion
    ): List<Int> = withContext(Dispatchers.IO) {
        bookmarkDao.getBookmarkedIds(itemIds, version)
    }
}

