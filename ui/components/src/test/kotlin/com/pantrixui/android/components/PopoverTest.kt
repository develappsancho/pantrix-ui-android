package com.pantrixui.android.components

import android.annotation.SuppressLint
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.SemanticsPropertiesAndroid
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.isPopup
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.window.Popup
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.components.overlay.dialog.PantrixDialog
import com.pantrixui.android.components.overlay.popover.PantrixPopover
import com.pantrixui.android.components.overlay.popover.PopoverAlignment
import com.pantrixui.android.components.overlay.popover.PopoverColors
import com.pantrixui.android.components.overlay.popover.PopoverSide
import com.pantrixui.android.components.overlay.popover.PopoverStyle
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.testing.TestTagPolicy
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.advanceTimeBy
import com.pantrixui.android.testing.advanceTimeByFrame
import com.pantrixui.android.testing.leaveTouchModeAsAKeyDoes
import com.pantrixui.android.testing.pressAsTheWindowDoes
import com.pantrixui.android.testing.pressOutsideThePopup
import com.pantrixui.android.testing.untilShown
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * A popover: a layer beside its anchor, with more about it. It is placed on the side it is asked for, on the other
 * side where the window has no room, and inside the window's edges; it is as wide as what it holds between the
 * style's two widths, and scrolls what is taller than the style allows under its title. A press outside it, Escape
 * and a screen reader's dismiss ask to close it, and it never closes itself. Opened by the keyboard it takes the
 * focus, and gives it to its anchor when it has closed; while it is shown the app under it shows no focus.
 *
 * The anchor is 100 by 40dp, and the test window 1024 by 768 at a pixel to a dp on the desktop.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Suppress("LargeClass") // Every behaviour of the popover, in the app's window and in its own.
class PopoverTest {
    @Test
    fun it_holds_its_content_while_it_is_visible_and_nothing_while_it_is_not() = runComposeUiTest {
        var visible by mutableStateOf(true)
        setContent { TestTheme { OnThePage { DeliveryPopover(visible = visible) } } }
        onNodeWithText(TEXT).assertExists()
        onNodeWithTag(ANCHOR).assertExists()

        visible = false
        waitForIdle()
        onNodeWithText(TEXT).assertDoesNotExist()
        onNodeWithTag(POPOVER).assertDoesNotExist()
        onNodeWithTag(ANCHOR).assertExists()
    }

    /**
     * With motion on, the popover is still there while it fades away, and gone once the exit has run: the theme's
     * fast duration.
     */
    @Test
    fun it_stays_composed_until_its_exit_has_finished() = runComposeUiTest {
        var visible by mutableStateOf(true)
        setContent { TestTheme(motion = SLOW_TO_LEAVE) { OnThePage { DeliveryPopover(visible = visible) } } }
        waitForIdle()

        mainClock.autoAdvance = false
        visible = false
        advanceTimeBy(LONG_MILLIS / 2L)
        onNodeWithText(TEXT).assertExists()

        advanceTimeBy(LONG_MILLIS * 2L)
        onNodeWithText(TEXT).assertDoesNotExist()
    }

    /**
     * What it holds is composed in the frame its layer is, and not a frame after it: the layer is never measured
     * empty and placed where an empty one goes, which on Android is a window seen moving into its place. A plain
     * popup opened at the same moment says which frame that is.
     */
    @Test
    fun what_it_holds_is_composed_in_the_frame_its_layer_is() = runComposeUiTest {
        var visible by mutableStateOf(false)
        setContent {
            TestTheme {
                OnThePage { DeliveryPopover(visible = visible) }
                if (visible) Popup { Box(Modifier.size(10.dp).testTag(PLAIN_POPUP)) }
            }
        }
        waitForIdle()

        mainClock.autoAdvance = false
        visible = true
        var frames = 0
        while (onAllNodesWithTag(PLAIN_POPUP).fetchSemanticsNodes().isEmpty() && frames < FIRST_FRAMES) {
            advanceTimeByFrame()
            frames++
        }
        onNodeWithTag(PLAIN_POPUP).assertExists()
        onNodeWithText(TEXT).assertExists()
    }

    /** Closed before it has faded in, it fades back out from where it was: it is not cut off. */
    @Test
    fun closed_while_it_is_still_fading_in_it_fades_back_out() = runComposeUiTest {
        var visible by mutableStateOf(false)
        setContent { TestTheme(motion = SLOW_BOTH_WAYS) { OnThePage { DeliveryPopover(visible = visible) } } }
        waitForIdle()

        mainClock.autoAdvance = false
        visible = true
        advanceTimeByFrame()
        advanceTimeBy(LONG_MILLIS / 4L)
        onNodeWithText(TEXT).assertExists()

        visible = false
        repeat(times = FIRST_FRAMES) { advanceTimeByFrame() }
        onNodeWithText(TEXT).assertExists()

        advanceTimeBy(LONG_MILLIS * 2L)
        onNodeWithText(TEXT).assertDoesNotExist()
    }

    /**
     * It fades in over the theme's normal duration, a little smaller at first: part of the way through, the page
     * still shows through it, and its edge is not where it will be. Its place and its size are its own from the first
     * frame.
     */
    @Test
    fun it_fades_in_and_grows_over_the_theme_s_normal_duration() = runComposeUiTest {
        var visible by mutableStateOf(false)
        setContent {
            ColorPage(motion = SLOW_TO_ENTER) { OnThePage(at = NEAR_THE_CORNER) { ColouredPopover(visible = visible) } }
        }
        waitForIdle()

        mainClock.autoAdvance = false
        visible = true
        advanceTimeByFrame()
        advanceTimeBy(LONG_MILLIS / 4L)
        val placed = popover()
        val partWay = drawnAs(POPOVER)
        assertFalse(partWay.shows(OWN_PURPLE), "the popover is all there a quarter of the way through its enter")
        assertClose(COLOR_PAGE, partWay[0, partWay.height / 2], "the page past the popover's start edge as it grows")
        assertClose(COLOR_PAGE, partWay[partWay.width / 2, 0], "the page past the popover's top edge as it grows")

        advanceTimeBy(LONG_MILLIS * 2L)
        assertEquals(placed, popover(), "the popover moved or grew as it entered")
        assertClose(OWN_PURPLE, drawnAs(POPOVER)[0, partWay.height / 2], "the popover's own edge")
    }

    /** With motion reduced nothing moves: the popover is all there in its first frames. */
    @Test
    fun with_motion_reduced_it_is_there_at_once() = runComposeUiTest {
        var visible by mutableStateOf(false)
        val still = SLOW_TO_ENTER.copy(reduceMotion = true)
        setContent {
            ColorPage(motion = still) { OnThePage(at = NEAR_THE_CORNER) { ColouredPopover(visible = visible) } }
        }
        waitForIdle()

        mainClock.autoAdvance = false
        visible = true
        repeat(times = FIRST_FRAMES) {
            advanceTimeByFrame()
            waitForIdle()
        }
        val drawn = drawnAs(POPOVER)
        assertClose(OWN_PURPLE, drawn[0, drawn.height / 2], "the popover's edge in its first frames")
    }

    /** It leaves by fading alone, at its full size: part of the way out its edge is still where it was. */
    @Test
    fun it_fades_away_at_its_full_size() = runComposeUiTest {
        var visible by mutableStateOf(true)
        setContent {
            ColorPage(motion = SLOW_TO_LEAVE) { OnThePage(at = NEAR_THE_CORNER) { ColouredPopover(visible = visible) } }
        }
        waitForIdle()

        mainClock.autoAdvance = false
        visible = false
        advanceTimeByFrame()
        advanceTimeBy(LONG_MILLIS / 4L)
        val partWay = drawnAs(POPOVER)
        assertFalse(partWay.shows(OWN_PURPLE), "the popover is all there a quarter of the way through its exit")
        val edges = listOf(partWay[0, partWay.height / 2], partWay[partWay.width / 2, 0])
        edges.forEach { edge -> assertFalse(edge.isCloseTo(COLOR_PAGE), "the page shows past its edge: it shrinks") }
    }

    /**
     * It is cut to the shape its style names. Four pixels in from a corner is inside a corner of 2dp and outside one
     * of 8dp, on a page of four pixels to a dp.
     */
    @Test
    fun it_is_cut_to_the_style_s_shape() = runComposeUiTest {
        var shape by mutableStateOf(ShapeRole.ExtraSmall)
        setContent {
            val flat = PopoverStyle(shape = shape, elevation = 0.dp)
            ColorPage { OnThePage(at = NEAR_THE_CORNER) { ColouredPopover(visible = true, style = flat) } }
        }
        assertClose(OWN_PURPLE, drawnAs(POPOVER)[CORNER_PROBE_PX, CORNER_PROBE_PX], "in at a corner of 2dp")

        shape = ShapeRole.Medium
        waitForIdle()
        assertClose(COLOR_PAGE, drawnAs(POPOVER)[CORNER_PROBE_PX, CORNER_PROBE_PX], "in at a corner of 8dp")
    }

