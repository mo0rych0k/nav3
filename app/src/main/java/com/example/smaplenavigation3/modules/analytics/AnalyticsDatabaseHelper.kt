package com.example.smaplenavigation3.modules.analytics

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log

class AnalyticsDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "analytics.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_NAME = "events"
        private const val COLUMN_ID = "id"
        private const val COLUMN_NAME = "name"
        private const val COLUMN_TIMESTAMP = "timestamp"
        private const val TAG = "AnalyticsDB"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTableQuery = """
            CREATE TABLE $TABLE_NAME (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_NAME TEXT NOT NULL,
                $COLUMN_TIMESTAMP INTEGER NOT NULL
            )
        """.trimIndent()
        db.execSQL(createTableQuery)
        Log.d(TAG, "Database table created")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    fun insertEvent(name: String, timestamp: Long): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_NAME, name)
            put(COLUMN_TIMESTAMP, timestamp)
        }
        val id = db.insert(TABLE_NAME, null, values)
        Log.d(TAG, "Inserted event '$name' at $timestamp with ID $id")
        return id
    }

    fun getAllEvents(): List<AnalyticsEvent> {
        val events = mutableListOf<AnalyticsEvent>()
        val db = readableDatabase
        val cursor = db.query(TABLE_NAME, null, null, null, null, null, "$COLUMN_TIMESTAMP DESC")
        cursor.use {
            if (it.moveToFirst()) {
                val nameIndex = it.getColumnIndexOrThrow(COLUMN_NAME)
                val timestampIndex = it.getColumnIndexOrThrow(COLUMN_TIMESTAMP)
                do {
                    events.add(
                        AnalyticsEvent(
                            name = it.getString(nameIndex),
                            timestamp = it.getLong(timestampIndex)
                        )
                    )
                } while (it.moveToNext())
            }
        }
        return events
    }
}

data class AnalyticsEvent(val name: String, val timestamp: Long)
