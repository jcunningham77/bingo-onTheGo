package com.otg.bingo.cards

import com.otg.bingo.previewexport.BaseSnapshotTest
import org.junit.Test

class ViewCardsContentSnapshotTest : BaseSnapshotTest() {
    @Test
    fun light() = paparazzi.snapshot { ViewCardsContentPreview_Light() }

    @Test
    fun dark() = paparazzi.snapshot { ViewCardsContentPreview_Dark() }

    @Test
    fun emptyLight() = paparazzi.snapshot { ViewCardsContentPreview_Empty_Light() }

    @Test
    fun emptyDark() = paparazzi.snapshot { ViewCardsContentPreview_Empty_Dark() }

    @Test
    fun loadingLight() = paparazzi.snapshot { ViewCardsContentPreview_Loading_Light() }

    @Test
    fun loadingDark() = paparazzi.snapshot { ViewCardsContentPreview_Loading_Dark() }
}
