package com.wesleyng.citizenapp.domain.usecase.resources

import com.wesleyng.citizenapp.data.model.QuestionTranslation
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.model.enums.LanguageCode
import com.wesleyng.citizenapp.data.repository.CivicsRepository

class GetStudyResourcesUseCase(
    private val repository: CivicsRepository
) {
    suspend operator fun invoke(
        version: CivicVersion,
        language: LanguageCode
    ): List<QuestionTranslation> {
        return repository.getQuestionByLanguage(version, language)
    }
}