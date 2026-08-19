package com.centra.app.feature.pomodoro

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun PomodoroScreen() {
    PomodoroRoute()
}

@Composable
fun PomodoroRoute(viewModel: PomodoroViewModel = viewModel()) {
    val remainingSeconds by viewModel.remainingSeconds.collectAsState()
    val phase by viewModel.phase.collectAsState()
    val isRunning by viewModel.isRunning.collectAsState()
    val isPaused by viewModel.isPaused.collectAsState()
    val config by viewModel.config.collectAsState()
    val completedSessions by viewModel.completedSessions.collectAsState()

    var showSettings by remember { mutableStateOf(false) }

    val minutes = remainingSeconds / 60
    val seconds = remainingSeconds % 60
    val timeFormatted = "%02d:%02d".format(minutes, seconds)
    val totalSeconds = when (phase) {
        PomodoroPhase.FOCUS -> config.focusDurationMinutes * 60L
        PomodoroPhase.SHORT_BREAK -> config.shortBreakMinutes * 60L
        PomodoroPhase.LONG_BREAK -> config.longBreakMinutes * 60L
    }
    val progress = if (totalSeconds > 0) (remainingSeconds.toFloat() / totalSeconds) else 1f

    if (showSettings) {
        SettingsDialog(
            config = config,
            onSave = { viewModel.updateConfig(it); showSettings = false },
            onDismiss = { showSettings = false }
        )
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            phase.name.replace("_", " "),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        Box(
            modifier = Modifier.size(240.dp),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                progress = { if (totalSeconds > 0) progress.coerceIn(0f, 1f) else 1f },
                modifier = Modifier.fillMaxSize(),
                strokeWidth = 8.dp
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    timeFormatted,
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Light,
                    textAlign = TextAlign.Center
                )
                Text(
                    "${completedSessions} sesiones",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (!isRunning && !isPaused) {
                Button(onClick = { viewModel.start() }) {
                    Text("Iniciar")
                }
            } else {
                OutlinedButton(onClick = { viewModel.reset() }) {
                    Text("Reiniciar")
                }
                if (isPaused) {
                    Button(onClick = { viewModel.resume() }) {
                        Text("Reanudar")
                    }
                } else {
                    OutlinedButton(onClick = { viewModel.pause() }) {
                        Text("Pausa")
                    }
                }
            }
            TextButton(onClick = { viewModel.skip() }) {
                Text("Saltar", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(onClick = { showSettings = true }) {
            Text("Configuracion")
        }
    }
}

@Composable
private fun SettingsDialog(
    config: PomodoroConfig,
    onSave: (PomodoroConfig) -> Unit,
    onDismiss: () -> Unit
) {
    var focus by remember { mutableIntStateOf(config.focusDurationMinutes) }
    var shortBreak by remember { mutableIntStateOf(config.shortBreakMinutes) }
    var longBreak by remember { mutableIntStateOf(config.longBreakMinutes) }
    var sessions by remember { mutableIntStateOf(config.sessionsBeforeLongBreak) }
    var autoMode by remember { mutableStateOf(config.automaticMode) }
    var sound by remember { mutableStateOf(config.soundEnabled) }
    var vibration by remember { mutableStateOf(config.vibrationEnabled) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Configuracion Pomodoro") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = focus.toString(), onValueChange = { it.toIntOrNull()?.let { v -> focus = v.coerceIn(1, 120) } },
                    label = { Text("Foco (minutos)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = shortBreak.toString(), onValueChange = { it.toIntOrNull()?.let { v -> shortBreak = v.coerceIn(1, 60) } },
                    label = { Text("Descanso corto (min)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = longBreak.toString(), onValueChange = { it.toIntOrNull()?.let { v -> longBreak = v.coerceIn(1, 60) } },
                    label = { Text("Descanso largo (min)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = sessions.toString(), onValueChange = { it.toIntOrNull()?.let { v -> sessions = v.coerceIn(1, 10) } },
                    label = { Text("Sesiones antes de descanso largo") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Modo automatico", modifier = Modifier.weight(1f))
                    Switch(checked = autoMode, onCheckedChange = { autoMode = it })
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Sonido", modifier = Modifier.weight(1f))
                    Switch(checked = sound, onCheckedChange = { sound = it })
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Vibracion", modifier = Modifier.weight(1f))
                    Switch(checked = vibration, onCheckedChange = { vibration = it })
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(PomodoroConfig(focus, shortBreak, longBreak, sessions, autoMode, sound, vibration))
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}