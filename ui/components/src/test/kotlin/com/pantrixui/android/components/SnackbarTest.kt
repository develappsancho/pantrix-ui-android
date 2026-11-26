package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.AccessibilityManager
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import com.pantrixui.android.components.overlay.snackbar.LocalPantrixSnackbars
import com.pantrixui.android.components.overlay.snackbar.PantrixSnackbarHost
import com.pantrixui.android.components.overlay.snackbar.PantrixSnackbarState
import com.pantrixui.android.components.overlay.snackbar.SNACKBAR_LONG_MILLIS
import com.pantrixui.android.components.overlay.snackbar.SNACKBAR_SHORT_MILLIS
import com.pantrixui.android.components.overlay.snackbar.SnackbarDuration
import com.pantrixui.android.components.overlay.snackbar.SnackbarPlacement
import com.pantrixui.android.components.overlay.snackbar.SnackbarResult
import com.pantrixui.android.components.overlay.snackbar.SnackbarStyle
import com.pantrixui.android.components.overlay.snackbar.SnackbarTone
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.advanceTimeBy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A snackbar's time runs on the test clock: a test shows a snackbar, waits for idle, and then moves the clock on by
 * hand. [TestTheme] turns motion off, so a snackbar enters and leaves in a frame.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class SnackbarTest {
    @Test
    fun nothing_is_on_screen_until_a_snackbar_is_shown() = runComposeUiTest {
        val snackbars = Snackbars()
        setContent { TestTheme { snackbars.Host() } }
        snackbar().assertDoesNotExist()
    }

    @Test
    fun where_no_layout_provides_snackbars_there_are_none_to_ask_for() = runComposeUiTest {
        var provided: PantrixSnackbarState? = PantrixSnackbarState()
        setContent { TestTheme { provided = LocalPantrixSnackbars.current } }
        waitForIdle()
        assertNull(provided)
    }

    /**
     * The action's ring is drawn on the snackbar's own fill: in what the snackbar writes there, since the theme's
     * ring is a colour for the theme's grounds.
     */
    @Test
    fun the_action_s_focus_ring_is_what_is_written_on_the_snackbar() = runComposeUiTest {
        val snackbars = Snackbars()
        setKeyboardContent { TestTheme(colors = TOLD_APART) { snackbars.Host() } }
        snackbars.show(actionLabel = ACTION)
        waitForIdle()
        val written = TOLD_APART.primary.onColor
        val among = listOf(TOLD_APART.focusRing, written)
        assertEquals(setOf(written), ringOf("Snackbar_$KEY", "SnackbarAction_$KEY", among))
    }

    @Test
    fun a_snackbar_says_its_message_in_a_polite_live_region_and_takes_no_focus() = runComposeUiTest {
        val snackbars = Snackbars()
        setContent { TestTheme { snackbars.Host() } }
        snackbars.show(actionLabel = ACTION)
        waitForIdle()
        snackbar()
            .assertTextContains(MESSAGE)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
        node("SnackbarAction").assertIsNotFocused()
    }

    @Test
    fun a_short_snackbar_leaves_after_four_seconds_and_says_how() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        val snackbars = Snackbars()
        setContent { TestTheme(analytics = analytics) { snackbars.Host() } }
        snackbars.show()
        waitForIdle()
        advanceTimeBy(SNACKBAR_SHORT_MILLIS - CLOCK_SLACK)
        snackbar().assertExists()
        advanceTimeBy(CLOCK_SLACK * 2)
        waitForIdle()
        snackbar().assertDoesNotExist()
        assertEquals(listOf(SnackbarResult.Dismissed), snackbars.results)
        assertEquals(
            listOf("open" to null, "dismiss" to "timeout"),
            analytics.events.map { it.action to it.props["via"] }
        )
        assertEquals("Snackbar_saved", analytics.events.first().testTag)
    }

    @Test
    fun a_long_snackbar_stays_ten_seconds() = runComposeUiTest {
        val snackbars = Snackbars()
        setContent { TestTheme { snackbars.Host() } }
        snackbars.show(duration = SnackbarDuration.Long)
        waitForIdle()
        advanceTimeBy(SNACKBAR_LONG_MILLIS - CLOCK_SLACK)
        snackbar().assertExists()
        advanceTimeBy(CLOCK_SLACK * 2)
        waitForIdle()
        snackbar().assertDoesNotExist()
    }

    @Test
    fun a_snackbar_stays_as_long_as_android_recommends() = runComposeUiTest {
        val snackbars = Snackbars()
        val slower = object : AccessibilityManager {
            override fun calculateRecommendedTimeoutMillis(
                originalTimeoutMillis: Long,
                containsIcons: Boolean,
                containsText: Boolean,
                containsControls: Boolean
            ): Long = originalTimeoutMillis * 2
        }
        setContent {
            TestTheme { CompositionLocalProvider(LocalAccessibilityManager provides slower) { snackbars.Host() } }
        }
        snackbars.show()
        waitForIdle()
        advanceTimeBy(SNACKBAR_SHORT_MILLIS * 2 - CLOCK_SLACK)
        snackbar().assertExists()
        advanceTimeBy(CLOCK_SLACK * 2)
        waitForIdle()
        snackbar().assertDoesNotExist()
    }

    @Test
    fun without_an_accessibility_manager_a_snackbar_keeps_its_own_time() = runComposeUiTest {
        val snackbars = Snackbars()
        setContent {
            TestTheme { CompositionLocalProvider(LocalAccessibilityManager provides null) { snackbars.Host() } }
        }
        snackbars.show()
        waitForIdle()
        advanceTimeBy(SNACKBAR_SHORT_MILLIS - CLOCK_SLACK)
        snackbar().assertExists()
        advanceTimeBy(CLOCK_SLACK * 2)
        waitForIdle()
        snackbar().assertDoesNotExist()
    }

    @Test
    fun a_snackbar_with_an_action_stays_until_the_user_acts_and_says_so() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        val snackbars = Snackbars()
        setContent { TestTheme(analytics = analytics) { snackbars.Host() } }
        snackbars.show(actionLabel = ACTION)
        waitForIdle()
        advanceTimeBy(SNACKBAR_LONG_MILLIS * 3)
        node("SnackbarAction").assertTextEquals(ACTION).performClick()
        waitForIdle()
        snackbar().assertDoesNotExist()
        assertEquals(listOf(SnackbarResult.ActionPerformed), snackbars.results)
        assertEquals(listOf("open", "action"), analytics.events.map { it.action })
        assertEquals(
            mapOf("action" to "true", "duration" to "UntilDismissed", "tone" to "Neutral"),
            analytics.events.first().props
        )
    }

    @Test
    fun only_a_snackbar_that_stays_until_dismissed_has_a_close_button_unless_asked() = runComposeUiTest {
        val snackbars = Snackbars()
        setContent { TestTheme { snackbars.Host() } }
        snackbars.show()
        waitForIdle()
        snackbar().assertExists()
        node("SnackbarClose").assertDoesNotExist()
        node("SnackbarAction").assertDoesNotExist()
    }

    @Test
    fun the_close_button_takes_a_snackbar_away_and_says_how() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        val snackbars = Snackbars()
        setContent { TestTheme(analytics = analytics) { snackbars.Host() } }
        snackbars.show(duration = SnackbarDuration.UntilDismissed)
        waitForIdle()
        node("SnackbarClose")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf("Close")))
            .performClick()
        waitForIdle()
        snackbar().assertDoesNotExist()
        assertEquals(listOf(SnackbarResult.Dismissed), snackbars.results)
        assertEquals(listOf("close"), analytics.events.filter { it.action == "dismiss" }.map { it.props["via"] })
    }

    /**
     * The close button's cross is a picture of what it says: a node of its own gave the button a second one on
     * Android. The action is named by its label, which stays in it.
     */
    @Test
    fun the_close_button_is_one_leaf_and_the_action_is_named_by_its_label() = runComposeUiTest {
        val snackbars = Snackbars()
        setContent { TestTheme { snackbars.Host() } }
        snackbars.show(actionLabel = ACTION, duration = SnackbarDuration.UntilDismissed)
        waitForIdle()
        assertTrue(node("SnackbarClose").fetchSemanticsNode().config.isClearingSemantics, "the cross is in the tree")
        node("SnackbarClose").assertContentDescriptionEquals("Close")
        assertFalse(node("SnackbarAction").fetchSemanticsNode().config.isClearingSemantics, "the action's label went")
        node("SnackbarAction").assertTextEquals(ACTION)
    }

    @Test
    fun snackbars_wait_their_turn_and_show_one_at_a_time() = runComposeUiTest {
        val snackbars = Snackbars()
        setContent { TestTheme { snackbars.Host() } }
        snackbars.show("First", duration = SnackbarDuration.UntilDismissed, tagKey = "first")
        snackbars.show("Second", duration = SnackbarDuration.UntilDismissed, tagKey = "second")
        waitForIdle()
        node("Snackbar", tagKey = "first").assertExists()
        node("Snackbar", tagKey = "second").assertDoesNotExist()
        node("SnackbarClose", tagKey = "first").performClick()
        waitForIdle()
        node("Snackbar", tagKey = "first").assertDoesNotExist()
        node("Snackbar", tagKey = "second").assertExists()
    }

    @Test
    fun cancelling_the_caller_takes_its_snackbar_away_and_drops_one_still_waiting() = runComposeUiTest {
        val snackbars = Snackbars()
        setContent { TestTheme { snackbars.Host() } }
        val first = snackbars.show("First", duration = SnackbarDuration.UntilDismissed, tagKey = "first")
        val second = snackbars.show("Second", duration = SnackbarDuration.UntilDismissed, tagKey = "second")
        waitForIdle()
        second.cancel()
        first.cancel()
        waitForIdle()
        node("Snackbar", tagKey = "first").assertDoesNotExist()
        node("Snackbar", tagKey = "second").assertDoesNotExist()
        assertTrue(snackbars.results.isEmpty(), "no snackbar reported a result: ${snackbars.results}")
    }

    @Test
    fun the_app_takes_a_snackbar_away_without_reporting_the_user_did() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        val snackbars = Snackbars()
        setContent { TestTheme(analytics = analytics) { snackbars.Host() } }
        snackbars.show(duration = SnackbarDuration.UntilDismissed)
        waitForIdle()
        runOnIdle { snackbars.state.current?.dismiss() }
        waitForIdle()
        snackbar().assertDoesNotExist()
        assertEquals(listOf(SnackbarResult.Dismissed), snackbars.results)
        assertEquals(listOf("open"), analytics.events.map { it.action })
    }

    @Test
    fun escape_with_focus_inside_takes_a_snackbar_away() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        val snackbars = Snackbars()
        setKeyboardContent { TestTheme(analytics = analytics) { snackbars.Host() } }
        snackbars.show(actionLabel = ACTION)
        waitForIdle()
        val action = node("SnackbarAction")
        action.requestFocus()
        action.performKeyInput { pressKey(Key.Escape) }
        waitForIdle()
        snackbar().assertDoesNotExist()
        assertEquals(listOf("back"), analytics.events.filter { it.action == "dismiss" }.map { it.props["via"] })
    }

    @Test
    fun a_screen_reader_takes_a_snackbar_away_through_its_dismiss_action() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        val snackbars = Snackbars()
        setContent { TestTheme(analytics = analytics) { snackbars.Host() } }
        snackbars.show()
        waitForIdle()
        snackbar().performSemanticsAction(SemanticsActions.Dismiss)
        waitForIdle()
        snackbar().assertDoesNotExist()
        assertEquals(listOf("back"), analytics.events.filter { it.action == "dismiss" }.map { it.props["via"] })
    }

    @Test
    fun the_pointer_over_a_snackbar_holds_it_and_its_whole_time_starts_again_after() = runComposeUiTest {
        val snackbars = Snackbars()
        setContent { TestTheme { snackbars.Host() } }
        snackbars.show()
        waitForIdle()
        snackbar().performMouseInput { enter(center) }
        advanceTimeBy(SNACKBAR_LONG_MILLIS)
        waitForIdle()
        snackbar().assertExists()
        snackbar().performMouseInput { exit() }
        // Android holds a pointer's leaving back for a moment, from its main looper: a press may come right after it.
        waitForIdle()
        advanceTimeBy(SNACKBAR_SHORT_MILLIS - CLOCK_SLACK)
        waitForIdle()
        snackbar().assertExists()
        advanceTimeBy(CLOCK_SLACK * 2)
        waitForIdle()
        snackbar().assertDoesNotExist()
    }

    @Test
    fun a_swipe_sideways_takes_a_snackbar_away_and_says_how() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        val snackbars = Snackbars()
        setContent { TestTheme(analytics = analytics) { snackbars.Host() } }
        snackbars.show(duration = SnackbarDuration.UntilDismissed)
        waitForIdle()
        snackbar().performTouchInput { swipeLeft() }
        waitForIdle()
        snackbar().assertDoesNotExist()
        assertEquals(listOf(SnackbarResult.Dismissed), snackbars.results)
        assertEquals(listOf("swipe"), analytics.events.filter { it.action == "dismiss" }.map { it.props["via"] })
    }

    @Test
    fun a_short_slow_drag_sideways_settles_back() = runComposeUiTest {
        val snackbars = Snackbars()
        setContent { TestTheme { snackbars.Host() } }
        snackbars.show(duration = SnackbarDuration.UntilDismissed)
        waitForIdle()
        val before = snackbarBounds()
        snackbar().performTouchInput {
            down(center)
            repeat(DRAG_STEPS) { moveBy(Offset(-2f, 0f), delayMillis = 50) }
            up()
        }
        waitForIdle()
        snackbar().assertExists()
        assertEquals(before, snackbarBounds())
        assertTrue(snackbars.results.isEmpty(), "the snackbar is still showing: ${snackbars.results}")
    }

    @Test
    fun an_error_snackbar_is_announced_assertively_and_every_other_tone_politely() = runComposeUiTest {
        val snackbars = Snackbars()
        setContent { TestTheme { snackbars.Host() } }
        SnackbarTone.entries.forEach { tone ->
            snackbars.show(duration = SnackbarDuration.UntilDismissed, tone = tone)
            waitForIdle()
            val expected = if (tone == SnackbarTone.Danger) LiveRegionMode.Assertive else LiveRegionMode.Polite
            snackbar().assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, expected))
            runOnIdle { snackbars.state.current?.dismiss() }
            waitForIdle()
        }
    }

    @Test
    fun opening_reports_the_tone() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        val snackbars = Snackbars()
        setContent { TestTheme(analytics = analytics) { snackbars.Host() } }
        snackbars.show(tone = SnackbarTone.Success)
        waitForIdle()
        assertEquals("Success", analytics.events.single { it.action == "open" }.props["tone"])
    }

    @Test
    fun each_tone_fills_the_snackbar_from_its_colour_role() = runComposeUiTest {
        val snackbars = Snackbars()
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                snackbars.Host()
            }
        }
        SnackbarTone.entries.forEach { tone ->
            snackbars.show(duration = SnackbarDuration.UntilDismissed, tone = tone)
            waitForIdle()
            val role = when (tone) {
                SnackbarTone.Info -> colors.info
                SnackbarTone.Success -> colors.success
                SnackbarTone.Warning -> colors.warning
                SnackbarTone.Danger -> colors.danger
                SnackbarTone.Primary -> colors.primary
                SnackbarTone.Neutral -> colors.neutral
            }
            // Just inside the start edge, halfway down: the fill, clear of the rounded corners and the content.
            val pixels = snackbar().captureToImage().toPixelMap()
            assertClose(role.color, pixels[2, pixels.height / 2], "the $tone snackbar's fill")
            runOnIdle { snackbars.state.current?.dismiss() }
            waitForIdle()
        }
    }

    @Test
    fun a_snackbar_sits_at_the_bottom_in_the_middle() = runComposeUiTest {
        val snackbars = Snackbars()
        setContent { TestTheme { snackbars.Host() } }
        snackbars.show()
        waitForIdle()
        val window = onRoot().fetchSemanticsNode().boundsInRoot
        val snackbar = snackbarBounds()
        assertEquals(window.bottom - margin(), snackbar.bottom, absoluteTolerance = 1f)
        assertEquals(window.center.x, snackbar.center.x, absoluteTolerance = 1f)
    }

    @Test
    fun at_the_top_a_snackbar_sits_in_the_middle() = runComposeUiTest {
        val snackbars = Snackbars()
        setContent { TestTheme { snackbars.Host(style = SnackbarStyle(placement = SnackbarPlacement.Top)) } }
        snackbars.show()
        waitForIdle()
        val window = onRoot().fetchSemanticsNode().boundsInRoot
        val snackbar = snackbarBounds()
        assertEquals(window.top + margin(), snackbar.top, absoluteTolerance = 1f)
        assertEquals(window.center.x, snackbar.center.x, absoluteTolerance = 1f)
    }

    @Test
    fun in_the_bottom_end_corner_a_snackbar_sits_where_lines_end() = runComposeUiTest {
        val snackbars = Snackbars()
        var rtl by mutableStateOf(false)
        setContent {
            TestTheme {
                val direction = if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    snackbars.Host(style = SnackbarStyle(placement = SnackbarPlacement.BottomEnd))
                }
            }
        }
        snackbars.show(duration = SnackbarDuration.UntilDismissed)
        waitForIdle()
        val window = onRoot().fetchSemanticsNode().boundsInRoot
        val margin = margin()
        assertEquals(window.right - margin, snackbarBounds().right, absoluteTolerance = 1f)
        assertEquals(window.bottom - margin, snackbarBounds().bottom, absoluteTolerance = 1f)
        rtl = true
        waitForIdle()
        assertEquals(window.left + margin, snackbarBounds().left, absoluteTolerance = 1f)
    }

    @Test
    fun in_the_bottom_start_corner_a_snackbar_sits_where_lines_start() = runComposeUiTest {
        val snackbars = Snackbars()
        setContent {
            TestTheme { snackbars.Host(style = SnackbarStyle(placement = SnackbarPlacement.BottomStart)) }
        }
        snackbars.show(duration = SnackbarDuration.UntilDismissed)
        waitForIdle()
        val window = onRoot().fetchSemanticsNode().boundsInRoot
        val margin = margin()
        assertEquals(window.left + margin, snackbarBounds().left, absoluteTolerance = 1f)
        assertEquals(window.bottom - margin, snackbarBounds().bottom, absoluteTolerance = 1f)
    }

    @Test
    fun a_snackbar_is_no_wider_than_its_style_allows() = runComposeUiTest {
        val snackbars = Snackbars()
        setContent { TestTheme { snackbars.Host() } }
        snackbars.show()
        waitForIdle()
        val window = onRoot().fetchSemanticsNode().boundsInRoot
        val style = SnackbarStyle.preset
        val widest = with(density) { style.maxWidth.toPx() }
        val room = window.width - 2 * margin()
        assertEquals(minOf(widest, room), snackbarBounds().width, absoluteTolerance = 1f)
    }
}

