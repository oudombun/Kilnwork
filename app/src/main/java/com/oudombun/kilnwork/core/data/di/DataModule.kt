/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.kilnwork.core.data.di

import com.oudombun.kilnwork.core.data.repository.FocusCategoryRepository
import com.oudombun.kilnwork.core.data.repository.FocusSessionRepository
import com.oudombun.kilnwork.core.data.repository.OfflineFirstFocusCategoryRepository
import com.oudombun.kilnwork.core.data.repository.OfflineFirstFocusSessionRepository
import com.oudombun.kilnwork.core.data.repository.OfflineFirstUserSettingsRepository
import com.oudombun.kilnwork.core.data.repository.UserSettingsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindsUserSettingsRepository(
        impl: OfflineFirstUserSettingsRepository,
    ): UserSettingsRepository

    @Binds
    @Singleton
    abstract fun bindsFocusSessionRepository(
        impl: OfflineFirstFocusSessionRepository,
    ): FocusSessionRepository

    @Binds
    @Singleton
    abstract fun bindsFocusCategoryRepository(
        impl: OfflineFirstFocusCategoryRepository,
    ): FocusCategoryRepository
}
