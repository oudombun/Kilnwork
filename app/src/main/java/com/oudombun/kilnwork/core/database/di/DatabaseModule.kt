/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.kilnwork.core.database.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.oudombun.kilnwork.core.database.KilnworkDatabase
import com.oudombun.kilnwork.core.database.dao.FocusCategoryDao
import com.oudombun.kilnwork.core.database.dao.FocusSessionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    private const val DATABASE_NAME = "kilnwork.db"

    @Provides
    @Singleton
    fun providesKilnworkDatabase(
        @ApplicationContext context: Context,
    ): KilnworkDatabase = Room.databaseBuilder(
        context,
        KilnworkDatabase::class.java,
        DATABASE_NAME,
    )
        .addMigrations(KilnworkDatabase.MIGRATION_1_2)
        .addCallback(
            object : RoomDatabase.Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    KilnworkDatabase.seedDefaultCategories(db)
                }
            },
        )
        .build()

    @Provides
    fun providesFocusSessionDao(
        database: KilnworkDatabase,
    ): FocusSessionDao = database.focusSessionDao()

    @Provides
    fun providesFocusCategoryDao(
        database: KilnworkDatabase,
    ): FocusCategoryDao = database.focusCategoryDao()
}