    @Test
    fun it_sits_below_its_anchor_with_the_style_s_gap_between_them_and_centred_on_it() = runComposeUiTest {
        setContent { TestTheme { OnThePage { DeliveryPopover() } } }
        val anchor = anchor()
        val popover = popover()
        assertEquals(anchor.bottom + dp(GAP), popover.top)
        assertEquals(anchor.center.x, popover.center.x, absoluteTolerance = 0.5f)
    }

    @Test
    fun it_sits_on_the_side_it_is_asked_for() = runComposeUiTest {
        var side by mutableStateOf(PopoverSide.Top)
        setContent { TestTheme { OnThePage { DeliveryPopover(side = side) } } }
        assertEquals(anchor().top - dp(GAP), popover().bottom)
        assertEquals(anchor().center.x, popover().center.x, absoluteTolerance = 0.5f)

        side = PopoverSide.End
        waitForIdle()
        assertEquals(anchor().right + dp(GAP), popover().left)
        assertEquals(anchor().center.y, popover().center.y, absoluteTolerance = 0.5f)

        side = PopoverSide.Start
        waitForIdle()
        assertEquals(anchor().left - dp(GAP), popover().right)
    }

    @Test
    fun in_a_right_to_left_layout_the_start_side_is_the_right() = runComposeUiTest {
        var side by mutableStateOf(PopoverSide.Start)
        setContent { TestTheme(locale = PantrixLocale.Arabic) { OnThePage { DeliveryPopover(side = side) } } }
        assertEquals(anchor().right + dp(GAP), popover().left)

        side = PopoverSide.End
        waitForIdle()
        assertEquals(anchor().left - dp(GAP), popover().right)
    }

    @Test
    fun it_lines_up_with_its_anchor_s_start_or_end_edge() = runComposeUiTest {
        var alignment by mutableStateOf(PopoverAlignment.Start)
        setContent { TestTheme { OnThePage { DeliveryPopover(alignment = alignment) } } }
        assertEquals(anchor().left, popover().left)

        alignment = PopoverAlignment.End
        waitForIdle()
        assertEquals(anchor().right, popover().right)
    }

    @Test
    fun at_the_bottom_of_the_window_it_goes_above_its_anchor() = runComposeUiTest {
        setContent { TestTheme { OnThePage(at = DpOffset(400.dp, 700.dp)) { DeliveryPopover() } } }
        assertEquals(anchor().top - dp(GAP), popover().bottom)
    }

    /** The margin is the style's own, and not its gap: here they are not the same. */
    @Test
    fun at_the_window_s_edge_it_keeps_the_style_s_margin() = runComposeUiTest {
        val style = PopoverStyle(margin = 20.dp)
        setContent {
            TestTheme { OnThePage(at = DpOffset(0.dp, 200.dp)) { DeliveryPopover(text = LONG_TEXT, style = style) } }
        }
        // Centred on an anchor at the window's start it would begin outside the window.
        assertEquals(page().left + dp(20), popover().left)
        assertEquals(anchor().bottom + dp(GAP), popover().top)
    }

    /** A popover that is shown takes a new style as it comes: it moves to the new gap, and inside the new margin. */
    @Test
    fun a_style_that_changes_while_it_is_shown_places_it_anew() = runComposeUiTest {
        var style by mutableStateOf(PopoverStyle(gap = 8.dp, margin = 8.dp))
        setContent {
            TestTheme { OnThePage(at = DpOffset(0.dp, 200.dp)) { DeliveryPopover(text = LONG_TEXT, style = style) } }
        }
        assertEquals(anchor().bottom + dp(8), popover().top)
        assertEquals(page().left + dp(8), popover().left)

        style = PopoverStyle(gap = 20.dp, margin = 8.dp)
        waitForIdle()
        assertEquals(anchor().bottom + dp(20), popover().top)

        style = PopoverStyle(gap = 20.dp, margin = 24.dp)
        waitForIdle()
        assertEquals(page().left + dp(24), popover().left)
    }

    /** The popover is placed against its anchor wherever that is: it goes along when the anchor moves. */
    @Test
    fun it_follows_its_anchor_as_the_content_moves() = runComposeUiTest {
        var at by mutableStateOf(DpOffset(200.dp, 200.dp))
        setContent { TestTheme { OnThePage(at = at) { DeliveryPopover() } } }
        val before = popover()

        at = DpOffset(260.dp, 230.dp)
        waitForIdle()
        assertEquals(before.translate(dp(60), dp(30)), popover())
        assertEquals(anchor().bottom + dp(GAP), popover().top)
    }

    /**
     * A popover is no larger than the window less the margin at each edge, whatever its style allows: one larger
     * than that could keep its margin nowhere. What it holds wraps and scrolls in that room.
     */
    @Test
    fun it_is_no_larger_than_the_window_leaves_it() = runComposeUiTest {
        val huge = PopoverStyle(maxWidth = 4_000.dp, maxHeight = 4_000.dp)
        setContent {
            TestTheme {
                OnThePage { DeliveryPopover(title = null, style = huge) { Box(Modifier.size(4_000.dp)) } }
            }
        }
        val page = page()
        val popover = popover()
        assertEquals(page.width - dp(MARGIN) * 2, popover.width)
        assertEquals(page.height - dp(MARGIN) * 2, popover.height)
        assertEquals(page.left + dp(MARGIN), popover.left)
        assertEquals(page.top + dp(MARGIN), popover.top)
    }

    /**
     * The popover is placed against the anchor's place in the layout, and a button's place has the room of its touch
     * target around what is drawn: 48dp for a button 40dp high on Android.
     */
    @Test
    fun it_is_placed_against_the_room_of_its_anchor_s_touch_target() = runComposeUiTest {
        setContent {
            TestTheme {
                OnThePage {
                    DeliveryPopover(anchor = { PantrixButton(text = "Details", onClick = {}, tagKey = "details") })
                }
            }
        }
        val button = onNodeWithTag(DETAILS).fetchSemanticsNode().boundsOnTheScreen
        val aroundTheButton = (dp(TOUCH_TARGET) - button.height) / 2
        assertEquals(button.bottom + aroundTheButton + dp(GAP), popover().top)
    }

    /** The anchor is laid out as its place asks: a width its place gives reaches it through the popover's box. */
    @Test
    fun the_anchor_is_given_the_constraints_of_its_place() = runComposeUiTest {
        setContent {
            TestTheme {
                Box(Modifier.width(240.dp), propagateMinConstraints = true) {
                    PantrixPopover(
                        visible = false,
                        onDismissRequest = {},
                        anchor = { Box(Modifier.testTag(ANCHOR)) }
                    ) {}
                }
            }
        }
        // Its size as it was laid out: a box with nothing in it has no height, and no bounds in the window.
        assertEquals(dp(240).roundToInt(), onNodeWithTag(ANCHOR).fetchSemanticsNode().size.width)
    }

    /** The popover is a layer of its own: beside its anchor in the window, it takes no room where the anchor is. */
    @Test
    fun it_takes_no_room_in_the_layout_of_its_anchor() = runComposeUiTest {
        var visible by mutableStateOf(false)
        var row = IntSize.Zero
        setContent {
            TestTheme {
                OnThePage {
                    Row(Modifier.onSizeChanged { row = it }) {
                        DeliveryPopover(visible = visible)
                        Box(Modifier.size(20.dp).testTag(NEXT))
                    }
                }
            }
        }
        val closed = row
        val next = onNodeWithTag(NEXT).fetchSemanticsNode().boundsOnTheScreen

        visible = true
        waitForIdle()
        onNodeWithTag(POPOVER).assertExists()
        assertEquals(closed, row)
        assertEquals(next, onNodeWithTag(NEXT).fetchSemanticsNode().boundsOnTheScreen)
    }

    @Test
    fun it_is_as_wide_as_what_it_holds_between_the_style_s_two_widths() = runComposeUiTest {
        var text by mutableStateOf("Hi")
        setContent { TestTheme { OnThePage { DeliveryPopover(title = null, text = text, controls = false) } } }
        assertEquals(dp(MIN_WIDTH), popover().width)

        text = LONG_TEXT
        waitForIdle()
        assertEquals(dp(MAX_WIDTH), popover().width)
    }

