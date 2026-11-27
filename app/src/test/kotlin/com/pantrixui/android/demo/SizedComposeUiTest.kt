package com.pantrixui.android.demo

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import org.robolectric.RuntimeEnvironment

/**
 * Runs [block] in a window [width] by [height] dp large, at one pixel to the dp: the window a test of a page, a card
 * or the shell is drawn in. Robolectric gives the window the qualifiers before the test's activity is made, and every
 * test after it starts again from `robolectric.properties`.
 */
@OptIn(ExperimentalTestApi::class)
internal fun runSizedComposeUiTest(
    width: Int,
    height: Int,
    block: suspend ComposeUiTest.() -> Unit
) {
    RuntimeEnvironment.setQualifiers("w${width}dp-h${height}dp-mdpi")
    runComposeUiTest(block = block)
}
