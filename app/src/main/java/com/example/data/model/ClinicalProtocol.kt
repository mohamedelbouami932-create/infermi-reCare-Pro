package com.example.data.model

enum class ProtocolCategory(val labelFr: String) {
    NORMES_BIOLOGIQUES("Normes Biologiques"),
    GESTES_SOINS("Gestes & Soins"),
    URGENCES("Urgences")
}

data class ClinicalKeyValue(
    val label: String,
    val value: String
)

data class ClinicalProtocol(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: ProtocolCategory,
    val summary: String,
    val keyValues: List<ClinicalKeyValue>,
    val steps: List<String>,
    val alerts: List<String>
)
