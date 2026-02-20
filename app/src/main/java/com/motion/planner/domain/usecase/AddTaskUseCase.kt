package com.motion.planner.domain.usecase

import com.motion.planner.domain.model.Task
import com.motion.planner.domain.repository.TaskRepository
import javax.inject.Inject

class AddTaskUseCase @Inject constructor(
    private val taskRepository: TaskRepository
) {
    suspend operator fun invoke(task: Task) = taskRepository.insertTask(task)
}
