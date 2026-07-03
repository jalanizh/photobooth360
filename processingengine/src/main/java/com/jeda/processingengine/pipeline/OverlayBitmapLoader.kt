package com.jeda.processingengine.pipeline

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.File

class OverlayBitmapLoader {

    fun load(path: String?): Bitmap? {
        if (path.isNullOrBlank()) return null

        return try {
            val file = File(path)
            if (!file.exists()) return null
            BitmapFactory.decodeFile(file.absolutePath)
        } catch (e: Exception) {
            null
        }
    }
}