    /**
     * The title and what the popover holds stand the theme's `lg` in from its edges, the content the theme's `sm`
     * under the title, and each part of the content `sm` under the one before.
     */
    @Test
    fun it_pads_what_it_holds_and_spaces_it() = runComposeUiTest {
        setContent { TestTheme { OnThePage { DeliveryPopover(text = LONG_TEXT) } } }
        val popover = popover()
        val title = onNodeWithText(TITLE).fetchSemanticsNode().boundsOnTheScreen
        val text = onNodeWithText(LONG_TEXT).fetchSemanticsNode().boundsOnTheScreen
        val track = onNodeWithTag(TRACK).fetchSemanticsNode().boundsOnTheScreen
        assertEquals(popover.left + dp(PADDING), title.left)
        assertEquals(popover.top + dp(PADDING), title.top)
        assertEquals(title.bottom + dp(SPACING), text.top)
        assertEquals(popover.left + dp(PADDING), text.left)
        assertEquals(popover.right - dp(PADDING), text.right)
        // Under the text, its own gap and then the room of the button's touch target.
        val aroundTheButton = (dp(TOUCH_TARGET) - track.height) / 2
        assertEquals(text.bottom + dp(SPACING) + aroundTheButton, track.top)
        assertEquals(popover.bottom - dp(PADDING) - aroundTheButton, track.bottom)
    }

    @Test
    fun without_a_title_what_it_holds_starts_at_the_padding() = runComposeUiTest {
        setContent { TestTheme { OnThePage { DeliveryPopover(title = null) } } }
        val text = onNodeWithText(TEXT).fetchSemanticsNode().boundsOnTheScreen
        assertEquals(popover().top + dp(PADDING), text.top)
    }

    /**
     * What is taller than the style allows scrolls, and the title stays where it is: scrolled to its end, the last
     * row is in the popover and the first row has left it.
     */
    @Test
    fun what_is_taller_than_the_style_allows_scrolls_under_the_title() = runComposeUiTest {
        setContent {
            TestTheme {
                OnThePage { DeliveryPopover { repeat(MANY_ROWS) { PantrixText(text = "Row ${it + 1}") } } }
            }
        }
        val popover = popover()
        assertEquals(dp(MAX_HEIGHT), popover.height)
        val title = onNodeWithText(TITLE).fetchSemanticsNode().boundsOnTheScreen
        assertTrue(popover.holds(shown("Row 1")), "the first row is not in the popover")
        assertFalse(popover.overlaps(shown("Row $MANY_ROWS")), "the last row shows before any scroll")

        onNodeWithText("Row $MANY_ROWS").performScrollTo()
        waitForIdle()
        assertEquals(title, onNodeWithText(TITLE).fetchSemanticsNode().boundsOnTheScreen)
        assertTrue(popover.holds(shown("Row $MANY_ROWS")), "the last row is not in the popover")
        assertFalse(popover.overlaps(shown("Row 1")), "the first row still shows")
    }

