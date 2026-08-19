package com.centra.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habit_categories")
data class HabitCategoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val color: Long,
    val isDefault: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)