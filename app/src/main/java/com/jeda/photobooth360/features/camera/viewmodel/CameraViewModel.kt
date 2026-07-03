package com.jeda.photobooth360.features.camera.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import com.jeda.photobooth360.core.storage.FileManager
import com.jeda.photobooth360.features.camera.data.CameraManager
import com.jeda.photobooth360.features.recording.presentation.RecordingController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.jeda.photobooth360.features.processing.data.VideoProcessingOptions
import androidx.lifecycle.viewModelScope
import android.util.Log
import com.jeda.photobooth360.features.processing.data.NewVideoEngineAdapter
import java.io.File
class CameraViewModel(
    context: Context
) : ViewModel() {

    private val fileManager = FileManager(context)
    private val cameraManager = CameraManager(context)
    private val recordingController = RecordingController(cameraManager)
    //private val videoProcessor = VideoProcessor(context)
    private val videoProcessor = NewVideoEngineAdapter(context)
    private val _uiState = MutableStateFlow(CameraUiState())

    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    fun getCameraManager(): CameraManager {
        return cameraManager
    }

    fun startRecording(
        eventName: String,
        recordingSeconds: Int,
        overlayImage: String?,
        musicFile: String?,
        boomerang: Boolean,
        slowMotion: Boolean,
        reverse: Boolean,
        speedFactor: Float
    ) {
        val originalFile = fileManager.createEventVideoFile(eventName)

        recordingController.startRecording(
            outputFile = originalFile,
            recordingSeconds = recordingSeconds,
            onCountdown = {
                _uiState.value = _uiState.value.copy(countdown = it)
            },

            onRecordingStarted = {
                _uiState.value = _uiState.value.copy(
                    countdown = null,
                    isRecording = true
                )
            },
            onRecordingProgress = { progress ->
                _uiState.value = _uiState.value.copy(
                    recordingProgress = progress
                )
            },
            onRecordingFinished = { recordedFile ->
                _uiState.value = _uiState.value.copy(
                    isRecording = false,
                    isProcessing = true,
                    recordingProgress = 0f
                )

                val processedFile = fileManager.createProcessedVideoFile(eventName)

                val options = VideoProcessingOptions(
                    overlayImagePath = overlayImage,
                    musicFilePath = musicFile,
                    slowMotion = slowMotion,
                    reverse = reverse,
                    boomerang = boomerang,
                    speedFactor = speedFactor
                )
                viewModelScope.launch(Dispatchers.Default) {
                    viewModelScope.launch(Dispatchers.Main) {

                        videoProcessor.process(
                            inputVideo = recordedFile,
                            options = options,
                            outputVideo = processedFile,
                            onSuccess = { finalFile: File ->
                                _uiState.value = _uiState.value.copy(
                                    isProcessing = false,
                                    lastVideo = finalFile.absolutePath
                                )
                            },
                            onError = { error: String ->
                                _uiState.value = _uiState.value.copy(
                                    isProcessing = false,
                                    error = error
                                )
                            }
                        )

                    }
                }
            },
            onError = {
                _uiState.value = _uiState.value.copy(
                    isRecording = false,
                    error = it.message
                )
            }

        )
    }

    fun clearLastVideo() {
        _uiState.value = _uiState.value.copy(
            lastVideo = null
        )
    }
}