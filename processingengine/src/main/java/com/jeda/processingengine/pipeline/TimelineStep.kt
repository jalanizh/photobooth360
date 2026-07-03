package com.jeda.processingengine.pipeline

import android.content.Context
import android.os.Looper
import com.jeda.processingengine.api.timeline.Timeline
import com.jeda.processingengine.core.VideoEngineConfig
import com.jeda.processingengine.core.VideoEngineListener
import com.jeda.processingengine.core.VideoEngineStage
import com.jeda.processingengine.util.FileUtil
import java.io.File

class TimelineStep(
    private val context: Context,
    private val looper: Looper,
    private val timeline: Timeline
) {
    fun execute(
        inputFile: File,
        outputFile: File,
        config: VideoEngineConfig,
        tempFolder: File,
        listener: VideoEngineListener,
        onError: (String, Throwable?) -> Unit
    ) {
        listener.onStageChanged(VideoEngineStage.APPLYING_BOOMERANG)

        val timelineOutput = FileUtil.createTempVideoFile(
            tempFolder,
            "timeline_overlay"
        )

        TimelineCompositionStep(
            timeline = timeline
            //overlayPath = config.overlayPath
        ).execute(
            inputFile = inputFile,
            outputFile = timelineOutput,
            onProgress = {
                listener.onProgress(it * 0.7f)
            },
            onSuccess = { timelineFile ->
                val musicOnlyConfig = config.copy(
                    overlayPath = null
                )

                OverlayMusicStep(
                    context = context,
                    looper = looper,
                    config = musicOnlyConfig
                ).execute(
                    inputFile = timelineFile,
                    outputFile = outputFile,
                    onProgress = {
                        listener.onProgress(0.7f + it * 0.3f)
                    },
                    onSuccess = { finalFile ->
                        listener.onProgress(1f)
                        listener.onCompleted(finalFile)
                    },
                    onError = onError
                )
            },
            onError = onError
        )
    }
}
