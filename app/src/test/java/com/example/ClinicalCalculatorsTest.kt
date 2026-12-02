package com.example

import com.example.ui.calculators.CalculatorsViewModel
import com.example.ui.calculators.DoseUnit
import com.example.ui.calculators.DropFactor
import com.example.ui.calculators.DurationUnit
import com.example.ui.calculators.GlasgowSeverity
import com.example.ui.patients.VitalAlertLevel
import com.example.ui.patients.VitalThresholds
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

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
}
