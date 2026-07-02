package com.jeda.photobooth360.features.processing.data

import java.io.File

interface VideoStepProcessor {
    fun process(
        inputVideo: File,
        outputVideo: File,
        onSuccess: (File) -> Unit,
        onError: (String) -> Unit
    )
}