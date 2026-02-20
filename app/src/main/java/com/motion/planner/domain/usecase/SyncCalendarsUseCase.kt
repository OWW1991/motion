package com.motion.planner.domain.usecase

import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.motion.planner.domain.model.CalendarEvent
import com.motion.planner.domain.model.CalendarInfo
import com.motion.planner.domain.repository.CalendarRepository
import javax.inject.Inject

class SyncCalendarsUseCase @Inject constructor(
    private val calendarRepository: CalendarRepository
) {
    suspend fun getCalendars(account: GoogleSignInAccount): List<CalendarInfo> =
        calendarRepository.getCalendars(account)

    suspend fun getEvents(
        account: GoogleSignInAccount,
        calendarIds: List<String>,
        fromMillis: Long,
        toMillis: Long
    ): List<CalendarEvent> =
        calendarRepository.getEvents(account, calendarIds, fromMillis, toMillis)
}
