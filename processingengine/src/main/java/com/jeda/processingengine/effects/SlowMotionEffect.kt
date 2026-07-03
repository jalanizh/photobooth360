package com.jeda.processingengine.effects

data class SlowMotionEffect(
    val speedFactor: Float
) : VideoEffect {
    override val type: VideoEffectType = VideoEffectType.SLOW_MOTION
    override val enabled: Boolean = speedFactor > 0f && speedFactor < 1f
}
