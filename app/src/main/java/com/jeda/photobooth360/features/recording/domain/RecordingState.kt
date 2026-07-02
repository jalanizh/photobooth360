package com.jeda.photobooth360.features.recording.domain

sealed class RecordingState {

    object Idle : RecordingState()

    object Countdown : RecordingState()

    object Recording : RecordingState()

    object Processing : RecordingState()

    data class Finished(
        val videoPath: String
    ) : RecordingState()

    data class Error(
        val message: String
    ) : RecordingState()

}