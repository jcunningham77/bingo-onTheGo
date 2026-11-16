package com.otg.bingo.auth

import com.otg.bingo.previewexport.BaseSnapshotTest
import org.junit.Test

class SignInScreenLayoutSnapshotTest : BaseSnapshotTest() {
    @Test
    fun light() = paparazzi.snapshot { SignInScreenLayoutPreview_Light() }

    @Test
    fun dark() = paparazzi.snapshot { SignInScreenLayoutPreview_Dark() }
}
