/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.kilnwork.core.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Serializable
enum class FocusPhase(val displayName: String) {
    FOCUS("Focus"),
    SHORT_BREAK("Break"),
    LONG_BREAK("Long Break"),
}

@Serializable
enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark"),
}

@Immutable
@Serializable
data class FocusCategory(
    val id: Long = 0L,
    val name: String = "Deep Work",
    val colorHex: Long = 0xFF34D399,
    val sortOrder: Int = 0,
) {
    companion object {
        val Default = FocusCategory(
            id = 1L,
            name = "Deep Work",
            colorHex = 0xFF34D399,
            sortOrder = 0,
        )

        val Defaults = listOf(
            FocusCategory(id = 1L, name = "Deep Work", colorHex = 0xFF34D399, sortOrder = 0),
            FocusCategory(id = 2L, name = "Coding", colorHex = 0xFF60A5FA, sortOrder = 1),
            FocusCategory(id = 3L, name = "Reading", colorHex = 0xFFFBBF24, sortOrder = 2),
            FocusCategory(id = 4L, name = "Design", colorHex = 0xFFF472B6, sortOrder = 3),
            FocusCategory(id = 5L, name = "Study", colorHex = 0xFFA78BFA, sortOrder = 4),
        )

        val ColorPalette = listOf(
            0xFF34D399,
            0xFF60A5FA,
            0xFFFBBF24,
            0xFFF472B6,
            0xFFA78BFA,
            0xFFF97316,
            0xFF2DD4BF,
            0xFFF87171,
        )
    }
}
