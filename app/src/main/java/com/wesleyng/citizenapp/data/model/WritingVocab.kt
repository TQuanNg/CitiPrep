package com.wesleyng.citizenapp.data.model

import kotlinx.serialization.Serializable

@Serializable
data class WritingVocabResponse(
    val metadata: Metadata,
    val categories: Map<String, Category>
)

@Serializable
data class Metadata(
    val title: String,
    val revision: String,
    val description: String
)

@Serializable
data class Category(
    val en: String,
    val vi: String,
    val words: List<Word>
)

@Serializable
data class Word(
    val en: String,
    val vi: String
)

// Flattened model for easier use in the app
data class WritingVocab(
    val id: Int,
    val word: String,
    val translation: String,
    val category: String,
    val categoryTranslation: String
)