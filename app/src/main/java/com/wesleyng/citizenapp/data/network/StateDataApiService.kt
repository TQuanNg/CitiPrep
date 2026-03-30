package com.wesleyng.citizenapp.data.network

import com.wesleyng.citizenapp.data.model.remote.StateDataResponse
import retrofit2.Response
import retrofit2.http.GET

/**
 * Retrofit API service for fetching state data from GitHub
 */
interface StateDataApiService {

    /**
     * Fetch state data from GitHub repository
     * The full URL will be: BASE_URL + STATE_DATA_ENDPOINT
     * Example: https://raw.githubusercontent.com/username/repo/main/dynamic_question_answers.json
     */
    @GET(NetworkConfig.STATE_DATA_ENDPOINT)
    suspend fun getStateData(): Response<StateDataResponse>
}

