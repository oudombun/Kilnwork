/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.kilnwork.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.oudombun.kilnwork.core.model.FocusCategory
import com.oudombun.kilnwork.core.model.FocusPhase
import com.oudombun.kilnwork.core.model.FocusSession

@Entity(tableName = "focus_categories")
data class FocusCategoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    @ColumnInfo(name = "color_hex")
    val colorHex: Long,
    @ColumnInfo(name = "sort_order")
    val sortOrder: Int,
)

@Entity(
    tableName = "focus_sessions",
    indices = [
        Index(value = ["local_date_epoch_day"]),
        Index(value = ["phase", "local_date_epoch_day"]),
    ],
)
data class FocusSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "category_name")
    val categoryName: String,
    @ColumnInfo(name = "category_color_hex")
    val categoryColorHex: Long,
    val phase: FocusPhase,
    @ColumnInfo(name = "duration_minutes")
    val durationMinutes: Int,
    @ColumnInfo(name = "completed_at_epoch_ms")
    val completedAtEpochMs: Long,
    @ColumnInfo(name = "local_date_epoch_day")
    val localDateEpochDay: Long,
)

data class DailyFocusSummaryTuple(
    @ColumnInfo(name = "local_date_epoch_day")
    val localDateEpochDay: Long,
    @ColumnInfo(name = "total_focus_minutes")
    val totalFocusMinutes: Int,
    @ColumnInfo(name = "session_count")
    val sessionCount: Int,
)

fun FocusCategoryEntity.asExternalModel(): FocusCategory = FocusCategory(
    id = id,
    name = name,
    colorHex = colorHex,
    sortOrder = sortOrder,
)

fun FocusCategory.asEntity(): FocusCategoryEntity = FocusCategoryEntity(
    id = id,
    name = name,
    colorHex = colorHex,
    sortOrder = sortOrder,
)

fun FocusSessionEntity.asExternalModel(): FocusSession = FocusSession(
    id = id,
    categoryName = categoryName,
    categoryColorHex = categoryColorHex,
    phase = phase,
    durationMinutes = durationMinutes,
    completedAtEpochMs = completedAtEpochMs,
    localDateEpochDay = localDateEpochDay,
)

fun FocusSession.asEntity(): FocusSessionEntity = FocusSessionEntity(
    id = id,
    categoryName = categoryName,
    categoryColorHex = categoryColorHex,
    phase = phase,
    durationMinutes = durationMinutes,
    completedAtEpochMs = completedAtEpochMs,
    localDateEpochDay = localDateEpochDay,
)
