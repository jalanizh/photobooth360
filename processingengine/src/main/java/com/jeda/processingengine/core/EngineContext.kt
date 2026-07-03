package com.jeda.processingengine.core

import android.content.Context
import java.io.File

class EngineContext(
    val androidContext: Context,
    val workingDirectory: File
) {
    init {
        if (!workingDirectory.exists()) {
            workingDirectory.mkdirs()
        }
    }
}
