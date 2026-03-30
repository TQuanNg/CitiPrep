package com.wesleyng.citizenapp.domain.usecase.writing

import com.wesleyng.citizenapp.data.model.local.WritingTestResultEntity
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.repository.WritingTestRepository
import javax.inject.Inject

/**
 * Use case to get writing test statistics
 */
class GetWritingTestStatsUseCase @Inject constructor(
    private val repository: WritingTestRepository
) {
    suspend operator fun invoke(version: CivicVersion): WritingTestStats {
        val totalTests = repository.getTotalTestsCount(version)
        val averageScore = repository.getAverageScore(version) ?: 0.0
        val latestResult = repository.getLatestResult(version)
        val allResults = repository.getAllResults(version)

        return WritingTestStats(
            totalTests = totalTests,
            averageScore = averageScore,
            latestResult = latestResult,
            bestScore = allResults.maxByOrNull { it.score }?.score ?: 0.0,
            allResults = allResults
        )
    }
}

/**
 * Statistics for writing tests
 */
data class WritingTestStats(
    val totalTests: Int,
    val averageScore: Double,
    val latestResult: WritingTestResultEntity?,
    val bestScore: Double,
    val allResults: List<WritingTestResultEntity>
)

