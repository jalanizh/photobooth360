package com.jeda.photobooth360.core.utils

import android.content.Context
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object FileUtils {

    fun createVideoFile(
        context: Context
    ): File {

        val folder = File(

            context.getExternalFilesDir(null),

            "Videos"

        )

        if (!folder.exists()) {

            folder.mkdirs()

        }

        val fileName = SimpleDateFormat(

            "yyyyMMdd_HHmmss",

            Locale.getDefault()

        ).format(Date())

        return File(

            folder,

            "VIDEO_$fileName.mp4"

        )

    }

}