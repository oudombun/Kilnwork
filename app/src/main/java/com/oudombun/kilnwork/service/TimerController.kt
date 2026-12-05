/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.kilnwork.service

import com.oudombun.kilnwork.core.common.ApplicationScope
import com.oudombun.kilnwork.core.common.Dispatcher
import com.oudombun.kilnwork.core.common.KilnworkDispatchers
import com.oudombun.kilnwork.core.common.TimeProvider
import com.oudombun.kilnwork.core.data.repository.FocusCategoryRepository
import com.oudombun.kilnwork.core.data.repository.FocusSessionRepository
import com.oudombun.kilnwork.core.data.repository.UserSettingsRepository
import com.oudombun.kilnwork.core.model.ActiveTimerSnapshot
import com.oudombun.kilnwork.core.model.FocusCategory
import com.oudombun.kilnwork.core.model.FocusPhase
import com.oudombun.kilnwork.core.model.FocusSession
import com.oudombun.kilnwork.core.model.TimerEvent
import com.oudombun.kilnwork.core.model.TimerState
import com.oudombun.kilnwork.core.model.TimerStatus
import com.oudombun.kilnwork.core.model.UserSettings
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TimerController @Inject constructor(
    private val userSettingsRepository: UserSettingsRepository,
    private val focusSessionRepository: FocusSessionRepository,
    private val focusCategoryRepository: FocusCategoryRepository,
    private val timeProvider: TimeProvider,
    @ApplicationScope private val applicationScope: CoroutineScope,
    @Dispatcher(KilnworkDispatchers.Default) private val defaultDispatcher: CoroutineDispatcher,
) {
    private val _state = MutableStateFlow(TimerState())
    val state: StateFlow<TimerState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<TimerEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<TimerEvent> = _events.asSharedFlow()

    private var latestSettings: UserSettings = UserSettings()
    private var tickerJob: Job? = null

    init {
        applicationScope.launch(defaultDispatcher) {
            focusCategoryRepository.ensureDefaultsSeeded()
            latestSettings = userSettingsRepository.settings.first()
            restoreFromSnapshot(userSettingsRepository.activeTimer.first())

            launch {
                userSettingsRepository.settings.collect { updatedSettings ->
                    latestSettings = updatedSettings
                    _state.update { current ->
                        if (current.status == TimerStatus.IDLE) {
                            val durationMs = updatedSettings.durationMsFor(current.phase)
                            current.copy(
                                totalDurationMs = durationMs,
                                remainingMs = durationMs,
                                sessionsBeforeLongBreak = updatedSettings.sessionsBeforeLongBreak,
                            )
                        } else {
                            current.copy(
                                sessionsBeforeLongBreak = updatedSettings.sessionsBeforeLongBreak,
                            )
                        }
                    }
                }
            }

            launch {
                focusCategoryRepository.observeCategories().collect { categories ->
                    if (categories.isEmpty()) return@collect
                    val currentCategory = _state.value.category
                    val matched = categories.firstOrNull { it.id == currentCategory.id }
                        ?: categories.first()
                    if (matched != currentCategory) {
                        val updated = _state.updateAndGet { it.copy(category = matched) }
                        persistState(updated)
                    }
                }
            }
        }
    }

    fun startOrResume() {
        val current = _state.value
        if (current.status == TimerStatus.RUNNING) return

        val remainingMs = if (current.status == TimerStatus.PAUSED && current.remainingMs > 0L) {
            current.remainingMs
        } else {
            latestSettings.durationMsFor(current.phase)
        }
        val totalMs = if (current.status == TimerStatus.PAUSED) {
            current.totalDurationMs
        } else {
            remainingMs
        }
        val nowRealtime = timeProvider.elapsedRealtimeMs()
        val nowEpoch = timeProvider.currentTimeMillis()
        val targetRealtime = nowRealtime + remainingMs
        val targetEpoch = nowEpoch + remainingMs

        val runningState = current.copy(
            status = TimerStatus.RUNNING,
            totalDurationMs = totalMs,
            remainingMs = remainingMs,
            targetEndRealtimeMs = targetRealtime,
            targetEndEpochMs = targetEpoch,
            sessionsBeforeLongBreak = latestSettings.sessionsBeforeLongBreak,
        )
        _state.value = runningState
        persistState(runningState)
        startTicker()
    }

    fun pause() {
        val current = _state.value
        if (current.status != TimerStatus.RUNNING) return

        tickerJob?.cancel()
        tickerJob = null

        val remainingMs = computeRemainingMs(current)
        val pausedState = current.copy(
            status = TimerStatus.PAUSED,
            remainingMs = remainingMs,
            targetEndRealtimeMs = 0L,
            targetEndEpochMs = 0L,
        )
        _state.value = pausedState
        persistState(pausedState)
    }

    fun reset() {
        tickerJob?.cancel()
        tickerJob = null

        val current = _state.value
        val durationMs = latestSettings.durationMsFor(current.phase)
        val idleState = current.copy(
            status = TimerStatus.IDLE,
            totalDurationMs = durationMs,
            remainingMs = durationMs,
            targetEndRealtimeMs = 0L,
            targetEndEpochMs = 0L,
        )
        _state.value = idleState
        persistState(idleState)
    }

    fun skipPhase() {
        tickerJob?.cancel()
        tickerJob = null

        val current = _state.value
        val nextPhase = computeNextPhase(current.phase, current.completedFocusCountInCycle)
        val nextCount = if (current.phase == FocusPhase.LONG_BREAK) 0 else current.completedFocusCountInCycle
        val durationMs = latestSettings.durationMsFor(nextPhase)
        val nextState = current.copy(
            phase = nextPhase,
            status = TimerStatus.IDLE,
            totalDurationMs = durationMs,
            remainingMs = durationMs,
            targetEndRealtimeMs = 0L,
            targetEndEpochMs = 0L,
            completedFocusCountInCycle = nextCount,
        )
        _state.value = nextState
        persistState(nextState)
    }

    fun selectPhase(phase: FocusPhase) {
        val current = _state.value
        if (current.phase == phase) return

        tickerJob?.cancel()
        tickerJob = null

        val durationMs = latestSettings.durationMsFor(phase)
        val nextState = current.copy(
            phase = phase,
            status = TimerStatus.IDLE,
            totalDurationMs = durationMs,
            remainingMs = durationMs,
            targetEndRealtimeMs = 0L,
            targetEndEpochMs = 0L,
        )
        _state.value = nextState
        persistState(nextState)
    }

    fun selectCategory(category: FocusCategory) {
        val updated = _state.updateAndGet { it.copy(category = category) }
        persistState(updated)
    }

    private suspend fun restoreFromSnapshot(snapshot: ActiveTimerSnapshot) {
        when {
            snapshot.isRunning -> {
                val nowRealtime = timeProvider.elapsedRealtimeMs()
                val nowEpoch = timeProvider.currentTimeMillis()
                val remainingMs = if (snapshot.targetEndRealtimeMs >= nowRealtime) {
                    snapshot.targetEndRealtimeMs - nowRealtime
                } else if (snapshot.targetEndEpochMs > nowEpoch) {
                    snapshot.targetEndEpochMs - nowEpoch
                } else {
                    0L
                }

                if (remainingMs > 0L) {
                    val restored = TimerState(
                        phase = snapshot.phase,
                        category = snapshot.category,
                        status = TimerStatus.RUNNING,
                        totalDurationMs = snapshot.totalDurationMs,
                        remainingMs = remainingMs,
                        targetEndRealtimeMs = nowRealtime + remainingMs,
                        targetEndEpochMs = nowEpoch + remainingMs,
                        completedFocusCountInCycle = snapshot.completedFocusCountInCycle,
                        sessionsBeforeLongBreak = latestSettings.sessionsBeforeLongBreak,
                    )
                    _state.value = restored
                    startTicker()
                } else {
                    completePhase(
                        completedPhase = snapshot.phase,
                        category = snapshot.category,
                        totalDurationMs = snapshot.totalDurationMs,
                        completedFocusCountInCycle = snapshot.completedFocusCountInCycle,
                    )
                }
            }

            snapshot.isPaused -> {
                _state.value = TimerState(
                    phase = snapshot.phase,
                    category = snapshot.category,
                    status = TimerStatus.PAUSED,
                    totalDurationMs = snapshot.totalDurationMs,
                    remainingMs = snapshot.remainingWhenPausedMs.coerceAtLeast(0L),
                    completedFocusCountInCycle = snapshot.completedFocusCountInCycle,
                    sessionsBeforeLongBreak = latestSettings.sessionsBeforeLongBreak,
                )
            }

            else -> {
                val durationMs = latestSettings.durationMsFor(snapshot.phase)
                _state.value = TimerState(
                    phase = snapshot.phase,
                    category = snapshot.category,
                    status = TimerStatus.IDLE,
                    totalDurationMs = durationMs,
                    remainingMs = durationMs,
                    completedFocusCountInCycle = snapshot.completedFocusCountInCycle,
                    sessionsBeforeLongBreak = latestSettings.sessionsBeforeLongBreak,
                )
            }
        }
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = applicationScope.launch(defaultDispatcher) {
            while (isActive) {
                val current = _state.value
                if (current.status != TimerStatus.RUNNING) break

                val remainingMs = computeRemainingMs(current)
                if (remainingMs <= 0L) {
                    completePhase(
                        completedPhase = current.phase,
                        category = current.category,
                        totalDurationMs = current.totalDurationMs,
                        completedFocusCountInCycle = current.completedFocusCountInCycle,
                    )
                    break
                } else {
                    _state.update { it.copy(remainingMs = remainingMs) }
                }
                delay(TICK_INTERVAL_MS)
            }
        }
    }

    private suspend fun completePhase(
        completedPhase: FocusPhase,
        category: FocusCategory,
        totalDurationMs: Long,
        completedFocusCountInCycle: Int,
    ) {
        tickerJob?.cancel()
        tickerJob = null

        val durationMinutes = (totalDurationMs / 60_000L).toInt().coerceAtLeast(1)
        focusSessionRepository.recordCompletedSession(
            FocusSession(
                categoryName = category.name,
                categoryColorHex = category.colorHex,
                phase = completedPhase,
                durationMinutes = durationMinutes,
                completedAtEpochMs = timeProvider.currentTimeMillis(),
                localDateEpochDay = timeProvider.currentLocalDate().toEpochDay(),
            ),
        )

        val updatedFocusCount = when (completedPhase) {
            FocusPhase.FOCUS -> completedFocusCountInCycle + 1
            FocusPhase.SHORT_BREAK -> completedFocusCountInCycle
            FocusPhase.LONG_BREAK -> 0
        }
        val nextPhase = computeNextPhase(completedPhase, updatedFocusCount)
        val nextDurationMs = latestSettings.durationMsFor(nextPhase)
        val nextState = TimerState(
            phase = nextPhase,
            category = category,
            status = TimerStatus.IDLE,
            totalDurationMs = nextDurationMs,
            remainingMs = nextDurationMs,
            completedFocusCountInCycle = updatedFocusCount,
            sessionsBeforeLongBreak = latestSettings.sessionsBeforeLongBreak,
        )
        _state.value = nextState
        persistState(nextState)
        _events.tryEmit(
            TimerEvent.PhaseCompleted(
                completedPhase = completedPhase,
                nextPhase = nextPhase,
                durationMinutes = durationMinutes,
                category = category,
            ),
        )
    }

    private fun computeNextPhase(currentPhase: FocusPhase, focusCount: Int): FocusPhase {
        val threshold = latestSettings.sessionsBeforeLongBreak.coerceAtLeast(1)
        return when (currentPhase) {
            FocusPhase.FOCUS -> if (focusCount > 0 && focusCount % threshold == 0) {
                FocusPhase.LONG_BREAK
            } else {
                FocusPhase.SHORT_BREAK
            }

            FocusPhase.SHORT_BREAK,
            FocusPhase.LONG_BREAK,
            -> FocusPhase.FOCUS
        }
    }

    private fun computeRemainingMs(state: TimerState): Long {
        return (state.targetEndRealtimeMs - timeProvider.elapsedRealtimeMs()).coerceAtLeast(0L)
    }

    private fun persistState(state: TimerState) {
        applicationScope.launch(defaultDispatcher) {
            userSettingsRepository.updateActiveTimer {
                ActiveTimerSnapshot(
                    isRunning = state.status == TimerStatus.RUNNING,
                    isPaused = state.status == TimerStatus.PAUSED,
                    phase = state.phase,
                    category = state.category,
                    totalDurationMs = state.totalDurationMs,
                    targetEndRealtimeMs = state.targetEndRealtimeMs,
                    targetEndEpochMs = state.targetEndEpochMs,
                    remainingWhenPausedMs = state.remainingMs,
                    completedFocusCountInCycle = state.completedFocusCountInCycle,
                )
            }
        }
    }

    private fun UserSettings.durationMsFor(phase: FocusPhase): Long {
        val minutes = when (phase) {
            FocusPhase.FOCUS -> focusDurationMinutes
            FocusPhase.SHORT_BREAK -> shortBreakMinutes
            FocusPhase.LONG_BREAK -> longBreakMinutes
        }
        return minutes.coerceAtLeast(1) * 60_000L
    }

    companion object {
        private const val TICK_INTERVAL_MS = 250L
    }
}
