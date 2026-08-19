package com.focuscolors.app

import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.focuscolors.app.ui.theme.AppFocusColorsTheme

/**
 * Pantalla para seleccionar qué apps bloquear durante el Modo Estudio.
 */
class AppListActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val installedApps = AppUtils.getInstalledUserApps(this)
        val initialBlocked = AppPreferences.getBlockedApps(this)

        setContent {
            AppFocusColorsTheme {
                AppListScreen(
                    apps           = installedApps,
                    initialBlocked = initialBlocked,
                    onSave = { selected ->
                        AppPreferences.setBlockedApps(this, selected)
                        finish()
                    },
                    onBack = { finish() }
                )
            }
        }
    }
}

// ─── Pantalla de lista ────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppListScreen(
    apps: List<AppInfo>,
    initialBlocked: Set<String>,
    onSave: (Set<String>) -> Unit,
    onBack: () -> Unit
) {
    var selectedApps by remember { mutableStateOf(initialBlocked.toMutableSet()) }
    var searchQuery  by remember { mutableStateOf("") }

    val filteredApps = remember(searchQuery, apps) {
        if (searchQuery.isBlank()) apps
        else apps.filter { it.label.contains(searchQuery, ignoreCase = true) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0F0C29), Color(0xFF1B1540))
                )
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            // ── Top bar ───────────────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1A1640))
                    .padding(top = 48.dp, start = 20.dp, end = 20.dp, bottom = 16.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Atras",
                            fontSize = 15.sp,
                            color = Color(0xFF9090C0),
                            modifier = Modifier
                                .clickable { onBack() }
                                .padding(end = 12.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Apps a Bloquear",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "${selectedApps.size} apps seleccionadas",
                                fontSize = 13.sp,
                                color = Color(0xFF6C63FF)
                            )
                        }
                        // Botón guardar
                        Button(
                            onClick = { onSave(selectedApps.toSet()) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF6C63FF)
                            ),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
                        ) {
                            Text("Guardar", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // ── Barra de búsqueda ─────────────────────────────────────
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text("Buscar app…", color = Color(0xFF606080))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor   = Color(0xFF6C63FF),
                            unfocusedBorderColor = Color(0xFF3A3A5A),
                            focusedTextColor     = Color.White,
                            unfocusedTextColor   = Color.White,
                            cursorColor          = Color(0xFF6C63FF)
                        ),
                        singleLine = true
                    )
                }
            }

            // ── Lista de apps ─────────────────────────────────────────────────
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredApps, key = { it.packageName }) { app ->
                    val isSelected = selectedApps.contains(app.packageName)
                    AppItem(
                        app        = app,
                        isSelected = isSelected,
                        onClick = {
                            selectedApps = selectedApps.toMutableSet().apply {
                                if (isSelected) remove(app.packageName)
                                else add(app.packageName)
                            }
                        }
                    )
                }
            }
        }
    }
}

// ─── Item de app ─────────────────────────────────────────────────────────────
@Composable
fun AppItem(app: AppInfo, isSelected: Boolean, onClick: () -> Unit) {
    val bgColor = if (isSelected)
        Color(0xFF6C63FF).copy(alpha = 0.18f)
    else
        Color(0xFF1E1B40).copy(alpha = 0.7f)

    val borderColor = if (isSelected) Color(0xFF6C63FF) else Color.Transparent

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Ícono de la app
        val bitmap = remember(app.packageName) {
            app.icon.toBitmap(72, 72).asImageBitmap()
        }
        Image(
            bitmap = bitmap,
            contentDescription = app.label,
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
        )

        Spacer(modifier = Modifier.width(14.dp))

        // Nombre
        Text(
            text = app.label,
            fontSize = 15.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isSelected) Color.White else Color(0xFFCCCCDD),
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.width(12.dp))

        // Checkbox visual
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(
                    if (isSelected) Color(0xFF6C63FF) else Color(0xFF2A2860)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isSelected) {
                Text("✓", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
