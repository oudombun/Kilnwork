/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.kilnwork.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface KilnworkRoute : NavKey {
    @Serializable
    data object Timer : KilnworkRoute

    @Serializable
    data object Insights : KilnworkRoute

    @Serializable
    data object Settings : KilnworkRoute

    @Serializable
    data object Categories : KilnworkRoute
}

enum class TopLevelDestination(
    val route: KilnworkRoute,
    val label: String,
    val icon: ImageVector,
) {
    TIMER(KilnworkRoute.Timer, "Focus", Icons.Rounded.Timer),
    INSIGHTS(KilnworkRoute.Insights, "Insights", Icons.Rounded.BarChart),
    SETTINGS(KilnworkRoute.Settings, "Settings", Icons.Rounded.Settings),
}
