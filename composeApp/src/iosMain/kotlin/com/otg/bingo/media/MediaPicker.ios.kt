package com.otg.bingo.media

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.otg.bingo.invokeIosMediaPickerHandler
import com.otg.bingo.util.loggi

actual class MediaPicker(
    private val onResult: (ByteArray?) -> Unit,
) {
    actual fun launch(source: MediaSource) {
        loggi("launch media picker: source = $source")
        invokeIosMediaPickerHandler(this, source)
    }

    /** Called from Swift after the user picks an image (pass JPEG bytes) or cancels (pass null). */
    fun deliverResult(bytes: ByteArray?) {
        onResult(bytes)
    }
}

@Composable
actual fun rememberMediaPicker(onResult: (ByteArray?) -> Unit): MediaPicker =
    remember { MediaPicker(onResult) }
