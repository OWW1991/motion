package com.motion.planner.data.repository

import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.motion.planner.data.remote.GoogleCalendarService
import com.motion.planner.domain.model.CalendarEvent
import com.motion.planner.domain.model.CalendarInfo
import com.motion.planner.domain.model.ScheduledTask
import com.motion.planner.domain.repository.CalendarRepository
import javax.inject.Inject

class CalendarRepositoryImpl @Inject constructor(
    private val googleCalendarService: GoogleCalendarService
) : CalendarRepository {

    override suspend fun getCalendars(account: GoogleSignInAccount): List<CalendarInfo> =
        googleCalendarService.listCalendars(account)

    override suspend fun getEvents(
        account: GoogleSignInAccount,
        calendarIds: List<String>,
        fromMillis: Long,
        toMillis: Long
    ): List<CalendarEvent> {
        return calendarIds.flatMap { calendarId ->
            googleCalendarService.listEvents(account, calendarId, fromMillis, toMillis)
        }.sortedBy { it.startMillis }
    }

    override suspend fun createTaskEvent(
        account: GoogleSignInAccount,
        scheduledTask: ScheduledTask
    ): String? = googleCalendarService.createEvent(account, scheduledTask.calendarId, scheduledTask)

    override suspend fun deleteEvent(
        account: GoogleSignInAccount,
        calendarId: String,
        eventId: String
    ): Boolean = googleCalendarService.deleteEvent(account, calendarId, eventId)
}
