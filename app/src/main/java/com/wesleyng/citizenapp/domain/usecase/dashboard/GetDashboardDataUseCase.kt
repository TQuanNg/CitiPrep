package com.wesleyng.citizenapp.domain.usecase.dashboard

import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.repository.DashboardRepository
import com.wesleyng.citizenapp.domain.model.DashboardData
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case to get complete dashboard data
 */
class GetDashboardDataUseCase @Inject constructor(
    private val dashboardRepository: DashboardRepository
) {
    suspend operator fun invoke(version: CivicVersion): DashboardData {
        return dashboardRepository.getDashboardData(version)
    }

    /**
     * Observe dashboard data for real-time updates
     */
    fun observe(version: CivicVersion): Flow<DashboardData> {
        return dashboardRepository.observeDashboardData(version)
    }
}

