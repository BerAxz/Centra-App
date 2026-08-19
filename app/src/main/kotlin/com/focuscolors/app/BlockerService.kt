package com.focuscolors.app

import android.app.ActivityManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat

class BlockerService : Service() {

    companion object {
        const val CHANNEL_ID       = "focus_blocker_channel"
        const val NOTIF_ID         = 1001
        const val ACTION_START     = "START_BLOCKER"
        const val ACTION_STOP      = "STOP_BLOCKER"
        private const val POLL_MS  = 200L

        fun start(context: Context) {
            context.startForegroundService(
                Intent(context, BlockerService::class.java).apply { action = ACTION_START }
            )
        }

        fun stop(context: Context) {
            context.startService(
                Intent(context, BlockerService::class.java).apply { action = ACTION_STOP }
            )
        }
    }

    private val handler  = Handler(Looper.getMainLooper())
    private var isRunning = false
    private var lastBlockedPackage: String? = null

    private val monitorRunnable = object : Runnable {
        override fun run() {
            if (!isRunning) return

            val foreground = AppUtils.getForegroundApp(this@BlockerService)

            if (foreground != null &&
                foreground != packageName &&
                foreground != "com.focuscolors.app" &&
                !foreground.startsWith("com.android.launcher") &&
                !foreground.startsWith("com.google.android.apps.nexuslauncher") &&
                AppPreferences.isBlocked(this@BlockerService, foreground)
            ) {
                if (foreground != lastBlockedPackage) {
                    lastBlockedPackage = foreground
                    launchBlocker(foreground)
                }
            } else {
                if (foreground != lastBlockedPackage) {
                    lastBlockedPackage = null
                }
            }

            handler.postDelayed(this, POLL_MS)
        }
    }

    private val persistentCheckRunnable = object : Runnable {
        override fun run() {
            if (!isRunning) return
            val blocked = lastBlockedPackage ?: return
            val foreground = AppUtils.getForegroundApp(this@BlockerService)
            if (foreground == blocked) {
                launchBlocker(blocked)
            }
            handler.postDelayed(this, 1000L)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> startMonitoring()
            ACTION_STOP  -> stopMonitoring()
            null -> {
                if (AppPreferences.isStudyModeActive(this)) {
                    startMonitoring()
                } else {
                    stopSelf()
                }
            }
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        isRunning = false
        handler.removeCallbacks(monitorRunnable)
        handler.removeCallbacks(persistentCheckRunnable)
        super.onDestroy()
    }

    private fun startMonitoring() {
        createNotificationChannel()
        startForeground(NOTIF_ID, buildNotification())
        if (!isRunning) {
            isRunning = true
            handler.post(monitorRunnable)
            handler.post(persistentCheckRunnable)
        }
    }

    private fun stopMonitoring() {
        isRunning = false
        lastBlockedPackage = null
        handler.removeCallbacks(monitorRunnable)
        handler.removeCallbacks(persistentCheckRunnable)
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun launchBlocker(blockedPackage: String) {
        goHome()
        killBackgroundApp(blockedPackage)

        handler.postDelayed({
            val intent = Intent(this, BlockerOverlayActivity::class.java).apply {
                putExtra(BlockerOverlayActivity.EXTRA_BLOCKED_PACKAGE, blockedPackage)
                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK        or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP       or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP      or
                    Intent.FLAG_ACTIVITY_NO_ANIMATION    or
                    Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS
                )
            }
            startActivity(intent)
        }, 150L)
    }

    private fun goHome() {
        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }
        startActivity(homeIntent)
    }

    private fun killBackgroundApp(packageName: String) {
        try {
            val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            am.killBackgroundProcesses(packageName)
        } catch (_: Exception) {
        }
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Modo Estudio Activo",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "FocusColors esta monitoreando apps bloqueadas"
            setShowBadge(false)
        }
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun buildNotification(): Notification {
        val openIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Modo Estudio activo")
            .setContentText("Toca para abrir FocusColors")
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setContentIntent(openIntent)
            .setOngoing(true)
            .setSilent(true)
            .build()
    }
}