package com.jeda.processingengine.pipeline

import android.graphics.Bitmap
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.util.Log
import com.jeda.processingengine.encoder.BitmapFrameRenderer
import com.jeda.processingengine.encoder.CodecInputSurface
import java.io.File
import java.nio.ByteBuffer

class StreamingBitmapVideoEncoder {

    fun encode(
        outputFile: File,
        width: Int,
        height: Int,
        frameRate: Int,
        bitRate: Int,
        frameCount: Int,
        onProgress: (Float) -> Unit,
        onError: (String, Throwable?) -> Unit,
        frameProvider: (frameIndex: Int) -> Bitmap?
    ): Boolean {
        var encoder: MediaCodec? = null
        var muxer: MediaMuxer? = null
        var inputSurface: CodecInputSurface? = null
        var renderer: BitmapFrameRenderer? = null

        return try {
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

            encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
            encoder.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)

            inputSurface = CodecInputSurface(encoder.createInputSurface())
            muxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)

            val bufferInfo = MediaCodec.BufferInfo()
            var muxerStarted = false
            var trackIndex = -1

            encoder.start()
            inputSurface.makeCurrent()

            renderer = BitmapFrameRenderer()
            renderer.init()

            val frameDurationNs = 1_000_000_000L / frameRate

            for (index in 0 until frameCount) {
                val bitmap = frameProvider(index)
                if (bitmap != null) {
                    renderer.draw(bitmap, width, height)
                    inputSurface.setPresentationTime(index * frameDurationNs)
                    inputSurface.swapBuffers()
                }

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
                            muxer.writeSampleData(trackIndex, encodedData, info)
                        }
                    }
                )

                onProgress((index + 1).toFloat() / frameCount.toFloat())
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
                        muxer.writeSampleData(trackIndex, encodedData, info)
                    }
                }
            )

            true
        } catch (e: Exception) {
            Log.e("PhotoBooth360", "Error StreamingBitmapVideoEncoder", e)
            onError(e.message ?: "Error codificando timeline", e)
            false
        } finally {
            try { renderer?.release() } catch (_: Exception) {}
            try { inputSurface?.release() } catch (_: Exception) {}
            try { encoder?.stop() } catch (_: Exception) {}
            try { encoder?.release() } catch (_: Exception) {}
            try { muxer?.stop() } catch (_: Exception) {}
            try { muxer?.release() } catch (_: Exception) {}
        }
    }

    private fun drainEncoder(
        encoder: MediaCodec,
        muxer: MediaMuxer,
        bufferInfo: MediaCodec.BufferInfo,
        endOfStream: Boolean,
        onFormatChanged: (MediaFormat) -> Unit,
        onSample: (ByteBuffer, MediaCodec.BufferInfo) -> Unit
    ) {
        while (true) {
            val outputBufferIndex = encoder.dequeueOutputBuffer(bufferInfo, 10_000)

            when {
                outputBufferIndex == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                    if (!endOfStream) break
                }

                outputBufferIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                    onFormatChanged(encoder.outputFormat)
                }

                outputBufferIndex >= 0 -> {
                    val encodedData = encoder.getOutputBuffer(outputBufferIndex)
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
