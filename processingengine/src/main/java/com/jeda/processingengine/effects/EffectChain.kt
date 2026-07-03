package com.jeda.processingengine.effects

class EffectChain(
    private val effects: List<VideoEffect>
) {
    fun isEnabled(type: VideoEffectType): Boolean =
        effects.any { it.type == type && it.enabled }

    fun enabledEffects(): List<VideoEffect> = effects.filter { it.enabled }
}
