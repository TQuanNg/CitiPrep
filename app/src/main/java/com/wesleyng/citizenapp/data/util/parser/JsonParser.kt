package com.wesleyng.citizenapp.data.util.parser

import com.wesleyng.citizenapp.data.model.CitizenshipQuestion
import com.wesleyng.citizenapp.data.model.QuestionVocab
import com.wesleyng.citizenapp.data.model.remote.StateData
import com.wesleyng.citizenapp.data.model.remote.StateDataResponse
import com.wesleyng.citizenapp.data.model.WritingTestSentence
import com.wesleyng.citizenapp.data.model.WritingVocab

interface JsonParser {
    fun parseQuestionData(jsonString: String): List<CitizenshipQuestion>
    fun parseStateData(jsonString: String): List<StateData>
    fun parseStateDataResponse(jsonString: String): StateDataResponse
    fun parseWritingTestData(jsonString: String): List<WritingTestSentence>
    fun parseQuestionVocabData(jsonString: String): List<QuestionVocab>
    fun parseWritingVocabData(jsonString: String): List<WritingVocab>
}