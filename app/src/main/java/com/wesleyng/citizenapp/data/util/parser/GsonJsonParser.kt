package com.wesleyng.citizenapp.data.util.parser

import com.wesleyng.citizenapp.data.model.CitizenshipQuestion
import com.wesleyng.citizenapp.data.model.QuestionVocab
import com.wesleyng.citizenapp.data.model.remote.StateData
import com.wesleyng.citizenapp.data.model.remote.StateDataResponse
import com.wesleyng.citizenapp.data.model.WritingTestSentence
import com.wesleyng.citizenapp.data.model.WritingVocab
import com.wesleyng.citizenapp.data.model.WritingVocabResponse
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GsonJsonParser @Inject constructor() : JsonParser {
    private val gson = Gson()

    override fun parseQuestionData(jsonString: String): List<CitizenshipQuestion> {
        val type = object : TypeToken<List<CitizenshipQuestion>>() {}.type
        return gson.fromJson(jsonString, type)
    }

    override fun parseStateData(jsonString: String): List<StateData> {
        val type = object : TypeToken<List<StateData>>() {}.type
        return gson.fromJson(jsonString, type)
    }

    override fun parseStateDataResponse(jsonString: String): StateDataResponse {
        return try {
            gson.fromJson(jsonString, StateDataResponse::class.java)
        } catch (e: Exception) {
            // If it fails, try parsing as a list of StateData (old format)
            try {
                val type = object : TypeToken<List<StateData>>() {}.type
                val statesList: List<StateData> = gson.fromJson(jsonString, type)
                // Return wrapped in StateDataResponse with default values
                StateDataResponse(
                    chiefJustice = "John G. Roberts Jr.",
                    president = "",
                    vicePresident = "",
                    speaker = "",
                    states = statesList
                )
            } catch (_: Exception) {
                throw e // Re-throw original exception if both fail
            }
        }
    }

    override fun parseWritingTestData(jsonString: String): List<WritingTestSentence> {
        val type = object : TypeToken<List<WritingTestSentence>>() {}.type
        return gson.fromJson(jsonString, type)
    }

    override fun parseQuestionVocabData(jsonString: String): List<QuestionVocab> {
        val type = object: TypeToken<List<QuestionVocab>>() {}.type
        return gson.fromJson(jsonString, type)
    }

    override fun parseWritingVocabData(jsonString: String): List<WritingVocab> {
        val response = gson.fromJson(jsonString, WritingVocabResponse::class.java)
        val vocabList = mutableListOf<WritingVocab>()
        var id = 1

        response.categories.forEach { (_, category) ->
            category.words.forEach { word ->
                vocabList.add(
                    WritingVocab(
                        id = id++,
                        word = word.en,
                        translation = word.vi,
                        category = category.en,
                        categoryTranslation = category.vi
                    )
                )
            }
        }

        return vocabList
    }
}
