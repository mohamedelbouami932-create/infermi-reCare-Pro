package com.example.ui.calculators

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalClinicalStatusColors
import java.util.Calendar

@Composable
fun PregnancyCalculatorSection(
    state: CalculatorsUiState,
    viewModel: CalculatorsViewModel
) {
    val context = LocalContext.current
    val result = state.pregnancyResult

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (state.pregnancyError == null && result != null) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.errorContainer
                }
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("pregnancy_result_card")
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "DATE PRÉVUE D'ACCOUCHEMENT (DPA)",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (state.pregnancyError == null && result != null) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onErrorContainer
                        }
                    )
                    IconButton(
                        onClick = { viewModel.resetPregnancy() },
                        modifier = Modifier.testTag("pregnancy_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Réinitialiser le calculateur de grossesse"
                        )
                    }
                }

                if (state.pregnancyError != null || result == null) {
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
                            text = state.pregnancyError ?: "Date invalide",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                } else {
                    Text(
                        text = result.dpaFormatted,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 34.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.testTag("pregnancy_dpa_result")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "Âge gestationnel",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = result.termFormatted,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.testTag("pregnancy_term_result")
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "Jours restants",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${result.daysRemaining} j",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    val progress = ((result.weeksSA * 7 + result.extraDays).toFloat() / 280f)
                        .coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { progress },
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = result.trimesterLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Date des dernières règles (DDR)",
                    style = MaterialTheme.typography.titleMedium
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = state.ddrDay,
                        onValueChange = viewModel::onDdrDayChanged,
                        label = { Text("Jour") },
                        placeholder = { Text("JJ") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ddr_day_input")
                    )
                    OutlinedTextField(
                        value = state.ddrMonth,
                        onValueChange = viewModel::onDdrMonthChanged,
                        label = { Text("Mois") },
                        placeholder = { Text("MM") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ddr_month_input")
                    )
                    OutlinedTextField(
                        value = state.ddrYear,
                        onValueChange = viewModel::onDdrYearChanged,
                        label = { Text("Année") },
                        placeholder = { Text("AAAA") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("ddr_year_input")
                    )
                }

                OutlinedButton(
                    onClick = {
                        val cal = Calendar.getInstance()
                        val initYear = state.ddrYear.toIntOrNull() ?: cal.get(Calendar.YEAR)
                        val initMonth = (state.ddrMonth.toIntOrNull() ?: (cal.get(Calendar.MONTH) + 1)) - 1
                        val initDay = state.ddrDay.toIntOrNull() ?: cal.get(Calendar.DAY_OF_MONTH)
                        DatePickerDialog(
                            context,
                            { _, y, m, d -> viewModel.onDdrDatePicked(d, m + 1, y) },
                            initYear,
                            initMonth.coerceIn(0, 11),
                            initDay.coerceIn(1, 31)
                        ).show()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ddr_picker_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.CalendarMonth,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Choisir sur le calendrier")
                }
            }
        }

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
                    text = "Règle de Naegele : DPA = DDR + 40 semaines d'aménorrhée (280 jours). À confirmer par l'échographie de datation.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun ApgarCalculatorSection(
    state: CalculatorsUiState,
    viewModel: CalculatorsViewModel
) {
    val statusColors = LocalClinicalStatusColors.current
    val (badgeFg, badgeBg) = when (state.apgarSeverity) {
        ApgarSeverity.NORMAL -> statusColors.stable to statusColors.stableContainer
        ApgarSeverity.MODERE -> statusColors.warning to statusColors.warningContainer
        ApgarSeverity.SEVERE -> statusColors.urgent to statusColors.urgentContainer
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = badgeBg),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("apgar_result_card")
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SCORE D'APGAR (NOUVEAU-NÉ)",
                        style = MaterialTheme.typography.labelMedium,
                        color = badgeFg
                    )
                    TextButton(
                        onClick = { viewModel.resetApgar() },
                        modifier = Modifier.testTag("apgar_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = null,
                            tint = badgeFg,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Réinitialiser", color = badgeFg)
                    }
                }

                Text(
                    text = "${state.apgarTotal} / 10",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 38.sp,
                    color = badgeFg,
                    modifier = Modifier.testTag("apgar_score_value")
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = state.apgarSeverity.labelFr,
                    style = MaterialTheme.typography.titleSmall,
                    color = badgeFg
                )
                Text(
                    text = state.apgarSeverity.guidanceFr,
                    style = MaterialTheme.typography.bodySmall,
                    color = badgeFg.copy(alpha = 0.9f)
                )
            }
        }

        ApgarCriteriaCard(
            title = "A — Apparence (Coloration)",
            selectedScore = state.apgarAppearance,
            options = listOf(
                2 to "Totalement rose",
                1 to "Corps rose, extrémités bleues (acrocyanose)",
                0 to "Pâle ou cyanose généralisée"
            ),
            onSelect = viewModel::setApgarAppearance,
            tagPrefix = "apgar_app"
        )
        ApgarCriteriaCard(
            title = "P — Pouls (Fréquence cardiaque)",
            selectedScore = state.apgarPulse,
            options = listOf(
                2 to "≥ 100 battements / min",
                1 to "< 100 battements / min",
                0 to "Absent (0 bpm)"
            ),
            onSelect = viewModel::setApgarPulse,
            tagPrefix = "apgar_pulse"
        )
        ApgarCriteriaCard(
            title = "G — Grimace (Réactivité à la stimulation)",
            selectedScore = state.apgarGrimace,
            options = listOf(
                2 to "Cri vigoureux, toux ou éternuement",
                1 to "Grimace ou faible réaction",
                0 to "Aucune réaction"
            ),
            onSelect = viewModel::setApgarGrimace,
            tagPrefix = "apgar_grimace"
        )
        ApgarCriteriaCard(
            title = "A — Activité (Tonus musculaire)",
            selectedScore = state.apgarActivity,
            options = listOf(
                2 to "Mouvements actifs, membres fléchis",
                1 to "Légère flexion des extrémités",
                0 to "Hypotonie globale (flasque)"
            ),
            onSelect = viewModel::setApgarActivity,
            tagPrefix = "apgar_activity"
        )
        ApgarCriteriaCard(
            title = "R — Respiration",
            selectedScore = state.apgarRespiration,
            options = listOf(
                2 to "Régulière, cri franc",
                1 to "Lente, irrégulière, gémissante",
                0 to "Absente (apnée)"
            ),
            onSelect = viewModel::setApgarRespiration,
            tagPrefix = "apgar_resp"
        )
    }
}

@Composable
private fun ApgarCriteriaCard(
    title: String,
    selectedScore: Int,
    options: List<Pair<Int, String>>,
    onSelect: (Int) -> Unit,
    tagPrefix: String
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            options.forEach { (score, label) ->
                val isSelected = selectedScore == score
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(role = Role.RadioButton) { onSelect(score) }
                        .minimumInteractiveComponentSize()
                        .testTag("${tagPrefix}_$score")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = isSelected, onClick = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "$score",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.width(20.dp)
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
