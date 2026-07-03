package com.jeda.processingengine.pipeline

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.annotation.OptIn
import androidx.media3.common.Effect
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.SpeedChangeEffect
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Transformer
import com.jeda.processingengine.api.timeline.TimelineClip
import com.jeda.processingengine.api.timeline.TimelineDirection
import com.jeda.processingengine.util.FileUtil
import java.io.File

class TimelineClipStep(
    private val context: Context,
    private val looper: Looper
) {

    @OptIn(UnstableApi::class)
    fun execute(
        inputFile: File,
        clip: TimelineClip,
        outputFile: File,
        onSuccess: (File) -> Unit,
        onError: (String, Throwable?) -> Unit
    ) {
        Handler(looper).post {
            try {
                val tempFolder = outputFile.parentFile ?: context.cacheDir

                val forwardOutput =
                    if (clip.direction == TimelineDirection.REVERSE) {
                        FileUtil.createTempVideoFile(tempFolder, "clip_forward")
                    } else {
                        outputFile
                    }

                exportForwardClip(
                    inputFile = inputFile,
                    clip = clip,
                    outputFile = forwardOutput,
                    onSuccess = { forwardFile ->

                        if (clip.direction == TimelineDirection.REVERSE) {
                            ReverseStep().execute(
                                inputFile = forwardFile,
                                outputFile = outputFile,
                                onProgress = {},
                                onSuccess = onSuccess,
                                onError = onError
                            )
                        } else {
                            onSuccess(forwardFile)
                        }

                    },
                    onError = onError
                )

            } catch (e: Exception) {
                onError(e.message ?: "Error procesando clip", e)
            }
        }
    }

    @OptIn(UnstableApi::class)
    private fun exportForwardClip(
        inputFile: File,
        clip: TimelineClip,
        outputFile: File,
        onSuccess: (File) -> Unit,
        onError: (String, Throwable?) -> Unit
    ) {
        try {
            val startMs = minOf(clip.startMs, clip.endMs)
            val endMs = maxOf(clip.startMs, clip.endMs)

            val mediaItem = MediaItem.Builder()
                .setUri(Uri.fromFile(inputFile))
                .setClippingConfiguration(
                    MediaItem.ClippingConfiguration.Builder()
                        .setStartPositionMs(startMs)
                        .setEndPositionMs(endMs)
                        .build()
                )
                .build()

            val effects = mutableListOf<Effect>()

            if (clip.speed > 0f && clip.speed != 1f) {
                effects.add(SpeedChangeEffect(clip.speed))
            }

            val editedItem = EditedMediaItem.Builder(mediaItem)
                .setRemoveAudio(true)
                .setEffects(
                    Effects(
                        emptyList(),
                        effects
                    )
                )
                .build()

            val transformer = Transformer.Builder(context)
                .addListener(
                    object : Transformer.Listener {

                        override fun onCompleted(
                            composition: androidx.media3.transformer.Composition,
                            exportResult: ExportResult
                        ) {
                            onSuccess(outputFile)
                        }

                        override fun onError(
                            composition: androidx.media3.transformer.Composition,
                            exportResult: ExportResult,
                            exportException: ExportException
                        ) {
                            onError(
                                exportException.message ?: "Error exportando clip",
                                exportException
                            )
                        }
                    }
                )
                .build()

            transformer.start(
                editedItem,
                outputFile.absolutePath
            )

        } catch (e: Exception) {
            onError(e.message ?: "Error exportando clip", e)
        }
    }
}