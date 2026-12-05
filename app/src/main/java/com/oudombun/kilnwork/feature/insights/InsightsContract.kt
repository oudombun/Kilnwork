/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.kilnwork.feature.insights

import androidx.compose.runtime.Immutable
import com.oudombun.kilnwork.core.model.FocusSession

@Immutable
data class HeatmapCell(
    val epochDay: Long,
    val minutes: Int,
    val level: Int,
    val isFuture: Boolean = false,
)

@Immutable
data class MonthHeader(
    val weekColumn: Int,
    val label: String,
)

@Immutable
data class WeeklyBar(
    val label: String,
    val minutes: Int,
    val isToday: Boolean,
)

@Immutable
data class InsightsUiState(
    val todayMinutes: Int = 0,
    val currentStreakDays: Int = 0,
    val allTimeMinutes: Int = 0,
    val dailyGoalMinutes: Int = 120,
    val heatmapCells: List<HeatmapCell> = emptyList(),
    val heatmapMonths: List<MonthHeader> = emptyList(),
    val weeklyBars: List<WeeklyBar> = emptyList(),
    val recentSessions: List<FocusSession> = emptyList(),
)
