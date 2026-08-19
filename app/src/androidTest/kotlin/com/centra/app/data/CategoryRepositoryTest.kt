package com.centra.app.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.centra.app.data.local.database.CentraDatabase
import com.centra.app.data.repository.CategoryRepositoryImpl
import com.centra.app.data.repository.CategorySeeder
import com.centra.app.domain.model.DefaultCategories
import com.centra.app.domain.model.Habit
import com.centra.app.domain.model.HabitCategory
import com.centra.app.domain.repository.CategoryRepository
import com.centra.app.domain.repository.HabitRepository
import com.centra.app.data.repository.HabitRepositoryImpl
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class CategoryRepositoryTest {

    private lateinit var database: CentraDatabase
    private lateinit var categoryRepository: CategoryRepository
    private lateinit var habitRepository: HabitRepository

    @Before
    fun setUp() = runBlocking {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            CentraDatabase::class.java
        ).build()
        CategorySeeder.seedIfEmpty(database.habitCategoryDao())
        categoryRepository = CategoryRepositoryImpl(database)
        habitRepository = HabitRepositoryImpl(database.habitDao(), database.habitScheduleDao(), database.habitCompletionDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun defaultCategoriesAreSeeded() = runBlocking {
        val defaults = categoryRepository.getDefaults()
        assertEquals(7, defaults.size)
        assertTrue(defaults.any { it.name == DefaultCategories.OTHER_NAME })
    }

    @Test
    fun deleteDefaultCategoryReturnsFalse() = runBlocking {
        val defaults = categoryRepository.getDefaults()
        val otros = defaults.first { it.name == DefaultCategories.OTHER_NAME }
        assertFalse(categoryRepository.deleteCategorySafely(otros.id))
    }

    @Test
    fun deleteCustomCategoryReassignsHabitsToOtros() = runBlocking {
        val defaults = categoryRepository.getDefaults()
        val otros = defaults.first { it.name == DefaultCategories.OTHER_NAME }

        val customId = categoryRepository.insert(HabitCategory(name = "Custom", color = 0xFF111111))
        habitRepository.insert(
            Habit(
                name = "Habit A",
                categoryId = customId,
                startDate = LocalDate.of(2026, 8, 17)
            )
        )

        assertTrue(categoryRepository.deleteCategorySafely(customId))

        val habits = habitRepository.getAll().first()
        assertEquals(1, habits.size)
        assertEquals(otros.id, habits.first().categoryId)
    }
}