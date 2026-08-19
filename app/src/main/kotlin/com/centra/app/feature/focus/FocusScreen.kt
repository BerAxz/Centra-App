package com.centra.app.feature.focus

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun FocusRoute(viewModel: FocusViewModel = viewModel()) {
    val grayscaleActive by viewModel.grayscaleActive.collectAsState()
    val studyModeActive by viewModel.studyModeActive.collectAsState()

    FocusScreen(
        isGrayscaleActive = grayscaleActive,
        isStudyModeActive = studyModeActive,
        onToggleGrayscale = viewModel::toggleGrayscale,
        onToggleStudyMode = viewModel::toggleStudyMode,
        onOpenAppSelector = viewModel::openAppSelector
    )
}

@Composable
fun FocusScreen(
    isGrayscaleActive: Boolean,
    isStudyModeActive: Boolean,
    onToggleGrayscale: (Boolean) -> Unit,
    onToggleStudyMode: (Boolean) -> Unit,
    onOpenAppSelector: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Focus",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        SettingToggle(
            title = "Blanco y negro",
            subtitle = "Convierte la pantalla a escala de grises",
            checked = isGrayscaleActive,
            onCheckedChange = onToggleGrayscale
        )

        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

        SettingToggle(
            title = "Modo Estudio",
            subtitle = "Bloquea las apps seleccionadas",
            checked = isStudyModeActive,
            onCheckedChange = onToggleStudyMode
        )

        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenAppSelector() }
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Apps,
                contentDescription = null,
                modifier = Modifier.padding(end = 16.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Elegir apps a bloquear",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    "Configura que apps bloqueara el Modo Estudio",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = "Algunos permisos requieren activacion manual en Ajustes",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}

@Composable
private fun SettingToggle(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}