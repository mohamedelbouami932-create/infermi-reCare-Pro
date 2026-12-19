package com.example.ui.calculators

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

enum class CalculatorTab(val labelFr: String) {
    IMC("IMC"),
    DOSE("Dosage"),
    PERFUSION("Perfusion"),
    GLASGOW("Glasgow"),
    GROSSESSE("Grossesse"),
    APGAR("Apgar")
}

enum class HeightUnit(val labelFr: String) {
    CM("cm"),
    M("m")
}

enum class BmiCategory(val labelFr: String, val rangeFr: String, val guidanceFr: String) {
    INSUFFISANCE(
        "Insuffisance pondérale",
        "< 18,5 kg/m²",
        "Risque de dénutrition : évaluer l'état nutritionnel et les apports."
    ),
    NORMAL(
        "Corpulence normale",
        "18,5 – 24,9 kg/m²",
        "Poids adapté à la taille selon les repères de l'OMS."
    ),
    SURPOIDS(
        "Surpoids",
        "25,0 – 29,9 kg/m²",
        "Surveillance métabolique et prévention cardiovasculaire."
    ),
    OBESITE_MODEREE(
        "Obésité modérée (classe I)",
        "30,0 – 34,9 kg/m²",
        "Suivi tensionnel, glycémique et lipidique recommandé."
    ),
    OBESITE_SEVERE(
        "Obésité sévère (classe II)",
        "35,0 – 39,9 kg/m²",
        "Risque cardiovasculaire élevé ; adapter les brassards TA et posologies."
    ),
    OBESITE_MORBIDE(
        "Obésité morbide (classe III)",
        "≥ 40,0 kg/m²",
        "Prise en charge pluridisciplinaire ; vigilance respiratoire et thromboembolique."
    )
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

enum class ApgarSeverity(val labelFr: String, val guidanceFr: String) {
    NORMAL("Bonne adaptation (7–10)", "Soins de routine du nouveau-né et peau à peau"),
    MODERE("Détresse modérée (4–6)", "Stimulation, désobstruction et ventilation au masque si besoin"),
    SEVERE("Détresse sévère (0–3)", "Réanimation néonatale immédiate & appel pédiatre/réa")
}

data class PregnancyResult(
    val ddrDay: Int,
    val ddrMonth: Int,
    val ddrYear: Int,
    val dpaDay: Int,
    val dpaMonth: Int,
    val dpaYear: Int,
    val weeksSA: Int,
    val extraDays: Int,
    val daysRemaining: Int,
    val trimester: Int
) {
    val dpaFormatted: String
        get() = String.format(Locale.FRANCE, "%02d/%02d/%04d", dpaDay, dpaMonth, dpaYear)

    val termFormatted: String
        get() = if (weeksSA >= 0) "$weeksSA SA + $extraDays j" else "—"

    val trimesterLabel: String
        get() = when (trimester) {
            1 -> "1er trimestre (< 15 SA)"
            2 -> "2e trimestre (15 – 28 SA)"
            3 -> "3e trimestre (> 28 SA)"
            else -> "Terme dépassé"
        }
}

object ClinicalPregnancyMath {
    private const val MS_PER_DAY = 86_400_000L
    const val GESTATION_DAYS = 280

    fun compute(
        ddrDay: Int,
        ddrMonth: Int,
        ddrYear: Int,
        todayMillis: Long = System.currentTimeMillis()
    ): PregnancyResult? {
        if (ddrYear !in 1990..2100 || ddrMonth !in 1..12 || ddrDay !in 1..31) return null

        val utc = TimeZone.getTimeZone("UTC")
        val ddrCal = Calendar.getInstance(utc).apply {
            isLenient = false
            clear()
            set(ddrYear, ddrMonth - 1, ddrDay, 0, 0, 0)
        }
        val validDdrMillis = try {
            ddrCal.timeInMillis
        } catch (_: IllegalArgumentException) {
            return null
        }

        val todayCal = Calendar.getInstance(utc).apply {
            timeInMillis = todayMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val diffDays = ((todayCal.timeInMillis - validDdrMillis) / MS_PER_DAY).toInt()
        if (diffDays < 0 || diffDays > 320) return null

        val dpaCal = (ddrCal.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, GESTATION_DAYS)
        }

        val weeks = diffDays / 7
        val extraDays = diffDays % 7
        val remaining = (GESTATION_DAYS - diffDays).coerceAtLeast(0)
        val trimester = when {
            weeks < 15 -> 1
            weeks <= 28 -> 2
            weeks <= 42 -> 3
            else -> 4
        }

        return PregnancyResult(
            ddrDay = ddrDay,
            ddrMonth = ddrMonth,
            ddrYear = ddrYear,
            dpaDay = dpaCal.get(Calendar.DAY_OF_MONTH),
            dpaMonth = dpaCal.get(Calendar.MONTH) + 1,
            dpaYear = dpaCal.get(Calendar.YEAR),
            weeksSA = weeks,
            extraDays = extraDays,
            daysRemaining = remaining,
            trimester = trimester
        )
    }

