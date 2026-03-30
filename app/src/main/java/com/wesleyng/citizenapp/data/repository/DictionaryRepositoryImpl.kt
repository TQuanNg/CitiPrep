package com.wesleyng.citizenapp.data.repository

import android.content.Context
import com.wesleyng.citizenapp.data.model.QuestionVocab
import com.wesleyng.citizenapp.data.model.WritingVocab
import com.wesleyng.citizenapp.data.util.parser.JsonParser
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DictionaryRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val jsonParser: JsonParser
) : DictionaryRepository {

    private var writingVocabCache: List<WritingVocab>? = null
    private var questionVocabCache: List<QuestionVocab>? = null

    override suspend fun getAllWritingVocab(): List<WritingVocab> = withContext(Dispatchers.IO) {
        writingVocabCache ?: run {
            val json = context.assets.open("writing_vocab.json")
                .bufferedReader()
                .use { it.readText() }

            jsonParser.parseWritingVocabData(json)
                .sortedBy { it.word.lowercase() }
                .also { writingVocabCache = it }
        }
    }

    override suspend fun getAllQuestionVocab(): List<QuestionVocab> = withContext(Dispatchers.IO) {
        questionVocabCache ?: run {
            val json = context.assets.open("question_vocab.json")
                .bufferedReader()
                .use { it.readText() }

            jsonParser.parseQuestionVocabData(json)
                .sortedBy { it.en.lowercase() }
                .also { questionVocabCache = it }
        }
    }
}
