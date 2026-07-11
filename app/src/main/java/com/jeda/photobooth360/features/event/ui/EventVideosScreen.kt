package com.jeda.photobooth360.features.event.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.jeda.photobooth360.core.storage.FileManager
import java.io.File

@Composable
fun EventVideosScreen(
    eventName: String,
    onRecordNew: () -> Unit,
    onOpenVideo: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    var videos by remember {
        mutableStateOf<List<File>>(emptyList())
    }

    LaunchedEffect(eventName) {
        videos = FileManager(context).getProcessedVideos(eventName)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = eventName,
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = onRecordNew
        ) {
            Text("Grabar nuevo video")
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = onBack
        ) {
            Text("Volver a eventos")
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Videos guardados",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (videos.isEmpty()) {
            Text("No hay videos guardados para este evento.")
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(videos) { video ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            onOpenVideo(video.absolutePath)
                        }
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(video.name)
                            Text("${video.length() / 1024 / 1024} MB")
                        }
                    }
                }
            }
        }
    }
}