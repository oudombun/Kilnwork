/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.kilnwork.core.model

import androidx.compose.runtime.Immutable

@Immutable
data class FocusSession(
    val id: Long = 0L,
    val categoryName: String,
    val categoryColorHex: Long,
    val phase: FocusPhase,
    val durationMinutes: Int,
    val completedAtEpochMs: Long,
    val localDateEpochDay: Long,
)

@Immutable
data class DailyFocusSummary(
    val localDateEpochDay: Long,
    val totalFocusMinutes: Int,
    val sessionCount: Int,
)
