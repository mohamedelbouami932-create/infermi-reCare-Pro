package com.example.data.repository

import android.content.Context
import com.example.data.local.ClinicalDao
import com.example.data.local.FavoriteProtocolEntity
import com.example.data.local.PatientAcuity
import com.example.data.local.PatientEntity
import com.example.data.local.PatientWithDetails
import com.example.data.local.ShiftTaskEntity
import com.example.data.local.VitalSignLogEntity
import com.example.data.model.ClinicalProtocol
import com.example.data.model.ClinicalProtocolsCatalog
import com.example.data.model.NursingCourse
import com.example.data.model.NursingCoursesCatalog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class ClinicalRepository(
    private val dao: ClinicalDao,
    private val context: Context
) {
    private val seedMutex = Mutex()

    val patientsWithDetails: Flow<List<PatientWithDetails>> =
        dao.observePatientsWithDetails().map { list ->
            list.map { item ->
                item.copy(
                    vitalLogs = item.vitalLogs.sortedByDescending { it.recordedAt },
                    tasks = item.tasks.sortedWith(
                        compareBy<ShiftTaskEntity> { it.isCompleted }.thenByDescending { it.createdAt }
                    )
                )
            }
        }

    val favoriteProtocolIds: Flow<Set<String>> =
        dao.observeFavoriteProtocolIds().map { it.toSet() }

    val protocols: List<ClinicalProtocol> = ClinicalProtocolsCatalog.allProtocols

    private val prefs by lazy {
        context.getSharedPreferences("nursecare_prefs", Context.MODE_PRIVATE)
    }

    private val _completedCourseIds = MutableStateFlow(
        prefs.getStringSet(KEY_COMPLETED_COURSES, emptySet())?.toSet() ?: emptySet()
    )
    val completedCourseIds: StateFlow<Set<String>> = _completedCourseIds.asStateFlow()

    val courses: List<NursingCourse> = NursingCoursesCatalog.allCourses

    suspend fun seedSamplePatientsIfFirstLaunch() {
        seedMutex.withLock {
            val prefs = context.getSharedPreferences("nursecare_prefs", Context.MODE_PRIVATE)
            val alreadySeeded = prefs.getBoolean("sample_patients_seeded_v1", false)
            if (alreadySeeded || dao.getPatientCount() > 0) {
                if (!alreadySeeded) {
                    prefs.edit().putBoolean("sample_patients_seeded_v1", true).apply()
                }
                return
            }

            val now = System.currentTimeMillis()

            // Sample Patient 1: Surveillance with abnormal fever / SpO2 / BP
            val patient1Id = dao.insertPatient(
                PatientEntity(
                    roomBed = "Ch. 104 • Lit B",
                    initials = "A.E.",
                    diagnosisNotes = "Pneumopathie aiguë communautaire • Antibiothérapie IV (Amox-Ac. clavulanique 1g/8h)",
                    acuity = PatientAcuity.SURVEILLANCE,
                    createdAt = now
                )
            )
            dao.insertVitalLog(
                VitalSignLogEntity(
                    patientId = patient1Id,
                    systolicBp = 146,
                    diastolicBp = 92,
                    heartRate = 104,
                    spo2 = 90,
                    temperature = 38.7,
                    glycemia = 1.14,
                    recordedAt = now - 25 * 60_000L
                )
            )
            dao.insertTask(
                ShiftTaskEntity(
                    patientId = patient1Id,
                    title = "Bilan sanguin (NFS, CRP, Ionogramme)",
                    dueTime = "08h00",
                    isCompleted = true,
                    createdAt = now - 120 * 60_000L
                )
            )
            dao.insertTask(
                ShiftTaskEntity(
                    patientId = patient1Id,
                    title = "Antibiotique IV : Amox-Ac. clav. 1g",
                    dueTime = "14h00",
                    isCompleted = false,
                    createdAt = now - 60 * 60_000L
                )
            )
            dao.insertTask(
                ShiftTaskEntity(
                    patientId = patient1Id,
                    title = "Contrôle SpO₂ & O₂ lunettes 2L/min",
                    dueTime = "15h00",
                    isCompleted = false,
                    createdAt = now - 30 * 60_000L
                )
            )

            // Sample Patient 2: Stable post-op
            val patient2Id = dao.insertPatient(
                PatientEntity(
                    roomBed = "Ch. 108 • Lit A",
                    initials = "K.M.",
                    diagnosisNotes = "Suites opératoires J+2 appendicectomie • Surveillance cicatrice & reprise transit",
                    acuity = PatientAcuity.STABLE,
                    createdAt = now - 10_000L
                )
            )
            dao.insertVitalLog(
                VitalSignLogEntity(
                    patientId = patient2Id,
                    systolicBp = 118,
                    diastolicBp = 74,
                    heartRate = 72,
                    spo2 = 98,
                    temperature = 37.1,
                    glycemia = 0.94,
                    recordedAt = now - 45 * 60_000L
                )
            )
            dao.insertTask(
                ShiftTaskEntity(
                    patientId = patient2Id,
                    title = "Réfection pansement stérile abdominal",
                    dueTime = "10h00",
                    isCompleted = true,
                    createdAt = now - 90 * 60_000L
                )
            )
            dao.insertTask(
                ShiftTaskEntity(
                    patientId = patient2Id,
                    title = "Évaluation douleur EVA & mobilisation",
                    dueTime = "16h00",
                    isCompleted = false,
                    createdAt = now - 20 * 60_000L
                )
            )

            prefs.edit().putBoolean("sample_patients_seeded_v1", true).apply()
        }
    }

    suspend fun addPatient(
        roomBed: String,
        initials: String,
        diagnosisNotes: String,
        acuity: PatientAcuity
    ): Long {
        return dao.insertPatient(
            PatientEntity(
                roomBed = roomBed.trim(),
                initials = initials.trim().uppercase(),
                diagnosisNotes = diagnosisNotes.trim(),
                acuity = acuity
            )
        )
    }

    suspend fun updatePatientAcuity(patient: PatientEntity, newAcuity: PatientAcuity) {
        dao.updatePatient(patient.copy(acuity = newAcuity))
    }

    suspend fun deletePatient(patientId: Long) {
        dao.deletePatientById(patientId)
    }

    suspend fun addVitalLog(
        patientId: Long,
        systolicBp: Int?,
        diastolicBp: Int?,
        heartRate: Int?,
        spo2: Int?,
        temperature: Double?,
        glycemia: Double?
    ) {
        dao.insertVitalLog(
            VitalSignLogEntity(
                patientId = patientId,
                systolicBp = systolicBp,
                diastolicBp = diastolicBp,
                heartRate = heartRate,
                spo2 = spo2,
                temperature = temperature,
                glycemia = glycemia
            )
        )
    }

    suspend fun addShiftTask(patientId: Long, title: String, dueTime: String) {
        dao.insertTask(
            ShiftTaskEntity(
                patientId = patientId,
                title = title.trim(),
                dueTime = dueTime.trim()
            )
        )
    }

    suspend fun toggleTaskCompleted(taskId: Long, isCompleted: Boolean) {
        dao.updateTaskCompleted(taskId, isCompleted)
    }

    suspend fun deleteTask(taskId: Long) {
        dao.deleteTaskById(taskId)
    }

    suspend fun toggleFavoriteProtocol(protocolId: String, currentlyFavorite: Boolean) {
        if (currentlyFavorite) {
            dao.deleteFavoriteProtocol(protocolId)
        } else {
            dao.insertFavoriteProtocol(FavoriteProtocolEntity(protocolId))
        }
    }

    fun toggleCourseCompleted(courseId: String) {
        val current = _completedCourseIds.value
        val updated = if (courseId in current) current - courseId else current + courseId
        _completedCourseIds.value = updated
        prefs.edit().putStringSet(KEY_COMPLETED_COURSES, updated).apply()
    }

    companion object {
        private const val KEY_COMPLETED_COURSES = "completed_courses_v1"
    }
}
