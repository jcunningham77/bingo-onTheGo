package com.otg.bingo.viewcard

import com.otg.bingo.previewexport.BaseSnapshotTest
import org.junit.Test

class BingoCardNameplateSnapshotTest : BaseSnapshotTest() {
    @Test
    fun defaultLight() = paparazzi.snapshot { BingoCardNameplatePreview_Default_Light() }

    @Test
    fun defaultDark() = paparazzi.snapshot { BingoCardNameplatePreview_Default_Dark() }

    @Test
    fun completeLight() = paparazzi.snapshot { BingoCardNameplatePreview_Complete_Light() }

    @Test
    fun completeDark() = paparazzi.snapshot { BingoCardNameplatePreview_Complete_Dark() }

    @Test
    fun verifiedLight() = paparazzi.snapshot { BingoCardNameplatePreview_Verified_Light() }

    @Test
    fun verifiedDark() = paparazzi.snapshot { BingoCardNameplatePreview_Verified_Dark() }

    @Test
    fun completeAndVerifiedLight() = paparazzi.snapshot { BingoCardNameplatePreview_CompleteAndVerified_Light() }

    @Test
    fun completeAndVerifiedDark() = paparazzi.snapshot { BingoCardNameplatePreview_CompleteAndVerified_Dark() }

    @Test
    fun shimmerLight() = paparazzi.snapshot { BingoCardNameplateShimmerPreview_Light() }

    @Test
    fun shimmerDark() = paparazzi.snapshot { BingoCardNameplateShimmerPreview_Dark() }
}
