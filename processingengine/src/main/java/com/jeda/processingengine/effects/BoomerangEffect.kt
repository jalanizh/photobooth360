package com.jeda.processingengine.effects

data class BoomerangEffect(
    override val enabled: Boolean
) : VideoEffect {
    override val type: VideoEffectType = VideoEffectType.BOOMERANG
}