    @Test
    fun the_title_is_its_heading_and_what_a_screen_reader_is_told_as_it_appears() = runComposeUiTest {
        setContent { TestTheme { OnThePage { DeliveryPopover() } } }
        onNodeWithText(TITLE).assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
        onNodeWithTag(POPOVER).assert(SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, TITLE))
    }

    /** A popover is a small surface: its title is as large as the text under it, and is told from it by its weight. */
    @Test
    fun the_title_is_set_in_the_theme_s_body_a_weight_above_the_text_under_it() = runComposeUiTest {
        lateinit var body: TextStyle
        setContent {
            TestTheme {
                body = PantrixTheme.typography.body
                OnThePage { DeliveryPopover() }
            }
        }
        val title = onNodeWithText(TITLE).textLayout().layoutInput.style
        assertEquals(body.fontSize, title.fontSize)
        assertEquals(FontWeight.SemiBold, title.fontWeight)
        assertEquals(body.lineHeight, title.lineHeight)
        assertTrue(FontWeight.SemiBold > assertNotNull(body.fontWeight), "the body type is as heavy as the title")
    }

    @Test
    fun without_a_title_a_screen_reader_is_told_no_name() = runComposeUiTest {
        setContent { TestTheme { OnThePage { DeliveryPopover(title = null) } } }
        onNodeWithTag(POPOVER).assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.PaneTitle))
    }

    /** What a caller's modifier and the tag are on is the popover as it is drawn. */
    @Test
    fun the_tagged_popover_is_the_popover_itself() = runComposeUiTest {
        var measured = IntSize.Zero
        setContent {
            ColorPage {
                OnThePage(at = NEAR_THE_CORNER) {
                    ColouredPopover(visible = true, modifier = Modifier.onSizeChanged { measured = it })
                }
            }
        }
        val popover = popover()
        assertEquals(IntSize(popover.width.roundToInt(), popover.height.roundToInt()), measured)
        val drawn = drawnAs(POPOVER)
        assertClose(OWN_PURPLE, drawn[drawn.width / 2, 2], "its top edge")
        assertClose(OWN_PURPLE, drawn[2, drawn.height / 2], "its start edge")
        assertClose(OWN_PURPLE, drawn[drawn.width - 3, drawn.height / 2], "its end edge")
        assertClose(OWN_PURPLE, drawn[drawn.width / 2, drawn.height - 3], "its bottom edge")
    }

    @Test
    fun escape_asks_to_close_and_the_popover_stays_until_it_is_told() = runComposeUiTest {
        var asked = 0
        setKeyboardContent { TestTheme { OnThePage { DeliveryPopover(onDismissRequest = { asked++ }) } } }
        onNodeWithTag(TRACK).performKeyInput { pressKey(Key.Escape) }
        assertEquals(1, asked)
        onNodeWithText(TEXT).assertExists()
    }

    /**
     * Escape is the popover's once it has asked to close, and goes no further: a host that heard it as well would
     * turn it into back, and ask a second time.
     */
    @Test
    fun escape_goes_no_further_than_the_popover() = runComposeUiTest {
        var asked = 0
        val passedOn = mutableListOf<Key>()
        setKeyboardContent {
            TestTheme {
                OnThePage {
                    DeliveryPopover(modifier = Modifier.hearingKeys(passedOn), onDismissRequest = { asked++ })
                }
            }
        }
        onNodeWithTag(TRACK).performKeyInput { pressKey(Key.A) }
        onNodeWithTag(TRACK).performKeyInput { pressKey(Key.Escape) }
        assertEquals(1, asked)
        assertEquals(listOf(Key.A), passedOn)
    }

    /** Another key is the content's own: it closes nothing. */
    @Test
    fun a_key_that_is_not_escape_does_not_ask_to_close() = runComposeUiTest {
        var asked = 0
        setContent { TestTheme { OnThePage { DeliveryPopover(onDismissRequest = { asked++ }) } } }
        onNodeWithTag(TRACK).performKeyInput { pressKey(Key.A) }
        assertEquals(0, asked)
    }

    @Test
    fun a_press_outside_asks_to_close() = runComposeUiTest {
        var asked = 0
        setContent { TestTheme { OnThePage { DeliveryPopover(onDismissRequest = { asked++ }) } } }
        // Android tells the popup's window of a press beside it; a test's press reaches no window but its node's.
        pressOutsideThePopup()
        assertEquals(1, asked)
        onNodeWithText(TEXT).assertExists()
    }

    /**
     * The first press outside is the popover's and no one else's: on the anchor it closes the popover and does not
     * press the anchor, which would open it again. The popup's window is touch modal: Android gives it a press beside
     * it, as a press outside, and gives the app none.
     */
    @Test
    fun a_press_on_the_anchor_asks_to_close_and_does_not_press_it() = runComposeUiTest {
        var asked = 0
        var pressed = 0
        setContent {
            TestTheme {
                OnThePage {
                    DeliveryPopover(
                        onDismissRequest = { asked++ },
                        anchor = { PantrixButton(text = "Details", onClick = { pressed++ }, tagKey = "details") }
                    )
                }
            }
        }
        assertEquals(0, popupFlags() and WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL, "the window is touch modal")
        pressOutsideThePopup()
        assertEquals(1, asked)
        assertEquals(0, pressed)
    }

    /**
     * A popover that passes presses on, as a date picker's ends do, asks to close at a press outside it and lets the
     * press reach what it lands on: the anchor is pressed as well. A press on the popover asks nothing.
     */
    @Test
    fun a_popover_that_passes_presses_lets_the_press_through() = runComposeUiTest {
        var asked = 0
        var pressed = 0
        setContent {
            TestTheme {
                OnThePage {
                    PantrixPopover(
                        visible = true,
                        onDismissRequest = { asked++ },
                        anchor = { PantrixButton(text = "Details", onClick = { pressed++ }, tagKey = "details") },
                        modifier = Modifier,
                        side = PopoverSide.Bottom,
                        alignment = PopoverAlignment.Center,
                        title = TITLE,
                        dismissible = true,
                        style = null,
                        colors = null,
                        tagKey = "delivery",
                        passesPresses = true,
                        padding = Dp.Unspecified
                    ) {
                        PantrixText(text = TEXT)
                    }
                }
            }
        }
        // The window is not touch modal: Android gives the press to the app, and tells the popup it was outside.
        assertTrue(popupFlags() and WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL != 0, "the window passes presses")
        onNodeWithTag(DETAILS).performTouchInput { click() }
        pressOutsideThePopup()
        assertEquals(1, asked)
        assertEquals(1, pressed)
        onNodeWithText(TEXT).performTouchInput { click() }
        assertEquals(1, asked)
    }

    /**
     * A popover that has been told to close is in no one's way while it fades: a press on the app is the app's again,
     * and asks nothing more of the popover.
     */
    @Test
    fun while_it_fades_away_a_press_is_the_app_s_again() = runComposeUiTest {
        var visible by mutableStateOf(true)
        var asked = 0
        var pressed = 0
        setContent {
            TestTheme(motion = SLOW_TO_LEAVE) {
                OnThePage {
                    DeliveryPopover(
                        visible = visible,
                        onDismissRequest = { asked++ },
                        anchor = { PantrixButton(text = "Details", onClick = { pressed++ }, tagKey = "details") }
                    )
                }
            }
        }
        waitForIdle()

        mainClock.autoAdvance = false
        visible = false
        advanceTimeBy(LONG_MILLIS / 4L)
        onNodeWithText(TEXT).assertExists()
        onNodeWithTag(DETAILS).performTouchInput { click() }
        advanceTimeByFrame()
        assertEquals(1, pressed, "the press on the anchor while the popover fades")
        assertEquals(0, asked)
        onNodeWithText(TEXT).assertExists()
    }

    @Test
    fun a_press_on_the_popover_does_not_ask_to_close() = runComposeUiTest {
        var asked = 0
        setContent { TestTheme { OnThePage { DeliveryPopover(onDismissRequest = { asked++ }) } } }
        onNodeWithText(TEXT).performTouchInput { click() }
        assertEquals(0, asked)
    }

    /** No scrim stands around a popover for a screen reader to press: it closes the popover from the popover. */
    @Test
    fun a_screen_reader_closes_it_from_the_popover() = runComposeUiTest {
        var asked = 0
        setContent { TestTheme { OnThePage { DeliveryPopover(onDismissRequest = { asked++ }) } } }
        onNodeWithTag(POPOVER).performSemanticsAction(SemanticsActions.Dismiss)
        assertEquals(1, asked)
    }

    @Test
    fun a_popover_that_is_not_dismissible_is_closed_by_what_it_holds_alone() = runComposeUiTest {
        var asked = 0
        setContent {
            TestTheme { OnThePage { DeliveryPopover(dismissible = false, onDismissRequest = { asked++ }) } }
        }
        onNodeWithTag(TRACK).performKeyInput { pressKey(Key.Escape) }
        onNodeWithTag(PAGE).performTouchInput { click(Offset(4f, 4f)) }
        onNodeWithTag(POPOVER).assert(SemanticsMatcher.keyNotDefined(SemanticsActions.Dismiss))
        assertEquals(0, asked)
        onNodeWithText(TEXT).assertExists()
    }

    @Test
    fun a_keyboard_user_starts_on_its_first_control() = runComposeUiTest {
        setKeyboardContent { TestTheme { OnThePage { DeliveryPopover() } } }
        onNodeWithTag(TRACK).assertIsFocused()
    }

    /**
     * A popover of text alone holds nothing for the focus to start on, so it takes the focus itself: Escape reaches
     * it, and a keyboard user is in the popover and not left on the app under it.
     */
    @Test
    fun a_popover_with_no_control_takes_the_focus_itself() = runComposeUiTest {
        var asked = 0
        setKeyboardContent {
            TestTheme { OnThePage { DeliveryPopover(controls = false, onDismissRequest = { asked++ }) } }
        }
        onNodeWithTag(POPOVER).assertIsFocused()
        onNodeWithTag(POPOVER).performKeyInput { pressKey(Key.Escape) }
        assertEquals(1, asked)
    }

    /**
     * A popover of text alone has no control for the focus to move to, so a keyboard could not reach the end of a
     * long one. While the popover holds the focus itself, the keys that scroll a page scroll what it holds: an arrow
     * by 40dp, a page by what is in view less that, and Home and End to its ends. Those keys go no further; another
     * key does.
     */
    @Test
    fun a_popover_of_text_alone_scrolls_by_the_keyboard() = runComposeUiTest {
        val passedOn = mutableListOf<Key>()
        setKeyboardContent {
            TestTheme {
                OnThePage {
                    DeliveryPopover(modifier = Modifier.hearingKeys(passedOn)) {
                        repeat(MANY_ROWS) { PantrixText(text = "Row ${it + 1}") }
                    }
                }
            }
        }
        onNodeWithTag(POPOVER).assertIsFocused()
        val start = shown("Row 1").top
        val page = scrollArea().size.height - dp(KEY_STEP)

        press(Key.DirectionDown)
        assertEquals(start - dp(KEY_STEP), shown("Row 1").top, "an arrow down")
        press(Key.DirectionUp)
        assertEquals(start, shown("Row 1").top, "an arrow up")
        press(Key.PageDown)
        assertEquals(start - page, shown("Row 1").top, "a page down")
        press(Key.Spacebar)
        assertEquals(start - page * 2, shown("Row 1").top, "the space bar")
        onNodeWithTag(POPOVER).performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.Spacebar) } }
        assertEquals(start - page, shown("Row 1").top, "the space bar with shift")
        press(Key.PageUp)
        assertEquals(start, shown("Row 1").top, "a page up")
        press(Key.MoveEnd)
        assertTrue(popover().holds(shown("Row $MANY_ROWS")), "the last row is not in the popover at its end")
        press(Key.MoveHome)
        assertEquals(start, shown("Row 1").top, "home")
        press(Key.A)
        assertEquals(listOf(Key.ShiftLeft, Key.A), passedOn)
    }

    /**
     * A page is never less than an arrow's step: where little is in view, taking the step off what is in view would
     * leave a page that barely moves, or moves the other way.
     */
    @Test
    fun in_a_short_popover_a_page_is_no_less_than_an_arrow_s_step() = runComposeUiTest {
        val short = PopoverStyle(maxHeight = 96.dp)
        setKeyboardContent {
            TestTheme {
                OnThePage {
                    DeliveryPopover(title = null, style = short) {
                        repeat(MANY_ROWS) { PantrixText(text = "Row ${it + 1}") }
                    }
                }
            }
        }
        val start = shown("Row 1").top
        assertTrue(scrollArea().size.height < dp(KEY_STEP) * 2, "more than two steps are in view")

        press(Key.PageDown)
        assertEquals(start - dp(KEY_STEP), shown("Row 1").top)
    }

    /** With the focus on a control in it, the arrows are not the popover's to scroll by. */
    @Test
    fun with_the_focus_on_a_control_an_arrow_scrolls_nothing() = runComposeUiTest {
        setKeyboardContent {
            TestTheme {
                OnThePage {
                    DeliveryPopover {
                        PantrixButton(text = "Track", onClick = {}, tagKey = "track")
                        repeat(MANY_ROWS) { PantrixText(text = "Row ${it + 1}") }
                    }
                }
            }
        }
        onNodeWithTag(TRACK).assertIsFocused()
        val start = shown("Row 1").top
        onNodeWithTag(TRACK).performKeyInput { pressKey(Key.DirectionDown) }
        waitForIdle()
        assertEquals(start, shown("Row 1").top)
    }

    /** Over what fits there is nothing to scroll, and the keys are left for whoever hears them next. */
    @Test
    fun over_what_fits_a_key_that_would_scroll_is_passed_on() = runComposeUiTest {
        val passedOn = mutableListOf<Key>()
        setKeyboardContent {
            TestTheme {
                OnThePage { DeliveryPopover(controls = false, modifier = Modifier.hearingKeys(passedOn)) }
            }
        }
        onNodeWithTag(POPOVER).assertIsFocused()
        press(Key.DirectionDown)
        press(Key.PageDown)
        assertEquals(listOf(Key.DirectionDown, Key.PageDown), passedOn)
    }

    /** With a control in it the popover is no stop of its own: Tab goes round its controls and nowhere else. */
    @Test
    fun tab_goes_round_its_controls_and_never_reaches_the_popover_or_the_app() = runComposeUiTest {
        setKeyboardContent {
            TestTheme {
                OnThePage {
                    DeliveryPopover(anchor = { PantrixButton(text = "Details", onClick = {}, tagKey = "details") }) {
                        PantrixButton(text = "Track", onClick = {}, tagKey = "track")
                        PantrixButton(text = "Cancel", onClick = {}, tagKey = "cancel")
                    }
                }
            }
        }
        onNodeWithTag(TRACK).assertIsFocused()
        onNodeWithTag(TRACK).performKeyInput { pressKey(Key.Tab) }
        onNodeWithTag(CANCEL).assertIsFocused()
        onNodeWithTag(CANCEL).performKeyInput { pressKey(Key.Tab) }
        onNodeWithTag(TRACK).assertIsFocused()
        onNodeWithTag(POPOVER).assert(isFocused().not())
        onNodeWithTag(DETAILS).assertIsNotFocused()
    }

    /** By touch the focus stays where it was: focus on a text field in the popover would raise the keyboard. */
    @Test
    fun a_popover_with_a_control_opened_by_touch_takes_no_focus() = openedByTouchItTakesNoFocus(controls = true)

    @Test
    fun a_popover_of_text_alone_opened_by_touch_takes_no_focus() = openedByTouchItTakesNoFocus(controls = false)

    private fun openedByTouchItTakesNoFocus(controls: Boolean) = runComposeUiTest {
        setContent { TestTheme { OnThePage { DeliveryPopover(touch = true, controls = controls) } } }
        waitForIdle()
        onNodeWithTag(POPOVER).assert(isFocused().not())
        if (controls) onNodeWithTag(TRACK).assertIsNotFocused()
    }

    /**
     * Once the keyboard comes into use, a popover that was opened by touch takes the focus as one opened by the
     * keyboard does: its first control, or the popover itself where it holds none.
     */
    @Test
    fun opened_by_touch_its_first_control_takes_the_focus_once_the_keyboard_is_in_use() =
        openedByTouchItTakesTheFocusOnceTheKeyboardIsInUse(controls = true)

    @Test
    fun opened_by_touch_a_popover_of_text_alone_takes_the_focus_once_the_keyboard_is_in_use() =
        openedByTouchItTakesTheFocusOnceTheKeyboardIsInUse(controls = false)

    private fun openedByTouchItTakesTheFocusOnceTheKeyboardIsInUse(controls: Boolean) = runComposeUiTest {
        setContent { TestTheme { OnThePage { DeliveryPopover(touch = true, controls = controls) } } }
        waitForIdle()
        onNodeWithTag(POPOVER).assert(isFocused().not())

        leaveTouchModeAsAKeyDoes()
        onNodeWithTag(if (controls) TRACK else POPOVER).assertIsFocused()
    }

    /**
     * Tab is how a keyboard comes into use on the desktop and the web. In a popover of text alone it finds no control
     * to go to, and the popover takes the focus all the same: the arrows then scroll it.
     */
    @Test
    fun a_tab_gives_a_popover_of_text_alone_that_was_opened_by_touch_the_focus() = runComposeUiTest {
        setContent { TestTheme { OnThePage { DeliveryPopover(touch = true, controls = false) } } }
        waitForIdle()
        onNodeWithTag(POPOVER).assert(isFocused().not())

        pressAsTheWindowDoes(POPOVER, KeyEvent.KEYCODE_TAB)
        onNodeWithTag(POPOVER).assertIsFocused()
    }

    /**
     * The popover takes the focus only where the focus is not in it already. Shown again while it fades away, it
     * leaves the focus on the control that had it and does not send it back to its first one.
     */
    @Test
    fun opened_again_while_it_fades_away_the_focus_in_it_is_where_it_was() = runComposeUiTest {
        var visible by mutableStateOf(true)
        setKeyboardContent {
            TestTheme(motion = SLOW_TO_LEAVE) {
                OnThePage {
                    DeliveryPopover(visible = visible) {
                        PantrixButton(text = "Track", onClick = {}, tagKey = "track")
                        PantrixButton(text = "Cancel", onClick = {}, tagKey = "cancel")
                    }
                }
            }
        }
        onNodeWithTag(TRACK).performKeyInput { pressKey(Key.Tab) }
        onNodeWithTag(CANCEL).assertIsFocused()

        mainClock.autoAdvance = false
        visible = false
        repeat(times = FIRST_FRAMES) { advanceTimeByFrame() }
        visible = true
        repeat(times = FIRST_FRAMES) { advanceTimeByFrame() }
        onNodeWithTag(CANCEL).assertIsFocused()
    }

    /**
     * Opened again while it fades away, it is shown again: it takes the focus a keyboard asks for, though the
     * keyboard came into use while it was on its way out.
     */
    @Test
    fun opened_again_while_it_fades_away_it_takes_the_focus_the_keyboard_asks_for() = runComposeUiTest {
        var visible by mutableStateOf(false)
        setContent {
            TestTheme(motion = SLOW_TO_LEAVE) { OnThePage { DeliveryPopover(visible = visible, controls = false) } }
        }
        visible = true
        waitForIdle()
        onNodeWithTag(POPOVER).assert(isFocused().not())

        mainClock.autoAdvance = false
        visible = false
        repeat(times = FIRST_FRAMES) { advanceTimeByFrame() }
        leaveTouchModeAsAKeyDoes()
        repeat(times = FIRST_FRAMES) { advanceTimeByFrame() }
        onNodeWithTag(POPOVER).assert(isFocused().not())

        visible = true
        repeat(times = FIRST_FRAMES) { advanceTimeByFrame() }
        onNodeWithTag(POPOVER).assertIsFocused()
    }

    /** Told to close, it takes no focus any more: a keyboard that comes into use while it fades is the app's. */
    @Test
    fun while_it_fades_away_it_takes_no_focus() = runComposeUiTest {
        var visible by mutableStateOf(true)
        setContent {
            TestTheme(motion = SLOW_TO_LEAVE) {
                OnThePage { DeliveryPopover(visible = visible, touch = true, controls = false) }
            }
        }
        waitForIdle()

        mainClock.autoAdvance = false
        visible = false
        advanceTimeByFrame()
        leaveTouchModeAsAKeyDoes()
        repeat(times = FIRST_FRAMES) { advanceTimeByFrame() }
        onNodeWithText(TEXT).assertExists()
        onNodeWithTag(POPOVER).assert(isFocused().not())
    }

    /** A keyboard user left the anchor to reach the popover, or never was on it: the anchor is where they go on. */
    @Test
    fun once_it_has_closed_the_focus_is_on_its_anchor() = runComposeUiTest {
        var visible by mutableStateOf(true)
        setKeyboardContent {
            TestTheme {
                OnThePage {
                    DeliveryPopover(
                        visible = visible,
                        anchor = { PantrixButton(text = "Details", onClick = {}, tagKey = "details") }
                    )
                }
            }
        }
        onNodeWithTag(TRACK).assertIsFocused()
        onNodeWithTag(DETAILS).assertIsNotFocused()

        visible = false
        waitForIdle()
        onNodeWithTag(DETAILS).assertIsFocused()
    }

    /**
     * Where the focus never left the anchor it stays on the control that has it. In an anchor of several that is the
     * one that opened the popover, and not the first; and it is so whether the anchor is a focus group of its own or
     * not.
     */
    @Test
    fun once_it_has_closed_the_focus_is_still_on_the_control_that_opened_it() =
        onceItHasClosedTheFocusIsOnTheControlThatOpenedIt(group = Modifier)

    @Test
    fun once_it_has_closed_the_focus_is_still_on_the_control_that_opened_it_in_a_focus_group() =
        onceItHasClosedTheFocusIsOnTheControlThatOpenedIt(group = Modifier.focusGroup())

    private fun onceItHasClosedTheFocusIsOnTheControlThatOpenedIt(group: Modifier) = runComposeUiTest {
        var visible by mutableStateOf(false)
        setKeyboardContent {
            TestTheme {
                OnThePage {
                    DeliveryPopover(
                        visible = visible,
                        anchor = {
                            Row(group) {
                                PantrixButton(text = "Copy", onClick = {}, tagKey = "copy")
                                PantrixButton(text = "Details", onClick = {}, tagKey = "details")
                            }
                        }
                    )
                }
            }
        }
        onNodeWithTag(DETAILS).requestFocus()
        visible = true
        waitForIdle()
        onNodeWithTag(TRACK).assertIsFocused()

        visible = false
        waitForIdle()
        onNodeWithTag(DETAILS).assertIsFocused()
        onNodeWithTag(COPY).assertIsNotFocused()
    }

    /**
     * The popover puts no focus group around its anchor: a listener around the call hears the anchor's own focus, as
     * it would without the popover.
     */
    @Test
    fun a_focus_listener_around_the_popover_hears_its_anchor_s_focus() = runComposeUiTest {
        var focused = false
        setKeyboardContent {
            TestTheme {
                OnThePage {
                    Box(Modifier.onFocusChanged { focused = it.isFocused }) {
                        DeliveryPopover(
                            visible = false,
                            anchor = { PantrixButton(text = "Details", onClick = {}, tagKey = "details") }
                        )
                    }
                }
            }
        }
        onNodeWithTag(DETAILS).requestFocus()
        waitForIdle()
        assertTrue(focused, "the listener around the popover is not told that its anchor has the focus")
    }

    /**
     * Opened again while it fades away, it has not closed: its anchor is given no focus, whatever the keyboard has
     * done in between.
     *
     * Android gives the first control of a window that leaves touch mode the focus, where nothing in it has the focus:
     * the page's first control is another one here, and what the anchor is given is the popover's.
     */
    @Test
    fun opened_again_while_it_fades_away_it_gives_its_anchor_no_focus() = runComposeUiTest {
        var visible by mutableStateOf(true)
        setContent {
            TestTheme(motion = SLOW_TO_LEAVE) {
                PantrixButton(text = "First", onClick = {}, tagKey = "first")
                OnThePage {
                    DeliveryPopover(
                        visible = visible,
                        anchor = { PantrixButton(text = "Details", onClick = {}, tagKey = "details") }
                    )
                }
            }
        }
        // Closed by touch, the focus is not sent to the anchor.
        waitForIdle()

        mainClock.autoAdvance = false
        visible = false
        repeat(times = FIRST_FRAMES) { advanceTimeByFrame() }
        onNodeWithTag(DETAILS).assertIsNotFocused()

        leaveTouchModeAsAKeyDoes()
        visible = true
        repeat(times = FIRST_FRAMES) { advanceTimeByFrame() }
        onNodeWithText(TEXT).assertExists()
        onNodeWithTag(DETAILS).assertIsNotFocused()
    }

    /** A popover that is closed from the start has taken the focus nowhere: it gives none to its anchor either. */
    @Test
    fun a_popover_that_starts_closed_gives_its_anchor_no_focus() = runComposeUiTest {
        setContent {
            TestTheme {
                OnThePage {
                    DeliveryPopover(
                        visible = false,
                        anchor = { PantrixButton(text = "Details", onClick = {}, tagKey = "details") }
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithTag(DETAILS).assertIsNotFocused()
    }

    /**
     * By touch the focus was never the popover's, so there is none to give back: an anchor that is a text field is
     * not given the focus as the popover closes, which would raise the keyboard.
     */
    @Test
    fun a_popover_closed_by_touch_leaves_the_focus_where_it_was() = runComposeUiTest {
        var visible by mutableStateOf(true)
        setContent {
            TestTheme {
                OnThePage {
                    DeliveryPopover(
                        visible = visible,
                        touch = true,
                        anchor = { PantrixTextField(state = rememberTextFieldState(), tagKey = "iban") }
                    )
                }
            }
        }
        waitForIdle()
        visible = false
        waitForIdle()
        onNodeWithText(TEXT).assertDoesNotExist()
        onNodeWithTag(FIELD).assertIsNotFocused()
    }

    /**
     * The popover says that it has the focus only while it has it: once a control has come into it and the focus has
     * moved on to that control, the popover is not what is focused any more.
     */
    @Test
    fun a_popover_that_took_the_focus_itself_gives_it_on_to_a_control_that_comes() = runComposeUiTest {
        var withAControl by mutableStateOf(false)
        setKeyboardContent {
            TestTheme {
                OnThePage {
                    DeliveryPopover {
                        PantrixText(text = TEXT)
                        if (withAControl) PantrixButton(text = "Track", onClick = {}, tagKey = "track")
                    }
                }
            }
        }
        onNodeWithTag(POPOVER).assertIsFocused()

        withAControl = true
        waitForIdle()
        onNodeWithTag(POPOVER).performKeyInput { pressKey(Key.Tab) }
        onNodeWithTag(TRACK).assertIsFocused()
        onNodeWithTag(POPOVER).assert(isFocused().not())
    }

    /**
     * While a popover is shown it has the keyboard, so what the app shows under it shows no focus: the ring around
     * the anchor is not drawn until the popover has closed.
     */
    @Test
    fun the_focus_ring_of_its_anchor_is_not_drawn_while_it_is_shown() = runComposeUiTest {
        var visible by mutableStateOf(false)
        setKeyboardContent {
            TestTheme {
                OnThePage {
                    Box(Modifier.testTag(AROUND_THE_ANCHOR).padding(AROUND)) {
                        DeliveryPopover(
                            visible = visible,
                            controls = false,
                            anchor = { PantrixButton(text = "Details", onClick = {}, tagKey = "details") }
                        )
                    }
                }
            }
        }
        onNodeWithTag(DETAILS).requestFocus()
        assertTrue(drawnAs(AROUND_THE_ANCHOR).shows(LIGHT_THEME.focusRing), "no ring around the focused anchor")

        visible = true
        waitForIdle()
        assertFalse(drawnAs(AROUND_THE_ANCHOR).shows(LIGHT_THEME.focusRing), "a ring under the popover")

        visible = false
        waitForIdle()
        assertTrue(drawnAs(AROUND_THE_ANCHOR).shows(LIGHT_THEME.focusRing), "no ring once the popover has closed")
    }

    /**
     * An open popover that is taken out of the composition, and not closed, leaves nothing behind: its layer goes,
     * and the app is under no layer any more.
     */
    @Test
    fun an_open_popover_taken_out_of_the_composition_leaves_nothing_behind() = runComposeUiTest {
        var composed by mutableStateOf(true)
        setKeyboardContent {
            TestTheme {
                OnThePage {
                    Box(Modifier.testTag(AROUND_THE_ANCHOR).padding(AROUND)) {
                        PantrixButton(text = "Details", onClick = {}, tagKey = "details")
                    }
                    if (composed) DeliveryPopover(controls = false)
                }
            }
        }
        onNodeWithTag(DETAILS).requestFocus()
        assertFalse(drawnAs(AROUND_THE_ANCHOR).shows(LIGHT_THEME.focusRing), "a ring under the popover")

        composed = false
        waitForIdle()
        onNodeWithText(TEXT).assertDoesNotExist()
        assertTrue(drawnAs(AROUND_THE_ANCHOR).shows(LIGHT_THEME.focusRing), "no ring once the popover has gone")
    }

    /**
     * A lazy list throws a row away while it measures, once the row has scrolled out of it. A popover shown in that
     * row, with no focus in it to hold the row, goes with the row: its layer is thrown away inside a measuring pass
     * and nothing breaks. It is there again when its row is.
     */
    @Test
    fun a_popover_whose_row_a_lazy_list_throws_away_goes_with_the_row_and_comes_back_with_it() = runComposeUiTest {
        setContent {
            TestTheme {
                LazyColumn(Modifier.size(width = 400.dp, height = 200.dp).testTag(LIST)) {
                    items(count = ROWS_IN_THE_LIST) { row ->
                        Box(Modifier.height(50.dp)) {
                            if (row == 0) DeliveryPopover(touch = true) else PantrixText(text = "Row $row")
                        }
                    }
                }
            }
        }
        onNodeWithText(TEXT).assertExists()

        onNodeWithTag(LIST).performScrollToIndex(ROWS_IN_THE_LIST - 1)
        waitForIdle()
        onNodeWithText("Row ${ROWS_IN_THE_LIST - 1}").assertExists()
        onNodeWithText(TEXT).assertDoesNotExist()

        onNodeWithTag(LIST).performScrollToIndex(0)
        waitForIdle()
        onNodeWithText(TEXT).assertExists()
    }

    @Test
    fun it_says_that_it_opened_and_that_it_was_asked_to_close() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        var visible by mutableStateOf(false)
        setKeyboardContent { TestTheme(analytics = analytics) { OnThePage { DeliveryPopover(visible = visible) } } }
        assertEquals(emptyList(), analytics.eventsOf("Popover"))

        visible = true
        waitForIdle()
        onNodeWithTag(TRACK).performKeyInput { pressKey(Key.Escape) }
        // Closed by its caller, with no one asking: nothing more is said.
        visible = false
        waitForIdle()
        val said = analytics.eventsOf("Popover")
        assertEquals(listOf("open", "dismiss"), said.map { it.action })
        assertEquals(listOf(POPOVER, POPOVER), said.map { it.testTag })
    }

    @Test
    fun a_call_s_own_style_goes_over_the_theme_s() = runComposeUiTest {
        val own = PopoverStyle(gap = 20.dp, minWidth = 200.dp)
        setContent {
            TestTheme { OnThePage { DeliveryPopover(title = null, text = "Hi", controls = false, style = own) } }
        }
        assertEquals(anchor().bottom + dp(20), popover().top)
        assertEquals(dp(200), popover().width)
    }

    /** The gap and the margin are air, and a denser theme has less of it. */
    @Test
    fun a_denser_theme_brings_it_closer_to_its_anchor() = runComposeUiTest {
        setContent { TestTheme(density = PantrixDensity.Compact) { OnThePage { DeliveryPopover() } } }
        val compact = PopoverStyle.resolve(density = PantrixDensity.Compact)
        assertTrue(compact.gap < GAP.dp, "the gap is $compact.gap at the compact density")
        assertEquals(anchor().bottom + with(density) { compact.gap.toPx() }, popover().top, absoluteTolerance = 0.5f)
    }

    /**
     * A layout that composes while it measures throws its content away inside a measuring pass when its room crosses a
     * line. An open popover that is thrown away there goes with it, its window too, and comes back with the room.
     */
    @Test
    fun a_popover_whose_anchor_is_thrown_away_while_the_window_is_measured_goes_with_it() = runComposeUiTest {
        var width by mutableStateOf(600.dp)
        setContent { TestTheme { WhileItHasRoom(width) { DeliveryPopover() } } }
        onNodeWithTag(POPOVER).assertExists()

        width = 400.dp
        waitForIdle()
        onNodeWithText(NO_ROOM_FOR_IT).assertExists()
        onNodeWithTag(POPOVER).assertDoesNotExist()

        width = 600.dp
        waitForIdle()
        onNodeWithTag(POPOVER).assertExists()
    }

    /**
     * A popover in a dialog is a window of its own over the dialog's window. It sits beside its anchor all the same:
     * the anchor tells where it is on the screen.
     */
    @Test
    fun in_a_dialog_it_sits_beside_its_anchor() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixDialog(
                    visible = true,
                    onDismissRequest = {},
                    title = "Delete the file?",
                    actions = { PantrixButton(text = "Cancel", onClick = {}, tagKey = "cancel") },
                    tagKey = "delete"
                ) {
                    DeliveryPopover()
                }
            }
        }
        untilShown()
        waitForIdle()
        assertEquals(anchor().bottom + dp(GAP), popover().top)
        assertEquals(anchor().center.x, popover().center.x, absoluteTolerance = 0.5f)
    }

    /** The popover is the preset's gap from its anchor, and a long text makes it the preset's widest. */
    @Test
    fun the_preset_places_it_and_makes_it_as_wide() = runComposeUiTest {
        setContent { TestTheme { OnThePage { DeliveryPopover(text = LONG_TEXT) } } }
        val preset = PopoverStyle.preset
        assertEquals(anchor().bottom + preset.gap.value * density.density, popover().top, "the gap")
        assertEquals(preset.maxWidth.value * density.density, popover().width, "the width")
    }

    private fun ComposeUiTest.anchor(): Rect = onNodeWithTag(ANCHOR).fetchSemanticsNode().boundsOnTheScreen

    private fun ComposeUiTest.popover(): Rect = onNodeWithTag(POPOVER).fetchSemanticsNode().boundsOnTheScreen

    private fun ComposeUiTest.page(): Rect = onNodeWithTag(PAGE).fetchSemanticsNode().boundsOnTheScreen

    /** Where the text [text] is in the window, whether it is in view or scrolled out of it. */
    private fun ComposeUiTest.shown(text: String): Rect {
        val node = onNodeWithText(text).fetchSemanticsNode()
        return Rect(node.positionOnTheScreen, node.size.toSize())
    }

    private fun ComposeUiTest.dp(value: Int): Float = with(density) { value.dp.toPx() }

    /** What the popover holds under its title: the part of it that scrolls. */
    private fun ComposeUiTest.scrollArea(): SemanticsNode =
        onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange)).fetchSemanticsNode()

    /** A key pressed in the popover, and what it leads to settled. */
    private fun ComposeUiTest.press(key: Key) {
        onNodeWithTag(POPOVER).performKeyInput { pressKey(key) }
        waitForIdle()
    }

    /** Whether all of [other] is inside this. */
    private fun Rect.holds(other: Rect): Boolean =
        left <= other.left && top <= other.top && right >= other.right && bottom >= other.bottom

    // What a popover is on Android: a window of its own, put where the popover belongs and kept clear of the
    // status bar and the keyboard, which back and Escape reach, and whose test tags are shown to automation. On a
    // phone's screen, 400 by 800dp at a pixel to a dp; the anchor is 100 by 40, the gap and the margin 8.

    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun its_window_is_put_below_the_anchor_and_centred_on_it() = runComposeUiTest {
        setContent { Themed { OnAPhone { NotePopover() } } }
        waitForIdle()
        val anchor = anchor()
        val window = popoversWindow()
        assertEquals(anchor.bottom.toInt() + GAP, window.attributes().y)
        assertEquals(anchor.center.x.toInt() - window.width / 2, window.attributes().x)
    }

    /**
     * Android tells a popup the size its system bars leave, and counts the anchor from the top of the window all the
     * same. A popover asked above an anchor that stands just under the status bar would fit in the window and not
     * under the bar: it goes below.
     */
    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun it_keeps_clear_of_the_status_bar() = runComposeUiTest {
        lateinit var view: View
        setContent {
            view = LocalView.current
            Themed { OnAPhone(at = UNDER_THE_BAR) { NotePopover(side = PopoverSide.Top) } }
        }
        waitForIdle()
        val anchor = anchor()
        val above = anchor.top.toInt() - GAP - popoversWindow().height
        assertEquals(above, popoversWindow().attributes().y, "above, with no bar")

        runOnUiThread { view.insetBy(top = STATUS_BAR) }
        waitForIdle()
        assertEquals(anchor.bottom.toInt() + GAP, popoversWindow().attributes().y, "below, clear of the bar")
    }

    /** The keyboard takes the bottom of the window: a popover that would end under it goes above its anchor. */
    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun it_keeps_clear_of_the_keyboard() = runComposeUiTest {
        lateinit var view: View
        setContent {
            view = LocalView.current
            Themed { OnAPhone(at = OVER_THE_KEYBOARD) { NotePopover() } }
        }
        waitForIdle()
        val anchor = anchor()
        assertEquals(anchor.bottom.toInt() + GAP, popoversWindow().attributes().y, "below, with no keyboard")

        runOnUiThread { view.insetBy(keyboard = KEYBOARD) }
        waitForIdle()
        assertEquals(
            anchor.top.toInt() - GAP - popoversWindow().height,
            popoversWindow().attributes().y,
            "above, clear of the keyboard"
        )
    }

    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun back_and_escape_ask_to_close() = runComposeUiTest {
        var asked = 0
        setContent { Themed { OnAPhone { NotePopover(onDismissRequest = { asked++ }) } } }
        waitForIdle()
        runOnUiThread { popoversWindow().press(KeyEvent.KEYCODE_BACK) }
        assertEquals(1, asked)
        runOnUiThread { popoversWindow().press(KeyEvent.KEYCODE_ESCAPE) }
        assertEquals(2, asked)
    }

    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun a_popover_that_is_not_dismissible_ignores_back_and_a_press_outside() = runComposeUiTest {
        var asked = 0
        setContent { Themed { OnAPhone { NotePopover(dismissible = false, onDismissRequest = { asked++ }) } } }
        waitForIdle()
        runOnUiThread {
            popoversWindow().press(KeyEvent.KEYCODE_BACK)
            popoversWindow().pressOutside()
        }
        assertEquals(0, asked)
        onNodeWithTag(NOTE_POPOVER).assertExists()
    }

    /**
     * The window takes the keyboard while the popover is shown, which is what gives it back and Escape. Told to
     * close, it gives the keyboard back to the app at once, while the popover still fades, and the app the presses.
     */
    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun its_window_has_the_keyboard_while_it_is_shown_and_not_while_it_fades_away() = runComposeUiTest {
        var visible by mutableStateOf(true)
        setContent { Themed(motion = SLOW_TO_LEAVE) { OnAPhone { NotePopover(visible = visible) } } }
        waitForIdle()
        assertEquals(0, popoversWindow().flags() and WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE)

        mainClock.autoAdvance = false
        visible = false
        // The frames it takes to compose what was asked and for the window to be told, well short of the exit. The
        // look at the popover after each lets the work a frame set going be done.
        repeat(times = FRAMES_TO_TELL_THE_WINDOW) {
            mainClock.advanceTimeByFrame()
            onNodeWithTag(NOTE_POPOVER).assertExists()
        }
        assertEquals(
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            popoversWindow().flags() and WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
        )
    }

    /**
     * The theme marks the root of the app's window so that UI Automator sees the test tags as resource ids. A popover
     * is another window: its tags are seen because the popover marks its own root.
     */
    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun the_test_tags_in_the_popover_are_shown_to_automation() = runComposeUiTest {
        setContent { Themed { OnAPhone { NotePopover() } } }
        onAllNodes(SHOWS_TAGS_TO_AUTOMATION and hasAnyAncestor(isPopup()), useUnmergedTree = true).assertCountEquals(1)
    }

    /** Where the theme shows no tags, the popover shows none either. */
    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun a_popover_in_a_theme_that_shows_no_tags_shows_none() = runComposeUiTest {
        setContent { Themed(testTagPolicy = TestTagPolicy.Off) { OnAPhone { NotePopover() } } }
        onNode(isPopup()).assertExists()
        onAllNodes(SHOWS_TAGS_TO_AUTOMATION, useUnmergedTree = true).assertCountEquals(0)
    }

    /** The popover's own window: the view Android's window manager was handed, which holds what the popover draws. */
    private fun ComposeUiTest.popoversWindow(): View {
        val root = onNode(isPopup()).fetchSemanticsNode().root as ViewRootForTest
        return root.view.parent as View
    }

    /** Where the window manager was told to put the window, from the corner of the app's window. */
    private fun View.attributes(): IntOffset {
        val params = layoutParams as WindowManager.LayoutParams
        return IntOffset(params.x, params.y)
    }

    private fun View.flags(): Int = (layoutParams as WindowManager.LayoutParams).flags

    private fun View.press(keyCode: Int) {
        dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
        dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
    }

    private fun View.pressOutside() {
        val outside = MotionEvent.obtain(0L, 0L, MotionEvent.ACTION_OUTSIDE, 0f, 0f, 0)
        onTouchEvent(outside)
        outside.recycle()
    }

    /**
     * Tells the app's content of a status bar and a keyboard, as Android does where one is there and the app draws
     * edge to edge. It is told to the view Compose is in: the window of a test's activity is not edge to edge, and
     * keeps what it is told of the bars to itself.
     */
    private fun View.insetBy(
        top: Int = 0,
        keyboard: Int = 0
    ) {
        val insets = WindowInsetsCompat.Builder()
            .setInsets(WindowInsetsCompat.Type.statusBars(), Insets.of(0, top, 0, 0))
            .setInsets(WindowInsetsCompat.Type.ime(), Insets.of(0, 0, 0, keyboard))
            .build()
        ViewCompat.dispatchApplyWindowInsets(this, insets)
    }
}

