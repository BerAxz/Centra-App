package com.centra.app.feature.focus

import android.app.AppOpsManager
import android.app.Application
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FocusViewModel(application: Application) : AndroidViewModel(application) {

    private val _grayscaleActive = MutableStateFlow(isGrayscaleEnabled())
    val grayscaleActive: StateFlow<Boolean> = _grayscaleActive.asStateFlow()

    private val _studyModeActive = MutableStateFlow(isStudyModeEnabled())
    val studyModeActive: StateFlow<Boolean> = _studyModeActive.asStateFlow()

    fun toggleGrayscale(activate: Boolean) {
        val context = getApplication<Application>()
        try {
            Settings.Secure.putString(
                context.contentResolver,
                "accessibility_display_daltonizer_enabled",
                if (activate) "1" else "0"
            )
            if (activate) {
                Settings.Secure.putString(
                    context.contentResolver,
                    "accessibility_display_daltonizer",
                    "0"
                )
            }
            _grayscaleActive.value = activate
            val msg = if (activate) "Modo Blanco y Negro activado" else "Colores restaurados"
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        } catch (e: SecurityException) {
            Toast.makeText(
                context,
                "Ejecuta: adb shell pm grant com.centra.app android.permission.WRITE_SECURE_SETTINGS",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    fun toggleStudyMode(activate: Boolean) {
        val context = getApplication<Application>()
        if (activate) {
            if (!hasUsageStatsPermission(context)) {
                requestUsageStatsPermission(context)
                return
            }
            AppPreferences.setStudyModeActive(context, true)
            BlockerService.start(context)
            _studyModeActive.value = true
            Toast.makeText(context, "Modo Estudio activado", Toast.LENGTH_SHORT).show()
        } else {
            AppPreferences.setStudyModeActive(context, false)
            BlockerService.stop(context)
            _studyModeActive.value = false
            Toast.makeText(context, "Modo Estudio desactivado", Toast.LENGTH_SHORT).show()
        }
    }

    fun openAppSelector() {
        val context = getApplication<Application>()
        context.startActivity(
            Intent(context, AppListActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    private fun hasUsageStatsPermission(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        @Suppress("DEPRECATION")
        val mode = appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            android.os.Process.myUid(),
            context.packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    private fun requestUsageStatsPermission(context: Context) {
        Toast.makeText(context, "Activa el permiso de uso de apps para Centra", Toast.LENGTH_LONG).show()
        context.startActivity(
            Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    private fun isGrayscaleEnabled(): Boolean =
        Settings.Secure.getString(
            getApplication<Application>().contentResolver,
            "accessibility_display_daltonizer_enabled"
        ) == "1"

    private fun isStudyModeEnabled(): Boolean =
        AppPreferences.isStudyModeActive(getApplication())
}