package com.example.smaplenavigation3.modules.analytics

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import android.os.Message
import android.os.Messenger
import android.os.RemoteException
import android.util.Log

object AnalyticManager {

    var targetMessenger: Messenger? = null
    var isBound = false

    private val pendingEvents = mutableListOf<Bundle>()

    val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            targetMessenger = Messenger(service)
            isBound = true
            flushPendingEvents()
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            targetMessenger = null
            isBound = false
        }
    }

    fun init(context: Context){
        val intent = Intent(context, AnalyticService::class.java)
        context.bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
    }

    fun trackEvent(name: String) {
        val bundle = Bundle().apply {
            putString(AnalyticService.KEY_EVENT_NAME, name)
            putLong(AnalyticService.KEY_EVENT_TIMESTAMP, System.currentTimeMillis())
        }

        if (!isBound || targetMessenger == null) {
            synchronized(pendingEvents) {
                pendingEvents.add(bundle)
            }
            Log.d(TAG, "Service not ready. Event '$name' cached in memory.")
            return
        }

        sendToProcess(bundle)
    }

    private fun sendToProcess(bundle: Bundle) {
        try {
            val msg = Message.obtain(null, AnalyticService.MSG_LOG_EVENT).apply {
                data = bundle
            }
            this.targetMessenger?.send(msg)
        } catch (e: RemoteException) {
            Log.e(TAG, "Failed to send IPC request", e)
            // У разі збою (процес упав), повертаємо подію в буфер
            synchronized(pendingEvents) { pendingEvents.add(bundle) }
        }
    }

    private fun flushPendingEvents() {
        synchronized(pendingEvents) {
            val iterator = pendingEvents.iterator()
            while (iterator.hasNext()) {
                sendToProcess(iterator.next())
                iterator.remove()
            }
        }
    }
}

private const val TAG = "MyAnalyticsSDK"