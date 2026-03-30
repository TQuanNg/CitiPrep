package com.wesleyng.citizenapp.data.model.enums

enum class CivicVersion {
    VERSION_2008,
    VERSION_2025;

    companion object {
        fun fromString(value: String): CivicVersion {
            return when(value) {
                "VERSION_2008" -> VERSION_2008
                "VERSION_2025" -> VERSION_2025
                else -> VERSION_2025 // default
            }
        }
    }
}