package com.centra.app.feature.pomodoro

data class PomodoroConfig(
    val focusDurationMinutes: Int = 25,
    val shortBreakMinutes: Int = 5,
    val longBreakMinutes: Int = 15,
    val sessionsBeforeLongBreak: Int = 4,
    val automaticMode: Boolean = true,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true
)

enum class PomodoroPhase {
    FOCUS, SHORT_BREAK, LONG_BREAK
}

data class PomodoroState(
    val phase: PomodoroPhase = PomodoroPhase.FOCUS,
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val targetTimeMillis: Long = 0L,
    val completedSessions: Int = 0,
    val config: PomodoroConfig = PomodoroConfig()
)

class PomodoroEngine(private var config: PomodoroConfig) {

    var phase: PomodoroPhase = PomodoroPhase.FOCUS
        private set
    var isRunning: Boolean = false
        private set
    var isPaused: Boolean = false
        private set
    var completedSessions: Int = 0
        private set
    private var targetTimeMillis: Long = 0L
    private var pausedRemainingMillis: Long = 0L

    val remainingSeconds: Long
        get() {
            if (!isRunning) {
                return if (isPaused) pausedRemainingMillis / 1000 else currentPhaseDurationSeconds()
            }
            val remaining = (targetTimeMillis - System.currentTimeMillis()).coerceAtLeast(0)
            return remaining / 1000
        }

    fun isFinished(): Boolean = isRunning && remainingSeconds <= 0

    fun currentPhaseDurationSeconds(): Long = when (phase) {
        PomodoroPhase.FOCUS -> config.focusDurationMinutes * 60L
        PomodoroPhase.SHORT_BREAK -> config.shortBreakMinutes * 60L
        PomodoroPhase.LONG_BREAK -> config.longBreakMinutes * 60L
    }

    fun start() {
        if (isRunning && !isPaused) return
        if (isPaused) {
            targetTimeMillis = System.currentTimeMillis() + pausedRemainingMillis
            isPaused = false
        } else {
            targetTimeMillis = System.currentTimeMillis() + currentPhaseDurationSeconds() * 1000
        }
        isRunning = true
    }

    fun pause() {
        if (!isRunning || isPaused) return
        pausedRemainingMillis = (targetTimeMillis - System.currentTimeMillis()).coerceAtLeast(0)
        isPaused = true
    }

    fun reset() {
        phase = PomodoroPhase.FOCUS
        isRunning = false
        isPaused = false
        completedSessions = 0
        targetTimeMillis = 0L
        pausedRemainingMillis = 0L
    }

    fun advanceToNextPhase(): PomodoroPhase {
        when (phase) {
            PomodoroPhase.FOCUS -> {
                completedSessions++
                phase = if (completedSessions > 0 && completedSessions % config.sessionsBeforeLongBreak == 0) {
                    PomodoroPhase.LONG_BREAK
                } else {
                    PomodoroPhase.SHORT_BREAK
                }
            }
            PomodoroPhase.SHORT_BREAK, PomodoroPhase.LONG_BREAK -> {
                phase = PomodoroPhase.FOCUS
            }
        }
        isRunning = false
        isPaused = false
        pausedRemainingMillis = 0L
        return phase
    }

    fun updateConfig(newConfig: PomodoroConfig) {
        if (!isRunning && !isPaused) {
            config = newConfig
        }
    }

    fun toState() = PomodoroState(
        phase = phase, isRunning = isRunning, isPaused = isPaused,
        targetTimeMillis = targetTimeMillis, completedSessions = completedSessions, config = config
    )
}