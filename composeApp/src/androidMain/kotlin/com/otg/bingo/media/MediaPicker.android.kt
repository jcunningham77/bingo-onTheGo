package com.otg.bingo.media

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import java.io.File

actual class MediaPicker(
    private val launchCamera: (Uri) -> Unit,
    private val launchGallery: () -> Unit,
    private val createCameraUri: () -> Uri,
) {
    actual fun launch(source: MediaSource) {
        when (source) {
            MediaSource.CAMERA -> launchCamera(createCameraUri())
            MediaSource.GALLERY -> launchGallery()
        }
    }
}

@Composable
actual fun rememberMediaPicker(onResult: (ByteArray?) -> Unit): MediaPicker {
    val context = LocalContext.current
    var currentCameraUri by remember { mutableStateOf<Uri?>(null) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val cameraLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.TakePicture(),
        ) { success ->
            if (success) {
                val bytes =
                    currentCameraUri?.let { uri ->
                        context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    }
                onResult(bytes)
            } else {
                onResult(null)
            }
        }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission(),
        ) { granted ->
            if (granted) {
                val uri = pendingCameraUri ?: return@rememberLauncherForActivityResult
                currentCameraUri = uri
                pendingCameraUri = null
                cameraLauncher.launch(uri)
            } else {
                pendingCameraUri = null
                onResult(null)
            }
        }

    val galleryLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.GetContent(),
        ) { uri ->
            val bytes =
                uri?.let {
                    context.contentResolver.openInputStream(it)?.use { stream -> stream.readBytes() }
                }
            onResult(bytes)
        }

    return remember(cameraLauncher, permissionLauncher, galleryLauncher) {
        MediaPicker(
            launchCamera = { uri ->
                val granted =
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.CAMERA,
                    ) == PackageManager.PERMISSION_GRANTED
                if (granted) {
                    currentCameraUri = uri
                    cameraLauncher.launch(uri)
                } else {
                    pendingCameraUri = uri
                    permissionLauncher.launch(Manifest.permission.CAMERA)
                }
            },
            launchGallery = { galleryLauncher.launch("image/*") },
            createCameraUri = {
                val file = File.createTempFile("camera_capture", ".jpg", context.cacheDir)
                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            },
        )
    }
}
