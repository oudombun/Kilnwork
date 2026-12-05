/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.kilnwork.feature.insights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oudombun.kilnwork.core.common.TimeProvider
import com.oudombun.kilnwork.core.data.repository.FocusSessionRepository
import com.oudombun.kilnwork.core.data.repository.UserSettingsRepository
import com.oudombun.kilnwork.core.model.DailyFocusSummary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class InsightsViewModel @Inject constructor(
    focusSessionRepository: FocusSessionRepository,
    userSettingsRepository: UserSettingsRepository,
    private val timeProvider: TimeProvider,
) : ViewModel() {

    private val today: LocalDate = timeProvider.currentLocalDate()
    private val currentWeekMonday: LocalDate = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    private val heatmapStartMonday: LocalDate = currentWeekMonday.minusWeeks((HEATMAP_WEEKS - 1).toLong())

    private val metricsFlow = combine(
        focusSessionRepository.observeTodayFocusMinutes(),
        focusSessionRepository.observeCurrentStreakDays(),
        focusSessionRepository.observeAllTimeFocusMinutes(),
        userSettingsRepository.settings,
    ) { todayMinutes, streakDays, allTimeMinutes, settings ->
        MetricsBundle(
            todayMinutes = todayMinutes,
            streakDays = streakDays,
            allTimeMinutes = allTimeMinutes,
            dailyGoalMinutes = settings.dailyGoalMinutes,
        )
    }

    val uiState: StateFlow<InsightsUiState> = combine(
        metricsFlow,
        focusSessionRepository.observeDailySummariesSince(heatmapStartMonday.toEpochDay()),
        focusSessionRepository.observeRecentSessions(limit = 10),
    ) { metrics, summaries, recent ->
        val summaryMap = summaries.associateBy(DailyFocusSummary::localDateEpochDay)
        val currentDay = timeProvider.currentLocalDate()
        val weekMonday = currentDay.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val startMonday = weekMonday.minusWeeks((HEATMAP_WEEKS - 1).toLong())

        InsightsUiState(
            todayMinutes = metrics.todayMinutes,
            currentStreakDays = metrics.streakDays,
            allTimeMinutes = metrics.allTimeMinutes,
            dailyGoalMinutes = metrics.dailyGoalMinutes,
            heatmapCells = buildHeatmapCells(startMonday, currentDay, summaryMap),
            heatmapMonths = buildMonthHeaders(startMonday),
            weeklyBars = buildWeeklyBars(currentDay, summaryMap),
            recentSessions = recent,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = InsightsUiState(),
    )

    private fun buildHeatmapCells(
        startMonday: LocalDate,
        currentDay: LocalDate,
        summaryMap: Map<Long, DailyFocusSummary>,
    ): List<HeatmapCell> {
        val totalDays = HEATMAP_WEEKS * 7
        return List(totalDays) { offset ->
            val day = startMonday.plusDays(offset.toLong())
            val epochDay = day.toEpochDay()
            val isFuture = day.isAfter(currentDay)
            val minutes = if (isFuture) 0 else summaryMap[epochDay]?.totalFocusMinutes ?: 0
            HeatmapCell(
                epochDay = epochDay,
                minutes = minutes,
                level = intensityLevelFor(minutes),
                isFuture = isFuture,
            )
        }
    }

    private fun buildMonthHeaders(startMonday: LocalDate): List<MonthHeader> {
        val headers = mutableListOf<MonthHeader>()
        var lastMonth = -1
        for (col in 0 until HEATMAP_WEEKS) {
            val weekStart = startMonday.plusWeeks(col.toLong())
            val monthValue = weekStart.monthValue
            if (monthValue != lastMonth) {
                headers += MonthHeader(
                    weekColumn = col,
                    label = weekStart.month.getDisplayName(TextStyle.SHORT, Locale.US),
                )
                lastMonth = monthValue
            }
        }
        return headers
    }

    private fun buildWeeklyBars(
        currentDay: LocalDate,
        summaryMap: Map<Long, DailyFocusSummary>,
    ): List<WeeklyBar> {
        val start = currentDay.minusDays(6L)
        return List(7) { offset ->
            val day = start.plusDays(offset.toLong())
            val epochDay = day.toEpochDay()
            WeeklyBar(
                label = day.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.US),
                minutes = summaryMap[epochDay]?.totalFocusMinutes ?: 0,
                isToday = offset == 6,
            )
        }
    }

    private fun intensityLevelFor(minutes: Int): Int = when {
        minutes <= 0 -> 0
        minutes < 25 -> 1
        minutes < 60 -> 2
        minutes < 120 -> 3
        else -> 4
    }

    private data class MetricsBundle(
        val todayMinutes: Int,
        val streakDays: Int,
        val allTimeMinutes: Int,
        val dailyGoalMinutes: Int,
    )

    companion object {
        private const val HEATMAP_WEEKS = 12
    }
}
