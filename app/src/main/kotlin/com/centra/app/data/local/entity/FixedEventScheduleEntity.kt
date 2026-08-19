package com.centra.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "fixed_event_schedules",
    foreignKeys = [
        ForeignKey(
            entity = FixedEventEntity::class,
            parentColumns = ["id"],
            childColumns = ["eventId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("eventId"), Index("dayOfWeek")]
)
data class FixedEventScheduleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val eventId: Long,
    val dayOfWeek: Int,
    val startTime: String,
    val endTime: String
)