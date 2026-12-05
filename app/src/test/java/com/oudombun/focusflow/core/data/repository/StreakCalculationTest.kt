/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.focusflow.core.data.repository

import org.junit.Assert.assertEquals
import org.junit.Test

class StreakCalculationTest {

    @Test
    fun `streak counts consecutive days including today`() {
        val daysDesc = listOf(105L, 104L, 103L, 100L)
        assertEquals(3, OfflineFirstFocusSessionRepository.calculateStreak(daysDesc, todayEpochDay = 105L))
    }

    @Test
    fun `streak stays alive if last session was yesterday`() {
        val daysDesc = listOf(104L, 103L)
        assertEquals(2, OfflineFirstFocusSessionRepository.calculateStreak(daysDesc, todayEpochDay = 105L))
    }

    @Test
    fun `streak resets when gap exceeds one day`() {
        val daysDesc = listOf(102L, 101L)
        assertEquals(0, OfflineFirstFocusSessionRepository.calculateStreak(daysDesc, todayEpochDay = 105L))
    }
}
