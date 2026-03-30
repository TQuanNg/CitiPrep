package com.wesleyng.citizenapp.domain.usecase.dashboard

import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.repository.DashboardRepository
import com.wesleyng.citizenapp.domain.model.QuizStats
import javax.inject.Inject

/**
 * Use case to get quiz statistics
 */
class GetQuizStatsUseCase @Inject constructor(
    private val dashboardRepository: DashboardRepository
) {
    suspend operator fun invoke(version: CivicVersion): QuizStats {
        return dashboardRepository.getQuizStats(version)
    }
}

