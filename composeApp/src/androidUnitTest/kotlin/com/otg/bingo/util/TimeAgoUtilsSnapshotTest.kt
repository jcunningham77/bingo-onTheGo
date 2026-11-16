package com.otg.bingo.util

import com.otg.bingo.previewexport.BaseSnapshotTest
import org.junit.Test

class TimeAgoUtilsSnapshotTest : BaseSnapshotTest() {
    @Test
    fun light() = paparazzi.snapshot { TimeAgoTextPreview_Light() }

    @Test
    fun dark() = paparazzi.snapshot { TimeAgoTextPreview_Dark() }
}
