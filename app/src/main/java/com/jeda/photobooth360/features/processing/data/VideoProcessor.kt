package com.jeda.photobooth360.features.processing.data

import android.content.Context
import java.io.File

class VideoProcessor(
    private val context: Context
) {

    fun processVideo(
        inputVideo: File,
        options: VideoProcessingOptions,
        outputVideo: File,
        onSuccess: (File) -> Unit,
        onError: (String) -> Unit
    ) {
        val tempFolder = outputVideo.parentFile ?: context.cacheDir

        if (options.reverse || options.boomerang) {

            val reverseOutput = ProcessingFileHelper.createTempVideoFile(
                baseFolder = tempFolder,
                name = "reverse"
            )

            ReverseVideoProcessor().process(
                inputVideo = inputVideo,
                outputVideo = reverseOutput,
                onSuccess = { reversedFile ->

                    if (options.boomerang) {

                        val boomerangOutput = ProcessingFileHelper.createTempVideoFile(
                            baseFolder = tempFolder,
                            name = "boomerang"
                        )

                        BoomerangProcessor(context).process(
                            normalVideo = inputVideo,
                            reverseVideo = reversedFile,
                            outputVideo = boomerangOutput,
                            onSuccess = { boomerangFile ->

                                applyOverlayAndMusic(
                                    inputVideo = boomerangFile,
                                    options = options,
                                    outputVideo = outputVideo,
                                    onSuccess = onSuccess,
                                    onError = onError
                                )

                            },
                            onError = onError
                        )

                    } else {

                        applyOverlayAndMusic(
                            inputVideo = reversedFile,
                            options = options,
                            outputVideo = outputVideo,
                            onSuccess = onSuccess,
                            onError = onError
                        )

                    }

                },
                onError = onError
            )

        } else {

            applyOverlayAndMusic(
                inputVideo = inputVideo,
                options = options,
                outputVideo = outputVideo,
                onSuccess = onSuccess,
                onError = onError
            )

        }
    }

    private fun applyOverlayAndMusic(
        inputVideo: File,
        options: VideoProcessingOptions,
        outputVideo: File,
        onSuccess: (File) -> Unit,
        onError: (String) -> Unit
    ) {
        OverlayMusicProcessor(
            context = context,
            options = options
        ).process(
            inputVideo = inputVideo,
            outputVideo = outputVideo,
            onSuccess = onSuccess,
            onError = onError
        )
    }
}