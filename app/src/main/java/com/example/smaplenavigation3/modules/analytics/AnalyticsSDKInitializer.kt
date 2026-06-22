package com.example.smaplenavigation3.modules.analytics

import android.app.Application
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.startup.Initializer

class AnalyticsSDKInitializer : Initializer<Unit> {

    override fun create(context: Context) {
        val currentProcess = getCurrentProcessName(context)
        val mainProcess = context.packageName
        Log.d("AnalyticsSDKInitializer", "Current process: $currentProcess, Main process: $mainProcess")
        // Ініціалізуємо SDK ТІЛЬКИ якщо ми знаходимося в головному UI-процесі
        if (currentProcess == mainProcess) {
            Log.d("AnalyticsSDKInitializer", "Initializing Analytics SDK in main process.")
            AnalyticManager.init(context)
        }
    }

    override fun dependencies(): List<Class<out Initializer<*>>> {
        return emptyList()
    }

    // Надійний спосіб отримання імені процесу без reflection та затримок
    private fun getCurrentProcessName(context: Context): String {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            Application.getProcessName()
        } else {
            // Фолбек для старих версій Android
            val pid = android.os.Process.myPid()
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as android.app.ActivityManager
            am.runningAppProcesses?.firstOrNull { it.pid == pid }?.processName ?: context.packageName
        }
    }
}