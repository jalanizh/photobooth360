package com.jeda.processingengine.pipeline

import android.content.Context
import android.net.Uri
import android.os.Looper
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.Effect
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.BitmapOverlay
import androidx.media3.effect.OverlayEffect
import androidx.media3.effect.SpeedChangeEffect
import androidx.media3.effect.StaticOverlaySettings
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.EditedMediaItemSequence
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Transformer
import com.google.common.collect.ImmutableSet
import com.jeda.processingengine.core.VideoEngineConfig
import com.jeda.processingengine.util.EngineLogger
import java.io.File

class OverlayMusicStep(
    private val context: Context,
    private val looper: Looper,
    private val config: VideoEngineConfig
) : PipelineStep {
    override val name: String = "OverlayMusic"

    @OptIn(UnstableApi::class)
    override fun execute(
        inputFile: File,
        outputFile: File,
        onProgress: (Float) -> Unit,
        onSuccess: (File) -> Unit,
        onError: (String, Throwable?) -> Unit
    ) {
        try {
            val videoEffects = mutableListOf<Effect>()

            if (config.slowMotion && config.speedFactor > 0f && config.speedFactor < 1f) {
                videoEffects.add(SpeedChangeEffect(config.speedFactor))
            }

            val overlayFile = config.overlayPath
                ?.takeIf { it.isNotBlank() }
                ?.let { File(it) }

            if (overlayFile != null && overlayFile.exists()) {
                val overlay = BitmapOverlay.createStaticBitmapOverlay(
                    context,
                    Uri.fromFile(overlayFile),
                    StaticOverlaySettings.Builder()
                        .setAlphaScale(1f)
                        .build()
                )
                videoEffects.add(OverlayEffect(listOf(overlay)))
            }

            val videoMediaItem = MediaItem.fromUri(Uri.fromFile(inputFile))
            val editedVideo = EditedMediaItem.Builder(videoMediaItem)
                .setRemoveAudio(config.removeOriginalAudio)
                .setEffects(Effects(emptyList(), videoEffects))
                .build()

            val videoSequence = EditedMediaItemSequence.Builder(
                ImmutableSet.of(C.TRACK_TYPE_VIDEO)
            )
                .addItem(editedVideo)
                .build()

            val musicFile = config.musicPath
                ?.takeIf { it.isNotBlank() }
                ?.let { File(it) }

            val composition = if (musicFile != null && musicFile.exists()) {
                val musicMediaItem = MediaItem.fromUri(Uri.fromFile(musicFile))
                val editedMusic = EditedMediaItem.Builder(musicMediaItem)
                    .setRemoveVideo(true)
                    .build()

                val musicSequence = EditedMediaItemSequence.Builder(
                    ImmutableSet.of(C.TRACK_TYPE_AUDIO)
                )
                    .addItem(editedMusic)
                    .setIsLooping(config.loopMusic)
                    .build()

                Composition.Builder(videoSequence, musicSequence).build()
            } else {
                Composition.Builder(videoSequence).build()
            }

            val transformer = Transformer.Builder(context)
                .setLooper(looper)
                .addListener(object : Transformer.Listener {
                    override fun onCompleted(
                        composition: Composition,
                        exportResult: ExportResult
                    ) {
                        EngineLogger.d("Overlay/Music listo: ${outputFile.absolutePath}")
                        onProgress(1f)
                        onSuccess(outputFile)
                    }

                    override fun onError(
                        composition: Composition,
                        exportResult: ExportResult,
                        exportException: ExportException
                    ) {
                        EngineLogger.e("OverlayMusicStep error", exportException)
                        onError(exportException.message ?: "Error aplicando overlay/música", exportException)
                    }
                })
                .build()

            transformer.start(composition, outputFile.absolutePath)
        } catch (e: Exception) {
            EngineLogger.e("OverlayMusicStep general error", e)
            onError(e.message ?: "Error aplicando overlay/música", e)
        }
    }
}
