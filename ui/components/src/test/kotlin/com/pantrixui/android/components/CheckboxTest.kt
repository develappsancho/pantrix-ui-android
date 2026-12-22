package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.elements.checkbox.CheckboxStyle
import com.pantrixui.android.components.elements.checkbox.PantrixCheckbox
import com.pantrixui.android.components.elements.checkbox.PantrixTriStateCheckbox
import com.pantrixui.android.components.elements.form.FormField
import com.pantrixui.android.components.elements.form.FormState
import com.pantrixui.android.components.elements.form.Rules
import com.pantrixui.android.components.elements.form.field
import com.pantrixui.android.components.elements.form.rememberFormState
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.platform.HapticType
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.Dark
import com.pantrixui.android.foundation.token.color.Light
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.color.contrastRatio
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.typography.TypeRole
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.RecordingHaptics
import com.pantrixui.android.testing.advanceTimeBy
import com.pantrixui.android.testing.advanceTimeByFrame
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A checkbox is a box and its label in one target: a press anywhere on the row toggles it, a screen reader hears one
 * thing with a name and a state, and the box stands on the first line of what it is the box of. It is drawn as large
 * as its style says, in colours that say what it is, and bound to a form's field it takes the field's value, error and
 * name.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Suppress("LargeClass") // Every behaviour of the checkbox, as the component that draws it.
