package com.centra.app.domain.model

object DefaultCategories {

    const val OTHER_NAME = "Otros"

    val defaults: List<HabitCategory> = listOf(
        HabitCategory(name = "Universidad", color = 0xFF5B7FA6, isDefault = true),
        HabitCategory(name = "Ejercicio", color = 0xFF6B9A7A, isDefault = true),
        HabitCategory(name = "Salud", color = 0xFF5E9A96, isDefault = true),
        HabitCategory(name = "Personal", color = 0xFF8A7BA8, isDefault = true),
        HabitCategory(name = "Trabajo", color = 0xFFB08A5A, isDefault = true),
        HabitCategory(name = "Hogar", color = 0xFF9A7B62, isDefault = true),
        HabitCategory(name = OTHER_NAME, color = 0xFF8A8A8A, isDefault = true)
    )

    val customPalette: List<Long> = listOf(
        0xFF5B7FA6,
        0xFF6B9A7A,
        0xFF5E9A96,
        0xFF8A7BA8,
        0xFFB08A5A,
        0xFF9A7B62,
        0xFF8A8A8A,
        0xFF7A8B9E,
        0xFFA07D8C,
        0xFF8C8A6E
    )
}