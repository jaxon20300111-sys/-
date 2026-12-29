package com.example.timer

import android.os.SystemClock
import com.example.data.TimerMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TimerState(
    val mode: TimerMode = TimerMode.COUNTDOWN,
    val targetDurationMs: Long = 30L * 60L * 1000L,
    val displayTimeMs: Long = 30L * 60L * 1000L,
    val elapsedMs: Long = 0L,
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val isFinished: Boolean = false,
) {
    val progress: Float
        get() = when (mode) {
            TimerMode.COUNTDOWN -> {
                if (targetDurationMs <= 0L) 0f
                else (elapsedMs.toFloat() / targetDurationMs.toFloat()).coerceIn(0f, 1f)
            }
            TimerMode.STOPWATCH -> ((elapsedMs % 60_000L) / 60_000f)
        }
}

/**
 * Timestamp-accurate timer engine based on SystemClock.elapsedRealtime().
 * Never drifts when switching screens or experiencing recompositions.
 */
class TimerEngine(
    private val scope: CoroutineScope,
    private val onCountdownFinished: () -> Unit,
    private val nowMs: () -> Long = { SystemClock.elapsedRealtime() },
) {
    private val _state = MutableStateFlow(TimerState())
    val state: StateFlow<TimerState> = _state.asStateFlow()

    private var tickJob: Job? = null
    private var anchorTimeMs: Long = 0L
    private var accumulatedElapsedMs: Long = 0L

    fun configureInitial(mode: TimerMode, durationMinutes: Int) {
        if (_state.value.isRunning || _state.value.isPaused) return
        val targetMs = durationMinutes.coerceIn(1, 240) * 60_000L
        accumulatedElapsedMs = 0L
        _state.update {
            it.copy(
                mode = mode,
                targetDurationMs = targetMs,
                displayTimeMs = if (mode == TimerMode.COUNTDOWN) targetMs else 0L,
                elapsedMs = 0L,
                isFinished = false,
            )
        }
    }

    fun setMode(mode: TimerMode) {
        if (_state.value.mode == mode) return
        stopTicker()
        accumulatedElapsedMs = 0L
        val target = _state.value.targetDurationMs
        _state.value = TimerState(
            mode = mode,
            targetDurationMs = target,
            displayTimeMs = if (mode == TimerMode.COUNTDOWN) target else 0L,
            elapsedMs = 0L,
            isRunning = false,
            isPaused = false,
            isFinished = false,
        )
    }

    fun setDurationMinutes(minutes: Int) {
        val targetMs = minutes.coerceIn(1, 240) * 60_000L
        stopTicker()
        accumulatedElapsedMs = 0L
        _state.update {
            it.copy(
                mode = TimerMode.COUNTDOWN,
                targetDurationMs = targetMs,
                displayTimeMs = targetMs,
                elapsedMs = 0L,
                isRunning = false,
                isPaused = false,
                isFinished = false,
            )
        }
    }

    fun startOrResume() {
        val current = _state.value
        if (current.isRunning) return
        if (current.isFinished) {
            accumulatedElapsedMs = 0L
        }
        anchorTimeMs = nowMs()
        _state.update {
            it.copy(
                isRunning = true,
                isPaused = false,
                isFinished = false,
            )
        }
        startTicker()
    }

    fun pause() {
        val current = _state.value
        if (!current.isRunning) return
        accumulatedElapsedMs += (nowMs() - anchorTimeMs).coerceAtLeast(0L)
        stopTicker()
        val remaining = (current.targetDurationMs - accumulatedElapsedMs).coerceAtLeast(0L)
        _state.update {
            it.copy(
                isRunning = false,
                isPaused = true,
                elapsedMs = accumulatedElapsedMs,
                displayTimeMs = if (it.mode == TimerMode.COUNTDOWN) remaining else accumulatedElapsedMs,
            )
        }
    }

    fun reset() {
        stopTicker()
        accumulatedElapsedMs = 0L
        _state.update {
            it.copy(
                isRunning = false,
                isPaused = false,
                isFinished = false,
                elapsedMs = 0L,
                displayTimeMs = if (it.mode == TimerMode.COUNTDOWN) it.targetDurationMs else 0L,
            )
        }
    }

    private fun startTicker() {
        stopTicker()
        tickJob = scope.launch {
            while (true) {
                val current = _state.value
                if (!current.isRunning) break

                val totalElapsed = accumulatedElapsedMs + (nowMs() - anchorTimeMs).coerceAtLeast(0L)
                if (current.mode == TimerMode.COUNTDOWN) {
                    val remaining = (current.targetDurationMs - totalElapsed).coerceAtLeast(0L)
                    if (remaining <= 0L) {
                        accumulatedElapsedMs = current.targetDurationMs
                        _state.update {
                            it.copy(
                                isRunning = false,
                                isPaused = false,
                                isFinished = true,
                                elapsedMs = it.targetDurationMs,
                                displayTimeMs = 0L,
                            )
                        }
                        onCountdownFinished()
                        break
                    } else {
                        _state.update {
                            it.copy(elapsedMs = totalElapsed, displayTimeMs = remaining)
                        }
                    }
                } else {
                    _state.update {
                        it.copy(elapsedMs = totalElapsed, displayTimeMs = totalElapsed)
                    }
                }
                delay(200L)
            }
        }
    }

    private fun stopTicker() {
        tickJob?.cancel()
        tickJob = null
    }

    fun release() {
        stopTicker()
    }
}

fun formatTimerParts(ms: Long): Triple<String, String, String> {
    val totalSeconds = ms.coerceAtLeast(0L) / 1000L
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return Triple(
        hours.toString().padStart(2, '0'),
        minutes.toString().padStart(2, '0'),
        seconds.toString().padStart(2, '0'),
    )
}

fun formatCountdownParts(ms: Long): Triple<String, String, String> {
    val totalSeconds = if (ms <= 0L) 0L else (ms + 999L) / 1000L
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return Triple(
        hours.toString().padStart(2, '0'),
        minutes.toString().padStart(2, '0'),
        seconds.toString().padStart(2, '0'),
    )
}

fun formatAudioTime(ms: Long): String {
    val totalSeconds = (ms.coerceAtLeast(0L)) / 1000L
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
        "%d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%02d:%02d".format(minutes, seconds)
    }
}
