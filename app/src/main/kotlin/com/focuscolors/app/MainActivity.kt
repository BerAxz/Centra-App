package com.focuscolors.app

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.focuscolors.app.ui.theme.AppFocusColorsTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppFocusColorsTheme {
                FocusColorsScreen(
                    onToggleGrayscale         = { activate -> toggleGrayscale(activate) },
                    onToggleStudyMode         = { activate -> toggleStudyMode(activate) },
                    onOpenAppSelector         = { openAppSelector() },
                    hasUsageStatsPermission   = { hasUsageStatsPermission() },
                    requestUsageStatsPermission = { requestUsageStatsPermission() }
                )
            }
        }
    }

    private fun toggleGrayscale(activate: Boolean) {
        try {
            Settings.Secure.putString(
                contentResolver,
                "accessibility_display_daltonizer_enabled",
                if (activate) "1" else "0"
            )
            if (activate) {
                Settings.Secure.putString(
                    contentResolver,
                    "accessibility_display_daltonizer",
                    "0"
                )
            }
            val msg = if (activate) "Modo Blanco y Negro activado" else "Colores restaurados"
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        } catch (e: SecurityException) {
            Toast.makeText(
                this,
                "Ejecuta: adb shell pm grant com.focuscolors.app android.permission.WRITE_SECURE_SETTINGS",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun toggleStudyMode(activate: Boolean) {
        if (activate) {
            if (!hasUsageStatsPermission()) {
                requestUsageStatsPermission()
                return
            }
            AppPreferences.setStudyModeActive(this, true)
            BlockerService.start(this)
            Toast.makeText(this, "Modo Estudio activado", Toast.LENGTH_SHORT).show()
        } else {
            AppPreferences.setStudyModeActive(this, false)
            BlockerService.stop(this)
            Toast.makeText(this, "Modo Estudio desactivado", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openAppSelector() {
        startActivity(Intent(this, AppListActivity::class.java))
    }

    private fun hasUsageStatsPermission(): Boolean {
        val appOps = getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        @Suppress("DEPRECATION")
        val mode = appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            android.os.Process.myUid(),
            packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    private fun requestUsageStatsPermission() {
        Toast.makeText(this, "Activa el permiso de uso de apps para FocusColors", Toast.LENGTH_LONG).show()
        startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
    }
}

@Composable
fun FocusColorsScreen(
    onToggleGrayscale: (Boolean) -> Unit,
    onToggleStudyMode: (Boolean) -> Unit,
    onOpenAppSelector: () -> Unit,
    hasUsageStatsPermission: () -> Boolean,
    requestUsageStatsPermission: () -> Unit
) {
    var isGrayscaleActive by remember { mutableStateOf(false) }
    var isStudyModeActive by remember { mutableStateOf(false) }

    val backgroundStart by animateColorAsState(
        targetValue = when {
            isStudyModeActive -> Color(0xFF0D1B2A)
            isGrayscaleActive -> Color(0xFF1A1A1A)
            else              -> Color(0xFF0F0C29)
        },
        animationSpec = tween(600), label = "bgStart"
    )
    val backgroundEnd by animateColorAsState(
        targetValue = when {
            isStudyModeActive -> Color(0xFF1B263B)
            isGrayscaleActive -> Color(0xFF3A3A3A)
            else              -> Color(0xFF302B63)
        },
        animationSpec = tween(600), label = "bgEnd"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(backgroundStart, backgroundEnd)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Text(
                text = when {
                    isStudyModeActive -> "Modo Estudio"
                    isGrayscaleActive -> "Blanco y Negro"
                    else              -> "FocusColors"
                },
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = when {
                    isStudyModeActive -> Color(0xFF38EF7D)
                    isGrayscaleActive -> Color(0xFFB0B0B0)
                    else              -> Color(0xFF6C63FF)
                },
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Text(
                text = "FocusColors",
                fontSize = 36.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center,
                letterSpacing = 1.5.sp
            )
            Text(
                text = "Controla tu atencion, controla tu tiempo",
                fontSize = 14.sp,
                color = Color(0xFFB0B0D0),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp, bottom = 36.dp)
            )

            StatusBadge(isGrayscale = isGrayscaleActive, isStudyMode = isStudyModeActive)

            Spacer(modifier = Modifier.height(36.dp))

            FocusButton(
                label = if (isGrayscaleActive) "Desactivar Blanco y Negro" else "Activar Blanco y Negro",
                isActive = isGrayscaleActive,
                activeColor = Color(0xFF4A4A6A),
                inactiveGradient = listOf(Color(0xFF6C63FF), Color(0xFF3F3D56)),
                onClick = {
                    isGrayscaleActive = !isGrayscaleActive
                    onToggleGrayscale(isGrayscaleActive)
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            FocusButton(
                label = if (isStudyModeActive) "Desactivar Modo Estudio" else "Activar Modo Estudio",
                isActive = isStudyModeActive,
                activeColor = Color(0xFF1A4A3A),
                inactiveGradient = listOf(Color(0xFF11998E), Color(0xFF38EF7D)),
                onClick = {
                    isStudyModeActive = !isStudyModeActive
                    onToggleStudyMode(isStudyModeActive)
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF1E1B3A))
                    .clickable { onOpenAppSelector() }
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Elegir apps a bloquear",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    Text(
                        "Configura que apps bloqueara el Modo Estudio",
                        fontSize = 12.sp,
                        color = Color(0xFF7070A0)
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            Text(
                text = "Algunos permisos requieren activacion manual en Ajustes",
                fontSize = 11.sp,
                color = Color(0xFF707090),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

@Composable
fun StatusBadge(isGrayscale: Boolean, isStudyMode: Boolean) {
    val text = when {
        isStudyMode && isGrayscale -> "Modo Estudio + B&N activos"
        isStudyMode -> "Modo Estudio activo"
        isGrayscale -> "Blanco y Negro activo"
        else -> "Todos los modos desactivados"
    }
    val color = when {
        isStudyMode -> Color(0xFF38EF7D)
        isGrayscale -> Color(0xFFB0B0B0)
        else -> Color(0xFF707090)
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Text(text = text, color = color, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun FocusButton(
    label: String,
    isActive: Boolean,
    activeColor: Color,
    inactiveGradient: List<Color>,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (isActive) 0.97f else 1f,
        animationSpec = tween(200), label = "btnScale"
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (isActive)
                    Brush.horizontalGradient(listOf(activeColor, activeColor))
                else
                    Brush.horizontalGradient(inactiveGradient)
            )
    ) {
        Button(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            elevation = ButtonDefaults.buttonElevation(0.dp),
            shape = RoundedCornerShape(20.dp)
        ) {
            Text(text = label, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun FocusColorsScreenPreview() {
    AppFocusColorsTheme {
        FocusColorsScreen(
            onToggleGrayscale = {},
            onToggleStudyMode = {},
            onOpenAppSelector = {},
            hasUsageStatsPermission = { false },
            requestUsageStatsPermission = {}
        )
    }
}