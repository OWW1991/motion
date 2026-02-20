package com.motion.planner.presentation.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motion.planner.domain.model.Priority
import com.motion.planner.domain.model.Task
import com.motion.planner.domain.usecase.AddTaskUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddTaskViewModel @Inject constructor(
    private val addTaskUseCase: AddTaskUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddTaskUiState())
    val uiState: StateFlow<AddTaskUiState> = _uiState.asStateFlow()

    fun updateTitle(title: String) {
        _uiState.value = _uiState.value.copy(title = title, titleError = null)
    }

    fun updateDescription(description: String) {
        _uiState.value = _uiState.value.copy(description = description)
    }

    fun updateDuration(minutes: Int) {
        _uiState.value = _uiState.value.copy(estimatedDurationMinutes = minutes)
    }

    fun updatePriority(priority: Priority) {
        _uiState.value = _uiState.value.copy(priority = priority)
    }

    fun updateDeadline(deadlineMillis: Long?) {
        _uiState.value = _uiState.value.copy(deadlineMillis = deadlineMillis)
    }

    fun saveTask(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.title.isBlank()) {
            _uiState.value = state.copy(titleError = "Wprowadz tytul zadania")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true)
            val task = Task(
                title = state.title.trim(),
                description = state.description.trim(),
                estimatedDurationMinutes = state.estimatedDurationMinutes,
                priority = state.priority,
                deadlineMillis = state.deadlineMillis
            )
            addTaskUseCase(task)
            _uiState.value = _uiState.value.copy(isSaving = false)
            onSuccess()
        }
    }
}

data class AddTaskUiState(
    val title: String = "",
    val description: String = "",
    val estimatedDurationMinutes: Int = 30,
    val priority: Priority = Priority.MEDIUM,
    val deadlineMillis: Long? = null,
    val titleError: String? = null,
    val isSaving: Boolean = false
)
