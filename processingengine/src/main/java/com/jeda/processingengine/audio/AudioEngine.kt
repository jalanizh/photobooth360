package com.jeda.processingengine.audio

/**
 * Reserved internal audio engine.
 *
 * Current stable implementation delegates final audio replacement to the Media3
 * composition step. This class keeps the module boundary ready for a dedicated
 * MediaCodec audio mixer later.
 */
class AudioEngine {
    fun validate(options: AudioProcessingOptions): Boolean {
        return when (options.policy) {
            AudioTrackPolicy.KEEP_ORIGINAL -> true
            AudioTrackPolicy.REMOVE_ORIGINAL -> true
            AudioTrackPolicy.REPLACE_WITH_MUSIC -> options.music?.file?.exists() == true
        }
    }
}
