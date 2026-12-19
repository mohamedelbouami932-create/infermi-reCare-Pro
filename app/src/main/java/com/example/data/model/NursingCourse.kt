package com.example.data.model

enum class CourseCategory(val labelFr: String, val shortLabelFr: String) {
    SOINS_DE_BASE("Soins de base", "Soins"),
    PARAMETRES_VITAUX("Paramètres vitaux", "Paramètres"),
    SIGNES_CLINIQUES("Signes cliniques", "Signes"),
    PATHOLOGIES("Pathologies", "Pathologies"),
    MEDICAMENTS("Médicaments", "Médos"),
    NORMES_BIOLOGIQUES("Normes Biologiques", "Normes Bio"),
    GESTES_SOINS("Gestes & Soins", "Gestes"),
    URGENCES("Urgences", "Urgences")
}

data class CourseSection(
    val heading: String,
    val bullets: List<String>,
    val keyValues: List<ClinicalKeyValue> = emptyList()
)

data class NursingCourse(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: CourseCategory,
    val readingTimeMinutes: Int,
    val objectives: List<String>,
    val sections: List<CourseSection>,
    val essentialTakeaway: String
)