/** The window as a page, with [content] placed [at] a point of it: an anchor with room around it on every side. */
@Composable
private fun OnThePage(
    at: DpOffset = DpOffset(400.dp, 200.dp),
    content: @Composable () -> Unit
) {
    Box(Modifier.fillMaxSize().testTag(PAGE)) {
        Box(Modifier.offset(at.x, at.y)) { content() }
    }
}

/**
 * The popover under test, beside an anchor of 100 by 40dp unless a test gives its own: a title, a text, and a button
 * unless [controls] is off.
 */
@SuppressLint("ModifierParameter") // The helper's own modifier, given by name where a test needs it.
@Composable
private fun DeliveryPopover(
    visible: Boolean = true,
    side: PopoverSide = PopoverSide.Bottom,
    alignment: PopoverAlignment = PopoverAlignment.Center,
    title: String? = TITLE,
    text: String = TEXT,
    controls: Boolean = true,
    dismissible: Boolean = true,
    touch: Boolean = false,
    style: PopoverStyle? = null,
    tagKey: String = "delivery",
    modifier: Modifier = Modifier,
    onDismissRequest: () -> Unit = {},
    anchor: @Composable () -> Unit = { Box(Modifier.size(width = 100.dp, height = 40.dp).testTag(ANCHOR)) },
    content: (@Composable ColumnScope.() -> Unit)? = null
) {
    if (touch) {
        val inputModeManager = LocalInputModeManager.current
        SideEffect { inputModeManager.requestInputMode(InputMode.Touch) }
    }
    PantrixPopover(
        visible = visible,
        onDismissRequest = onDismissRequest,
        anchor = anchor,
        modifier = modifier,
        side = side,
        alignment = alignment,
        title = title,
        dismissible = dismissible,
        style = style,
        tagKey = tagKey
    ) {
        if (content != null) {
            content()
        } else {
            PantrixText(text = text)
            if (controls) PantrixButton(text = "Track", onClick = {}, tagKey = "track")
        }
    }
}

