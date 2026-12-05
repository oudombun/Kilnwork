/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.kilnwork.service

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.oudombun.kilnwork.core.model.FocusCategory
import com.oudombun.kilnwork.core.model.FocusPhase
import com.oudombun.kilnwork.core.model.TimerEvent
import com.oudombun.kilnwork.core.model.TimerState
import com.oudombun.kilnwork.core.model.TimerStatus
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TimerServiceController @Inject constructor(
    @ApplicationContext private val context: Context,
    private val timerController: TimerController,
) {
    val state: StateFlow<TimerState> = timerController.state
    val events: SharedFlow<TimerEvent> = timerController.events

    fun startOrResume() {
        dispatchServiceAction(TimerService.ACTION_START_OR_RESUME)
    }

    fun pause() {
        dispatchServiceAction(TimerService.ACTION_PAUSE)
    }

    fun reset() {
        if (timerController.state.value.status == TimerStatus.IDLE) {
            timerController.reset()
        } else {
            dispatchServiceAction(TimerService.ACTION_RESET)
        }
    }

    fun skipPhase() {
        if (timerController.state.value.status == TimerStatus.IDLE) {
            timerController.skipPhase()
        } else {
            dispatchServiceAction(TimerService.ACTION_SKIP)
        }
    }

    fun selectPhase(phase: FocusPhase) {
        timerController.selectPhase(phase)
    }

    fun selectCategory(category: FocusCategory) {
        timerController.selectCategory(category)
    }

    fun syncServiceIfActive() {
        if (timerController.state.value.status != TimerStatus.IDLE) {
            dispatchServiceAction(TimerService.ACTION_SYNC)
        }
    }

    private fun dispatchServiceAction(action: String) {
        val intent = Intent(context, TimerService::class.java).apply {
            this.action = action
        }
        ContextCompat.startForegroundService(context, intent)
    }
}
