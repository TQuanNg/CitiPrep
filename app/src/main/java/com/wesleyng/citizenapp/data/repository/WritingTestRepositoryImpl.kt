package com.wesleyng.citizenapp.data.repository

import android.content.Context
import com.wesleyng.citizenapp.data.dao.WritingTestResultDao
import com.wesleyng.citizenapp.data.model.WritingTestSentence
import com.wesleyng.citizenapp.data.model.local.WritingTestResultEntity
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.util.parser.JsonParser
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WritingTestRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val jsonParser: JsonParser,
    private val writingTestResultDao: WritingTestResultDao
) : WritingTestRepository {

    private var cachedSentences: List<WritingTestSentence>? = null

    override suspend fun getAllSentences(): List<WritingTestSentence> {
        // Return cached sentences if available
        cachedSentences?.let { return it }

        // Load from JSON file
        val jsonString = context.assets.open("writing_test.json").bufferedReader().use {
            it.readText()
        }

        val sentences = jsonParser.parseWritingTestData(jsonString)
        cachedSentences = sentences
        return sentences
    }

    override suspend fun getRandomSentences(count: Int): List<WritingTestSentence> {
        val allSentences = getAllSentences()
        return allSentences.shuffled().take(count)
    }

    override suspend fun saveTestResult(result: WritingTestResultEntity) {
        writingTestResultDao.insert(result)
        writingTestResultDao.keepLast100(result.version)
    }

    override suspend fun getAllResults(version: CivicVersion): List<WritingTestResultEntity> {
        return writingTestResultDao.getAllResults(version)
    }

    override suspend fun getLatestResult(version: CivicVersion): WritingTestResultEntity? {
        return writingTestResultDao.getLatestResult(version)
    }

    override suspend fun getAverageScore(version: CivicVersion): Double? {
        return writingTestResultDao.getAverageScore(version)
    }

    override suspend fun getTotalTestsCount(version: CivicVersion): Int {
        return writingTestResultDao.getTotalTestsCount(version)
    }

    override suspend fun deleteAllResults(version: CivicVersion) {
        writingTestResultDao.deleteAllResults(version)
    }
}
