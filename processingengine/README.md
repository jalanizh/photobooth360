# processing-engine

Módulo de procesamiento de video para PhotoBooth360.

## Integración

En `settings.gradle.kts`:

```kotlin
include(":processing-engine")
```

En `app/build.gradle.kts`:

```kotlin
implementation(project(":processing-engine"))
```

## API pública recomendada

La app debe usar únicamente `com.jeda.processingengine.api`.

```kotlin
val engine = VideoEngine
    .builder(context)
    .workingDirectory(File(context.cacheDir, "video-engine"))
    .build()

val request = VideoProcessingRequest(
    inputFile = originalFile,
    outputFile = finalFile,
    config = VideoEngineConfig.fromPreset(
        preset = ProcessingPreset.REVERSE,
        quality = ProcessingQuality.FHD_1080P,
        overlay = overlayPath?.let { VideoOverlay(File(it)) },
        music = musicPath?.let { VideoMusic(File(it), loop = true) }
    )
)

engine.process(
    request = request,
    callback = object : VideoEngineCallback {
        override fun onProgress(progress: VideoProgress) {
            // actualizar UI
        }

        override fun onCompleted(result: VideoProcessingResult) {
            // abrir ResultScreen con result.outputFile
        }

        override fun onError(message: String, throwable: Throwable?) {
            // mostrar error
        }
    }
)
```

## Estado actual

Incluye:

- API pública (`api`)
- pipeline estable
- overlay + música + slow motion con Media3
- reverse/boomerang con pipeline de compatibilidad
- renderer base OpenGL
- decoder/encoder base
- audio/media3 placeholders no vacíos para expansión controlada

La carpeta `api` es la frontera pública del módulo. La app no debería importar clases de `core`, `pipeline`, `decoder`, `encoder` ni `renderer` directamente.
