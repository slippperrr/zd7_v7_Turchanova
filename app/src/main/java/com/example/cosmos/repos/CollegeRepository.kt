package com.example.cosmos.repos

import com.example.cosmos.data.AppDatabase
import com.example.cosmos.entities.StudentEntity
import com.example.cosmos.entities.TeacherEntity

class CollegeRepository(private val db: AppDatabase) {
    fun students() = db.studentDao().getAll()
    fun searchStudents(q: String) = db.studentDao().search(q)
    suspend fun studentById(id: Long) = db.studentDao().getById(id)
    suspend fun addStudent(s: StudentEntity) = db.studentDao().insert(s)
    suspend fun updateStudent(s: StudentEntity) = db.studentDao().update(s)
    suspend fun deleteStudent(s: StudentEntity) = db.studentDao().delete(s)
    suspend fun countBySpecialty() = db.studentDao().countBySpecialty()

    fun teachers() = db.teacherDao().getAll()
    suspend fun teacherById(id: Long) = db.teacherDao().getById(id)
    suspend fun addTeacher(t: TeacherEntity) = db.teacherDao().insert(t)
    suspend fun updateTeacher(t: TeacherEntity) = db.teacherDao().update(t)
    suspend fun deleteTeacher(t: TeacherEntity) = db.teacherDao().delete(t)
}
