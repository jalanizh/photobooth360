package com.jeda.photobooth360.features.event.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.jeda.photobooth360.core.storage.MusicFileManager
import com.jeda.photobooth360.core.storage.OverlayFileManager
import com.jeda.photobooth360.features.event.domain.Event

@Composable
fun EventListScreen(
    events: List<Event>,
    onCreateEvent: (String, Int) -> Unit,
    onOpenEvent: (Event) -> Unit,
    onDeleteEvent: (String) -> Unit,
    onUpdateOverlay: (String, String?) -> Unit,
    onUpdateMusic: (String, String?) -> Unit,
    onUpdateBoomerang: (String, Boolean) -> Unit,
    onUpdateSlowMotion: (String, Boolean) -> Unit,
    onUpdateReverse: (String, Boolean) -> Unit,
    onUpdateCameraFront: (String, Boolean) -> Unit,
    onUpdateSpeedFactor: (String, Float) -> Unit
) {
    var eventName by remember { mutableStateOf("") }
    var recordingSeconds by remember { mutableStateOf(8) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Eventos", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = eventName,
            onValueChange = { eventName = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Nombre del evento") },
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text("Duración del video", style = MaterialTheme.typography.titleMedium)

        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(8, 10, 15).forEach { seconds ->
                FilterChip(
                    selected = recordingSeconds == seconds,
                    onClick = { recordingSeconds = seconds },
                    label = { Text("${seconds}s") }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                if (eventName.isNotBlank()) {
                    onCreateEvent(eventName, recordingSeconds)
                    eventName = ""
                    recordingSeconds = 8
                }
            }
        ) {
            Text("Crear evento")
        }

        Spacer(modifier = Modifier.height(24.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(events) { event ->
                EventCard(
                    event = event,
                    onOpen = { onOpenEvent(event) },
                    onDelete = { onDeleteEvent(event.id) },
                    onUpdateOverlay = { overlayPath ->
                        onUpdateOverlay(event.id, overlayPath)
                    },
                    onUpdateMusic = { musicPath ->
                        onUpdateMusic(event.id, musicPath)
                    },
                    onUpdateBoomerang = { enabled ->
                        onUpdateBoomerang(event.id, enabled)
                    },
                    onUpdateSlowMotion = { enabled ->
                        onUpdateSlowMotion(event.id, enabled)
                    },
                    onUpdateReverse = { enabled ->
                        onUpdateReverse(event.id, enabled)
                    },
                    onUpdateCameraFront = { enabled ->
                        onUpdateCameraFront(event.id, enabled)
                    },
                    onUpdateSpeedFactor = { speed ->
                        onUpdateSpeedFactor(event.id, speed)
                    }
                )
            }
        }
    }
}

@Composable
private fun EventCard(
    event: Event,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
    onUpdateOverlay: (String?) -> Unit,
    onUpdateMusic: (String?) -> Unit,
    onUpdateBoomerang: (Boolean) -> Unit,
    onUpdateSlowMotion: (Boolean) -> Unit,
    onUpdateReverse: (Boolean) -> Unit,
    onUpdateCameraFront: (Boolean) -> Unit,
    onUpdateSpeedFactor: (Float) -> Unit
) {
    val context = LocalContext.current

    val overlayFileManager = remember {
        OverlayFileManager(context)
    }

    val musicFileManager = remember {
        MusicFileManager(context)
    }

    val overlayPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val copiedPath = overlayFileManager.copyOverlayToEventFolder(
                eventName = event.name,
                uriString = uri.toString()
            )
            onUpdateOverlay(copiedPath)
        }
    }

    val musicPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val copiedPath = musicFileManager.copyMusicToEventFolder(
                eventName = event.name,
                uriString = uri.toString()
            )
            onUpdateMusic(copiedPath)
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(event.name, style = MaterialTheme.typography.titleLarge)

            Spacer(modifier = Modifier.height(8.dp))

            Text("Duración: ${event.configuration.recordingSeconds} segundos")
            Text(if (event.configuration.boomerang) "Boomerang: Sí" else "Boomerang: No")
            Text(if (event.configuration.cameraFront) "Cámara: Frontal" else "Cámara: Trasera")

            Spacer(modifier = Modifier.height(16.dp))

            Text("Cámara", style = MaterialTheme.typography.titleMedium)

            EffectSwitchRow(
                label = "Usar cámara frontal",
                checked = event.configuration.cameraFront,
                onCheckedChange = onUpdateCameraFront
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("Efectos", style = MaterialTheme.typography.titleMedium)

            EffectSwitchRow(
                label = "Slow Motion",
                checked = event.configuration.slowMotion,
                onCheckedChange = onUpdateSlowMotion
            )

            EffectSwitchRow(
                label = "Reverse",
                checked = event.configuration.reverse,
                onCheckedChange = onUpdateReverse
            )

            EffectSwitchRow(
                label = "Boomerang",
                checked = event.configuration.boomerang,
                onCheckedChange = onUpdateBoomerang
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text("Velocidad")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    1f to "1x",
                    0.75f to "0.75x",
                    0.5f to "0.5x",
                    0.25f to "0.25x"
                ).forEach { (speed, label) ->
                    FilterChip(
                        selected = event.configuration.speedFactor == speed,
                        onClick = { onUpdateSpeedFactor(speed) },
                        label = { Text(label) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("Recursos", style = MaterialTheme.typography.titleMedium)

            Spacer(modifier = Modifier.height(8.dp))

            ResourceStatusRow(
                label = "Overlay PNG",
                selected = event.configuration.overlayImage != null,
                onSelect = { overlayPicker.launch("image/png") },
                onRemove = { onUpdateOverlay(null) }
            )

            Spacer(modifier = Modifier.height(8.dp))

            ResourceStatusRow(
                label = "Música MP3",
                selected = event.configuration.musicFile != null,
                onSelect = { musicPicker.launch("audio/mpeg") },
                onRemove = { onUpdateMusic(null) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    modifier = Modifier.weight(1f),
                    onClick = onOpen
                ) {
                    Text("Abrir")
                }

                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    onClick = onDelete
                ) {
                    Text("Eliminar")
                }
            }
        }
    }
}

@Composable
private fun ResourceStatusRow(
    label: String,
    selected: Boolean,
    onSelect: () -> Unit,
    onRemove: () -> Unit
) {
    Column {
        Text(
            text = if (selected) "$label: seleccionado" else "$label: sin seleccionar",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                modifier = Modifier.weight(1f),
                onClick = onSelect
            ) {
                Text("Seleccionar")
            }

            OutlinedButton(
                modifier = Modifier.weight(1f),
                enabled = selected,
                onClick = onRemove
            ) {
                Text("Quitar")
            }
        }
    }
}

@Composable
private fun EffectSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label)

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}