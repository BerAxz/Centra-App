package com.centra.app.data.local.dao

import androidx.room.*
import com.centra.app.data.local.entity.HabitCategoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitCategoryDao {

    @Query("SELECT * FROM habit_categories ORDER BY isDefault DESC, name ASC")
    fun getAll(): Flow<List<HabitCategoryEntity>>

    @Query("SELECT * FROM habit_categories WHERE id = :id")
    fun getById(id: Long): Flow<HabitCategoryEntity?>

    @Query("SELECT * FROM habit_categories WHERE id = :id")
    suspend fun getByIdOnce(id: Long): HabitCategoryEntity?

    @Query("SELECT * FROM habit_categories WHERE isDefault = 1")
    suspend fun getDefaults(): List<HabitCategoryEntity>

    @Query("SELECT * FROM habit_categories WHERE name = :name AND isDefault = 1 LIMIT 1")
    suspend fun getDefaultByName(name: String): HabitCategoryEntity?

    @Query("SELECT COUNT(*) FROM habit_categories")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: HabitCategoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(categories: List<HabitCategoryEntity>)

    @Update
    suspend fun update(category: HabitCategoryEntity)

    @Delete
    suspend fun delete(category: HabitCategoryEntity)

    @Query("DELETE FROM habit_categories WHERE id = :id")
    suspend fun deleteById(id: Long)
}