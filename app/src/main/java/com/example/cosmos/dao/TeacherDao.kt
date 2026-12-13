package com.example.cosmos.dao

import androidx.room.*
import com.example.cosmos.entities.TeacherEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TeacherDao {
    @Query("SELECT * FROM teachers ORDER BY fio")
    fun getAll(): Flow<List<TeacherEntity>>

    @Query("SELECT * FROM teachers WHERE teacherId = :id LIMIT 1")
    suspend fun getById(id: Long): TeacherEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(teacher: TeacherEntity): Long

    @Update
    suspend fun update(teacher: TeacherEntity)

    @Delete
    suspend fun delete(teacher: TeacherEntity)
}
