package com.wesleyng.citizenapp.data.repository

import com.wesleyng.citizenapp.data.model.QuestionVocab
import com.wesleyng.citizenapp.data.model.WritingVocab

interface DictionaryRepository {
    suspend fun getAllQuestionVocab(): List<QuestionVocab>
    suspend fun getAllWritingVocab(): List<WritingVocab>
}
