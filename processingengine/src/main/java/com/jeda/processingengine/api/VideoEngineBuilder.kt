package com.jeda.processingengine.api

import android.content.Context
import java.io.File

class VideoEngineBuilder(
    private val context: Context
) {
    private var workingDirectory: File = File(context.cacheDir, "processing-engine")

    fun workingDirectory(folder: File): VideoEngineBuilder {
        workingDirectory = folder
        return this
    }

    fun build(): VideoEngine {
        return VideoEngine(
            context = context,
            workingDirectory = workingDirectory
        )
    }
}
