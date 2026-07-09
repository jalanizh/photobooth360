package com.jeda.photobooth360.features.event.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class EventDatabaseHelper(
    context: Context
) : SQLiteOpenHelper(
    context,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE events (
                id TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                createdAt INTEGER NOT NULL,
                recordingSeconds INTEGER NOT NULL,
                overlayImage TEXT,
                musicFile TEXT,
                boomerang INTEGER NOT NULL,
                slowMotion INTEGER NOT NULL,
                reverse INTEGER NOT NULL,
                speedFactor REAL NOT NULL,
                cameraFront INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        db.execSQL("DROP TABLE IF EXISTS events")
        onCreate(db)
    }

    companion object {
        private const val DATABASE_NAME = "photobooth360.db"
        private const val DATABASE_VERSION = 1
    }
}