package com.otg.bingo.viewcard

import com.otg.bingo.previewexport.BaseSnapshotTest
import org.junit.Test

class BingoCelebrationOverlaySnapshotTest : BaseSnapshotTest() {
    @Test
    fun liveLight() = paparazzi.snapshot { BingoCelebrationOverlayLivePreview_Light() }

    @Test
    fun liveDark() = paparazzi.snapshot { BingoCelebrationOverlayLivePreview_Dark() }

    @Test
    fun animationLight() = paparazzi.snapshot { BingoCelebrationAnimationPreview_Light() }

    @Test
    fun animationDark() = paparazzi.snapshot { BingoCelebrationAnimationPreview_Dark() }

    @Test
    fun animationInProgressLight() = paparazzi.snapshot { BingoCelebrationAnimationInProgressPreview_Light() }

    @Test
    fun animationInProgressDark() = paparazzi.snapshot { BingoCelebrationAnimationInProgressPreview_Dark() }

    @Test
    fun promptLight() = paparazzi.snapshot { BingoCelebrationPromptPreview_Light() }

    @Test
    fun promptDark() = paparazzi.snapshot { BingoCelebrationPromptPreview_Dark() }
}
