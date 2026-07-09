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
import android.util.Log
import androidx.camera.core.CameraInfo


class CameraPreviewManager(
    private val context: Context
) {

    private var cameraProvider: ProcessCameraProvider? = null

    fun startPreview(
        previewView: PreviewView,
        lifecycleOwner: LifecycleOwner,
        videoCapture: VideoCapture<Recorder>,
        cameraFront: Boolean,
        onReady: (() -> Unit)? = null,
        onError: ((Throwable) -> Unit)? = null
    ) {

        val providerFuture = ProcessCameraProvider.getInstance(context)

        providerFuture.addListener({

            try {

                cameraProvider = providerFuture.get()
                logAvailableCameras(cameraProvider!!)

                val preview = Preview.Builder()
                    .build()

                preview.surfaceProvider =
                    previewView.surfaceProvider

                cameraProvider?.unbindAll()
                val cameraSelector =
                    if (cameraFront) CameraSelector.DEFAULT_FRONT_CAMERA
                    else CameraSelector.DEFAULT_BACK_CAMERA

                cameraProvider?.bindToLifecycle(
                    lifecycleOwner,
                    cameraSelector,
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

    private fun logAvailableCameras(provider: ProcessCameraProvider) {
        provider.availableCameraInfos.forEachIndexed { index, cameraInfo ->
            Log.d(
                "JEDA_CAMERA",
                "Camera $index -> ${cameraInfo.lensFacing}"
            )
        }
    }

}