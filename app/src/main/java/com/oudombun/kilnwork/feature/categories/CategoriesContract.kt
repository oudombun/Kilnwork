/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.kilnwork.feature.categories

import androidx.compose.runtime.Immutable
import com.oudombun.kilnwork.core.model.FocusCategory

@Immutable
data class CategoryEditorState(
    val editingId: Long? = null,
    val name: String = "",
    val colorHex: Long = FocusCategory.ColorPalette.first(),
)

@Immutable
data class CategoriesUiState(
    val categories: List<FocusCategory> = emptyList(),
    val editor: CategoryEditorState? = null,
)

sealed interface CategoriesAction {
    data object OpenCreate : CategoriesAction
    data class OpenEdit(val category: FocusCategory) : CategoriesAction
    data object DismissEditor : CategoriesAction
    data class UpdateEditorName(val name: String) : CategoriesAction
    data class UpdateEditorColor(val colorHex: Long) : CategoriesAction
    data object SaveEditor : CategoriesAction
    data class DeleteCategory(val id: Long) : CategoriesAction
}
