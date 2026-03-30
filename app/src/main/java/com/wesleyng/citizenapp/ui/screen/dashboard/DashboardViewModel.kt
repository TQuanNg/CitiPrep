package com.wesleyng.citizenapp.ui.screen.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.repository.UserPreferencesRepository
import com.wesleyng.citizenapp.domain.model.DashboardData
import com.wesleyng.citizenapp.domain.usecase.dashboard.GetDashboardDataUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val getDashboardDataUseCase: GetDashboardDataUseCase,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        observeDashboardData()
    }

    /**
     * Observe dashboard data for real-time updates
     * This ensures the UI updates automatically when quiz results, progress, or flashcard stats change
     */
    private fun observeDashboardData() {
        viewModelScope.launch {
            try {
                // Get the initial version
                val version = userPreferencesRepository.userPreferences.first().version

                getDashboardDataUseCase.observe(version)
                    .catch { e ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = e.message ?: "Failed to load dashboard data"
                            )
                        }
                    }
                    .collect { data ->
                        _uiState.update {
                            it.copy(
                                dashboardData = data,
                                selectedVersion = version,
                                isLoading = false,
                                error = null
                            )
                        }
                    }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to load dashboard data"
                    )
                }
            }
        }
    }

    fun retry() {
        _uiState.update { it.copy(isLoading = true, error = null) }
        observeDashboardData()
    }
}

data class DashboardUiState(
    val dashboardData: DashboardData? = null,
    val selectedVersion: CivicVersion = CivicVersion.VERSION_2025,
    val isLoading: Boolean = true,
    val error: String? = null
)

