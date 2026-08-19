package com.centra.app.data.local.dao

import androidx.room.*
import com.centra.app.data.local.entity.FixedEventEntity
import com.centra.app.data.local.entity.FixedEventScheduleEntity
import kotlinx.coroutines.flow.Flow

data class EventWithSchedules(
    @Embedded val event: FixedEventEntity,
    @Relation(parentColumn = "id", entityColumn = "eventId")
    val schedules: List<FixedEventScheduleEntity>
)

@Dao
interface FixedEventDao {
    @Transaction
    @Query("SELECT * FROM fixed_events ORDER BY createdAt DESC")
    fun getAllWithSchedules(): Flow<List<EventWithSchedules>>

    @Transaction
    @Query("SELECT * FROM fixed_events WHERE id = :id")
    suspend fun getByIdWithSchedules(id: Long): EventWithSchedules?

    @Transaction
    @Query("SELECT * FROM fixed_events WHERE isActive = 1 ORDER BY createdAt DESC")
    fun getAllActiveWithSchedules(): Flow<List<EventWithSchedules>>

    @Query("SELECT * FROM fixed_events ORDER BY createdAt DESC")
    fun getAll(): Flow<List<FixedEventEntity>>

    @Query("SELECT * FROM fixed_events WHERE id = :id")
    fun getById(id: Long): Flow<FixedEventEntity?>

    @Query("SELECT * FROM fixed_events WHERE id = :id")
    suspend fun getByIdOnce(id: Long): FixedEventEntity?

    @Query("SELECT * FROM fixed_events WHERE isActive = 1 ORDER BY createdAt DESC")
    fun getAllActive(): Flow<List<FixedEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: FixedEventEntity): Long

    @Update
    suspend fun update(event: FixedEventEntity)

    @Delete
    suspend fun delete(event: FixedEventEntity)

    @Query("DELETE FROM fixed_events WHERE id = :id")
    suspend fun deleteById(id: Long)
}