package com.centra.app.feature.agenda

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.centra.app.CentraApplication
import com.centra.app.core.notification.NotificationScheduler
import com.centra.app.domain.model.FixedEvent
import com.centra.app.domain.model.FixedEventSchedule
import com.centra.app.domain.repository.EventRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

data class EventFormState(
    val eventId: Long? = null,
    val name: String = "",
    val description: String = "",
    val selectedDays: Set<DayOfWeek> = emptySet(),
    val daySchedules: Map<DayOfWeek, Pair<LocalTime, LocalTime>> = emptyMap(),
    val startDate: LocalDate = LocalDate.now(),
    val endDate: LocalDate? = null,
    val isActive: Boolean = true,
    val errors: Map<String, String> = emptyMap(),
    val isSaving: Boolean = false,
    val saved: Boolean = false
)

class EventViewModel(
    private val eventRepository: EventRepository,
    private val app: CentraApplication
) : ViewModel() {

    private val _formState = MutableStateFlow(EventFormState())
    val formState: StateFlow<EventFormState> = _formState.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun consumeMessage() { _message.value = null }

    fun loadForEdit(eventId: Long) {
        viewModelScope.launch {
            val event = eventRepository.getByIdOnce(eventId) ?: return@launch
            val daySchedules = event.schedules.associate { it.dayOfWeek to (it.startTime to it.endTime) }
            _formState.value = _formState.value.copy(
                eventId = event.id,
                name = event.name,
                description = event.description ?: "",
                selectedDays = daySchedules.keys,
                daySchedules = daySchedules,
                startDate = event.startDate,
                endDate = event.endDate,
                isActive = event.isActive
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
    fun updateStartDate(date: LocalDate) { _formState.value = _formState.value.copy(startDate = date) }
    fun updateEndDate(date: LocalDate?) { _formState.value = _formState.value.copy(endDate = date) }
    fun updateIsActive(active: Boolean) { _formState.value = _formState.value.copy(isActive = active) }

    fun toggleDay(day: DayOfWeek) {
        val current = _formState.value.selectedDays
        val currentSchedules = _formState.value.daySchedules
        if (day in current) {
            _formState.value = _formState.value.copy(selectedDays = current - day, daySchedules = currentSchedules - day)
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
                    FixedEventSchedule(eventId = 0, dayOfWeek = day, startTime = times.first, endTime = times.second)
                }
                val event = FixedEvent(
                    id = state.eventId ?: 0,
                    name = state.name.trim(),
                    description = state.description.ifBlank { null },
                    startDate = state.startDate,
                    endDate = state.endDate,
                    isActive = state.isActive,
                    schedules = schedules
                )
                if (state.eventId != null) {
                    eventRepository.update(event)
                    val oldEvent = eventRepository.getByIdOnce(state.eventId) ?: event
                    NotificationScheduler.cancelEvent(oldEvent, app)
                    NotificationScheduler.scheduleEvent(event, app)
                } else {
                    val newId = eventRepository.insert(event)
                    NotificationScheduler.scheduleEvent(event.copy(id = newId), app)
                }
                _formState.value = _formState.value.copy(isSaving = false, saved = true)
            } catch (e: Exception) {
                _formState.value = _formState.value.copy(isSaving = false)
                _message.value = "Error al guardar: ${e.message}"
            }
        }
    }

    fun delete() {
        val id = _formState.value.eventId ?: return
        viewModelScope.launch {
            val event = eventRepository.getByIdOnce(id)
            eventRepository.delete(id)
            if (event != null) NotificationScheduler.cancelEvent(event, app)
            _formState.value = _formState.value.copy(saved = true)
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as CentraApplication
                EventViewModel(app.container.eventRepository, app)
            }
        }
    }
}