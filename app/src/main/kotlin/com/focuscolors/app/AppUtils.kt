package com.focuscolors.app

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager

data class AppInfo(
    val packageName: String,
    val label: String,
    val icon: android.graphics.drawable.Drawable
)

object AppUtils {

    fun getInstalledUserApps(context: Context): List<AppInfo> {
        val pm = context.packageManager

        val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        @Suppress("DEPRECATION")
        val launcherPackages = pm.queryIntentActivities(launcherIntent, PackageManager.MATCH_ALL)
            .map { it.activityInfo.packageName }
            .toSet()

        val packagesToShow = if (launcherPackages.size > 3) {
            launcherPackages
        } else {
            pm.getInstalledApplications(PackageManager.GET_META_DATA)
                .filter { appInfo ->
                    (appInfo.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) == 0 ||
                    (appInfo.flags and android.content.pm.ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
                }
                .map { it.packageName }
                .toSet()
        }

        return packagesToShow
            .filter { it != context.packageName }
            .mapNotNull { pkg ->
                try {
                    val info = pm.getApplicationInfo(pkg, 0)
                    AppInfo(
                        packageName = pkg,
                        label       = pm.getApplicationLabel(info).toString(),
                        icon        = pm.getApplicationIcon(info)
                    )
                } catch (e: PackageManager.NameNotFoundException) {
                    null
                }
            }
            .sortedBy { it.label.lowercase() }
    }

    fun getForegroundApp(context: Context): String? {
        return try {
            val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
            val now = System.currentTimeMillis()
            val events = usm.queryEvents(now - 6_000L, now)
            val event = UsageEvents.Event()
            var lastForeground: String? = null

            while (events.hasNextEvent()) {
                events.getNextEvent(event)
                @Suppress("DEPRECATION")
                val foregroundType = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q)
                    UsageEvents.Event.ACTIVITY_RESUMED
                else
                    UsageEvents.Event.MOVE_TO_FOREGROUND

                if (event.eventType == foregroundType) {
                    lastForeground = event.packageName
                }
            }
            lastForeground
        } catch (e: Exception) {
            null
        }
    }
}