    fun apgarSeverityFor(total: Int): ApgarSeverity = when {
        total >= 7 -> ApgarSeverity.NORMAL
        total >= 4 -> ApgarSeverity.MODERE
        else -> ApgarSeverity.SEVERE
    }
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
    val motorScore: Int = 6,
    // BMI (IMC) Calculator
    val bmiWeightKg: String = "70",
    val bmiHeight: String = "175",
    val bmiHeightUnit: HeightUnit = HeightUnit.CM,
    val bmiError: String? = null,
    val bmiValue: Double? = null,
    val bmiCategory: BmiCategory? = null,
    val bmiHealthyWeightMinKg: Double? = null,
    val bmiHealthyWeightMaxKg: Double? = null,
    // Pregnancy (DDR / DPA) Calculator
    val ddrDay: String = "",
    val ddrMonth: String = "",
    val ddrYear: String = "",
    val pregnancyError: String? = null,
    val pregnancyResult: PregnancyResult? = null,
    // Apgar Score (Pediatrics)
    val apgarAppearance: Int = 2,
    val apgarPulse: Int = 2,
    val apgarGrimace: Int = 2,
    val apgarActivity: Int = 2,
    val apgarRespiration: Int = 2
) {
    val glasgowTotal: Int get() = eyeScore + verbalScore + motorScore
    val glasgowSeverity: GlasgowSeverity
        get() = when {
            glasgowTotal >= 13 -> GlasgowSeverity.LEGER
            glasgowTotal >= 9 -> GlasgowSeverity.MODERE
            else -> GlasgowSeverity.SEVERE
        }

    val apgarTotal: Int
        get() = apgarAppearance + apgarPulse + apgarGrimace + apgarActivity + apgarRespiration
    val apgarSeverity: ApgarSeverity
        get() = ClinicalPregnancyMath.apgarSeverityFor(apgarTotal)
}

class CalculatorsViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(CalculatorsUiState())
    val uiState: StateFlow<CalculatorsUiState> = _uiState.asStateFlow()

