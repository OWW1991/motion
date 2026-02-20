package com.motion.planner.domain.model

data class TimeSlot(
    val startMillis: Long,
    val endMillis: Long
) {
    val durationMinutes: Int
        get() = ((endMillis - startMillis) / 60_000).toInt()
}

data class ScheduledTask(
    val task: Task,
    val timeSlot: TimeSlot,
    val calendarId: String
)

data class WorkingHours(
    val startHour: Int = 9,
    val endHour: Int = 18,
    val bufferMinutes: Int = 15,
    val daysAhead: Int = 7
)
