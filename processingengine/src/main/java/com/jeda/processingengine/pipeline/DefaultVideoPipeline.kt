package com.jeda.processingengine.pipeline

import android.os.Looper
import com.jeda.processingengine.core.EngineContext
import com.jeda.processingengine.core.VideoEngineConfig
import com.jeda.processingengine.core.VideoEngineListener
import com.jeda.processingengine.core.VideoEngineStage
import com.jeda.processingengine.util.EngineLogger
import com.jeda.processingengine.util.FileUtil
import java.io.File

class DefaultVideoPipeline(
    private val engineContext: EngineContext,
    private val pipelineLooper: Looper
) {
    fun process(
        inputFile: File,
        outputFile: File,
        config: VideoEngineConfig,
        listener: VideoEngineListener
    ) {
        FileUtil.ensureParent(outputFile)

        val tempFolder = File(engineContext.workingDirectory, "temp")
        if (!tempFolder.exists()) tempFolder.mkdirs()

        // Flujo correcto para boomerang avanzado:
        // Normal + Slow + Reverse Slow + Reverse
        // Esto evita usar BoomerangStep con concatenación de MP4.
        if (config.timeline != null) {
            listener.onStageChanged(VideoEngineStage.APPLYING_BOOMERANG)

            TimelineStep(
                context = engineContext.androidContext,
                looper = pipelineLooper,
                timeline = config.timeline
            ).execute(
                inputFile = inputFile,
                outputFile = outputFile,
                config = config,
                tempFolder = tempFolder,
                listener = listener,
                onError = { message, throwable ->
                    listener.onError(message, throwable)
                }
            )

            return
        }

        if (config.reverse || config.boomerang) {
            listener.onStageChanged(VideoEngineStage.APPLYING_REVERSE)

            val reverseOutput = FileUtil.createTempVideoFile(tempFolder, "reverse")

            ReverseStep().execute(
                inputFile = inputFile,
                outputFile = reverseOutput,
                onProgress = { listener.onProgress(0.25f * it) },
                onSuccess = { reversedFile ->
                    if (config.boomerang) {
                        runBoomerang(
                            inputFile = inputFile,
                            reversedFile = reversedFile,
                            outputFile = outputFile,
                            config = config,
                            tempFolder = tempFolder,
                            listener = listener
                        )
                    } else {
                        runOverlayMusic(
                            inputFile = reversedFile,
                            outputFile = outputFile,
                            config = config,
                            listener = listener,
                            progressBase = 0.25f,
                            progressRange = 0.75f
                        )
                    }
                },
                onError = { message, throwable ->
                    listener.onError(message, throwable)
                }
            )

            return
        }

        runOverlayMusic(
            inputFile = inputFile,
            outputFile = outputFile,
            config = config,
            listener = listener,
            progressBase = 0f,
            progressRange = 1f
        )
    }

    private fun runBoomerang(
        inputFile: File,
        reversedFile: File,
        outputFile: File,
        config: VideoEngineConfig,
        tempFolder: File,
        listener: VideoEngineListener
    ) {
        listener.onStageChanged(VideoEngineStage.APPLYING_BOOMERANG)

        val boomerangOutput = FileUtil.createTempVideoFile(tempFolder, "boomerang")

        BoomerangStep(
            context = engineContext.androidContext,
            looper = pipelineLooper,
            segmentFiles = listOf(inputFile, reversedFile)
        ).execute(
            inputFile = inputFile,
            outputFile = boomerangOutput,
            onProgress = { listener.onProgress(0.25f + 0.25f * it) },
            onSuccess = { boomerangFile ->
                runOverlayMusic(
                    inputFile = boomerangFile,
                    outputFile = outputFile,
                    config = config,
                    listener = listener,
                    progressBase = 0.5f,
                    progressRange = 0.5f
                )
            },
            onError = { message, throwable ->
                EngineLogger.e("Boomerang error", throwable)
                listener.onError(message, throwable)
            }
        )
    }

    private fun runOverlayMusic(
        inputFile: File,
        outputFile: File,
        config: VideoEngineConfig,
        listener: VideoEngineListener,
        progressBase: Float,
        progressRange: Float
    ) {
        listener.onStageChanged(
            if (!config.overlayPath.isNullOrBlank()) VideoEngineStage.APPLYING_OVERLAY
            else if (!config.musicPath.isNullOrBlank()) VideoEngineStage.APPLYING_MUSIC
            else VideoEngineStage.EXPORTING
        )

        OverlayMusicStep(
            context = engineContext.androidContext,
            looper = pipelineLooper,
            config = config
        ).execute(
            inputFile = inputFile,
            outputFile = outputFile,
            onProgress = {
                listener.onProgress(progressBase + progressRange * it)
            },
            onSuccess = { finalFile ->
                listener.onProgress(1f)
                listener.onCompleted(finalFile)
            },
            onError = { message, throwable ->
                EngineLogger.e("Pipeline error", throwable)
                listener.onError(message, throwable)
            }
        )
    }
}