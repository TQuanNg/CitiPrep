package com.wesleyng.citizenapp.data.network

/**
 * Network configuration constants
 */
object NetworkConfig {
    /**
     * Base URL for GitHub raw content
     *
     * TO SET UP:
     * 1. Create a new GitHub repository or use an existing one
     * 2. Upload your dynamic_question_answers.json to the repository
     * 3. Get the raw file URL from GitHub
     * 4. Replace the BASE_URL below with your URL (everything before the filename)
     *
     * Example:
     * If your raw file URL is:
     * https://raw.githubusercontent.com/username/citizen-app-data/main/dynamic_question_answers.json
     *
     * Then BASE_URL should be:
     * https://raw.githubusercontent.com/username/citizen-app-data/main/
     *
     * DEFAULT: Falls back to local assets if this URL is not configured or fails
     */
    const val BASE_URL = "https://raw.githubusercontent.com/TQuanNg/citizenship-data/main/"

    /**
     * API endpoint for state data
     * This is appended to BASE_URL
     */
    const val STATE_DATA_ENDPOINT = "dynamic_question_answers.json"

    /**
     * Enable/disable network logging
     * Set to false in production builds
     */
    const val ENABLE_LOGGING = true

    /**
     * Network timeout in seconds
     */
    const val TIMEOUT_SECONDS = 30L

    /**
     * Cache size in MB
     */
    const val CACHE_SIZE_MB = 10L
}

