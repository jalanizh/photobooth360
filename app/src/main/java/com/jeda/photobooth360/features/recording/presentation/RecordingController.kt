package com.jeda.photobooth360.features.recording.presentation

import com.jeda.photobooth360.features.camera.data.CameraManager
import com.jeda.photobooth360.features.recording.data.CountdownManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

class RecordingController(
    private val cameraManager: CameraManager
) {

    private val countdownManager = CountdownManager()

    fun startRecording(
        outputFile: File,
        recordingSeconds: Int,
        onCountdown: (Int) -> Unit,
        onRecordingStarted: () -> Unit,
        onRecordingProgress: (Float) -> Unit,
        onRecordingFinished: (File) -> Unit,
        onError: (Throwable) -> Unit
    ) {
        CoroutineScope(Dispatchers.Main).launch {
            countdownManager.startCountdown(
                seconds = 3,
                onTick = { onCountdown(it) },
                onFinish = {
                    cameraManager.startRecording(
                        outputFile = outputFile,
                        onStarted = {
                            onRecordingStarted()

                            CoroutineScope(Dispatchers.Main).launch {
                                for (second in 1..recordingSeconds) {
                                    delay(1000)
                                    onRecordingProgress(
                                        second.toFloat() / recordingSeconds.toFloat()
                                    )
                                }

                                cameraManager.stopRecording()
                            }
                        },
                        onFinished = { onRecordingFinished(it) },
                        onError = { onError(it) }
                    )
                }
            )
        }
    }

    fun stopRecording() {
        cameraManager.stopRecording()
    }
}