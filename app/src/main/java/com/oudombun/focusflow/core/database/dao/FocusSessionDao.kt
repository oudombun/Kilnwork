/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.focusflow.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.oudombun.focusflow.core.database.entity.DailyFocusSummaryTuple
import com.oudombun.focusflow.core.database.entity.FocusSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FocusSessionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: FocusSessionEntity): Long

    @Query(
        """
        SELECT * FROM focus_sessions
        ORDER BY completed_at_epoch_ms DESC
        LIMIT :limit
        """
    )
    fun observeRecentSessions(limit: Int = 20): Flow<List<FocusSessionEntity>>

    @Query(
        """
        SELECT local_date_epoch_day,
               COALESCE(SUM(duration_minutes), 0) AS total_focus_minutes,
               COUNT(*) AS session_count
        FROM focus_sessions
        WHERE phase = 'FOCUS' AND local_date_epoch_day >= :fromEpochDay
        GROUP BY local_date_epoch_day
        ORDER BY local_date_epoch_day ASC
        """
    )
    fun observeDailyFocusSummariesSince(fromEpochDay: Long): Flow<List<DailyFocusSummaryTuple>>

    @Query(
        """
        SELECT COALESCE(SUM(duration_minutes), 0)
        FROM focus_sessions
        WHERE phase = 'FOCUS' AND local_date_epoch_day = :epochDay
        """
    )
    fun observeFocusMinutesForDay(epochDay: Long): Flow<Int>

    @Query(
        """
        SELECT COALESCE(SUM(duration_minutes), 0)
        FROM focus_sessions
        WHERE phase = 'FOCUS'
        """
    )
    fun observeAllTimeFocusMinutes(): Flow<Int>

    @Query(
        """
        SELECT DISTINCT local_date_epoch_day
        FROM focus_sessions
        WHERE phase = 'FOCUS'
        ORDER BY local_date_epoch_day DESC
        """
    )
    fun observeDistinctFocusDaysDesc(): Flow<List<Long>>

    @Query("DELETE FROM focus_sessions")
    suspend fun clearAllSessions()
}
