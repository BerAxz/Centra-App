package com.centra.app.data.repository

import com.centra.app.data.local.dao.*
import com.centra.app.data.local.entity.FixedEventEntity
import com.centra.app.data.local.entity.FixedEventScheduleEntity
import com.centra.app.domain.model.FixedEvent
import com.centra.app.domain.repository.EventRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.time.DayOfWeek
import java.time.LocalDate

class EventRepositoryImpl(
    private val eventDao: FixedEventDao,
    private val scheduleDao: FixedEventScheduleDao
) : EventRepository {

    override fun getAll(): Flow<List<FixedEvent>> =
        eventDao.getAllWithSchedules().map { list -> list.map { it.toModel() } }.flowOn(Dispatchers.IO)

    override fun getById(id: Long): Flow<FixedEvent?> =
        eventDao.getAllWithSchedules().map { it.find { w -> w.event.id == id }?.toModel() }.flowOn(Dispatchers.IO)

    override fun getActive(): Flow<List<FixedEvent>> =
        eventDao.getAllActiveWithSchedules().map { list -> list.map { it.toModel() } }.flowOn(Dispatchers.IO)

    override suspend fun getByIdOnce(id: Long): FixedEvent? = withContext(Dispatchers.IO) {
        eventDao.getByIdWithSchedules(id)?.toModel()
    }

    override suspend fun insert(event: FixedEvent): Long = withContext(Dispatchers.IO) {
        val entity = event.toEntity()
        val id = eventDao.insert(entity)
        val schedules = event.schedules.map {
            FixedEventScheduleEntity(eventId = id, dayOfWeek = it.dayOfWeek.value, startTime = it.startTime.toString(), endTime = it.endTime.toString())
        }
        scheduleDao.insertAll(schedules)
        id
    }

    override suspend fun update(event: FixedEvent) = withContext(Dispatchers.IO) {
        val entity = event.toEntity().copy(updatedAt = System.currentTimeMillis())
        eventDao.update(entity)
        scheduleDao.deleteByEventId(event.id)
        val schedules = event.schedules.map {
            FixedEventScheduleEntity(eventId = event.id, dayOfWeek = it.dayOfWeek.value, startTime = it.startTime.toString(), endTime = it.endTime.toString())
        }
        scheduleDao.insertAll(schedules)
    }

    override suspend fun delete(id: Long) = withContext(Dispatchers.IO) {
        eventDao.deleteById(id)
    }

    private fun EventWithSchedules.toModel(): FixedEvent = FixedEvent(
        id = event.id, name = event.name, description = event.description,
        startDate = LocalDate.parse(event.startDate), endDate = event.endDate?.let { LocalDate.parse(it) },
        isActive = event.isActive, notificationEnabled = event.notificationEnabled,
        notificationMinutesBefore = event.notificationMinutesBefore,
        createdAt = event.createdAt, updatedAt = event.updatedAt,
        schedules = schedules.map { s ->
            com.centra.app.domain.model.FixedEventSchedule(
                id = s.id, eventId = s.eventId, dayOfWeek = DayOfWeek.of(s.dayOfWeek),
                startTime = java.time.LocalTime.parse(s.startTime), endTime = java.time.LocalTime.parse(s.endTime)
            )
        }
    )

    private fun FixedEvent.toEntity(): FixedEventEntity = FixedEventEntity(
        id = id, name = name, description = description,
        startDate = startDate.toString(), endDate = endDate?.toString(),
        isActive = isActive, notificationEnabled = notificationEnabled,
        notificationMinutesBefore = notificationMinutesBefore,
        createdAt = createdAt, updatedAt = updatedAt
    )
}