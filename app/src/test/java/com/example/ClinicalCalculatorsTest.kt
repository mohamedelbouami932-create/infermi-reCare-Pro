package com.example

import com.example.ui.calculators.ApgarSeverity
import com.example.ui.calculators.BmiCategory
import com.example.ui.calculators.CalculatorsViewModel
import com.example.ui.calculators.ClinicalPregnancyMath
import com.example.ui.calculators.DoseUnit
import com.example.ui.calculators.DropFactor
import com.example.ui.calculators.DurationUnit
import com.example.ui.calculators.GlasgowSeverity
import com.example.ui.calculators.HeightUnit
import com.example.ui.patients.VitalAlertLevel
import com.example.ui.patients.VitalThresholds
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class ClinicalCalculatorsTest {

    @Test
    fun `iv drip rate calculates standard 500mL over 4h correctly`() {
        val vm = CalculatorsViewModel()
        vm.onIvVolumeChanged("500")
        vm.onIvDurationChanged("4")
        vm.onIvDurationUnitChanged(DurationUnit.HOURS)
        vm.onIvDropFactorChanged(DropFactor.STANDARD)

        val state = vm.uiState.value
        assertNull(state.ivError)
        // (500 * 20) / 240 = 41.67 -> 42 gtt/min; 500 / 4 = 125 mL/h
        assertEquals(42, state.ivDropsPerMin)
        assertEquals(125.0, state.ivMlPerHour ?: 0.0, 0.01)
    }

    @Test
    fun `iv drip rate rejects zero duration to prevent division by zero`() {
        val vm = CalculatorsViewModel()
        vm.onIvVolumeChanged("500")
        vm.onIvDurationChanged("0")

        val state = vm.uiState.value
        assertNotNull(state.ivError)
        assertNull(state.ivDropsPerMin)
        assertNull(state.ivMlPerHour)
    }

    @Test
    fun `dosage calculator handles weight-based mcg conversion accurately`() {
        val vm = CalculatorsViewModel()
        vm.onWeightBasedToggled(true)
        vm.onWeightChanged("70")
        vm.onDosePrescribedChanged("10")
        vm.onDoseUnitChanged(DoseUnit.MCG)
        vm.onConcentrationChanged("1")

        val state = vm.uiState.value
        assertNull(state.doseError)
        // 10 mcg/kg * 70 kg = 700 mcg = 0.7 mg; at 1 mg/mL = 0.7 mL
        assertEquals(0.7, state.doseTotalMg ?: 0.0, 0.001)
        assertEquals(0.7, state.doseVolumeMl ?: 0.0, 0.001)
    }

    @Test
    fun `glasgow score sums Y V M and classifies severity`() {
        val vm = CalculatorsViewModel()
        vm.setEyeScore(2)
        vm.setVerbalScore(2)
        vm.setMotorScore(3)

        val state = vm.uiState.value
        assertEquals(7, state.glasgowTotal)
        assertEquals(GlasgowSeverity.SEVERE, state.glasgowSeverity)
    }

    @Test
    fun `vital thresholds detect fever hypoxia and hypertension`() {
        assertEquals(VitalAlertLevel.URGENT, VitalThresholds.evaluateTemperature(38.9))
        assertEquals(VitalAlertLevel.URGENT, VitalThresholds.evaluateSpo2(90))
        assertEquals(VitalAlertLevel.WARNING, VitalThresholds.evaluateBp(145, 92))
        assertEquals(VitalAlertLevel.NORMAL, VitalThresholds.evaluateBp(120, 78))
    }

    @Test
    fun `bmi calculator computes normal weight and converts cm to m`() {
        val vm = CalculatorsViewModel()
        vm.onBmiWeightChanged("70")
        vm.onBmiHeightChanged("175")

        val state = vm.uiState.value
        assertNull(state.bmiError)
        // 70 / (1.75^2) = 22.857...
        assertEquals(22.86, state.bmiValue ?: 0.0, 0.01)
        assertEquals(BmiCategory.NORMAL, state.bmiCategory)

        vm.onBmiHeightUnitChanged(HeightUnit.M)
        assertEquals("1.75", vm.uiState.value.bmiHeight)
        assertEquals(22.86, vm.uiState.value.bmiValue ?: 0.0, 0.01)
    }

    @Test
    fun `bmi calculator classifies obesity and rejects zero height`() {
        val vm = CalculatorsViewModel()
        vm.onBmiWeightChanged("100")
        vm.onBmiHeightChanged("170")
        assertEquals(BmiCategory.OBESITE_MODEREE, vm.uiState.value.bmiCategory)

        vm.onBmiHeightChanged("0")
        assertNotNull(vm.uiState.value.bmiError)
        assertNull(vm.uiState.value.bmiValue)
    }

    @Test
    fun `apgar score sums criteria and classifies severity`() {
        val vm = CalculatorsViewModel()
        vm.setApgarAppearance(1)
        vm.setApgarPulse(1)
        vm.setApgarGrimace(1)
        vm.setApgarActivity(1)
        vm.setApgarRespiration(1)

        assertEquals(5, vm.uiState.value.apgarTotal)
        assertEquals(ApgarSeverity.MODERE, vm.uiState.value.apgarSeverity)

        vm.setApgarPulse(0)
        vm.setApgarRespiration(0)
        assertEquals(3, vm.uiState.value.apgarTotal)
        assertEquals(ApgarSeverity.SEVERE, vm.uiState.value.apgarSeverity)
    }

    @Test
    fun `pregnancy calculator computes DPA and gestational age SA accurately`() {
        val utc = TimeZone.getTimeZone("UTC")
        val today = Calendar.getInstance(utc).apply {
            clear()
            set(2026, Calendar.APRIL, 11, 0, 0, 0) // 100 days after Jan 1, 2026
        }
        val result = ClinicalPregnancyMath.compute(
            ddrDay = 1,
            ddrMonth = 1,
            ddrYear = 2026,
            todayMillis = today.timeInMillis
        )
        assertNotNull(result)
        // 100 days = 14 SA + 2 j; remaining = 180 days; DPA = Jan 1 + 280 days = Oct 8, 2026
        assertEquals(14, result!!.weeksSA)
        assertEquals(2, result.extraDays)
        assertEquals(180, result.daysRemaining)
        assertEquals(1, result.trimester)
        assertEquals("08/10/2026", result.dpaFormatted)
    }

    @Test
    fun `pregnancy calculator rejects invalid calendar date`() {
        assertNull(ClinicalPregnancyMath.compute(ddrDay = 31, ddrMonth = 2, ddrYear = 2026))
    }
}
