package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ClinicalDao {
    @Transaction
    @Query(
        """
        SELECT * FROM patients
        ORDER BY CASE acuity
            WHEN 'URGENT' THEN 0
            WHEN 'SURVEILLANCE' THEN 1
            ELSE 2
        END, createdAt DESC
        """
    )
    fun observePatientsWithDetails(): Flow<List<PatientWithDetails>>

    @Query("SELECT COUNT(*) FROM patients")
    suspend fun getPatientCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPatient(patient: PatientEntity): Long

    @Update
    suspend fun updatePatient(patient: PatientEntity)

    @Query("DELETE FROM patients WHERE id = :patientId")
    suspend fun deletePatientById(patientId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVitalLog(vitalLog: VitalSignLogEntity): Long

    @Query("DELETE FROM vital_signs WHERE id = :vitalLogId")
    suspend fun deleteVitalLogById(vitalLogId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: ShiftTaskEntity): Long

    @Query("UPDATE shift_tasks SET isCompleted = :isCompleted WHERE id = :taskId")
    suspend fun updateTaskCompleted(taskId: Long, isCompleted: Boolean)

    @Query("DELETE FROM shift_tasks WHERE id = :taskId")
    suspend fun deleteTaskById(taskId: Long)

    @Query("SELECT protocolId FROM favorite_protocols")
    fun observeFavoriteProtocolIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavoriteProtocol(favorite: FavoriteProtocolEntity)

    @Query("DELETE FROM favorite_protocols WHERE protocolId = :protocolId")
    suspend fun deleteFavoriteProtocol(protocolId: String)
}
