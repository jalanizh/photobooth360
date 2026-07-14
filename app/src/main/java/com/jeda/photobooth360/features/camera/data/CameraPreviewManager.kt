package com.jeda.photobooth360.features.camera.data

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.util.Log
import androidx.annotation.OptIn
import androidx.camera.camera2.interop.Camera2CameraInfo
import androidx.camera.camera2.interop.ExperimentalCamera2Interop
import androidx.camera.core.CameraInfo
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

    @OptIn(ExperimentalCamera2Interop::class)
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
                val provider = providerFuture.get()
                cameraProvider = provider
                logPhysicalCameras()

                // Evita que PreviewView recorte demasiado la imagen.
                previewView.scaleType = PreviewView.ScaleType.FIT_CENTER

                val preview = Preview.Builder().build()
                preview.surfaceProvider = previewView.surfaceProvider

                provider.unbindAll()

                val selector = if (cameraFront) {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                } else {
                    createWideBackCameraSelector(provider)
                }

                val camera = provider.bindToLifecycle(
                    lifecycleOwner,
                    selector,
                    preview,
                    videoCapture
                )

                val minZoomRatio =
                    camera.cameraInfo.zoomState.value?.minZoomRatio ?: 1f

                camera.cameraControl.setZoomRatio(minZoomRatio)

                Log.d(
                    "JEDA_CAMERA",
                    "Cámara iniciada. minZoomRatio=$minZoomRatio"
                )

                onReady?.invoke()

            } catch (e: Exception) {
                Log.e("JEDA_CAMERA", "Error iniciando cámara", e)
                onError?.invoke(e)
            }
        }, ContextCompat.getMainExecutor(context))
    }

    @OptIn(ExperimentalCamera2Interop::class)
    private fun createWideBackCameraSelector(
        provider: ProcessCameraProvider
    ): CameraSelector {
        val cameraManager =
            context.getSystemService(Context.CAMERA_SERVICE) as CameraManager

        val backCameras = provider.availableCameraInfos.filter { cameraInfo ->
            getLensFacing(cameraInfo, cameraManager) ==
                    CameraCharacteristics.LENS_FACING_BACK
        }

        backCameras.forEach { cameraInfo ->
            Log.d(
                "JEDA_CAMERA",
                "cameraId=${getCameraId(cameraInfo)}, " +
                        "focal=${getMinimumFocalLength(cameraInfo, cameraManager)}"
            )
        }

        val selectedCamera = backCameras.minByOrNull { cameraInfo ->
            getMinimumFocalLength(cameraInfo, cameraManager)
        } ?: return CameraSelector.DEFAULT_BACK_CAMERA

        return CameraSelector.Builder()
            .addCameraFilter { cameraInfos ->
                cameraInfos.filter { it == selectedCamera }
            }
            .build()
    }

    @OptIn(ExperimentalCamera2Interop::class)
    private fun getCameraId(cameraInfo: CameraInfo): String {
        return Camera2CameraInfo.from(cameraInfo).cameraId
    }

    @OptIn(ExperimentalCamera2Interop::class)
    private fun getLensFacing(
        cameraInfo: CameraInfo,
        cameraManager: CameraManager
    ): Int? {
        return try {
            val cameraId = getCameraId(cameraInfo)
            cameraManager
                .getCameraCharacteristics(cameraId)
                .get(CameraCharacteristics.LENS_FACING)
        } catch (e: Exception) {
            null
        }
    }

    @OptIn(ExperimentalCamera2Interop::class)
    private fun getMinimumFocalLength(
        cameraInfo: CameraInfo,
        cameraManager: CameraManager
    ): Float {
        return try {
            val cameraId = getCameraId(cameraInfo)

            val focalLengths = cameraManager
                .getCameraCharacteristics(cameraId)
                .get(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS)

            focalLengths?.minOrNull() ?: Float.MAX_VALUE
        } catch (e: Exception) {
            Float.MAX_VALUE
        }
    }

    fun stopPreview() {
        cameraProvider?.unbindAll()
    }

    fun getCameraProvider(): ProcessCameraProvider? {
        return cameraProvider
    }

    private fun logPhysicalCameras() {
        val cameraManager =
            context.getSystemService(Context.CAMERA_SERVICE) as CameraManager

        cameraManager.cameraIdList.forEach { cameraId ->
            try {
                val characteristics =
                    cameraManager.getCameraCharacteristics(cameraId)

                val facing = characteristics.get(
                    CameraCharacteristics.LENS_FACING
                )

                val focalLengths = characteristics.get(
                    CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS
                )

                val physicalIds =
                    characteristics.physicalCameraIds

                Log.e(
                    "JEDA_CAMERA",
                    "cameraId=$cameraId, " +
                            "facing=$facing, " +
                            "focal=${focalLengths?.joinToString()}, " +
                            "physicalIds=${physicalIds.joinToString()}"
                )

                physicalIds.forEach { physicalId ->
                    val physicalCharacteristics =
                        cameraManager.getCameraCharacteristics(physicalId)

                    val physicalFocal = physicalCharacteristics.get(
                        CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS
                    )

                    Log.e(
                        "JEDA_CAMERA",
                        "physicalId=$physicalId, " +
                                "focal=${physicalFocal?.joinToString()}"
                    )
                }

            } catch (e: Exception) {
                Log.e(
                    "JEDA_CAMERA",
                    "Error leyendo cameraId=$cameraId",
                    e
                )
            }
        }
    }


}