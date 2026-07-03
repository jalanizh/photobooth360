package com.jeda.processingengine.media3

import android.os.Looper

/**
 * Helper used by Media3 based steps to ensure calls run on the same Looper.
 */
class Media3ThreadGuard(
    private val looper: Looper
) {
    fun checkCurrentThread() {
        check(Looper.myLooper() == looper) {
            "Media3 Transformer debe ejecutarse en el mismo Looper configurado"
        }
    }
}
