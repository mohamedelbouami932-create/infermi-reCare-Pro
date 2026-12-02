package com.example.ui.calculators

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.roundToInt

enum class CalculatorTab(val labelFr: String) {
    PERFUSION("Perfusion"),
    DOSE("Dosage"),
    GLASGOW("Glasgow")
}

enum class DurationUnit(val labelFr: String) {
    HOURS("Heures"),
    MINUTES("Minutes")
}

enum class DropFactor(val gttPerMl: Int, val labelFr: String, val detailFr: String) {
    STANDARD(20, "20 gtt/mL", "Tubulure standard"),
    MICRODRIP(60, "60 gtt/mL", "Microperfuseur / Pédiatrie"),
    TRANSFUSION(15, "15 gtt/mL", "Transfuseur")
}

enum class DoseUnit(val labelFr: String) {
    MG("mg"),
    MCG("mcg (µg)")
}

enum class GlasgowSeverity(val labelFr: String, val guidanceFr: String) {
    LEGER("Traumatisme léger / État conservé (13–15)", "Surveillance neurologique standard"),
    MODERE("Altération modérée (9–12)", "Surveillance rapprochée & avis médical"),
    SEVERE("Coma / Détresse sévère (3–8)", "Risque d'obstruction des VAS — alerte réanimation")
}

data class CalculatorsUiState(
    val selectedTab: CalculatorTab = CalculatorTab.PERFUSION,
    // IV Drip Rate
    val ivVolumeMl: String = "500",
    val ivDuration: String = "4",
    val ivDurationUnit: DurationUnit = DurationUnit.HOURS,
    val ivDropFactor: DropFactor = DropFactor.STANDARD,
    val ivError: String? = null,
    val ivDropsPerMin: Int? = null,
    val ivDropsPerMinExact: Double? = null,
    val ivMlPerHour: Double? = null,
    // Dosage Calculator
    val dosePrescribed: String = "500",
    val doseUnit: DoseUnit = DoseUnit.MG,
    val concentrationMgPerMl: String = "100",
    val isWeightBased: Boolean = false,
    val patientWeightKg: String = "70",
    val doseError: String? = null,
    val doseTotalMg: Double? = null,
    val doseVolumeMl: Double? = null,
    // Glasgow Coma Scale
    val eyeScore: Int = 4,
    val verbalScore: Int = 5,
    val motorScore: Int = 6
) {
    val glasgowTotal: Int get() = eyeScore + verbalScore + motorScore
    val glasgowSeverity: GlasgowSeverity
        get() = when {
            glasgowTotal >= 13 -> GlasgowSeverity.LEGER
            glasgowTotal >= 9 -> GlasgowSeverity.MODERE
            else -> GlasgowSeverity.SEVERE
        }
}

class CalculatorsViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(CalculatorsUiState())
    val uiState: StateFlow<CalculatorsUiState> = _uiState.asStateFlow()

    init {
        recalculateIv()
        recalculateDose()
    }

    fun selectTab(tab: CalculatorTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    // --- IV Drip Rate ---
    fun onIvVolumeChanged(value: String) {
        _uiState.update { it.copy(ivVolumeMl = value) }
        recalculateIv()
    }

    fun onIvDurationChanged(value: String) {
        _uiState.update { it.copy(ivDuration = value) }
        recalculateIv()
    }

    fun onIvDurationUnitChanged(unit: DurationUnit) {
        _uiState.update { it.copy(ivDurationUnit = unit) }
        recalculateIv()
    }

    fun onIvDropFactorChanged(factor: DropFactor) {
        _uiState.update { it.copy(ivDropFactor = factor) }
        recalculateIv()
    }

    fun resetIv() {
        _uiState.update {
            it.copy(
                ivVolumeMl = "",
                ivDuration = "",
                ivError = "Veuillez saisir le volume et la durée.",
                ivDropsPerMin = null,
                ivDropsPerMinExact = null,
                ivMlPerHour = null
            )
        }
    }

    private fun recalculateIv() {
        val state = _uiState.value
        val volume = parsePositiveNumber(state.ivVolumeMl)
        val duration = parsePositiveNumber(state.ivDuration)

        val error = when {
            state.ivVolumeMl.isBlank() || state.ivDuration.isBlank() ->
                "Veuillez renseigner le volume et la durée."
            volume == null || volume <= 0.0 ->
                "Le volume doit être strictement supérieur à 0 mL."
            volume > 20_000.0 ->
                "Volume anormalement élevé (max 20 000 mL)."
            duration == null || duration <= 0.0 ->
                "La durée doit être strictement supérieure à 0."
            else -> null
        }

        if (error != null || volume == null || duration == null) {
            _uiState.update {
                it.copy(
                    ivError = error,
                    ivDropsPerMin = null,
                    ivDropsPerMinExact = null,
                    ivMlPerHour = null
                )
            }
            return
        }

        val durationMinutes = when (state.ivDurationUnit) {
            DurationUnit.HOURS -> duration * 60.0
            DurationUnit.MINUTES -> duration
        }
        val durationHours = durationMinutes / 60.0

        if (durationMinutes <= 0.0 || durationHours <= 0.0) {
            _uiState.update {
                it.copy(
                    ivError = "Division par zéro impossible : durée invalide.",
                    ivDropsPerMin = null,
                    ivDropsPerMinExact = null,
                    ivMlPerHour = null
                )
            }
            return
        }

        val exactDropsPerMin = (volume * state.ivDropFactor.gttPerMl) / durationMinutes
        val mlPerHour = volume / durationHours

        _uiState.update {
            it.copy(
                ivError = null,
                ivDropsPerMin = exactDropsPerMin.roundToInt(),
                ivDropsPerMinExact = exactDropsPerMin,
                ivMlPerHour = mlPerHour
            )
        }
    }

    // --- Dosage Calculator ---
    fun onDosePrescribedChanged(value: String) {
        _uiState.update { it.copy(dosePrescribed = value) }
        recalculateDose()
    }

    fun onDoseUnitChanged(unit: DoseUnit) {
        _uiState.update { it.copy(doseUnit = unit) }
        recalculateDose()
    }

    fun onConcentrationChanged(value: String) {
        _uiState.update { it.copy(concentrationMgPerMl = value) }
        recalculateDose()
    }

    fun onWeightBasedToggled(enabled: Boolean) {
        _uiState.update { it.copy(isWeightBased = enabled) }
        recalculateDose()
    }

    fun onWeightChanged(value: String) {
        _uiState.update { it.copy(patientWeightKg = value) }
        recalculateDose()
    }

    fun resetDose() {
        _uiState.update {
            it.copy(
                dosePrescribed = "",
                concentrationMgPerMl = "",
                doseError = "Veuillez saisir la dose prescrite et la concentration.",
                doseTotalMg = null,
                doseVolumeMl = null
            )
        }
    }

    private fun recalculateDose() {
        val state = _uiState.value
        val prescribed = parsePositiveNumber(state.dosePrescribed)
        val concentration = parsePositiveNumber(state.concentrationMgPerMl)
        val weight = if (state.isWeightBased) parsePositiveNumber(state.patientWeightKg) else 1.0

        val error = when {
            state.dosePrescribed.isBlank() || state.concentrationMgPerMl.isBlank() ->
                "Veuillez saisir la dose prescrite et la concentration."
            prescribed == null || prescribed <= 0.0 ->
                "La dose prescrite doit être strictement positive."
            concentration == null || concentration <= 0.0 ->
                "La concentration doit être strictement supérieure à 0 mg/mL."
            state.isWeightBased && state.patientWeightKg.isBlank() ->
                "Veuillez saisir le poids du patient en kg."
            state.isWeightBased && (weight == null || weight <= 0.0 || weight > 350.0) ->
                "Le poids du patient doit être compris entre 0,1 et 350 kg."
            else -> null
        }

        if (error != null || prescribed == null || concentration == null || weight == null) {
            _uiState.update {
                it.copy(
                    doseError = error,
                    doseTotalMg = null,
                    doseVolumeMl = null
                )
            }
            return
        }

        val unitFactorToMg = when (state.doseUnit) {
            DoseUnit.MG -> 1.0
            DoseUnit.MCG -> 0.001
        }
        val totalMg = prescribed * unitFactorToMg * (if (state.isWeightBased) weight else 1.0)
        val volumeMl = totalMg / concentration

        _uiState.update {
            it.copy(
                doseError = null,
                doseTotalMg = totalMg,
                doseVolumeMl = volumeMl
            )
        }
    }

    // --- Glasgow Coma Scale ---
    fun setEyeScore(score: Int) {
        _uiState.update { it.copy(eyeScore = score.coerceIn(1, 4)) }
    }

    fun setVerbalScore(score: Int) {
        _uiState.update { it.copy(verbalScore = score.coerceIn(1, 5)) }
    }

    fun setMotorScore(score: Int) {
        _uiState.update { it.copy(motorScore = score.coerceIn(1, 6)) }
    }

    fun resetGlasgow() {
        _uiState.update { it.copy(eyeScore = 4, verbalScore = 5, motorScore = 6) }
    }

    private fun parsePositiveNumber(raw: String): Double? {
        val normalized = raw.trim().replace(',', '.')
        if (normalized.isEmpty()) return null
        val parsed = normalized.toDoubleOrNull() ?: return null
        return if (parsed.isFinite()) parsed else null
    }
}
