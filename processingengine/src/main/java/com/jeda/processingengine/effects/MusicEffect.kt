package com.jeda.processingengine.effects

data class MusicEffect(
    val musicPath: String?
) : VideoEffect {
    override val type: VideoEffectType = VideoEffectType.MUSIC
    override val enabled: Boolean = !musicPath.isNullOrBlank()
}
