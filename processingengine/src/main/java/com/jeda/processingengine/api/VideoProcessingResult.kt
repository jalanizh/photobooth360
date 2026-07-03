package com.jeda.processingengine.api

import java.io.File

/** Successful processing result. */
data class VideoProcessingResult(
    val outputFile: File,
    val elapsedMs: Long
)
