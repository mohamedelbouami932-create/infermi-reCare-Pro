package com.example.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

enum class PatientAcuity(val labelFr: String) {
    STABLE("Stable"),
    SURVEILLANCE("Surveillance"),
    URGENT("Urgent")
}

@Entity(tableName = "patients")
data class PatientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val roomBed: String,
    val initials: String,
    val diagnosisNotes: String,
    val acuity: PatientAcuity,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "vital_signs",
    foreignKeys = [
        ForeignKey(
            entity = PatientEntity::class,
            parentColumns = ["id"],
            childColumns = ["patientId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["patientId"])]
)
data class VitalSignLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val patientId: Long,
    val systolicBp: Int?,
    val diastolicBp: Int?,
    val heartRate: Int?,
    val spo2: Int?,
    val temperature: Double?,
    val glycemia: Double?,
    val recordedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "shift_tasks",
    foreignKeys = [
        ForeignKey(
            entity = PatientEntity::class,
            parentColumns = ["id"],
            childColumns = ["patientId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["patientId"])]
)
data class ShiftTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val patientId: Long,
    val title: String,
    val dueTime: String = "",
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorite_protocols")
data class FavoriteProtocolEntity(
    @PrimaryKey val protocolId: String,
    val savedAt: Long = System.currentTimeMillis()
)

data class PatientWithDetails(
    @Embedded val patient: PatientEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "patientId"
    )
    val vitalLogs: List<VitalSignLogEntity>,
    @Relation(
        parentColumn = "id",
        entityColumn = "patientId"
    )
    val tasks: List<ShiftTaskEntity>
)
