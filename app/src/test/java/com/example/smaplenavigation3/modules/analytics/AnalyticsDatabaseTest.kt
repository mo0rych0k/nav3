package com.example.smaplenavigation3.modules.analytics

import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AnalyticsDatabaseTest {

    private lateinit var dbHelper: AnalyticsDatabaseHelper

    @Before
    fun setUp() {
        dbHelper = AnalyticsDatabaseHelper(ApplicationProvider.getApplicationContext())
    }

    @After
    fun tearDown() {
        dbHelper.close()
    }

    @Test
    fun testInsertAndGetAllEvents() {
        val timestamp = System.currentTimeMillis()
        val name1 = "test_event_1"
        val name2 = "test_event_2"

        val id1 = dbHelper.insertEvent(name1, timestamp)
        val id2 = dbHelper.insertEvent(name2, timestamp + 1000L)

        assert(id1 != -1L)
        assert(id2 != -1L)

        val events = dbHelper.getAllEvents()
        assertNotNull(events)
        assertEquals(2, events.size)

        assertEquals(name2, events[0].name)
        assertEquals(timestamp + 1000L, events[0].timestamp)

        assertEquals(name1, events[1].name)
        assertEquals(timestamp, events[1].timestamp)
    }
}
