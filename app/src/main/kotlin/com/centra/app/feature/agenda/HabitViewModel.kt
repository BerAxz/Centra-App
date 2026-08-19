package com.centra.app.feature.agenda

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.centra.app.CentraApplication
import com.centra.app.core.notification.NotificationScheduler
import com.centra.app.domain.model.Habit
import com.centra.app.domain.model.HabitCategory
import com.centra.app.domain.model.HabitSchedule
import com.centra.app.domain.repository.HabitRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

data class HabitFormState(
    val habitId: Long? = null,
    val name: String = "",
    val description: String = "",
    val categoryId: Long? = null,
    val selectedDays: Set<DayOfWeek> = emptySet(),
    val daySchedules: Map<DayOfWeek, Pair<LocalTime, LocalTime>> = emptyMap(),
    val startDate: LocalDate = LocalDate.now(),
    val endDate: LocalDate? = null,
    val isActive: Boolean = true,
    val errors: Map<String, String> = emptyMap(),
    val isSaving: Boolean = false,
    val saved: Boolean = false
)

class HabitViewModel(
    private val habitRepository: HabitRepository,
    private val container: CentraApplication
) : ViewModel() {

    private val _formState = MutableStateFlow(HabitFormState())
    val formState: StateFlow<HabitFormState> = _formState.asStateFlow()

    val categories: StateFlow<List<HabitCategory>> by lazy {
        container.container.categoryRepository.getAll()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun consumeMessage() { _message.value = null }

    fun loadForEdit(habitId: Long) {
        viewModelScope.launch {
            val habit = habitRepository.getByIdOnce(habitId) ?: return@launch
            val daySchedules = habit.schedules.associate { it.dayOfWeek to (it.startTime to it.endTime) }
            _formState.value = _formState.value.copy(
                habitId = habit.id,
                name = habit.name,
                description = habit.description ?: "",
                categoryId = habit.categoryId,
                selectedDays = daySchedules.keys,
                daySchedules = daySchedules,
                startDate = habit.startDate,
                endDate = habit.endDate,
                isActive = habit.isActive
            )
        }
    }

    fun prefillDay(day: DayOfWeek, time: LocalTime) {
        val defaultEnd = time.plusHours(1)
        _formState.value = _formState.value.copy(
            selectedDays = setOf(day),
            daySchedules = mapOf(day to (time to defaultEnd))
        )
    }

    fun updateName(name: String) { _formState.value = _formState.value.copy(name = name) }
    fun updateDescription(desc: String) { _formState.value = _formState.value.copy(description = desc) }
    fun updateCategoryId(id: Long) { _formState.value = _formState.value.copy(categoryId = id) }
    fun updateStartDate(date: LocalDate) { _formState.value = _formState.value.copy(startDate = date) }
    fun updateEndDate(date: LocalDate?) { _formState.value = _formState.value.copy(endDate = date) }
    fun updateIsActive(active: Boolean) { _formState.value = _formState.value.copy(isActive = active) }

    fun toggleDay(day: DayOfWeek) {
        val current = _formState.value.selectedDays
        val currentSchedules = _formState.value.daySchedules
        if (day in current) {
            _formState.value = _formState.value.copy(
                selectedDays = current - day,
                daySchedules = currentSchedules - day
            )
        } else {
            val defaultStart = currentSchedules.values.firstOrNull()?.first ?: LocalTime.of(9, 0)
            val defaultEnd = currentSchedules.values.firstOrNull()?.second ?: LocalTime.of(10, 0)
            _formState.value = _formState.value.copy(
                selectedDays = current + day,
                daySchedules = currentSchedules + (day to (defaultStart to defaultEnd))
            )
        }
    }

    fun updateDayTime(day: DayOfWeek, start: LocalTime, end: LocalTime) {
        val current = _formState.value.daySchedules.toMutableMap()
        current[day] = start to end
        _formState.value = _formState.value.copy(daySchedules = current)
    }

    fun save() {
        val state = _formState.value
        val errors = mutableMapOf<String, String>()

        if (state.name.isBlank()) errors["name"] = "El nombre es obligatorio"
        if (state.categoryId == null) errors["category"] = "Selecciona una categoria"
        if (state.selectedDays.isEmpty()) errors["days"] = "Selecciona al menos un dia"
        state.daySchedules.forEach { (day, times) ->
            if (times.second <= times.first) {
                errors["time_${day.value}"] = "La hora de fin debe ser posterior al inicio"
            }
        }
        if (state.endDate != null && state.endDate <= state.startDate) {
            errors["endDate"] = "La fecha de fin debe ser posterior al inicio"
        }

        if (errors.isNotEmpty()) {
            _formState.value = state.copy(errors = errors)
            return
        }

        _formState.value = state.copy(errors = emptyMap(), isSaving = true)
        viewModelScope.launch {
            try {
                val schedules = state.daySchedules.map { (day, times) ->
                    HabitSchedule(habitId = 0, dayOfWeek = day, startTime = times.first, endTime = times.second)
                }
                val habit = Habit(
                    id = state.habitId ?: 0,
                    name = state.name.trim(),
                    description = state.description.ifBlank { null },
                    categoryId = state.categoryId!!,
                    startDate = state.startDate,
                    endDate = state.endDate,
                    isActive = state.isActive,
                    schedules = schedules
                )
                if (state.habitId != null) {
                    habitRepository.update(habit)
                    val oldHabit = habitRepository.getByIdOnce(state.habitId) ?: habit
                    NotificationScheduler.cancelHabit(oldHabit, container)
                    NotificationScheduler.scheduleHabit(habit, container)
                } else {
                    val newId = habitRepository.insert(habit)
                    NotificationScheduler.scheduleHabit(habit.copy(id = newId), container)
                }
                _formState.value = _formState.value.copy(isSaving = false, saved = true)
            } catch (e: Exception) {
                _formState.value = _formState.value.copy(isSaving = false)
                _message.value = "Error al guardar: ${e.message}"
            }
        }
    }

    fun delete() {
        val id = _formState.value.habitId ?: return
        viewModelScope.launch {
            val habit = habitRepository.getByIdOnce(id)
            habitRepository.delete(id)
            if (habit != null) NotificationScheduler.cancelHabit(habit, container)
            _formState.value = _formState.value.copy(saved = true)
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as CentraApplication
                HabitViewModel(app.container.habitRepository, app)
            }
        }
    }
}