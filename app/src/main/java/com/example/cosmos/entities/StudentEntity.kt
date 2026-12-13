package com.example.cosmos.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey(autoGenerate = true) val studentId: Long = 0,
    val fio: String,
    val birthDate: String,
    val groupName: String,
    val course: Int,
    val specialtyCode: String,
    val isBudget: Boolean,
    val photoUri: String? = null
)