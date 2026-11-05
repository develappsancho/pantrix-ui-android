package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.spinner.PantrixSpinner
import com.pantrixui.android.components.elements.spinner.SpinnerStyle
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.testing.advanceTimeBy
import com.pantrixui.android.testing.advanceTimeByFrame
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** A spinner says it is loading, unless something around it already does, and turns only while motion is on. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class SpinnerTest {
    @Test
    fun a_spinner_says_it_is_loading_in_a_polite_live_region() = runComposeUiTest {
        setContent { TestTheme { PantrixSpinner(tagKey = "orders") } }
        onNodeWithTag("Spinner_orders")
            .assertContentDescriptionEquals("Loading")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
    }

    @Test
    fun inside_something_that_already_says_so_it_says_nothing() = runComposeUiTest {
        setContent { TestTheme { PantrixSpinner(contentDescription = null, tagKey = "orders") } }
        onNodeWithTag("Spinner_orders")
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.ContentDescription))
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.LiveRegion))
    }

    @Test
    fun a_spinner_is_its_style_s_size_unless_it_is_given_one() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixSpinner(tagKey = "default")
                    PantrixSpinner(size = 40.dp, tagKey = "large")
                }
            }
        }
        val size = SpinnerStyle.preset.size
        onNodeWithTag("Spinner_default").assertWidthIsEqualTo(size).assertHeightIsEqualTo(size)
        onNodeWithTag("Spinner_large").assertWidthIsEqualTo(40.dp).assertHeightIsEqualTo(40.dp)
    }

    @Test
    fun a_spinner_keeps_still_under_reduced_motion_and_turns_otherwise() = runComposeUiTest {
        mainClock.autoAdvance = false
        var reduced by mutableStateOf(true)
        setContent {
            PantrixTheme(darkTheme = false, motion = PantrixMotion(reduceMotion = reduced)) {
                Box(Modifier.testTag("spinner")) { PantrixSpinner(size = 48.dp, contentDescription = null) }
            }
        }
        advanceTimeByFrame()
        assertTrue(looksTheSameAfter(QUARTER_TURN_MILLIS), "the spinner turned under reduced motion")
        reduced = false
        advanceTimeByFrame()
        assertFalse(looksTheSameAfter(QUARTER_TURN_MILLIS), "the spinner stood still with motion on")
    }

    /** Whether the spinner draws the same pixels now and [millis] later. */
    private fun ComposeUiTest.looksTheSameAfter(millis: Long): Boolean {
        val before = onNodeWithTag("spinner").captureToImage().toPixelMap().buffer.copyOf()
        advanceTimeBy(millis)
        val after = onNodeWithTag("spinner").captureToImage().toPixelMap().buffer
        return before.contentEquals(after)
    }

    private companion object {
        const val QUARTER_TURN_MILLIS = 250L
    }
}
