package com.motion.planner.data.remote

import android.content.Context
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.api.client.extensions.android.http.AndroidHttp
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential
import com.google.api.client.json.gson.GsonFactory
import com.google.api.client.util.DateTime
import com.google.api.services.calendar.Calendar
import com.google.api.services.calendar.CalendarScopes
import com.google.api.services.calendar.model.Event
import com.google.api.services.calendar.model.EventDateTime
import com.motion.planner.domain.model.CalendarEvent
import com.motion.planner.domain.model.CalendarInfo
import com.motion.planner.domain.model.ScheduledTask
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoogleCalendarService @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private fun buildService(account: GoogleSignInAccount): Calendar {
        val credential = GoogleAccountCredential.usingOAuth2(
            context,
            listOf(CalendarScopes.CALENDAR)
        ).apply {
            selectedAccount = account.account
        }

        return Calendar.Builder(
            AndroidHttp.newCompatibleTransport(),
            GsonFactory.getDefaultInstance(),
            credential
        )
            .setApplicationName("Motion Planner")
            .build()
    }

    suspend fun listCalendars(account: GoogleSignInAccount): List<CalendarInfo> =
        withContext(Dispatchers.IO) {
            try {
                val service = buildService(account)
                val calList = service.calendarList().list().execute()
                calList.items?.mapIndexed { index, cal ->
                    CalendarInfo(
                        id = cal.id,
                        name = cal.summary ?: cal.id,
                        colorHex = cal.backgroundColor,
                        isSelected = true,
                        isPrimary = cal.primary == true
                    )
                } ?: emptyList()
            } catch (e: Exception) {
                emptyList()
            }
        }

    suspend fun listEvents(
        account: GoogleSignInAccount,
        calendarId: String,
        fromMillis: Long,
        toMillis: Long
    ): List<CalendarEvent> = withContext(Dispatchers.IO) {
        try {
            val service = buildService(account)
            val events = service.events().list(calendarId)
                .setTimeMin(DateTime(fromMillis))
                .setTimeMax(DateTime(toMillis))
                .setSingleEvents(true)
                .setOrderBy("startTime")
                .execute()

            events.items?.mapNotNull { event ->
                val startMs = event.start?.dateTime?.value ?: event.start?.date?.value ?: return@mapNotNull null
                val endMs = event.end?.dateTime?.value ?: event.end?.date?.value ?: return@mapNotNull null
                CalendarEvent(
                    id = event.id,
                    calendarId = calendarId,
                    title = event.summary ?: "(bez tytulu)",
                    description = event.description ?: "",
                    startMillis = startMs,
                    endMillis = endMs,
                    isAllDay = event.start?.dateTime == null,
                    colorHex = event.colorId,
                    isScheduledTask = event.extendedProperties?.private_?.get("motionTask") == "true"
                )
            } ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun createEvent(
        account: GoogleSignInAccount,
        calendarId: String,
        scheduledTask: ScheduledTask
    ): String? = withContext(Dispatchers.IO) {
        try {
            val service = buildService(account)
            val task = scheduledTask.task

            val event = Event().apply {
                summary = task.title
                description = buildString {
                    if (task.description.isNotBlank()) appendLine(task.description)
                    appendLine("Priorytet: ${task.priority.label}")
                    appendLine("Czas trwania: ${task.estimatedDurationMinutes} min")
                    appendLine("[Zaplanowane przez Motion Planner]")
                }
                start = EventDateTime().setDateTime(DateTime(scheduledTask.timeSlot.startMillis))
                end = EventDateTime().setDateTime(DateTime(scheduledTask.timeSlot.endMillis))
                extendedProperties = Event.ExtendedProperties().apply {
                    private_ = mapOf(
                        "motionTask" to "true",
                        "motionTaskId" to task.id
                    )
                }
            }

            service.events().insert(calendarId, event).execute().id
        } catch (e: Exception) {
            null
        }
    }

    suspend fun deleteEvent(
        account: GoogleSignInAccount,
        calendarId: String,
        eventId: String
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val service = buildService(account)
            service.events().delete(calendarId, eventId).execute()
            true
        } catch (e: Exception) {
            false
        }
    }
}
