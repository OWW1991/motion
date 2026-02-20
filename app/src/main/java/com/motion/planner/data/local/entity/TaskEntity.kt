package com.motion.planner.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.motion.planner.domain.model.Priority
import com.motion.planner.domain.model.Task

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val estimatedDurationMinutes: Int,
    val priority: String,
    val deadlineMillis: Long?,
    val isCompleted: Boolean,
    val scheduledStartMillis: Long?,
    val scheduledEndMillis: Long?,
    val googleCalendarEventId: String?,
    val createdAt: Long
) {
    fun toDomain() = Task(
        id = id,
        title = title,
        description = description,
        estimatedDurationMinutes = estimatedDurationMinutes,
        priority = Priority.valueOf(priority),
        deadlineMillis = deadlineMillis,
        isCompleted = isCompleted,
        scheduledStartMillis = scheduledStartMillis,
        scheduledEndMillis = scheduledEndMillis,
        googleCalendarEventId = googleCalendarEventId,
        createdAt = createdAt
    )
}

fun Task.toEntity() = TaskEntity(
    id = id,
    title = title,
    description = description,
    estimatedDurationMinutes = estimatedDurationMinutes,
    priority = priority.name,
    deadlineMillis = deadlineMillis,
    isCompleted = isCompleted,
    scheduledStartMillis = scheduledStartMillis,
    scheduledEndMillis = scheduledEndMillis,
    googleCalendarEventId = googleCalendarEventId,
    createdAt = createdAt
)
