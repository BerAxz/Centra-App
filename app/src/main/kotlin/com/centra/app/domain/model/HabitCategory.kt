package com.centra.app.domain.model

data class HabitCategory(
    val id: Long = 0,
    val name: String,
    val color: Long,
    val isDefault: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)