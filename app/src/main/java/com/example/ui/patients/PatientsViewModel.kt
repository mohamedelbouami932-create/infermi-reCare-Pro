package com.example.ui.patients

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.PatientAcuity
import com.example.data.local.PatientEntity
import com.example.data.local.PatientWithDetails
import com.example.data.local.VitalSignLogEntity
import com.example.data.repository.ClinicalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class VitalAlertLevel {
    NORMAL,
    WARNING,
    URGENT
}

object VitalThresholds {
    fun evaluateBp(systolic: Int?, diastolic: Int?): VitalAlertLevel {
        if (systolic == null && diastolic == null) return VitalAlertLevel.NORMAL
        return when {
            (systolic != null && (systolic >= 160 || systolic < 90)) ||
                (diastolic != null && diastolic >= 100) -> VitalAlertLevel.URGENT
            (systolic != null && systolic > 140) ||
                (diastolic != null && diastolic > 90) -> VitalAlertLevel.WARNING
            else -> VitalAlertLevel.NORMAL
        }
    }

    fun evaluateHeartRate(fc: Int?): VitalAlertLevel {
        if (fc == null) return VitalAlertLevel.NORMAL
        return when {
            fc > 120 || fc < 45 -> VitalAlertLevel.URGENT
            fc > 100 || fc < 55 -> VitalAlertLevel.WARNING
            else -> VitalAlertLevel.NORMAL
        }
    }

    fun evaluateSpo2(spo2: Int?): VitalAlertLevel {
        if (spo2 == null) return VitalAlertLevel.NORMAL
        return when {
            spo2 < 92 -> VitalAlertLevel.URGENT
            spo2 <= 94 -> VitalAlertLevel.WARNING
            else -> VitalAlertLevel.NORMAL
        }
    }

    fun evaluateTemperature(temp: Double?): VitalAlertLevel {
        if (temp == null) return VitalAlertLevel.NORMAL
        return when {
            temp > 38.5 || temp < 35.5 -> VitalAlertLevel.URGENT
            temp >= 38.0 || temp < 36.0 -> VitalAlertLevel.WARNING
            else -> VitalAlertLevel.NORMAL
        }
    }

    fun evaluateGlycemia(gly: Double?): VitalAlertLevel {
        if (gly == null) return VitalAlertLevel.NORMAL
        return when {
            gly < 0.70 || gly >= 2.50 -> VitalAlertLevel.URGENT
            gly > 1.80 -> VitalAlertLevel.WARNING
            else -> VitalAlertLevel.NORMAL
        }
    }

    fun hasAnyAbnormalVital(log: VitalSignLogEntity?): Boolean {
        if (log == null) return false
        return evaluateBp(log.systolicBp, log.diastolicBp) != VitalAlertLevel.NORMAL ||
            evaluateHeartRate(log.heartRate) != VitalAlertLevel.NORMAL ||
            evaluateSpo2(log.spo2) != VitalAlertLevel.NORMAL ||
            evaluateTemperature(log.temperature) != VitalAlertLevel.NORMAL ||
            evaluateGlycemia(log.glycemia) != VitalAlertLevel.NORMAL
    }
}

data class PatientsUiState(
    val patients: List<PatientWithDetails> = emptyList(),
    val selectedAcuityFilter: PatientAcuity? = null,
    val totalCount: Int = 0,
    val urgentOrWatchCount: Int = 0,
    val pendingTasksCount: Int = 0
)

class PatientsViewModel(private val repository: ClinicalRepository) : ViewModel() {
    private val _selectedFilter = MutableStateFlow<PatientAcuity?>(null)

    val uiState: StateFlow<PatientsUiState> = combine(
        repository.patientsWithDetails,
        _selectedFilter
    ) { allPatients, filter ->
        val filtered = if (filter == null) {
            allPatients
        } else {
            allPatients.filter { it.patient.acuity == filter }
        }
        val urgentWatch = allPatients.count {
            it.patient.acuity == PatientAcuity.URGENT || it.patient.acuity == PatientAcuity.SURVEILLANCE
        }
        val pendingTasks = allPatients.sumOf { p -> p.tasks.count { !it.isCompleted } }
        PatientsUiState(
            patients = filtered,
            selectedAcuityFilter = filter,
            totalCount = allPatients.size,
            urgentOrWatchCount = urgentWatch,
            pendingTasksCount = pendingTasks
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = PatientsUiState()
    )

    init {
        viewModelScope.launch {
            repository.seedSamplePatientsIfFirstLaunch()
        }
    }

    fun setAcuityFilter(acuity: PatientAcuity?) {
        _selectedFilter.update { acuity }
    }

    fun addPatient(
        roomBed: String,
        initials: String,
        diagnosisNotes: String,
        acuity: PatientAcuity
    ) {
        viewModelScope.launch {
            repository.addPatient(roomBed, initials, diagnosisNotes, acuity)
        }
    }

    fun updateAcuity(patient: PatientEntity, acuity: PatientAcuity) {
        viewModelScope.launch {
            repository.updatePatientAcuity(patient, acuity)
        }
    }

    fun deletePatient(patientId: Long) {
        viewModelScope.launch {
            repository.deletePatient(patientId)
        }
    }

    fun addVitalLog(
        patientId: Long,
        systolicBp: Int?,
        diastolicBp: Int?,
        heartRate: Int?,
        spo2: Int?,
        temperature: Double?,
        glycemia: Double?
    ) {
        viewModelScope.launch {
            repository.addVitalLog(
                patientId = patientId,
                systolicBp = systolicBp,
                diastolicBp = diastolicBp,
                heartRate = heartRate,
                spo2 = spo2,
                temperature = temperature,
                glycemia = glycemia
            )
        }
    }

    fun addTask(patientId: Long, title: String, dueTime: String) {
        viewModelScope.launch {
            repository.addShiftTask(patientId, title, dueTime)
        }
    }

    fun toggleTask(taskId: Long, isCompleted: Boolean) {
        viewModelScope.launch {
            repository.toggleTaskCompleted(taskId, isCompleted)
        }
    }

    fun deleteTask(taskId: Long) {
        viewModelScope.launch {
            repository.deleteTask(taskId)
        }
    }

    class Factory(private val repository: ClinicalRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PatientsViewModel(repository) as T
        }
    }
}
