package com.jeda.processingengine.pipeline

import java.io.File

interface PipelineStep {
    val name: String

    fun execute(
        inputFile: File,
        outputFile: File,
        onProgress: (Float) -> Unit,
        onSuccess: (File) -> Unit,
        onError: (String, Throwable?) -> Unit
    )
}
