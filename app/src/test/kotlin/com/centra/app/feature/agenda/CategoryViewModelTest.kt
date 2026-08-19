package com.centra.app.feature.agenda

import com.centra.app.domain.model.HabitCategory
import com.centra.app.domain.repository.CategoryRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CategoryViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    private class FakeCategoryRepository : CategoryRepository {
        val categories = MutableStateFlow<MutableList<HabitCategory>>(mutableListOf())
        private var nextId = 1L

        override fun getAll(): Flow<List<HabitCategory>> = categories

        override suspend fun getById(id: Long): HabitCategory? = categories.value.find { it.id == id }

        override suspend fun getDefaults(): List<HabitCategory> = categories.value.filter { it.isDefault }

        override suspend fun insert(category: HabitCategory): Long {
            val id = nextId++
            categories.value = (categories.value + category.copy(id = id)).toMutableList()
            return id
        }

        override suspend fun update(category: HabitCategory) {
            categories.value = categories.value.map { if (it.id == category.id) category else it }.toMutableList()
        }

        override suspend fun deleteCategorySafely(id: Long): Boolean {
            val target = categories.value.find { it.id == id } ?: return false
            if (target.isDefault) return false
            categories.value = categories.value.filter { it.id != id }.toMutableList()
            return true
        }

        override suspend fun getCategoryCount(): Int = categories.value.size
    }

    private lateinit var repository: FakeCategoryRepository
    private lateinit var viewModel: CategoryViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        repository = FakeCategoryRepository()
        viewModel = CategoryViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun addCategoryTrimsName() = runTest {
        viewModel.addCategory("  Trabajo  ", 0xFF0000)
        advanceUntilIdle()
        assertEquals(1, repository.categories.value.size)
        assertEquals("Trabajo", repository.categories.value.first().name)
    }

    @Test
    fun addCategoryWithEmptyNameShowsMessage() = runTest {
        viewModel.addCategory("   ", 0xFF0000)
        advanceUntilIdle()
        assertEquals(0, repository.categories.value.size)
        assertEquals("El nombre no puede estar vacio", viewModel.message.value)
    }

    @Test
    fun deleteDefaultCategoryIsBlocked() = runTest {
        val default = HabitCategory(id = 1, name = "Otros", color = 0, isDefault = true)
        repository.categories.value = mutableListOf(default)
        viewModel.deleteCategory(default)
        advanceUntilIdle()
        assertEquals(1, repository.categories.value.size)
        assertEquals("No se puede eliminar una categoria por defecto", viewModel.message.value)
    }

    @Test
    fun deleteCustomCategorySucceeds() = runTest {
        val custom = HabitCategory(id = 1, name = "Custom", color = 0, isDefault = false)
        repository.categories.value = mutableListOf(custom)
        viewModel.deleteCategory(custom)
        advanceUntilIdle()
        assertEquals(0, repository.categories.value.size)
        assertNull(viewModel.message.value)
    }
}