class CheckboxTest {
    @Test
    fun a_checkbox_says_what_it_is_and_whether_it_is_checked() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixCheckbox(checked = true, onCheckedChange = {}, tagKey = "on")
                    PantrixCheckbox(checked = false, onCheckedChange = {}, tagKey = "off")
                }
            }
        }
        onNodeWithTag("Checkbox_on")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Checkbox))
            .assertIsOn()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "On"))
        onNodeWithTag("Checkbox_off")
            .assertIsOff()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Off"))
    }

    @Test
    fun a_press_toggles_it_and_so_does_a_press_on_its_label() = runComposeUiTest {
        setContent { TestTheme { Subscribe() } }
        // One target, named by its label: the words are most of what a finger can hit.
        onNodeWithTag("Checkbox_subscribe").assertIsOff().assertTextEquals("Subscribe").performClick()
        onNodeWithTag("Checkbox_subscribe").assertIsOn()
        onNodeWithText("Subscribe", useUnmergedTree = true).performClick()
        onNodeWithTag("Checkbox_subscribe").assertIsOff()
    }

    /** A "select all" over a list that is half selected is neither checked nor unchecked, and says which it is. */
    @Test
    fun an_indeterminate_checkbox_says_so_and_is_not_read_as_unchecked() = runComposeUiTest {
        setContent {
            TestTheme { PantrixTriStateCheckbox(state = ToggleableState.Indeterminate, onClick = {}, tagKey = "all") }
        }
        onNodeWithTag("Checkbox_all")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.ToggleableState, ToggleableState.Indeterminate))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Partially selected"))
    }

    @Test
    fun a_press_on_a_tri_state_checkbox_asks_and_changes_nothing_by_itself() = runComposeUiTest {
        var asked = 0
        setContent {
            TestTheme {
                PantrixTriStateCheckbox(state = ToggleableState.Indeterminate, onClick = { asked++ }, tagKey = "all")
            }
        }
        onNodeWithTag("Checkbox_all").performClick()
        assertEquals(1, asked)
        onNodeWithTag("Checkbox_all")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.ToggleableState, ToggleableState.Indeterminate))
    }

    /** The tag stays as it is in every language. What is read out does not. */
    @Test
    fun the_state_is_read_out_in_the_theme_s_language() = runComposeUiTest {
        setContent {
            TestTheme(locale = PantrixLocale.Turkish) {
                PantrixCheckbox(checked = true, onCheckedChange = {}, tagKey = "terms")
            }
        }
        onNodeWithTag("Checkbox_terms")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Açık"))
    }

    /**
     * A checkbox without a callback only shows a state. It is still one thing with a name: a screen reader that met
     * a box saying "checked" and, further on, a text saying what, would have to put the two together itself.
     */
    @Test
    fun a_read_only_checkbox_takes_no_press_and_still_says_its_name_and_its_state() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        val haptics = RecordingHaptics()
        setContent {
            TestTheme(analytics = analytics, haptics = haptics) {
                PantrixCheckbox(checked = true, onCheckedChange = null, label = "Subscribed", tagKey = "summary")
            }
        }
        onNodeWithTag("Checkbox_summary")
            .assertHasNoClickAction()
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Focused))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Checkbox))
            .assertIsOn()
            .assertTextEquals("Subscribed")
            .performClick()
        onNodeWithTag("Checkbox_summary").assertIsOn()
        assertTrue(
            analytics.events.isEmpty() && haptics.played.isEmpty(),
            "a read-only checkbox reported ${analytics.events} and played ${haptics.played}"
        )
    }

    @Test
    fun a_disabled_checkbox_says_so_and_cannot_be_toggled() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        val haptics = RecordingHaptics()
        var changes = 0
        setContent {
            TestTheme(analytics = analytics, haptics = haptics) {
                Column {
                    PantrixCheckbox(
                        checked = false,
                        onCheckedChange = { changes++ },
                        enabled = false,
                        label = "Subscribe",
                        tagKey = "subscribe"
                    )
                    // Nothing to press, and still disabled for whoever cannot see its colours.
                    PantrixCheckbox(checked = true, onCheckedChange = null, enabled = false, tagKey = "summary")
                }
            }
        }
        onNodeWithTag("Checkbox_subscribe").assertIsNotEnabled().assertIsOff().performClick()
        onNodeWithTag("Checkbox_summary").assertIsNotEnabled().assertIsOn()
        assertEquals(0, changes)
        assertTrue(
            analytics.events.isEmpty() && haptics.played.isEmpty(),
            "a disabled checkbox reported ${analytics.events} and played ${haptics.played}"
        )
    }

    /** A checkbox in a table's row has no words beside it, and still has to say which row it selects. */
    @Test
    fun a_checkbox_without_a_label_takes_its_name_from_the_description() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixCheckbox(
                        checked = false,
                        onCheckedChange = {},
                        contentDescription = "Select order 1042",
                        tagKey = "row"
                    )
                    PantrixTriStateCheckbox(
                        state = ToggleableState.Off,
                        onClick = null,
                        contentDescription = "Select all orders",
                        tagKey = "all"
                    )
                }
            }
        }
        onNodeWithTag("Checkbox_row").assertContentDescriptionEquals("Select order 1042")
        onNodeWithTag("Checkbox_all").assertContentDescriptionEquals("Select all orders")
    }

    /** An error that can be seen and not heard is no error state for whoever listens. */
    @Test
    fun an_error_is_announced_and_without_one_nothing_is() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixCheckbox(
                        checked = false,
                        onCheckedChange = {},
                        label = "I accept the terms",
                        supportingText = "Accept the terms to go on",
                        error = true,
                        tagKey = "terms"
                    )
                    PantrixCheckbox(checked = false, onCheckedChange = {}, tagKey = "fine")
                }
            }
        }
        onNodeWithTag("Checkbox_terms")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, "Invalid input"))
            .assertTextEquals("I accept the terms", "Accept the terms to go on")
        onNodeWithTag("Checkbox_fine").assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Error))
    }

    @Test
    fun a_toggle_is_reported_by_the_checkbox_s_identity_and_felt() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        val haptics = RecordingHaptics()
        setContent {
            TestTheme(analytics = analytics, haptics = haptics) {
                TestScope("Settings") { Subscribe() }
            }
        }
        onNodeWithTag("Settings.Checkbox_subscribe").performClick()
        onNodeWithTag("Settings.Checkbox_subscribe").assertIsOn().performClick()
        // The state it had when it was pressed, and never its label.
        assertEquals(
            listOf("Off", "On").map { state ->
                PantrixUiEvent(
                    component = "Checkbox",
                    action = "toggle",
                    testTag = "Settings.Checkbox_subscribe",
                    screen = "Settings",
                    props = mapOf("state" to state)
                )
            },
            analytics.events
        )
        assertEquals(listOf(HapticType.ToggleOn, HapticType.ToggleOff), haptics.played)
    }

    @Test
    fun space_and_enter_toggle_a_checkbox_that_has_the_focus() = runComposeUiTest {
        setKeyboardContent { TestTheme { Subscribe() } }
        onNodeWithTag("Checkbox_subscribe").requestFocus()
        onNodeWithTag("Checkbox_subscribe").assertIsFocused().performKeyInput { pressKey(Key.Spacebar) }
        onNodeWithTag("Checkbox_subscribe").assertIsOn().performKeyInput { pressKey(Key.Enter) }
        onNodeWithTag("Checkbox_subscribe").assertIsOff()
    }

    /**
     * The ring of keyboard focus goes around the box, a gap as wide as the ring away from it, as it goes around a
     * button. Around the whole row it would be a frame around a line of text.
     */
    @Test
    fun the_focus_ring_goes_around_the_box_and_not_around_the_row() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setKeyboardContent {
            TestTheme {
                colors = PantrixTheme.colors
                OnASurface { Subscribe() }
            }
        }
        assertNull(pixelsOf("subscribe").boundsOf(colors.focusRing), "a ring around a checkbox without the focus")
        onNodeWithTag("Checkbox_subscribe").requestFocus()
        waitForIdle()
        val pixels = pixelsOf("subscribe")
        val box = assertNotNull(pixels.boundsOf(colors.borderStrong), "the box")
        val ring = assertNotNull(pixels.boundsOf(colors.focusRing), "the ring around a checkbox with the focus")
        assertEquals(box.inflate(RING_REACH_PX), ring)
    }

    /**
     * The box is 18dp, and a finger needs 48: the checkbox takes that room in the layout, and a press in the room
     * beside the box reaches it.
     */
    @Test
    fun a_checkbox_keeps_the_platform_s_touch_target_around_its_small_box() = runComposeUiTest {
        setContent {
            TestTheme {
                Box(Modifier.testTag("room")) { Subscribe(label = null) }
            }
        }
        val room = onNodeWithTag("room").getBoundsInRoot()
        assertEquals(TOUCH_TARGET to TOUCH_TARGET, room.width to room.height)
        onNodeWithTag("Checkbox_subscribe").performTouchInput { click(Offset(center.x, -OUTSIDE.toPx())) }
        onNodeWithTag("Checkbox_subscribe").assertIsOn()
    }

    /**
     * The style's size is the box's, edge included: 18dp on Android, as Material draws it. An edge drawn half outside
     * the box would make it 20.
     */
    @Test
    fun the_box_is_as_large_as_its_style_says_with_its_edge() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                OnASurface {
                    PantrixCheckbox(checked = false, onCheckedChange = {}, tagKey = "off")
                    PantrixCheckbox(checked = true, onCheckedChange = {}, tagKey = "on")
                    PantrixCheckbox(
                        checked = false,
                        onCheckedChange = {},
                        style = CheckboxStyle(size = BIG_BOX),
                        tagKey = "big"
                    )
                    PantrixCheckbox(
                        checked = false,
                        onCheckedChange = {},
                        style = CheckboxStyle(shape = ShapeSpec.Fixed(RectangleShape)),
                        tagKey = "square"
                    )
                }
            }
        }
        assertEquals(BOX to BOX, sizeOf(pixelsOf("off").boundsOf(colors.borderStrong)))
        assertEquals(BOX to BOX, sizeOf(pixelsOf("on").boundsOf(colors.primary.color)))
        // A style of the call's own changes the box, and nothing else of the checkbox.
        assertEquals(BIG_BOX_PX to BIG_BOX_PX, sizeOf(pixelsOf("big").boundsOf(colors.borderStrong)))
        // A shape with no corners to round, as a brand with square corners has: the edge reaches into the corner.
        val square = pixelsOf("square")
        val edge = assertNotNull(square.boundsOf(colors.borderStrong), "the square box")
        assertEquals(BOX to BOX, edge.width to edge.height)
        assertClose(colors.borderStrong, square[edge.left, edge.top], "the corner of a square box")
    }

    /**
     * A checkbox is a square with rounded corners. A round one would be taken for a radio button: an empty circle says
     * that only one of the boxes can be chosen.
     */
    @Test
    fun the_box_is_a_square_and_no_circle() = runComposeUiTest {
        setContent {
            TestTheme { OnASurface { PantrixCheckbox(checked = true, onCheckedChange = {}, tagKey = "box") } }
        }
        val colors = PantrixColors.Light
        val pixels = onNodeWithTag("Checkbox_box").captureToImage().toPixelMap()
        val box = assertNotNull(pixels.boundsOf(colors.primary.color), "the checked box")
        assertEquals(box.width, box.height, "the box's sides")
        // Two pixels in from the corner of its bounds a rounded square is filled, and a circle is not there yet.
        assertClose(colors.primary.color, pixels[box.left + 2, box.top + 2], "near the box's corner")
    }

    /**
     * The box belongs to the label's first line, as a bullet does. In the middle of the label and its supporting
     * text, or of a label that runs on to a second line, it would be the box of neither.
     */
    @Test
    fun the_label_is_set_in_the_label_type_and_its_help_in_a_footnote() = runComposeUiTest {
        var label = 0f
        var footnote = 0f
        setContent {
            TestTheme {
                label = PantrixTheme.typography.label.fontSize.value
                footnote = PantrixTheme.typography.footnote.fontSize.value
                PantrixCheckbox(
                    checked = false,
                    onCheckedChange = {},
                    label = "Terms",
                    supportingText = "Read them first",
                    tagKey = "terms"
                )
            }
        }
        val written = onNodeWithText("Terms", useUnmergedTree = true).textLayout().layoutInput.style
        val help = onNodeWithText("Read them first", useUnmergedTree = true).textLayout().layoutInput.style
        assertEquals(label to footnote, written.fontSize.value to help.fontSize.value)
        assertTrue(footnote < label, "the help is no smaller than the label it is under")
    }

    @Test
    fun the_box_stands_on_the_first_line_of_its_label() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                OnASurface {
                    PantrixCheckbox(checked = false, onCheckedChange = {}, label = "One line", tagKey = "one")
                    PantrixCheckbox(
                        checked = false,
                        onCheckedChange = {},
                        label = "Supported",
                        supportingText = "With a line of help under it",
                        tagKey = "supported"
                    )
                    PantrixCheckbox(
                        checked = false,
                        onCheckedChange = {},
                        label = "Two lines\nof label",
                        tagKey = "two"
                    )
                }
            }
        }
        val lineHeight = boundsOfText("One line").height
        val labels = listOf("one" to "One line", "supported" to "Supported", "two" to "Two lines\nof label")
        labels.forEach { (key, label) ->
            val row = onNodeWithTag("Checkbox_$key").fetchSemanticsNode().boundsInRoot
            val box = assertNotNull(pixelsOf(key).boundsOf(colors.borderStrong), "the box of $key")
            val boxMiddle = (box.top + box.bottom) / 2f
            val firstLineMiddle = boundsOfText(label).top - row.top + lineHeight / 2f
            assertEquals(firstLineMiddle, boxMiddle, ONE_PIXEL, "the middle of $key's box, against its first line's")
        }
    }

    @Test
    fun right_to_left_the_box_is_at_the_right_of_its_label() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    OnASurface {
                        PantrixCheckbox(checked = false, onCheckedChange = {}, label = "Subscribe", tagKey = "rtl")
                    }
                }
            }
        }
        val row = onNodeWithTag("Checkbox_rtl").fetchSemanticsNode().boundsInRoot
        val box = assertNotNull(pixelsOf("rtl").boundsOf(colors.borderStrong))
        val label = boundsOfText("Subscribe")
        assertTrue(box.left > label.right - row.left, "the box at $box, the label ending at ${label.right - row.left}")
    }

    @Test
    fun the_box_is_edged_when_it_is_not_checked_and_filled_with_a_tick_when_it_is() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                OnASurface {
                    BigCheckbox(state = ToggleableState.Off, key = "off")
                    BigCheckbox(state = ToggleableState.On, key = "on")
                }
            }
        }
        val off = pixelsOf("off")
        val edge = assertNotNull(off.boundsOf(colors.borderStrong), "the edge of a box that is not checked")
        assertClose(colors.surface, off[edge.center.x, edge.center.y], "inside a box that is not checked")
        assertNull(off.boundsOf(colors.primary.color), "the fill of a box that is not checked")
        val on = pixelsOf("on")
        val fill = assertNotNull(on.boundsOf(colors.primary.color), "the fill of a checked box")
        assertClose(colors.primary.color, on[fill.left + INSIDE, fill.top + INSIDE], "inside a checked box")
        // The tick, in the colour that reads on the fill: wider than it is tall, and well inside the box.
        // Looked for well inside the box: the fill's content colour is the surface's own in the light theme, and the
        // surface shows at the box's rounded corners.
        val tick = assertNotNull(on.boundsOf(colors.primary.onColor, within = fill.deflate(BIG_STROKE_PX)), "no tick")
        assertTrue(tick.width > tick.height && tick.height > BIG_STROKE_PX * 2, "the tick covers $tick")
        assertTrue(tick.left > fill.left && tick.right < fill.right, "the tick $tick, in the box $fill")
    }

    @Test
    fun the_dash_of_an_indeterminate_box_runs_across_its_middle() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                OnASurface { BigCheckbox(state = ToggleableState.Indeterminate, key = "some") }
            }
        }
        val pixels = pixelsOf("some")
        val fill = assertNotNull(pixels.boundsOf(colors.primary.color), "the fill of an indeterminate box")
        val inside = fill.deflate(BIG_STROKE_PX)
        val dash = assertNotNull(pixels.boundsOf(colors.primary.onColor, within = inside), "the dash")
        assertEquals(fill.center.y.toFloat(), (dash.top + dash.bottom) / 2f, ONE_PIXEL, "the dash's middle")
        assertTrue(dash.height <= BIG_STROKE_PX + 1 && dash.width >= BIG_BOX_PX / 2, "the dash covers $dash")
    }

    /** The dash takes the style's own width for its line where it gives one, and the edge's where it does not. */
    @Test
    fun the_tick_and_the_dash_take_their_own_width_where_the_style_gives_one() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                OnASurface {
                    listOf(null to "thin", BOLD_CHECK to "bold").forEach { (check, key) ->
                        PantrixTriStateCheckbox(
                            state = ToggleableState.Indeterminate,
                            onClick = {},
                            style = CheckboxStyle(
                                size = BIG_BOX,
                                strokeWidth = THIN_EDGE,
                                checkStrokeWidth = check ?: Dp.Unspecified
                            ),
                            tagKey = key
                        )
                    }
                }
            }
        }

        fun dashOf(key: String): IntRect {
            val pixels = pixelsOf(key)
            val fill = assertNotNull(pixels.boundsOf(colors.primary.color), "the fill of $key")
            return assertNotNull(pixels.boundsOf(colors.primary.onColor, within = fill.deflate(BIG_STROKE_PX)), key)
        }
        assertTrue(dashOf("thin").height <= THIN_EDGE_PX + 1, "a dash as thin as the edge: ${dashOf("thin")}")
        assertTrue(dashOf("bold").height >= BOLD_CHECK_PX - 1, "a dash of its own width: ${dashOf("bold")}")
    }

    /** The label and the help are set in the style's roles, the label at its weight. */
    @Test
    fun the_label_and_the_help_take_the_style_s_type() = runComposeUiTest {
        lateinit var footnote: TextStyle
        lateinit var caption: TextStyle
        setContent {
            TestTheme {
                footnote = PantrixTheme.typography.footnote
                caption = PantrixTheme.typography.caption
                PantrixCheckbox(
                    checked = true,
                    onCheckedChange = {},
                    label = "Create an SDK key now",
                    supportingText = "The key is shown once",
                    style = CheckboxStyle(
                        labelRole = TypeRole.Footnote,
                        labelWeight = FontWeight.Bold,
                        supportingRole = TypeRole.Caption
                    ),
                    tagKey = "key"
                )
            }
        }
        val label = onNodeWithText("Create an SDK key now", useUnmergedTree = true).textLayout().layoutInput.style
        val help = onNodeWithText("The key is shown once", useUnmergedTree = true).textLayout().layoutInput.style
        assertEquals(footnote.fontSize to FontWeight.Bold, label.fontSize to label.fontWeight)
        assertEquals(caption.fontSize, help.fontSize)
    }

    @Test
    fun an_error_colours_the_box_and_the_message() = runComposeUiTest { checkAnErrorsColours(dark = false) }

    /**
     * What is drawn on the fill of a box in error is the danger role's own content colour. In the dark theme that is
     * not the primary role's, and a tick in the wrong one is a colour the palette never put on that fill.
     */
    @Test
    fun in_the_dark_theme_the_tick_of_a_box_in_error_takes_the_fill_s_pair_too() = runComposeUiTest {
        checkAnErrorsColours(dark = true)
    }

    /** An error turns the edge, the fill and the message to the danger role, and leaves the label as it is. */
    private fun ComposeUiTest.checkAnErrorsColours(dark: Boolean) {
        val colors = if (dark) PantrixColors.Dark else PantrixColors.Light
        setContent {
            TestTheme(dark = dark) {
                OnASurface {
                    BigCheckbox(state = ToggleableState.Off, key = "off", error = true)
                    BigCheckbox(state = ToggleableState.On, key = "on", error = true)
                    PantrixCheckbox(
                        checked = false,
                        onCheckedChange = {},
                        label = "I accept the terms",
                        supportingText = "Accept the terms to go on",
                        error = true,
                        tagKey = "message"
                    )
                }
            }
        }
        assertNotNull(pixelsOf("off").boundsOf(colors.danger.color), "the edge of a box in error")
        val on = pixelsOf("on")
        val fill = assertNotNull(on.boundsOf(colors.danger.color), "the fill of a checked box in error")
        // Looked for well inside the box: in the light theme the fill's content colour is the surface's own, and the
        // surface shows at the box's rounded corners.
        val inside = fill.deflate(BIG_STROKE_PX)
        assertNotNull(on.boundsOf(colors.danger.onColor, within = inside), "the tick in the danger role's own colour")
        assertNull(on.boundsOf(colors.primary.color), "the primary role in a box in error")
        if (colors.primary.onColor != colors.danger.onColor) {
            assertNull(on.boundsOf(colors.primary.onColor, within = inside), "a tick in the primary role's colour")
        }
        assertEquals(colors.danger.color, colorOfText("Accept the terms to go on"), "the message")
        assertEquals(colors.textPrimary, colorOfText("I accept the terms"), "the label")
    }

    /**
     * A checkbox stands on a ground, which gives what it holds no colour: its press is drawn in the colour of what
     * marks a surface. [TOLD_APART] tells that colour from a text's.
     */
    @Test
    fun a_press_on_a_checkbox_is_drawn_in_the_colour_of_a_surface_s_marks() = runComposeUiTest {
        setContent {
            TestTheme(colors = TOLD_APART) {
                OnASurface { PantrixCheckbox(checked = false, onCheckedChange = {}, tagKey = "terms") }
            }
        }
        val pressed = TOLD_APART.onSurface.copy(alpha = PRESS_ALPHA).compositeOver(TOLD_APART.surface)
        assertNull(pixelsOf("terms").boundsOf(pressed), "a press on a checkbox at rest")
        onNodeWithTag("Checkbox_terms").performTouchInput { down(center) }
        waitForIdle()
        assertNotNull(pixelsOf("terms").boundsOf(pressed), "no press in the colour of a surface's marks")
        onNodeWithTag("Checkbox_terms").performTouchInput { up() }
    }

    @Test
    fun a_disabled_checkbox_is_drawn_and_written_in_the_disabled_colours() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            // In `TOLD_APART`: the light theme gives the disabled content, the disabled text and an edge under a
            // pointer one colour, and the disabled fill a divider's.
            TestTheme(colors = TOLD_APART) {
                colors = PantrixTheme.colors
                OnASurface {
                    BigCheckbox(state = ToggleableState.On, key = "on", enabled = false)
                    PantrixCheckbox(
                        checked = false,
                        onCheckedChange = {},
                        enabled = false,
                        label = "Subscribe",
                        supportingText = "Once a week",
                        tagKey = "labelled"
                    )
                }
            }
        }
        val on = pixelsOf("on")
        assertNotNull(on.boundsOf(colors.disabledContainer), "the fill of a disabled box")
        assertNotNull(on.boundsOf(colors.disabledContent), "the edge and the tick of a disabled box")
        assertNull(on.boundsOf(colors.primary.color), "the primary role in a disabled box")
        assertNull(on.boundsOf(colors.textDisabled), "the disabled text's colour in a disabled box")
        assertNull(on.boundsOf(colors.borderHover), "a pointed edge's colour in a disabled box")
        assertNull(on.boundsOf(colors.divider), "a divider's colour in a disabled box")
        // Beside the box, on whatever the checkbox is put on: the text of what cannot be used.
        assertEquals(colors.textDisabled, colorOfText("Subscribe"))
        assertEquals(colors.textDisabled, colorOfText("Once a week"))
    }

    @Test
    fun the_supporting_text_is_quieter_than_the_label_and_both_read_in_both_themes() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            // In `TOLD_APART`, which tells the secondary text from the neutral role.
            TestTheme(colors = TOLD_APART) {
                colors = PantrixTheme.colors
                PantrixCheckbox(
                    checked = false,
                    onCheckedChange = {},
                    label = "Subscribe",
                    supportingText = "Once a week",
                    tagKey = "subscribe"
                )
            }
        }
        assertEquals(colors.textPrimary, colorOfText("Subscribe"))
        assertEquals(colors.textSecondary, colorOfText("Once a week"))
        mapOf("light" to PantrixColors.Light, "dark" to PantrixColors.Dark).forEach { (theme, palette) ->
            listOf("the page" to palette.background, "a surface" to palette.surface).forEach { (name, fill) ->
                assertReads(palette.textSecondary, fill, TEXT_CONTRAST, "$theme: the supporting text on $name")
                assertReads(palette.danger.color, fill, TEXT_CONTRAST, "$theme: an error's message on $name")
                // The edge marks where the control is, so it has to be seen: 3 to 1 (WCAG 1.4.11).
                assertReads(palette.borderStrong, fill, EDGE_CONTRAST, "$theme: the box's edge on $name")
                assertReads(palette.primary.color, fill, EDGE_CONTRAST, "$theme: a checked box on $name")
            }
        }
    }

    /**
     * The tick draws itself out when the box is unchecked, and that has to be seen: the fill fades with it. A fill
     * dropped at once leaves the tick drawing itself out in the fill's content colour on nothing, white on white.
     */
    @Test
    fun unchecking_fades_the_fill_with_the_tick_and_does_not_drop_it_at_once() = runComposeUiTest {
        mainClock.autoAdvance = false
        var checked by mutableStateOf(true)
        lateinit var colors: PantrixColors
        setContent {
            TestTheme(motion = PantrixMotion()) {
                colors = PantrixTheme.colors
                OnASurface { PantrixCheckbox(checked = checked, onCheckedChange = {}, tagKey = "fading") }
            }
        }
        settle()
        val box = assertNotNull(pixelsOf("fading").boundsOf(colors.primary.color), "the checked box")
        // Unchecked from outside and not by a press, whose own highlight would lie over the box while it fades.
        checked = false
        // A frame to take the new state up, one for the fade to start in, and half of the fade.
        advanceTimeByFrame()
        advanceTimeByFrame()
        advanceTimeBy(FADE_MILLIS / 2)
        val midway = pixelsOf("fading")[box.left + INSIDE, box.top + INSIDE]
        assertFalse(midway.isCloseTo(colors.surface), "half way through, the fill is gone already")
        assertFalse(midway.isCloseTo(colors.primary.color), "half way through, the fill has not begun to fade")
        advanceTimeBy(FADE_MILLIS * 2)
        val after = pixelsOf("fading")
        assertClose(colors.surface, after[box.left + INSIDE, box.top + INSIDE], "inside the unchecked box")
        assertNull(after.boundsOf(colors.primary.color), "what is left of the fill")
    }

    @Test
    fun under_reduced_motion_the_box_is_checked_and_unchecked_at_once() = runComposeUiTest {
        mainClock.autoAdvance = false
        var checked by mutableStateOf(false)
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                OnASurface { PantrixCheckbox(checked = checked, onCheckedChange = {}, tagKey = "still") }
            }
        }
        settle()
        checked = true
        settle()
        val on = pixelsOf("still")
        val box = assertNotNull(on.boundsOf(colors.primary.color), "the checked box")
        assertClose(colors.primary.color, on[box.left + INSIDE, box.top + INSIDE], "inside the checked box")
        assertNotNull(on.boundsOf(colors.primary.onColor, within = box.deflate(EDGE_PX)), "the tick")
        checked = false
        settle()
        assertNull(pixelsOf("still").boundsOf(colors.primary.color), "what is left of the fill")
    }

    @Test
    fun a_form_s_checkbox_takes_its_value_and_its_name_from_the_field() = runComposeUiTest {
        lateinit var terms: FormField<Boolean>
        setContent {
            TestTheme {
                TestScope("Signup") {
                    val form = rememberFormState()
                    terms = form.field("terms", initial = true)
                    PantrixCheckbox(field = terms, label = "I accept the terms")
                }
            }
        }
        // The field's id is the checkbox's key: a form's field needs no tag of its own.
        onNodeWithTag("Signup.Checkbox_terms").assertIsOn().assertTextEquals("I accept the terms").performClick()
        onNodeWithTag("Signup.Checkbox_terms").assertIsOff()
        assertEquals(false to true, terms.value to terms.touched)
    }

    /**
     * A rule's message takes the place of the supporting text rather than standing beside it, and only once the user
     * has touched the box: "accept the terms" on a form nobody has touched yet is a telling-off for nothing.
     */
    @Test
    fun a_rule_s_message_replaces_the_supporting_text_once_the_box_has_been_touched() = runComposeUiTest {
        setContent { TestTheme { TermsForm() } }
        onNodeWithTag("Checkbox_terms")
            .assertTextEquals("I accept the terms", "You can read them first")
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Error))
            .performClick()
        onNodeWithTag("Checkbox_terms").assertIsOn().assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Error))
        onNodeWithTag("Checkbox_terms").performClick()
        onNodeWithTag("Checkbox_terms")
            .assertIsOff()
            .assertTextEquals("I accept the terms", "Accept the terms to go on")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, "Invalid input"))
    }

    @Test
    fun a_form_that_is_sent_shows_the_message_and_sends_the_focus_to_the_box() = runComposeUiTest {
        lateinit var form: FormState
        setKeyboardContent { TestTheme { TermsForm(onForm = { form = it }) } }
        runOnIdle { assertFalse(form.validateAll(), "a form with its terms not accepted is valid") }
        onNodeWithTag("Checkbox_terms").assertTextEquals("I accept the terms", "Accept the terms to go on")
        runOnIdle { assertTrue(form.focusFirstError(), "the form found no field in error to focus") }
        onNodeWithTag("Checkbox_terms").assertIsFocused()
    }

    /** Lets what was just set take place: a few frames, which is less than any fade lasts. */
    private fun ComposeUiTest.settle() = repeat(SETTLE_FRAMES) { advanceTimeByFrame() }

    /** The checkbox [key] as it is drawn: its row, with what is behind it. */
    private fun ComposeUiTest.pixelsOf(key: String): PixelMap =
        onNodeWithTag("Checkbox_$key").captureToImage().toPixelMap()

    /** Where the text [text] is, in the root. */
    private fun ComposeUiTest.boundsOfText(text: String): Rect =
        onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    /** The colour the text [text] is drawn in. */
    private fun ComposeUiTest.colorOfText(text: String): Color =
        onNodeWithText(text, useUnmergedTree = true).textLayout().layoutInput.style.color

    private fun sizeOf(bounds: IntRect?): Pair<Int, Int>? = bounds?.let { it.width to it.height }

    /** [foreground] stands out from [fill] by [ratio] to 1 at the least, as WCAG measures it. */
    private fun assertReads(
        foreground: Color,
        fill: Color,
        ratio: Float,
        what: String
    ) {
        val contrast = contrastRatio(foreground, fill)
        assertTrue(contrast >= ratio, "$what is $contrast to 1")
    }
}

