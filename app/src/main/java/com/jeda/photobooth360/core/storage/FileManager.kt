package com.jeda.photobooth360.core.storage

import android.content.Context
import android.os.Environment
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FileManager(
    context: Context
) {
    private val rootFolder = File(
        context.getExternalFilesDir(Environment.DIRECTORY_MOVIES),
        "PhotoBooth360"
    )

    init {
        if (!rootFolder.exists()) {
            rootFolder.mkdirs()
        }
    }

    fun createVideoFile(): File {
        val folder = File(rootFolder, "Originales")

        if (!folder.exists()) {
            folder.mkdirs()
        }

        return File(folder, createVideoFileName())
    }

    fun createEventVideoFile(eventName: String): File {
        val safeEventName = eventName
            .trim()
            .replace(" ", "_")
            .replace(Regex("[^A-Za-z0-9_]"), "")

        val folder = File(
            rootFolder,
            "Eventos/$safeEventName/Originales"
        )

        if (!folder.exists()) {
            folder.mkdirs()
        }

        return File(folder, createVideoFileName())
    }

    private fun createVideoFileName(): String {
        val date = SimpleDateFormat(
            "yyyyMMdd_HHmmss",
            Locale.getDefault()
        ).format(Date())

        return "VIDEO_$date.mp4"
    }

    fun createProcessedVideoFile(eventName: String): File {
        val safeEventName = eventName
            .trim()
            .replace(" ", "_")
            .replace(Regex("[^A-Za-z0-9_]"), "")

        val folder = File(
            rootFolder,
            "Eventos/$safeEventName/Procesados"
        )

        if (!folder.exists()) {
            folder.mkdirs()
        }

        return File(folder, createVideoFileName())
    }

    fun getProcessedVideos(eventName: String): List<File> {
        val safeEventName = eventName
            .trim()
            .replace(" ", "_")
            .replace(Regex("[^A-Za-z0-9_]"), "")

        val folder = File(
            rootFolder,
            "Eventos/$safeEventName/Procesados"
        )

        if (!folder.exists()) return emptyList()

        return folder
            .listFiles { file ->
                file.isFile && file.extension.lowercase() == "mp4"
            }
            ?.sortedByDescending { it.lastModified() }
            ?: emptyList()
    }

}