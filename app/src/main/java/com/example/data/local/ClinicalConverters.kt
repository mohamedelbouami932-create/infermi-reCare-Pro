package com.example.data.local

import androidx.room.TypeConverter

class ClinicalConverters {
    @TypeConverter
    fun fromAcuity(value: PatientAcuity): String = value.name

    @TypeConverter
    fun toAcuity(value: String): PatientAcuity =
        PatientAcuity.entries.firstOrNull { it.name == value } ?: PatientAcuity.STABLE
}
