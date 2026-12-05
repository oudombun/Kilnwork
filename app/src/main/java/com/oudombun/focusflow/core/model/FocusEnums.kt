/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.focusflow.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class FocusPhase(val displayName: String) {
    FOCUS("Focus"),
    SHORT_BREAK("Short Break"),
    LONG_BREAK("Long Break"),
}

@Serializable
enum class FocusTag(val label: String, val colorHex: Long) {
    DEEP_WORK("Deep Work", 0xFF34D399),
    CODING("Coding", 0xFF60A5FA),
    READING("Reading", 0xFFFBBF24),
    DESIGN("Design", 0xFFF472B6),
    STUDY("Study", 0xFFA78BFA),
}

@Serializable
enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark"),
}
