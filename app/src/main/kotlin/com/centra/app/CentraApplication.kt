package com.centra.app

import android.app.Application
import com.centra.app.core.di.AppContainer

open class CentraApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        com.centra.app.core.notification.NotificationScheduler.createChannel(this)
    }
}