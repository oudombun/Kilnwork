/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.focusflow.core.common

import android.os.SystemClock
import java.time.LocalDate
import javax.inject.Inject

interface TimeProvider {
    fun elapsedRealtimeMs(): Long
    fun currentTimeMillis(): Long
    fun currentLocalDate(): LocalDate
}

class SystemTimeProvider @Inject constructor() : TimeProvider {
    override fun elapsedRealtimeMs(): Long = SystemClock.elapsedRealtime()
    override fun currentTimeMillis(): Long = System.currentTimeMillis()
    override fun currentLocalDate(): LocalDate = LocalDate.now()
}
