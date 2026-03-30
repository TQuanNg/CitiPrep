package com.wesleyng.citizenapp.data.model.remote


data class StateDataResponse(
    val chiefJustice: String,
    val president: String? = null,
    val vicePresident: String? = null,
    val speaker: String? = null,
    val states: List<StateData>
)

/**
 * Data class representing state data from dynamic_question_answers.json
 */
data class StateData(
    val state: String,
    val stateAbbr: String,
    val capital: String,
    val governor: String,
    val party: String,
    val senators: List<Senator>
)

data class Senator(
    val name: String,
    val party: String
)

