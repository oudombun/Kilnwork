/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.kilnwork.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.oudombun.kilnwork.core.database.entity.FocusCategoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FocusCategoryDao {

    @Query("SELECT * FROM focus_categories ORDER BY sort_order ASC, id ASC")
    fun observeCategories(): Flow<List<FocusCategoryEntity>>

    @Upsert
    suspend fun upsertCategory(category: FocusCategoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(categories: List<FocusCategoryEntity>)

    @Query("DELETE FROM focus_categories WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT COUNT(*) FROM focus_categories")
    suspend fun countCategories(): Int

    @Query("SELECT COALESCE(MAX(sort_order), -1) FROM focus_categories")
    suspend fun maxSortOrder(): Int
}
