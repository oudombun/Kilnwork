/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.focusflow.core.data.repository

import com.oudombun.focusflow.core.datastore.SecurePreferencesDataSource
import com.oudombun.focusflow.core.model.ActiveTimerSnapshot
import com.oudombun.focusflow.core.model.UserSettings
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

interface UserSettingsRepository {
    val settings: Flow<UserSettings>
    val activeTimer: Flow<ActiveTimerSnapshot>
    suspend fun updateSettings(transform: (UserSettings) -> UserSettings)
    suspend fun updateActiveTimer(transform: (ActiveTimerSnapshot) -> ActiveTimerSnapshot)
}

@Singleton
class OfflineFirstUserSettingsRepository @Inject constructor(
    private val securePreferences: SecurePreferencesDataSource,
) : UserSettingsRepository {

    override val settings: Flow<UserSettings> = securePreferences.settings

    override val activeTimer: Flow<ActiveTimerSnapshot> = securePreferences.activeTimer

    override suspend fun updateSettings(transform: (UserSettings) -> UserSettings) {
        securePreferences.updateSettings(transform)
    }

    override suspend fun updateActiveTimer(transform: (ActiveTimerSnapshot) -> ActiveTimerSnapshot) {
        securePreferences.updateActiveTimer(transform)
    }
}
