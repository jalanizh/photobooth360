package com.jeda.processingengine.api

import android.content.Context
import java.io.File

/**
 * Public API facade.
 *
 * The app should depend on this package only. Internal packages can change
 * without affecting app code.
 */
class VideoEngine internal constructor(
    context: Context,
    workingDirectory: File
) {
    private val delegate = com.jeda.processingengine.core.VideoEngine(
        context = context.applicationContext,
        workingDirectory = workingDirectory
    )

    fun process(
        request: VideoProcessingRequest,
        callback: VideoEngineCallback
    ) {
        val startMs = System.currentTimeMillis()

        delegate.process(
            inputFile = request.inputFile,
            outputFile = request.outputFile,
            config = request.config.toCore(),
            listener = object : com.jeda.processingengine.core.VideoEngineListener {
                override fun onStarted() {
                    callback.onStarted()
                }

                override fun onStageChanged(stage: com.jeda.processingengine.core.VideoEngineStage) {
                    callback.onProgress(
                        VideoProgress(
                            stage = VideoEngineStage.fromCore(stage),
                            progress = 0f
                        )
                    )
                }

                override fun onProgress(progress: Float) {
                    callback.onProgress(
                        VideoProgress(
                            stage = VideoEngineStage.EXPORTING,
                            progress = progress.coerceIn(0f, 1f)
                        )
                    )
                }

                override fun onCompleted(outputFile: File) {
                    callback.onCompleted(
                        VideoProcessingResult(
                            outputFile = outputFile,
                            elapsedMs = System.currentTimeMillis() - startMs
                        )
                    )
                }

                override fun onError(message: String, throwable: Throwable?) {
                    callback.onError(message, throwable)
                }
            }
        )
    }

    fun release() {
        delegate.release()
    }

    companion object {
        fun builder(context: Context): VideoEngineBuilder {
            return VideoEngineBuilder(context.applicationContext)
        }
    }
}
