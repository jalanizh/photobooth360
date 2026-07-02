package com.jeda.photobooth360.features.result.ui

import android.content.Intent
import android.net.Uri
import android.widget.VideoView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.FileProvider
import java.io.File

@Composable
fun ResultScreen(
    videoPath: String,
    eventName: String,
    recordingSeconds: Int,
    onRecordAgain: () -> Unit,
    onBackToEvents: () -> Unit
) {
    val context = LocalContext.current
    val file = remember(videoPath) { File(videoPath) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(16.dp)
    ) {
        Text(
            text = "Video guardado",
            style = MaterialTheme.typography.headlineMedium
        )

        Text("Evento: $eventName")
        Text("Duración: ${recordingSeconds}s")
        Text("Archivo: ${file.name}")

        Spacer(modifier = Modifier.height(12.dp))

        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            factory = {
                VideoView(it).apply {
                    setVideoPath(file.absolutePath)
                    setOnPreparedListener { mediaPlayer ->
                        mediaPlayer.isLooping = true
                        start()
                    }
                }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val uri: Uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.provider",
                    file
                )

                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "video/mp4"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }

                context.startActivity(
                    Intent.createChooser(intent, "Compartir video")
                )
            }
        ) {
            Text("Compartir")
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = onRecordAgain
        ) {
            Text("Grabar otro")
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = onBackToEvents
        ) {
            Text("Volver a eventos")
        }
    }
}