package com.jeda.photobooth360.features.camera.ui

import android.util.Log
import android.widget.Toast
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jeda.photobooth360.core.permissions.hasRecordingPermission
import com.jeda.photobooth360.core.storage.MediaScanner
import com.jeda.photobooth360.features.camera.viewmodel.CameraViewModel
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import coil.compose.rememberAsyncImagePainter
import com.jeda.photobooth360.core.graphics.OverlayLoader
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator

@Composable
fun CameraScreen(
    eventName: String,
    recordingSeconds: Int,
    overlayImage: String?,
    musicFile: String?,
    boomerang: Boolean,
    slowMotion: Boolean,
    reverse: Boolean,
    speedFactor: Float,
    onVideoSaved: (String) -> Unit,
    cameraFront: Boolean,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val viewModel = remember {
        CameraViewModel(context)
    }

    val uiState by viewModel.uiState.collectAsState()

    val cameraManager = remember {
        viewModel.getCameraManager()
    }

    var previewView by remember {
        mutableStateOf<PreviewView?>(null)
    }

    LaunchedEffect(previewView, cameraFront) {
        previewView?.let {
            cameraManager.startCamera(
                previewView = it,
                lifecycleOwner = lifecycleOwner,
                cameraFront = cameraFront
            )
        }
    }

    LaunchedEffect(uiState.lastVideo) {
        uiState.lastVideo?.let { path ->
            val file = java.io.File(path)

            MediaScanner.scanFile(
                context,
                file
            ) {
                Toast.makeText(
                    context,
                    "Video guardado correctamente",
                    Toast.LENGTH_SHORT
                ).show()
            }

            Log.d(
                "PhotoBooth360",
                "Video guardado: $path"
            )
            onVideoSaved(path)
            viewModel.clearLastVideo()
        }
    }

    LaunchedEffect(uiState.error) {
        uiState.error?.let { error ->
            Toast.makeText(
                context,
                "Error: $error",
                Toast.LENGTH_LONG
            ).show()

            Log.e("PhotoBooth360", "Error UI: $error")
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier.weight(1f)
        ) {
            CameraPreview(
                modifier = Modifier.fillMaxSize()
            ) { pv ->
                previewView = pv
            }

            val overlayBitmap = remember(overlayImage) {
                OverlayLoader.loadImageBitmap(context, overlayImage)
            }

            overlayBitmap?.let { bitmap ->
                Image(
                    bitmap = bitmap,
                    contentDescription = "Overlay del evento",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds
                )
            }

            if (uiState.isProcessing) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0x99000000)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator()

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Procesando video...",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            uiState.countdown?.let { seconds ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0x66000000)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = seconds.toString(),
                        fontSize = 120.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            if (uiState.isRecording) {
                Text(
                    text = "🔴 REC",
                    color = Color.Red,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(20.dp)
                )
            }
            if (uiState.isRecording) {
                LinearProgressIndicator(
                    progress = { uiState.recordingProgress },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 80.dp)
                )
            }
            Text(
                text = eventName,
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 24.dp)
                    .background(Color(0x66000000))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            Button(
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isRecording,
                onClick = {
                    if (!context.hasRecordingPermission()) {
                        Log.e("PhotoBooth360", "Permiso de micrófono denegado")
                        return@Button
                    }

                    viewModel.startRecording(
                        eventName = eventName,
                        recordingSeconds = recordingSeconds,
                        overlayImage = overlayImage,
                        musicFile = musicFile,
                        boomerang = boomerang,
                        slowMotion = slowMotion,
                        reverse = reverse,
                        speedFactor = speedFactor
                    )
                }
            ) {
                Text(
                    if (uiState.isRecording)
                        "Grabando..."
                    else
                        "Grabar"
                )
            }
        }
    }
}