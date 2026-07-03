package com.jeda.processingengine.audio

data class AudioProcessingOptions(
    val policy: AudioTrackPolicy = AudioTrackPolicy.REMOVE_ORIGINAL,
    val music: AudioAsset? = null
)
