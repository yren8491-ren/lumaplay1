package com.lumaplay

import android.app.Application
import com.lumaplay.data.AppSettings
import com.lumaplay.data.EmbyClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class LumaPlayApp : Application() {
    val appScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    lateinit var settings: AppSettings
        private set
    lateinit var emby: EmbyClient
        private set
    override fun onCreate() {
        super.onCreate()
        settings = AppSettings(this)
        emby = EmbyClient(settings)
        appScope.launch { settings.ensureLoaded() }
    }
}