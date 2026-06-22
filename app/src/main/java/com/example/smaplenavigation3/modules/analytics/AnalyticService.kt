package com.example.smaplenavigation3.modules.analytics

import android.app.Service
import android.content.Intent
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.os.Process.THREAD_PRIORITY_BACKGROUND
import android.os.Process.myPid
import android.util.Log

class AnalyticService: Service() {
    companion object {
        const val MSG_LOG_EVENT = 101
        const val KEY_EVENT_NAME = "extra_event_name"
        const val KEY_EVENT_TIMESTAMP = "extra_timestamp"
        private const val TAG = "AnalyticsService"
    }

    private lateinit var serviceLooper: Looper
    private lateinit var serviceHandler: AnalyticsCommandHandler
    private lateinit var messenger: Messenger
    private lateinit var dbHelper: AnalyticsDatabaseHelper

    private class AnalyticsCommandHandler(looper: Looper, private val dbHelper: AnalyticsDatabaseHelper) : Handler(looper) {
        override fun handleMessage(msg: Message) {
            when (msg.what) {
                MSG_LOG_EVENT -> {
                    val data = msg.data ?: return
                    val eventName = data.getString(KEY_EVENT_NAME) ?: "unknown"
                    val timestamp = data.getLong(KEY_EVENT_TIMESTAMP, 0)

                    // ТОЧКА ТЕСТУВАННЯ: перевірка PID
                    Log.d(TAG, "Process [${myPid()}] received: $eventName ($timestamp)")

                    // Логіка SDK: запис у локальну БД SQLite / Room
                    dbHelper.insertEvent(eventName, timestamp)
                }
                else -> super.handleMessage(msg)
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        dbHelper = AnalyticsDatabaseHelper(applicationContext)
        // Створюємо виділений HandlerThread для ізоляції обчислень
        val thread = HandlerThread("SDK_Analytics_Thread", THREAD_PRIORITY_BACKGROUND)
        thread.start()

        serviceLooper = thread.looper
        serviceHandler = AnalyticsCommandHandler(serviceLooper, dbHelper)
        // Передаємо лоопер фонового потоку в Messenger
        messenger = Messenger(serviceHandler)
    }

    override fun onBind(intent: Intent?): IBinder? {
        return messenger.binder
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceLooper.quit()
    }

}