package com.jeda.processingengine.pipeline

import com.jeda.processingengine.api.timeline.Timeline
import java.io.File

class TimelineCompositionStep(
    private val timeline: Timeline
) {
    fun execute(
        inputFile: File,
        outputFile: File,
        onProgress: (Float) -> Unit,
        onSuccess: (File) -> Unit,
        onError: (String, Throwable?) -> Unit
    ) {
        TimelineCodecPipelineStep(
            timeline = timeline,
            config = TimelineRenderConfig(
                mode = TimelinePipelineMode.CODEC_TEXTURE,
                frameRate = 24,
                maxWidth = 720,
                maxHeight = 1280,
                bitRate = 6_000_000
            )
        ).execute(
            inputFile = inputFile,
            outputFile = outputFile,
            onProgress = onProgress,
            onSuccess = onSuccess,
            onError = onError
        )
    }
}
