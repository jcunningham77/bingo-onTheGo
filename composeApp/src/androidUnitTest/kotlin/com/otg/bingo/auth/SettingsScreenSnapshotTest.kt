package com.otg.bingo.auth

import com.otg.bingo.previewexport.BaseSnapshotTest
import org.junit.Test

class SettingsScreenSnapshotTest : BaseSnapshotTest() {
    @Test
    fun idleLight() = paparazzi.snapshot { SettingsContentPreview_Idle_Light() }

    @Test
    fun idleDark() = paparazzi.snapshot { SettingsContentPreview_Idle_Dark() }

    @Test
    fun loadingLight() = paparazzi.snapshot { SettingsContentPreview_Loading_Light() }

    @Test
    fun loadingDark() = paparazzi.snapshot { SettingsContentPreview_Loading_Dark() }
}
