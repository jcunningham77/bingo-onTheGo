package com.otg.bingo.createcard.gamethemes

import com.otg.bingo.previewexport.BaseSnapshotTest
import org.junit.Test

class GameThemesPagerSnapshotTest : BaseSnapshotTest() {
    @Test
    fun light() = paparazzi.snapshot { GameThemesPagerPreview_Light() }

    @Test
    fun dark() = paparazzi.snapshot { GameThemesPagerPreview_Dark() }
}
