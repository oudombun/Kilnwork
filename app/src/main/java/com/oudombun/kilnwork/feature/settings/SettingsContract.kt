/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.kilnwork.feature.settings

import androidx.compose.runtime.Immutable
import com.oudombun.kilnwork.core.model.ThemeMode
import com.oudombun.kilnwork.core.model.UserSettings

@Immutable
data class SettingsUiState(
    val settings: UserSettings = UserSettings(),
    val showTimePickerDialog: Boolean = false,
    val showClearHistoryDialog: Boolean = false,
)

sealed interface SettingsAction {
    data class UpdateFocusDuration(val minutes: Int) : SettingsAction
    data class UpdateShortBreak(val minutes: Int) : SettingsAction
    data class UpdateLongBreak(val minutes: Int) : SettingsAction
    data class UpdateDailyGoal(val minutes: Int) : SettingsAction
    data class UpdateThemeMode(val mode: ThemeMode) : SettingsAction
    data class ToggleDailyReminder(val enabled: Boolean) : SettingsAction
    data object OpenTimePicker : SettingsAction
    data object DismissTimePicker : SettingsAction
    data class UpdateReminderTime(val hour: Int, val minute: Int) : SettingsAction
    data class ToggleSoundAndHaptics(val enabled: Boolean) : SettingsAction
    data object RequestClearHistory : SettingsAction
    data object DismissClearHistory : SettingsAction
    data object ConfirmClearHistory : SettingsAction
}
