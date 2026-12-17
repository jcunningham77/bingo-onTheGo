package com.otg.bingo.viewcard

import com.otg.bingo.previewexport.BaseSnapshotTest
import org.junit.Test

class TileDetailDialogSnapshotTest : BaseSnapshotTest() {
    @Test
    fun incompleteLight() = paparazzi.snapshot { TileDetailContentPreview_Incomplete_Light() }

    @Test
    fun incompleteDark() = paparazzi.snapshot { TileDetailContentPreview_Incomplete_Dark() }

    @Test
    fun completeWithPhotoLight() = paparazzi.snapshot { TileDetailContentPreview_CompleteWithPhoto_Light() }

    @Test
    fun completeWithPhotoDark() = paparazzi.snapshot { TileDetailContentPreview_CompleteWithPhoto_Dark() }

    @Test
    fun confirmArmedLight() = paparazzi.snapshot { TileDetailContentPreview_ConfirmArmed_Light() }

    @Test
    fun confirmArmedDark() = paparazzi.snapshot { TileDetailContentPreview_ConfirmArmed_Dark() }

    @Test
    fun otherPlayerLight() = paparazzi.snapshot { TileDetailContentPreview_OtherPlayer_Light() }

    @Test
    fun otherPlayerDark() = paparazzi.snapshot { TileDetailContentPreview_OtherPlayer_Dark() }
}
