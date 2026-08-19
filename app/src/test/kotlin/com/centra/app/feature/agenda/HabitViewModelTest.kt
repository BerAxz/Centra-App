package com.centra.app.feature.agenda

import com.centra.app.CentraApplication
import com.centra.app.core.di.AppContainer
import com.centra.app.domain.model.Habit
import com.centra.app.domain.model.HabitCategory
import com.centra.app.domain.repository.CategoryRepository
import com.centra.app.domain.repository.HabitRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

@OptIn(ExperimentalCoroutinesApi::class)
class HabitViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    private class FakeHabitRepository : HabitRepository {
        var savedHabit: Habit? = null
        var deletedId: Long? = null
        var completions = mutableMapOf<Pair<Long, String>, Boolean>()

        override fun getAll(): Flow<List<Habit>> = emptyFlow()
        override fun getById(id: Long): Flow<Habit?> = emptyFlow()
        override fun getActive(): Flow<List<Habit>> = emptyFlow()
        override suspend fun getByIdOnce(id: Long): Habit? = savedHabit
        override suspend fun insert(habit: Habit): Long { savedHabit = habit; return 1 }
        override suspend fun update(habit: Habit) { savedHabit = habit }
        override suspend fun delete(id: Long) { deletedId = id }
        override suspend fun setCompleted(habitId: Long, date: LocalDate, completed: Boolean) {
            completions[habitId to date.toString()] = completed
        }
        override suspend fun isCompleted(habitId: Long, date: LocalDate): Boolean = completions[habitId to date.toString()] == true
        override suspend fun getCompletionsInRange(startDate: LocalDate, endDate: LocalDate): Map<Long, Set<LocalDate>> = emptyMap()
    }

    private class FakeCentraApplication : CentraApplication() {
        override fun onCreate() {}
    }

    private lateinit var repository: FakeHabitRepository
    private lateinit var viewModel: HabitViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        repository = FakeHabitRepository()
        viewModel = HabitViewModel(repository, FakeCentraApplication())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun validationFailsWithEmptyName() {
        viewModel.updateName("")
        viewModel.save()
        assertEquals("El nombre es obligatorio", viewModel.formState.value.errors["name"])
    }

    @Test
    fun validationFailsWithoutCategory() {
        viewModel.updateName("Test")
        viewModel.save()
        assertEquals("Selecciona una categoria", viewModel.formState.value.errors["category"])
    }

    @Test
    fun validationFailsWithoutDays() {
        viewModel.updateName("Test")
        viewModel.updateCategoryId(1)
        viewModel.save()
        assertEquals("Selecciona al menos un dia", viewModel.formState.value.errors["days"])
    }

    @Test
    fun toggleDayAddsDayWithDefaultTime() {
        viewModel.toggleDay(DayOfWeek.MONDAY)
        val state = viewModel.formState.value
        assertTrue(DayOfWeek.MONDAY in state.selectedDays)
        assertTrue(state.daySchedules.containsKey(DayOfWeek.MONDAY))
    }

    @Test
    fun toggleDayRemovesDay() {
        viewModel.toggleDay(DayOfWeek.MONDAY)
        viewModel.toggleDay(DayOfWeek.MONDAY)
        val state = viewModel.formState.value
        assertFalse(DayOfWeek.MONDAY in state.selectedDays)
        assertFalse(state.daySchedules.containsKey(DayOfWeek.MONDAY))
    }

    @Test
    fun prefillDaySetsCorrectDayAndTime() {
        viewModel.prefillDay(DayOfWeek.WEDNESDAY, LocalTime.of(18, 0))
        val state = viewModel.formState.value
        assertTrue(DayOfWeek.WEDNESDAY in state.selectedDays)
        assertEquals(LocalTime.of(18, 0), state.daySchedules[DayOfWeek.WEDNESDAY]?.first)
        assertEquals(LocalTime.of(19, 0), state.daySchedules[DayOfWeek.WEDNESDAY]?.second)
    }

    @Test
    fun saveWithValidDataCallsRepository() = runTest {
        viewModel.updateName("Test Habit")
        viewModel.updateCategoryId(1)
        viewModel.toggleDay(DayOfWeek.MONDAY)
        viewModel.save()
        advanceUntilIdle()
        assertNotNull(repository.savedHabit)
        assertEquals("Test Habit", repository.savedHabit?.name)
        assertTrue(viewModel.formState.value.saved)
    }
}