package com.jeda.processingengine.api

import java.io.File

/** Request passed from the app to the engine. */
data class VideoProcessingRequest(
    val inputFile: File,
    val outputFile: File,
    val config: VideoEngineConfig
) {
    init {
        require(inputFile.exists()) { "inputFile no existe: ${inputFile.absolutePath}" }
        require(inputFile.isFile) { "inputFile no es archivo: ${inputFile.absolutePath}" }
    }
}
