package com.wesleyng.citizenapp.ui.screen.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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

data class HomeUiState(
    val dashboardData: DashboardData? = null,
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getDashboardDataUseCase: GetDashboardDataUseCase,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        observeDashboardData()
    }

    /**
     * Observe dashboard data for real-time updates
     * This ensures the UI updates automatically when flashcard stats, quiz results, etc. change
     */
    private fun observeDashboardData() {
        viewModelScope.launch {
            try {
                val version = userPreferencesRepository.userPreferences.first().version

                getDashboardDataUseCase.observe(version)
                    .catch { e ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = e.message
                            )
                        }
                    }
                    .collect { data ->
                        _uiState.update {
                            it.copy(
                                dashboardData = data,
                                isLoading = false,
                                error = null
                            )
                        }
                    }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message
                    )
                }
            }
        }
    }

    /**
     * Manually refresh dashboard data
     * Useful for pull-to-refresh or when user returns to home screen
     */
    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val version = userPreferencesRepository.userPreferences.first().version
                val data = getDashboardDataUseCase(version)
                _uiState.update {
                    it.copy(
                        dashboardData = data,
                        isLoading = false,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message
                    )
                }
            }
        }
    }
}