/** A snackbar host over an empty screen, and a way to ask for snackbars from the test. */
private class Snackbars {
    val state = PantrixSnackbarState()
    val results = mutableListOf<SnackbarResult>()
    private lateinit var scope: CoroutineScope

    @Composable
    fun Host(style: SnackbarStyle? = null) {
        scope = rememberCoroutineScope()
        Box(Modifier.fillMaxSize()) { PantrixSnackbarHost(state, style = style) }
    }

    fun show(
        message: String = MESSAGE,
        actionLabel: String? = null,
        duration: SnackbarDuration? = null,
        tone: SnackbarTone = SnackbarTone.Neutral,
        tagKey: String = KEY
    ): Job = scope.launch {
        results += if (duration == null) {
            state.show(message, actionLabel, tone = tone, tagKey = tagKey)
        } else {
            state.show(message, actionLabel, duration, tone = tone, tagKey = tagKey)
        }
    }
}

/** The node a snackbar's [component] is tagged as: `Snackbar_saved`, `SnackbarAction_saved`, `SnackbarClose_saved`. */
@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.node(
    component: String,
    tagKey: String = KEY
): SemanticsNodeInteraction = onNodeWithTag("${component}_$tagKey")

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.snackbar(): SemanticsNodeInteraction = node("Snackbar")

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.snackbarBounds(): Rect = snackbar().fetchSemanticsNode().boundsInRoot

/** The preset's margin around a snackbar, in pixels. */
@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.margin(): Float = with(density) { SnackbarStyle.preset.margin.toPx() }

private const val MESSAGE = "Changes saved"
private const val ACTION = "Undo"
private const val KEY = "saved"

/** How far either side of a snackbar's time the tests look: it must still be there just before, and gone just after. */
private const val CLOCK_SLACK = 100L
private const val DRAG_STEPS = 20
