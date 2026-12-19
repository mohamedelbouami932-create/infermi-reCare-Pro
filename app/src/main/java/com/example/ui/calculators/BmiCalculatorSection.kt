package com.example.ui.calculators

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalClinicalStatusColors
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BmiCalculatorSection(
    state: CalculatorsUiState,
    viewModel: CalculatorsViewModel
) {
    val statusColors = LocalClinicalStatusColors.current
    val category = state.bmiCategory
    val (accentFg, accentBg) = when (category) {
        null -> MaterialTheme.colorScheme.onErrorContainer to MaterialTheme.colorScheme.errorContainer
        BmiCategory.NORMAL -> statusColors.stable to statusColors.stableContainer
        BmiCategory.INSUFFISANCE -> MaterialTheme.colorScheme.tertiary to MaterialTheme.colorScheme.tertiaryContainer
        BmiCategory.SURPOIDS, BmiCategory.OBESITE_MODEREE -> statusColors.warning to statusColors.warningContainer
        BmiCategory.OBESITE_SEVERE, BmiCategory.OBESITE_MORBIDE -> statusColors.urgent to statusColors.urgentContainer
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Result Hero Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = accentBg),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("bmi_result_card")
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "INDICE DE MASSE CORPORELLE (IMC / BMI)",
                        style = MaterialTheme.typography.labelMedium,
                        color = accentFg,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { viewModel.resetBmi() },
                        modifier = Modifier.testTag("bmi_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Réinitialiser le calculateur IMC",
                            tint = accentFg
                        )
                    }
                }

                if (state.bmiError != null || state.bmiValue == null || category == null) {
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
                            text = state.bmiError ?: "Veuillez saisir le poids et la taille.",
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
                                text = String.format(Locale.FRANCE, "%.1f", state.bmiValue),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 42.sp,
                                color = accentFg,
                                modifier = Modifier.testTag("bmi_value_result")
                            )
                            Text(
                                text = "kg/m²",
                                style = MaterialTheme.typography.labelLarge,
                                color = accentFg.copy(alpha = 0.85f)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = category.labelFr,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = accentFg,
                                    modifier = Modifier.testTag("bmi_category_badge")
                                )
                                Text(
                                    text = category.rangeFr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    BmiScaleBar(
                        bmiValue = state.bmiValue,
                        underweightColor = MaterialTheme.colorScheme.tertiary,
                        normalColor = statusColors.stable,
                        warningColor = statusColors.warning,
                        urgentColor = statusColors.urgent,
                        markerColor = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = category.guidanceFr,
                        style = MaterialTheme.typography.bodySmall,
                        color = accentFg.copy(alpha = 0.92f)
                    )

                    if (state.bmiHealthyWeightMinKg != null && state.bmiHealthyWeightMaxKg != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Poids normal estimé pour cette taille : ${
                                String.format(Locale.FRANCE, "%.1f", state.bmiHealthyWeightMinKg)
                            } – ${
                                String.format(Locale.FRANCE, "%.1f", state.bmiHealthyWeightMaxKg)
                            } kg",
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = JetBrainsMonoFontFamily,
                            color = accentFg.copy(alpha = 0.9f)
                        )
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
                    text = "Paramètres anthropométriques",
                    style = MaterialTheme.typography.titleMedium
                )

                OutlinedTextField(
                    value = state.bmiWeightKg,
                    onValueChange = viewModel::onBmiWeightChanged,
                    label = { Text("Poids du patient (kg)") },
                    suffix = { Text("kg") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bmi_weight_input")
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("55", "70", "85", "100").forEach { preset ->
                        FilterChip(
                            selected = state.bmiWeightKg == preset,
                            onClick = { viewModel.onBmiWeightChanged(preset) },
                            label = { Text("$preset kg") },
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
                        value = state.bmiHeight,
                        onValueChange = viewModel::onBmiHeightChanged,
                        label = { Text("Taille (${state.bmiHeightUnit.labelFr})") },
                        suffix = { Text(state.bmiHeightUnit.labelFr) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("bmi_height_input")
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        HeightUnit.entries.forEach { unit ->
                            FilterChip(
                                selected = state.bmiHeightUnit == unit,
                                onClick = { viewModel.onBmiHeightUnitChanged(unit) },
                                label = { Text(unit.labelFr) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("bmi_unit_${unit.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        }

        // WHO Reference Table
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Classification OMS (Adulte)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                BmiCategory.entries.forEach { item ->
                    val isCurrent = state.bmiCategory == item
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isCurrent) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                        } else {
                            Color.Transparent
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.labelFr,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = item.rangeFr,
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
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
                    text = "Formule : IMC (BMI) = Poids (kg) ÷ Taille² (m²). Non applicable tel quel chez l'enfant, la femme enceinte ou les sportifs très musclés.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun BmiScaleBar(
    bmiValue: Double,
    underweightColor: Color,
    normalColor: Color,
    warningColor: Color,
    urgentColor: Color,
    markerColor: Color
) {
    val minBmi = 14f
    val maxBmi = 44f
    val clamped = bmiValue.toFloat().coerceIn(minBmi, maxBmi)
    val fraction = (clamped - minBmi) / (maxBmi - minBmi)

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp)
        ) {
            val barHeight = 8.dp.toPx()
            val barTop = (size.height - barHeight) / 2f
            val totalRange = maxBmi - minBmi

            fun xFor(value: Float): Float = ((value - minBmi) / totalRange) * size.width

            val segments = listOf(
                Triple(minBmi, 18.5f, underweightColor),
                Triple(18.5f, 25.0f, normalColor),
                Triple(25.0f, 30.0f, warningColor),
                Triple(30.0f, maxBmi, urgentColor)
            )
            segments.forEach { (start, end, color) ->
                val left = xFor(start)
                val right = xFor(end)
                drawRoundRect(
                    color = color,
                    topLeft = Offset(left, barTop),
                    size = Size(width = (right - left) - 2.dp.toPx(), height = barHeight),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )
            }

            val markerX = (fraction * size.width).coerceIn(6.dp.toPx(), size.width - 6.dp.toPx())
            drawCircle(
                color = Color.White,
                radius = 7.dp.toPx(),
                center = Offset(markerX, size.height / 2f)
            )
            drawCircle(
                color = markerColor,
                radius = 4.5.dp.toPx(),
                center = Offset(markerX, size.height / 2f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            listOf("14", "18,5", "25", "30", "44").forEach { tick ->
                Text(
                    text = tick,
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
                )
            }
        }
    }
}
