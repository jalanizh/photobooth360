package com.jeda.processingengine.util

import android.util.Log

object EngineLogger {
    private const val TAG = "PhotoBooth360Engine"

    fun d(message: String) {
        Log.d(TAG, message)
    }

    fun w(message: String) {
        Log.w(TAG, message)
    }

    fun e(message: String, throwable: Throwable? = null) {
        Log.e(TAG, message, throwable)
    }
}
