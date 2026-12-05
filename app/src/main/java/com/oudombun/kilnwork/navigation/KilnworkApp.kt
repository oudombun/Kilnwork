/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.kilnwork.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.oudombun.kilnwork.feature.categories.CategoriesRoute
import com.oudombun.kilnwork.feature.insights.InsightsRoute
import com.oudombun.kilnwork.feature.insights.InsightsViewModel
import com.oudombun.kilnwork.feature.settings.SettingsRoute
import com.oudombun.kilnwork.feature.settings.SettingsViewModel
import com.oudombun.kilnwork.feature.timer.FocusRoute
import com.oudombun.kilnwork.feature.timer.FocusViewModel

@Composable
fun KilnworkApp(
    modifier: Modifier = Modifier,
) {
    val backStack = rememberNavBackStack(KilnworkRoute.Timer)
    val currentRoute = backStack.lastOrNull() as? KilnworkRoute ?: KilnworkRoute.Timer
    val showBottomBar = currentRoute != KilnworkRoute.Categories

    val focusViewModel: FocusViewModel = hiltViewModel()
    val insightsViewModel: InsightsViewModel = hiltViewModel()
    val settingsViewModel: SettingsViewModel = hiltViewModel()

    val insightsListState = rememberLazyListState()
    val settingsListState = rememberLazyListState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                Column {
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp,
                    ) {
                        TopLevelDestination.entries.forEach { destination ->
                            val selected = currentRoute == destination.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (!selected) {
                                        if (destination.route == KilnworkRoute.Timer) {
                                            while (backStack.size > 1) {
                                                backStack.removeLastOrNull()
                                            }
                                        } else {
                                            while (backStack.size > 1) {
                                                backStack.removeLastOrNull()
                                            }
                                            backStack.add(destination.route)
                                        }
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = destination.icon,
                                        contentDescription = destination.label,
                                    )
                                },
                                label = {
                                    Text(
                                        text = destination.label,
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            NavDisplay(
                backStack = backStack,
                onBack = {
                    if (backStack.size > 1) {
                        backStack.removeLastOrNull()
                    }
                },
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                ),
                transitionSpec = {
                    fadeIn(tween(120)) togetherWith fadeOut(tween(90))
                },
                popTransitionSpec = {
                    fadeIn(tween(120)) togetherWith fadeOut(tween(90))
                },
                entryProvider = entryProvider {
                    entry<KilnworkRoute.Timer> {
                        FocusRoute(
                            onManageCategories = {
                                if (backStack.lastOrNull() != KilnworkRoute.Categories) {
                                    backStack.add(KilnworkRoute.Categories)
                                }
                            },
                            viewModel = focusViewModel,
                        )
                    }
                    entry<KilnworkRoute.Insights> {
                        InsightsRoute(
                            viewModel = insightsViewModel,
                            listState = insightsListState,
                        )
                    }
                    entry<KilnworkRoute.Settings> {
                        SettingsRoute(
                            viewModel = settingsViewModel,
                            listState = settingsListState,
                        )
                    }
                    entry<KilnworkRoute.Categories> {
                        CategoriesRoute(
                            onBack = {
                                if (backStack.size > 1) {
                                    backStack.removeLastOrNull()
                                }
                            },
                        )
                    }
                },
            )
        }
    }
}
