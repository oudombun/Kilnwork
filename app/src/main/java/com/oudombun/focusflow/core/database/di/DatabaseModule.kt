/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.focusflow.core.database.di

import android.content.Context
import androidx.room.Room
import com.oudombun.focusflow.core.database.FocusFlowDatabase
import com.oudombun.focusflow.core.database.dao.FocusSessionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    private const val DATABASE_NAME = "focusflow.db"

    @Provides
    @Singleton
    fun providesFocusFlowDatabase(
        @ApplicationContext context: Context,
    ): FocusFlowDatabase = Room.databaseBuilder(
        context,
        FocusFlowDatabase::class.java,
        DATABASE_NAME,
    ).build()

    @Provides
    fun providesFocusSessionDao(
        database: FocusFlowDatabase,
    ): FocusSessionDao = database.focusSessionDao()
}
