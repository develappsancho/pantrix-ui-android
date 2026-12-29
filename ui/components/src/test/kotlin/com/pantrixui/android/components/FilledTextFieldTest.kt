package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertLeftPositionInRootIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextInputSelection
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.sp
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.inputs.filledtextfield.FilledTextFieldStyle
import com.pantrixui.android.components.inputs.filledtextfield.PantrixFilledTextField
import com.pantrixui.android.foundation.a11y.PantrixModalLayer
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.foundation.token.iconsize.toDp
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.advanceTimeByFrame
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * A filled text field keeps its label inside its box: the label rests where the text will be, and moves to a line of
 * its own above the text when the field takes the focus or holds a text. The box is filled and has no outline at
 * rest, is outlined on the surface's colour with the focus and in error, and has no fill where it cannot be typed
 * into. A box of several lines shows how far its text is scrolled. It is the same text field underneath as the other
 * one: it types, clears, counts and keeps its limit the same way.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Suppress("LargeClass") // Every behaviour of the filled field, its label inside the box and its outline.
class FilledTextFieldTest {
    @Test
    fun the_label_rests_in_the_text_s_place_and_moves_to_its_own_line_with_the_focus() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixFilledTextField(
                        state = rememberTextFieldState(),
                        label = "Name",
                        placeholder = "As it is on your card",
                        tagKey = "name"
                    )
                    PantrixFilledTextField(state = rememberTextFieldState(), tagKey = "other")
                }
            }
        }
        // At rest: in the text's size, in the middle of the box, where the box's padding ends.
        assertEquals(BODY_SIZE, sizeOf("Name"))
        val rest = boundsOf("Name")
        assertNear(ANDROID.height / 2, rest.middle, "the middle of the label at rest")
        assertNear(ANDROID.horizontalPadding, rest.left, "the start of the label at rest")
        field("name").performClick()
        // With the focus: in the footnote's size, on a line of its own above the text's.
        assertEquals(FOOTNOTE_SIZE, sizeOf("Name"))
        val up = boundsOf("Name")
        assertNear(ANDROID.verticalPadding + LABEL_LINE / 2, up.middle, "the middle of the label above the text")
        assertNear(ANDROID.horizontalPadding, up.left, "the start of the label above the text")
        val text = boundsOf("As it is on your card")
        assertNear(ANDROID.verticalPadding + LABEL_LINE + TEXT_LINE / 2, text.middle, "the middle of the text's line")
        assertTrue(up.bottom <= text.top + SLACK, "the label, down to ${up.bottom}, is over the text at ${text.top}")
        // Without the focus and still empty: back in the text's place.
        field("other").performClick()
        assertEquals(BODY_SIZE, sizeOf("Name"))
        assertNear(ANDROID.height / 2, boundsOf("Name").middle, "the middle of the label back at rest")
    }

    @Test
    fun a_field_that_holds_a_text_keeps_its_label_up_without_the_focus() = runComposeUiTest {
        val state = TextFieldState("Ada Lovelace")
        setContent { TestTheme { PantrixFilledTextField(state = state, label = "Name", tagKey = "name") } }
        assertEquals(FOOTNOTE_SIZE, sizeOf("Name"))
        assertNear(ANDROID.verticalPadding + LABEL_LINE / 2, boundsOf("Name").middle, "the middle of the label")
        // One field for a screen reader, named by its label, wherever the label is.
        field("name").assert(hasText("Name")).assert(hasText("Ada Lovelace"))
        // The typed text is a weight heavier than its label, so that the eye takes it first.
        assertEquals(FontWeight.Medium, field("name").textLayout().layoutInput.style.fontWeight)
    }

    /** The label moves, and does not jump: a jump reads as one label going and another coming. */
    @Test
    fun the_label_moves_over_the_theme_s_fast_duration() = runComposeUiTest {
        mainClock.autoAdvance = false
        setContent {
            TestTheme(motion = PantrixMotion()) {
                PantrixFilledTextField(state = rememberTextFieldState(), label = "Name", tagKey = "name")
            }
        }
        advanceTimeByFrame()
        field("name").requestFocus()
        val sizes = List(FRAMES) {
            advanceTimeByFrame()
            sizeOf("Name").value
        }
        assertEquals(FOOTNOTE_SIZE.value, sizes.last(), "the label did not get there: $sizes")
        assertTrue(sizes.any { it > FOOTNOTE_SIZE.value && it < BODY_SIZE.value }, "the label jumped: $sizes")
        assertEquals(sizes.sortedDescending(), sizes, "the label went back and forth")
    }

    /** The placeholder stands where the text goes, so it shows only while the label is out of that place. */
    @Test
    fun the_placeholder_shows_only_while_the_label_is_up_and_the_field_is_empty() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixFilledTextField(
                    state = rememberTextFieldState(),
                    label = "IBAN",
                    placeholder = "TR00 0000 0000",
                    tagKey = "iban"
                )
            }
        }
        field("iban").assert(hasText("IBAN")).assert(!hasText("TR00 0000 0000"))
        field("iban").performClick()
        field("iban").assert(hasText("IBAN")).assert(hasText("TR00 0000 0000"))
        field("iban").performTextInput("TR12")
        field("iban").assert(hasText("IBAN")).assert(!hasText("TR00 0000 0000"))
    }

    /** With no label there is nothing to move: the text is in the middle of the box, and so is the placeholder. */
    @Test
    fun a_field_with_no_label_has_its_text_in_the_middle_and_its_placeholder_whenever_it_is_empty() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixFilledTextField(
                    state = rememberTextFieldState(),
                    placeholder = "Search orders",
                    contentDescription = "Search orders",
                    tagKey = "search"
                )
            }
        }
        field("search").assertHeightIsEqualTo(ANDROID.height)
        // Named once: the placeholder says what the description does, and is left to the eye.
        field("search").assertContentDescriptionEquals("Search orders").assert(!hasText("Search orders"))
        field("search").performTextInput("ada")
        field("search").assert(hasText("ada"))
    }

    /**
     * At rest the box is filled to its edge, with no outline. With the focus it is outlined in the primary role's
     * colour on the surface's, however the focus came.
     */
    @Test
    fun the_box_is_filled_at_rest_and_outlined_on_the_surface_with_the_focus() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                OnAPage(onColors = { colors = it }) {
                    PantrixFilledTextField(state = rememberTextFieldState(), label = "Name", tagKey = "pressed")
                    PantrixFilledTextField(state = rememberTextFieldState("Ada"), label = "Name", tagKey = "tabbed")
                }
            }
        }
        val fill = colors.neutral.container
        pixelsOf("pressed").assertEdge(fill, fill, "an empty field at rest")
        pixelsOf("tabbed").assertEdge(fill, fill, "a field with a text at rest")
        field("pressed").performClick()
        pixelsOf("pressed").assertEdge(colors.primary.color, colors.surface, "a field that was pressed")
        field("pressed").performKeyInput { pressKey(Key.Tab) }
        field("tabbed").assertIsFocused()
        pixelsOf("tabbed").assertEdge(colors.primary.color, colors.surface, "a field Tab came to")
    }

    /**
     * Under a modal the field with the focus is drawn at rest, as every field is there: filled to its edge with no
     * outline, and an empty one with its label back in the text's place. The focus stays, and its look comes back
     * when the modal has gone.
     */
    @Test
    fun under_a_modal_the_field_with_the_focus_is_drawn_at_rest() = runComposeUiTest {
        lateinit var colors: PantrixColors
        var modal by mutableStateOf(false)
        setContent {
            TestTheme {
                OnAPage(onColors = { colors = it }) {
                    PantrixFilledTextField(state = rememberTextFieldState(), label = "Name", tagKey = "name")
                    if (modal) PantrixModalLayer {}
                }
            }
        }
        val fill = colors.neutral.container
        field("name").requestFocus()
        waitForIdle()
        pixelsOf("name").assertEdge(colors.primary.color, colors.surface, "the field with the focus")
        assertEquals(FOOTNOTE_SIZE, sizeOf("Name"))

        modal = true
        waitForIdle()
        field("name").assertIsFocused()
        pixelsOf("name").assertEdge(fill, fill, "the field under a modal")
        assertEquals(BODY_SIZE, sizeOf("Name"))

        modal = false
        waitForIdle()
        pixelsOf("name").assertEdge(colors.primary.color, colors.surface, "the field once the modal has gone")
        assertEquals(FOOTNOTE_SIZE, sizeOf("Name"))
    }

    /**
     * A style that keeps the label raised has it on its own line over an empty field too, in the footnote's size, with
     * the placeholder in the text's place under it. The focus moves neither.
     */
    @Test
    fun a_label_that_is_kept_raised_stands_over_an_empty_field() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixFilledTextField(
                    state = rememberTextFieldState(),
                    label = "Name",
                    placeholder = "As on your card",
                    style = FilledTextFieldStyle(keepsLabelRaised = true),
                    tagKey = "name"
                )
            }
        }

        fun places() = boundsOf("Name") to boundsOf("As on your card")
        assertEquals(FOOTNOTE_SIZE, sizeOf("Name"))
        val (label, text) = places()
        assertNear(ANDROID.verticalPadding + LABEL_LINE / 2, label.middle, "the middle of the label")
        assertNear(ANDROID.verticalPadding + LABEL_LINE + TEXT_LINE / 2, text.middle, "the middle of the text's line")
        field("name").assert(hasText("Name")).assert(hasText("As on your card"))
        field("name").performClick()
        assertEquals(label to text, places())
    }

    /** The typed text and the placeholder are each in the weight the style gives them, and the label in neither. */
    @Test
    fun the_text_and_the_placeholder_take_the_weights_of_the_style() = runComposeUiTest {
        val state = TextFieldState("Ada Lovelace")
        setContent {
            TestTheme {
                PantrixFilledTextField(
                    state = state,
                    label = "Name",
                    placeholder = "As on your card",
                    style = FilledTextFieldStyle(
                        textWeight = FontWeight.Bold,
                        placeholderWeight = FontWeight.Light,
                        keepsLabelRaised = true
                    ),
                    tagKey = "name"
                )
            }
        }
        assertEquals(FontWeight.Bold, field("name").textLayout().layoutInput.style.fontWeight)
        assertTrue(weightOf("Name") !in listOf(FontWeight.Bold, FontWeight.Light), "the label's is its role's")
        state.clearText()
        waitForIdle()
        assertEquals(FontWeight.Light, weightOf("As on your card"))
    }

    /**
     * In error the outline is the danger role's, with the focus and without it, and so is the message under the box.
     * The label stays as it was: the outline and the message say that something is wrong.
     */
    @Test
    fun in_error_the_box_is_outlined_in_the_danger_role_and_its_message_is_announced() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                OnAPage(onColors = { colors = it }) {
                    PantrixFilledTextField(
                        state = rememberTextFieldState("ada@"),
                        label = "Email",
                        supportingText = "Enter a valid email",
                        error = true,
                        tagKey = "email"
                    )
                    PantrixFilledTextField(
                        state = rememberTextFieldState(),
                        label = "Empty",
                        error = true,
                        tagKey = "empty"
                    )
                }
            }
        }
        val danger = colors.danger.color
        pixelsOf("email").assertEdge(danger, colors.surface, "a field in error")
        pixelsOf("empty").assertEdge(danger, colors.surface, "an empty field in error")
        field("email").performClick()
        pixelsOf("email").assertEdge(danger, colors.surface, "a field in error with the focus")
        assertEquals(colors.textSecondary, colorOf("Email"))
        assertEquals(danger, colorOf("Enter a valid email"))
        field("email").assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, "Enter a valid email"))
        // An error with no message still says that something is wrong.
        field("empty").assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, "Invalid input"))
    }

    /** A field that cannot be typed into has no box to type into: only its label and its text, in grey. */
    @Test
    fun a_disabled_field_has_no_fill_and_no_outline_and_takes_no_focus() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                OnAPage(onColors = { colors = it }) {
                    PantrixFilledTextField(state = rememberTextFieldState(), tagKey = "other")
                    PantrixFilledTextField(
                        state = rememberTextFieldState("kept"),
                        enabled = false,
                        label = "Name",
                        supportingText = "Set by your organisation",
                        showClearButton = true,
                        tagKey = "disabled"
                    )
                    PantrixFilledTextField(
                        state = rememberTextFieldState("kept"),
                        readOnly = true,
                        label = "Order",
                        showClearButton = true,
                        tagKey = "read_only"
                    )
                }
            }
        }
        pixelsOf("disabled").assertEdge(PAGE, PAGE, "a disabled field")
        // A disabled filled field has no fill: its label, its help and what was typed in it are disabled text.
        assertEquals(colors.textDisabled, colorOf("Name"))
        assertEquals(colors.textDisabled, colorOf("Set by your organisation"))
        assertEquals(colors.textDisabled, field("disabled").textLayout().layoutInput.style.color)
        field("disabled").assertIsNotEnabled()
        clear("disabled").assertDoesNotExist()
        field("other").performClick()
        field("disabled").performClick()
        field("other").assertIsFocused()
        // Read-only text can still be selected and copied, which takes the focus. It offers nothing to clear.
        clear("read_only").assertDoesNotExist()
        field("read_only").performClick()
        field("read_only").assertIsFocused()
        pixelsOf("read_only").assertEdge(colors.primary.color, colors.surface, "a read-only field with the focus")
    }

    /** A pointer over the box outlines it: at rest it has no edge of its own to darken. */
    @Test
    fun a_pointer_over_the_box_outlines_it() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                OnAPage(onColors = { colors = it }) {
                    PantrixFilledTextField(state = rememberTextFieldState(), label = "Name", tagKey = "name")
                }
            }
        }
        val fill = colors.neutral.container
        pixelsOf("name").assertEdge(fill, fill, "a field at rest")
        field("name").performMouseInput { enter(center) }
        waitForIdle()
        pixelsOf("name").assertEdge(colors.borderHover, fill, "a field under a pointer")
        field("name").performMouseInput { exit() }
        waitForIdle()
        pixelsOf("name").assertEdge(fill, fill, "a field the pointer left")
    }

    /**
     * The box is exactly as tall and as wide as its style says: the padding above and below leaves the label's line
     * and the text's of the height, whatever the font makes of a line.
     */
    @Test
    fun a_field_of_one_line_is_as_tall_and_as_wide_as_its_style_says() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixFilledTextField(state = rememberTextFieldState("Ada"), label = "Name", tagKey = "ada")
            }
        }
        val style = FilledTextFieldStyle.preset
        field("ada").assertHeightIsEqualTo(style.height).assertWidthIsEqualTo(style.minWidth)
    }

    /** A density scales the box, and the box that is drawn is the one the style says. */
    @Test
    fun the_box_is_as_tall_as_its_style_says_at_every_density() = runComposeUiTest {
        val heights = mutableMapOf<String, Int>()
        var fill = Color.Unspecified
        setContent {
            Row(Modifier.background(PAGE)) {
                PantrixDensity.entries.forEach { density ->
                    TestTheme(density = density) {
                        val key = density.name.lowercase()
                        val height = PantrixTheme.style(FilledTextFieldStyle).height
                        heights[key] = with(LocalDensity.current) { height.roundToPx() }
                        fill = PantrixTheme.colors.neutral.container
                        PantrixFilledTextField(
                            state = rememberTextFieldState("Ada"),
                            modifier = Modifier.width(NARROW),
                            label = "Name",
                            tagKey = key
                        )
                    }
                }
            }
        }
        assertEquals(PantrixDensity.entries.size, heights.size)
        // Every box at once: a line taller than what the padding leaves it shows on one platform at one density.
        assertEquals(heights, heights.mapValues { (key, _) -> assertNotNull(pixelsOf(key).boundsOf(fill)).height })
    }

    /**
     * The height is a minimum: text set twice as large makes the box taller, with the style's room still around it.
     * Android scales a large size less than a small one, so each line is as tall as the scale makes its own size.
     */
    @Test
    fun a_large_font_scale_makes_the_box_taller_and_keeps_the_room_around_its_lines() = runComposeUiTest {
        val doubled = Density(density = 1f, fontScale = 2f)
        setContent {
            CompositionLocalProvider(LocalDensity provides doubled) {
                TestTheme {
                    PantrixFilledTextField(state = rememberTextFieldState("Ada"), label = "Name", tagKey = "name")
                }
            }
        }
        val lines = with(doubled) { LABEL_LINE.value.sp.toDp() + TEXT_LINE.value.sp.toDp() }
        assertTrue(lines > LABEL_LINE + TEXT_LINE, "the two lines are taller at twice the scale: $lines")
        field("name").assertHeightIsEqualTo(ANDROID.verticalPadding * 2 + lines)
    }

    @Test
    fun a_call_s_own_style_changes_only_what_it_sets() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixFilledTextField(
                    state = rememberTextFieldState(),
                    label = "Name",
                    style = FilledTextFieldStyle(height = 72.dp, minWidth = 200.dp),
                    tagKey = "tall"
                )
            }
        }
        field("tall").assertHeightIsEqualTo(72.dp).assertWidthIsEqualTo(200.dp)
        // The label still rests in the middle of the box, and still starts where the style's padding ends.
        assertNear(36.dp, boundsOf("Name").middle, "the middle of the label")
        assertNear(ANDROID.horizontalPadding, boundsOf("Name").left, "the start of the label")
    }

    /** The box says how wide the field is, and a message longer than the box wraps under it. */
    @Test
    fun a_field_fills_the_width_it_is_given_and_a_long_message_wraps_inside_the_box() = runComposeUiTest {
        setContent {
            TestTheme {
                Column(Modifier.width(WIDE)) {
                    PantrixFilledTextField(
                        state = rememberTextFieldState(),
                        modifier = Modifier.fillMaxWidth(),
                        label = "Name",
                        tagKey = "wide"
                    )
                    PantrixFilledTextField(
                        state = rememberTextFieldState(),
                        label = "Email",
                        supportingText = LONG_MESSAGE,
                        error = true,
                        tagKey = "narrow"
                    )
                }
            }
        }
        field("wide").assertWidthIsEqualTo(WIDE)
        field("narrow").assertWidthIsEqualTo(ANDROID.minWidth)
        assertTrue(onNodeWithText(LONG_MESSAGE, useUnmergedTree = true).textLayout().lineCount > 1, "the message wraps")
    }

    /**
     * In a row that scrolls sideways a field is offered any width, and takes its style's least: a field that grew to
     * what it was offered would have no end.
     */
    @Test
    fun a_field_that_is_offered_any_width_takes_its_style_s_least() = runComposeUiTest {
        setContent {
            TestTheme {
                Row(Modifier.horizontalScroll(rememberScrollState())) {
                    PantrixFilledTextField(state = rememberTextFieldState(), label = "Name", tagKey = "empty")
                    PantrixFilledTextField(
                        state = rememberTextFieldState(),
                        label = "Search",
                        leadingIcon = { SlotIcon("lead") },
                        tagKey = "search"
                    )
                }
            }
        }
        field("empty").assertWidthIsEqualTo(ANDROID.minWidth)
        field("search").assertWidthIsEqualTo(ANDROID.minWidth)
    }

    /**
     * An icon sits in a slot flush with the box's edge, its own padding from that edge, and the label and the text
     * beside a slot start what is left of the box's padding past the slot.
     */
    @Test
    fun an_icon_stands_in_a_slot_at_the_box_s_edge_and_the_label_starts_beside_it() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixFilledTextField(
                    state = rememberTextFieldState(),
                    label = "Name",
                    leadingIcon = { SlotIcon("lead") },
                    trailingIcon = { SlotIcon("trail") },
                    tagKey = "name"
                )
            }
        }
        val slot = ANDROID.iconSize.onOwnScale + ANDROID.iconPadding * 2
        onNodeWithTag("Icon_lead", useUnmergedTree = true).assertLeftPositionInRootIsEqualTo(ANDROID.iconPadding)
        onNodeWithTag("Icon_trail", useUnmergedTree = true)
            .assertLeftPositionInRootIsEqualTo(ANDROID.minWidth - ANDROID.iconPadding - ANDROID.iconSize.onOwnScale)
        assertNear(slot + ANDROID.horizontalPadding - ANDROID.iconPadding, boundsOf("Name").left, "the label's start")
        // A slot takes none of the box's height.
        field("name").assertHeightIsEqualTo(ANDROID.height)
    }

    @Test
    fun the_label_is_at_the_right_of_a_box_that_is_read_from_the_right() = runComposeUiTest {
        setContent {
            TestTheme(locale = PantrixLocale.Arabic) {
                PantrixFilledTextField(
                    state = rememberTextFieldState(),
                    label = "الاسم",
                    leadingIcon = { SlotIcon("lead") },
                    tagKey = "name"
                )
            }
        }
        val slot = ANDROID.iconSize.onOwnScale + ANDROID.iconPadding * 2
        onNodeWithTag("Icon_lead", useUnmergedTree = true)
            .assertLeftPositionInRootIsEqualTo(ANDROID.minWidth - ANDROID.iconPadding - ANDROID.iconSize.onOwnScale)
        val label = boundsOf("الاسم")
        val start = ANDROID.minWidth - slot - (ANDROID.horizontalPadding - ANDROID.iconPadding)
        assertNear(start, label.right, "the label's start, at the right")
    }

    /**
     * The label has the width the box's paddings leave, whatever the text under it: in an empty field the text is
     * no wider than a few letters, and a label that went by that width would be cut in a box with room for it.
     */
    @Test
    fun a_label_is_as_wide_as_the_box_lets_it_be_and_not_as_its_text_is() = runComposeUiTest {
        setContent {
            TestTheme {
                Column(Modifier.width(WIDE)) {
                    PantrixFilledTextField(
                        state = rememberTextFieldState(),
                        modifier = Modifier.fillMaxWidth(),
                        label = LONG_LABEL,
                        tagKey = "empty"
                    )
                    PantrixFilledTextField(
                        state = rememberTextFieldState("Ada"),
                        modifier = Modifier.fillMaxWidth(),
                        label = "$LONG_LABEL.",
                        tagKey = "named"
                    )
                }
            }
        }
        val room = WIDE - ANDROID.horizontalPadding * 2
        listOf(LONG_LABEL to "at rest", "$LONG_LABEL." to "above a text").forEach { (label, where) ->
            assertWhole(label, "the label $where")
            val bounds = boundsOf(label)
            assertTrue(bounds.right - bounds.left <= room, "the label $where is at $bounds, in a room of $room")
        }
        field("empty").performClick()
        waitForIdle()
        assertEquals(FOOTNOTE_SIZE, sizeOf(LONG_LABEL), "the size of the label on its own line")
        assertWhole(LONG_LABEL, "the label on its own line")
    }

    /**
     * A box of several lines is as tall as its lines, starts them at its top, and rests its label where a box of one
     * line would: a box taller than its text is read from its first line.
     */
    @Test
    fun a_box_of_several_lines_is_as_tall_as_its_lines_and_rests_its_label_at_its_top() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixFilledTextField(
                    state = rememberTextFieldState(),
                    label = "Note",
                    placeholder = "For the courier",
                    lineLimits = THREE_LINES,
                    tagKey = "note"
                )
            }
        }
        field("note").assertHeightIsAtLeast(ANDROID.verticalPadding * 2 + LABEL_LINE + TEXT_LINE * 2 + LEAST_LINE)
        assertNear(ANDROID.height / 2, boundsOf("Note").middle, "the middle of the label at rest")
        field("note").performClick()
        assertNear(ANDROID.verticalPadding + LABEL_LINE / 2, boundsOf("Note").middle, "the middle of the label")
        assertNear(ANDROID.verticalPadding + LABEL_LINE, boundsOf("For the courier").top, "the top of the text")
    }

    /**
     * A text that runs past the box's lines shows a bar at the box's end, in the room beside the text. A text that
     * fits shows none, and neither does a field of one line.
     */
    @Test
    fun a_text_that_runs_past_its_box_shows_how_far_it_is_scrolled() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                OnAPage(onColors = { colors = it }) {
                    // As wide as the style's least: left to itself, a box grows with a long text before it wraps it.
                    val width = Modifier.width(ANDROID.minWidth)
                    PantrixFilledTextField(
                        state = rememberTextFieldState(LONG_NOTE),
                        modifier = width,
                        label = "Note",
                        lineLimits = THREE_LINES,
                        tagKey = "long"
                    )
                    PantrixFilledTextField(
                        state = rememberTextFieldState("Ring twice"),
                        modifier = width,
                        label = "Note",
                        lineLimits = THREE_LINES,
                        tagKey = "short"
                    )
                    PantrixFilledTextField(
                        state = rememberTextFieldState(LONG_NOTE),
                        modifier = width,
                        label = "Note",
                        tagKey = "line"
                    )
                }
            }
        }
        val fill = colors.neutral.container
        // The bar is a mark on the box's fill, in the colour of a control's mark: a box's soft edge would not show.
        val bar = colors.borderStrong
        assertClose(bar, pixelsOf("long").besideTheText(), "beside a text that runs past its box")
        assertClose(fill, pixelsOf("short").besideTheText(), "beside a text that fits")
        assertClose(fill, pixelsOf("line").besideTheText(), "beside a text of one line")
        // The bar goes with the text: at the top while the text is at its start, at the bottom with the caret at its
        // end.
        field("long").performTextInputSelection(TextRange(LONG_NOTE.length))
        waitForIdle()
        val scrolled = pixelsOf("long")
        assertTrue(!scrolled.besideTheText().isCloseTo(bar), "the bar stayed at the top of a scrolled text")
        assertClose(bar, scrolled.besideTheEndOfTheText(), "beside the end of a text scrolled to its end")
    }

    /**
     * A field that cannot be used keeps its bar, in the colour of what is disabled. [TOLD_APART] tells that colour
     * from the disabled text's and from an edge's under a pointer, which the light theme gives the same.
     */
    @Test
    fun the_bar_of_a_field_that_cannot_be_used_is_the_disabled_content_colour() = runComposeUiTest {
        setContent {
            TestTheme(colors = TOLD_APART) {
                OnAPage {
                    PantrixFilledTextField(
                        state = rememberTextFieldState(LONG_NOTE),
                        modifier = Modifier.width(ANDROID.minWidth),
                        label = "Note",
                        enabled = false,
                        lineLimits = THREE_LINES,
                        tagKey = "off"
                    )
                }
            }
        }
        assertClose(TOLD_APART.disabledContent, pixelsOf("off").besideTheText(), "beside a disabled field's text")
    }

    @Test
    fun typing_goes_into_the_state_and_the_clear_button_empties_it_and_keeps_the_caret() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        val state = TextFieldState()
        setContent {
            TestTheme(analytics = analytics) {
                Column {
                    PantrixFilledTextField(state = state, label = "IBAN", showClearButton = true, tagKey = "iban")
                    PantrixFilledTextField(state = rememberTextFieldState(), tagKey = "other")
                }
            }
        }
        clear("iban").assertDoesNotExist()
        field("iban").performTextInput("TR12")
        assertEquals("TR12", state.text.toString())
        // The caret is somewhere else when the field is cleared.
        field("other").performClick()
        clear("iban").assertHasClickAction().assert(hasContentDescription("Clear")).performClick()
        assertEquals("", state.text.toString())
        field("iban").assertIsFocused()
        clear("iban").assertDoesNotExist()
        // The events carry this component's name, and never what was typed.
        assertEquals(setOf("FilledTextField"), analytics.events.map { it.component }.toSet())
        assertTrue(
            "FilledTextField_iban" to "clear" in analytics.events.map { it.testTag to it.action },
            "no clear in ${analytics.events}"
        )
        assertEquals(setOf<Map<String, String>>(emptyMap()), analytics.events.map { it.props }.toSet())
    }

    @Test
    fun the_limit_holds_and_the_counter_is_a_sentence_of_its_own() = runComposeUiTest {
        val state = TextFieldState("abc")
        setContent {
            TestTheme { PantrixFilledTextField(state = state, label = "Code", maxLength = 5, tagKey = "code") }
        }
        field("code")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.MaxTextLength, 5))
            .assert(!hasText("3/5", substring = true))
        onNode(hasContentDescription("Characters entered: 3 of 5"))
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.LiveRegion))
        field("code").performTextInput("de")
        field("code").performTextInput("f")
        assertEquals("abcde", state.text.toString())
        onNode(hasContentDescription("Characters entered: 5 of 5"))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
    }

    /** Foundation types a tab in a field of several lines. Here Tab moves the focus on, as from a field of one. */
    @Test
    fun tab_skips_the_clear_button_and_moves_on_from_a_field_of_several_lines() = runComposeUiTest {
        val notes = TextFieldState("one")
        setContent {
            TestTheme {
                Column {
                    PantrixFilledTextField(
                        state = rememberTextFieldState("typed"),
                        showClearButton = true,
                        tagKey = "first"
                    )
                    PantrixFilledTextField(state = notes, lineLimits = THREE_LINES, tagKey = "notes")
                    PantrixFilledTextField(state = rememberTextFieldState(), tagKey = "last")
                }
            }
        }
        field("first").performClick()
        field("first").performKeyInput { pressKey(Key.Tab) }
        field("notes").assertIsFocused()
        field("notes").performKeyInput { pressKey(Key.Tab) }
        field("last").assertIsFocused()
        assertEquals("one", notes.text.toString())
    }

    @Test
    fun tags_come_from_the_key_inside_their_scope() = runComposeUiTest {
        setContent {
            TestTheme(locale = PantrixLocale.Turkish) {
                TestScope("Transfer") {
                    PantrixFilledTextField(
                        state = rememberTextFieldState("TR12"),
                        showClearButton = true,
                        tagKey = "iban"
                    )
                }
            }
        }
        onNodeWithTag("Transfer.FilledTextField_iban").assertExists()
        onNodeWithTag("Transfer.FilledTextFieldClear_iban").assertExists().assert(hasContentDescription("Temizle"))
    }

    /**
     * In a field of several lines an icon and the clear button stand at the first line, where a field of one line has
     * them, and not in the middle of the box.
     */
    @Test
    fun the_icons_of_a_field_of_several_lines_stand_at_its_first_line() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixFilledTextField(
                        state = rememberTextFieldState("One"),
                        leadingIcon = { SlotIcon("one") },
                        showClearButton = true,
                        tagKey = "one"
                    )
                    PantrixFilledTextField(
                        state = rememberTextFieldState("One\nTwo\nThree\nFour"),
                        leadingIcon = { SlotIcon("four") },
                        showClearButton = true,
                        lineLimits = TextFieldLineLimits.MultiLine(),
                        tagKey = "four"
                    )
                }
            }
        }

        fun placeOf(tag: String, key: String): Dp =
            onNodeWithTag(tag, useUnmergedTree = true).getUnclippedBoundsInRoot().top -
                field(key).getUnclippedBoundsInRoot().top
        assertTrue(field("four").getUnclippedBoundsInRoot().height > field("one").getUnclippedBoundsInRoot().height)
        assertEquals(placeOf("Icon_one", "one"), placeOf("Icon_four", "four"), "the icon")
        val clear = placeOf("FilledTextFieldClear_four", "four")
        assertEquals(placeOf("FilledTextFieldClear_one", "one"), clear, "the clear button")
    }

    /** The field [key]. */
    private fun ComposeUiTest.field(key: String): SemanticsNodeInteraction = onNodeWithTag("FilledTextField_$key")

    /** The clear button of the field [key]. */
    private fun ComposeUiTest.clear(key: String): SemanticsNodeInteraction =
        onNodeWithTag("FilledTextFieldClear_$key")

    /** The field [key] as it is drawn, with what is behind it. */
    private fun ComposeUiTest.pixelsOf(key: String): PixelMap = field(key).captureToImage().toPixelMap()

    /** Where the text [text] is: a label, a placeholder or a message. */
    private fun ComposeUiTest.boundsOf(text: String): DpRect =
        onNodeWithText(text, useUnmergedTree = true).getUnclippedBoundsInRoot()

    /**
     * The text [text] is as wide as all of its letters make it: none of it is cut. A text that a screen reader is
     * given says that it overflows whenever it is narrower than it may be, so its width is what is asked.
     */
    private fun ComposeUiTest.assertWhole(
        text: String,
        what: String
    ) {
        val layout = onNodeWithText(text, useUnmergedTree = true).textLayout()
        val whole = layout.multiParagraph.maxIntrinsicWidth
        assertTrue(layout.size.width >= whole - 1f, "$what is ${layout.size.width} wide, and its letters $whole")
    }

    /** The weight the text [text] is drawn in. */
    private fun ComposeUiTest.weightOf(text: String): FontWeight? =
        onNodeWithText(text, useUnmergedTree = true).textLayout().layoutInput.style.fontWeight

    /** The size the text [text] is drawn in. */
    private fun ComposeUiTest.sizeOf(text: String): TextUnit =
        onNodeWithText(text, useUnmergedTree = true).textLayout().layoutInput.style.fontSize

    /** The colour the text [text] is drawn in. */
    private fun ComposeUiTest.colorOf(text: String): Color =
        onNodeWithText(text, useUnmergedTree = true).textLayout().layoutInput.style.color

    /** Half way down a text's bounds. */
    private val DpRect.middle: Dp get() = (top + bottom) / 2

    /** [actual] is [expected], give or take the pixel that halving an odd height leaves. */
    private fun assertNear(
        expected: Dp,
        actual: Dp,
        what: String
    ) {
        assertTrue(abs((actual - expected).value) <= SLACK.value, "$what is at $actual, not $expected")
    }

    /**
     * In the middle of the box's top edge, in a field with nothing above its box: [edge] on the edge itself, and
     * [fill] under it. A box with no outline has its fill on the edge too.
     */
    private fun PixelMap.assertEdge(
        edge: Color,
        fill: Color,
        what: String
    ) {
        assertClose(edge, this[width / 2, 0], "the top edge of $what")
        assertClose(fill, this[width / 2, UNDER_THE_EDGE_PX], "under the top edge of $what")
    }

    /**
     * What is drawn in the room between the text and the box's end, a little way down the text of a field with a
     * label: the bar's place, in the Android preset.
     */
    private fun PixelMap.besideTheText(): Color {
        val x = width - (ANDROID.horizontalPadding / 2).value.toInt()
        val y = (ANDROID.verticalPadding + LABEL_LINE).value.toInt() + UNDER_THE_EDGE_PX
        return this[x, y]
    }

    /** What is drawn in the same room a little way up from where the text ends, above the box's padding. */
    private fun PixelMap.besideTheEndOfTheText(): Color {
        val x = width - (ANDROID.horizontalPadding / 2).value.toInt()
        val y = height - ANDROID.verticalPadding.value.toInt() - UNDER_THE_EDGE_PX
        return this[x, y]
    }
}