/** A checkbox that keeps its own value, in the row `Checkbox_subscribe`. */
@Composable
private fun Subscribe(
    initial: Boolean = false,
    label: String? = "Subscribe"
) {
    var checked by remember { mutableStateOf(initial) }
    PantrixCheckbox(checked = checked, onCheckedChange = { checked = it }, label = label, tagKey = "subscribe")
}

/** A box large and thick enough for its tick and its dash to cover whole pixels, in the row `Checkbox_[key]`. */
@Composable
private fun BigCheckbox(
    state: ToggleableState,
    key: String,
    enabled: Boolean = true,
    error: Boolean = false
) {
    PantrixTriStateCheckbox(
        state = state,
        onClick = {},
        enabled = enabled,
        error = error,
        style = CheckboxStyle(size = BIG_BOX, strokeWidth = BIG_STROKE),
        tagKey = key
    )
}

/** A form whose one field is a consent that has to be given, bound to the checkbox `Checkbox_terms`. */
@Composable
private fun TermsForm(onForm: (FormState) -> Unit = {}) {
    val form = rememberFormState()
    onForm(form)
    PantrixCheckbox(
        field = form.field("terms", initial = false, Rules.mustBeTrue("Accept the terms to go on")),
        label = "I accept the terms",
        supportingText = "You can read them first"
    )
}

