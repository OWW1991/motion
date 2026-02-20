package com.motion.planner.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.motion.planner.data.local.dao.TaskDao
import com.motion.planner.data.local.entity.TaskEntity

@Database(
    entities = [TaskEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MotionDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao

    companion object {
        const val DATABASE_NAME = "motion_db"
    }
}
