/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.focusflow.core.datastore

import androidx.datastore.core.DataStore
import com.oudombun.focusflow.core.model.ActiveTimerSnapshot
import com.oudombun.focusflow.core.model.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SecurePreferencesDataSource @Inject constructor(
    private val dataStore: DataStore<FocusPreferencesPayload>,
) {
    val settings: Flow<UserSettings> = dataStore.data
        .map { it.settings }
        .distinctUntilChanged()

    val activeTimer: Flow<ActiveTimerSnapshot> = dataStore.data
        .map { it.activeTimer }
        .distinctUntilChanged()

    suspend fun updateSettings(transform: (UserSettings) -> UserSettings) {
        dataStore.updateData { current ->
            current.copy(settings = transform(current.settings))
        }
    }

    suspend fun updateActiveTimer(transform: (ActiveTimerSnapshot) -> ActiveTimerSnapshot) {
        dataStore.updateData { current ->
            current.copy(activeTimer = transform(current.activeTimer))
        }
    }
}
