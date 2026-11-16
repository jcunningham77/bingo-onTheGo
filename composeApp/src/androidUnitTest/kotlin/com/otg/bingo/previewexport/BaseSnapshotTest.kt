package com.otg.bingo.previewexport

import android.content.Context
import app.cash.paparazzi.Paparazzi
import com.android.ide.common.rendering.api.SessionParams
import org.junit.Before
import org.junit.Rule

/**
 * `org.jetbrains.compose.resources.AndroidContextProvider.ANDROID_CONTEXT` is populated by a
 * ContentProvider the real app's manifest merge wires up at install time. Paparazzi's Robolectric
 * environment never installs that provider, so any composable using `painterResource` throws
 * `MissingResourceException` unless we set it ourselves. The holder class/property are Kotlin
 * `internal` (a different Gradle module), so plain Kotlin code can't call the setter directly —
 * reflection bypasses that compile-time-only restriction; the JVM-level accessor is public.
 */
private fun initComposeResourcesAndroidContext(context: Context) {
    val holderClass = Class.forName("org.jetbrains.compose.resources.AndroidContextProvider")
    val companion = holderClass.getField("Companion").get(null)
    val setter = companion.javaClass.getMethod("setANDROID_CONTEXT", Context::class.java)
    setter.invoke(companion, context)
}

/**
 * Shared Paparazzi harness for every preview-snapshot test. `RenderingMode.SHRINK` crops each
 * render to the composable's actual content size instead of a full device screen (Paparazzi's
 * default), which is what makes the generated contact sheet readable.
 */
abstract class BaseSnapshotTest {
    @get:Rule
    val paparazzi = Paparazzi(renderingMode = SessionParams.RenderingMode.SHRINK)

    @Before
    fun setUpComposeResources() {
        initComposeResourcesAndroidContext(paparazzi.context)
    }
}
