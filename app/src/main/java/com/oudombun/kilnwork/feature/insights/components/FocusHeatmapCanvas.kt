/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.kilnwork.feature.insights.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.oudombun.kilnwork.core.designsystem.theme.KilnEmber
import com.oudombun.kilnwork.feature.insights.HeatmapCell
import com.oudombun.kilnwork.feature.insights.MonthHeader
import com.oudombun.kilnwork.feature.insights.WeeklyBar

@Composable
fun FocusHeatmapCanvas(
    cells: List<HeatmapCell>,
    months: List<MonthHeader>,
    modifier: Modifier = Modifier,
) {
    val emptyColor = MaterialTheme.colorScheme.surfaceVariant
    val futureColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
    val levelColors = listOf(
        emptyColor,
        KilnEmber.copy(alpha = 0.28f),
        KilnEmber.copy(alpha = 0.52f),
        KilnEmber.copy(alpha = 0.78f),
        KilnEmber,
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            months.forEach { month ->
                Text(
                    text = month.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier
                    .width(20.dp)
                    .height(132.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "M",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "W",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "F",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            Spacer(modifier = Modifier.width(4.dp))

            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(132.dp),
            ) {
                val columns = 12
                val rows = 7
                val gap = 4.dp.toPx()
                val cellSize = ((size.width - gap * (columns - 1)) / columns)
                    .coerceAtMost((size.height - gap * (rows - 1)) / rows)
                val totalGridWidth = cellSize * columns + gap * (columns - 1)
                val totalGridHeight = cellSize * rows + gap * (rows - 1)
                val startX = (size.width - totalGridWidth) / 2f
                val startY = (size.height - totalGridHeight) / 2f
                val corner = CornerRadius(4.dp.toPx(), 4.dp.toPx())

                for (col in 0 until columns) {
                    for (row in 0 until rows) {
                        val idx = col * rows + row
                        val cell = cells.getOrNull(idx)
                        val color = when {
                            cell == null -> emptyColor
                            cell.isFuture -> futureColor
                            else -> levelColors[cell.level.coerceIn(0, 4)]
                        }
                        val x = startX + col * (cellSize + gap)
                        val y = startY + row * (cellSize + gap)
                        drawRoundRect(
                            color = color,
                            topLeft = Offset(x, y),
                            size = Size(cellSize, cellSize),
                            cornerRadius = corner,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Less",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.size(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                levelColors.forEach { color ->
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(color),
                    )
                }
            }
            Spacer(modifier = Modifier.size(6.dp))
            Text(
                text = "More",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun WeeklyFocusBarChart(
    bars: List<WeeklyBar>,
    dailyGoalMinutes: Int,
    modifier: Modifier = Modifier,
) {
    val defaultIndex = bars.indexOfFirst { it.isToday }.coerceAtLeast(0)
    var selectedIndex by remember(bars.size) { mutableIntStateOf(defaultIndex) }
    val selectedBar = bars.getOrNull(selectedIndex)

    val safeGoal = dailyGoalMinutes.coerceAtLeast(30)
    val maxMinutes = maxOf(bars.maxOfOrNull { it.minutes } ?: 0, safeGoal)
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val inactiveBarColor = KilnEmber.copy(alpha = 0.45f)
    val goalLineColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = selectedBar?.let { "${it.minutes} min" } ?: "0 min",
                style = MaterialTheme.typography.labelLarge,
                color = KilnEmber,
            )
            Text(
                text = "Goal ${safeGoal}m",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(116.dp)
                .pointerInput(bars) {
                    detectTapGestures { offset ->
                        if (bars.isNotEmpty()) {
                            val slotWidth = size.width.toFloat() / bars.size
                            selectedIndex = (offset.x / slotWidth)
                                .toInt()
                                .coerceIn(0, bars.lastIndex)
                        }
                    }
                },
        ) {
            val count = bars.size.coerceAtLeast(1)
            val slotWidth = size.width / count
            val barWidth = (slotWidth * 0.46f).coerceAtMost(24.dp.toPx())
            val corner = CornerRadius(6.dp.toPx(), 6.dp.toPx())

            bars.forEachIndexed { index, item ->
                val centerX = slotWidth * index + slotWidth / 2f
                val left = centerX - barWidth / 2f
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(left, 0f),
                    size = Size(barWidth, size.height),
                    cornerRadius = corner,
                )

                val ratio = (item.minutes.toFloat() / maxMinutes.toFloat()).coerceIn(0f, 1f)
                val barHeight = (size.height * ratio).coerceAtLeast(if (item.minutes > 0) 8.dp.toPx() else 0f)
                if (barHeight > 0f) {
                    drawRoundRect(
                        color = if (index == selectedIndex) KilnEmber else inactiveBarColor,
                        topLeft = Offset(left, size.height - barHeight),
                        size = Size(barWidth, barHeight),
                        cornerRadius = corner,
                    )
                }
            }

            val goalRatio = (safeGoal.toFloat() / maxMinutes.toFloat()).coerceIn(0f, 1f)
            val goalY = (size.height * (1f - goalRatio)).coerceIn(2.dp.toPx(), size.height - 2.dp.toPx())
            drawLine(
                color = goalLineColor,
                start = Offset(0f, goalY),
                end = Offset(size.width, goalY),
                strokeWidth = 1.2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
        ) {
            bars.forEachIndexed { index, bar ->
                Text(
                    text = bar.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (index == selectedIndex) KilnEmber else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
