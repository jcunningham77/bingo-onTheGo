package com.otg.bingo.auth

import com.otg.bingo.previewexport.BaseSnapshotTest
import org.junit.Test

class SignInButtonsSnapshotTest : BaseSnapshotTest() {
    @Test
    fun googleSignInButtonLight() = paparazzi.snapshot { GoogleSignInButtonPreview_Light() }

    @Test
    fun googleSignInButtonDark() = paparazzi.snapshot { GoogleSignInButtonPreview_Dark() }

    @Test
    fun emailSignInButtonLight() = paparazzi.snapshot { EmailSignInButtonPreview_Light() }

    @Test
    fun emailSignInButtonDark() = paparazzi.snapshot { EmailSignInButtonPreview_Dark() }

    // AppleSignInButton's icon resource (apple_icon) is stored as a raw SVG rather than a vector
    // drawable. Compose Multiplatform's Android resource reader only supports SVG on non-Android
    // targets ("Android platform doesn't support SVG format") — this is a real app bug, not a
    // Paparazzi limitation: painterResource(Res.drawable.apple_icon) would throw the same way on
    // a real Android device/Android Studio preview. Flagged separately; no snapshot test for it.

    @Test
    fun facebookSignInButtonLight() = paparazzi.snapshot { FacebookSignInButtonPreview_Light() }

    @Test
    fun facebookSignInButtonDark() = paparazzi.snapshot { FacebookSignInButtonPreview_Dark() }
}
