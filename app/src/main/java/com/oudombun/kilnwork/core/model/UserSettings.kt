/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.kilnwork.core.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class UserSettings(
    val focusDurationMinutes: Int = 25,
    val shortBreakMinutes: Int = 5,
    val longBreakMinutes: Int = 15,
    val sessionsBeforeLongBreak: Int = 4,
    val dailyGoalMinutes: Int = 120,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val dailyReminderEnabled: Boolean = false,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0,
    val soundAndHapticsEnabled: Boolean = true,
)

@Immutable
@Serializable
data class ActiveTimerSnapshot(
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val phase: FocusPhase = FocusPhase.FOCUS,
    val category: FocusCategory = FocusCategory.Default,
    val totalDurationMs: Long = 25 * 60_000L,
    val targetEndRealtimeMs: Long = 0L,
    val targetEndEpochMs: Long = 0L,
    val remainingWhenPausedMs: Long = 25 * 60_000L,
    val completedFocusCountInCycle: Int = 0,
)
