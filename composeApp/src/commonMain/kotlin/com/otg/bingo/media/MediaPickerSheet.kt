package com.otg.bingo.media

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.otg.bingo.util.loggi

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaPickerSheet(
    onDismiss: () -> Unit,
    onSourceSelected: (MediaSource) -> Unit,
) {
    loggi("mediaPickerSheet")
    ModalBottomSheet(onDismissRequest = onDismiss) {
        ListItem(
            headlineContent = { Text("Take Photo") },
            leadingContent = { Icon(Icons.Default.CameraAlt, contentDescription = null) },
            modifier =
                Modifier.clickable {
                    onSourceSelected(MediaSource.CAMERA)
                    onDismiss()
                },
        )
        ListItem(
            headlineContent = { Text("Choose from Library") },
            leadingContent = { Icon(Icons.Default.Photo, contentDescription = null) },
            modifier =
                Modifier.clickable {
                    onSourceSelected(MediaSource.GALLERY)
                    onDismiss()
                },
        )
        Spacer(Modifier.height(32.dp))
    }
}
