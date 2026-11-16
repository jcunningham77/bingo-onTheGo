package com.otg.bingo.cards

import com.otg.bingo.previewexport.BaseSnapshotTest
import org.junit.Test

class MyCardsScreenSnapshotTest : BaseSnapshotTest() {
    @Test
    fun cardItemLight() = paparazzi.snapshot { CardItemPreview_Light() }

    @Test
    fun cardItemDark() = paparazzi.snapshot { CardItemPreview_Dark() }

    @Test
    fun cardItemCompleteLight() = paparazzi.snapshot { CardItemPreview_Complete_Light() }

    @Test
    fun cardItemCompleteDark() = paparazzi.snapshot { CardItemPreview_Complete_Dark() }

    @Test
    fun cardItemWithDeltaLight() = paparazzi.snapshot { CardItemPreview_WithDelta_Light() }

    @Test
    fun cardItemWithDeltaDark() = paparazzi.snapshot { CardItemPreview_WithDelta_Dark() }
}
