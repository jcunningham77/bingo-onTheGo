package com.otg.bingo

import com.otg.bingo.media.MediaPicker
import com.otg.bingo.media.MediaSource

private var mediaPickerHandler: ((MediaPicker, MediaSource) -> Unit)? = null

/** Called from Swift to register the platform media picker (e.g. in ContentView.makeUIViewController). */
fun registerIosMediaPickerHandler(handler: (MediaPicker, MediaSource) -> Unit) {
    mediaPickerHandler = handler
}

/** Called from Kotlin (MediaPicker.ios.kt) to invoke the registered handler. */
fun invokeIosMediaPickerHandler(
    picker: MediaPicker,
    source: MediaSource,
) {
    mediaPickerHandler?.invoke(picker, source)
}
