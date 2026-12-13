package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.StudentCvEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentCvDao {
    @Query("SELECT * FROM student_cv WHERE id = 1 LIMIT 1")
    fun getStudentCv(): Flow<StudentCvEntity?>

    @Query("SELECT * FROM student_cv WHERE id = 1 LIMIT 1")
    suspend fun getStudentCvOnce(): StudentCvEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCv(cv: StudentCvEntity)

    @Update
    suspend fun updateCv(cv: StudentCvEntity)
}
