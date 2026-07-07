package com.jeda.processingengine.pipeline

import android.graphics.Bitmap
import com.jeda.processingengine.decoder.FrameExtractor
import com.jeda.processingengine.encoder.BitmapVideoEncoder
import com.jeda.processingengine.util.EngineLogger
import java.io.File

class BoomerangFrameStep(
    private val frameIntervalMs: Long = 100L,
    private val frameRate: Int = 10,
    private val bitRate: Int = 4_000_000,
    private val maxWidth: Int = 720,
    private val maxHeight: Int = 1280
) : PipelineStep {

    override val name: String = "BoomerangFrame"

    override fun execute(
        inputFile: File,
        outputFile: File,
        onProgress: (Float) -> Unit,
        onSuccess: (File) -> Unit,
        onError: (String, Throwable?) -> Unit
    ) {
        try {
            EngineLogger.d("BoomerangFrameStep iniciado: ${inputFile.absolutePath}")

            val frames = FrameExtractor().extractFrames(
                videoFile = inputFile,
                frameIntervalMs = frameIntervalMs
            )

            if (frames.size < 4) {
                onError("No hay suficientes frames para crear boomerang", null)
                return
            }

            val middle = frames.size / 2

            val firstHalf = frames.subList(0, middle)
            val secondHalf = frames.subList(middle, frames.size)

            val outputFrames = mutableListOf<Bitmap>()

            // 1. Primera mitad normal
            outputFrames.addAll(firstHalf)

            // 2. Segunda mitad cámara lenta
            secondHalf.forEach { frame ->
                outputFrames.add(frame)
                outputFrames.add(frame)
            }

            // 3. Segunda mitad reversa cámara lenta
            secondHalf.asReversed().forEach { frame ->
                outputFrames.add(frame)
                outputFrames.add(frame)
            }

            // 4. Primera mitad reversa normal
            outputFrames.addAll(firstHalf.asReversed())

            val first = frames.first()

            val width = makeEven(first.width.coerceAtMost(maxWidth))
            val height = makeEven(first.height.coerceAtMost(maxHeight))

            BitmapVideoEncoder().encode(
                bitmaps = outputFrames,
                outputFile = outputFile,
                width = width,
                height = height,
                frameRate = frameRate,
                bitRate = bitRate
            )

            frames.forEach { bitmap ->
                if (!bitmap.isRecycled) {
                    bitmap.recycle()
                }
            }

            onProgress(1f)
            onSuccess(outputFile)

        } catch (e: Exception) {
            EngineLogger.e("BoomerangFrameStep error", e)
            onError(e.message ?: "Error creando boomerang por frames", e)
        }
    }

    private fun makeEven(value: Int): Int {
        return if (value % 2 == 0) value else value - 1
    }
}