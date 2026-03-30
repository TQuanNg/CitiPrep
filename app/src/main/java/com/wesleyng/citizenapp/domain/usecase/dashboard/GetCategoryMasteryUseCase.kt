package com.wesleyng.citizenapp.domain.usecase.dashboard

import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.repository.DashboardRepository
import com.wesleyng.citizenapp.domain.model.CategoryMastery
import javax.inject.Inject

/**
 * Use case to get category mastery statistics
 */
class GetCategoryMasteryUseCase @Inject constructor(
    private val dashboardRepository: DashboardRepository
) {
    suspend operator fun invoke(version: CivicVersion): List<CategoryMastery> {
        return dashboardRepository.getCategoryMastery(version)
    }
}

