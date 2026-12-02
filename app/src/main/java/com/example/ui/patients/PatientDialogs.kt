package com.example.ui.patients

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.PatientAcuity
import com.example.data.local.PatientEntity

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddPatientDialog(
    onDismiss: () -> Unit,
    onConfirm: (roomBed: String, initials: String, diagnosisNotes: String, acuity: PatientAcuity) -> Unit
) {
    var roomBed by remember { mutableStateOf("") }
    var initials by remember { mutableStateOf("") }
    var diagnosis by remember { mutableStateOf("") }
    var acuity by remember { mutableStateOf(PatientAcuity.STABLE) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nouveau patient de garde") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = roomBed,
                    onValueChange = { roomBed = it; errorMsg = null },
                    label = { Text("Chambre / Lit *") },
                    placeholder = { Text("Ex : Ch. 204 • Lit A") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_patient_room_input")
                )
                OutlinedTextField(
                    value = initials,
                    onValueChange = { initials = it.take(6); errorMsg = null },
                    label = { Text("Initiales *") },
                    placeholder = { Text("Ex : M.B.") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_patient_initials_input")
                )
                OutlinedTextField(
                    value = diagnosis,
                    onValueChange = { diagnosis = it },
                    label = { Text("Motif / Notes cliniques") },
                    placeholder = { Text("Ex : Post-op J1, antibiothérapie IV...") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_patient_notes_input")
                )

                Text(
                    text = "Niveau de vigilance",
                    style = MaterialTheme.typography.titleSmall
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PatientAcuity.entries.forEach { level ->
                        FilterChip(
                            selected = acuity == level,
                            onClick = { acuity = level },
                            label = { Text(level.labelFr) },
                            modifier = Modifier.testTag("dialog_acuity_${level.name.lowercase()}")
                        )
                    }
                }

                if (errorMsg != null) {
                    Text(
                        text = errorMsg.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (roomBed.isBlank() || initials.isBlank()) {
                        errorMsg = "La chambre/lit et les initiales sont obligatoires."
                    } else {
                        onConfirm(roomBed, initials, diagnosis, acuity)
                    }
                },
                modifier = Modifier.testTag("dialog_save_patient_button")
            ) {
                Text("Ajouter")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
}

@Composable
fun LogVitalsDialog(
    patient: PatientEntity,
    onDismiss: () -> Unit,
    onConfirm: (
        systolic: Int?,
        diastolic: Int?,
        heartRate: Int?,
        spo2: Int?,
        temperature: Double?,
        glycemia: Double?
    ) -> Unit
) {
    var pas by remember { mutableStateOf("") }
    var pad by remember { mutableStateOf("") }
    var fc by remember { mutableStateOf("") }
    var spo2 by remember { mutableStateOf("") }
    var temp by remember { mutableStateOf("") }
    var gly by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Constantes • ${patient.initials} (${patient.roomBed})") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = pas,
                        onValueChange = { pas = it; errorMsg = null },
                        label = { Text("TA Sys") },
                        placeholder = { Text("120") },
                        suffix = { Text("mmHg") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("vital_pas_input")
                    )
                    OutlinedTextField(
                        value = pad,
                        onValueChange = { pad = it; errorMsg = null },
                        label = { Text("TA Dia") },
                        placeholder = { Text("80") },
                        suffix = { Text("mmHg") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("vital_pad_input")
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = fc,
                        onValueChange = { fc = it; errorMsg = null },
                        label = { Text("FC") },
                        placeholder = { Text("75") },
                        suffix = { Text("bpm") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("vital_fc_input")
                    )
                    OutlinedTextField(
                        value = spo2,
                        onValueChange = { spo2 = it; errorMsg = null },
                        label = { Text("SpO₂") },
                        placeholder = { Text("98") },
                        suffix = { Text("%") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("vital_spo2_input")
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = temp,
                        onValueChange = { temp = it; errorMsg = null },
                        label = { Text("Temp.") },
                        placeholder = { Text("37.2") },
                        suffix = { Text("°C") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("vital_temp_input")
                    )
                    OutlinedTextField(
                        value = gly,
                        onValueChange = { gly = it; errorMsg = null },
                        label = { Text("Glycémie") },
                        placeholder = { Text("1.05") },
                        suffix = { Text("g/L") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("vital_gly_input")
                    )
                }

                if (errorMsg != null) {
                    Text(
                        text = errorMsg.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsedPas = pas.trim().toIntOrNull()
                    val parsedPad = pad.trim().toIntOrNull()
                    val parsedFc = fc.trim().toIntOrNull()
                    val parsedSpo2 = spo2.trim().toIntOrNull()
                    val parsedTemp = temp.trim().replace(',', '.').toDoubleOrNull()
                    val parsedGly = gly.trim().replace(',', '.').toDoubleOrNull()

                    val hasAny = listOf(
                        parsedPas,
                        parsedPad,
                        parsedFc,
                        parsedSpo2,
                        parsedTemp,
                        parsedGly
                    ).any { it != null }

                    val validationError = when {
                        !hasAny -> "Saisissez au moins une constante vitale."
                        parsedSpo2 != null && (parsedSpo2 < 30 || parsedSpo2 > 100) ->
                            "SpO₂ doit être comprise entre 30 et 100 %."
                        parsedTemp != null && (parsedTemp < 30.0 || parsedTemp > 44.0) ->
                            "Température hors plage physiologique (30 – 44 °C)."
                        parsedFc != null && (parsedFc < 20 || parsedFc > 260) ->
                            "Fréquence cardiaque invalide (20 – 260 bpm)."
                        parsedPas != null && (parsedPas < 40 || parsedPas > 280) ->
                            "TA systolique invalide."
                        parsedPad != null && (parsedPad < 20 || parsedPad > 180) ->
                            "TA diastolique invalide."
                        parsedGly != null && (parsedGly <= 0.0 || parsedGly > 15.0) ->
                            "Glycémie invalide (g/L)."
                        else -> null
                    }

                    if (validationError != null) {
                        errorMsg = validationError
                    } else {
                        onConfirm(parsedPas, parsedPad, parsedFc, parsedSpo2, parsedTemp, parsedGly)
                    }
                },
                modifier = Modifier.testTag("dialog_save_vitals_button")
            ) {
                Text("Enregistrer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
}

@Composable
fun AddTaskDialog(
    patient: PatientEntity,
    onDismiss: () -> Unit,
    onConfirm: (title: String, dueTime: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var dueTime by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ajouter un soin • ${patient.initials}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; errorMsg = null },
                    label = { Text("Soin / Tâche *") },
                    placeholder = { Text("Ex : Pansement, Bilan sanguin, ATB IV") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_task_title_input")
                )
                OutlinedTextField(
                    value = dueTime,
                    onValueChange = { dueTime = it },
                    label = { Text("Horaire prévu (optionnel)") },
                    placeholder = { Text("Ex : 14h00") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_task_time_input")
                )
                if (errorMsg != null) {
                    Text(
                        text = errorMsg.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isBlank()) {
                        errorMsg = "Veuillez décrire la tâche ou le soin."
                    } else {
                        onConfirm(title, dueTime)
                    }
                },
                modifier = Modifier.testTag("dialog_save_task_button")
            ) {
                Text("Ajouter")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
}

@Composable
fun ConfirmDeletePatientDialog(
    patient: PatientEntity,
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Retirer ce patient ?") },
        text = {
            Text(
                "Le dossier de ${patient.initials} (${patient.roomBed}), ses constantes et ses tâches seront supprimés de la liste de garde."
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmDelete,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("confirm_delete_patient_button")
            ) {
                Text("Supprimer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
}
