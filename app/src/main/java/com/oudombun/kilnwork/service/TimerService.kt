/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.kilnwork.service

import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.ServiceCompat
import com.oudombun.kilnwork.core.model.FocusPhase
import com.oudombun.kilnwork.core.model.TimerEvent
import com.oudombun.kilnwork.core.model.TimerState
import com.oudombun.kilnwork.core.model.TimerStatus
import com.oudombun.kilnwork.core.notifications.KilnworkNotificationHelper
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class TimerService : Service() {

    @Inject
    lateinit var timerController: TimerController

    @Inject
    lateinit var notificationHelper: KilnworkNotificationHelper

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var isForeground = false
    private var isObserving = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_OR_RESUME -> timerController.startOrResume()
            ACTION_PAUSE -> timerController.pause()
            ACTION_RESET -> timerController.reset()
            ACTION_SKIP -> timerController.skipPhase()
            ACTION_SYNC -> Unit
        }

        val currentState = timerController.state.value
        if (currentState.status == TimerStatus.IDLE) {
            stopForegroundAndSelf()
            return START_NOT_STICKY
        }

        promoteToForeground(currentState)
        startObservingIfNeeded()
        return START_STICKY
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun startObservingIfNeeded() {
        if (isObserving) return
        isObserving = true

        serviceScope.launch {
            timerController.state
                .distinctUntilChangedBy {
                    NotificationKey(
                        status = it.status,
                        phase = it.phase,
                        categoryName = it.category.name,
                        targetEndEpochMs = it.targetEndEpochMs,
                        pausedSeconds = if (it.status == TimerStatus.PAUSED) it.remainingMs / 1000L else 0L,
                    )
                }
                .collect { state ->
                    if (state.status == TimerStatus.IDLE) {
                        stopForegroundAndSelf()
                    } else if (!isForeground) {
                        promoteToForeground(state)
                    } else {
                        notificationHelper.updateOngoingNotification(state)
                    }
                }
        }

        serviceScope.launch {
            timerController.events.collect { event ->
                when (event) {
                    is TimerEvent.PhaseCompleted -> {
                        notificationHelper.showPhaseCompletedNotification(event)
                    }
                }
            }
        }
    }

    private fun promoteToForeground(state: TimerState) {
        val notification = notificationHelper.buildOngoingNotification(state)
        val serviceType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        } else {
            0
        }
        ServiceCompat.startForeground(
            this,
            KilnworkNotificationHelper.NOTIFICATION_ID_ONGOING,
            notification,
            serviceType,
        )
        isForeground = true
    }

    private fun stopForegroundAndSelf() {
        if (isForeground) {
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
            isForeground = false
        }
        stopSelf()
    }

    private data class NotificationKey(
        val status: TimerStatus,
        val phase: FocusPhase,
        val categoryName: String,
        val targetEndEpochMs: Long,
        val pausedSeconds: Long,
    )

    companion object {
        const val ACTION_START_OR_RESUME = "com.oudombun.kilnwork.action.START_OR_RESUME"
        const val ACTION_PAUSE = "com.oudombun.kilnwork.action.PAUSE"
        const val ACTION_RESET = "com.oudombun.kilnwork.action.RESET"
        const val ACTION_SKIP = "com.oudombun.kilnwork.action.SKIP"
        const val ACTION_SYNC = "com.oudombun.kilnwork.action.SYNC"
    }
}
