package com.example.ui.courses

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MedicalInformation
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sick
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.CourseCategory
import com.example.data.model.NursingCourse
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalClinicalStatusColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoursesScreen(
    viewModel: CoursesViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedCourse by remember { mutableStateOf<NursingCourse?>(null) }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
        ) {
            StudyProgressCard(
                completedCount = state.completedCount,
                totalCount = state.totalCoursesCount,
                progressFraction = state.progressFraction
            )

            CourseModulesCarousel(
                categoryCounts = state.categoryCounts,
                selectedFilter = state.selectedFilter,
                onSelectFilter = viewModel::selectFilter
            )

            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = viewModel::onSearchQueryChanged,
                placeholder = { Text("Rechercher cours, pathologie, médicament...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null
                    )
                },
                trailingIcon = {
                    if (state.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onSearchQueryChanged("") }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Effacer la recherche"
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("courses_search_input")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CourseFilterOption.entries.forEach { option ->
                    FilterChip(
                        selected = state.selectedFilter == option,
                        onClick = { viewModel.selectFilter(option) },
                        label = { Text(option.labelFr) },
                        leadingIcon = if (option == CourseFilterOption.FAVORIS) {
                            {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        } else null,
                        modifier = Modifier.testTag("course_filter_${option.name.lowercase()}")
                    )
                }
            }

            if (state.courses.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bookmark,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                        modifier = Modifier.size(52.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Aucun cours trouvé",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Essayez un autre mot-clé ou changez de module.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 8.dp,
                        bottom = 24.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = state.courses,
                        key = { it.id }
                    ) { course ->
                        val isFavorite = course.id in state.favoriteIds
                        val isCompleted = course.id in state.completedIds
                        CourseSummaryCard(
                            course = course,
                            isFavorite = isFavorite,
                            isCompleted = isCompleted,
                            onToggleFavorite = { viewModel.toggleFavorite(course.id) },
                            onClick = { selectedCourse = course }
                        )
                    }
                }
            }
        }
    }

    selectedCourse?.let { course ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { selectedCourse = null },
            sheetState = sheetState
        ) {
            CourseDetailSheetContent(
                course = course,
                isFavorite = course.id in state.favoriteIds,
                isCompleted = course.id in state.completedIds,
                onToggleFavorite = { viewModel.toggleFavorite(course.id) },
                onToggleCompleted = { viewModel.toggleCompleted(course.id) }
            )
        }
    }
}

@Composable
private fun categoryStyle(category: CourseCategory): Triple<ImageVector, Color, Color> {
    val statusColors = LocalClinicalStatusColors.current
    return when (category) {
        CourseCategory.SOINS_DE_BASE -> Triple(
            Icons.Filled.VolunteerActivism,
            statusColors.stable,
            statusColors.stableContainer
        )
        CourseCategory.PARAMETRES_VITAUX -> Triple(
            Icons.Filled.MonitorHeart,
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.primaryContainer
        )
        CourseCategory.SIGNES_CLINIQUES -> Triple(
            Icons.Filled.MedicalInformation,
            statusColors.warning,
            statusColors.warningContainer
        )
        CourseCategory.PATHOLOGIES -> Triple(
            Icons.Filled.Sick,
            MaterialTheme.colorScheme.tertiary,
            MaterialTheme.colorScheme.tertiaryContainer
        )
        CourseCategory.MEDICAMENTS -> Triple(
            Icons.Filled.Medication,
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.primaryContainer
        )
        CourseCategory.NORMES_BIOLOGIQUES -> Triple(
            Icons.Filled.Biotech,
            MaterialTheme.colorScheme.secondary,
            MaterialTheme.colorScheme.secondaryContainer
        )
        CourseCategory.GESTES_SOINS -> Triple(
            Icons.Filled.MedicalServices,
            statusColors.stable,
            statusColors.stableContainer
        )
        CourseCategory.URGENCES -> Triple(
            Icons.Filled.Warning,
            statusColors.urgent,
            statusColors.urgentContainer
        )
    }
}

private fun CourseCategory.toFilterOption(): CourseFilterOption = when (this) {
    CourseCategory.SOINS_DE_BASE -> CourseFilterOption.SOINS_DE_BASE
    CourseCategory.PARAMETRES_VITAUX -> CourseFilterOption.PARAMETRES_VITAUX
    CourseCategory.SIGNES_CLINIQUES -> CourseFilterOption.SIGNES_CLINIQUES
    CourseCategory.PATHOLOGIES -> CourseFilterOption.PATHOLOGIES
    CourseCategory.MEDICAMENTS -> CourseFilterOption.MEDICAMENTS
    CourseCategory.NORMES_BIOLOGIQUES -> CourseFilterOption.NORMES_BIOLOGIQUES
    CourseCategory.GESTES_SOINS -> CourseFilterOption.GESTES_SOINS
    CourseCategory.URGENCES -> CourseFilterOption.URGENCES
}

