package com.jeda.photobooth360.features.camera.data

import android.content.Context
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.Recorder
import androidx.camera.video.VideoCapture
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner

class CameraPreviewManager(
    private val context: Context
) {

    private var cameraProvider: ProcessCameraProvider? = null

    fun startPreview(
        previewView: PreviewView,
        lifecycleOwner: LifecycleOwner,
        videoCapture: VideoCapture<Recorder>,
        onReady: (() -> Unit)? = null,
        onError: ((Throwable) -> Unit)? = null
    ) {

        val providerFuture = ProcessCameraProvider.getInstance(context)

        providerFuture.addListener({

            try {

                cameraProvider = providerFuture.get()

                val preview = Preview.Builder()
                    .build()

                preview.surfaceProvider =
                    previewView.surfaceProvider

                cameraProvider?.unbindAll()

                cameraProvider?.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    videoCapture
                )

                onReady?.invoke()

            } catch (e: Exception) {

                onError?.invoke(e)

            }

        }, ContextCompat.getMainExecutor(context))

    }

    fun stopPreview() {

        cameraProvider?.unbindAll()

    }

    fun getCameraProvider(): ProcessCameraProvider? {

        return cameraProvider

    }

}