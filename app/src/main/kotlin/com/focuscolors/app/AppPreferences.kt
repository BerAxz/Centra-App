package com.focuscolors.app

import android.content.Context
import android.content.SharedPreferences

/**
 * Gestiona el almacenamiento local de las apps bloqueadas y el estado
 * del Modo Estudio usando SharedPreferences.
 */
object AppPreferences {

    private const val PREFS_NAME      = "focus_colors_prefs"
    private const val KEY_BLOCKED     = "blocked_apps"
    private const val KEY_STUDY_MODE  = "study_mode_active"

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // ── Apps bloqueadas ───────────────────────────────────────────────────────

    fun getBlockedApps(context: Context): Set<String> =
        prefs(context).getStringSet(KEY_BLOCKED, emptySet()) ?: emptySet()

    fun setBlockedApps(context: Context, packages: Set<String>) {
        prefs(context).edit().putStringSet(KEY_BLOCKED, packages).apply()
    }

    fun isBlocked(context: Context, packageName: String): Boolean =
        getBlockedApps(context).contains(packageName)

    // ── Estado del Modo Estudio ───────────────────────────────────────────────

    fun isStudyModeActive(context: Context): Boolean =
        prefs(context).getBoolean(KEY_STUDY_MODE, false)

    fun setStudyModeActive(context: Context, active: Boolean) {
        prefs(context).edit().putBoolean(KEY_STUDY_MODE, active).apply()
    }
}
