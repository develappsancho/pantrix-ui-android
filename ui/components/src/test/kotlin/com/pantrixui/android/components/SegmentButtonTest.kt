package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertAny
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.filter
import androidx.compose.ui.test.filterToOne
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.segmentbutton.InsetShape
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentButtonStyle
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.components.elements.segmentbutton.labelled
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.platform.HapticType
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.Dark
import com.pantrixui.android.foundation.token.color.Light
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.color.contrastRatio
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.typography.LocalPantrixTextStyle
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.RecordingHaptics
import com.pantrixui.android.testing.advanceTimeBy
import com.pantrixui.android.testing.advanceTimeByFrame
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A segment button is a radio group drawn as one control: one segment chosen, said and drawn so, one stop for Tab and
 * the arrow keys for the rest. Its segments share its width or take their labels', and a short label is not cut for a
 * long one. A pill marks the choice from the first frame, stays on it while the control changes size, and slides to the
 * next one.
 */
@OptIn(ExperimentalTestApi::class)
@Suppress("LargeClass") // Every behaviour of the control, its pill and its keys.
@RunWith(RobolectricTestRunner::class)
class SegmentButtonTest {
    /** The group told a name is called so by a screen reader; its segments are read by their labels as before. */
    @Test
    fun the_group_is_called_what_it_is_told() = runComposeUiTest {
        val options = listOf(
            SegmentOption(2, "2 spaces", tagKey = "two"),
            SegmentOption(4, "4 spaces", tagKey = "four")
        )
        setContent {
            TestTheme {
                Column {
                    PantrixSegmentButton(
                        options,
                        selected = 2,
                        onSelect = {},
                        contentDescription = "Indentation",
                        tagKey = "indent"
                    )
                    PantrixSegmentButton(options, selected = 2, onSelect = {}, tagKey = "plain")
                }
            }
        }

        fun named(tag: String) =
            onNodeWithTag(tag).fetchSemanticsNode().config.getOrNull(SemanticsProperties.ContentDescription)
        assertEquals(listOf("Indentation"), named("SegmentButton_indent"))
        assertEquals(null, named("SegmentButton_plain"), "a group told nothing")
        onNodeWithTag("SegmentButton_indent.Segment_four").assertExists()
    }

