package com.wesleyng.citizenapp.domain.usecase.dashboard

import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.repository.DashboardRepository
import com.wesleyng.citizenapp.domain.model.FlashcardStats
import javax.inject.Inject

/**
 * Use case to get flashcard statistics
 */
class GetFlashcardStatsUseCase @Inject constructor(
    private val dashboardRepository: DashboardRepository
) {
    suspend operator fun invoke(version: CivicVersion): FlashcardStats {
        return dashboardRepository.getFlashcardStats(version)
    }
}

