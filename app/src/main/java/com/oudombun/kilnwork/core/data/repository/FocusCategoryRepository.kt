/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.kilnwork.core.data.repository

import com.oudombun.kilnwork.core.database.dao.FocusCategoryDao
import com.oudombun.kilnwork.core.database.entity.FocusCategoryEntity
import com.oudombun.kilnwork.core.database.entity.asEntity
import com.oudombun.kilnwork.core.database.entity.asExternalModel
import com.oudombun.kilnwork.core.model.FocusCategory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

interface FocusCategoryRepository {
    fun observeCategories(): Flow<List<FocusCategory>>
    suspend fun ensureDefaultsSeeded()
    suspend fun saveCategory(id: Long?, name: String, colorHex: Long): FocusCategory
    suspend fun deleteCategory(id: Long): Boolean
}

@Singleton
class OfflineFirstFocusCategoryRepository @Inject constructor(
    private val categoryDao: FocusCategoryDao,
) : FocusCategoryRepository {

    override fun observeCategories(): Flow<List<FocusCategory>> {
        return categoryDao.observeCategories().map { list ->
            list.map { it.asExternalModel() }
        }
    }

    override suspend fun ensureDefaultsSeeded() {
        if (categoryDao.countCategories() == 0) {
            categoryDao.insertAll(FocusCategory.Defaults.map { it.asEntity() })
        }
    }

    override suspend fun saveCategory(id: Long?, name: String, colorHex: Long): FocusCategory {
        val trimmed = name.trim()
        val sortOrder = if (id == null || id == 0L) {
            categoryDao.maxSortOrder() + 1
        } else {
            0
        }
        val entity = FocusCategoryEntity(
            id = id ?: 0L,
            name = trimmed,
            colorHex = colorHex,
            sortOrder = sortOrder,
        )
        val savedId = categoryDao.upsertCategory(entity)
        val finalId = if (id != null && id > 0L) id else savedId
        return FocusCategory(
            id = finalId,
            name = trimmed,
            colorHex = colorHex,
            sortOrder = sortOrder,
        )
    }

    override suspend fun deleteCategory(id: Long): Boolean {
        if (categoryDao.countCategories() <= 1) return false
        categoryDao.deleteById(id)
        return true
    }
}
