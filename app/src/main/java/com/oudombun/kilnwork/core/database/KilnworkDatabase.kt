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
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.oudombun.kilnwork.core.database.dao.FocusCategoryDao
import com.oudombun.kilnwork.core.database.dao.FocusSessionDao
import com.oudombun.kilnwork.core.database.entity.FocusCategoryEntity
import com.oudombun.kilnwork.core.database.entity.FocusSessionEntity
import com.oudombun.kilnwork.core.model.FocusPhase

class FocusRoomConverters {
    @TypeConverter
    fun fromPhase(phase: FocusPhase): String = phase.name

    @TypeConverter
    fun toPhase(value: String): FocusPhase =
        FocusPhase.entries.firstOrNull { it.name == value } ?: FocusPhase.FOCUS
}

@Database(
    entities = [
        FocusSessionEntity::class,
        FocusCategoryEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
@TypeConverters(FocusRoomConverters::class)
abstract class KilnworkDatabase : RoomDatabase() {
    abstract fun focusSessionDao(): FocusSessionDao
    abstract fun focusCategoryDao(): FocusCategoryDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `focus_categories` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `color_hex` INTEGER NOT NULL,
                        `sort_order` INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                seedDefaultCategories(db)

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `focus_sessions_new` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `category_name` TEXT NOT NULL,
                        `category_color_hex` INTEGER NOT NULL,
                        `phase` TEXT NOT NULL,
                        `duration_minutes` INTEGER NOT NULL,
                        `completed_at_epoch_ms` INTEGER NOT NULL,
                        `local_date_epoch_day` INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    """
                    INSERT INTO `focus_sessions_new` (
                        `id`, `category_name`, `category_color_hex`, `phase`,
                        `duration_minutes`, `completed_at_epoch_ms`, `local_date_epoch_day`
                    )
                    SELECT
                        `id`,
                        CASE `tag`
                            WHEN 'CODING' THEN 'Coding'
                            WHEN 'READING' THEN 'Reading'
                            WHEN 'DESIGN' THEN 'Design'
                            WHEN 'STUDY' THEN 'Study'
                            ELSE 'Deep Work'
                        END,
                        CASE `tag`
                            WHEN 'CODING' THEN 4284524026
                            WHEN 'READING' THEN 4294688548
                            WHEN 'DESIGN' THEN 4294210230
                            WHEN 'STUDY' THEN 4289170426
                            ELSE 4281652121
                        END,
                        `phase`,
                        `duration_minutes`,
                        `completed_at_epoch_ms`,
                        `local_date_epoch_day`
                    FROM `focus_sessions`
                    """.trimIndent(),
                )
                db.execSQL("DROP TABLE `focus_sessions`")
                db.execSQL("ALTER TABLE `focus_sessions_new` RENAME TO `focus_sessions`")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_focus_sessions_local_date_epoch_day` ON `focus_sessions` (`local_date_epoch_day`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_focus_sessions_phase_local_date_epoch_day` ON `focus_sessions` (`phase`, `local_date_epoch_day`)")
            }
        }

        fun seedDefaultCategories(db: SupportSQLiteDatabase) {
            db.execSQL("INSERT OR IGNORE INTO `focus_categories` (`id`, `name`, `color_hex`, `sort_order`) VALUES (1, 'Deep Work', 4281652121, 0)")
            db.execSQL("INSERT OR IGNORE INTO `focus_categories` (`id`, `name`, `color_hex`, `sort_order`) VALUES (2, 'Coding', 4284524026, 1)")
            db.execSQL("INSERT OR IGNORE INTO `focus_categories` (`id`, `name`, `color_hex`, `sort_order`) VALUES (3, 'Reading', 4294688548, 2)")
            db.execSQL("INSERT OR IGNORE INTO `focus_categories` (`id`, `name`, `color_hex`, `sort_order`) VALUES (4, 'Design', 4294210230, 3)")
            db.execSQL("INSERT OR IGNORE INTO `focus_categories` (`id`, `name`, `color_hex`, `sort_order`) VALUES (5, 'Study', 4289170426, 4)")
        }
    }
}
