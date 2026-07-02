package com.jeda.photobooth360.core.graphics

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File

object OverlayLoader {

    fun loadImageBitmap(
        context: Context,
        pathOrUri: String?
    ): ImageBitmap? {

        if (pathOrUri.isNullOrBlank()) return null

        return try {
            val inputStream = if (pathOrUri.startsWith("content://")) {
                context.contentResolver.openInputStream(Uri.parse(pathOrUri))
            } else {
                File(pathOrUri).inputStream()
            }

            inputStream.use {
                BitmapFactory.decodeStream(it)?.asImageBitmap()
            }

        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
