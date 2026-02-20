package com.motion.planner.domain.usecase

import com.motion.planner.domain.model.Task
import com.motion.planner.domain.repository.TaskRepository
import javax.inject.Inject

class UpdateTaskUseCase @Inject constructor(
    private val taskRepository: TaskRepository
) {
    suspend operator fun invoke(task: Task) = taskRepository.updateTask(task)
    suspend fun markCompleted(taskId: String) = taskRepository.markAsCompleted(taskId)
    suspend fun deleteTask(taskId: String) = taskRepository.deleteTask(taskId)
}
