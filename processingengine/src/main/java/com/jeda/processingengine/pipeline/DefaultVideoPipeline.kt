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

        if (config.boomerang) {
            runBoomerangFrame(
                inputFile = inputFile,
                outputFile = outputFile,
                config = config,
                tempFolder = tempFolder,
                listener = listener
            )
            return
        }

        if (config.reverse) {
            listener.onStageChanged(VideoEngineStage.APPLYING_REVERSE)

            val reverseOutput = FileUtil.createTempVideoFile(tempFolder, "reverse")

            ReverseStep().execute(
                inputFile = inputFile,
                outputFile = reverseOutput,
                onProgress = { listener.onProgress(0.30f * it) },
                onSuccess = { reversedFile ->
                    runOverlayMusic(
                        inputFile = reversedFile,
                        outputFile = outputFile,
                        config = config,
                        listener = listener,
                        progressBase = 0.30f,
                        progressRange = 0.70f
                    )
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

    private fun runBoomerangFrame(
        inputFile: File,
        outputFile: File,
        config: VideoEngineConfig,
        tempFolder: File,
        listener: VideoEngineListener
    ) {
        listener.onStageChanged(VideoEngineStage.APPLYING_BOOMERANG)

        val boomerangOutput = FileUtil.createTempVideoFile(
            tempFolder,
            "boomerang_frame"
        )

        BoomerangFrameStep(
            frameIntervalMs = 80L,
            frameRate = 12,
            bitRate = 6_000_000,
            maxWidth = config.targetWidth ?: 720,
            maxHeight = config.targetHeight ?: 1280
        ).execute(
            inputFile = inputFile,
            outputFile = boomerangOutput,
            onProgress = { listener.onProgress(0.85f * it) },
            onSuccess = { boomerangFile ->
                runOverlayMusic(
                    inputFile = boomerangFile,
                    outputFile = outputFile,
                    config = config.copy(
                        slowMotion = false,
                        reverse = false,
                        boomerang = false,
                        timeline = null
                    ),
                    listener = listener,
                    progressBase = 0.85f,
                    progressRange = 0.15f
                )
            },
            onError = { message, throwable ->
                EngineLogger.e("BoomerangFrame error", throwable)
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