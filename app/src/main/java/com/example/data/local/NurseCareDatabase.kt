package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        PatientEntity::class,
        VitalSignLogEntity::class,
        ShiftTaskEntity::class,
        FavoriteProtocolEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(ClinicalConverters::class)
abstract class NurseCareDatabase : RoomDatabase() {
    abstract fun clinicalDao(): ClinicalDao

    companion object {
        @Volatile
        private var INSTANCE: NurseCareDatabase? = null

        fun getInstance(context: Context): NurseCareDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NurseCareDatabase::class.java,
                    "nursecare_clinical.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