/** A popover filled with a colour no theme has, with no edge of another colour: what is drawn of it is found by it. */
@Composable
private fun ColouredPopover(
    visible: Boolean,
    modifier: Modifier = Modifier,
    style: PopoverStyle = PopoverStyle(elevation = 0.dp)
) {
    PantrixPopover(
        visible = visible,
        onDismissRequest = {},
        anchor = { Box(Modifier.size(width = 100.dp, height = 40.dp).testTag(ANCHOR)) },
        modifier = modifier,
        style = style,
        colors = PopoverColors(container = OWN_PURPLE, border = OWN_PURPLE),
        tagKey = "delivery"
    ) {
        Box(Modifier.size(width = 160.dp, height = 80.dp))
    }
}

/** Every key that goes down and reaches this modifier is added to [heard]: the keys the popover did not take. */
private fun Modifier.hearingKeys(heard: MutableList<Key>): Modifier = onKeyEvent { event ->
    if (event.type == KeyEventType.KeyDown) heard += event.key
    false
}

private const val PAGE = "page"
private const val LIST = "list"
private const val ROWS_IN_THE_LIST = 60
private const val PLAIN_POPUP = "plain popup"
private const val ANCHOR = "anchor"
private const val NEXT = "next"
private const val POPOVER = "Popover_delivery"
private const val DETAILS = "Button_details"
private const val COPY = "Button_copy"
private const val TRACK = "Button_track"
private const val FIELD = "TextField_iban"
private const val CANCEL = "Button_cancel"
private const val AROUND_THE_ANCHOR = "around the anchor"
private const val TITLE = "Delivery"
private const val TEXT = "Arrives on Tuesday"
private const val LONG_TEXT = "It arrives on Tuesday between nine and twelve, and the courier calls ten minutes ahead."
private const val MANY_ROWS = 60

