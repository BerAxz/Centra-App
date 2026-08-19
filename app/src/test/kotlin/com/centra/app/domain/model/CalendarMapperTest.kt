package com.centra.app.domain.model

import org.junit.Assert.*
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

class CalendarMapperTest {

    private val weekStart = LocalDate.of(2026, 8, 17) // Monday
    private val weekEnd = weekStart.plusDays(6)

    @Test
    fun mapsHabitOccurrencesCorrectly() {
        val habit = Habit(
            id = 1,
            name = "Study",
            categoryId = 2,
            startDate = LocalDate.of(2026, 8, 1),
            schedules = listOf(
                HabitSchedule(habitId = 1, dayOfWeek = DayOfWeek.MONDAY, startTime = LocalTime.of(18, 0), endTime = LocalTime.of(20, 0)),
                HabitSchedule(habitId = 1, dayOfWeek = DayOfWeek.WEDNESDAY, startTime = LocalTime.of(16, 0), endTime = LocalTime.of(18, 0))
            )
        )

        val items = CalendarMapper.mapToCalendarItems(
            habits = listOf(habit),
            completions = emptyMap(),
            events = emptyList(),
            categoryColors = mapOf(2L to 0xFF0000),
            weekStart = weekStart,
            weekEnd = weekEnd
        )

        assertEquals(2, items.size)
        assertEquals(LocalDate.of(2026, 8, 17), items[0].startDateTime.toLocalDate()) // Monday
        assertEquals(LocalDate.of(2026, 8, 19), items[1].startDateTime.toLocalDate()) // Wednesday
    }

    @Test
    fun respectsStartDate() {
        val habit = Habit(
            id = 1,
            name = "Late",
            categoryId = 1,
            startDate = LocalDate.of(2026, 8, 20), // Thursday
            schedules = listOf(
                HabitSchedule(habitId = 1, dayOfWeek = DayOfWeek.MONDAY, startTime = LocalTime.of(10, 0), endTime = LocalTime.of(11, 0))
            )
        )

        val items = CalendarMapper.mapToCalendarItems(
            listOf(habit), emptyMap(), emptyList(), mapOf(1L to 0xFF0000), weekStart, weekEnd
        )
        assertTrue(items.isEmpty()) // Monday is before startDate
    }

    @Test
    fun respectsEndDate() {
        val habit = Habit(
            id = 1, name = "Ending", categoryId = 1,
            startDate = LocalDate.of(2026, 8, 1),
            endDate = LocalDate.of(2026, 8, 18), // Thursday
            schedules = listOf(
                HabitSchedule(habitId = 1, dayOfWeek = DayOfWeek.FRIDAY, startTime = LocalTime.of(10, 0), endTime = LocalTime.of(11, 0))
            )
        )

        val items = CalendarMapper.mapToCalendarItems(
            listOf(habit), emptyMap(), emptyList(), mapOf(1L to 0xFF0000), weekStart, weekEnd
        )
        assertTrue(items.isEmpty()) // Friday 21st is after endDate 18th
    }

    @Test
    fun marksCompletions() {
        val habit = Habit(
            id = 1, name = "Done", categoryId = 1,
            startDate = LocalDate.of(2026, 8, 1),
            schedules = listOf(
                HabitSchedule(habitId = 1, dayOfWeek = DayOfWeek.TUESDAY, startTime = LocalTime.of(10, 0), endTime = LocalTime.of(11, 0))
            )
        )
        val completions = mapOf(1L to setOf(LocalDate.of(2026, 8, 18)))

        val items = CalendarMapper.mapToCalendarItems(
            listOf(habit), completions, emptyList(), mapOf(1L to 0xFF0000), weekStart, weekEnd
        )
        assertEquals(1, items.size)
        assertTrue(items[0].isCompleted)
    }

    @Test
    fun mapsEvents() {
        val event = FixedEvent(
            id = 1, name = "Class",
            startDate = LocalDate.of(2026, 8, 1),
            schedules = listOf(
                FixedEventSchedule(eventId = 1, dayOfWeek = DayOfWeek.THURSDAY, startTime = LocalTime.of(8, 30), endTime = LocalTime.of(10, 40))
            )
        )
        val items = CalendarMapper.mapToCalendarItems(
            emptyList(), emptyMap(), listOf(event), emptyMap(), weekStart, weekEnd
        )
        assertEquals(1, items.size)
        assertEquals(CalendarItemType.EVENT, items[0].type)
        assertEquals(LocalDate.of(2026, 8, 20), items[0].startDateTime.toLocalDate())
    }

    @Test
    fun skipsInactiveItems() {
        val habit = Habit(
            id = 1, name = "Inactive", categoryId = 1, isActive = false,
            startDate = LocalDate.of(2026, 8, 1),
            schedules = listOf(HabitSchedule(habitId = 1, dayOfWeek = DayOfWeek.MONDAY, startTime = LocalTime.of(10, 0), endTime = LocalTime.of(11, 0)))
        )
        val items = CalendarMapper.mapToCalendarItems(listOf(habit), emptyMap(), emptyList(), mapOf(1L to 0xFF0000), weekStart, weekEnd)
        assertTrue(items.isEmpty())
    }
}