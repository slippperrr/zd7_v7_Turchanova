package com.example.cosmos.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "teachers")
data class TeacherEntity(
    @PrimaryKey(autoGenerate = true) val teacherId: Long = 0,
    val fio: String,
    val specialties: String,
    val hours: Int,
    val salary: Int
) {
    val hasBonus: Boolean get() = hours > 1440
    val bonusAmount: Int get() = if (hasBonus) (hours - 1440) * 100 else 0
}