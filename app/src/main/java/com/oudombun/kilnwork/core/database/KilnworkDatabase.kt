/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.kilnwork.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.oudombun.kilnwork.core.database.dao.FocusSessionDao
import com.oudombun.kilnwork.core.database.entity.FocusSessionEntity
import com.oudombun.kilnwork.core.model.FocusPhase
import com.oudombun.kilnwork.core.model.FocusTag

class FocusRoomConverters {
    @TypeConverter
    fun fromPhase(phase: FocusPhase): String = phase.name

    @TypeConverter
    fun toPhase(value: String): FocusPhase =
        FocusPhase.entries.firstOrNull { it.name == value } ?: FocusPhase.FOCUS

    @TypeConverter
    fun fromTag(tag: FocusTag): String = tag.name

    @TypeConverter
    fun toTag(value: String): FocusTag =
        FocusTag.entries.firstOrNull { it.name == value } ?: FocusTag.DEEP_WORK
}

@Database(
    entities = [FocusSessionEntity::class],
    version = 1,
    exportSchema = true,
)
@TypeConverters(FocusRoomConverters::class)
abstract class KilnworkDatabase : RoomDatabase() {
    abstract fun focusSessionDao(): FocusSessionDao
}
