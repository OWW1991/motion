package com.motion.planner.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.motion.planner.domain.model.CalendarEvent
import com.motion.planner.domain.model.CalendarInfo
import com.motion.planner.domain.model.ScheduledTask
import com.motion.planner.domain.model.Task
import com.motion.planner.domain.model.WorkingHours
import com.motion.planner.domain.usecase.AutoScheduleUseCase
import com.motion.planner.domain.usecase.GetTasksUseCase
import com.motion.planner.domain.usecase.SyncCalendarsUseCase
import com.motion.planner.domain.usecase.UpdateTaskUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val getTasksUseCase: GetTasksUseCase,
    private val syncCalendarsUseCase: SyncCalendarsUseCase,
    private val autoScheduleUseCase: AutoScheduleUseCase,
    private val updateTaskUseCase: UpdateTaskUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private var currentAccount: GoogleSignInAccount? = null
    private var selectedCalendarIds: List<String> = emptyList()
    private var primaryCalendarId: String = "primary"

    fun initialize(account: GoogleSignInAccount) {
        currentAccount = account
        loadPendingTasks()
        loadCalendars(account)
    }

    private fun loadPendingTasks() {
        viewModelScope.launch {
            getTasksUseCase.pendingTasks().collect { tasks ->
                _uiState.value = _uiState.value.copy(pendingTasks = tasks)
            }
        }
    }

    private fun loadCalendars(account: GoogleSignInAccount) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoadingCalendars = true)
            val calendars = syncCalendarsUseCase.getCalendars(account)
            selectedCalendarIds = calendars.filter { it.isSelected }.map { it.id }
            primaryCalendarId = calendars.firstOrNull { it.isPrimary }?.id ?: "primary"
            _uiState.value = _uiState.value.copy(
                calendars = calendars,
                isLoadingCalendars = false
            )
            loadTodayEvents(account, selectedCalendarIds)
        }
    }

    fun loadTodayEvents(account: GoogleSignInAccount, calendarIds: List<String>) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoadingEvents = true)
            val today = LocalDate.now()
            val fromMillis = today.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            val toMillis = today.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

            val events = syncCalendarsUseCase.getEvents(
                account = account,
                calendarIds = calendarIds,
                fromMillis = fromMillis,
                toMillis = toMillis
            )
            _uiState.value = _uiState.value.copy(
                todayEvents = events,
                isLoadingEvents = false
            )
        }
    }

    fun autoSchedule() {
        val account = currentAccount ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isScheduling = true, schedulingMessage = null)
            val result = autoScheduleUseCase(
                account = account,
                calendarIds = selectedCalendarIds,
                targetCalendarId = primaryCalendarId,
                workingHours = WorkingHours()
            )
            result.fold(
                onSuccess = { scheduledTasks ->
                    val message = if (scheduledTasks.isEmpty()) {
                        "Brak zadan do zaplanowania"
                    } else {
                        "Zaplanowano ${scheduledTasks.size} zadan w kalendarzu"
                    }
                    _uiState.value = _uiState.value.copy(
                        isScheduling = false,
                        schedulingMessage = message,
                        lastScheduledTasks = scheduledTasks
                    )
                    loadTodayEvents(account, selectedCalendarIds)
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isScheduling = false,
                        schedulingMessage = "Blad: ${error.message}"
                    )
                }
            )
        }
    }

    fun toggleCalendarSelection(calendarId: String) {
        val updated = _uiState.value.calendars.map { cal ->
            if (cal.id == calendarId) cal.copy(isSelected = !cal.isSelected) else cal
        }
        selectedCalendarIds = updated.filter { it.isSelected }.map { it.id }
        _uiState.value = _uiState.value.copy(calendars = updated)
        currentAccount?.let { loadTodayEvents(it, selectedCalendarIds) }
    }

    fun markTaskCompleted(taskId: String) {
        viewModelScope.launch {
            updateTaskUseCase.markCompleted(taskId)
        }
    }
}

data class DashboardUiState(
    val pendingTasks: List<Task> = emptyList(),
    val todayEvents: List<CalendarEvent> = emptyList(),
    val calendars: List<CalendarInfo> = emptyList(),
    val isLoadingCalendars: Boolean = false,
    val isLoadingEvents: Boolean = false,
    val isScheduling: Boolean = false,
    val schedulingMessage: String? = null,
    val lastScheduledTasks: List<ScheduledTask> = emptyList()
)