/** Android's preset, in dp. */
private const val GAP = 8
private const val MARGIN = 8
private const val MIN_WIDTH = 112
private const val MAX_WIDTH = 320
private const val MAX_HEIGHT = 320

/** The theme's `lg` inside the popover, and its `sm` between what the popover holds. */
private const val PADDING = 16
private const val SPACING = 8

/** Android's touch target, which a button keeps room for around what it draws. */
private const val TOUCH_TARGET = 48

/** The room around the anchor in which its focus ring is looked for: the ring, and no part of the popover. */
private val AROUND = 4.dp

/** Where the anchor stands on a page of four pixels to a dp, which is 256 by 192dp: the popover has room below it. */
private val NEAR_THE_CORNER = DpOffset(20.dp, 0.dp)

private const val LONG_MILLIS = 400
private val SLOW_TO_ENTER = PantrixMotion(fast = 30, normal = LONG_MILLIS, slow = 30)
private val SLOW_TO_LEAVE = PantrixMotion(fast = LONG_MILLIS, normal = 30, slow = 30)
private val SLOW_BOTH_WAYS = PantrixMotion(fast = LONG_MILLIS, normal = LONG_MILLIS, slow = 30)

/** How far an arrow key scrolls what a popover holds, in dp. */
private const val KEY_STEP = 40

