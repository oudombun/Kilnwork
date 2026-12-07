/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.kilnwork.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.oudombun.kilnwork.core.data.repository.FocusSessionRepository
import com.oudombun.kilnwork.core.data.repository.UserSettingsRepository
import com.oudombun.kilnwork.core.notifications.KilnworkNotificationHelper
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

@HiltWorker
class DailyGoalReminderWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val userSettingsRepository: UserSettingsRepository,
    private val focusSessionRepository: FocusSessionRepository,
    private val notificationHelper: KilnworkNotificationHelper,
    private val reminderScheduler: ReminderScheduler,
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val settings = userSettingsRepository.settings.first()
        if (!settings.dailyReminderEnabled) {
            return Result.success()
        }

        val todayMinutes = focusSessionRepository.observeTodayFocusMinutes().first()
        if (todayMinutes < settings.dailyGoalMinutes) {
            notificationHelper.showDailyReminderNotification(
                todayMinutes = todayMinutes,
                dailyGoalMinutes = settings.dailyGoalMinutes,
            )
        }

        reminderScheduler.scheduleNextDayReminder(
            hour = settings.reminderHour,
            minute = settings.reminderMinute,
        )
        return Result.success()
    }
}
