package com.jeda.processingengine.pipeline

import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import com.jeda.processingengine.api.timeline.TimelineRenderPlan
import com.jeda.processingengine.opengl.EncoderInputSurface
import com.jeda.processingengine.opengl.OesTextureRenderer
import java.io.File

class TimelineTextureEncoder {

    fun encode(
        outputFile: File,
        plan: TimelineRenderPlan,
        width: Int,
        height: Int,
        bitRate: Int = 8_000_000,
        onProgress: (Float) -> Unit,
        onError: (String, Throwable?) -> Unit,
        frameProvider: (frameIndex: Int) -> TimelineTextureFrame?
    ): Boolean {
        var encoder: MediaCodec? = null
        var muxer: MediaMuxer? = null
        var inputSurface: EncoderInputSurface? = null
        var renderer: OesTextureRenderer? = null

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
                setInteger(MediaFormat.KEY_FRAME_RATE, plan.frameRate)
                setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
            }

            encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
            encoder.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)

            inputSurface = EncoderInputSurface(encoder.createInputSurface())
            muxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)

            encoder.start()
            inputSurface.makeCurrent()

            renderer = OesTextureRenderer()
            renderer.init()

            val bufferInfo = MediaCodec.BufferInfo()
            var muxerStarted = false
            var trackIndex = -1

            plan.frames.forEachIndexed { index, planFrame ->
                val frame = frameProvider(index) ?: return@forEachIndexed

                renderer.draw(
                    textureId = frame.textureId,
                    width = width,
                    height = height
                )

                inputSurface.setPresentationTime(planFrame.outputTimeUs * 1000L)
                inputSurface.swapBuffers()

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
                    onSample = { data, info ->
                        if (muxerStarted && trackIndex >= 0) {
                            muxer.writeSampleData(trackIndex, data, info)
                        }
                    }
                )

                onProgress((index + 1).toFloat() / plan.frames.size.toFloat())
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
                onSample = { data, info ->
                    if (muxerStarted && trackIndex >= 0) {
                        muxer.writeSampleData(trackIndex, data, info)
                    }
                }
            )

            onProgress(1f)
            true
        } catch (e: Exception) {
            onError(e.message ?: "Error codificando timeline texture", e)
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
        onSample: (java.nio.ByteBuffer, MediaCodec.BufferInfo) -> Unit
    ) {
        while (true) {
            val index = encoder.dequeueOutputBuffer(bufferInfo, 10_000)

            when {
                index == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                    if (!endOfStream) break
                }

                index == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                    onFormatChanged(encoder.outputFormat)
                }

                index >= 0 -> {
                    val encodedData = encoder.getOutputBuffer(index)
                        ?: throw RuntimeException("Encoder output buffer null")

                    if (bufferInfo.size > 0) {
                        encodedData.position(bufferInfo.offset)
                        encodedData.limit(bufferInfo.offset + bufferInfo.size)
                        onSample(encodedData, bufferInfo)
                    }

                    encoder.releaseOutputBuffer(index, false)

                    if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                        break
                    }
                }
            }
        }
    }
}
