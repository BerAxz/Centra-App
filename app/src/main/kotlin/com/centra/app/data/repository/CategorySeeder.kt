package com.centra.app.data.repository

import com.centra.app.data.local.dao.HabitCategoryDao
import com.centra.app.data.local.entity.HabitCategoryEntity
import com.centra.app.domain.model.DefaultCategories

object CategorySeeder {

    suspend fun seedIfEmpty(dao: HabitCategoryDao) {
        if (dao.count() > 0) return
        dao.insertAll(
            DefaultCategories.defaults.map {
                HabitCategoryEntity(
                    name = it.name,
                    color = it.color,
                    isDefault = it.isDefault,
                    createdAt = it.createdAt
                )
            }
        )
    }
}