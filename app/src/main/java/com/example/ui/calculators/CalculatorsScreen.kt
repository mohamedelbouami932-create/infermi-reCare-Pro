package com.example.ui.calculators

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.PregnantWoman
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalClinicalStatusColors
import java.util.Locale

@Composable
fun CalculatorsScreen(
    modifier: Modifier = Modifier,
    viewModel: CalculatorsViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .testTag("calculator_tab_selector"),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CalculatorTab.entries.forEach { tab ->
                    val icon = when (tab) {
                        CalculatorTab.IMC -> Icons.Filled.MonitorWeight
                        CalculatorTab.PERFUSION -> Icons.Filled.WaterDrop
                        CalculatorTab.DOSE -> Icons.Filled.Medication
                        CalculatorTab.GLASGOW -> Icons.Filled.Psychology
                        CalculatorTab.GROSSESSE -> Icons.Filled.PregnantWoman
                        CalculatorTab.APGAR -> Icons.Filled.ChildCare
                    }
                    FilterChip(
                        selected = state.selectedTab == tab,
                        onClick = { viewModel.selectTab(tab) },
                        label = {
                            Text(
                                text = tab.labelFr,
                                maxLines = 1,
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("calc_tab_${tab.name.lowercase()}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            AnimatedContent(
                targetState = state.selectedTab,
                label = "calculator_content"
            ) { tab ->
                when (tab) {
                    CalculatorTab.IMC -> BmiCalculatorSection(state, viewModel)
                    CalculatorTab.PERFUSION -> IvDripCalculatorSection(state, viewModel)
                    CalculatorTab.DOSE -> DosageCalculatorSection(state, viewModel)
                    CalculatorTab.GLASGOW -> GlasgowCalculatorSection(state, viewModel)
                    CalculatorTab.GROSSESSE -> PregnancyCalculatorSection(state, viewModel)
                    CalculatorTab.APGAR -> ApgarCalculatorSection(state, viewModel)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IvDripCalculatorSection(
    state: CalculatorsUiState,
    viewModel: CalculatorsViewModel
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Result Hero Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (state.ivError == null) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.errorContainer
                }
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("iv_result_card")
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "DÉBIT DE PERFUSION",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (state.ivError == null) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onErrorContainer
                        }
                    )
                    IconButton(
                        onClick = { viewModel.resetIv() },
                        modifier = Modifier.testTag("iv_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Réinitialiser le calculateur"
                        )
                    }
                }

                if (state.ivError != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Text(
                            text = state.ivError,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(
                                text = "${state.ivDropsPerMin}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 42.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.testTag("iv_drops_result")
                            )
                            Text(
                                text = "gouttes / min  (exact : ${
                                    String.format(Locale.FRANCE, "%.1f", state.ivDropsPerMinExact ?: 0.0)
                                })",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = "${
                                        String.format(Locale.FRANCE, "%.1f", state.ivMlPerHour ?: 0.0)
                                    } mL/h",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.testTag("iv_ml_hour_result")
                                )
                                Text(
                                    text = "Pompe / PSE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Inputs Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Paramètres de la perfusion",
                    style = MaterialTheme.typography.titleMedium
                )

                OutlinedTextField(
                    value = state.ivVolumeMl,
                    onValueChange = viewModel::onIvVolumeChanged,
                    label = { Text("Volume total à perfuser (mL)") },
                    suffix = { Text("mL") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("iv_volume_input")
                )

                // Quick Volume Presets
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("100", "250", "500", "1000").forEach { preset ->
                        FilterChip(
                            selected = state.ivVolumeMl == preset,
                            onClick = { viewModel.onIvVolumeChanged(preset) },
                            label = { Text("$preset mL") },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = state.ivDuration,
                        onValueChange = viewModel::onIvDurationChanged,
                        label = { Text("Durée") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("iv_duration_input")
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        DurationUnit.entries.forEach { unit ->
                            FilterChip(
                                selected = state.ivDurationUnit == unit,
                                onClick = { viewModel.onIvDurationUnitChanged(unit) },
                                label = { Text(unit.labelFr) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("iv_unit_${unit.name.lowercase()}")
                            )
                        }
                    }
                }

                Text(
                    text = "Facteur de gouttes (calibre tubulure)",
                    style = MaterialTheme.typography.titleSmall
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DropFactor.entries.forEach { factor ->
                        val selected = state.ivDropFactor == factor
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(role = Role.RadioButton) {
                                    viewModel.onIvDropFactorChanged(factor)
                                }
                                .minimumInteractiveComponentSize()
                                .testTag("iv_factor_${factor.gttPerMl}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selected,
                                    onClick = null
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = factor.labelFr,
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = factor.detailFr,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        FormulaNoteCard(
            text = "Formule : Débit (gtt/min) = (Volume mL × Facteur gtt/mL) ÷ Durée (minutes)."
        )
    }
}

@Composable
private fun DosageCalculatorSection(
    state: CalculatorsUiState,
    viewModel: CalculatorsViewModel
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Result Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (state.doseError == null) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.errorContainer
                }
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("dose_result_card")
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "VOLUME À ADMINISTRER",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (state.doseError == null) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onErrorContainer
                        }
                    )
                    IconButton(
                        onClick = { viewModel.resetDose() },
                        modifier = Modifier.testTag("dose_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Réinitialiser le calcul de dose"
                        )
                    }
                }

                if (state.doseError != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Text(
                            text = state.doseError,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                } else {
                    Text(
                        text = "${
                            String.format(Locale.FRANCE, "%.2f", state.doseVolumeMl ?: 0.0)
                        } mL",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 40.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.testTag("dose_volume_result")
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Dose totale calculée : ${
                            String.format(Locale.FRANCE, "%.3f", state.doseTotalMg ?: 0.0)
                        } mg",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    )
                }
            }
        }

        // Inputs Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Calcul selon le poids (kg)",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "Ex : posologie pédiatrique ou réanimation (mg/kg)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = state.isWeightBased,
                        onCheckedChange = viewModel::onWeightBasedToggled,
                        modifier = Modifier.testTag("dose_weight_switch")
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = state.dosePrescribed,
                        onValueChange = viewModel::onDosePrescribedChanged,
                        label = {
                            Text(
                                if (state.isWeightBased) {
                                    "Dose prescrite (${state.doseUnit.name.lowercase()}/kg)"
                                } else {
                                    "Dose prescrite"
                                }
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dose_prescribed_input")
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        DoseUnit.entries.forEach { unit ->
                            FilterChip(
                                selected = state.doseUnit == unit,
                                onClick = { viewModel.onDoseUnitChanged(unit) },
                                label = { Text(unit.labelFr) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag("dose_unit_${unit.name.lowercase()}")
                            )
                        }
                    }
                }

                if (state.isWeightBased) {
                    OutlinedTextField(
                        value = state.patientWeightKg,
                        onValueChange = viewModel::onWeightChanged,
                        label = { Text("Poids du patient (kg)") },
                        suffix = { Text("kg") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dose_weight_input")
                    )
                }

                OutlinedTextField(
                    value = state.concentrationMgPerMl,
                    onValueChange = viewModel::onConcentrationChanged,
                    label = { Text("Concentration disponible (mg/mL)") },
                    suffix = { Text("mg/mL") },
                    supportingText = {
                        Text("Astuce : ampoule de 100 mg dans 5 mL = 20 mg/mL")
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dose_concentration_input")
                )
            }
        }

        FormulaNoteCard(
            text = "Règle de trois : Volume (mL) = Dose totale (mg) ÷ Concentration (mg/mL). 1 mg = 1 000 mcg."
        )
    }
}

@Composable
private fun GlasgowCalculatorSection(
    state: CalculatorsUiState,
    viewModel: CalculatorsViewModel
) {
    val statusColors = LocalClinicalStatusColors.current
    val (badgeTextColor, badgeBgColor) = when (state.glasgowSeverity) {
        GlasgowSeverity.LEGER -> statusColors.stable to statusColors.stableContainer
        GlasgowSeverity.MODERE -> statusColors.warning to statusColors.warningContainer
        GlasgowSeverity.SEVERE -> statusColors.urgent to statusColors.urgentContainer
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Total Score Banner
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = badgeBgColor),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("glasgow_result_card")
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SCORE DE GLASGOW (GCS)",
                        style = MaterialTheme.typography.labelMedium,
                        color = badgeTextColor
                    )
                    TextButton(
                        onClick = { viewModel.resetGlasgow() },
                        modifier = Modifier.testTag("glasgow_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = null,
                            tint = badgeTextColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Réinitialiser", color = badgeTextColor)
                    }
                }

                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "${state.glasgowTotal} / 15",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 38.sp,
                        color = badgeTextColor,
                        modifier = Modifier.testTag("glasgow_score_value")
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                        modifier = Modifier.padding(bottom = 6.dp)
                    ) {
                        Text(
                            text = "Y${state.eyeScore} + V${state.verbalScore} + M${state.motorScore}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.labelLarge,
                            color = badgeTextColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = state.glasgowSeverity.labelFr,
                    style = MaterialTheme.typography.titleSmall,
                    color = badgeTextColor
                )
                Text(
                    text = state.glasgowSeverity.guidanceFr,
                    style = MaterialTheme.typography.bodySmall,
                    color = badgeTextColor.copy(alpha = 0.9f)
                )
            }
        }

        // Eye Opening (Y: 1-4)
        GlasgowCriteriaCard(
            title = "Ouverture des yeux (Y)",
            selectedScore = state.eyeScore,
            options = listOf(
                4 to "Spontanée",
                3 to "À la demande verbale",
                2 to "À la stimulation douloureuse",
                1 to "Aucune ouverture"
            ),
            onSelect = viewModel::setEyeScore,
            tagPrefix = "gcs_eye"
        )

        // Verbal Response (V: 1-5)
        GlasgowCriteriaCard(
            title = "Réponse verbale (V)",
            selectedScore = state.verbalScore,
            options = listOf(
                5 to "Orientée et cohérente",
                4 to "Confuse / désorientée",
                3 to "Mots inappropriés",
                2 to "Sons incompréhensibles",
                1 to "Aucune réponse verbale"
            ),
            onSelect = viewModel::setVerbalScore,
            tagPrefix = "gcs_verbal"
        )

        // Motor Response (M: 1-6)
        GlasgowCriteriaCard(
            title = "Réponse motrice (M)",
            selectedScore = state.motorScore,
            options = listOf(
                6 to "Obéit aux ordres simples",
                5 to "Orientée à la douleur (chasse le stimulus)",
                4 to "Évitement non adapté (retrait)",
                3 to "Flexion stéréotypée (décortication)",
                2 to "Extension stéréotypée (décérébration)",
                1 to "Aucune réponse motrice"
            ),
            onSelect = viewModel::setMotorScore,
            tagPrefix = "gcs_motor"
        )
    }
}

@Composable
private fun GlasgowCriteriaCard(
    title: String,
    selectedScore: Int,
    options: List<Pair<Int, String>>,
    onSelect: (Int) -> Unit,
    tagPrefix: String
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            options.forEach { (score, description) ->
                val isSelected = selectedScore == score
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(role = Role.RadioButton) { onSelect(score) }
                        .minimumInteractiveComponentSize()
                        .testTag("${tagPrefix}_$score")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "$score",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.width(24.dp)
                        )
                        Text(
                            text = description,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FormulaNoteCard(text: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
