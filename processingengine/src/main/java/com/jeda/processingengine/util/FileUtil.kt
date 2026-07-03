package com.jeda.processingengine.util

import java.io.File

object FileUtil {
    fun createTempVideoFile(folder: File, prefix: String): File {
        if (!folder.exists()) folder.mkdirs()
        return File(folder, "${prefix}_${System.currentTimeMillis()}.mp4")
    }

    fun ensureParent(file: File) {
        file.parentFile?.let {
            if (!it.exists()) it.mkdirs()
        }
    }

    fun copy(input: File, output: File): File {
        ensureParent(output)
        input.copyTo(output, overwrite = true)
        return output
    }
}
