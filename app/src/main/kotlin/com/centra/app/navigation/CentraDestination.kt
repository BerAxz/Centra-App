package com.centra.app.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Timer
import androidx.compose.ui.graphics.vector.ImageVector

enum class CentraDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    Agenda("agenda", "Agenda", Icons.Filled.DateRange),
    Pomodoro("pomodoro", "Pomodoro", Icons.Filled.Timer),
    Focus("focus", "Focus", Icons.Filled.Lock)
}