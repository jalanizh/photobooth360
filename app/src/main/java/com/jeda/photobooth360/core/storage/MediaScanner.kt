package com.jeda.photobooth360.core.storage

import android.content.Context
import android.media.MediaScannerConnection
import android.net.Uri
import java.io.File

object MediaScanner {

    fun scanFile(
        context: Context,
        file: File,
        onCompleted: ((Uri?) -> Unit)? = null
    ) {

        MediaScannerConnection.scanFile(
            context,
            arrayOf(file.absolutePath),
            arrayOf("video/mp4")
        ) { _, uri ->

            onCompleted?.invoke(uri)

        }

    }

}