    @Test
    fun the_chosen_segment_is_a_selected_radio_button_and_the_others_are_not() = runComposeUiTest {
        setContent { TestTheme { Sort(initial = "cheapest") } }
        listOf("newest", "cheapest", "nearest").forEach { key ->
            segment(key).assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton))
        }
        segment("cheapest").assertIsSelected().assertTextEquals("Cheapest")
        segment("newest").assertIsNotSelected()
        segment("nearest").assertIsNotSelected()
        // One choice of several, and not three controls of their own.
        onNodeWithTag("SegmentButton_sort").assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.SelectableGroup))
    }

    @Test
    fun choosing_another_segment_gives_its_value_and_choosing_the_chosen_one_gives_nothing() = runComposeUiTest {
        val asked = mutableListOf<String>()
        val haptics = RecordingHaptics()
        setContent {
            TestTheme(haptics = haptics) {
                PantrixSegmentButton(SORTS, selected = "newest", onSelect = { asked += it }, tagKey = "sort")
            }
        }
        segment("nearest").performClick()
        segment("newest").performClick()
        // It chooses nothing by itself: the choice is still the one it was given.
        segment("newest").assertIsSelected()
        assertEquals(listOf("nearest") to listOf(HapticType.Selection), asked to haptics.played)
    }

    @Test
    fun a_choice_is_reported_by_the_segment_s_key_and_never_by_its_label() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        setContent {
            TestTheme(analytics = analytics) {
                TestScope("Orders") {
                    var span by remember { mutableStateOf("day") }
                    val spans = listOf(SegmentOption("day", "Day", tagKey = "day"), SegmentOption("week", "Week"))
                    PantrixSegmentButton(spans, selected = span, onSelect = { span = it }, tagKey = "span")
                }
            }
        }
        // Without a key a segment is its place.
        onNodeWithTag("Orders.SegmentButton_span.Segment_1").performClick()
        onNodeWithTag("Orders.SegmentButton_span.Segment_day").performClick()
        val tag = "Orders.SegmentButton_span"
        val chosen = listOf("1", "day").map { mapOf("segment" to it) }
        assertEquals(chosen.map { PantrixUiEvent("SegmentButton", "select", tag, "Orders", it) }, analytics.events)
    }

    /** A control with a key names its segments inside its own tag: the same options twice are told apart. */
    @Test
    fun two_controls_with_the_same_options_tag_their_segments_apart() = runComposeUiTest {
        var sort by mutableStateOf("newest")
        setContent {
            TestTheme {
                Column {
                    PantrixSegmentButton(SORTS, selected = sort, onSelect = { sort = it }, tagKey = "sort")
                    PantrixSegmentButton(SORTS, selected = "nearest", onSelect = {}, enabled = false, tagKey = "locked")
                }
            }
        }
        onNodeWithTag("SegmentButton_sort.Segment_cheapest").performClick()
        assertEquals("cheapest", sort)
        onNodeWithTag("SegmentButton_sort.Segment_cheapest").assertIsSelected()
        onNodeWithTag("SegmentButton_locked.Segment_cheapest").assertIsNotSelected()
        onNodeWithTag("SegmentButton_locked.Segment_nearest").assertIsSelected().assertIsNotEnabled()
    }

    @Test
    fun a_segment_that_cannot_be_chosen_says_so_and_takes_no_press() = runComposeUiTest {
        val asked = mutableListOf<String>()
        setContent {
            TestTheme {
                PantrixSegmentButton(SORTS.closing("nearest"), "newest", onSelect = { asked += it }, tagKey = "sort")
            }
        }
        segment("nearest").assertIsNotEnabled().performClick()
        segment("cheapest").assertIsEnabled()
        assertEquals(emptyList(), asked)
        assertEquals(LIGHT.disabledContent, colorOfText("Nearest"))
    }

    /** A disabled control still says which segment is chosen: that is the one thing it is there for. */
    @Test
    fun a_disabled_control_says_so_on_every_segment_and_keeps_its_pill() = runComposeUiTest {
        val asked = mutableListOf<String>()
        setContent {
            OnAPage {
                PantrixSegmentButton(SORTS, "cheapest", onSelect = { asked += it }, enabled = false, tagKey = "sort")
            }
        }
        listOf("newest", "cheapest", "nearest").forEach { segment(it).assertIsNotEnabled() }
        segment("cheapest").assertIsSelected()
        segment("newest").performClick()
        assertEquals(emptyList(), asked)
        assertPillUnder("cheapest", "on a disabled control")
        assertClose(LIGHT.disabledContainer, trackColourIn("newest"), "the track of a disabled control")
    }

    @Test
    fun full_width_gives_every_segment_the_same_share() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixSegmentButton(SORTS, "newest", {}, Modifier.width(WIDE), tagKey = "sort")
            }
        }
        val widths = listOf("newest", "cheapest", "nearest").map { bounds(segment(it)).width.value }
        // To a pixel: a width that does not divide by three leaves the first segments a pixel wider.
        assertTrue(widths.all { abs(it - widths.first()) <= 1f }, "the segments are $widths")
        assertEquals(WIDE - PADDING * 2, widths.sum().dp)
        // Each label in the middle of its share.
        listOf("Newest" to "newest", "Nearest" to "nearest").forEach { (label, key) ->
            val text = bounds(onNodeWithText(label, useUnmergedTree = true))
            val place = bounds(segment(key))
            val apart = abs((text.left + text.right - place.left - place.right).value / 2)
            assertTrue(apart <= 1f, "the label $label is $apart from the middle of its segment")
        }
    }

    @Test
    fun without_full_width_each_segment_is_as_wide_as_its_label() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixSegmentButton(SORTS, "newest", {}, fullWidth = false, tagKey = "sort")
            }
        }
        listOf("Newest" to "newest", "Cheapest" to "cheapest").forEach { (label, key) ->
            val text = bounds(onNodeWithText(label, useUnmergedTree = true))
            assertEquals(text.width + SEGMENT_PADDING * 2, bounds(segment(key)).width, "the width of $key")
        }
    }

    /**
     * In a row, what is measured last gets what is left: a long label took the room and the segments after it had none.
     * A short label keeps its width, and the long ones share what is left.
     */
    @Test
    fun without_full_width_in_a_narrow_room_every_segment_stays_and_a_short_label_is_whole() = runComposeUiTest {
        val options = listOf(
            SegmentOption("all", "All", tagKey = "all"),
            SegmentOption("long", "A label far too long for the room it is in", tagKey = "long"),
            SegmentOption("day", "Day", tagKey = "day")
        )
        setContent {
            TestTheme {
                Box(Modifier.width(NARROW)) {
                    PantrixSegmentButton(options, "all", {}, fullWidth = false, tagKey = "few")
                }
            }
        }
        val all = bounds(segment("all", "few"))
        val long = bounds(segment("long", "few"))
        val day = bounds(segment("day", "few"))
        assertEquals(NARROW - PADDING * 2, all.width + long.width + day.width, "the three together")
        listOf("All" to all, "Day" to day).forEach { (label, place) ->
            val text = bounds(onNodeWithText(label, useUnmergedTree = true))
            assertEquals(text.width + SEGMENT_PADDING * 2, place.width, "the width of $label")
        }
        assertTrue(long.width > 0.dp && long.left == all.right && day.left == long.right, "$all, $long, $day")
        // Cut on one line, so the control keeps its height.
        assertEquals(1, onNodeWithText(options[1].label, useUnmergedTree = true).textLayout().lineCount)
        assertEquals(HEIGHT - PADDING * 2, long.height)
    }

    @Test
    fun the_control_is_one_stop_for_tab_on_the_chosen_segment() = runComposeUiTest {
        setKeyboardContent {
            TestTheme {
                Column {
                    Sort(initial = "cheapest")
                    Focusable("after")
                }
            }
        }
        segment("cheapest").requestFocus()
        segment("cheapest").assertIsFocused().performKeyInput { pressKey(Key.Tab) }
        // Past the rest of the control at once, to what comes after it.
        onNodeWithTag("after").assertIsFocused()
        segment("nearest").assertIsNotFocused()
    }

    @Test
    fun the_arrow_keys_choose_the_next_and_the_previous_segment_and_take_the_focus_with_them() = runComposeUiTest {
        setKeyboardContent { TestTheme { Sort(initial = "newest") } }
        segment("newest").requestFocus()
        segment("newest").performKeyInput { pressKey(Key.DirectionRight) }
        segment("cheapest").assertIsSelected().assertIsFocused().performKeyInput { pressKey(Key.DirectionRight) }
        segment("nearest").assertIsSelected().assertIsFocused().performKeyInput { pressKey(Key.DirectionRight) }
        // Round from the last to the first, and back.
        segment("newest").assertIsSelected().assertIsFocused().performKeyInput { pressKey(Key.DirectionLeft) }
        segment("nearest").assertIsSelected().assertIsFocused().performKeyInput { pressKey(Key.DirectionUp) }
        // Down and up are the next and the previous, as in a radio group.
        segment("cheapest").assertIsSelected().assertIsFocused().performKeyInput { pressKey(Key.DirectionDown) }
        segment("nearest").assertIsSelected().assertIsFocused()
    }

    @Test
    fun the_arrow_keys_skip_a_segment_that_cannot_be_chosen_and_run_with_the_reading_direction() = runComposeUiTest {
        setKeyboardContent {
            TestTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    var chosen by remember { mutableStateOf("newest") }
                    PantrixSegmentButton(SORTS.closing("cheapest"), chosen, { chosen = it }, tagKey = "sort")
                }
            }
        }
        segment("newest").requestFocus()
        // Right to left, the left arrow is the next segment; the one that cannot be chosen is passed over.
        segment("newest").performKeyInput { pressKey(Key.DirectionLeft) }
        segment("nearest").assertIsSelected().assertIsFocused().performKeyInput { pressKey(Key.DirectionRight) }
        segment("newest").assertIsSelected().assertIsFocused()
    }

    /**
     * A press takes the focus to the control while a keyboard is in use, so the arrow keys go on from the segment
     * pressed.
     */
    @Test
    fun a_press_takes_the_focus_to_the_segment_chosen() = runComposeUiTest {
        setKeyboardContent { TestTheme { Sort(initial = "newest") } }
        segment("nearest").performClick()
        segment("nearest").assertIsSelected().assertIsFocused().performKeyInput { pressKey(Key.DirectionLeft) }
        segment("cheapest").assertIsSelected()
    }

    /** A value no segment has is no segment's: none is said to be chosen, and the pill marks none. */
    @Test
    fun a_value_no_segment_has_chooses_none_and_draws_no_pill() = runComposeUiTest {
        setContent {
            OnAPage { PantrixSegmentButton(SORTS, selected = null, {}, tagKey = "sort") }
        }
        listOf("newest", "cheapest", "nearest").forEach { segment(it).assertIsNotSelected() }
        assertNull(pixelsOf("sort").boundsOf(LIGHT.surface), "a pill on a control with nothing chosen")
    }

    /** Drawn where its segment is in the frame being drawn: not grown in from nothing at the track's start. */
    @Test
    fun the_pill_is_under_the_chosen_segment_from_the_first_frame() = runComposeUiTest {
        mainClock.autoAdvance = false
        setContent {
            OnAPage(motion = PantrixMotion(reduceMotion = false)) {
                PantrixSegmentButton(SORTS, "nearest", {}, Modifier.width(WIDE), tagKey = "sort")
            }
        }
        advanceTimeByFrame()
        assertPillUnder("nearest", "in the first frame")
    }

    /** A pill that slides to every new place of its segment trails it for as long as a window is resized. */
    @Test
    fun the_pill_stays_on_its_segment_while_the_control_changes_width() = runComposeUiTest {
        var width by mutableStateOf(WIDE)
        setContent {
            OnAPage(motion = PantrixMotion(reduceMotion = false)) {
                PantrixSegmentButton(SORTS, "nearest", {}, Modifier.width(width), tagKey = "sort")
            }
        }
        waitForIdle()
        mainClock.autoAdvance = false
        width = NARROW
        advanceTimeByFrame()
        assertPillUnder("nearest", "a frame after the control got narrower")
    }

    @Test
    fun a_new_choice_slides_the_pill_there_and_under_reduced_motion_it_is_there_at_once() = runComposeUiTest {
        var chosen by mutableStateOf("newest")
        var motion by mutableStateOf(PantrixMotion(reduceMotion = false))
        setContent {
            OnAPage(motion = motion) {
                PantrixSegmentButton(SORTS, chosen, {}, Modifier.width(WIDE), tagKey = "sort")
            }
        }
        waitForIdle()
        // Drawn once before the choice changes, as a screen is: a slide starts from where the pill was drawn last, and
        // a test's window draws only what it is asked for.
        pixelsOf("sort")
        mainClock.autoAdvance = false
        chosen = "nearest"
        repeat(SLIDING_FRAMES) { advanceTimeByFrame() }
        val sliding = assertNotNull(pixelsOf("sort").boundsOf(LIGHT.surface), "no pill while it slides")
        val newest = pixelsOf(bounds(segment("newest")))
        val nearest = pixelsOf(bounds(segment("nearest")))
        val between = sliding.left > newest.left + MAGNIFIED && sliding.left < nearest.left - MAGNIFIED
        assertTrue(between, "the pill is at $sliding while it slides from $newest to $nearest")
        advanceTimeBy(SLIDE_MILLIS)
        assertPillUnder("nearest", "after the slide")

        motion = PantrixMotion(reduceMotion = true)
        advanceTimeByFrame()
        chosen = "newest"
        advanceTimeByFrame()
        advanceTimeByFrame()
        assertPillUnder("newest", "under reduced motion, two frames after the choice")
    }

    /** The track is 40dp and a finger needs 48: the control takes that room, and a press in it reaches a segment. */
    @Test
    fun the_control_keeps_the_platform_s_touch_target_around_its_track() = runComposeUiTest {
        val asked = mutableListOf<String>()
        setContent {
            TestTheme {
                Box(Modifier.testTag("room")) {
                    PantrixSegmentButton(SORTS, "newest", { asked += it }, tagKey = "sort")
                }
            }
        }
        val room = bounds(onNodeWithTag("room"))
        val segment = bounds(segment("nearest"))
        assertEquals(TOUCH_TARGET, room.height)
        assertEquals(HEIGHT - PADDING * 2, segment.height)
        segment("nearest").performTouchInput { click(Offset(center.x, -OUTSIDE.toPx())) }
        assertEquals(listOf("nearest"), asked)
    }

    /**
     * A control of a fixed height cut the top and the bottom off its labels in the large type a user asks the system
     * for. The track grows with the tallest label.
     */
    @Test
    fun the_track_is_taller_where_a_label_is_set_larger_than_it() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixSegmentButton(SORTS.take(2), "newest", {}, tagKey = "as_set")
                    CompositionLocalProvider(LocalDensity provides Density(density = 1f, fontScale = LARGE_TYPE)) {
                        val large = listOf(SegmentOption("a", "Day", tagKey = "day"), SegmentOption("b", "Week"))
                        PantrixSegmentButton(large, "a", {}, tagKey = "large")
                    }
                }
            }
        }
        assertEquals(HEIGHT - PADDING * 2, bounds(segment("newest", "as_set")).height)
        val day = bounds(segment("day", "large"))
        val label = bounds(onNodeWithText("Day", useUnmergedTree = true))
        assertTrue(label.height > HEIGHT, "a label in large type is ${label.height} tall")
        assertEquals(label.top to label.bottom, day.top to day.bottom, "the segment around its label")
        assertEquals(day.height, bounds(segment("1", "large")).height, "the segments are as tall as each other")
    }

    @Test
    fun the_track_the_segments_and_their_padding_are_as_the_style_says() = runComposeUiTest {
        setContent {
            TestTheme {
                val options = listOf(SegmentOption("a", "On", tagKey = "on"), SegmentOption("b", "Off"))
                PantrixSegmentButton(options, "a", {}, fullWidth = false)
            }
        }
        val style = SegmentButtonStyle.preset
        val segment = bounds(segment("on", control = null))
        val label = bounds(onNodeWithText("On", useUnmergedTree = true))
        assertEquals(style.height - style.trackPadding * 2, segment.height, "the segment's height")
        val room = label.left - segment.left to segment.right - label.right
        assertEquals(style.segmentPadding to style.segmentPadding, room, "the room beside the label")
    }

    /** The pill is drawn where the chosen segment is, in a right-to-left layout too. */
    @Test
    fun right_to_left_the_segments_run_from_the_right_and_the_pill_is_under_the_chosen_one() = runComposeUiTest {
        setContent {
            OnAPage {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    PantrixSegmentButton(SORTS, "newest", {}, Modifier.width(WIDE), tagKey = "sort")
                }
            }
        }
        val newest = bounds(segment("newest"))
        val nearest = bounds(segment("nearest"))
        assertTrue(newest.left > nearest.left, "the first segment is at the left right to left: $newest, $nearest")
        assertPillUnder("newest", "right to left")
    }

    /** Its label, and nothing of its icon: the segment's name for a screen reader is what is written in it. */
    @Test
    fun a_segment_is_one_radio_button_named_by_its_label_and_its_icon_says_nothing() = runComposeUiTest {
        setContent {
            TestTheme {
                val list = SegmentOption("list", "List", PantrixIcons.Menu, tagKey = "list")
                val options = listOf(list, SegmentOption("m", "Map"))
                PantrixSegmentButton(options, "list", {}, tagKey = "view")
            }
        }
        segment("list", "view").assertTextEquals("List").assert(SemanticsMatcher.keyNotDefined(CONTENT_DESCRIPTION))
        onNodeWithTag("SegmentButton_view.Segment_list", useUnmergedTree = true)
            .onChildren()
            .assertAny(hiddenFromScreenReaders)
    }

    @Test
    fun an_empty_list_draws_nothing() = runComposeUiTest {
        setContent {
            TestTheme {
                Box(Modifier.testTag("room")) {
                    PantrixSegmentButton(emptyList<SegmentOption<String>>(), "x", {}, tagKey = "none")
                }
            }
        }
        onNodeWithTag("SegmentButton_none").assertDoesNotExist()
        assertEquals(0.dp, bounds(onNodeWithTag("room")).height)
    }

    /**
     * The chosen segment's label takes the primary colour, as the brand's own segmented control has it, and sits on the
     * pill, which is the surface's colour; the others are quieter, on the track.
     */
    @Test
    fun the_chosen_label_is_in_the_primary_colour_on_the_pill_and_the_others_quieter_on_the_track() = runComposeUiTest {
        lateinit var label: TextStyle
        setContent {
            OnAPage {
                label = PantrixTheme.typography.label
                PantrixSegmentButton(SORTS, "newest", {}, Modifier.width(WIDE), tagKey = "sort")
            }
        }
        assertEquals(LIGHT.primary.color to LIGHT.textSecondary, colorOfText("Newest") to colorOfText("Cheapest"))
        val type = onNodeWithText("Cheapest", useUnmergedTree = true).textLayout().layoutInput.style
        assertEquals(label.fontSize to label.fontWeight, type.fontSize to type.fontWeight, "the labels' type")
        assertPillUnder("newest", "on the chosen segment")
        assertClose(LIGHT.neutral.container, trackColourIn("cheapest"), "the track behind a segment that is not chosen")
    }

    /**
     * The labels are set in the type given, and the track grows with it as it does with a large font scale. A colour
     * in that type is not the labels': they are written in what their segment is, chosen or not.
     */
    @Test
    fun the_labels_are_set_in_the_type_given_in_the_colours_of_their_segments() = runComposeUiTest {
        lateinit var large: TextStyle
        setContent {
            OnAPage {
                large = PantrixTheme.typography.title.copy(color = Color.Magenta)
                PantrixSegmentButton(SORTS, "newest", {}, Modifier.width(WIDE), tagKey = "sort", labelStyle = large)
            }
        }
        val type = onNodeWithText("Cheapest", useUnmergedTree = true).textLayout().layoutInput.style
        assertEquals(large.fontSize to large.fontWeight, type.fontSize to type.fontWeight, "the labels' type")
        assertEquals(LIGHT.primary.color to LIGHT.textSecondary, colorOfText("Newest") to colorOfText("Cheapest"))
        val label = bounds(onNodeWithText("Cheapest", useUnmergedTree = true))
        assertTrue(bounds(segment("cheapest", "sort")).height >= label.height, "the segment around its label")
    }

    /** Text is 4.5 to 1 at the least on what it stands on: the chosen label on the pill, the others on the track. */
    @Test
    fun the_labels_read_on_the_pill_and_on_the_track_in_both_themes() {
        listOf(PantrixColors.Light, PantrixColors.Dark).forEach { colors ->
            assertReads(colors.primary.color, colors.surface, "the chosen label on the pill")
            assertReads(colors.textSecondary, colors.neutral.container, "a label on the track")
            assertReads(colors.disabledContent, colors.surface, "a disabled label on the pill", ratio = 1f)
        }
    }

    /**
     * The pill's corners are the track's less the padding between them, so that the two curve around the same centres:
     * a corner of 8 around a padding of 2 is 6. A pill inside a pill is still a pill.
     */
    @Test
    fun the_pill_s_corners_are_the_track_s_less_its_padding() {
        val rounded = InsetShape(RoundedCornerShape(8.dp), 2.dp).roundRect(Size(100f, 28f))
        assertEquals(6f, rounded.topLeftCornerRadius.x)
        val pill = InsetShape(RoundedCornerShape(percent = 50), 4.dp).roundRect(Size(100f, 32f))
        assertEquals(16f, pill.bottomRightCornerRadius.x)
        // A corner smaller than the padding has no curve left inside it.
        val mixed = RoundedCornerShape(topStart = 8.dp, topEnd = 1.dp, bottomEnd = 8.dp, bottomStart = 8.dp)
        assertEquals(0f, InsetShape(mixed, 2.dp).roundRect(Size(100f, 28f)).topRightCornerRadius.x)
        // Equal where they are drawn alike, so that a shape made again for the same track is the same shape.
        val again = InsetShape(RoundedCornerShape(8.dp), 2.dp)
        assertEquals(InsetShape(RoundedCornerShape(8.dp), 2.dp) to again.hashCode(), again to again.hashCode())
        assertTrue(again != InsetShape(RoundedCornerShape(8.dp), 3.dp), "a shape inset by another padding")
        assertTrue(again != InsetShape(RoundedCornerShape(6.dp), 2.dp), "a shape inside another shape")
        assertEquals("InsetShape(outer=${RoundedCornerShape(8.dp)}, inset=${2.dp})", again.toString())
    }

    @Test
    fun options_with_the_same_values_are_equal_and_name_their_fields() {
        val option = SegmentOption("map", "Map", PantrixIcons.Search, enabled = false, tagKey = "map")
        assertEquals(option, SegmentOption("map", "Map", PantrixIcons.Search, enabled = false, tagKey = "map"))
        val same = SegmentOption("map", "Map", PantrixIcons.Search, false, tagKey = "map")
        assertEquals(option.hashCode(), same.hashCode())
        assertTrue(option != SegmentOption("list", "Map", PantrixIcons.Search, false, tagKey = "map"))
        assertTrue(option != SegmentOption("map", "Maps", PantrixIcons.Search, false, tagKey = "map"))
        assertTrue(option != SegmentOption("map", "Map", null, false, tagKey = "map"))
        assertTrue(option != SegmentOption("map", "Map", PantrixIcons.Search, true, tagKey = "map"))
        assertTrue(option != SegmentOption("map", "Map", PantrixIcons.Search, false, tagKey = "maps"))
        assertEquals(
            "SegmentOption(value=map, label=Map, icon=${PantrixIcons.Search}, enabled=false, leading=null, " +
                "trailing=null, tagKey=map)",
            option.toString()
        )
    }

    /** Slots are equal by the lambdas themselves: the same lambda makes an equal option, another one another. */
    @Test
    fun options_with_slots_are_equal_by_the_same_slots() {
        val dot: @Composable () -> Unit = {}
        val count: @Composable () -> Unit = {}
        val option = SegmentOption("4xx", "4xx", leading = dot, trailing = count, tagKey = "4xx")
        val same = SegmentOption("4xx", "4xx", leading = dot, trailing = count, tagKey = "4xx")
        assertEquals(option, same)
        assertEquals(option.hashCode(), same.hashCode())
        assertTrue(option != SegmentOption("4xx", "4xx", leading = dot, tagKey = "4xx"), "without the count")
        assertTrue(option != SegmentOption("4xx", "4xx", trailing = count, tagKey = "4xx"), "without the dot")
        assertTrue(option != SegmentOption("4xx", "4xx", leading = count, trailing = dot, tagKey = "4xx"), "swapped")
    }

    /**
     * What leads a segment stands before its label in place of its icon, no larger than an icon, and what ends it
     * after the label at the icon's gap. Both are given the label's colour of the segment's state, chosen, not chosen
     * and disabled, and its type; a slot may set a colour of its own. The segment stays one radio button named by its
     * label, and a screen reader hears the slot's words after it.
     */
    @Test
    fun the_slots_stand_before_and_after_the_label_in_its_colour_and_type() = runComposeUiTest {
        val inks = mutableMapOf<String, Color>()
        var type = TextStyle.Default
        var label = TextStyle.Default

        fun slots(key: String) = SegmentOption(
            key,
            key.replaceFirstChar { it.uppercase() },
            icon = PantrixIcons.Menu,
            enabled = key != "off",
            leading = {
                inks["$key leading"] = LocalPantrixContentColor.current
                Box(Modifier.size(LARGE_MARK).background(OWN_DOT).testTag("dot_$key"))
            },
            trailing = {
                inks["$key trailing"] = LocalPantrixContentColor.current
                type = LocalPantrixTextStyle.current
                PantrixText(COUNTS.getValue(key))
            },
            tagKey = key
        )
        setContent {
            TestTheme(colors = TOLD_APART) {
                label = PantrixTheme.style(SegmentButtonStyle).labelled()
                PantrixSegmentButton(listOf("on", "idle", "off").map(::slots), "on", {}, tagKey = "sort")
            }
        }
        assertEquals(TOLD_APART.primary.color, inks["on leading"], "the chosen segment's slot before")
        assertEquals(TOLD_APART.primary.color, inks["on trailing"], "the chosen segment's slot after")
        assertEquals(TOLD_APART.textSecondary, inks["idle leading"], "a segment not chosen")
        assertEquals(TOLD_APART.textSecondary, inks["idle trailing"], "a segment not chosen")
        assertEquals(TOLD_APART.disabledContent, inks["off leading"], "a segment that cannot be chosen")
        assertEquals(TOLD_APART.disabledContent, inks["off trailing"], "a segment that cannot be chosen")
        assertEquals(label.fontSize to label.fontWeight, type.fontSize to type.fontWeight, "the label's type")

        val dot = bounds(onNodeWithTag("dot_on", useUnmergedTree = true))
        val name = bounds(onNodeWithText("On", useUnmergedTree = true))
        val count = bounds(onNodeWithText("214", useUnmergedTree = true))
        assertEquals(ICON to ICON, dot.width to dot.height, "a mark no larger than an icon")
        assertEquals(ICON_GAP, name.left - dot.right, "between the mark and the label")
        assertEquals(ICON_GAP, count.left - name.right, "between the label and the count")
        val parts = onNodeWithTag(segmentTag("on", "sort"), useUnmergedTree = true).onChildren()
        parts.filter(hiddenFromScreenReaders).assertCountEquals(0)
        val dotColour = onNodeWithTag("dot_on", useUnmergedTree = true).captureToImage().toPixelMap()
        assertEquals(OWN_DOT, dotColour[dotColour.width / 2, dotColour.height / 2], "the slot's own colour")

        segment("on").assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton))
        segment("on").assertTextEquals("On", "214")
        segment("idle").assertTextEquals("Idle", "36")
    }

    /** A label too long for its share gives way to the count after it, which stays whole. */
    @Test
    fun a_long_label_gives_way_to_the_count_after_it() = runComposeUiTest {
        setContent {
            TestTheme {
                Box(Modifier.width(NARROW)) {
                    PantrixSegmentButton(
                        listOf(
                            SegmentOption(1, LONG_LABEL, trailing = { PantrixText("884") }, tagKey = "long"),
                            SegmentOption(2, "B", tagKey = "short")
                        ),
                        selected = 1,
                        onSelect = {},
                        tagKey = "sort"
                    )
                }
            }
        }
        val segment = bounds(segment("long"))
        val count = bounds(onNodeWithText("884", useUnmergedTree = true))
        assertTrue(count.right <= segment.right && count.left >= segment.left, "the count is $count in $segment")
        val whole = onNodeWithText("884", useUnmergedTree = true).textLayout().multiParagraph.intrinsics
        val wide = with(density) { whole.maxIntrinsicWidth.toDp() }
        assertTrue(count.width >= wide, "the count is ${count.width} wide of $wide")
        val label = onNodeWithText(LONG_LABEL, useUnmergedTree = true).textLayout()
        assertTrue(label.isLineEllipsized(0), "the label gives way")
    }

    /** The icon stands before its label at the style's size and gap, in the label's colour. */
    @Test
    fun an_icon_stands_before_its_label_at_the_style_s_size_and_gap_in_the_label_s_colour() = runComposeUiTest {
        setContent {
            OnAPage {
                val list = SegmentOption("list", "List", PantrixIcons.Menu, tagKey = "list")
                PantrixSegmentButton(listOf(list, SegmentOption("m", "Map")), "list", {}, tagKey = "sort")
            }
        }
        val icon = bounds(iconOf("list"))
        val label = bounds(onNodeWithText("List", useUnmergedTree = true))
        assertEquals(ICON to ICON, icon.width to icon.height, "the icon's size")
        assertEquals(ICON_GAP, label.left - icon.right, "between the icon and the label")
        val lines = pixelsOf("sort").boundsOf(LIGHT.primary.color, within = pixelsOf(icon))
        assertNotNull(lines, "the icon of the chosen segment is not in the primary colour")
    }

    /** The ring goes inside the segment that has the focus: the track would cut off a ring around it. */
    @Test
    fun the_focus_ring_goes_inside_the_segment_that_has_the_focus() = runComposeUiTest {
        setKeyboardContent { OnAPage { Sort(initial = "cheapest") } }
        assertNull(pixelsOf("sort").boundsOf(LIGHT.focusRing), "a ring without the focus")
        segment("cheapest").requestFocus()
        waitForIdle()
        val ring = assertNotNull(pixelsOf("sort").boundsOf(LIGHT.focusRing), "no ring around the focused segment")
        val segment = pixelsOf(bounds(segment("cheapest")))
        val soft = SOFT_EDGE
        val inside = ring.left >= segment.left - soft && ring.right <= segment.right + soft &&
            ring.top >= segment.top - soft && ring.bottom <= segment.bottom + soft
        assertTrue(inside && ring.width > segment.width / 2, "the ring is $ring and the segment $segment")
    }

    /**
     * A press darkens a segment that is not chosen, inside its own round, and leaves the chosen one as it is: pressing
     * the choice again does nothing, and a press drawn over the pill would say it did.
     */
    @Test
    fun a_press_shows_on_a_segment_that_is_not_chosen_and_not_on_the_chosen_one() = runComposeUiTest {
        setContent {
            OnAPage {
                PantrixSegmentButton(SORTS, "newest", {}, Modifier.width(WIDE), tagKey = "sort")
            }
        }
        val atRest = pixelsOf("sort")
        val cheapest = pixelsOf(bounds(segment("cheapest")))
        val newest = pixelsOf(bounds(segment("newest")))
        val probe = MAGNIFIED.toInt() * PROBE_DEPTH
        segment("cheapest").performTouchInput { down(center) }
        waitForIdle()
        val pressed = pixelsOf("sort")
        val above = cheapest.center.x to cheapest.top + probe
        assertTrue(!pressed[above.first, above.second].isCloseTo(atRest[above.first, above.second]), "the press shows")
        // Its corner is outside its round, and stays the track's.
        val corner = cheapest.left + 1 to cheapest.top + 1
        assertClose(atRest[corner.first, corner.second], pressed[corner.first, corner.second], "the pressed corner")
        segment("cheapest").performTouchInput { up() }
        waitForIdle()

        segment("newest").performTouchInput { down(center) }
        waitForIdle()
        val held = pixelsOf("sort")
        val onThePill = newest.center.x to newest.top + probe
        assertClose(atRest[onThePill.first, onThePill.second], held[onThePill.first, onThePill.second], "the pill held")
        segment("newest").performTouchInput { up() }
    }

    /** A caller's own height comes before the style's, as it does for any component. */
    @Test
    fun a_control_keeps_a_height_it_is_given() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixSegmentButton(SORTS, "newest", {}, Modifier.height(LOW), tagKey = "sort")
            }
        }
        assertEquals(LOW - PADDING * 2, bounds(segment("newest")).height)
    }

    /** A pill throughout on Android; a shape of the caller's own, square here, where the style says. */
    @Test
    fun the_track_takes_the_style_s_shape() = runComposeUiTest {
        setContent {
            OnAPage {
                Column {
                    PantrixSegmentButton(SORTS, "newest", {}, Modifier.width(WIDE), tagKey = "sort")
                    val square = SegmentButtonStyle(shape = ShapeSpec.Fixed(RectangleShape))
                    PantrixSegmentButton(SORTS, "newest", {}, Modifier.width(WIDE), style = square, tagKey = "square")
                }
            }
        }
        listOf("sort" to PAGE, "square" to LIGHT.neutral.container).forEach { (key, corner) ->
            val pixels = pixelsOf(key)
            val top = (0 until pixels.height).first { y -> !pixels[pixels.width / 2, y].isCloseTo(PAGE) }
            assertClose(corner, pixels[pixels.width - 2, top + 1], "the corner of the $key track")
        }
    }

    /** What a control is told is worked out again when it changes: the width rule, and the style. */
    @Test
    fun the_control_follows_a_change_of_its_width_rule_and_of_its_style() = runComposeUiTest {
        var fullWidth by mutableStateOf(true)
        var style by mutableStateOf(SegmentButtonStyle())
        setContent {
            TestTheme {
                val given = Modifier.width(WIDE)
                PantrixSegmentButton(SORTS, "newest", {}, given, fullWidth = fullWidth, style = style, tagKey = "sort")
            }
        }
        val shared = bounds(segment("newest")).width
        fullWidth = false
        waitForIdle()
        val own = bounds(onNodeWithText("Newest", useUnmergedTree = true)).width + SEGMENT_PADDING * 2
        assertEquals(own, bounds(segment("newest")).width)
        assertTrue(own < shared, "a segment as wide as its label, $own, and a share, $shared")
        style = SegmentButtonStyle(height = TALL)
        waitForIdle()
        assertEquals(TALL - PADDING * 2, bounds(segment("newest")).height)
    }

    /**
     * With no other segment it can choose, an arrow chooses nothing: not the chosen segment again. The key is the
     * control's own all the same, and goes no further: the focus stays where it is.
     */
    @Test
    fun an_arrow_with_nowhere_to_go_chooses_nothing() = runComposeUiTest {
        val asked = mutableListOf<String>()
        val further = mutableListOf<Key>()
        setKeyboardContent {
            TestTheme {
                val closed = SegmentOption("b", "Closed", enabled = false)
                val options = listOf(SegmentOption("a", "Open", tagKey = "open"), closed)
                val down = Modifier.onKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown) further += event.key
                    false
                }
                Box(down) { PantrixSegmentButton(options, "a", { asked += it }, tagKey = "sort") }
            }
        }
        segment("open").requestFocus()
        segment("open").performKeyInput { pressKey(Key.DirectionRight) }
        assertEquals(emptyList(), asked)
        assertEquals(emptyList(), further, "an arrow that moved nothing went on to the page")
        segment("open").assertIsFocused()
    }

    /**
     * The arrows the control uses are its own: a press goes no further, where a page around it would scroll with it.
     * Letting the key go is nobody's business, as it is for the tabs and the radio group.
     */
    @Test
    fun the_arrows_the_control_uses_go_no_further() = runComposeUiTest {
        val further = mutableListOf<Key>()
        setKeyboardContent {
            TestTheme {
                val down = Modifier.onKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown) further += event.key
                    false
                }
                Box(down) { Sort(initial = "newest") }
            }
        }
        segment("newest").requestFocus()
        segment("newest").performKeyInput { pressKey(Key.DirectionRight) }
        segment("cheapest").assertIsSelected()
        assertEquals(emptyList(), further.filter { it == Key.DirectionRight })
    }

    /** A chosen segment that cannot be chosen any more cannot hold the focus: the stop is the first one that can. */
    @Test
    fun the_stop_is_the_first_segment_that_can_be_chosen_when_the_chosen_one_cannot() = runComposeUiTest {
        setKeyboardContent {
            TestTheme {
                Column {
                    Focusable("before")
                    PantrixSegmentButton(SORTS.closing("cheapest"), "cheapest", {}, tagKey = "sort")
                }
            }
        }
        onNodeWithTag("before").requestFocus()
        onNodeWithTag("before").performKeyInput { pressKey(Key.Tab) }
        segment("newest").assertIsFocused()
    }

    /** Full width is the width the control is given, from its parent, and not one its caller has to set. */
    @Test
    fun a_full_width_control_fills_the_width_its_parent_gives_it() = runComposeUiTest {
        setContent {
            TestTheme {
                Box(Modifier.width(WIDE)) { PantrixSegmentButton(SORTS, "newest", {}, tagKey = "sort") }
            }
        }
        val segments = listOf("newest", "cheapest", "nearest").map { bounds(segment(it)) }
        assertEquals(WIDE - PADDING * 2, segments.last().right - segments.first().left)
    }

    /** A control given another key reports by the key it has, and not by the one it was first drawn with. */
    @Test
    fun a_choice_is_reported_by_the_key_the_control_has_now() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        var key by mutableStateOf("first")
        setContent {
            TestTheme(analytics = analytics) { PantrixSegmentButton(SORTS, "newest", {}, tagKey = key) }
        }
        key = "second"
        waitForIdle()
        segment("nearest", "second").performClick()
        assertEquals(listOf<String?>("SegmentButton_second"), analytics.events.map { it.testTag })
    }

    /** On a track with rounded corners, the pill's corners are the track's less the padding around it. */
    @Test
    fun the_pill_curves_around_the_same_centres_as_a_rounded_track() = runComposeUiTest {
        setContent {
            OnAPage {
                PantrixSegmentButton(SORTS, "cheapest", {}, Modifier.width(WIDE), style = ROUNDED, tagKey = "sort")
            }
        }
        val pixels = pixelsOf("sort")
        val pill = assertNotNull(pixels.boundsOf(LIGHT.surface), "no pill")
        // 7 pixels in from the pill's corner on its diagonal: inside a corner of 6dp, outside a corner of 8dp.
        val inside = INSIDE_A_SMALLER_CORNER
        assertClose(LIGHT.surface, pixels[pill.left + inside, pill.top + inside], "inside the pill's corner")
    }

    /** The segment [key] of the control with the key [control], or of a control without a key when that is null. */
    private fun ComposeUiTest.segment(
        key: String,
        control: String? = "sort"
    ): SemanticsNodeInteraction = onNodeWithTag(segmentTag(key, control))

    /** The icon of the segment [key] of the control `sort`: the one thing in it a screen reader passes over. */
    private fun ComposeUiTest.iconOf(key: String): SemanticsNodeInteraction =
        onNodeWithTag(segmentTag(key, "sort"), useUnmergedTree = true).onChildren().filterToOne(hiddenFromScreenReaders)

    private fun bounds(node: SemanticsNodeInteraction): DpRect = node.getUnclippedBoundsInRoot()

    /** The control [key] as it is drawn: its track, with the room above and below it it reserves. */
    private fun ComposeUiTest.pixelsOf(key: String): PixelMap =
        onNodeWithTag("SegmentButton_$key").captureToImage().toPixelMap()

    /** [bounds] in the pixels of the image of the control `SegmentButton_sort`, on a magnified page. */
    private fun ComposeUiTest.pixelsOf(bounds: DpRect): IntRect {
        val control = bounds(onNodeWithTag("SegmentButton_sort"))
        return IntRect(
            ((bounds.left - control.left).value * MAGNIFIED).toInt(),
            ((bounds.top - control.top).value * MAGNIFIED).toInt(),
            ((bounds.right - control.left).value * MAGNIFIED).toInt(),
            ((bounds.bottom - control.top).value * MAGNIFIED).toInt()
        )
    }

    /** The pill is under the segment [key]: the surface's colour from its left edge to its right, in the middle row. */
    private fun ComposeUiTest.assertPillUnder(
        key: String,
        what: String
    ) {
        val pixels = pixelsOf("sort")
        val pill = assertNotNull(pixels.boundsOf(LIGHT.surface), "no pill $what")
        val segment = pixelsOf(bounds(segment(key)))
        val slack = MAGNIFIED.toInt()
        val under = abs(pill.left - segment.left) <= slack && abs(pill.right - segment.right) <= slack
        assertTrue(under, "the pill is $pill, the segment $segment, $what")
    }

    /** The track's colour behind the segment [key] of `SegmentButton_sort`: in its middle, above its label. */
    private fun ComposeUiTest.trackColourIn(key: String): Color {
        val segment = pixelsOf(bounds(segment(key)))
        return pixelsOf("sort")[segment.center.x, segment.top + MAGNIFIED.toInt()]
    }

    /** The colour the label [text] is drawn in. */
    private fun ComposeUiTest.colorOfText(text: String): Color =
        onNodeWithText(text, useUnmergedTree = true).textLayout().layoutInput.style.color

    /** [foreground] stands out from [fill] by [ratio] to 1 at the least, as WCAG measures it. */
    private fun assertReads(
        foreground: Color,
        fill: Color,
        what: String,
        ratio: Float = TEXT_CONTRAST
    ) {
        val contrast = contrastRatio(foreground, fill)
        assertTrue(contrast >= ratio, "$what is $contrast to 1")
    }

    /** Over a scale of 1.03 Android turns sp into pixels by a table, and not by one factor. */
    @Test
    @Config(qualifiers = QUALIFIERS)
    fun the_segments_are_as_tall_as_their_labels_at_every_font_scale() = runComposeUiTest {
        setContent {
            PantrixTheme(darkTheme = false) {
                Column {
                    FONT_SCALES.forEachIndexed { index, scale ->
                        CompositionLocalProvider(LocalDensity provides Density(density = 1f, fontScale = scale)) {
                            val options = listOf(
                                SegmentOption("day", "Day $index", tagKey = "day_$index"),
                                SegmentOption("week", "Week", tagKey = "week_$index")
                            )
                            PantrixSegmentButton(options, selected = "day", onSelect = {})
                        }
                    }
                }
            }
        }
        val heights = FONT_SCALES.indices.map { index ->
            val segment = boundsOf("Segment_day_$index")
            val label = onNodeWithText("Day $index", useUnmergedTree = true).getUnclippedBoundsInRoot()
            val scale = FONT_SCALES[index]
            assertEquals(maxOf(SEGMENT, label.height), segment.height, "the segment at a font scale of $scale")
            assertTrue(
                label.top >= segment.top && label.bottom <= segment.bottom,
                "at a font scale of $scale the label is $label in the segment $segment"
            )
            assertEquals(segment.height, boundsOf("Segment_week_$index").height, "the other segment at $scale")
            segment.height
        }
        assertEquals(SEGMENT, heights.first(), "the segment as it is set")
        assertTrue(heights.last() > SEGMENT, "the segments are as tall at every font scale: $heights")
    }

    @Test
    @Config(qualifiers = QUALIFIERS)
    fun a_label_too_long_for_its_share_ends_in_an_ellipsis() = runComposeUiTest {
        setContent {
            PantrixTheme(darkTheme = false) {
                Box(Modifier.width(NARROWER)) {
                    val options = listOf(
                        SegmentOption("long", LONG, icon = PantrixIcons.Star, tagKey = "long"),
                        SegmentOption("short", "Day", tagKey = "short")
                    )
                    PantrixSegmentButton(options, selected = "long", onSelect = {})
                }
            }
        }
        val segment = boundsOf("Segment_long")
        val label = onNodeWithText(LONG, useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue(label.right <= segment.right, "the label is $label in the segment $segment")
        val laidOut = layoutOf(LONG)
        assertEquals(1, laidOut.lineCount)
        assertTrue(laidOut.isLineEllipsized(0), "the label is cut and does not say so")
    }

    private fun ComposeUiTest.boundsOf(tag: String): DpRect = onNodeWithTag(tag).getUnclippedBoundsInRoot()

    /** The label [text] as it was laid out. */
    private fun ComposeUiTest.layoutOf(text: String): TextLayoutResult {
        val results = mutableListOf<TextLayoutResult>()
        onNodeWithText(text, useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
        return results.single()
    }
}

/** A sort order that keeps its own value, in the control `SegmentButton_sort`. */
@Composable
private fun Sort(initial: String) {
    var sort by remember { mutableStateOf(initial) }
    PantrixSegmentButton(SORTS, selected = sort, onSelect = { sort = it }, tagKey = "sort")
}

/** Something after the control that can take the focus, tagged [tag]. */
@Composable
private fun Focusable(tag: String) {
    PantrixButton(text = "After", onClick = {}, modifier = Modifier.testTag(tag))
}

/** The tag of the segment [key]: inside its control's tag when the control has the key [control]. */
private fun segmentTag(
    key: String,
    control: String?
): String = if (control == null) "Segment_$key" else "SegmentButton_$control.Segment_$key"

/** These options with the one of [value] closed: it cannot be chosen. */
private fun List<SegmentOption<String>>.closing(value: String): List<SegmentOption<String>> =
    map { if (it.value == value) SegmentOption(it.value, it.label, enabled = false, tagKey = it.tagKey) else it }

/** The rounded rectangle this shape is at [size], where a dp is a pixel. */
private fun InsetShape.roundRect(size: Size): RoundRect =
    (createOutline(size, LayoutDirection.Ltr, Density(1f)) as Outline.Rounded).roundRect

/** A page in a colour no theme has, magnified so that the pill's edges cover whole pixels. */
@Composable
private fun OnAPage(
    motion: PantrixMotion = PantrixMotion(reduceMotion = true),
    content: @Composable () -> Unit
) {
    TestTheme(motion = motion) {
        CompositionLocalProvider(LocalDensity provides Density(MAGNIFIED)) {
            Box(Modifier.background(PAGE)) { content() }
        }
    }
}

/** A track a rounded rectangle 32dp tall, with the pill 2dp in from its edge. */
private val ROUNDED = SegmentButtonStyle(shape = ShapeRole.Medium, height = 32.dp, trackPadding = 2.dp)

private val SORTS = listOf(
    SegmentOption("newest", "Newest", tagKey = "newest"),
    SegmentOption("cheapest", "Cheapest", tagKey = "cheapest"),
    SegmentOption("nearest", "Nearest", tagKey = "nearest")
)

private val LIGHT = PantrixColors.Light
private val CONTENT_DESCRIPTION = SemanticsProperties.ContentDescription

/** A colour no theme has, behind the control. */
private val PAGE = Color(0xFF00C853)

/** The preset: Material 3's segmented button, and its touch target. */
private val HEIGHT = 40.dp
private val PADDING = 4.dp
private val SEGMENT_PADDING = 12.dp
private val TOUCH_TARGET = 48.dp

/** Just outside the visible track, and inside its touch target. */
private val OUTSIDE = 3.dp

private val WIDE = 300.dp
private val NARROW = 200.dp
private val LOW = 24.dp
private val TALL = 56.dp

/** The icon, and the gap between it and its label. */
private val ICON = 20.dp
private val ICON_GAP = 8.dp

/** A mark larger than an icon, which a segment draws no larger than one. */
private val LARGE_MARK = 40.dp

/** A colour of a slot's own, which no theme has. */
private val OWN_DOT = Color(0xFFFF6D00)

/** What each segment of the slots' test counts. */
private val COUNTS = mapOf("on" to "214", "idle" to "36", "off" to "0")

/** A label far longer than a segment's share of a narrow control. */
private const val LONG_LABEL = "A label that is far too long for its share of the control"

/** How many dp below a segment's top a press is looked for: clear of its focus ring, and above its label. */
private const val PROBE_DEPTH = 3

/** What a round edge loses on each side, where its outermost pixels are not in the full colour. */
private const val SOFT_EDGE = 2

/** Seven pixels in on a corner's diagonal, magnified: inside a corner of 6dp, and outside one of 8dp. */
private const val INSIDE_A_SMALLER_CORNER = 7

/** A type three times the size it is set in: larger than any a user can ask Android for. */
private const val LARGE_TYPE = 3f

/** How many pixels a dp is on the page the colours are read from. */
private const val MAGNIFIED = 4f

/** Frames into a slide: under way, and far from both of its ends. */
private const val SLIDING_FRAMES = 4
private const val SLIDE_MILLIS = 400L

private const val TEXT_CONTRAST = 4.5f

/** Material 3's segmented button: 40dp, less the 4dp between the track and the pill on each side. */
private val SEGMENT = 32.dp

private const val LONG = "A label far too long for the share of the width it has"
private val NARROWER = 240.dp

/** The font scales a user can set: as set, under the one Android scales by a table from, over it, and the largest. */
private val FONT_SCALES = listOf(1f, 1.02f, 1.3f, 2f)

/** The window of the test, and the SDK Robolectric draws natively, as the screenshot tests have them. */
private const val QUALIFIERS = "w400dp-h800dp-mdpi"
