package com.jeda.photobooth360.features.processing.data

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.EditedMediaItemSequence
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Transformer
import java.io.File

class BoomerangProcessor(
    private val context: Context
) {

    @OptIn(UnstableApi::class)
    fun process(
        normalVideo: File,
        reverseVideo: File,
        outputVideo: File,
        onSuccess: (File) -> Unit,
        onError: (String) -> Unit
    ) {
        try {
            val normalItem = EditedMediaItem.Builder(
                MediaItem.fromUri(Uri.fromFile(normalVideo))
            )
                .setRemoveAudio(true)
                .build()

            val reverseItem = EditedMediaItem.Builder(
                MediaItem.fromUri(Uri.fromFile(reverseVideo))
            )
                .setRemoveAudio(true)
                .build()

            val sequence = EditedMediaItemSequence.Builder()
                .addItem(normalItem)
                .addItem(reverseItem)
                .build()

            val composition = Composition.Builder(sequence).build()

            val transformer = Transformer.Builder(context)
                .addListener(
                    object : Transformer.Listener {

                        override fun onCompleted(
                            composition: Composition,
                            exportResult: ExportResult
                        ) {
                            Log.d("PhotoBooth360", "Boomerang creado: ${outputVideo.absolutePath}")
                            onSuccess(outputVideo)
                        }

                        override fun onError(
                            composition: Composition,
                            exportResult: ExportResult,
                            exportException: ExportException
                        ) {
                            Log.e("PhotoBooth360", "Error creando boomerang", exportException)
                            onError(exportException.message ?: "Error creando boomerang")
                        }
                    }
                )
                .build()

            transformer.start(
                composition,
                outputVideo.absolutePath
            )

        } catch (e: Exception) {
            Log.e("PhotoBooth360", "Error general creando boomerang", e)
            onError(e.message ?: "Error creando boomerang")
        }
    }
}