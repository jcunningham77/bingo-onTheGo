package com.otg.bingo.leaderboard

import com.otg.bingo.previewexport.BaseSnapshotTest
import org.junit.Test

class LeaderboardScreenSnapshotTest : BaseSnapshotTest() {
    // LeaderboardContent (non-Loading states) unconditionally composes AdMrecSlot, which calls
    // koinInject<EntitlementRepository>() / koinInject<StateFlow<AdConfig>>() — there is no
    // running Koin application in this harness, so these throw "KoinApplication has not been
    // started". No snapshot tests for LeaderboardContentPreview_* / *WithDeltasPreview_* until
    // a fake Koin module is wired in for this harness; their Phase 1 @Preview coverage is
    // unaffected, but note that Android Studio's own preview renderer has no Koin app running
    // either, so these two previews likely fail to render there too — worth a look outside this
    // task's scope.

    @Test
    fun contentLoadingLight() = paparazzi.snapshot { LeaderboardContentPreview_Loading_Light() }

    @Test
    fun contentLoadingDark() = paparazzi.snapshot { LeaderboardContentPreview_Loading_Dark() }

    @Test
    fun userRowLight() = paparazzi.snapshot { LeaderboardUserRowPreview_Light() }

    @Test
    fun userRowDark() = paparazzi.snapshot { LeaderboardUserRowPreview_Dark() }

    @Test
    fun userRowWithDeltaLight() = paparazzi.snapshot { LeaderboardUserRowPreview_WithDelta_Light() }

    @Test
    fun userRowWithDeltaDark() = paparazzi.snapshot { LeaderboardUserRowPreview_WithDelta_Dark() }

    @Test
    fun floatingDeltaLabelLight() = paparazzi.snapshot { FloatingDeltaLabelPreview_Light() }

    @Test
    fun floatingDeltaLabelDark() = paparazzi.snapshot { FloatingDeltaLabelPreview_Dark() }
}