@Composable
private fun StudyProgressCard(
    completedCount: Int,
    totalCount: Int,
    progressFraction: Float
) {
    val statusColors = LocalClinicalStatusColors.current
    val percent = (progressFraction * 100).toInt()

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 2.dp)
            .testTag("study_progress_card")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = if (completedCount > 0) statusColors.stable else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Progression de révision",
                        style = MaterialTheme.typography.titleSmall
                    )
                }
                Text(
                    text = "$completedCount / $totalCount cours • $percent%",
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            LinearProgressIndicator(
                progress = { progressFraction },
                color = if (progressFraction >= 1f) statusColors.stable else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
            )
        }
    }
}

@Composable
private fun CourseModulesCarousel(
    categoryCounts: Map<CourseCategory, Int>,
    selectedFilter: CourseFilterOption,
    onSelectFilter: (CourseFilterOption) -> Unit
) {
    val orderedCategories = listOf(
        CourseCategory.PATHOLOGIES,
        CourseCategory.MEDICAMENTS,
        CourseCategory.SOINS_DE_BASE,
        CourseCategory.PARAMETRES_VITAUX,
        CourseCategory.SIGNES_CLINIQUES,
        CourseCategory.NORMES_BIOLOGIQUES,
        CourseCategory.GESTES_SOINS,
        CourseCategory.URGENCES
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        orderedCategories.forEach { category ->
            val filterOption = category.toFilterOption()
            val (icon, fg, bg) = categoryStyle(category)
            val isSelected = selectedFilter == filterOption
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isSelected) bg else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) fg else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                ),
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable {
                        onSelectFilter(if (isSelected) CourseFilterOption.TOUS else filterOption)
                    }
                    .testTag("module_stat_${category.name.lowercase()}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = fg,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "${categoryCounts[category] ?: 0}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = fg
                        )
                        Text(
                            text = category.shortLabelFr,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CourseSummaryCard(
    course: NursingCourse,
    isFavorite: Boolean,
    isCompleted: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit
) {
    val statusColors = LocalClinicalStatusColors.current
    val (catIcon, catFg, catBg) = categoryStyle(course.category)

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(
            1.dp,
            if (isCompleted) statusColors.stable.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("course_card_${course.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = catBg
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = catIcon,
                                contentDescription = null,
                                tint = catFg,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = course.category.labelFr,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = catFg
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "${course.readingTimeMinutes} min",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (isCompleted) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Cours lu",
                            tint = statusColors.stable,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("course_fav_${course.id}")
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                        contentDescription = if (isFavorite) "Retirer des favoris" else "Ajouter aux favoris",
                        tint = if (isFavorite) statusColors.warning else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = course.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = course.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = course.essentialTakeaway,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CourseDetailSheetContent(
    course: NursingCourse,
    isFavorite: Boolean,
    isCompleted: Boolean,
    onToggleFavorite: () -> Unit,
    onToggleCompleted: () -> Unit
) {
    val statusColors = LocalClinicalStatusColors.current
    val isEmergency = course.category == CourseCategory.URGENCES
    val calloutFg = if (isEmergency) statusColors.urgent else statusColors.warning
    val calloutBg = if (isEmergency) statusColors.urgentContainer else statusColors.warningContainer

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${course.category.labelFr.uppercase()} • ${course.readingTimeMinutes} MIN",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = course.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = course.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                    contentDescription = if (isFavorite) "Retirer des favoris" else "Ajouter aux favoris",
                    tint = if (isFavorite) statusColors.warning else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (course.objectives.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (course.category in setOf(
                                CourseCategory.NORMES_BIOLOGIQUES,
                                CourseCategory.GESTES_SOINS,
                                CourseCategory.URGENCES
                            )
                        ) "Présentation" else "Objectifs pédagogiques",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    course.objectives.forEach { objective ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircleOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp).padding(top = 2.dp)
                            )
                            Text(
                                text = objective,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }

        course.sections.forEach { section ->
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = section.heading,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                section.bullets.forEach { bullet ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "•",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = bullet,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                if (section.keyValues.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            section.keyValues.forEachIndexed { index, kv ->
                                if (index > 0) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(vertical = 6.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = kv.label,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = kv.value,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        style = MaterialTheme.typography.labelMedium,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = calloutBg,
            border = BorderStroke(1.dp, calloutFg.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (isEmergency) Icons.Filled.Warning else Icons.Filled.Lightbulb,
                        contentDescription = null,
                        tint = calloutFg,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (isEmergency) "Alerte vitale" else "À retenir (stage & examen)",
                        style = MaterialTheme.typography.titleSmall,
                        color = calloutFg
                    )
                }
                Text(
                    text = course.essentialTakeaway,
                    style = MaterialTheme.typography.bodySmall,
                    color = calloutFg
                )
            }
        }

        if (isCompleted) {
            OutlinedButton(
                onClick = onToggleCompleted,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("course_toggle_completed")
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = statusColors.stable,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Qrito / M-fhoum (Annuler)",
                    color = statusColors.stable
                )
            }
        } else {
            Button(
                onClick = onToggleCompleted,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("course_toggle_completed")
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircleOutline,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Marquer comme lu (M-fhoum)")
            }
        }
    }
}