/** A column on a colour no part of a field has, so that a box with no fill shows what is behind it. */
@Composable
private fun OnAPage(
    onColors: (PantrixColors) -> Unit = {},
    content: @Composable () -> Unit
) {
    onColors(PantrixTheme.colors)
    Column(Modifier.background(PAGE)) { content() }
}

/** An icon at the size the platform's slot is made for, tagged `Icon_<key>`. */
@Composable
private fun SlotIcon(key: String) {
    PantrixIcon(
        imageVector = PantrixIcons.Search,
        contentDescription = null,
        size = PantrixTheme.style(FilledTextFieldStyle).iconSize.toDp(),
        tagKey = key
    )
}

/**
 * The Android preset, which the tests that measure a field are drawn in. What is expected is worked out from the
 * style's own values, so these tests hold where the layout puts things for any numbers, and
 * `FilledTextFieldStyleTest` holds the numbers.
 */
private val ANDROID = FilledTextFieldStyle.preset

/** The footnote role, which the label is set in above the text, and the body role, which it is at rest. */
private val FOOTNOTE_SIZE = 12.sp
private val BODY_SIZE = 16.sp
private val LABEL_LINE = 16.dp
private val TEXT_LINE = 24.dp

/** The least a font makes of the last line of several. */
private val LEAST_LINE = 16.dp

/** What halving an odd height leaves, in a test where a dp is a pixel. */
private val SLACK = 1.dp

/** A box that is three lines tall and scrolls what does not fit. */
private val THREE_LINES = TextFieldLineLimits.MultiLine(minHeightInLines = 3, maxHeightInLines = 3)

/** A colour of the page that neither theme has, so that a pixel that shows it is one nothing was drawn on. */
private val PAGE = Color(0xFFFFE0B2)

/** A field narrow enough for three to stand in a row, and a parent wider than a field is by itself. */
private val NARROW = 120.dp
private val WIDE = 400.dp

/** Frames enough for the theme's fast duration to pass. */
private const val FRAMES = 12

/** A few pixels in from the box's top edge: past the outline, and clear of the label. */
private const val UNDER_THE_EDGE_PX = 3

private const val LONG_MESSAGE = "This is not an address we can send to: it needs a name, an at sign and a domain"

/** A label wider than an empty field's text is, and narrower than a wide box. */
private const val LONG_LABEL = "The name your bank knows you by"
private const val LONG_NOTE =
    "Ring twice and wait: the bell on the street door is slow, and the courier before you left the parcel with a " +
        "neighbour who was away for a week."
