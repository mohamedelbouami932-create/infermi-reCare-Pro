package com.example.ui.patients

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.PatientAcuity
import com.example.data.local.PatientEntity
import com.example.data.local.PatientWithDetails
import com.example.data.local.ShiftTaskEntity
import com.example.data.local.VitalSignLogEntity
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalClinicalStatusColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PatientsScreen(
    viewModel: PatientsViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var showAddPatientDialog by remember { mutableStateOf(false) }
    var vitalsTargetPatient by remember { mutableStateOf<PatientEntity?>(null) }
    var taskTargetPatient by remember { mutableStateOf<PatientEntity?>(null) }
    var deleteTargetPatient by remember { mutableStateOf<PatientEntity?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddPatientDialog = true },
                icon = { Icon(Icons.Filled.PersonAdd, contentDescription = null) },
                text = { Text("Patient") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_patient_fab")
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize()
            ) {
                ShiftSummaryStrip(state = state)

                AcuityFilterRow(
                    selected = state.selectedAcuityFilter,
                    onSelect = viewModel::setAcuityFilter
                )

                if (state.patients.isEmpty()) {
                    EmptyPatientsState(
                        isFiltered = state.selectedAcuityFilter != null,
                        onAddPatient = { showAddPatientDialog = true },
                        onClearFilter = { viewModel.setAcuityFilter(null) }
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 8.dp,
                            bottom = 88.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(
                            items = state.patients,
                            key = { it.patient.id }
                        ) { details ->
                            PatientShiftCard(
                                details = details,
                                onLogVitals = { vitalsTargetPatient = details.patient },
                                onAddTask = { taskTargetPatient = details.patient },
                                onToggleTask = { task, checked ->
                                    viewModel.toggleTask(task.id, checked)
                                },
                                onDeleteTask = { taskId -> viewModel.deleteTask(taskId) },
                                onChangeAcuity = { newAcuity ->
                                    viewModel.updateAcuity(details.patient, newAcuity)
                                },
                                onRequestDelete = { deleteTargetPatient = details.patient }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddPatientDialog) {
        AddPatientDialog(
            onDismiss = { showAddPatientDialog = false },
            onConfirm = { room, initials, notes, acuity ->
                viewModel.addPatient(room, initials, notes, acuity)
                showAddPatientDialog = false
            }
        )
    }

    vitalsTargetPatient?.let { patient ->
        LogVitalsDialog(
            patient = patient,
            onDismiss = { vitalsTargetPatient = null },
            onConfirm = { sys, dia, fc, spo2, temp, gly ->
                viewModel.addVitalLog(patient.id, sys, dia, fc, spo2, temp, gly)
                vitalsTargetPatient = null
            }
        )
    }

    taskTargetPatient?.let { patient ->
        AddTaskDialog(
            patient = patient,
            onDismiss = { taskTargetPatient = null },
            onConfirm = { title, dueTime ->
                viewModel.addTask(patient.id, title, dueTime)
                taskTargetPatient = null
            }
        )
    }

    deleteTargetPatient?.let { patient ->
        ConfirmDeletePatientDialog(
            patient = patient,
            onDismiss = { deleteTargetPatient = null },
            onConfirmDelete = {
                viewModel.deletePatient(patient.id)
                deleteTargetPatient = null
            }
        )
    }
}

@Composable
private fun ShiftSummaryStrip(state: PatientsUiState) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SummaryMiniCard(
            label = "Patients",
            value = "${state.totalCount}",
            modifier = Modifier.weight(1f)
        )
        SummaryMiniCard(
            label = "Vigilance",
            value = "${state.urgentOrWatchCount}",
            highlight = state.urgentOrWatchCount > 0,
            modifier = Modifier.weight(1f)
        )
        SummaryMiniCard(
            label = "Soins à faire",
            value = "${state.pendingTasksCount}",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SummaryMiniCard(
    label: String,
    value: String,
    highlight: Boolean = false,
    modifier: Modifier = Modifier
) {
    val statusColors = LocalClinicalStatusColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (highlight) statusColors.warningContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge,
                color = if (highlight) statusColors.warning else MaterialTheme.colorScheme.primary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AcuityFilterRow(
    selected: PatientAcuity?,
    onSelect: (PatientAcuity?) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = selected == null,
            onClick = { onSelect(null) },
            label = { Text("Tous") },
            modifier = Modifier.testTag("filter_acuity_all")
        )
        PatientAcuity.entries.forEach { acuity ->
            FilterChip(
                selected = selected == acuity,
                onClick = { onSelect(if (selected == acuity) null else acuity) },
                label = { Text(acuity.labelFr) },
                modifier = Modifier.testTag("filter_acuity_${acuity.name.lowercase()}")
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PatientShiftCard(
    details: PatientWithDetails,
    onLogVitals: () -> Unit,
    onAddTask: () -> Unit,
    onToggleTask: (ShiftTaskEntity, Boolean) -> Unit,
    onDeleteTask: (Long) -> Unit,
    onChangeAcuity: (PatientAcuity) -> Unit,
    onRequestDelete: () -> Unit
) {
    val patient = details.patient
    val latestVitals = details.vitalLogs.firstOrNull()
    val statusColors = LocalClinicalStatusColors.current

    val (acuityFg, acuityBg) = when (patient.acuity) {
        PatientAcuity.STABLE -> statusColors.stable to statusColors.stableContainer
        PatientAcuity.SURVEILLANCE -> statusColors.warning to statusColors.warningContainer
        PatientAcuity.URGENT -> statusColors.urgent to statusColors.urgentContainer
    }

    var showHistory by remember { mutableStateOf(false) }
    var showAcuityMenu by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (VitalThresholds.hasAnyAbnormalVital(latestVitals)) {
                statusColors.urgent.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("patient_card_${patient.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(acuityBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = patient.initials,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = acuityFg
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = patient.roomBed,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (patient.diagnosisNotes.isNotBlank()) {
                        Text(
                            text = patient.diagnosisNotes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Box {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = acuityBg,
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { showAcuityMenu = true }
                            .testTag("patient_acuity_badge_${patient.id}")
                    ) {
                        Text(
                            text = patient.acuity.labelFr,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = acuityFg,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = showAcuityMenu,
                        onDismissRequest = { showAcuityMenu = false }
                    ) {
                        PatientAcuity.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.labelFr) },
                                onClick = {
                                    onChangeAcuity(option)
                                    showAcuityMenu = false
                                }
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onRequestDelete,
                    modifier = Modifier.testTag("delete_patient_${patient.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Supprimer le patient",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Latest Vitals Section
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
                        imageVector = Icons.Filled.MonitorHeart,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Constantes vitales",
                        style = MaterialTheme.typography.titleSmall
                    )
                    if (latestVitals != null) {
                        Text(
                            text = "• ${formatHour(latestVitals.recordedAt)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                TextButton(
                    onClick = onLogVitals,
                    modifier = Modifier.testTag("log_vitals_btn_${patient.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Saisir")
                }
            }

            if (latestVitals == null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Aucune constante enregistrée pour ce poste.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (latestVitals.systolicBp != null || latestVitals.diastolicBp != null) {
                        val taText = "${latestVitals.systolicBp ?: "--"}/${latestVitals.diastolicBp ?: "--"}"
                        VitalBadge(
                            label = "TA",
                            value = "$taText mmHg",
                            alertLevel = VitalThresholds.evaluateBp(
                                latestVitals.systolicBp,
                                latestVitals.diastolicBp
                            )
                        )
                    }
                    latestVitals.heartRate?.let { fc ->
                        VitalBadge(
                            label = "FC",
                            value = "$fc bpm",
                            alertLevel = VitalThresholds.evaluateHeartRate(fc)
                        )
                    }
                    latestVitals.spo2?.let { spo2 ->
                        VitalBadge(
                            label = "SpO₂",
                            value = "$spo2 %",
                            alertLevel = VitalThresholds.evaluateSpo2(spo2)
                        )
                    }
                    latestVitals.temperature?.let { temp ->
                        VitalBadge(
                            label = "Temp",
                            value = "${String.format(Locale.FRANCE, "%.1f", temp)} °C",
                            alertLevel = VitalThresholds.evaluateTemperature(temp)
                        )
                    }
                    latestVitals.glycemia?.let { gly ->
                        VitalBadge(
                            label = "Gly",
                            value = "${String.format(Locale.FRANCE, "%.2f", gly)} g/L",
                            alertLevel = VitalThresholds.evaluateGlycemia(gly)
                        )
                    }
                }

                if (details.vitalLogs.size > 1) {
                    TextButton(
                        onClick = { showHistory = !showHistory },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = if (showHistory) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (showHistory) {
                                "Masquer l'historique"
                            } else {
                                "Historique (${details.vitalLogs.size - 1} relevé(s) précédent(s))"
                            },
                            style = MaterialTheme.typography.labelMedium
                        )
                    }

                    AnimatedVisibility(visible = showHistory) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            details.vitalLogs.drop(1).take(5).forEach { log ->
                                VitalHistoryRow(log)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(8.dp))

            // Shift Tasks Checklist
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
                        imageVector = Icons.Filled.TaskAlt,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Soins du poste (${details.tasks.count { !it.isCompleted }} restant(s))",
                        style = MaterialTheme.typography.titleSmall
                    )
                }
                TextButton(
                    onClick = onAddTask,
                    modifier = Modifier.testTag("add_task_btn_${patient.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tâche")
                }
            }

            if (details.tasks.isEmpty()) {
                Text(
                    text = "Aucune tâche planifiée.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    details.tasks.forEach { task ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onToggleTask(task, !task.isCompleted) }
                                .minimumInteractiveComponentSize()
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = task.isCompleted,
                                onCheckedChange = { checked -> onToggleTask(task, checked) },
                                modifier = Modifier.testTag("task_checkbox_${task.id}")
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = task.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                                    color = if (task.isCompleted) {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                                if (task.dueTime.isNotBlank()) {
                                    Text(
                                        text = task.dueTime,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            IconButton(
                                onClick = { onDeleteTask(task.id) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = "Supprimer la tâche",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VitalBadge(
    label: String,
    value: String,
    alertLevel: VitalAlertLevel
) {
    val statusColors = LocalClinicalStatusColors.current
    val (fg, bg) = when (alertLevel) {
        VitalAlertLevel.NORMAL ->
            MaterialTheme.colorScheme.onSurface to MaterialTheme.colorScheme.surfaceContainer
        VitalAlertLevel.WARNING ->
            statusColors.warning to statusColors.warningContainer
        VitalAlertLevel.URGENT ->
            statusColors.urgent to statusColors.urgentContainer
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bg,
        border = if (alertLevel != VitalAlertLevel.NORMAL) {
            BorderStroke(1.dp, fg.copy(alpha = 0.55f))
        } else {
            null
        }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (alertLevel != VitalAlertLevel.NORMAL) {
                Icon(
                    imageVector = Icons.Filled.WarningAmber,
                    contentDescription = "Constante anormale",
                    tint = fg,
                    modifier = Modifier.size(15.dp)
                )
            }
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = fg.copy(alpha = 0.85f)
                )
                Text(
                    text = value,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelLarge,
                    color = fg
                )
            }
        }
    }
}

@Composable
private fun VitalHistoryRow(log: VitalSignLogEntity) {
    val parts = buildList {
        if (log.systolicBp != null || log.diastolicBp != null) {
            add("TA ${log.systolicBp ?: "--"}/${log.diastolicBp ?: "--"}")
        }
        log.heartRate?.let { add("FC $it") }
        log.spo2?.let { add("SpO₂ $it%") }
        log.temperature?.let { add("${String.format(Locale.FRANCE, "%.1f", it)}°C") }
        log.glycemia?.let { add("Gly ${String.format(Locale.FRANCE, "%.2f", it)}") }
    }.joinToString(" • ")

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = formatHour(log.recordedAt),
                fontFamily = JetBrainsMonoFontFamily,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = parts,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun EmptyPatientsState(
    isFiltered: Boolean,
    onAddPatient: () -> Unit,
    onClearFilter: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (isFiltered) Icons.Filled.CheckCircle else Icons.Filled.Favorite,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
            modifier = Modifier.size(56.dp)
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = if (isFiltered) {
                "Aucun patient dans cette catégorie"
            } else {
                "Aucun patient assigné"
            },
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (isFiltered) {
                "Changez de filtre ou ajoutez un nouveau patient pour ce poste."
            } else {
                "Ajoutez les patients de votre secteur pour suivre leurs constantes et soins."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))
        if (isFiltered) {
            OutlinedButton(onClick = onClearFilter) {
                Text("Afficher tous les patients")
            }
        } else {
            Button(onClick = onAddPatient) {
                Text("Ajouter un patient")
            }
        }
    }
}

private fun formatHour(timestampMs: Long): String {
    val formatter = SimpleDateFormat("HH:mm", Locale.FRANCE)
    return formatter.format(Date(timestampMs))
}
