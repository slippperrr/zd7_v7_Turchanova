package com.example.cosmos.dao

import androidx.room.*
import com.example.cosmos.entities.StudentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentDao {
    @Query("SELECT * FROM students ORDER BY groupName, fio")
    fun getAll(): Flow<List<StudentEntity>>

    @Query("""
        SELECT * FROM students
        WHERE fio LIKE '%' || :query || '%'
           OR groupName LIKE '%' || :query || '%'
        ORDER BY groupName, fio
    """)
    fun search(query: String): Flow<List<StudentEntity>>

    @Query("SELECT * FROM students WHERE studentId = :id LIMIT 1")
    suspend fun getById(id: Long): StudentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(student: StudentEntity): Long

    @Update
    suspend fun update(student: StudentEntity)

    @Delete
    suspend fun delete(student: StudentEntity)

    @Query("SELECT specialtyCode, COUNT(*) as count FROM students GROUP BY specialtyCode")
    suspend fun countBySpecialty(): List<SpecialtyCount>
}

data class SpecialtyCount(val specialtyCode: String, val count: Int)
