package com.wesleyng.citizenapp.data.model

/**
 * Model for writing test sentences loaded from JSON
 */
data class WritingTestSentence(
    val id: Int,
    val en: String,
    val vn: String? = null
)