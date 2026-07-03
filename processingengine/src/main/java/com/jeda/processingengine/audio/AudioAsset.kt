package com.jeda.processingengine.audio

import java.io.File

data class AudioAsset(
    val file: File,
    val loop: Boolean = true,
    val volume: Float = 1f
) {
    init {
        require(volume in 0f..1f) { "volume debe estar entre 0 y 1" }
    }
}
