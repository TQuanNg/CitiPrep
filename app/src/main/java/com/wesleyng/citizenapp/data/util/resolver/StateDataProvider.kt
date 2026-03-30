package com.wesleyng.citizenapp.data.util.resolver

import com.wesleyng.citizenapp.data.model.remote.StateInfo

/**
 * Provider for state-specific data based on zipcode
 */
interface StateDataProvider {
    /**
     * Get state information by zipcode
     * @param zipcode The zipcode to look up
     * @return StateInfo for the given zipcode, or null if not found
     */
    suspend fun getStateByZipcode(zipcode: String): StateInfo?

    /**
     * Get all available states
     * @return List of all StateInfo
     */
    suspend fun getAllStates(): List<StateInfo>

    /**
     * Get current U.S. President
     * @return President name or empty string if not available
     */
    suspend fun getPresident(): String

    /**
     * Get current U.S. Vice President
     * @return Vice President name or empty string if not available
     */
    suspend fun getVicePresident(): String

    /**
     * Get current Speaker of the House
     * @return Speaker name or empty string if not available
     */
    suspend fun getSpeaker(): String

    /**
     * Get current Chief Justice of the Supreme Court
     * @return Chief Justice name or empty string if not available
     */
    suspend fun getChiefJustice(): String
}

