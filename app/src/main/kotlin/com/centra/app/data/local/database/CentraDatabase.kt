package com.centra.app.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.centra.app.data.local.dao.*
import com.centra.app.data.local.entity.*

@Database(
    entities = [
        HabitEntity::class,
        HabitCategoryEntity::class,
        HabitScheduleEntity::class,
        HabitCompletionEntity::class,
        FixedEventEntity::class,
        FixedEventScheduleEntity::class
    ],
    version = 2,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class CentraDatabase : RoomDatabase() {

    abstract fun habitDao(): HabitDao
    abstract fun habitCategoryDao(): HabitCategoryDao
    abstract fun habitScheduleDao(): HabitScheduleDao
    abstract fun habitCompletionDao(): HabitCompletionDao
    abstract fun fixedEventDao(): FixedEventDao
    abstract fun fixedEventScheduleDao(): FixedEventScheduleDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE habits ADD COLUMN notificationEnabled INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE habits ADD COLUMN notificationMinutesBefore INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE fixed_events ADD COLUMN notificationEnabled INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE fixed_events ADD COLUMN notificationMinutesBefore INTEGER NOT NULL DEFAULT 0")
            }
        }
    }
}