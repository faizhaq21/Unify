package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.ScholarshipEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ScholarshipDao {
    @Query("SELECT * FROM scholarships ORDER BY daysLeft ASC")
    fun getAllScholarships(): Flow<List<ScholarshipEntity>>

    @Query("SELECT * FROM scholarships WHERE isSaved = 1 ORDER BY daysLeft ASC")
    fun getSavedScholarships(): Flow<List<ScholarshipEntity>>

    @Query("SELECT * FROM scholarships WHERE isApplied = 1 ORDER BY daysLeft ASC")
    fun getAppliedScholarships(): Flow<List<ScholarshipEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(scholarships: List<ScholarshipEntity>)

    @Update
    suspend fun updateScholarship(scholarship: ScholarshipEntity)

    @Query("UPDATE scholarships SET isSaved = :isSaved WHERE id = :id")
    suspend fun toggleSaved(id: String, isSaved: Boolean)

    @Query("UPDATE scholarships SET isApplied = :isApplied WHERE id = :id")
    suspend fun toggleApplied(id: String, isApplied: Boolean)

    @Query("SELECT COUNT(*) FROM scholarships")
    suspend fun getCount(): Int
}
