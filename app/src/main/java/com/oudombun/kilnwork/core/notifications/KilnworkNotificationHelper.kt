/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.kilnwork.core.notifications

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.oudombun.kilnwork.MainActivity
import com.oudombun.kilnwork.R
import com.oudombun.kilnwork.core.model.TimerEvent
import com.oudombun.kilnwork.core.model.TimerState
import com.oudombun.kilnwork.core.model.TimerStatus
import com.oudombun.kilnwork.service.TimerService
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class KilnworkNotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val notificationManager: NotificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    fun ensureChannelsCreated() {
        val ongoingChannel = NotificationChannel(
            CHANNEL_TIMER_ONGOING,
            "Active Focus Timer",
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            setShowBadge(false)
        }

        val alertsChannel = NotificationChannel(
            CHANNEL_TIMER_ALERTS,
            "Session Completed",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            enableVibration(true)
        }

        val reminderChannel = NotificationChannel(
            CHANNEL_DAILY_REMINDER,
            "Daily Focus Reminder",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            enableVibration(true)
        }

        notificationManager.deleteNotificationChannel(LEGACY_CHANNEL_DAILY_REMINDER)
        notificationManager.createNotificationChannels(
            listOf(ongoingChannel, alertsChannel, reminderChannel),
        )
    }

    fun buildOngoingNotification(state: TimerState): Notification {
        ensureChannelsCreated()

        val isRunning = state.status == TimerStatus.RUNNING
        val title = "${state.phase.displayName} · ${state.category.name}"
        val contentText = if (isRunning) {
            "In progress"
        } else {
            "Paused · ${formatDuration(state.remainingMs)} left"
        }

        val toggleAction = if (isRunning) TimerService.ACTION_PAUSE else TimerService.ACTION_START_OR_RESUME
        val toggleLabel = if (isRunning) "Pause" else "Resume"

        val builder = NotificationCompat.Builder(context, CHANNEL_TIMER_ONGOING)
            .setSmallIcon(R.drawable.ic_notification_kiln)
            .setContentTitle(title)
            .setContentText(contentText)
            .setOngoing(isRunning)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setCategory(NotificationCompat.CATEGORY_STOPWATCH)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(createLaunchActivityIntent())
            .addAction(0, toggleLabel, createServiceActionIntent(toggleAction, REQUEST_TOGGLE))
            .addAction(0, "Reset", createServiceActionIntent(TimerService.ACTION_RESET, REQUEST_RESET))

        if (isRunning && state.targetEndEpochMs > 0L) {
            builder
                .setUsesChronometer(true)
                .setChronometerCountDown(true)
                .setShowWhen(true)
                .setWhen(state.targetEndEpochMs)
        } else {
            builder
                .setUsesChronometer(false)
                .setShowWhen(false)
        }

        return builder.build()
    }

    fun showPhaseCompletedNotification(event: TimerEvent.PhaseCompleted) {
        if (!canPostNotifications()) return
        ensureChannelsCreated()

        val title = "${event.completedPhase.displayName} complete"
        val body = "${event.durationMinutes} min · ${event.category.name}. Next: ${event.nextPhase.displayName}."

        val notification = NotificationCompat.Builder(context, CHANNEL_TIMER_ALERTS)
            .setSmallIcon(R.drawable.ic_notification_kiln)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(createLaunchActivityIntent())
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_COMPLETED, notification)
    }

    fun showDailyReminderNotification(todayMinutes: Int, dailyGoalMinutes: Int) {
        if (!canPostNotifications()) return
        ensureChannelsCreated()

        val remaining = (dailyGoalMinutes - todayMinutes).coerceAtLeast(0)
        val title = "Kilnwork"
        val body = if (todayMinutes == 0) {
            "$dailyGoalMinutes min daily goal remaining."
        } else {
            "$todayMinutes / $dailyGoalMinutes min today · $remaining min left."
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_DAILY_REMINDER)
            .setSmallIcon(R.drawable.ic_notification_kiln)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(createLaunchActivityIntent())
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_REMINDER, notification)
    }

    fun updateOngoingNotification(state: TimerState) {
        if (!canPostNotifications()) return
        NotificationManagerCompat.from(context).notify(
            NOTIFICATION_ID_ONGOING,
            buildOngoingNotification(state),
        )
    }

    private fun canPostNotifications(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun createLaunchActivityIntent(): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            REQUEST_LAUNCH,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun createServiceActionIntent(action: String, requestCode: Int): PendingIntent {
        val intent = Intent(context, TimerService::class.java).apply {
            this.action = action
        }
        return PendingIntent.getService(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun formatDuration(durationMs: Long): String {
        val totalSeconds = (durationMs / 1000L).coerceAtLeast(0L)
        val minutes = totalSeconds / 60L
        val seconds = totalSeconds % 60L
        return String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }

    companion object {
        const val CHANNEL_TIMER_ONGOING = "kilnwork_timer_ongoing"
        const val CHANNEL_TIMER_ALERTS = "kilnwork_timer_alerts"
        const val CHANNEL_DAILY_REMINDER = "kilnwork_daily_reminder_v2"
        private const val LEGACY_CHANNEL_DAILY_REMINDER = "kilnwork_daily_reminder"

        const val NOTIFICATION_ID_ONGOING = 1001
        const val NOTIFICATION_ID_COMPLETED = 1002
        const val NOTIFICATION_ID_REMINDER = 1003

        private const val REQUEST_LAUNCH = 2001
        private const val REQUEST_TOGGLE = 2002
        private const val REQUEST_RESET = 2003
    }
}
