package com.motion.planner.domain.scheduler

import com.motion.planner.domain.model.CalendarEvent
import com.motion.planner.domain.model.ScheduledTask
import com.motion.planner.domain.model.Task
import com.motion.planner.domain.model.TimeSlot
import com.motion.planner.domain.model.WorkingHours
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AutoScheduler @Inject constructor() {

    /**
     * Schedules tasks into free calendar slots.
     * Returns a list of ScheduledTask with assigned TimeSlots.
     */
    fun schedule(
        pendingTasks: List<Task>,
        existingEvents: List<CalendarEvent>,
        targetCalendarId: String,
        workingHours: WorkingHours = WorkingHours(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): List<ScheduledTask> {
        if (pendingTasks.isEmpty()) return emptyList()

        // Sort tasks: highest priority first, then nearest deadline
        val sortedTasks = pendingTasks
            .filter { !it.isCompleted }
            .sortedWith(
                compareByDescending<Task> { it.priority.weight }
                    .thenBy { it.deadlineMillis ?: Long.MAX_VALUE }
            )

        val scheduledTasks = mutableListOf<ScheduledTask>()
        val now = LocalDateTime.now(zoneId)

        for (task in sortedTasks) {
            val occupiedSlots = buildOccupiedSlots(existingEvents, scheduledTasks, zoneId)
            val slot = findFirstFreeSlot(
                task = task,
                occupiedSlots = occupiedSlots,
                startFrom = now,
                workingHours = workingHours,
                zoneId = zoneId
            ) ?: continue

            scheduledTasks.add(
                ScheduledTask(
                    task = task,
                    timeSlot = slot,
                    calendarId = targetCalendarId
                )
            )
        }

        return scheduledTasks
    }

    private fun buildOccupiedSlots(
        existingEvents: List<CalendarEvent>,
        scheduledTasks: List<ScheduledTask>,
        zoneId: ZoneId
    ): List<TimeSlot> {
        val fromEvents = existingEvents.map {
            TimeSlot(startMillis = it.startMillis, endMillis = it.endMillis)
        }
        val fromScheduled = scheduledTasks.map { it.timeSlot }
        return (fromEvents + fromScheduled).sortedBy { it.startMillis }
    }

    private fun findFirstFreeSlot(
        task: Task,
        occupiedSlots: List<TimeSlot>,
        startFrom: LocalDateTime,
        workingHours: WorkingHours,
        zoneId: ZoneId
    ): TimeSlot? {
        val durationMs = task.estimatedDurationMinutes * 60_000L
        val bufferMs = workingHours.bufferMinutes * 60_000L
        val deadlineMillis = task.deadlineMillis

        // Start from the next 15-minute boundary
        var candidateStart = roundUpToQuarter(startFrom, zoneId)
        val lastDay = LocalDate.now(zoneId).plusDays(workingHours.daysAhead.toLong())

        while (candidateStart.toLocalDate().isBefore(lastDay)) {
            val hour = candidateStart.hour

            // Skip before working hours start
            if (hour < workingHours.startHour) {
                candidateStart = candidateStart.toLocalDate()
                    .atTime(LocalTime.of(workingHours.startHour, 0))
                continue
            }

            // Skip after working hours end (move to next day)
            if (hour >= workingHours.endHour) {
                candidateStart = candidateStart.toLocalDate().plusDays(1)
                    .atTime(LocalTime.of(workingHours.startHour, 0))
                continue
            }

            val candidateStartMs = toMillis(candidateStart, zoneId)
            val candidateEndMs = candidateStartMs + durationMs

            // Check if slot ends within working hours
            val endDateTime = toLocalDateTime(candidateEndMs, zoneId)
            if (endDateTime.hour >= workingHours.endHour) {
                candidateStart = candidateStart.toLocalDate().plusDays(1)
                    .atTime(LocalTime.of(workingHours.startHour, 0))
                continue
            }

            // Check deadline constraint
            if (deadlineMillis != null && candidateEndMs > deadlineMillis) {
                return null // Cannot schedule this task before its deadline
            }

            // Check conflicts with occupied slots (with buffer)
            val conflicts = occupiedSlots.any { occupied ->
                val occupiedBufferedStart = occupied.startMillis - bufferMs
                val occupiedBufferedEnd = occupied.endMillis + bufferMs
                candidateStartMs < occupiedBufferedEnd && candidateEndMs > occupiedBufferedStart
            }

            if (!conflicts) {
                return TimeSlot(startMillis = candidateStartMs, endMillis = candidateEndMs)
            }

            // Advance to end of conflicting event
            val conflictingEvent = occupiedSlots.firstOrNull { occupied ->
                val occupiedBufferedStart = occupied.startMillis - bufferMs
                val occupiedBufferedEnd = occupied.endMillis + bufferMs
                candidateStartMs < occupiedBufferedEnd && candidateEndMs > occupiedBufferedStart
            }

            candidateStart = if (conflictingEvent != null) {
                roundUpToQuarter(toLocalDateTime(conflictingEvent.endMillis + bufferMs, zoneId), zoneId)
            } else {
                candidateStart.plusMinutes(15)
            }
        }

        return null
    }

    private fun roundUpToQuarter(dt: LocalDateTime, zoneId: ZoneId): LocalDateTime {
        val minutes = dt.minute
        val remainder = minutes % 15
        return if (remainder == 0 && dt.second == 0) {
            dt.withSecond(0).withNano(0)
        } else {
            val minutesToAdd = (15 - remainder).toLong()
            dt.plusMinutes(minutesToAdd).withSecond(0).withNano(0)
        }
    }

    private fun toMillis(dt: LocalDateTime, zoneId: ZoneId): Long =
        dt.atZone(zoneId).toInstant().toEpochMilli()

    private fun toLocalDateTime(millis: Long, zoneId: ZoneId): LocalDateTime =
        LocalDateTime.ofInstant(Instant.ofEpochMilli(millis), zoneId)
}
