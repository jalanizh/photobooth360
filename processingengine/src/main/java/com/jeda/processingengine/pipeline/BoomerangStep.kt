package com.jeda.processingengine.pipeline

import android.content.Context
import android.net.Uri
import android.os.Looper
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.EditedMediaItemSequence
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Transformer
import com.jeda.processingengine.util.EngineLogger
import java.io.File

class BoomerangStep(
    private val context: Context,
    private val looper: Looper,
    private val segmentFiles: List<File>
) : PipelineStep {

    override val name: String = "Boomerang"

    @OptIn(UnstableApi::class)
    override fun execute(
        inputFile: File,
        outputFile: File,
        onProgress: (Float) -> Unit,
        onSuccess: (File) -> Unit,
        onError: (String, Throwable?) -> Unit
    ) {
        try {
            val files = if (segmentFiles.isNotEmpty()) {
                segmentFiles
            } else {
                listOf(inputFile)
            }

            if (files.isEmpty()) {
                onError("No hay segmentos para crear boomerang", null)
                return
            }

            val sequenceBuilder = EditedMediaItemSequence.Builder()

            files.forEach { file ->
                if (!file.exists()) {
                    onError("No existe el segmento: ${file.absolutePath}", null)
                    return
                }

                val item = EditedMediaItem.Builder(
                    MediaItem.fromUri(Uri.fromFile(file))
                )
                    .setRemoveAudio(true)
                    .build()

                sequenceBuilder.addItem(item)
            }

            val sequence = sequenceBuilder.build()
            val composition = Composition.Builder(sequence).build()

            val transformer = Transformer.Builder(context)
                .setLooper(looper)
                .addListener(object : Transformer.Listener {
                    override fun onCompleted(
                        composition: Composition,
                        exportResult: ExportResult
                    ) {
                        EngineLogger.d("Boomerang listo: ${outputFile.absolutePath}")
                        onProgress(1f)
                        onSuccess(outputFile)
                    }

                    override fun onError(
                        composition: Composition,
                        exportResult: ExportResult,
                        exportException: ExportException
                    ) {
                        EngineLogger.e("BoomerangStep error", exportException)
                        onError(
                            exportException.message ?: "Error creando boomerang",
                            exportException
                        )
                    }
                })
                .build()

            transformer.start(composition, outputFile.absolutePath)

        } catch (e: Exception) {
            EngineLogger.e("BoomerangStep general error", e)
            onError(e.message ?: "Error creando boomerang", e)
        }
    }
}