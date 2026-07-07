package com.jeda.processingengine.pipeline

import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import com.jeda.processingengine.util.EngineLogger
import java.io.File
import kotlin.math.abs

class BoomerangHalfSlowStep(
    private val frameRate: Int = 10,
    private val bitRate: Int = 4_000_000,
    private val slowFactor: Float = 0.5f
) : PipelineStep {

    override val name: String = "BoomerangHalfSlow"

    override fun execute(
        inputFile: File,
        outputFile: File,
        onProgress: (Float) -> Unit,
        onSuccess: (File) -> Unit,
        onError: (String, Throwable?) -> Unit
    ) {
        val retriever = MediaMetadataRetriever()

        try {
            EngineLogger.d("BoomerangHalfSlowStep iniciado: ${inputFile.absolutePath}")

            retriever.setDataSource(inputFile.absolutePath)

            val durationMs = retriever
                .extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull()
                ?: 0L

            if (durationMs <= 0L) {
                onError("No se pudo leer duración del video", null)
                return
            }

            val halfMs = durationMs / 2L

            val firstFrame = retriever.getFrameAtTime(
                0L,
                MediaMetadataRetriever.OPTION_CLOSEST
            )

            if (firstFrame == null) {
                onError("No se pudo leer el primer frame", null)
                return
            }

            val width = makeEven(firstFrame.width)
            val height = makeEven(firstFrame.height)
            firstFrame.recycle()

            val sourceTimesUs = mutableListOf<Long>()

            // 1) Primera mitad normal: 0 -> mitad
            appendSegment(
                output = sourceTimesUs,
                startMs = 0L,
                endMs = halfMs,
                speed = 1f
            )

            // 2) Segunda mitad cámara lenta: mitad -> final
            appendSegment(
                output = sourceTimesUs,
                startMs = halfMs,
                endMs = durationMs,
                speed = slowFactor
            )

            // 3) Segunda mitad reversa cámara lenta: final -> mitad
            appendSegment(
                output = sourceTimesUs,
                startMs = durationMs,
                endMs = halfMs,
                speed = slowFactor
            )

            // 4) Primera mitad reversa normal: mitad -> 0
            appendSegment(
                output = sourceTimesUs,
                startMs = halfMs,
                endMs = 0L,
                speed = 1f
            )

            if (sourceTimesUs.isEmpty()) {
                onError("No se generaron frames para boomerang", null)
                return
            }

            StreamingBitmapVideoEncoder().encode(
                outputFile = outputFile,
                width = width,
                height = height,
                frameRate = frameRate,
                bitRate = bitRate,
                frameCount = sourceTimesUs.size,
                onProgress = onProgress,
                onError = onError,
                frameProvider = { index ->
                    val timeUs = sourceTimesUs[index]

                    val bitmap = retriever.getFrameAtTime(
                        timeUs,
                        MediaMetadataRetriever.OPTION_CLOSEST
                    ) ?: return@encode null

                    if (bitmap.width == width && bitmap.height == height) {
                        bitmap
                    } else {
                        val scaled = Bitmap.createScaledBitmap(
                            bitmap,
                            width,
                            height,
                            true
                        )
                        bitmap.recycle()
                        scaled
                    }
                }
            ).also { success ->
                if (success) {
                    EngineLogger.d("BoomerangHalfSlow listo: ${outputFile.absolutePath}")
                    onSuccess(outputFile)
                }
            }

        } catch (e: Exception) {
            EngineLogger.e("BoomerangHalfSlowStep error", e)
            onError(e.message ?: "Error creando boomerang half slow", e)
        } finally {
            retriever.release()
        }
    }

    private fun appendSegment(
        output: MutableList<Long>,
        startMs: Long,
        endMs: Long,
        speed: Float
    ) {
        val safeSpeed = if (speed <= 0f) 1f else speed
        val segmentDurationMs = abs(endMs - startMs)
        val outputDurationMs = (segmentDurationMs / safeSpeed).toLong()

        val totalFrames = ((outputDurationMs * frameRate) / 1000L)
            .toInt()
            .coerceAtLeast(1)

        for (i in 0 until totalFrames) {
            val progress =
                if (totalFrames <= 1) 0f
                else i.toFloat() / (totalFrames - 1).toFloat()

            val sourceMs = startMs + ((endMs - startMs) * progress).toLong()
            output.add(sourceMs.coerceAtLeast(0L) * 1000L)
        }
    }

    private fun makeEven(value: Int): Int {
        return if (value % 2 == 0) value else value - 1
    }
}