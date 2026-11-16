package com.otg.bingo.auth

import com.otg.bingo.previewexport.BaseSnapshotTest
import org.junit.Test

class EmailSignInScreenSnapshotTest : BaseSnapshotTest() {
    @Test
    fun light() = paparazzi.snapshot { EmailSignInScreenPreview_Light() }

    @Test
    fun dark() = paparazzi.snapshot { EmailSignInScreenPreview_Dark() }
}
