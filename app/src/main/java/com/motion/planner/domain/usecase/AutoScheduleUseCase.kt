package com.motion.planner.domain.usecase

import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.motion.planner.domain.model.ScheduledTask
import com.motion.planner.domain.model.WorkingHours
import com.motion.planner.domain.repository.CalendarRepository
import com.motion.planner.domain.repository.TaskRepository
import com.motion.planner.domain.scheduler.AutoScheduler
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class AutoScheduleUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
    private val calendarRepository: CalendarRepository,
    private val autoScheduler: AutoScheduler
) {
    /**
     * Fetches pending tasks and existing calendar events, then schedules tasks
     * into free time slots, creating Google Calendar events for each.
     *
     * @param account the signed-in Google account
     * @param calendarIds list of calendar IDs to read events from
     * @param targetCalendarId calendar where task events will be created
     * @param workingHours scheduling configuration
     * @return list of tasks that were successfully scheduled
     */
    suspend operator fun invoke(
        account: GoogleSignInAccount,
        calendarIds: List<String>,
        targetCalendarId: String,
        workingHours: WorkingHours = WorkingHours()
    ): Result<List<ScheduledTask>> {
        return try {
            val pendingTasks = taskRepository.getPendingTasks().first()
                .filter { it.scheduledStartMillis == null }

            if (pendingTasks.isEmpty()) return Result.success(emptyList())

            val nowMillis = System.currentTimeMillis()
            val toMillis = nowMillis + workingHours.daysAhead * 24 * 60 * 60_000L

            val existingEvents = calendarRepository.getEvents(
                account = account,
                calendarIds = calendarIds,
                fromMillis = nowMillis,
                toMillis = toMillis
            )

            val scheduledTasks = autoScheduler.schedule(
                pendingTasks = pendingTasks,
                existingEvents = existingEvents,
                targetCalendarId = targetCalendarId,
                workingHours = workingHours
            )

            // Persist scheduled times and create calendar events
            for (scheduled in scheduledTasks) {
                val eventId = calendarRepository.createTaskEvent(account, scheduled)
                taskRepository.updateScheduledTime(
                    taskId = scheduled.task.id,
                    startMillis = scheduled.timeSlot.startMillis,
                    endMillis = scheduled.timeSlot.endMillis,
                    eventId = eventId
                )
            }

            Result.success(scheduledTasks)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
