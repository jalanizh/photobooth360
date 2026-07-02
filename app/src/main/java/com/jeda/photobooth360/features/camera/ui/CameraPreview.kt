package com.jeda.photobooth360.features.camera.ui


import android.content.Context
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun CameraPreview(
    modifier: Modifier = Modifier,
    onPreviewCreated: (PreviewView) -> Unit
) {

    AndroidView(

        modifier = modifier,

        factory = { context: Context ->

            PreviewView(context).apply {

                scaleType = PreviewView.ScaleType.FILL_CENTER

                implementationMode =
                    PreviewView.ImplementationMode.COMPATIBLE

                onPreviewCreated(this)

            }

        }

    )

}