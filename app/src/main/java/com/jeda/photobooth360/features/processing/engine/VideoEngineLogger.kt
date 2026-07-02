package com.jeda.photobooth360.features.processing.engine

import android.util.Log

object VideoEngineLogger {

    private const val TAG = "PhotoBooth360Engine"

    fun d(message: String) {
        Log.d(TAG, message)
    }

    fun e(message: String, throwable: Throwable? = null) {
        Log.e(TAG, message, throwable)
    }
}