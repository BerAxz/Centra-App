package com.centra.app.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.centra.app.data.local.database.CentraDatabase
import com.centra.app.data.local.entity.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

@RunWith(AndroidJUnit4::class)
class CentraDatabaseTest {

    private lateinit var database: CentraDatabase

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            CentraDatabase::class.java
        ).build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertAndReadCategory() = runBlocking {
        val category = HabitCategoryEntity(name = "Test", color = 0xFF0000)
        val id = database.habitCategoryDao().insert(category)
        val result = database.habitCategoryDao().getByIdOnce(id)
        assertNotNull(result)
        assertEquals("Test", result?.name)
    }

    @Test
    fun insertAndReadHabitWithSchedules() = runBlocking {
        val category = HabitCategoryEntity(name = "Uni", color = 0xFF0000)
        val catId = database.habitCategoryDao().insert(category)

        val habit = HabitEntity(name = "Study", categoryId = catId, startDate = "2026-01-01")
        val habitId = database.habitDao().insert(habit)

        val schedule = HabitScheduleEntity(
            habitId = habitId,
            dayOfWeek = DayOfWeek.MONDAY.value,
            startTime = "18:00",
            endTime = "20:00"
        )
        database.habitScheduleDao().insert(schedule)

        val result = database.habitDao().getByIdOnce(habitId)
        assertNotNull(result)
        assertEquals("Study", result?.name)

        val schedules = database.habitScheduleDao().getByHabitIdOnce(habitId)
        assertEquals(1, schedules.size)
        assertEquals(1, schedules[0].dayOfWeek)
    }

    @Test
    fun completionUniqueConstraint() = runBlocking {
        val category = HabitCategoryEntity(name = "C", color = 0)
        val catId = database.habitCategoryDao().insert(category)
        val habit = HabitEntity(name = "H", categoryId = catId, startDate = "2026-01-01")
        val habitId = database.habitDao().insert(habit)

        val completion1 = HabitCompletionEntity(habitId = habitId, date = "2026-08-18")
        database.habitCompletionDao().insert(completion1)

        val completion2 = HabitCompletionEntity(habitId = habitId, date = "2026-08-18", completedAt = System.currentTimeMillis() + 1000)
        database.habitCompletionDao().insert(completion2)

        val result = database.habitCompletionDao().getByHabitAndDate(habitId, "2026-08-18")
        assertNotNull(result)
    }

    @Test
    fun insertAndReadEvent() = runBlocking {
        val event = FixedEventEntity(name = "Class", startDate = "2026-01-01")
        val eventId = database.fixedEventDao().insert(event)

        val schedule = FixedEventScheduleEntity(
            eventId = eventId,
            dayOfWeek = DayOfWeek.TUESDAY.value,
            startTime = "08:30",
            endTime = "10:40"
        )
        database.fixedEventScheduleDao().insert(schedule)

        val result = database.fixedEventDao().getByIdOnce(eventId)
        assertNotNull(result)
        assertEquals("Class", result?.name)
    }

    @Test
    fun cascadeDeleteHabitRemovesSchedules() = runBlocking {
        val category = HabitCategoryEntity(name = "X", color = 0)
        val catId = database.habitCategoryDao().insert(category)
        val habit = HabitEntity(name = "Del", categoryId = catId, startDate = "2026-01-01")
        val habitId = database.habitDao().insert(habit)
        database.habitScheduleDao().insert(HabitScheduleEntity(habitId = habitId, dayOfWeek = 1, startTime = "10:00", endTime = "11:00"))
        database.habitCompletionDao().insert(HabitCompletionEntity(habitId = habitId, date = "2026-01-01"))

        database.habitDao().deleteById(habitId)

        val schedules = database.habitScheduleDao().getByHabitIdOnce(habitId)
        val completions = database.habitCompletionDao().getByHabitAndDate(habitId, "2026-01-01")
        assertTrue(schedules.isEmpty())
        assertNull(completions)
    }
}