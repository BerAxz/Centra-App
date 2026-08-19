package com.centra.app.core.di

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import com.centra.app.data.local.database.CentraDatabase
import com.centra.app.data.repository.*
import com.centra.app.domain.repository.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AppContainer(context: Context) {

    private val database: CentraDatabase = Room.databaseBuilder(
        context.applicationContext,
        CentraDatabase::class.java,
        "centra_database"
    )
        .addMigrations(CentraDatabase.MIGRATION_1_2)
        .addCallback(object : androidx.room.RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                CoroutineScope(Dispatchers.IO).launch {
                    CategorySeeder.seedIfEmpty(database.habitCategoryDao())
                }
            }
        })
        .build()

    val habitRepository: HabitRepository by lazy {
        HabitRepositoryImpl(database.habitDao(), database.habitScheduleDao(), database.habitCompletionDao())
    }

    val categoryRepository: CategoryRepository by lazy {
        CategoryRepositoryImpl(database)
    }

    val eventRepository: EventRepository by lazy {
        EventRepositoryImpl(database.fixedEventDao(), database.fixedEventScheduleDao())
    }
}