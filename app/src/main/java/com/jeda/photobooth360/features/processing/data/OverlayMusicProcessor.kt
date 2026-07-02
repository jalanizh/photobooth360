package com.jeda.photobooth360.features.processing.data

import android.content.Context
import android.net.Uri
import android.util.Log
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
import java.io.File

class OverlayMusicProcessor(
    private val context: Context,
    private val options: VideoProcessingOptions
) {

    @OptIn(UnstableApi::class)
    fun process(
        inputVideo: File,
        outputVideo: File,
        onSuccess: (File) -> Unit,
        onError: (String) -> Unit
    ) {
        try {
            val videoEffects = mutableListOf<Effect>()

            if (options.slowMotion && options.speedFactor > 0f && options.speedFactor < 1f) {
                videoEffects.add(SpeedChangeEffect(options.speedFactor))
            }

            if (!options.overlayImagePath.isNullOrBlank()) {
                val overlayFile = File(options.overlayImagePath)

                if (overlayFile.exists()) {
                    val overlay = BitmapOverlay.createStaticBitmapOverlay(
                        context,
                        Uri.fromFile(overlayFile),
                        StaticOverlaySettings.Builder()
                            .setAlphaScale(1f)
                            .build()
                    )

                    videoEffects.add(OverlayEffect(listOf(overlay)))
                }
            }

            val videoMediaItem = MediaItem.fromUri(Uri.fromFile(inputVideo))

            val editedVideo = EditedMediaItem.Builder(videoMediaItem)
                .setRemoveAudio(true)
                .setEffects(
                    Effects(
                        emptyList(),
                        videoEffects
                    )
                )
                .build()

            val videoSequence = EditedMediaItemSequence.Builder(
                ImmutableSet.of(C.TRACK_TYPE_VIDEO)
            )
                .addItem(editedVideo)
                .build()

            val musicFile = options.musicFilePath
                ?.takeIf { it.isNotBlank() }
                ?.let { File(it) }

            val composition =
                if (musicFile != null && musicFile.exists()) {

                    val musicMediaItem = MediaItem.fromUri(Uri.fromFile(musicFile))

                    val editedMusic = EditedMediaItem.Builder(musicMediaItem)
                        .setRemoveVideo(true)
                        .build()

                    val musicSequence = EditedMediaItemSequence.Builder(
                        ImmutableSet.of(C.TRACK_TYPE_AUDIO)
                    )
                        .addItem(editedMusic)
                        .setIsLooping(true)
                        .build()

                    Composition.Builder(
                        videoSequence,
                        musicSequence
                    ).build()

                } else {
                    Composition.Builder(videoSequence).build()
                }

            val transformer = Transformer.Builder(context)
                .addListener(
                    object : Transformer.Listener {

                        override fun onCompleted(
                            composition: Composition,
                            exportResult: ExportResult
                        ) {
                            Log.d("PhotoBooth360", "Overlay/Music listo: ${outputVideo.absolutePath}")
                            onSuccess(outputVideo)
                        }

                        override fun onError(
                            composition: Composition,
                            exportResult: ExportResult,
                            exportException: ExportException
                        ) {
                            Log.e("PhotoBooth360", "Error OverlayMusicProcessor", exportException)
                            onError(exportException.message ?: "Error procesando video")
                        }
                    }
                )
                .build()

            transformer.start(
                composition,
                outputVideo.absolutePath
            )

        } catch (e: Exception) {
            Log.e("PhotoBooth360", "Error general OverlayMusicProcessor", e)
            onError(e.message ?: "Error procesando video")
        }
    }
}