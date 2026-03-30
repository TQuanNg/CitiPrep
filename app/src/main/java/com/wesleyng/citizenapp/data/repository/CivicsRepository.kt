package com.wesleyng.citizenapp.data.repository

import com.wesleyng.citizenapp.data.model.CitizenshipQuestion
import com.wesleyng.citizenapp.data.model.QuestionTranslation
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.model.enums.LanguageCode

interface CivicsRepository {
    suspend fun getAllQuestions(): List<CitizenshipQuestion>
    suspend fun getQuestionsByVersion(version: CivicVersion): List<CitizenshipQuestion>
    suspend fun getQuestionById(version: CivicVersion, id: Int): CitizenshipQuestion?
    suspend fun getQuestionByLanguage(version: CivicVersion,language: LanguageCode): List<QuestionTranslation>
}
