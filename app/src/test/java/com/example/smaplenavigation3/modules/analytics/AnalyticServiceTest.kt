package com.example.smaplenavigation3.modules.analytics

import android.content.Intent
import android.os.Bundle
import android.os.Message
import android.os.Messenger
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AnalyticServiceTest {

    @Test
    fun testAnalyticServiceReceivesEventAndSavesToDb() {
        val controller = Robolectric.buildService(AnalyticService::class.java)
        val service = controller.create().get()

        val binder = service.onBind(Intent())
        assertNotNull(binder)

        val messenger = Messenger(binder)
        val dbHelper = AnalyticsDatabaseHelper(ApplicationProvider.getApplicationContext())

        // Clear existing events
        dbHelper.writableDatabase.execSQL("DELETE FROM events")

        val eventName = "test_service_event"
        val timestamp = 123456789L

        val bundle = Bundle().apply {
            putString(AnalyticService.KEY_EVENT_NAME, eventName)
            putLong(AnalyticService.KEY_EVENT_TIMESTAMP, timestamp)
        }

        val message = Message.obtain(null, AnalyticService.MSG_LOG_EVENT).apply {
            data = bundle
        }

        messenger.send(message)

        val looper = shadowOf(service.mainLooper)
        looper.idle()

        var events = emptyList<AnalyticsEvent>()
        for (i in 1..20) {
            events = dbHelper.getAllEvents()
            if (events.isNotEmpty()) break
            Thread.sleep(50)
        }

        assertEquals(1, events.size)
        assertEquals(eventName, events[0].name)
        assertEquals(timestamp, events[0].timestamp)

        controller.destroy()
    }
}
