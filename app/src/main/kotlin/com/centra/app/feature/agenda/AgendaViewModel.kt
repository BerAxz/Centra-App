package com.centra.app.feature.agenda

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.centra.app.CentraApplication
import com.centra.app.domain.model.*
import com.centra.app.domain.repository.CategoryRepository
import com.centra.app.domain.repository.EventRepository
import com.centra.app.domain.repository.HabitRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class AgendaViewModel(
    private val habitRepository: HabitRepository,
    private val eventRepository: EventRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _currentWeekStart = MutableStateFlow(CalendarMapper.getCurrentWeekMonday())
    val currentWeekStart: StateFlow<LocalDate> = _currentWeekStart.asStateFlow()

    val weekDays: StateFlow<List<LocalDate>> = _currentWeekStart.map { start ->
        (0..6).map { start.plusDays(it.toLong()) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Bumps every time completions change, forcing the calendar combine to re-run
    private val _completionVersion = MutableStateFlow(0)

    private data class CalendarInput(
        val habits: List<Habit>,
        val events: List<FixedEvent>,
        val categories: List<HabitCategory>,
        val weekStart: LocalDate,
        val completionVersion: Int
    )

    val calendarItems: StateFlow<List<CalendarItem>> = combine(
        habitRepository.getActive(),
        eventRepository.getActive(),
        categoryRepository.getAll(),
        _currentWeekStart,
        _completionVersion
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        CalendarInput(
            habits = values[0] as List<Habit>,
            events = values[1] as List<FixedEvent>,
            categories = values[2] as List<HabitCategory>,
            weekStart = values[3] as LocalDate,
            completionVersion = values[4] as Int
        )
    }.flatMapLatest { input ->
        flow {
            val weekEnd = input.weekStart.plusDays(6)
            val completions = habitRepository.getCompletionsInRange(input.weekStart, weekEnd)
            val categoryColors = input.categories.associate { it.id to it.color }
            emit(
                CalendarMapper.mapToCalendarItems(
                    input.habits, completions, input.events, categoryColors, input.weekStart, weekEnd
                )
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun previousWeek() { _currentWeekStart.value = _currentWeekStart.value.minusWeeks(1) }
    fun nextWeek() { _currentWeekStart.value = _currentWeekStart.value.plusWeeks(1) }
    fun goToCurrentWeek() { _currentWeekStart.value = CalendarMapper.getCurrentWeekMonday() }

    fun setCompleted(habitId: Long, date: LocalDate, completed: Boolean) {
        viewModelScope.launch {
            habitRepository.setCompleted(habitId, date, completed)
            _completionVersion.value++
        }
    }

    fun deleteHabit(id: Long) {
        viewModelScope.launch { habitRepository.delete(id) }
    }

    fun deleteEvent(id: Long) {
        viewModelScope.launch { eventRepository.delete(id) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as CentraApplication
                AgendaViewModel(
                    app.container.habitRepository,
                    app.container.eventRepository,
                    app.container.categoryRepository
                )
            }
        }
    }
}