/** How far in from a corner, along both axes, the shape is looked at: a dp on a page of four pixels to a dp. */
private const val CORNER_PROBE_PX = 4

/** The frames a layer takes to show what it holds once it is asked for. */
private const val FIRST_FRAMES = 3

/** Pantrix's light theme, with motion off unless a test asks for it, so that the popover is there at once. */
@Composable
private fun Themed(
    testTagPolicy: TestTagPolicy = TestTagPolicy.Stable,
    motion: PantrixMotion = PantrixMotion(reduceMotion = true),
    content: @Composable () -> Unit
) {
    PantrixTheme(
        darkTheme = false,
        motion = motion,
        testTagPolicy = testTagPolicy,
        content = content
    )
}

/** The window as a page, with [content] placed [at] a point of it. */
@Composable
private fun OnAPhone(
    at: Pair<Dp, Dp> = 150.dp to 200.dp,
    content: @Composable () -> Unit
) {
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.offset(at.first, at.second)) { content() }
    }
}

/** A popover of one line, 32dp of padding and a line of text high, beside an anchor of 100 by 40dp. */
@Composable
private fun NotePopover(
    visible: Boolean = true,
    side: PopoverSide = PopoverSide.Bottom,
    dismissible: Boolean = true,
    onDismissRequest: () -> Unit = {}
) {
    PantrixPopover(
        visible = visible,
        onDismissRequest = onDismissRequest,
        anchor = { Box(Modifier.size(width = 100.dp, height = 40.dp).testTag(ANCHOR)) },
        side = side,
        dismissible = dismissible,
        tagKey = "note"
    ) {
        PantrixText(text = "Saved")
    }
}

/** A node that shows the test tags under it to Android's automation, as resource ids. */
@OptIn(ExperimentalComposeUiApi::class)
private val SHOWS_TAGS_TO_AUTOMATION =
    SemanticsMatcher.expectValue(SemanticsPropertiesAndroid.TestTagsAsResourceId, true)

private const val NOTE_POPOVER = "Popover_note"

/** The frames it takes to compose what was asked and for the window to be told, well short of an exit. */
private const val FRAMES_TO_TELL_THE_WINDOW = 4

/** A status bar's height here, and an anchor just under it: above it a popover fits the window, and not the room. */
private const val STATUS_BAR = 60
private val UNDER_THE_BAR = 150.dp to 110.dp

/** A keyboard's height here, and an anchor just over it: below it a popover fits the window, and not the room. */
private const val KEYBOARD = 300
private val OVER_THE_KEYBOARD = 150.dp to 400.dp
