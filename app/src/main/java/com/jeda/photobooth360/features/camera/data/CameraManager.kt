package com.jeda.photobooth360.features.camera.data

import android.Manifest
import android.content.Context
import androidx.annotation.RequiresPermission
import androidx.camera.view.PreviewView
import androidx.lifecycle.LifecycleOwner
import java.io.File

class CameraManager(
    context: Context
) {

    private val previewManager = CameraPreviewManager(context)

    private val recordingManager = VideoRecordingManager(context)

    /**
     * Inicializa la cámara y muestra la vista previa.
     */
    fun startCamera(
        previewView: PreviewView,
        lifecycleOwner: LifecycleOwner,
        cameraFront: Boolean,
        onReady: (() -> Unit)? = null,
        onError: ((Throwable) -> Unit)? = null
    ) {

        previewManager.startPreview(
            previewView = previewView,
            lifecycleOwner = lifecycleOwner,
            videoCapture = recordingManager.videoCapture,
            cameraFront = cameraFront,
            onReady = onReady,
            onError = onError
        )

    }

    /**
     * Inicia la grabación.
     */

    fun startRecording(
        outputFile: File,
        withAudio: Boolean = true,
        onStarted: () -> Unit = {},
        onFinished: (File) -> Unit,
        onError: (Throwable) -> Unit
    ) {
        try {
        recordingManager.startRecording(
            outputFile = outputFile,
            withAudio = withAudio,
            onStarted = onStarted,
            onFinalize = onFinished,
            onError = onError
        )
    } catch (e: SecurityException) {

        onError(e)

    }
    }

    /**
     * Detiene la grabación.
     */
    fun stopRecording() {

        recordingManager.stopRecording()

    }

    /**
     * Cancela la grabación.
     */
    fun cancelRecording() {

        recordingManager.cancelRecording()

    }

    /**
     * Libera la cámara.
     */
    fun stopCamera() {

        previewManager.stopPreview()

    }

    /**
     * Indica si actualmente se está grabando.
     */
    val isRecording: Boolean
        get() = recordingManager.isRecording

}