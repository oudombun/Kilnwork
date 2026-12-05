/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.kilnwork.feature.timer.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.oudombun.kilnwork.core.designsystem.theme.KilnEmber
import com.oudombun.kilnwork.core.designsystem.theme.KilnSage
import com.oudombun.kilnwork.core.designsystem.theme.KilnSky
import com.oudombun.kilnwork.core.model.FocusPhase
import com.oudombun.kilnwork.core.model.TimerStatus
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun TimerRingCanvas(
    progress: Float,
    formattedTime: String,
    phase: FocusPhase,
    status: TimerStatus,
    completedCountInCycle: Int,
    sessionsBeforeLongBreak: Int,
    modifier: Modifier = Modifier,
) {
    val accentColor by animateColorAsState(
        targetValue = when (phase) {
            FocusPhase.FOCUS -> KilnEmber
            FocusPhase.SHORT_BREAK -> KilnSage
            FocusPhase.LONG_BREAK -> KilnSky
        },
        animationSpec = tween(durationMillis = 380),
        label = "accentColor",
    )

    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "ringProgress",
    )

    val isRunning = status == TimerStatus.RUNNING
    val pulseAlpha = if (isRunning) {
        val infiniteTransition = rememberInfiniteTransition(label = "emberGlow")
        val animatedAlpha by infiniteTransition.animateFloat(
            initialValue = 0.14f,
            targetValue = 0.34f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "pulseAlpha",
        )
        animatedAlpha
    } else {
        0.05f
    }

    val trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
    val minorTickColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.42f)
    val surfaceColor = MaterialTheme.colorScheme.surface
    val glowAlpha = pulseAlpha

    Box(
        modifier = modifier.size(292.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerRadius = size.minDimension / 2f
            val strokeWidth = 14.dp.toPx()
            val ringRadius = outerRadius - 22.dp.toPx()

            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to accentColor.copy(alpha = glowAlpha),
                    0.72f to accentColor.copy(alpha = glowAlpha * 0.45f),
                    1.0f to Color.Transparent,
                    center = center,
                    radius = outerRadius,
                ),
                radius = outerRadius,
                center = center,
            )

            val tickCount = 60
            for (i in 0 until tickCount) {
                val angleRad = (i * 6.0 - 90.0) * (PI / 180.0)
                val isMajor = i % 5 == 0
                val tickInner = outerRadius - if (isMajor) 10.dp.toPx() else 6.dp.toPx()
                val tickOuter = outerRadius - 2.dp.toPx()
                drawLine(
                    color = if (isMajor) accentColor.copy(alpha = 0.72f) else minorTickColor,
                    start = Offset(
                        x = center.x + (tickInner * cos(angleRad)).toFloat(),
                        y = center.y + (tickInner * sin(angleRad)).toFloat(),
                    ),
                    end = Offset(
                        x = center.x + (tickOuter * cos(angleRad)).toFloat(),
                        y = center.y + (tickOuter * sin(angleRad)).toFloat(),
                    ),
                    strokeWidth = if (isMajor) 2.2.dp.toPx() else 1.2.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }

            drawCircle(
                color = surfaceColor,
                radius = ringRadius - strokeWidth / 2f,
                center = center,
            )

            val arcTopLeft = Offset(center.x - ringRadius, center.y - ringRadius)
            val arcSize = Size(ringRadius * 2f, ringRadius * 2f)

            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )

            val sweepAngle = animatedProgress * 360f
            if (sweepAngle > 0.5f) {
                if (isRunning) {
                    drawArc(
                        color = accentColor.copy(alpha = pulseAlpha * 0.65f),
                        startAngle = -90f,
                        sweepAngle = sweepAngle,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth + 8.dp.toPx(), cap = StrokeCap.Round),
                    )
                }

                drawArc(
                    brush = Brush.sweepGradient(
                        0.0f to accentColor.copy(alpha = 0.75f),
                        0.5f to accentColor,
                        1.0f to accentColor,
                        center = center,
                    ),
                    startAngle = -90f,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                )

                val tipAngleRad = (-90f + sweepAngle) * (PI / 180.0)
                val tipOffset = Offset(
                    x = center.x + (ringRadius * cos(tipAngleRad)).toFloat(),
                    y = center.y + (ringRadius * sin(tipAngleRad)).toFloat(),
                )
                drawCircle(
                    color = Color.White,
                    radius = 4.dp.toPx(),
                    center = tipOffset,
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = when (status) {
                    TimerStatus.PAUSED -> "PAUSED"
                    TimerStatus.RUNNING,
                    TimerStatus.IDLE,
                    -> phase.displayName.uppercase()
                },
                style = MaterialTheme.typography.labelMedium,
                color = accentColor,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = formattedTime,
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(16.dp))
            CycleProgressDots(
                completed = completedCountInCycle,
                total = sessionsBeforeLongBreak.coerceIn(1, 8),
                activeColor = accentColor,
            )
        }
    }
}

@Composable
private fun CycleProgressDots(
    completed: Int,
    total: Int,
    activeColor: Color,
) {
    val unfilledBorder = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
    val unfilledFill = MaterialTheme.colorScheme.surfaceVariant
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (i in 0 until total) {
            val isFilled = i < completed
            Canvas(modifier = Modifier.size(10.dp)) {
                if (isFilled) {
                    drawCircle(color = activeColor)
                } else {
                    drawCircle(color = unfilledFill)
                    drawCircle(
                        color = unfilledBorder,
                        style = Stroke(width = 1.5.dp.toPx()),
                    )
                }
            }
        }
    }
}