/** A column on the surface colour, so that what is behind a checkbox is known. */
@Composable
private fun OnASurface(content: @Composable () -> Unit) {
    Column(Modifier.background(PantrixTheme.colors.surface)) { content() }
}

/** How much of its colour a press lays over what is pressed. */
private const val PRESS_ALPHA = 0.1f

/** The preset: Material 3's checkbox, and its touch target. */
private const val BOX = 18
private val TOUCH_TARGET = 48.dp

private val BIG_BOX = 36.dp
private val BIG_STROKE = 4.dp
private const val BIG_BOX_PX = 36
private const val BIG_STROKE_PX = 4

/** An edge thin enough to be told from a bold tick's line, and still whole pixels: 2 against 6. */
private val THIN_EDGE = 2.dp
private const val THIN_EDGE_PX = 2
private val BOLD_CHECK = 6.dp
private const val BOLD_CHECK_PX = 6

/** Far enough inside a box to be clear of its edge, and clear of its tick. */
private const val INSIDE = 6

/** The edge of the Android box and its rounded corners, in pixels: what a search for the tick keeps clear of. */
private const val EDGE_PX = 3

/** How far the focus ring's outer side is from the box: a 2dp gap and the 2dp ring. */
private const val RING_REACH_PX = 4

/** Just outside the visible checkbox, and inside its touch target. */
private val OUTSIDE = 6.dp

/** The theme's fast duration, which the fill and the tick take. */
private const val FADE_MILLIS = 100L
private const val SETTLE_FRAMES = 3
private const val ONE_PIXEL = 1f

private const val TEXT_CONTRAST = 4.5f
private const val EDGE_CONTRAST = 3f
