/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.kilnwork.core.model

import androidx.compose.runtime.Immutable

enum class TimerStatus {
    IDLE,
    RUNNING,
    PAUSED,
}

@Immutable
data class TimerState(
    val phase: FocusPhase = FocusPhase.FOCUS,
    val category: FocusCategory = FocusCategory.Default,
    val status: TimerStatus = TimerStatus.IDLE,
    val totalDurationMs: Long = 25 * 60_000L,
    val remainingMs: Long = 25 * 60_000L,
    val targetEndRealtimeMs: Long = 0L,
    val targetEndEpochMs: Long = 0L,
    val completedFocusCountInCycle: Int = 0,
    val sessionsBeforeLongBreak: Int = 4,
) {
    val progress: Float
        get() = if (totalDurationMs <= 0L) {
            0f
        } else {
            ((totalDurationMs - remainingMs).toFloat() / totalDurationMs.toFloat()).coerceIn(0f, 1f)
        }
}

sealed interface TimerEvent {
    data class PhaseCompleted(
        val completedPhase: FocusPhase,
        val nextPhase: FocusPhase,
        val durationMinutes: Int,
        val category: FocusCategory,
    ) : TimerEvent
}
