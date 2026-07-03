package com.jeda.processingengine.api

import java.io.File

/**
 * Background music configuration.
 *
 * The current engine replaces the original camera audio with this track when
 * [removeOriginalAudio] is true.
 */
data class VideoMusic(
    val file: File,
    val loop: Boolean = true,
    val removeOriginalAudio: Boolean = true
)
