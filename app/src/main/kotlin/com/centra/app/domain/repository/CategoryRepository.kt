package com.centra.app.domain.repository

import com.centra.app.domain.model.HabitCategory
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    fun getAll(): Flow<List<HabitCategory>>
    suspend fun getById(id: Long): HabitCategory?
    suspend fun getDefaults(): List<HabitCategory>
    suspend fun insert(category: HabitCategory): Long
    suspend fun update(category: HabitCategory)
    suspend fun deleteCategorySafely(id: Long): Boolean
    suspend fun getCategoryCount(): Int
}