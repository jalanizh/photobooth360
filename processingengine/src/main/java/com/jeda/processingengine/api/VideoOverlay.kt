package com.jeda.processingengine.api

import java.io.File

/**
 * PNG overlay configuration.
 *
 * [file] must be a real file path that the engine can read, not a content:// Uri.
 */
data class VideoOverlay(
    val file: File,
    val alpha: Float = 1f,
    val fillFrame: Boolean = true
) {
    init {
        require(alpha in 0f..1f) { "alpha debe estar entre 0 y 1" }
    }
}
