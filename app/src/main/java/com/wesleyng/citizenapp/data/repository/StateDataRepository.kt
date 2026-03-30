package com.wesleyng.citizenapp.data.repository

import android.content.Context
import com.wesleyng.citizenapp.data.model.remote.StateData
import com.wesleyng.citizenapp.data.model.remote.StateDataResponse
import com.wesleyng.citizenapp.data.network.StateDataApiService
import com.wesleyng.citizenapp.data.util.parser.GsonJsonParser
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for fetching state data from network or local cache
 */
@Singleton
class StateDataRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val apiService: StateDataApiService,
    private val jsonParser: GsonJsonParser
) {

    /**
     * Fetch full state data response (includes national-level data)
     * Falls back to local JSON if network fails
     */
    suspend fun getStateDataResponse(): Result<StateDataResponse> = withContext(Dispatchers.IO) {
        try {
            // Try to fetch from network
            val response = apiService.getStateData()

            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                // Network call failed, fallback to local JSON
                loadFromLocalAssetsResponse()
            }
        } catch (e: Exception) {
            // Network error, fallback to local JSON
            loadFromLocalAssetsResponse()
        }
    }

    /**
     * Fetch state data from network
     * Falls back to local JSON if network fails
     */
    suspend fun getStateData(): Result<List<StateData>> = withContext(Dispatchers.IO) {
        getStateDataResponse().mapCatching { it.states }
    }

    /**
     * Load state data response from local assets as fallback
     */
    private fun loadFromLocalAssetsResponse(): Result<StateDataResponse> {
        return try {
            val json = context.assets.open("dynamic_question_answers.json")
                .bufferedReader()
                .use { it.readText() }

            val stateDataResponse = jsonParser.parseStateDataResponse(json)
            Result.success(stateDataResponse)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Load state data from local assets as fallback
     */
    private fun loadFromLocalAssets(): Result<List<StateData>> {
        return loadFromLocalAssetsResponse().mapCatching { it.states }
    }

    /**
     * Force refresh from network only (with national-level data)
     */
    suspend fun refreshFromNetworkResponse(): Result<StateDataResponse> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getStateData()

            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to fetch data: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Force refresh from network only
     */
    suspend fun refreshFromNetwork(): Result<List<StateData>> = withContext(Dispatchers.IO) {
        refreshFromNetworkResponse().mapCatching { it.states }
    }
}

