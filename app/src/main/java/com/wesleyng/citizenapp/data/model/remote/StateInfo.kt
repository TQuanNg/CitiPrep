package com.wesleyng.citizenapp.data.model.remote

/**
 * Data class representing state-specific information
 */
data class StateInfo(
    val name: String,
    val abbreviation: String,
    val capital: String,
    val governor: String,
    val senators: List<String>,
    val chiefJustice: String = "John G. Roberts Jr.",
    val representative: String? = null,
    val president: String? = null,
    val vicePresident: String? = null,
    val speaker: String? = null
)


