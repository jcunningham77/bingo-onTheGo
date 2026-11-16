package com.otg.bingo.navigation

import com.otg.bingo.previewexport.BaseSnapshotTest
import org.junit.Test

class NavUtilsSnapshotTest : BaseSnapshotTest() {
    @Test
    fun brandingTopBarLight() = paparazzi.snapshot { BrandingTopBarPreview_Light() }

    @Test
    fun brandingTopBarDark() = paparazzi.snapshot { BrandingTopBarPreview_Dark() }

    @Test
    fun brandingTopBarWithAvatarLight() = paparazzi.snapshot { BrandingTopBarWithAvatarPreview_Light() }

    @Test
    fun brandingTopBarWithAvatarDark() = paparazzi.snapshot { BrandingTopBarWithAvatarPreview_Dark() }

    @Test
    fun avatarLight() = paparazzi.snapshot { AvatarPreview_Light() }

    @Test
    fun avatarDark() = paparazzi.snapshot { AvatarPreview_Dark() }

    @Test
    fun brandBannerLight() = paparazzi.snapshot { BrandBannerPreview_Light() }

    @Test
    fun brandBannerDark() = paparazzi.snapshot { BrandBannerPreview_Dark() }

    @Test
    fun brandBannerTextLight() = paparazzi.snapshot { BrandBannerTextPreview_Light() }

    @Test
    fun brandBannerTextDark() = paparazzi.snapshot { BrandBannerTextPreview_Dark() }

    @Test
    fun brandBannerStackedTextLight() = paparazzi.snapshot { BrandBannerStackedTextPreview_Light() }

    @Test
    fun brandBannerStackedTextDark() = paparazzi.snapshot { BrandBannerStackedTextPreview_Dark() }
}
