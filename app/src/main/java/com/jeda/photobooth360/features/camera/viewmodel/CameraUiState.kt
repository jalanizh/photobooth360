package com.jeda.photobooth360.features.camera.viewmodel


data class CameraUiState(
    val countdown: Int? = null,
    val isRecording: Boolean = false,
    val lastVideo: String? = null,
    val error: String? = null,
    val isProcessing: Boolean = false,
    val recordingProgress: Float = 0f
)