package com.wesleyng.citizenapp.domain.usecase.writing

import com.wesleyng.citizenapp.data.model.WritingTestSentence
import com.wesleyng.citizenapp.data.repository.WritingTestRepository
import javax.inject.Inject

/**
 * Use case to generate a writing test with specified number of questions
 */
class GenerateWritingTestUseCase @Inject constructor(
    private val repository: WritingTestRepository
) {
    /**
     * Generate a writing test with random sentences
     * @param questionCount Number of questions (typically 10 or 20)
     * @return List of random writing test sentences
     */
    suspend operator fun invoke(questionCount: Int): List<WritingTestSentence> {
        require(questionCount > 0) { "Question count must be greater than 0" }
        return repository.getRandomSentences(questionCount)
    }
}

