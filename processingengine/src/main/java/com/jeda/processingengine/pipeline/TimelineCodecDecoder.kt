package com.jeda.processingengine.pipeline

import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import java.io.File
import java.nio.ByteBuffer

class TimelineCodecDecoder {

    fun decodeAllFrames(
        inputFile: File,
        decoderSurface: CodecDecoderSurface,
        onFrameDecoded: (presentationTimeUs: Long, textureId: Int) -> Unit,
        onComplete: () -> Unit,
        onError: (String, Throwable?) -> Unit
    ) {
        val extractor = MediaExtractor()
        var decoder: MediaCodec? = null

        try {
            extractor.setDataSource(inputFile.absolutePath)

            val trackIndex = TimelineCodecFrameReader().findVideoTrack(extractor)
            extractor.selectTrack(trackIndex)

            val format = extractor.getTrackFormat(trackIndex)
            val mime = format.getString(MediaFormat.KEY_MIME)
                ?: throw IllegalArgumentException("Mime type inválido")

            decoder = MediaCodec.createDecoderByType(mime)

            decoder.configure(
                format,
                decoderSurface.surface,
                null,
                0
            )

            decoder.start()

            val bufferInfo = MediaCodec.BufferInfo()
            var inputDone = false
            var outputDone = false

            while (!outputDone) {

                if (!inputDone) {
                    val inputBufferIndex = decoder.dequeueInputBuffer(10_000)

                    if (inputBufferIndex >= 0) {
                        val inputBuffer: ByteBuffer? =
                            decoder.getInputBuffer(inputBufferIndex)

                        val sampleSize = extractor.readSampleData(
                            inputBuffer!!,
                            0
                        )

                        if (sampleSize < 0) {
                            decoder.queueInputBuffer(
                                inputBufferIndex,
                                0,
                                0,
                                0L,
                                MediaCodec.BUFFER_FLAG_END_OF_STREAM
                            )

                            inputDone = true
                        } else {
                            val presentationTimeUs =
                                extractor.sampleTime

                            decoder.queueInputBuffer(
                                inputBufferIndex,
                                0,
                                sampleSize,
                                presentationTimeUs,
                                0
                            )

                            extractor.advance()
                        }
                    }
                }

                val outputBufferIndex =
                    decoder.dequeueOutputBuffer(bufferInfo, 10_000)

                when {
                    outputBufferIndex == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                        // Esperar
                    }

                    outputBufferIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        // No necesitamos hacer nada por ahora
                    }

                    outputBufferIndex >= 0 -> {
                        val doRender = bufferInfo.size > 0

                        decoder.releaseOutputBuffer(
                            outputBufferIndex,
                            doRender
                        )

                        if (doRender) {
                            decoderSurface.awaitFrame()

                            onFrameDecoded(
                                bufferInfo.presentationTimeUs,
                                decoderSurface.textureId
                            )
                        }

                        if (
                            bufferInfo.flags and
                            MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0
                        ) {
                            outputDone = true
                        }
                    }
                }
            }

            onComplete()

        } catch (e: Exception) {
            onError(e.message ?: "Error decodificando video", e)
        } finally {
            try {
                decoder?.stop()
            } catch (_: Exception) {
            }

            try {
                decoder?.release()
            } catch (_: Exception) {
            }

            extractor.release()
        }
    }
}