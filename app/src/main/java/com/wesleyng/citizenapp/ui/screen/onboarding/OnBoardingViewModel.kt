package com.wesleyng.citizenapp.ui.screen.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wesleyng.citizenapp.data.datastore.UserPreferencesDataStore
import com.wesleyng.citizenapp.data.model.remote.StateInfo
import com.wesleyng.citizenapp.data.util.resolver.StateDataProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val userPreferencesDataStore: UserPreferencesDataStore,
    private val stateDataProvider: StateDataProvider
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    /**
     * Update zipcode and validate it
     */
    fun updateZipcode(zipcode: String) {
        // Only allow digits and limit to 5 characters
        val filteredZipcode = zipcode.filter { it.isDigit() }.take(5)

        _uiState.update {
            it.copy(
                zipcode = filteredZipcode,
                zipcodeError = null
            )
        }

        // Auto-validate if zipcode is complete
        if (filteredZipcode.length == 5) {
            validateZipcode(filteredZipcode)
        }
    }

    /**
     * Validate zipcode and get state information
     */
    private fun validateZipcode(zipcode: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isValidating = true) }

            try {
                val stateInfo = stateDataProvider.getStateByZipcode(zipcode)

                if (stateInfo != null) {
                    _uiState.update {
                        it.copy(
                            isValidating = false,
                            isZipcodeValid = true,
                            stateInfo = stateInfo,
                            zipcodeError = null
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isValidating = false,
                            isZipcodeValid = false,
                            stateInfo = null,
                            zipcodeError = "Invalid zipcode. Please enter a valid US zipcode."
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isValidating = false,
                        isZipcodeValid = false,
                        stateInfo = null,
                        zipcodeError = "Error validating zipcode: ${e.message}"
                    )
                }
            }
        }
    }

    /**
     * Complete onboarding and save zipcode
     */
    fun completeOnboarding(onComplete: () -> Unit) {
        viewModelScope.launch {
            val currentState = _uiState.value

            if (currentState.zipcode.length == 5 && currentState.isZipcodeValid) {
                try {
                    // Save zipcode
                    userPreferencesDataStore.updateZipcode(currentState.zipcode)

                    // Mark onboarding as completed
                    userPreferencesDataStore.completeOnboarding()

                    onComplete()
                } catch (e: Exception) {
                    _uiState.update {
                        it.copy(
                            zipcodeError = "Error saving zipcode: ${e.message}"
                        )
                    }
                }
            } else {
                _uiState.update {
                    it.copy(
                        zipcodeError = "Please enter a valid 5-digit zipcode"
                    )
                }
            }
        }
    }

    /**
     * Skip zipcode setup (for testing or if user wants to set it later)
     */
    fun skipZipcodeSetup(onComplete: () -> Unit) {
        viewModelScope.launch {
            try {
                // Mark onboarding as completed without zipcode
                userPreferencesDataStore.completeOnboarding()
                onComplete()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        zipcodeError = "Error completing onboarding: ${e.message}"
                    )
                }
            }
        }
    }
}

data class OnboardingUiState(
    val currentPage: Int = 0,
    val zipcode: String = "",
    val isZipcodeValid: Boolean = false,
    val isValidating: Boolean = false,
    val zipcodeError: String? = null,
    val stateInfo: StateInfo? = null
)

