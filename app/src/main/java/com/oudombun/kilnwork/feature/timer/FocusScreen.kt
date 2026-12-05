/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.kilnwork.feature.timer

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.oudombun.kilnwork.R
import com.oudombun.kilnwork.core.designsystem.theme.KilnEmber
import com.oudombun.kilnwork.core.designsystem.theme.KilnSage
import com.oudombun.kilnwork.core.designsystem.theme.KilnSky
import com.oudombun.kilnwork.core.designsystem.theme.KilnworkTheme
import com.oudombun.kilnwork.core.model.FocusCategory
import com.oudombun.kilnwork.core.model.FocusPhase
import com.oudombun.kilnwork.core.model.TimerStatus
import com.oudombun.kilnwork.feature.timer.components.TimerRingCanvas

@Composable
fun FocusRoute(
    onManageCategories: () -> Unit,
    viewModel: FocusViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) {
        viewModel.onAction(FocusAction.ToggleStartPause)
    }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is FocusEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.message)
                FocusEffect.TriggerCompletionHaptic -> {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                }
            }
        }
    }

    FocusScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onManageCategories = onManageCategories,
        onAction = { action ->
            if (action == FocusAction.ToggleStartPause &&
                uiState.timer.status != TimerStatus.RUNNING &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS,
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                viewModel.onAction(action)
            }
        },
    )
}

@Composable
fun FocusScreen(
    uiState: FocusUiState,
    snackbarHostState: SnackbarHostState,
    onManageCategories: () -> Unit,
    onAction: (FocusAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val accentColor by animateColorAsState(
        targetValue = when (uiState.timer.phase) {
            FocusPhase.FOCUS -> KilnEmber
            FocusPhase.SHORT_BREAK -> KilnSage
            FocusPhase.LONG_BREAK -> KilnSky
        },
        animationSpec = tween(350),
        label = "ctaAccent",
    )

    val ctaContentColor = if (uiState.timer.phase == FocusPhase.SHORT_BREAK) {
        Color(0xFF042F2E)
    } else {
        Color.White
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            TopHeaderRow(
                todayMinutes = uiState.todayFocusMinutes,
                dailyGoalMinutes = uiState.dailyGoalMinutes,
                streakDays = uiState.currentStreakDays,
            )

            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { uiState.dailyGoalProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape),
                color = accentColor,
                trackColor = MaterialTheme.colorScheme.outlineVariant,
                drawStopIndicator = {},
            )

            Spacer(modifier = Modifier.height(22.dp))
            PhaseSelectorRow(
                selectedPhase = uiState.timer.phase,
                accentColor = accentColor,
                onSelect = { onAction(FocusAction.SelectPhase(it)) },
            )

            Spacer(modifier = Modifier.weight(1f))

            TimerRingCanvas(
                progress = uiState.timer.progress,
                formattedTime = uiState.formattedRemaining,
                phase = uiState.timer.phase,
                status = uiState.timer.status,
                completedCountInCycle = uiState.timer.completedFocusCountInCycle,
                sessionsBeforeLongBreak = uiState.timer.sessionsBeforeLongBreak,
            )

            Spacer(modifier = Modifier.weight(1f))

            CategorySelectorRow(
                categories = uiState.categories,
                selectedCategory = uiState.timer.category,
                onSelect = { onAction(FocusAction.SelectCategory(it)) },
                onManageCategories = onManageCategories,
            )

            Spacer(modifier = Modifier.height(24.dp))

            TimerControlsRow(
                phase = uiState.timer.phase,
                status = uiState.timer.status,
                accentColor = accentColor,
                ctaContentColor = ctaContentColor,
                onToggleStartPause = { onAction(FocusAction.ToggleStartPause) },
                onReset = { onAction(FocusAction.Reset) },
                onSkip = { onAction(FocusAction.SkipPhase) },
            )

            Spacer(modifier = Modifier.height(20.dp))
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp),
        )
    }
}

