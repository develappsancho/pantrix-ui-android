package com.pantrixui.android.foundation.a11y

import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.foundation.theme.PantrixTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * What lies under a modal overlay, and what does not: a dialog or a sheet takes the keys and the clicks until it
 * closes, and the content under it is told so. The focus stays where it was there, and its ring is not shown.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ModalLayerTest {
    @Test
    fun nothing_is_under_a_modal_until_one_is_shown() = runComposeUiTest {
        var shown by mutableStateOf(false)
        val under = mutableMapOf<String, Boolean>()
        setContent {
            PantrixTheme {
                under[APP] = PantrixTheme.isUnderModal
                if (shown) PantrixModalLayer { under[FIRST] = PantrixTheme.isUnderModal }
            }
        }
        assertEquals(mapOf(APP to false), under)

        shown = true
        waitForIdle()
        assertEquals(mapOf(APP to true, FIRST to false), under)

        shown = false
        waitForIdle()
        assertEquals(false, under[APP])
    }

    /** An overlay opened from an overlay lies over it, and over the app with it. */
    @Test
    fun an_overlay_opened_from_another_lies_over_it() = runComposeUiTest {
        var second by mutableStateOf(false)
        val under = mutableMapOf<String, Boolean>()
        setContent {
            PantrixTheme {
                under[APP] = PantrixTheme.isUnderModal
                PantrixModalLayer {
                    under[FIRST] = PantrixTheme.isUnderModal
                    if (second) PantrixModalLayer { under[SECOND] = PantrixTheme.isUnderModal }
                }
            }
        }
        waitForIdle()
        assertEquals(mapOf(APP to true, FIRST to false), under)

        second = true
        waitForIdle()
        assertEquals(mapOf(APP to true, FIRST to true, SECOND to false), under)

        second = false
        waitForIdle()
        assertEquals(false, under[FIRST])
    }

    /**
     * Two overlays the app opens itself, one after the other, are not in each other: the one opened later still lies
     * over the earlier one, whichever stands first in the code, and the earlier one is on top again when it closes.
     */
    @Test
    fun of_two_overlays_side_by_side_the_one_opened_later_lies_over_the_other() = runComposeUiTest {
        var first by mutableStateOf(false)
        var second by mutableStateOf(false)
        val under = mutableMapOf<String, Boolean>()
        setContent {
            PantrixTheme {
                if (second) PantrixModalLayer { under[SECOND] = PantrixTheme.isUnderModal }
                if (first) PantrixModalLayer { under[FIRST] = PantrixTheme.isUnderModal }
            }
        }
        first = true
        waitForIdle()
        second = true
        waitForIdle()
        assertEquals(mapOf(FIRST to true, SECOND to false), under)

        second = false
        waitForIdle()
        assertEquals(false, under[FIRST])
    }

    /** An overlay is on top from its first composition: it is never said to lie under the ones shown before it. */
    @Test
    fun an_overlay_is_on_top_from_the_moment_it_is_composed() = runComposeUiTest {
        var second by mutableStateOf(false)
        val seen = mutableListOf<Boolean>()
        setContent {
            PantrixTheme {
                PantrixModalLayer {}
                if (second) PantrixModalLayer { seen += PantrixTheme.isUnderModal }
            }
        }
        waitForIdle()
        second = true
        waitForIdle()
        assertEquals(listOf(false), seen.distinct())
    }

    /** A theme inside another is in the same window: an overlay opened in it lies over what the outer theme shows. */
    @Test
    fun a_theme_inside_another_is_in_the_same_window() = runComposeUiTest {
        val under = mutableMapOf<String, Boolean>()
        setContent {
            PantrixTheme {
                under[APP] = PantrixTheme.isUnderModal
                PantrixTheme(darkTheme = true) { PantrixModalLayer { under[FIRST] = PantrixTheme.isUnderModal } }
            }
        }
        waitForIdle()
        assertEquals(mapOf(APP to true, FIRST to false), under)
    }

    /**
     * The outermost theme stands for a window. Two of them side by side are two windows, as two activities side by
     * side in split screen are: an overlay in the one leaves the other as it is, and its focus ring with it.
     */
    @Test
    fun two_themes_side_by_side_are_two_windows() = runComposeUiTest {
        val under = mutableMapOf<String, Boolean>()
        setContent {
            PantrixTheme {
                under[APP] = PantrixTheme.isUnderModal
                PantrixModalLayer {}
            }
            PantrixTheme { under[OTHER_WINDOW] = PantrixTheme.isUnderModal }
        }
        waitForIdle()
        assertEquals(mapOf(APP to true, OTHER_WINDOW to false), under)
    }

    /** Where no theme is around them, an overlay and what it covers still find each other. */
    @Test
    fun an_overlay_covers_the_app_where_there_is_no_theme() = runComposeUiTest {
        val under = mutableMapOf<String, Boolean>()
        setContent {
            under[APP] = PantrixTheme.isUnderModal
            PantrixModalLayer { under[FIRST] = PantrixTheme.isUnderModal }
        }
        waitForIdle()
        assertEquals(mapOf(APP to true, FIRST to false), under)
    }

    /**
     * The focus stays where it was under an overlay, so that it is there again when the overlay closes, but no key
     * reaches it there: its ring is not shown until the overlay is gone.
     */
    @Test
    fun the_focus_ring_is_not_shown_under_an_overlay() = runComposeUiTest {
        var shown by mutableStateOf(false)
        val ring = mutableMapOf<String, Boolean>()
        setKeyboardContent {
            PantrixTheme {
                ring[APP] = focusableWithARing(APP)
                if (shown) PantrixModalLayer { ring[FIRST] = focusableWithARing(FIRST) }
            }
        }
        onNodeWithTag(APP).requestFocus()
        waitForIdle()
        assertEquals(mapOf(APP to true), ring)

        shown = true
        waitForIdle()
        onNodeWithTag(APP).assertIsFocused()
        assertEquals(mapOf(APP to false, FIRST to false), ring)

        shown = false
        waitForIdle()
        assertEquals(true, ring[APP])
    }

    /** In the overlay itself a ring is shown as anywhere else. */
    @Test
    fun the_focus_ring_is_shown_in_the_overlay_itself() = runComposeUiTest {
        var ring = false
        setKeyboardContent { PantrixTheme { PantrixModalLayer { ring = focusableWithARing(FIRST) } } }
        onNodeWithTag(FIRST).requestFocus()
        waitForIdle()
        assertEquals(true, ring)
    }
}

/** A box that takes the focus, tagged [tag]; gives whether its focus ring is to be shown. */
@Composable
private fun focusableWithARing(tag: String): Boolean {
    val source = remember { MutableInteractionSource() }
    Box(Modifier.size(48.dp).testTag(tag).focusable(interactionSource = source))
    return rememberFocusRingVisible(source)
}

private const val APP = "app"
private const val FIRST = "first overlay"
private const val SECOND = "second overlay"
private const val OTHER_WINDOW = "other window"
