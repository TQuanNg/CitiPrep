package com.wesleyng.citizenapp.data.database

import androidx.room.TypeConverter
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.model.enums.LanguageCode
import com.wesleyng.citizenapp.data.model.enums.QuestionType
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {

    private val gson = Gson()

    // List<String> converters
    @TypeConverter
    fun fromStringList(value: List<String>?): String? {
        return value?.let { gson.toJson(it) }
    }

    @TypeConverter
    fun toStringList(value: String?): List<String>? {
        return value?.let {
            val listType = object : TypeToken<List<String>>() {}.type
            gson.fromJson(it, listType)
        }
    }

    // CivicVersion converters
    @TypeConverter
    fun fromCivicVersion(value: CivicVersion): String {
        return value.name
    }

    @TypeConverter
    fun toCivicVersion(value: String): CivicVersion {
        return CivicVersion.valueOf(value)
    }

    // LanguageCode converters
    @TypeConverter
    fun fromLanguageCode(value: LanguageCode): String {
        return value.name
    }

    @TypeConverter
    fun toLanguageCode(value: String): LanguageCode {
        return LanguageCode.valueOf(value)
    }

    // QuestionType converters
    @TypeConverter
    fun fromQuestionType(value: QuestionType): String {
        return value.name
    }

    @TypeConverter
    fun toQuestionType(value: String): QuestionType {
        return QuestionType.valueOf(value)
    }
}

