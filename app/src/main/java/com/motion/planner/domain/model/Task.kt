package com.motion.planner.domain.model

import java.util.UUID

data class Task(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val estimatedDurationMinutes: Int,
    val priority: Priority,
    val deadlineMillis: Long? = null,
    val isCompleted: Boolean = false,
    val scheduledStartMillis: Long? = null,
    val scheduledEndMillis: Long? = null,
    val googleCalendarEventId: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

enum class Priority(val label: String, val weight: Int) {
    LOW("Niski", 1),
    MEDIUM("Sredni", 2),
    HIGH("Wysoki", 3)
}
