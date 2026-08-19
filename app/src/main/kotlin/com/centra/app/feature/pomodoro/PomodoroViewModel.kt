package com.centra.app.feature.pomodoro

import android.app.Application
import android.content.Context
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private val Context.dataStore by preferencesDataStore("pomodoro_prefs")

class PomodoroViewModel(application: Application) : AndroidViewModel(application) {

    private val engine = PomodoroEngine(PomodoroConfig())

    private val _remainingSeconds = MutableStateFlow(0L)
    val remainingSeconds: StateFlow<Long> = _remainingSeconds.asStateFlow()

    private val _phase = MutableStateFlow(PomodoroPhase.FOCUS)
    val phase: StateFlow<PomodoroPhase> = _phase.asStateFlow()

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused.asStateFlow()

    private val _completedSessions = MutableStateFlow(0)
    val completedSessions: StateFlow<Int> = _completedSessions.asStateFlow()

    private val _config = MutableStateFlow(PomodoroConfig())
    val config: StateFlow<PomodoroConfig> = _config.asStateFlow()

    init {
        viewModelScope.launch {
            val savedConfig = loadConfig()
            _config.value = savedConfig
            engine.updateConfig(savedConfig)
            _remainingSeconds.value = engine.currentPhaseDurationSeconds()
            startTicker()
        }
    }

    fun start() { engine.start(); updateState() }
    fun pause() { engine.pause(); updateState() }
    fun resume() { engine.start(); updateState() }
    fun reset() { engine.reset(); updateState() }

    fun skip() {
        val wasRunning = engine.isRunning
        engine.advanceToNextPhase()
        updateState()
        onPhaseComplete()
        if (wasRunning && _config.value.automaticMode) {
            engine.start()
            updateState()
        }
    }

    fun updateConfig(newConfig: PomodoroConfig) {
        engine.updateConfig(newConfig)
        _config.value = newConfig
        if (!_isRunning.value && !_isPaused.value) {
            _remainingSeconds.value = engine.currentPhaseDurationSeconds()
        }
        viewModelScope.launch { saveConfig(newConfig) }
    }

    private fun startTicker() {
        viewModelScope.launch {
            while (isActive) {
                if (engine.isRunning && !engine.isPaused) {
                    if (engine.isFinished()) {
                        val wasAuto = _config.value.automaticMode
                        engine.advanceToNextPhase()
                        updateState()
                        onPhaseComplete()
                        if (wasAuto) {
                            engine.start()
                            updateState()
                        }
                    } else {
                        _remainingSeconds.value = engine.remainingSeconds
                    }
                }
                delay(1000)
            }
        }
    }

    private fun updateState() {
        _remainingSeconds.value = engine.remainingSeconds
        _phase.value = engine.phase
        _isRunning.value = engine.isRunning
        _isPaused.value = engine.isPaused
        _completedSessions.value = engine.completedSessions
    }

    private fun onPhaseComplete() {
        try {
            if (_config.value.soundEnabled) {
                val ringtone = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                val r = RingtoneManager.getRingtone(getApplication(), ringtone)
                r.play()
            }
            if (_config.value.vibrationEnabled) {
                val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val vm = getApplication<Application>().getSystemService(VibratorManager::class.java)
                    vm.defaultVibrator
                } else {
                    @Suppress("DEPRECATION")
                    getApplication<Application>().getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                }
                vibrator.vibrate(VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE))
            }
        } catch (_: Exception) {}
    }

    private suspend fun loadConfig(): PomodoroConfig {
        val prefs = getApplication<Application>().dataStore.data.first()
        return PomodoroConfig(
            focusDurationMinutes = prefs[KEY_FOCUS] ?: 25,
            shortBreakMinutes = prefs[KEY_SHORT_BREAK] ?: 5,
            longBreakMinutes = prefs[KEY_LONG_BREAK] ?: 15,
            sessionsBeforeLongBreak = prefs[KEY_SESSIONS] ?: 4,
            automaticMode = prefs[KEY_AUTO] ?: true,
            soundEnabled = prefs[KEY_SOUND] ?: true,
            vibrationEnabled = prefs[KEY_VIBRATION] ?: true
        )
    }

    private suspend fun saveConfig(config: PomodoroConfig) {
        getApplication<Application>().dataStore.edit { prefs ->
            prefs[KEY_FOCUS] = config.focusDurationMinutes
            prefs[KEY_SHORT_BREAK] = config.shortBreakMinutes
            prefs[KEY_LONG_BREAK] = config.longBreakMinutes
            prefs[KEY_SESSIONS] = config.sessionsBeforeLongBreak
            prefs[KEY_AUTO] = config.automaticMode
            prefs[KEY_SOUND] = config.soundEnabled
            prefs[KEY_VIBRATION] = config.vibrationEnabled
        }
    }

    companion object {
        private val KEY_FOCUS = intPreferencesKey("focus_duration")
        private val KEY_SHORT_BREAK = intPreferencesKey("short_break")
        private val KEY_LONG_BREAK = intPreferencesKey("long_break")
        private val KEY_SESSIONS = intPreferencesKey("sessions_before_long")
        private val KEY_AUTO = booleanPreferencesKey("automatic_mode")
        private val KEY_SOUND = booleanPreferencesKey("sound_enabled")
        private val KEY_VIBRATION = booleanPreferencesKey("vibration_enabled")
    }
}