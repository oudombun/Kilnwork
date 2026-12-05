/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.kilnwork.feature.insights

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.oudombun.kilnwork.core.designsystem.components.KilnCard
import com.oudombun.kilnwork.core.designsystem.components.KilnSectionLabel
import com.oudombun.kilnwork.core.designsystem.theme.KilnworkTheme
import com.oudombun.kilnwork.core.model.FocusPhase
import com.oudombun.kilnwork.core.model.FocusSession
import com.oudombun.kilnwork.feature.insights.components.FocusHeatmapCanvas
import com.oudombun.kilnwork.feature.insights.components.WeeklyFocusBarChart
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val SessionTimestampFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("MMM d · HH:mm", Locale.US)

@Composable
fun InsightsRoute(
    viewModel: InsightsViewModel = hiltViewModel(),
    listState: LazyListState = rememberLazyListState(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    InsightsScreen(
        uiState = uiState,
        listState = listState,
    )
}

@Composable
fun InsightsScreen(
    uiState: InsightsUiState,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
) {
    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Text(
                text = "Insights",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MetricTile(
                    label = "Today",
                    value = "${uiState.todayMinutes}m",
                    modifier = Modifier.weight(1f),
                )
                MetricTile(
                    label = "Streak",
                    value = "${uiState.currentStreakDays}d",
                    modifier = Modifier.weight(1f),
                )
                MetricTile(
                    label = "All time",
                    value = formatTotalHours(uiState.allTimeMinutes),
                    modifier = Modifier.weight(1f),
                )
            }
        }

        if (uiState.allTimeMinutes == 0) {
            item {
                Text(
                    text = "Finish your first session to light this up.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 2.dp),
                )
            }
        }

        item {
            KilnCard(modifier = Modifier.fillMaxWidth()) {
                KilnSectionLabel(text = "12-Week Activity")
                Spacer(modifier = Modifier.height(14.dp))
                FocusHeatmapCanvas(
                    cells = uiState.heatmapCells,
                    months = uiState.heatmapMonths,
                )
            }
        }

        item {
            KilnCard(modifier = Modifier.fillMaxWidth()) {
                KilnSectionLabel(text = "Last 7 Days")
                Spacer(modifier = Modifier.height(14.dp))
                WeeklyFocusBarChart(
                    bars = uiState.weeklyBars,
                    dailyGoalMinutes = uiState.dailyGoalMinutes,
                )
            }
        }

        if (uiState.recentSessions.isNotEmpty()) {
            item {
                KilnSectionLabel(
                    text = "Recent Sessions",
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            items(uiState.recentSessions, key = { it.id }) { session ->
                SessionHistoryRow(session = session)
            }
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    KilnCard(
        modifier = modifier,
        contentPadding = 14.dp,
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun SessionHistoryRow(session: FocusSession) {
    val timestamp = Instant.ofEpochMilli(session.completedAtEpochMs)
        .atZone(ZoneId.systemDefault())
        .format(SessionTimestampFormatter)

    KilnCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = 14.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(Color(session.categoryColorHex)),
                )
                Column {
                    Text(
                        text = "${session.categoryName} · ${session.phase.displayName}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = timestamp,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Text(
                text = "${session.durationMinutes} min",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

private fun formatTotalHours(minutes: Int): String {
    return if (minutes < 60) {
        "${minutes}m"
    } else {
        String.format(Locale.US, "%.1fh", minutes / 60f)
    }
}

@Preview(showBackground = true)
@Composable
private fun InsightsScreenPreview() {
    KilnworkTheme {
        InsightsScreen(
            uiState = InsightsUiState(
                todayMinutes = 75,
                currentStreakDays = 6,
                allTimeMinutes = 540,
                dailyGoalMinutes = 120,
                heatmapCells = List(84) { HeatmapCell(it.toLong(), (it % 5) * 30, it % 5) },
                heatmapMonths = listOf(
                    MonthHeader(0, "Sep"),
                    MonthHeader(4, "Oct"),
                    MonthHeader(8, "Nov"),
                ),
                weeklyBars = listOf(
                    WeeklyBar("M", 50, false),
                    WeeklyBar("T", 75, false),
                    WeeklyBar("W", 25, false),
                    WeeklyBar("T", 100, false),
                    WeeklyBar("F", 60, false),
                    WeeklyBar("S", 40, false),
                    WeeklyBar("S", 75, true),
                ),
                recentSessions = listOf(
                    FocusSession(1L, "Coding", 0xFF60A5FA, FocusPhase.FOCUS, 25, 1_760_000_000_000L, 20_400L),
                ),
            ),
        )
    }
}
