package com.centra.app.feature.pomodoro

import org.junit.Assert.*
import org.junit.Test

class PomodoroEngineTest {

    private val config = PomodoroConfig(
        focusDurationMinutes = 25,
        shortBreakMinutes = 5,
        longBreakMinutes = 15,
        sessionsBeforeLongBreak = 4
    )

    @Test
    fun initialPhaseIsFocus() {
        val engine = PomodoroEngine(config)
        assertEquals(PomodoroPhase.FOCUS, engine.phase)
        assertFalse(engine.isRunning)
    }

    @Test
    fun startSetsRunning() {
        val engine = PomodoroEngine(config)
        engine.start()
        assertTrue(engine.isRunning)
        assertFalse(engine.isPaused)
    }

    @Test
    fun pauseAndResume() {
        val engine = PomodoroEngine(config)
        engine.start()
        engine.pause()
        assertTrue(engine.isPaused)
        assertTrue(engine.isRunning)
        engine.start() // resume
        assertFalse(engine.isPaused)
    }

    @Test
    fun resetReturnsToInitialState() {
        val engine = PomodoroEngine(config)
        engine.start()
        engine.reset()
        assertEquals(PomodoroPhase.FOCUS, engine.phase)
        assertFalse(engine.isRunning)
        assertEquals(0, engine.completedSessions)
    }

    @Test
    fun focusGoesToShortBreak() {
        val engine = PomodoroEngine(config)
        engine.start()
        val next = engine.advanceToNextPhase()
        assertEquals(PomodoroPhase.SHORT_BREAK, next)
        assertEquals(1, engine.completedSessions)
    }

    @Test
    fun fourthFocusGoesToLongBreak() {
        val engine = PomodoroEngine(config)
        engine.start()
        for (i in 1..4) {
            engine.advanceToNextPhase()
            if (i < 4) engine.advanceToNextPhase()
        }
        assertEquals(PomodoroPhase.LONG_BREAK, engine.phase)
        assertEquals(4, engine.completedSessions)
    }

    @Test
    fun longBreakGoesToFocus() {
        val engine = PomodoroEngine(config)
        engine.start()
        repeat(4) { engine.advanceToNextPhase(); engine.advanceToNextPhase() }
        assertEquals(PomodoroPhase.FOCUS, engine.phase)
        assertEquals(4, engine.completedSessions)
        val next = engine.advanceToNextPhase()
        assertEquals(PomodoroPhase.SHORT_BREAK, next)
    }

    @Test
    fun remainingSecondsIsPositiveAfterStart() {
        val engine = PomodoroEngine(config)
        assertEquals(25 * 60, engine.remainingSeconds)
        engine.start()
        assertTrue(engine.remainingSeconds > 0)
    }
}