package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.School
import androidx.compose.ui.graphics.vector.ImageVector

enum class NurseCareDestination(
    val route: String,
    val labelFr: String,
    val navLabelFr: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    COURS(
        route = "courses",
        labelFr = "Cours & Médicaments",
        navLabelFr = "Cours",
        selectedIcon = Icons.Filled.School,
        unselectedIcon = Icons.Outlined.School,
        testTag = "nav_courses"
    ),
    REVISION(
        route = "revision",
        labelFr = "QCM & Flashcards",
        navLabelFr = "Révision",
        selectedIcon = Icons.Filled.Quiz,
        unselectedIcon = Icons.Outlined.Quiz,
        testTag = "nav_revision"
    ),
    CALCULATEURS(
        route = "calculators",
        labelFr = "Calculateurs",
        navLabelFr = "Calculs",
        selectedIcon = Icons.Filled.Calculate,
        unselectedIcon = Icons.Outlined.Calculate,
        testTag = "nav_calculators"
    ),
    ASSISTANT_IA(
        route = "assistant",
        labelFr = "Assistant IA",
        navLabelFr = "IA",
        selectedIcon = Icons.Filled.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        testTag = "nav_assistant"
    )
}
