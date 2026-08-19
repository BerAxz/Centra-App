package com.centra.app.domain.repository

import com.centra.app.domain.model.FixedEvent
import kotlinx.coroutines.flow.Flow

interface EventRepository {
    fun getAll(): Flow<List<FixedEvent>>
    fun getById(id: Long): Flow<FixedEvent?>
    fun getActive(): Flow<List<FixedEvent>>
    suspend fun getByIdOnce(id: Long): FixedEvent?
    suspend fun insert(event: FixedEvent): Long
    suspend fun update(event: FixedEvent)
    suspend fun delete(id: Long)
}