package com.jeda.processingengine.effects

data class ReverseEffect(
    override val enabled: Boolean
) : VideoEffect {
    override val type: VideoEffectType = VideoEffectType.REVERSE
}
