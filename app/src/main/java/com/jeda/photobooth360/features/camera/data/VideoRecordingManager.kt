package com.jeda.photobooth360.features.camera.data

import android.Manifest
import android.content.Context
import androidx.annotation.RequiresPermission
import androidx.camera.video.FileOutputOptions
import androidx.camera.video.PendingRecording
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.core.content.ContextCompat
import java.io.File

class VideoRecordingManager(
    private val context: Context
) {

    private val recorder: Recorder = Recorder.Builder()
        .setQualitySelector(
            QualitySelector.from(Quality.FHD)
        )
        .build()

    val videoCapture: VideoCapture<Recorder> =
        VideoCapture.withOutput(recorder)

    private var recording: Recording? = null

    val isRecording: Boolean
        get() = recording != null

    @RequiresPermission(Manifest.permission.RECORD_AUDIO)
    fun startRecording(
        outputFile: File,
        withAudio: Boolean = true,
        onStarted: () -> Unit = {},
        onFinalize: (File) -> Unit,
        onError: (Throwable) -> Unit
    ) {

        if (recording != null) {
            return
        }

        val outputOptions = FileOutputOptions.Builder(outputFile).build()

        var pendingRecording: PendingRecording =
            videoCapture.output.prepareRecording(
                context,
                outputOptions
            )

        if (withAudio) {
            pendingRecording = pendingRecording.withAudioEnabled()
        }

        recording = pendingRecording.start(
            ContextCompat.getMainExecutor(context)
        ) { event ->

            when (event) {
                is VideoRecordEvent.Start -> {
                    onStarted()
                }
                is VideoRecordEvent.Finalize -> {
                    recording = null
                    if (!event.hasError()) {
                        onFinalize(outputFile)
                    } else {
                        onError(
                           Exception(
                                "Error de CameraX: ${event.error}"
                            )
                        )
                    }
                }
            }
        }
    }

    fun stopRecording() {

        recording?.stop()

    }

    fun cancelRecording() {

        recording?.close()
        recording = null

    }

}