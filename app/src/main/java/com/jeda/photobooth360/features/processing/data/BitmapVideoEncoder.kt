package com.jeda.photobooth360.features.processing.data

import android.graphics.Bitmap
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.util.Log
import com.jeda.photobooth360.features.processing.opengl.BitmapFrameRenderer
import com.jeda.photobooth360.features.processing.opengl.CodecInputSurface
import java.io.File

class BitmapVideoEncoder {

    fun encode(
        bitmaps: List<Bitmap>,
        outputFile: File,
        width: Int,
        height: Int,
        frameRate: Int = 15,
        bitRate: Int = 4_000_000
    ) {
        if (bitmaps.isEmpty()) {
            throw IllegalArgumentException("No hay frames para codificar")
        }

        val format = MediaFormat.createVideoFormat(
            MediaFormat.MIMETYPE_VIDEO_AVC,
            width,
            height
        ).apply {
            setInteger(
                MediaFormat.KEY_COLOR_FORMAT,
                MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface
            )
            setInteger(MediaFormat.KEY_BIT_RATE, bitRate)
            setInteger(MediaFormat.KEY_FRAME_RATE, frameRate)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
        }

        val encoder = MediaCodec.createEncoderByType(
            MediaFormat.MIMETYPE_VIDEO_AVC
        )

        encoder.configure(
            format,
            null,
            null,
            MediaCodec.CONFIGURE_FLAG_ENCODE
        )

        val inputSurface = encoder.createInputSurface()
        val codecInputSurface = CodecInputSurface(inputSurface)

        val muxer = MediaMuxer(
            outputFile.absolutePath,
            MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4
        )

        val bufferInfo = MediaCodec.BufferInfo()

        var muxerStarted = false
        var trackIndex = -1

        encoder.start()

        codecInputSurface.makeCurrent()

        val renderer = BitmapFrameRenderer()
        renderer.init()

        try {
            val frameDurationNs = 1_000_000_000L / frameRate

            bitmaps.forEachIndexed { index, bitmap ->

                renderer.draw(
                    bitmap = bitmap,
                    width = width,
                    height = height
                )

                codecInputSurface.setPresentationTime(
                    index * frameDurationNs
                )

                codecInputSurface.swapBuffers()

                drainEncoder(
                    encoder = encoder,
                    muxer = muxer,
                    bufferInfo = bufferInfo,
                    endOfStream = false,
                    onFormatChanged = { newFormat ->
                        if (!muxerStarted) {
                            trackIndex = muxer.addTrack(newFormat)
                            muxer.start()
                            muxerStarted = true
                        }
                    },
                    onSample = { encodedData, info ->
                        if (muxerStarted && trackIndex >= 0) {
                            muxer.writeSampleData(
                                trackIndex,
                                encodedData,
                                info
                            )
                        }
                    }
                )
            }

            encoder.signalEndOfInputStream()

            drainEncoder(
                encoder = encoder,
                muxer = muxer,
                bufferInfo = bufferInfo,
                endOfStream = true,
                onFormatChanged = { newFormat ->
                    if (!muxerStarted) {
                        trackIndex = muxer.addTrack(newFormat)
                        muxer.start()
                        muxerStarted = true
                    }
                },
                onSample = { encodedData, info ->
                    if (muxerStarted && trackIndex >= 0) {
                        muxer.writeSampleData(
                            trackIndex,
                            encodedData,
                            info
                        )
                    }
                }
            )

        } finally {
            renderer.release()
            codecInputSurface.release()
            encoder.stop()
            encoder.release()

            if (muxerStarted) {
                muxer.stop()
            }

            muxer.release()
        }

        Log.d(
            "PhotoBooth360",
            "Bitmap video creado: ${outputFile.absolutePath}"
        )
    }

    private fun drainEncoder(
        encoder: MediaCodec,
        muxer: MediaMuxer,
        bufferInfo: MediaCodec.BufferInfo,
        endOfStream: Boolean,
        onFormatChanged: (MediaFormat) -> Unit,
        onSample: (java.nio.ByteBuffer, MediaCodec.BufferInfo) -> Unit
    ) {
        while (true) {
            val outputBufferIndex = encoder.dequeueOutputBuffer(
                bufferInfo,
                10_000
            )

            when {
                outputBufferIndex == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                    if (!endOfStream) {
                        break
                    }
                }

                outputBufferIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                    onFormatChanged(encoder.outputFormat)
                }

                outputBufferIndex >= 0 -> {
                    val encodedData =
                        encoder.getOutputBuffer(outputBufferIndex)
                            ?: throw RuntimeException("Buffer de salida nulo")

                    if (bufferInfo.size > 0) {
                        encodedData.position(bufferInfo.offset)
                        encodedData.limit(bufferInfo.offset + bufferInfo.size)

                        onSample(encodedData, bufferInfo)
                    }

                    encoder.releaseOutputBuffer(outputBufferIndex, false)

                    if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                        break
                    }
                }
            }
        }
    }
}