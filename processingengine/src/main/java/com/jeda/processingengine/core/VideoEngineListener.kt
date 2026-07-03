package com.jeda.processingengine.core

import java.io.File

interface VideoEngineListener {
    fun onStarted() {}
    fun onStageChanged(stage: VideoEngineStage) {}
    fun onProgress(progress: Float) {}
    fun onCompleted(outputFile: File)
    fun onError(message: String, throwable: Throwable? = null)
}
