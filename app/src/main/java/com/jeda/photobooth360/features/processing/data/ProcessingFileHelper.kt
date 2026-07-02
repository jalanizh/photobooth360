package com.jeda.photobooth360.features.processing.data

import java.io.File

object ProcessingFileHelper {

    fun createTempVideoFile(
        baseFolder: File,
        name: String
    ): File {
        if (!baseFolder.exists()) {
            baseFolder.mkdirs()
        }

        return File(
            baseFolder,
            "${name}_${System.currentTimeMillis()}.mp4"
        )
    }
}

