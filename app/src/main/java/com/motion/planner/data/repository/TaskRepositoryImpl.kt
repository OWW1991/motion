package com.motion.planner.data.repository

import com.motion.planner.data.local.dao.TaskDao
import com.motion.planner.data.local.entity.toEntity
import com.motion.planner.domain.model.Task
import com.motion.planner.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class TaskRepositoryImpl @Inject constructor(
    private val taskDao: TaskDao
) : TaskRepository {

    override fun getAllTasks(): Flow<List<Task>> =
        taskDao.getAllTasks().map { entities -> entities.map { it.toDomain() } }

    override fun getPendingTasks(): Flow<List<Task>> =
        taskDao.getPendingTasks().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getTaskById(id: String): Task? =
        taskDao.getTaskById(id)?.toDomain()

    override suspend fun insertTask(task: Task) =
        taskDao.insertTask(task.toEntity())

    override suspend fun updateTask(task: Task) =
        taskDao.updateTask(task.toEntity())

    override suspend fun deleteTask(taskId: String) =
        taskDao.deleteTask(taskId)

    override suspend fun markAsCompleted(taskId: String) =
        taskDao.markAsCompleted(taskId)

    override suspend fun updateScheduledTime(
        taskId: String,
        startMillis: Long,
        endMillis: Long,
        eventId: String?
    ) = taskDao.updateScheduledTime(taskId, startMillis, endMillis, eventId)
}
