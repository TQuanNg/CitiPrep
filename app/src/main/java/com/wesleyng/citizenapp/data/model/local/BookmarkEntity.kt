package com.wesleyng.citizenapp.data.model.local

import androidx.room.Entity
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.model.enums.FeatureType

@Entity(
    tableName = "bookmarks",
    primaryKeys = ["itemId", "version"]
)
data class BookmarkEntity(
    val itemId: Int,
    val version: CivicVersion,
    val featureType: FeatureType,
    val createAt: Long = System.currentTimeMillis()
)