@Composable
private fun TopHeaderRow(
    todayMinutes: Int,
    dailyGoalMinutes: Int,
    streakDays: Int,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo),
                    contentDescription = "Kilnwork",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.height(26.dp),
                )
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = MaterialTheme.colorScheme.onBackground)) {
                            append("Kiln")
                        }
                        withStyle(SpanStyle(color = KilnEmber)) {
                            append("work")
                        }
                    },
                    style = MaterialTheme.typography.headlineMedium,
                )
            }
            Text(
                text = "$todayMinutes / $dailyGoalMinutes min today",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalFireDepartment,
                    contentDescription = "Streak",
                    tint = KilnEmber,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "${streakDays}d",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun PhaseSelectorRow(
    selectedPhase: FocusPhase,
    accentColor: Color,
    onSelect: (FocusPhase) -> Unit,
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            FocusPhase.entries.forEach { phase ->
                val isSelected = phase == selectedPhase
                val bgColor by animateColorAsState(
                    targetValue = if (isSelected) accentColor.copy(alpha = 0.22f) else Color.Transparent,
                    animationSpec = tween(220),
                    label = "phaseBg",
                )
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = tween(220),
                    label = "phaseText",
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(bgColor)
                        .clickable { onSelect(phase) }
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = when (phase) {
                            FocusPhase.FOCUS -> "Focus"
                            FocusPhase.SHORT_BREAK -> "Break"
                            FocusPhase.LONG_BREAK -> "Long break"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = textColor,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun CategorySelectorRow(
    categories: List<FocusCategory>,
    selectedCategory: FocusCategory,
    onSelect: (FocusCategory) -> Unit,
    onManageCategories: () -> Unit,
) {
    val listState = rememberLazyListState()

    LaunchedEffect(selectedCategory.id, categories) {
        val selectedIndex = categories.indexOfFirst { it.id == selectedCategory.id }
        if (selectedIndex >= 0) {
            val layoutInfo = listState.layoutInfo
            val viewportWidth = layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset
            val itemWidth = layoutInfo.visibleItemsInfo
                .firstOrNull { it.index == selectedIndex }
                ?.size
                ?: layoutInfo.visibleItemsInfo.firstOrNull()?.size
                ?: 0
            val centerOffset = if (viewportWidth > 0 && itemWidth > 0) {
                -((viewportWidth - itemWidth) / 2)
            } else {
                0
            }
            listState.animateScrollToItem(
                index = selectedIndex,
                scrollOffset = centerOffset,
            )
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        LazyRow(
            state = listState,
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items(categories, key = { it.id }) { category ->
                val isSelected = category.id == selectedCategory.id
                val chipColor = Color(category.colorHex)
                Surface(
                    onClick = { onSelect(category) },
                    shape = CircleShape,
                    color = if (isSelected) {
                        chipColor.copy(alpha = 0.28f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) chipColor else MaterialTheme.colorScheme.outline,
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(chipColor),
                        )
                        Text(
                            text = category.name,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.onBackground
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                }
            }
        }

        Surface(
            onClick = onManageCategories,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
            Box(
                modifier = Modifier.size(38.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Manage categories",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun TimerControlsRow(
    phase: FocusPhase,
    status: TimerStatus,
    accentColor: Color,
    ctaContentColor: Color,
    onToggleStartPause: () -> Unit,
    onReset: () -> Unit,
    onSkip: () -> Unit,
) {
    val isRunning = status == TimerStatus.RUNNING
    val buttonLabel = when (status) {
        TimerStatus.RUNNING -> "Pause"
        TimerStatus.PAUSED -> "Resume"
        TimerStatus.IDLE -> if (phase == FocusPhase.FOCUS) "Start Focus" else "Start Break"
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)),
        ) {
            IconButton(
                onClick = onReset,
                modifier = Modifier.size(54.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Reset timer",
                    tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.88f),
                )
            }
        }

        Spacer(modifier = Modifier.width(18.dp))

        Button(
            onClick = onToggleStartPause,
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = accentColor,
                contentColor = ctaContentColor,
            ),
            contentPadding = PaddingValues(horizontal = 36.dp, vertical = 16.dp),
            modifier = Modifier.height(60.dp),
        ) {
            Icon(
                imageVector = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = buttonLabel,
                style = MaterialTheme.typography.titleMedium,
            )
        }

        Spacer(modifier = Modifier.width(18.dp))

        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)),
        ) {
            IconButton(
                onClick = onSkip,
                modifier = Modifier.size(54.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = "Skip to next phase",
                    tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.88f),
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FocusScreenPreview() {
    KilnworkTheme {
        FocusScreen(
            uiState = FocusUiState(todayFocusMinutes = 50, dailyGoalMinutes = 120, currentStreakDays = 5),
            snackbarHostState = remember { SnackbarHostState() },
            onManageCategories = {},
            onAction = {},
        )
    }
}
