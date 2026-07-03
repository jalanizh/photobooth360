package com.jeda.processingengine.api

interface VideoEngineCallback {
    fun onStarted() {}
    fun onProgress(progress: VideoProgress) {}
    fun onCompleted(result: VideoProcessingResult)
    fun onError(message: String, throwable: Throwable? = null)
}
