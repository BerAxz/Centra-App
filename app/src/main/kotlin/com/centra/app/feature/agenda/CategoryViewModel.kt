package com.centra.app.feature.agenda

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.centra.app.CentraApplication
import com.centra.app.domain.model.HabitCategory
import com.centra.app.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CategoryViewModel(
    private val repository: CategoryRepository
) : ViewModel() {

    val categories: StateFlow<List<HabitCategory>> = repository.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun consumeMessage() {
        _message.value = null
    }

    fun addCategory(name: String, color: Long) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            _message.value = "El nombre no puede estar vacio"
            return
        }
        viewModelScope.launch {
            repository.insert(HabitCategory(name = trimmed, color = color))
        }
    }

    fun updateCategory(category: HabitCategory) {
        val trimmed = category.name.trim()
        if (trimmed.isEmpty()) {
            _message.value = "El nombre no puede estar vacio"
            return
        }
        viewModelScope.launch {
            repository.update(category.copy(name = trimmed))
        }
    }

    fun deleteCategory(category: HabitCategory) {
        if (category.isDefault) {
            _message.value = "No se puede eliminar una categoria por defecto"
            return
        }
        viewModelScope.launch {
            val deleted = repository.deleteCategorySafely(category.id)
            if (!deleted) {
                _message.value = "No se pudo eliminar la categoria"
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as CentraApplication
                CategoryViewModel(app.container.categoryRepository)
            }
        }
    }
}