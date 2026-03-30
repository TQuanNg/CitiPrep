package com.wesleyng.citizenapp.domain.usecase.dictionary

import com.wesleyng.citizenapp.data.model.QuestionVocab
import com.wesleyng.citizenapp.data.model.WritingVocab
import com.wesleyng.citizenapp.data.repository.DictionaryRepository
import javax.inject.Inject

data class VocabularyData(
    val writingVocab: List<WritingVocab>,
    val questionVocab: List<QuestionVocab>
)

class GetDictionaryUseCase @Inject constructor(
    private val repository: DictionaryRepository
) {
    suspend operator fun invoke(): VocabularyData {
        return VocabularyData(
            writingVocab = repository.getAllWritingVocab(),
            questionVocab = repository.getAllQuestionVocab()
        )
    }
}