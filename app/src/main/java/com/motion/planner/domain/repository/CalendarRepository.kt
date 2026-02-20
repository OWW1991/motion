package com.motion.planner.domain.repository

import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.motion.planner.domain.model.CalendarEvent
import com.motion.planner.domain.model.CalendarInfo
import com.motion.planner.domain.model.ScheduledTask

interface CalendarRepository {
    suspend fun getCalendars(account: GoogleSignInAccount): List<CalendarInfo>
    suspend fun getEvents(
        account: GoogleSignInAccount,
        calendarIds: List<String>,
        fromMillis: Long,
        toMillis: Long
    ): List<CalendarEvent>
    suspend fun createTaskEvent(
        account: GoogleSignInAccount,
        scheduledTask: ScheduledTask
    ): String?
    suspend fun deleteEvent(
        account: GoogleSignInAccount,
        calendarId: String,
        eventId: String
    ): Boolean
}
