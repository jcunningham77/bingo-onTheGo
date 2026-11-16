package com.otg.bingo.media

import com.otg.bingo.previewexport.BaseSnapshotTest
import org.junit.Test

class MediaPickerSheetSnapshotTest : BaseSnapshotTest() {
    @Test
    fun light() = paparazzi.snapshot { MediaPickerSheetPreview_Light() }

    @Test
    fun dark() = paparazzi.snapshot { MediaPickerSheetPreview_Dark() }
}
