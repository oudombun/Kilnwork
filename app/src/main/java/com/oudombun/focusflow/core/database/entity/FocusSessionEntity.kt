/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.focusflow.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.oudombun.focusflow.core.model.FocusPhase
import com.oudombun.focusflow.core.model.FocusSession
import com.oudombun.focusflow.core.model.FocusTag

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
    val tag: FocusTag,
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

fun FocusSessionEntity.asExternalModel(): FocusSession = FocusSession(
    id = id,
    tag = tag,
    phase = phase,
    durationMinutes = durationMinutes,
    completedAtEpochMs = completedAtEpochMs,
    localDateEpochDay = localDateEpochDay,
)

fun FocusSession.asEntity(): FocusSessionEntity = FocusSessionEntity(
    id = id,
    tag = tag,
    phase = phase,
    durationMinutes = durationMinutes,
    completedAtEpochMs = completedAtEpochMs,
    localDateEpochDay = localDateEpochDay,
)
