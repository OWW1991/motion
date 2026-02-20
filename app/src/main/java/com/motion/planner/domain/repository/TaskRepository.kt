package com.motion.planner.domain.repository

import com.motion.planner.domain.model.Task
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun getAllTasks(): Flow<List<Task>>
    fun getPendingTasks(): Flow<List<Task>>
    suspend fun getTaskById(id: String): Task?
    suspend fun insertTask(task: Task)
    suspend fun updateTask(task: Task)
    suspend fun deleteTask(taskId: String)
    suspend fun markAsCompleted(taskId: String)
    suspend fun updateScheduledTime(taskId: String, startMillis: Long, endMillis: Long, eventId: String?)
}
