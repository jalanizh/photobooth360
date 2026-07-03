package com.jeda.processingengine.pipeline

import android.graphics.Bitmap
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.util.Log
import com.jeda.processingengine.api.timeline.TimelineRenderPlan
import java.io.File

class TimelineBitmapEncoder {

    fun encode(
        inputFile: File,
        outputFile: File,
        plan: TimelineRenderPlan,
        width: Int,
        height: Int,
        bitRate: Int = 8_000_000,
        onProgress: (Float) -> Unit,
        onError: (String, Throwable?) -> Unit,
        frameProvider: (frameIndex: Int) -> Bitmap?
    ): Boolean {
        return try {
            // Primera versión: usamos el encoder existente si ya tienes BitmapVideoEncoder.
            // Si no existe en processingengine, copia el BitmapVideoEncoder que tenías en app.
            val frames = mutableListOf<Bitmap>()

            plan.frames.forEachIndexed { index, _ ->
                val bitmap = frameProvider(index)
                if (bitmap != null) {
                    frames.add(bitmap)
                }

                onProgress(index.toFloat() / plan.frames.size.toFloat())
            }

            if (frames.isEmpty()) {
                onError("No se generaron frames para el timeline", null)
                return false
            }

            BitmapVideoEncoder().encode(
                bitmaps = frames,
                outputFile = outputFile,
                width = width,
                height = height,
                frameRate = plan.frameRate,
                bitRate = bitRate
            )

            frames.forEach { it.recycle() }

            onProgress(1f)
            true

        } catch (e: Exception) {
            Log.e("TimelineBitmapEncoder", "Error codificando timeline", e)
            onError(e.message ?: "Error codificando timeline", e)
            false
        }
    }
}