/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.focusflow.core.data.repository

import com.oudombun.focusflow.core.common.TimeProvider
import com.oudombun.focusflow.core.database.dao.FocusSessionDao
import com.oudombun.focusflow.core.database.entity.asEntity
import com.oudombun.focusflow.core.database.entity.asExternalModel
import com.oudombun.focusflow.core.model.DailyFocusSummary
import com.oudombun.focusflow.core.model.FocusSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

interface FocusSessionRepository {
    suspend fun recordCompletedSession(session: FocusSession): Long
    fun observeRecentSessions(limit: Int = 20): Flow<List<FocusSession>>
    fun observeDailySummariesSince(fromEpochDay: Long): Flow<List<DailyFocusSummary>>
    fun observeTodayFocusMinutes(): Flow<Int>
    fun observeAllTimeFocusMinutes(): Flow<Int>
    fun observeCurrentStreakDays(): Flow<Int>
    suspend fun clearHistory()
}

@Singleton
class OfflineFirstFocusSessionRepository @Inject constructor(
    private val sessionDao: FocusSessionDao,
    private val timeProvider: TimeProvider,
) : FocusSessionRepository {

    override suspend fun recordCompletedSession(session: FocusSession): Long {
        return sessionDao.insertSession(session.asEntity())
    }

    override fun observeRecentSessions(limit: Int): Flow<List<FocusSession>> {
        return sessionDao.observeRecentSessions(limit).map { entities ->
            entities.map { it.asExternalModel() }
        }
    }

    override fun observeDailySummariesSince(fromEpochDay: Long): Flow<List<DailyFocusSummary>> {
        return sessionDao.observeDailyFocusSummariesSince(fromEpochDay).map { tuples ->
            tuples.map {
                DailyFocusSummary(
                    localDateEpochDay = it.localDateEpochDay,
                    totalFocusMinutes = it.totalFocusMinutes,
                    sessionCount = it.sessionCount,
                )
            }
        }
    }

    override fun observeTodayFocusMinutes(): Flow<Int> {
        val todayEpochDay = timeProvider.currentLocalDate().toEpochDay()
        return sessionDao.observeFocusMinutesForDay(todayEpochDay)
    }

    override fun observeAllTimeFocusMinutes(): Flow<Int> {
        return sessionDao.observeAllTimeFocusMinutes()
    }

    override fun observeCurrentStreakDays(): Flow<Int> {
        return sessionDao.observeDistinctFocusDaysDesc().map { daysDesc ->
            calculateStreak(daysDesc, timeProvider.currentLocalDate().toEpochDay())
        }
    }

    override suspend fun clearHistory() {
        sessionDao.clearAllSessions()
    }

    companion object {
        internal fun calculateStreak(daysDesc: List<Long>, todayEpochDay: Long): Int {
            if (daysDesc.isEmpty()) return 0
            val mostRecent = daysDesc.first()
            if (todayEpochDay - mostRecent > 1L) return 0

            var streak = 1
            var expectedPrev = mostRecent - 1L
            for (i in 1 until daysDesc.size) {
                if (daysDesc[i] == expectedPrev) {
                    streak++
                    expectedPrev--
                } else {
                    break
                }
            }
            return streak
        }
    }
}
