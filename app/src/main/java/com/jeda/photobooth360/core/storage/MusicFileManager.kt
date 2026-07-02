package com.jeda.photobooth360.core.storage

import android.content.Context
import android.net.Uri
import java.io.File

class MusicFileManager(
    private val context: Context
) {
    fun copyMusicToEventFolder(
        eventName: String,
        uriString: String
    ): String? {
        return try {
            val uri = Uri.parse(uriString)

            val safeEventName = eventName
                .trim()
                .replace(" ", "_")
                .replace(Regex("[^A-Za-z0-9_]"), "")

            val folder = File(
                context.getExternalFilesDir(null),
                "PhotoBooth360/Eventos/$safeEventName/Music"
            )

            if (!folder.exists()) {
                folder.mkdirs()
            }

            val outputFile = File(folder, "music.mp3")

            context.contentResolver.openInputStream(uri)?.use { input ->
                outputFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }

            outputFile.absolutePath

        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}