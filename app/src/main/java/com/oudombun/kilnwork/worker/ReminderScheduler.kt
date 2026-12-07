/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.kilnwork.worker

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun scheduleDailyReminder(hour: Int, minute: Int) {
        enqueueAtDelay(
            initialDelayMs = computeNextRunDelayMillis(hour, minute, forceTomorrow = false),
            policy = ExistingWorkPolicy.REPLACE,
        )
    }

    fun scheduleNextDayReminder(hour: Int, minute: Int) {
        enqueueAtDelay(
            initialDelayMs = computeNextRunDelayMillis(hour, minute, forceTomorrow = true),
            policy = ExistingWorkPolicy.APPEND_OR_REPLACE,
        )
    }

    fun cancelDailyReminder() {
        WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_WORK_NAME)
    }

    private fun enqueueAtDelay(initialDelayMs: Long, policy: ExistingWorkPolicy) {
        val request = OneTimeWorkRequestBuilder<DailyGoalReminderWorker>()
            .setInitialDelay(initialDelayMs, TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            UNIQUE_WORK_NAME,
            policy,
            request,
        )
    }

    private fun computeNextRunDelayMillis(
        hour: Int,
        minute: Int,
        forceTomorrow: Boolean,
    ): Long {
        val now = LocalDateTime.now()
        val targetTime = LocalTime.of(hour.coerceIn(0, 23), minute.coerceIn(0, 59))
        val targetToday = now.toLocalDate().atTime(targetTime)
        val nextRun = if (forceTomorrow || !targetToday.isAfter(now)) {
            targetToday.plusDays(1)
        } else {
            targetToday
        }
        return Duration.between(now, nextRun).toMillis().coerceAtLeast(1_000L)
    }

    companion object {
        const val UNIQUE_WORK_NAME = "kilnwork_daily_goal_reminder"
    }
}
