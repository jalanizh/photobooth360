package com.jeda.processingengine.pipeline

import com.jeda.processingengine.decoder.FrameExtractor
import com.jeda.processingengine.encoder.BitmapVideoEncoder
import com.jeda.processingengine.util.EngineLogger
import java.io.File

class SlowMotionStep(
    private val frameIntervalMs: Long = 66L,
    private val frameRate: Int = 8,
    private val bitRate: Int = 8_000_000
) : PipelineStep {

    override val name: String = "SlowMotion"

    override fun execute(
        inputFile: File,
        outputFile: File,
        onProgress: (Float) -> Unit,
        onSuccess: (File) -> Unit,
        onError: (String, Throwable?) -> Unit
    ) {
        try {
            EngineLogger.d("SlowMotionStep iniciado: ${inputFile.absolutePath}")

            val frames = FrameExtractor().extractFrames(inputFile, frameIntervalMs)

            if (frames.isEmpty()) {
                onError("No se pudieron extraer frames para cámara lenta", null)
                return
            }

            val width = frames.first().width
            val height = frames.first().height

            BitmapVideoEncoder().encode(
                bitmaps = frames,
                outputFile = outputFile,
                width = width,
                height = height,
                frameRate = frameRate,
                bitRate = bitRate
            )

            frames.forEach { it.recycle() }

            onProgress(1f)
            onSuccess(outputFile)

        } catch (e: Exception) {
            EngineLogger.e("SlowMotionStep error", e)
            onError(e.message ?: "Error aplicando cámara lenta", e)
        }
    }
}