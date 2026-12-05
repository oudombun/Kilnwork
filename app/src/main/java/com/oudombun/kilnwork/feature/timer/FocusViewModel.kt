/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.kilnwork.feature.timer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oudombun.kilnwork.core.data.repository.FocusCategoryRepository
import com.oudombun.kilnwork.core.data.repository.FocusSessionRepository
import com.oudombun.kilnwork.core.data.repository.UserSettingsRepository
import com.oudombun.kilnwork.core.model.FocusCategory
import com.oudombun.kilnwork.core.model.TimerEvent
import com.oudombun.kilnwork.core.model.TimerStatus
import com.oudombun.kilnwork.service.TimerServiceController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FocusViewModel @Inject constructor(
    private val timerServiceController: TimerServiceController,
    focusCategoryRepository: FocusCategoryRepository,
    focusSessionRepository: FocusSessionRepository,
    userSettingsRepository: UserSettingsRepository,
) : ViewModel() {

    private val _effects = Channel<FocusEffect>(Channel.BUFFERED)
    val effects: Flow<FocusEffect> = _effects.receiveAsFlow()

    val uiState: StateFlow<FocusUiState> = combine(
        timerServiceController.state,
        focusCategoryRepository.observeCategories(),
        focusSessionRepository.observeTodayFocusMinutes(),
        focusSessionRepository.observeCurrentStreakDays(),
        userSettingsRepository.settings,
    ) { timer, categories, todayMinutes, streakDays, settings ->
        FocusUiState(
            timer = timer,
            categories = categories.ifEmpty { FocusCategory.Defaults },
            todayFocusMinutes = todayMinutes,
            dailyGoalMinutes = settings.dailyGoalMinutes,
            currentStreakDays = streakDays,
            soundAndHapticsEnabled = settings.soundAndHapticsEnabled,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = FocusUiState(),
    )

    init {
        timerServiceController.syncServiceIfActive()

        viewModelScope.launch {
            timerServiceController.events.collect { event ->
                when (event) {
                    is TimerEvent.PhaseCompleted -> {
                        if (uiState.value.soundAndHapticsEnabled) {
                            _effects.send(FocusEffect.TriggerCompletionHaptic)
                        }
                        _effects.send(
                            FocusEffect.ShowMessage(
                                "${event.completedPhase.displayName} complete · ${event.durationMinutes} min",
                            ),
                        )
                    }
                }
            }
        }
    }

    fun onAction(action: FocusAction) {
        when (action) {
            FocusAction.ToggleStartPause -> {
                if (uiState.value.timer.status == TimerStatus.RUNNING) {
                    timerServiceController.pause()
                } else {
                    timerServiceController.startOrResume()
                }
            }

            FocusAction.Reset -> timerServiceController.reset()
            FocusAction.SkipPhase -> timerServiceController.skipPhase()
            is FocusAction.SelectPhase -> timerServiceController.selectPhase(action.phase)
            is FocusAction.SelectCategory -> timerServiceController.selectCategory(action.category)
        }
    }
}
