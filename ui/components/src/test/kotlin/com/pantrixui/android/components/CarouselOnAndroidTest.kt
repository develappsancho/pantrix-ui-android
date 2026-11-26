package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.carousel.PantrixCarousel
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.testing.advanceTimeBy
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Android takes a touch away from an app without the finger being lifted: for a gesture of its own, or for a view
 * that is over the app. A carousel that turns by itself waits while a finger is on it, and is told of a finger that
 * goes; of a touch that is taken away it is told another way, which the common tests cannot send: where Skia draws,
 * a touch is never taken away. What is held here is that the carousel does not wait for that finger for good.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ROBOLECTRIC_SDK], qualifiers = QUALIFIERS)
class CarouselOnAndroidTest {
    @Test
    fun a_touch_that_android_takes_away_holds_the_carousel_no_longer() = runComposeUiTest {
        var shown by mutableIntStateOf(0)
        setContent {
            PantrixTheme(darkTheme = false, motion = PantrixMotion(reduceMotion = false)) {
                PantrixCarousel(
                    pageCount = 3,
                    currentPage = shown,
                    onPageChange = { shown = it },
                    autoAdvanceMillis = STAY_MILLIS,
                    tagKey = "show"
                ) {
                    Box(Modifier.fillMaxWidth().height(80.dp))
                }
            }
        }
        onNodeWithTag("Carousel_show.Slides_view").performTouchInput {
            down(center)
            cancel()
        }
        waitForIdle()
        advanceTimeBy(STAY_MILLIS + SLACK_MILLIS)
        waitForIdle()
        onNodeWithTag("Carousel_show.Page_1").assertIsDisplayed()
    }
}

/** How long the carousel stays on a slide, and how far past that the test goes. */
private const val STAY_MILLIS = 5_000
private const val SLACK_MILLIS = 300L

private const val QUALIFIERS = "w400dp-h800dp-mdpi"
private const val ROBOLECTRIC_SDK = 34
