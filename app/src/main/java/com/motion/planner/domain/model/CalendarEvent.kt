package com.motion.planner.domain.model

data class CalendarEvent(
    val id: String,
    val calendarId: String,
    val calendarName: String = "",
    val title: String,
    val description: String = "",
    val startMillis: Long,
    val endMillis: Long,
    val isAllDay: Boolean = false,
    val colorHex: String? = null,
    val isScheduledTask: Boolean = false
)

data class CalendarInfo(
    val id: String,
    val name: String,
    val colorHex: String?,
    val isSelected: Boolean = true,
    val isPrimary: Boolean = false
)
