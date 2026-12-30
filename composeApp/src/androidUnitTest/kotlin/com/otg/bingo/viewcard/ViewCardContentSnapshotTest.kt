package com.otg.bingo.viewcard

import com.otg.bingo.previewexport.BaseSnapshotTest
import org.junit.Test

class ViewCardContentSnapshotTest : BaseSnapshotTest() {
    @Test
    fun cardTileItemDefaultLight() = paparazzi.snapshot { CardTileItemPreview_Default_Light() }

    @Test
    fun cardTileItemDefaultDark() = paparazzi.snapshot { CardTileItemPreview_Default_Dark() }

    @Test
    fun cardTileItemSelectedLight() = paparazzi.snapshot { CardTileItemPreview_Selected_Light() }

    @Test
    fun cardTileItemSelectedDark() = paparazzi.snapshot { CardTileItemPreview_Selected_Dark() }

    @Test
    fun cardTileItemUploadingLight() = paparazzi.snapshot { CardTileItemPreview_Uploading_Light() }

    @Test
    fun cardTileItemUploadingDark() = paparazzi.snapshot { CardTileItemPreview_Uploading_Dark() }

    @Test
    fun cardTileItemDoneLight() = paparazzi.snapshot { CardTileItemPreview_Done_Light() }

    @Test
    fun cardTileItemDoneDark() = paparazzi.snapshot { CardTileItemPreview_Done_Dark() }

    @Test
    fun freeSpaceTileLight() = paparazzi.snapshot { FreeSpaceTilePreview_Light() }

    @Test
    fun freeSpaceTileDark() = paparazzi.snapshot { FreeSpaceTilePreview_Dark() }

    @Test
    fun cardTileShimmerLight() = paparazzi.snapshot { CardTileShimmerPreview_Light() }

    @Test
    fun cardTileShimmerDark() = paparazzi.snapshot { CardTileShimmerPreview_Dark() }

    @Test
    fun viewCardBodyCreateLight() = paparazzi.snapshot { ViewCardBodyPreview_Create_Light() }

    @Test
    fun viewCardBodyCreateDark() = paparazzi.snapshot { ViewCardBodyPreview_Create_Dark() }

    @Test
    fun viewCardBodyOwnLight() = paparazzi.snapshot { ViewCardBodyPreview_Own_Light() }

    @Test
    fun viewCardBodyOwnDark() = paparazzi.snapshot { ViewCardBodyPreview_Own_Dark() }

    @Test
    fun viewCardBodyOtherLight() = paparazzi.snapshot { ViewCardBodyPreview_Other_Light() }

    @Test
    fun viewCardBodyOtherDark() = paparazzi.snapshot { ViewCardBodyPreview_Other_Dark() }

    @Test
    fun viewCardBodyLoadingLight() = paparazzi.snapshot { ViewCardBodyPreview_Loading_Light() }

    @Test
    fun viewCardBodyLoadingDark() = paparazzi.snapshot { ViewCardBodyPreview_Loading_Dark() }
}
