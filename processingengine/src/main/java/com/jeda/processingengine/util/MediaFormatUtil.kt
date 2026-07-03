package com.jeda.processingengine.util

import android.media.MediaFormat

object MediaFormatUtil {
    fun MediaFormat.stringOrNull(key: String): String? =
        if (containsKey(key)) getString(key) else null

    fun MediaFormat.intOrNull(key: String): Int? =
        if (containsKey(key)) getInteger(key) else null

    fun MediaFormat.longOrNull(key: String): Long? =
        if (containsKey(key)) getLong(key) else null
}
