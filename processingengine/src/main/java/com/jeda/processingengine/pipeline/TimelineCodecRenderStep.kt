package com.jeda.processingengine.pipeline

import com.jeda.processingengine.api.metadata.VideoMetadataReader
import com.jeda.processingengine.api.timeline.Timeline
import com.jeda.processingengine.api.timeline.TimelineRenderPlanner
import java.io.File
import kotlin.math.abs

class TimelineCodecRenderStep(
    private val timeline: Timeline
) {

    fun execute(
        inputFile: File,
        outputFile: File,
        onProgress: (Float) -> Unit,
        onSuccess: (File) -> Unit,
        onError: (String, Throwable?) -> Unit
    ) {
        try {
            val metadata = VideoMetadataReader().read(inputFile)
            val frameRate = metadata.frameRate.coerceIn(15, 30)
            val plan = TimelineRenderPlanner().buildPlan(timeline, frameRate)

            // Primera versión híbrida:
            // Decodifica todos los frames en orden original y mapea el más cercano por timestamp.
            // Todavía usa OES texture, no Bitmap, pero depende de mantener la última textura viva.
            // Sirve para validar arquitectura. La siguiente mejora será cache de FBO/textures.
            val decoderSurface = CodecDecoderSurface()
            val decoded = mutableListOf<TimelineTextureFrame>()

            TimelineCodecDecoder().decodeAllFrames(
                inputFile = inputFile,
                decoderSurface = decoderSurface,
                onFrameDecoded = { timeUs, textureId ->
                    decoded.add(
                        TimelineTextureFrame(
                            sourceTimeUs = timeUs,
                            textureId = textureId
                        )
                    )
                    onProgress((decoded.size % 100) / 100f * 0.2f)
                },
                onComplete = {
                    if (decoded.isEmpty()) {
                        decoderSurface.release()
                        onError("No se decodificaron frames", null)
                        return@decodeAllFrames
                    }

                    val encoder = TimelineTextureEncoder()
                    val success = encoder.encode(
                        outputFile = outputFile,
                        plan = plan,
                        width = metadata.width,
                        height = metadata.height,
                        bitRate = if (metadata.bitRate > 0) metadata.bitRate else 8_000_000,
                        onProgress = { p -> onProgress(0.2f + p * 0.8f) },
                        onError = onError,
                        frameProvider = { index ->
                            val targetTime = plan.frames[index].sourceTimeUs
                            decoded.minByOrNull { abs(it.sourceTimeUs - targetTime) }
                        }
                    )

                    decoderSurface.release()

                    if (success) {
                        onSuccess(outputFile)
                    }
                },
                onError = { message, throwable ->
                    decoderSurface.release()
                    onError(message, throwable)
                }
            )

        } catch (e: Exception) {
            onError(e.message ?: "Error en timeline codec render", e)
        }
    }
}
