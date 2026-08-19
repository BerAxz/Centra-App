package com.centra.app.data.repository

import androidx.room.withTransaction
import com.centra.app.data.local.database.CentraDatabase
import com.centra.app.data.local.entity.HabitCategoryEntity
import com.centra.app.domain.model.DefaultCategories
import com.centra.app.domain.model.HabitCategory
import com.centra.app.domain.repository.CategoryRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class CategoryRepositoryImpl(
    private val database: CentraDatabase
) : CategoryRepository {

    private val categoryDao = database.habitCategoryDao()
    private val habitDao = database.habitDao()

    override fun getAll(): Flow<List<HabitCategory>> =
        categoryDao.getAll().map { entities -> entities.map { it.toModel() } }.flowOn(Dispatchers.IO)

    override suspend fun getById(id: Long): HabitCategory? = withContext(Dispatchers.IO) {
        categoryDao.getByIdOnce(id)?.toModel()
    }

    override suspend fun getDefaults(): List<HabitCategory> = withContext(Dispatchers.IO) {
        categoryDao.getDefaults().map { it.toModel() }
    }

    override suspend fun insert(category: HabitCategory): Long = withContext(Dispatchers.IO) {
        categoryDao.insert(category.toEntity())
    }

    override suspend fun update(category: HabitCategory) = withContext(Dispatchers.IO) {
        categoryDao.update(category.toEntity())
    }

    override suspend fun deleteCategorySafely(id: Long): Boolean = withContext(Dispatchers.IO) {
        val category = categoryDao.getByIdOnce(id) ?: return@withContext false
        if (category.isDefault) return@withContext false

        val other = categoryDao.getDefaultByName(DefaultCategories.OTHER_NAME) ?: return@withContext false

        database.withTransaction {
            habitDao.reassignCategory(id, other.id)
            categoryDao.deleteById(id)
        }
        true
    }

    override suspend fun getCategoryCount(): Int = withContext(Dispatchers.IO) {
        categoryDao.count()
    }

    private fun HabitCategoryEntity.toModel(): HabitCategory = HabitCategory(
        id = id, name = name, color = color, isDefault = isDefault, createdAt = createdAt
    )

    private fun HabitCategory.toEntity(): HabitCategoryEntity = HabitCategoryEntity(
        id = id, name = name, color = color, isDefault = isDefault, createdAt = createdAt
    )
}