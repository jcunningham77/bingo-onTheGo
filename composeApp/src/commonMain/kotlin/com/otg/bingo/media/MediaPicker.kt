package com.otg.bingo.media

import androidx.compose.runtime.Composable

enum class MediaSource { CAMERA, GALLERY }

/**
 * Platform-specific media picker handle. Call [launch] from a click handler to
 * open the camera or gallery. Obtain an instance via [rememberMediaPicker].
 */
expect class MediaPicker {
    fun launch(source: MediaSource)
}

/**
 * Creates and remembers a [MediaPicker]. [onResult] is called on the main thread
 * with the captured image bytes, or null if the user cancelled.
 */
@Composable
expect fun rememberMediaPicker(onResult: (ByteArray?) -> Unit): MediaPicker
