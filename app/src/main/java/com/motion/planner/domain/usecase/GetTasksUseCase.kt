package com.motion.planner.domain.usecase

import com.motion.planner.domain.model.Task
import com.motion.planner.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetTasksUseCase @Inject constructor(
    private val taskRepository: TaskRepository
) {
    fun allTasks(): Flow<List<Task>> = taskRepository.getAllTasks()
    fun pendingTasks(): Flow<List<Task>> = taskRepository.getPendingTasks()
}
