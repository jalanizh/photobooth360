package com.jeda.photobooth360.core.permissions

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

@Composable
fun AppPermissions(

    content: @Composable () -> Unit

) {

    val context = LocalContext.current

    val hasPermissions = remember {

        mutableStateOf(false)

    }

    val launcher = rememberLauncherForActivityResult(

        contract = ActivityResultContracts.RequestMultiplePermissions()

    ) { permissions ->

        hasPermissions.value = permissions.values.all { it }

    }

    LaunchedEffect(Unit) {

        val cameraGranted = ContextCompat.checkSelfPermission(

            context,

            Manifest.permission.CAMERA

        ) == PackageManager.PERMISSION_GRANTED

        val audioGranted = ContextCompat.checkSelfPermission(

            context,

            Manifest.permission.RECORD_AUDIO

        ) == PackageManager.PERMISSION_GRANTED

        if (cameraGranted && audioGranted) {

            hasPermissions.value = true

        } else {

            launcher.launch(

                arrayOf(

                    Manifest.permission.CAMERA,

                    Manifest.permission.RECORD_AUDIO

                )

            )

        }

    }

    if (hasPermissions.value) {

        content()

    }

}