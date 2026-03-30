package com.wesleyng.citizenapp.data.repository

import com.wesleyng.citizenapp.data.model.WritingTestSentence
import com.wesleyng.citizenapp.data.model.local.WritingTestResultEntity
import com.wesleyng.citizenapp.data.model.enums.CivicVersion

interface WritingTestRepository {
    /**
     * Get all writing test sentences
     */
    suspend fun getAllSentences(): List<WritingTestSentence>

    /**
     * Get a random subset of sentences for a test
     */
    suspend fun getRandomSentences(count: Int): List<WritingTestSentence>

    /**
     * Save a writing test result
     */
    suspend fun saveTestResult(result: WritingTestResultEntity)

    /**
     * Get all test results for a version
     */
    suspend fun getAllResults(version: CivicVersion): List<WritingTestResultEntity>

    /**
     * Get the latest test result
     */
    suspend fun getLatestResult(version: CivicVersion): WritingTestResultEntity?

    /**
     * Get average score for a version
     */
    suspend fun getAverageScore(version: CivicVersion): Double?

    /**
     * Get total number of tests taken
     */
    suspend fun getTotalTestsCount(version: CivicVersion): Int

    /**
     * Delete all results for a version
     */
    suspend fun deleteAllResults(version: CivicVersion)
}