    init {
        recalculateBmi()
        recalculateIv()
        recalculateDose()
        // Default DDR to 14 weeks ago so the calculator shows a realistic example on open
        val defaultDdr = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -98)
        }
        _uiState.update {
            it.copy(
                ddrDay = defaultDdr.get(Calendar.DAY_OF_MONTH).toString(),
                ddrMonth = (defaultDdr.get(Calendar.MONTH) + 1).toString(),
                ddrYear = defaultDdr.get(Calendar.YEAR).toString()
            )
        }
        recalculatePregnancy()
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

    // --- BMI (IMC) Calculator ---
    fun onBmiWeightChanged(value: String) {
        _uiState.update { it.copy(bmiWeightKg = value) }
        recalculateBmi()
    }

    fun onBmiHeightChanged(value: String) {
        _uiState.update { it.copy(bmiHeight = value) }
        recalculateBmi()
    }

    fun onBmiHeightUnitChanged(unit: HeightUnit) {
        val currentState = _uiState.value
        if (currentState.bmiHeightUnit == unit) return
        val currentHeight = parsePositiveNumber(currentState.bmiHeight)
        val convertedHeightText = if (currentHeight != null && currentHeight > 0.0) {
            when (unit) {
                HeightUnit.M -> String.format(Locale.US, "%.2f", currentHeight / 100.0)
                HeightUnit.CM -> (currentHeight * 100.0).roundToInt().toString()
            }
        } else {
            currentState.bmiHeight
        }
        _uiState.update {
            it.copy(
                bmiHeightUnit = unit,
                bmiHeight = convertedHeightText
            )
        }
        recalculateBmi()
    }

    fun resetBmi() {
        _uiState.update {
            it.copy(
                bmiWeightKg = "",
                bmiHeight = "",
                bmiError = "Veuillez saisir le poids et la taille.",
                bmiValue = null,
                bmiCategory = null,
                bmiHealthyWeightMinKg = null,
                bmiHealthyWeightMaxKg = null
            )
        }
    }

    private fun recalculateBmi() {
        val state = _uiState.value
        val weightKg = parsePositiveNumber(state.bmiWeightKg)
        val rawHeight = parsePositiveNumber(state.bmiHeight)

        val heightM = when {
            rawHeight == null -> null
            state.bmiHeightUnit == HeightUnit.CM -> rawHeight / 100.0
            else -> rawHeight
        }

        val error = when {
            state.bmiWeightKg.isBlank() || state.bmiHeight.isBlank() ->
                "Veuillez renseigner le poids et la taille."
            weightKg == null || weightKg <= 0.0 ->
                "Le poids doit être strictement supérieur à 0 kg."
            weightKg > 500.0 ->
                "Poids hors plage clinique (max 500 kg)."
            rawHeight == null || rawHeight <= 0.0 ->
                "La taille doit être strictement supérieure à 0."
            heightM == null || heightM < 0.3 || heightM > 2.8 ->
                when (state.bmiHeightUnit) {
                    HeightUnit.CM -> "La taille doit être comprise entre 30 et 280 cm."
                    HeightUnit.M -> "La taille doit être comprise entre 0,30 et 2,80 m."
                }
            else -> null
        }

        if (error != null || weightKg == null || heightM == null || heightM <= 0.0) {
            _uiState.update {
                it.copy(
                    bmiError = error,
                    bmiValue = null,
                    bmiCategory = null,
                    bmiHealthyWeightMinKg = null,
                    bmiHealthyWeightMaxKg = null
                )
            }
            return
        }

        val heightSquared = heightM * heightM
        val bmi = weightKg / heightSquared
        val category = when {
            bmi < 18.5 -> BmiCategory.INSUFFISANCE
            bmi < 25.0 -> BmiCategory.NORMAL
            bmi < 30.0 -> BmiCategory.SURPOIDS
            bmi < 35.0 -> BmiCategory.OBESITE_MODEREE
            bmi < 40.0 -> BmiCategory.OBESITE_SEVERE
            else -> BmiCategory.OBESITE_MORBIDE
        }

        _uiState.update {
            it.copy(
                bmiError = null,
                bmiValue = bmi,
                bmiCategory = category,
                bmiHealthyWeightMinKg = 18.5 * heightSquared,
                bmiHealthyWeightMaxKg = 24.9 * heightSquared
            )
        }
    }

    // --- Pregnancy Calculator (DDR / DPA / SA) ---
    fun onDdrDatePicked(day: Int, month: Int, year: Int) {
        _uiState.update {
            it.copy(
                ddrDay = day.toString(),
                ddrMonth = month.toString(),
                ddrYear = year.toString()
            )
        }
        recalculatePregnancy()
    }

    fun onDdrDayChanged(value: String) {
        _uiState.update { it.copy(ddrDay = value.filter { c -> c.isDigit() }.take(2)) }
        recalculatePregnancy()
    }

    fun onDdrMonthChanged(value: String) {
        _uiState.update { it.copy(ddrMonth = value.filter { c -> c.isDigit() }.take(2)) }
        recalculatePregnancy()
    }

    fun onDdrYearChanged(value: String) {
        _uiState.update { it.copy(ddrYear = value.filter { c -> c.isDigit() }.take(4)) }
        recalculatePregnancy()
    }

    fun resetPregnancy() {
        _uiState.update {
            it.copy(
                ddrDay = "",
                ddrMonth = "",
                ddrYear = "",
                pregnancyError = "Veuillez saisir la date des dernières règles (DDR).",
                pregnancyResult = null
            )
        }
    }

    private fun recalculatePregnancy() {
        val state = _uiState.value
        val day = state.ddrDay.toIntOrNull()
        val month = state.ddrMonth.toIntOrNull()
        val year = state.ddrYear.toIntOrNull()

        if (day == null || month == null || year == null || state.ddrYear.length < 4) {
            _uiState.update {
                it.copy(
                    pregnancyError = "Veuillez saisir une DDR valide (JJ / MM / AAAA).",
                    pregnancyResult = null
                )
            }
            return
        }

        val result = ClinicalPregnancyMath.compute(day, month, year)
        if (result == null) {
            _uiState.update {
                it.copy(
                    pregnancyError = "Date invalide ou hors plage de grossesse (0 à 45 SA).",
                    pregnancyResult = null
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                pregnancyError = null,
                pregnancyResult = result
            )
        }
    }

    // --- Apgar Score (Pediatrics) ---
    fun setApgarAppearance(score: Int) {
        _uiState.update { it.copy(apgarAppearance = score.coerceIn(0, 2)) }
    }

    fun setApgarPulse(score: Int) {
        _uiState.update { it.copy(apgarPulse = score.coerceIn(0, 2)) }
    }

    fun setApgarGrimace(score: Int) {
        _uiState.update { it.copy(apgarGrimace = score.coerceIn(0, 2)) }
    }

    fun setApgarActivity(score: Int) {
        _uiState.update { it.copy(apgarActivity = score.coerceIn(0, 2)) }
    }

    fun setApgarRespiration(score: Int) {
        _uiState.update { it.copy(apgarRespiration = score.coerceIn(0, 2)) }
    }

    fun resetApgar() {
        _uiState.update {
            it.copy(
                apgarAppearance = 2,
                apgarPulse = 2,
                apgarGrimace = 2,
                apgarActivity = 2,
                apgarRespiration = 2
            )
        }
    }

    private fun parsePositiveNumber(raw: String): Double? {
        val normalized = raw.trim().replace(',', '.')
        if (normalized.isEmpty()) return null
        val parsed = normalized.toDoubleOrNull() ?: return null
        return if (parsed.isFinite()) parsed else null
    }
}
