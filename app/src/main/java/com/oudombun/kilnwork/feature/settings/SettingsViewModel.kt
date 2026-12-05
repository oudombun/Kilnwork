/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.kilnwork.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oudombun.kilnwork.core.data.repository.FocusSessionRepository
import com.oudombun.kilnwork.core.data.repository.UserSettingsRepository
import com.oudombun.kilnwork.core.model.UserSettings
import com.oudombun.kilnwork.worker.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userSettingsRepository: UserSettingsRepository,
    private val focusSessionRepository: FocusSessionRepository,
    private val reminderScheduler: ReminderScheduler,
) : ViewModel() {

    private val showTimePicker = MutableStateFlow(false)
    private val showClearDialog = MutableStateFlow(false)

    val uiState: StateFlow<SettingsUiState> = combine(
        userSettingsRepository.settings,
        showTimePicker,
        showClearDialog,
    ) { settings, showPicker, showClear ->
        SettingsUiState(
            settings = settings,
            showTimePickerDialog = showPicker,
            showClearHistoryDialog = showClear,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = SettingsUiState(),
    )

    fun onAction(action: SettingsAction) {
        when (action) {
            is SettingsAction.UpdateFocusDuration -> update {
                it.copy(focusDurationMinutes = action.minutes.coerceIn(5, 90))
            }

            is SettingsAction.UpdateShortBreak -> update {
                it.copy(shortBreakMinutes = action.minutes.coerceIn(1, 30))
            }

            is SettingsAction.UpdateLongBreak -> update {
                it.copy(longBreakMinutes = action.minutes.coerceIn(5, 45))
            }

            is SettingsAction.UpdateDailyGoal -> update {
                it.copy(dailyGoalMinutes = action.minutes.coerceIn(30, 360))
            }

            is SettingsAction.UpdateThemeMode -> update {
                it.copy(themeMode = action.mode)
            }

            is SettingsAction.ToggleDailyReminder -> {
                val current = uiState.value.settings
                update { it.copy(dailyReminderEnabled = action.enabled) }
                if (action.enabled) {
                    reminderScheduler.scheduleDailyReminder(current.reminderHour, current.reminderMinute)
                } else {
                    reminderScheduler.cancelDailyReminder()
                }
            }

            SettingsAction.OpenTimePicker -> {
                showTimePicker.value = true
            }

            SettingsAction.DismissTimePicker -> {
                showTimePicker.value = false
            }

            is SettingsAction.UpdateReminderTime -> {
                val hour = action.hour.coerceIn(0, 23)
                val minute = action.minute.coerceIn(0, 59)
                showTimePicker.value = false
                update { it.copy(reminderHour = hour, reminderMinute = minute) }
                if (uiState.value.settings.dailyReminderEnabled) {
                    reminderScheduler.scheduleDailyReminder(hour, minute)
                }
            }

            is SettingsAction.ToggleSoundAndHaptics -> update {
                it.copy(soundAndHapticsEnabled = action.enabled)
            }

            SettingsAction.RequestClearHistory -> {
                showClearDialog.value = true
            }

            SettingsAction.DismissClearHistory -> {
                showClearDialog.value = false
            }

            SettingsAction.ConfirmClearHistory -> {
                showClearDialog.value = false
                viewModelScope.launch {
                    focusSessionRepository.clearHistory()
                }
            }
        }
    }

    private fun update(transform: (UserSettings) -> UserSettings) {
        viewModelScope.launch {
            userSettingsRepository.updateSettings(transform)
        }
    }
}
