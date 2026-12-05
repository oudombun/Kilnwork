/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.kilnwork.feature.timer

import androidx.compose.runtime.Immutable
import com.oudombun.kilnwork.core.model.FocusCategory
import com.oudombun.kilnwork.core.model.FocusPhase
import com.oudombun.kilnwork.core.model.TimerState
import java.util.Locale

@Immutable
data class FocusUiState(
    val timer: TimerState = TimerState(),
    val categories: List<FocusCategory> = FocusCategory.Defaults,
    val todayFocusMinutes: Int = 0,
    val dailyGoalMinutes: Int = 120,
    val currentStreakDays: Int = 0,
    val soundAndHapticsEnabled: Boolean = true,
) {
    val formattedRemaining: String
        get() {
            val totalSeconds = ((timer.remainingMs + 999L) / 1000L).coerceAtLeast(0L)
            val minutes = totalSeconds / 60L
            val seconds = totalSeconds % 60L
            return String.format(Locale.US, "%02d:%02d", minutes, seconds)
        }

    val dailyGoalProgress: Float
        get() = if (dailyGoalMinutes <= 0) {
            0f
        } else {
            (todayFocusMinutes.toFloat() / dailyGoalMinutes.toFloat()).coerceIn(0f, 1f)
        }
}

sealed interface FocusAction {
    data object ToggleStartPause : FocusAction
    data object Reset : FocusAction
    data object SkipPhase : FocusAction
    data class SelectPhase(val phase: FocusPhase) : FocusAction
    data class SelectCategory(val category: FocusCategory) : FocusAction
}

sealed interface FocusEffect {
    data class ShowMessage(val message: String) : FocusEffect
    data object TriggerCompletionHaptic : FocusEffect
}
