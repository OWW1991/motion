package com.motion.planner.presentation.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motion.planner.domain.model.Task
import com.motion.planner.domain.usecase.GetTasksUseCase
import com.motion.planner.domain.usecase.UpdateTaskUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TasksViewModel @Inject constructor(
    private val getTasksUseCase: GetTasksUseCase,
    private val updateTaskUseCase: UpdateTaskUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TasksUiState())
    val uiState: StateFlow<TasksUiState> = _uiState.asStateFlow()

    init {
        loadTasks()
    }

    private fun loadTasks() {
        viewModelScope.launch {
            getTasksUseCase.allTasks().collect { tasks ->
                _uiState.value = _uiState.value.copy(tasks = tasks)
            }
        }
    }

    fun markCompleted(taskId: String) {
        viewModelScope.launch {
            updateTaskUseCase.markCompleted(taskId)
        }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            updateTaskUseCase.deleteTask(taskId)
        }
    }

    fun setFilter(filter: TaskFilter) {
        _uiState.value = _uiState.value.copy(activeFilter = filter)
    }
}

data class TasksUiState(
    val tasks: List<Task> = emptyList(),
    val activeFilter: TaskFilter = TaskFilter.ALL
) {
    val filteredTasks: List<Task>
        get() = when (activeFilter) {
            TaskFilter.ALL -> tasks
            TaskFilter.PENDING -> tasks.filter { !it.isCompleted }
            TaskFilter.COMPLETED -> tasks.filter { it.isCompleted }
            TaskFilter.SCHEDULED -> tasks.filter { it.scheduledStartMillis != null }
        }
}

enum class TaskFilter(val label: String) {
    ALL("Wszystkie"),
    PENDING("Do zrobienia"),
    SCHEDULED("Zaplanowane"),
    COMPLETED("Ukonczone")
}
