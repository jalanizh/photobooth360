package com.jeda.processingengine.effects

data class OverlayPngEffect(
    val overlayPath: String?
) : VideoEffect {
    override val type: VideoEffectType = VideoEffectType.OVERLAY
    override val enabled: Boolean = !overlayPath.isNullOrBlank()
}
