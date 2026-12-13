package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.CourseEntity
import com.example.data.model.ScholarshipEntity
import com.example.data.model.StudentCvEntity

@Database(
    entities = [CourseEntity::class, ScholarshipEntity::class, StudentCvEntity::class],
    version = 1,
    exportSchema = false
)
abstract class UnifeyDatabase : RoomDatabase() {
    abstract fun courseDao(): CourseDao
    abstract fun scholarshipDao(): ScholarshipDao
    abstract fun studentCvDao(): StudentCvDao

    companion object {
        @Volatile
        private var INSTANCE: UnifeyDatabase? = null

        fun getDatabase(context: Context): UnifeyDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    UnifeyDatabase::class.java,
                    "unifey_campus.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
