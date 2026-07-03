package com.jeda.processingengine.core

import android.content.Context
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import com.jeda.processingengine.extractor.VideoTrackReader
import com.jeda.processingengine.pipeline.DefaultVideoPipeline
import com.jeda.processingengine.util.EngineLogger
import java.io.File

/**
 * Public entry point for the processing engine.
 *
 * This class owns the background thread used by the pipeline. Media3 Transformer
 * requires stable thread access, so each engine instance creates a dedicated
 * HandlerThread and executes the export from that same Looper.
 */
class VideoEngine(
    private val context: Context,
    workingDirectory: File
) {
    private val engineContext = EngineContext(context, workingDirectory)
    private val mainHandler = Handler(Looper.getMainLooper())
    private val engineThread = HandlerThread("PhotoBooth360-VideoEngine")
    private val engineHandler: Handler

    init {
        engineThread.start()
        engineHandler = Handler(engineThread.looper)
    }

    fun process(
        inputFile: File,
        outputFile: File,
        config: VideoEngineConfig,
        listener: VideoEngineListener
    ) {
        listener.onStartedOnMain()

        engineHandler.post {
            try {
                val safeConfig = config.normalized()

                listener.stageOnMain(VideoEngineStage.READING_METADATA)
                val videoInfo = VideoTrackReader().readVideoInfo(inputFile)
                EngineLogger.d("Input info: $videoInfo")

                listener.stageOnMain(VideoEngineStage.PREPARING_PIPELINE)
                val pipeline = DefaultVideoPipeline(
                    engineContext = engineContext,
                    pipelineLooper = engineThread.looper
                )

                pipeline.process(
                    inputFile = inputFile,
                    outputFile = outputFile,
                    config = safeConfig,
                    listener = object : VideoEngineListener {
                        override fun onStageChanged(stage: VideoEngineStage) {
                            listener.stageOnMain(stage)
                        }

                        override fun onProgress(progress: Float) {
                            listener.progressOnMain(progress)
                        }

                        override fun onCompleted(outputFile: File) {
                            listener.stageOnMain(VideoEngineStage.COMPLETED)
                            listener.completedOnMain(outputFile)
                        }

                        override fun onError(message: String, throwable: Throwable?) {
                            listener.stageOnMain(VideoEngineStage.ERROR)
                            listener.errorOnMain(message, throwable)
                        }
                    }
                )
            } catch (e: Exception) {
                EngineLogger.e("Engine failed", e)
                listener.errorOnMain(e.message ?: "Error procesando video", e)
            }
        }
    }

    fun release() {
        engineThread.quitSafely()
    }

    private fun VideoEngineListener.onStartedOnMain() {
        mainHandler.post { onStarted() }
    }

    private fun VideoEngineListener.stageOnMain(stage: VideoEngineStage) {
        mainHandler.post { onStageChanged(stage) }
    }

    private fun VideoEngineListener.progressOnMain(progress: Float) {
        mainHandler.post { onProgress(progress) }
    }

    private fun VideoEngineListener.completedOnMain(file: File) {
        mainHandler.post { onCompleted(file) }
    }

    private fun VideoEngineListener.errorOnMain(message: String, throwable: Throwable?) {
        mainHandler.post { onError(message, throwable) }
    }
}
