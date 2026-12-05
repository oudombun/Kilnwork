/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.kilnwork.feature.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oudombun.kilnwork.core.data.repository.FocusCategoryRepository
import com.oudombun.kilnwork.core.model.FocusCategory
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CategoriesViewModel @Inject constructor(
    private val categoryRepository: FocusCategoryRepository,
) : ViewModel() {

    private val editorState = MutableStateFlow<CategoryEditorState?>(null)

    val uiState: StateFlow<CategoriesUiState> = combine(
        categoryRepository.observeCategories(),
        editorState,
    ) { categories, editor ->
        CategoriesUiState(
            categories = categories,
            editor = editor,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = CategoriesUiState(),
    )

    fun onAction(action: CategoriesAction) {
        when (action) {
            CategoriesAction.OpenCreate -> {
                editorState.value = CategoryEditorState(
                    colorHex = FocusCategory.ColorPalette.random(),
                )
            }

            is CategoriesAction.OpenEdit -> {
                editorState.value = CategoryEditorState(
                    editingId = action.category.id,
                    name = action.category.name,
                    colorHex = action.category.colorHex,
                )
            }

            CategoriesAction.DismissEditor -> {
                editorState.value = null
            }

            is CategoriesAction.UpdateEditorName -> {
                editorState.update { it?.copy(name = action.name.take(24)) }
            }

            is CategoriesAction.UpdateEditorColor -> {
                editorState.update { it?.copy(colorHex = action.colorHex) }
            }

            CategoriesAction.SaveEditor -> {
                val editor = editorState.value ?: return
                val trimmed = editor.name.trim()
                if (trimmed.isEmpty()) return
                editorState.value = null
                viewModelScope.launch {
                    categoryRepository.saveCategory(
                        id = editor.editingId,
                        name = trimmed,
                        colorHex = editor.colorHex,
                    )
                }
            }

            is CategoriesAction.DeleteCategory -> {
                viewModelScope.launch {
                    categoryRepository.deleteCategory(action.id)
                }
            }
        }
    }
}
