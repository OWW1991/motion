package com.motion.planner.presentation.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.motion.planner.domain.model.CalendarEvent
import com.motion.planner.domain.model.CalendarInfo
import com.motion.planner.domain.usecase.SyncCalendarsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val syncCalendarsUseCase: SyncCalendarsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    private var currentAccount: GoogleSignInAccount? = null
    private var calendarIds: List<String> = emptyList()

    fun initialize(account: GoogleSignInAccount) {
        currentAccount = account
        loadCalendars(account)
    }

    private fun loadCalendars(account: GoogleSignInAccount) {
        viewModelScope.launch {
            val calendars = syncCalendarsUseCase.getCalendars(account)
            calendarIds = calendars.map { it.id }
            _uiState.value = _uiState.value.copy(calendars = calendars)
            loadEventsForWeek(_uiState.value.selectedDate)
        }
    }

    fun selectDate(date: LocalDate) {
        _uiState.value = _uiState.value.copy(selectedDate = date)
        loadEventsForWeek(date)
    }

    private fun loadEventsForWeek(date: LocalDate) {
        val account = currentAccount ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val weekStart = date.minusDays(date.dayOfWeek.value.toLong() - 1)
            val weekEnd = weekStart.plusDays(7)
            val zoneId = ZoneId.systemDefault()

            val fromMillis = weekStart.atStartOfDay(zoneId).toInstant().toEpochMilli()
            val toMillis = weekEnd.atStartOfDay(zoneId).toInstant().toEpochMilli()

            val events = syncCalendarsUseCase.getEvents(
                account = account,
                calendarIds = calendarIds,
                fromMillis = fromMillis,
                toMillis = toMillis
            )

            _uiState.value = _uiState.value.copy(
                events = events,
                isLoading = false
            )
        }
    }

    fun eventsForDate(date: LocalDate): List<CalendarEvent> {
        val zoneId = ZoneId.systemDefault()
        val dayStart = date.atStartOfDay(zoneId).toInstant().toEpochMilli()
        val dayEnd = date.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli()
        return _uiState.value.events.filter { event ->
            event.startMillis < dayEnd && event.endMillis > dayStart
        }
    }
}

data class CalendarUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val events: List<CalendarEvent> = emptyList(),
    val calendars: List<CalendarInfo> = emptyList(),
    val isLoading: Boolean = false
)
