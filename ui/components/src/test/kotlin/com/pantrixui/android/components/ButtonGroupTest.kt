package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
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
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.elements.button.ButtonColors
import com.pantrixui.android.components.elements.button.ButtonStyle
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.button.colors
import com.pantrixui.android.components.elements.buttongroup.ButtonGroupStyle
import com.pantrixui.android.components.elements.buttongroup.GroupButton
import com.pantrixui.android.components.elements.buttongroup.PantrixButtonGroup
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.Light
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.style.ProvidePantrixStyles
import com.pantrixui.android.foundation.token.style.pantrixStyles
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.advanceTimeBy
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A group of buttons is its buttons, each one a button of its own with its own press, name and stop for Tab, laid out
 * as one control: touching, with one edge around them and a line between each two, or a gap apart. Attached, the
 * group reserves the touch target around the buttons, which keep their height, and each button is a target along the
 * group. The buttons are as wide as what they say, share a room too narrow fairly, and in a column are as wide as
 * the widest.
 */
@OptIn(ExperimentalTestApi::class)
@Suppress("LargeClass") // Every behaviour of the group, its buttons attached and apart.
@RunWith(RobolectricTestRunner::class)
class ButtonGroupTest {
    @Test
    fun every_button_is_a_button_of_its_own_and_takes_its_own_press() = runComposeUiTest {
        val pressed = mutableListOf<String>()
        setContent {
            TestTheme {
                PantrixButtonGroup(
                    buttons = listOf(
                        GroupButton("Copy", { pressed += "copy" }, tagKey = "copy"),
                        GroupButton("Paste", { pressed += "paste" }, icon = PantrixIcons.Check, tagKey = "paste"),
                        GroupButton(PantrixIcons.MoreHorizontal, "More", { pressed += "more" }, tagKey = "more")
                    ),
                    tagKey = GROUP
                )
            }
        }
        button("copy").assertTextEquals("Copy").assert(IS_A_BUTTON).assertHasClickAction().performClick()
        button("paste").assertTextEquals("Paste").assert(IS_A_BUTTON).performClick()
        iconButton("more").assertContentDescriptionEquals("More").assert(IS_A_BUTTON).performClick()
        assertEquals(listOf("copy", "paste", "more"), pressed)
        // The icon before a label is a picture beside it: the button is named by its label alone.
        button("paste").assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.ContentDescription))
    }

    /** The group is no control of its own: it keeps its buttons together for a screen reader, and reports nothing. */
    @Test
    fun the_group_reports_nothing_and_each_button_its_own_press() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        setContent {
            TestTheme(analytics = analytics) {
                TestScope("Editor") {
                    PantrixButtonGroup(
                        buttons = listOf(
                            GroupButton("Copy", {}, tagKey = "copy"),
                            GroupButton("Delete", {}, variant = ButtonVariant.Destructive, tagKey = "delete"),
                            GroupButton(PantrixIcons.MoreHorizontal, "More", {}, tagKey = "more")
                        ),
                        tagKey = GROUP
                    )
                }
            }
        }
        val group = "Editor.ButtonGroup_$GROUP"
        onNodeWithTag(group).assert(SemanticsMatcher.expectValue(SemanticsProperties.IsTraversalGroup, true))
        listOf("Button_copy", "Button_delete", "IconButton_more").forEach { onNodeWithTag("$group.$it").performClick() }
        assertEquals(
            listOf(
                PantrixUiEvent("Button", "click", "$group.Button_copy", "Editor", mapOf("variant" to "Outline")),
                PantrixUiEvent("Button", "click", "$group.Button_delete", "Editor", mapOf("variant" to "Destructive")),
                PantrixUiEvent("IconButton", "click", "$group.IconButton_more", "Editor", mapOf("variant" to "Outline"))
            ),
            analytics.events
        )
    }

    @Test
    fun a_button_without_a_key_is_tagged_by_its_place_in_the_group() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixButtonGroup(
                    buttons = listOf(GroupButton("One", {}), GroupButton(PantrixIcons.Plus, "Add", {})),
                    tagKey = GROUP
                )
            }
        }
        onNodeWithTag("ButtonGroup_$GROUP.Button_0").assertTextEquals("One")
        onNodeWithTag("ButtonGroup_$GROUP.IconButton_1").assertContentDescriptionEquals("Add")
    }

    /** Without a key a group's own tag is where it was called, which a test cannot name a button by. */
    @Test
    fun a_group_without_a_key_leaves_its_buttons_their_own_tags() = runComposeUiTest {
        setContent {
            TestTheme { PantrixButtonGroup(listOf(GroupButton("Solo", {}, tagKey = "solo"), GroupButton("Other", {}))) }
        }
        onNodeWithTag("Button_solo").assertTextEquals("Solo")
        onNodeWithTag("Button_1").assertTextEquals("Other")
    }

    @Test
    fun a_disabled_button_takes_no_press_and_a_disabled_group_disables_every_button() = runComposeUiTest {
        var enabled by mutableStateOf(true)
        val pressed = mutableListOf<String>()
        setContent {
            TestTheme {
                PantrixButtonGroup(
                    buttons = listOf(
                        GroupButton("Copy", { pressed += "copy" }, tagKey = "copy"),
                        GroupButton("Paste", { pressed += "paste" }, enabled = false, tagKey = "paste"),
                        GroupButton(PantrixIcons.MoreHorizontal, "More", { pressed += "more" }, tagKey = "more")
                    ),
                    enabled = enabled,
                    tagKey = GROUP
                )
            }
        }
        button("paste").assertIsNotEnabled().performClick()
        button("copy").assertIsEnabled().performClick()
        assertEquals(listOf("copy"), pressed)
        enabled = false
        waitForIdle()
        parts().forEach { it.assertIsNotEnabled().performClick() }
        assertEquals(listOf("copy"), pressed)
    }

    @Test
    fun a_button_that_is_loading_says_so_and_takes_no_press() = runComposeUiTest {
        var presses = 0
        setContent {
            TestTheme {
                PantrixButtonGroup(
                    buttons = listOf(
                        GroupButton("Cancel", {}, tagKey = "cancel"),
                        GroupButton("Delete", { presses++ }, loading = true, tagKey = "delete")
                    ),
                    tagKey = GROUP
                )
            }
        }
        button("delete")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Loading"))
            .assertIsNotEnabled()
            .performClick()
        assertEquals(0, presses)
        button("cancel").assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.StateDescription)).assertIsEnabled()
    }

    /** A label that does not say what its button does has a description, which is then all a screen reader hears. */
    @Test
    fun a_button_with_a_label_and_a_description_is_read_by_its_description_alone() = runComposeUiTest {
        var presses = 0
        setContent {
            TestTheme {
                PantrixButtonGroup(
                    buttons = listOf(
                        GroupButton("-", {}, contentDescription = "Remove a row", tagKey = "less"),
                        GroupButton("+", { presses++ }, contentDescription = "Add a row", tagKey = "more")
                    ),
                    tagKey = GROUP
                )
            }
        }
        button("more")
            .assertContentDescriptionEquals("Add a row")
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Text))
            .assert(IS_A_BUTTON)
            .performClick()
        assertEquals(1, presses)
        button("less").assertContentDescriptionEquals("Remove a row")
    }

    /** A button that is an icon alone is a button of the group like the others. */
    @Test
    fun a_button_that_is_an_icon_alone_has_its_own_variant_and_can_be_disabled() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        setContent {
            TestTheme(analytics = analytics) {
                PantrixButtonGroup(
                    buttons = listOf(
                        GroupButton(PantrixIcons.Close, "Delete", {}, variant = DELETES, tagKey = "x"),
                        GroupButton(PantrixIcons.Plus, "Add", {}, enabled = false, tagKey = "add")
                    ),
                    tagKey = GROUP
                )
            }
        }
        iconButton("add").assertIsNotEnabled()
        iconButton("x").assertIsEnabled().performClick()
        assertEquals(listOf(mapOf("variant" to "Destructive")), analytics.events.map { it.props })
    }

    /** A group is buttons, and not a choice: Tab stops on each, and the arrow keys are not the group's. */
    @Test
    fun every_button_is_a_stop_for_tab_in_the_order_they_are_in() = runComposeUiTest {
        setKeyboardContent {
            TestTheme {
                Column {
                    PantrixButton(text = "Before", onClick = {}, tagKey = "before")
                    Clipboard()
                    PantrixButton(text = "After", onClick = {}, tagKey = "after")
                }
            }
        }
        onNodeWithTag("Button_before").requestFocus().performKeyInput { pressKey(Key.Tab) }
        button("copy").assertIsFocused().performKeyInput { pressKey(Key.Tab) }
        button("paste").assertIsFocused().performKeyInput { pressKey(Key.Tab) }
        iconButton("more").assertIsFocused().performKeyInput { pressKey(Key.Tab) }
        onNodeWithTag("Button_after").assertIsFocused()
    }

    @Test
    fun attached_the_buttons_touch_and_apart_they_are_the_style_s_gap_from_each_other() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    Clipboard()
                    Clipboard(attached = false, group = "apart")
                }
            }
        }
        val (copy, paste, more) = parts().map { bounds(it) }
        assertEquals(copy.right, paste.left, "where the second button starts")
        assertEquals(paste.right, more.left, "where the third button starts")
        assertEquals(listOf(copy.top, copy.top), listOf(paste.top, more.top), "the buttons are on one line")
        val apart = parts("apart").map { bounds(it) }
        assertEquals(GAP, apart[1].left - apart[0].right)
    }

    /**
     * Attached, the buttons are as tall as buttons are, 40dp, and the room a finger needs is around the whole group:
     * a button that kept its own would stand off from its neighbours, and from the group's edge.
     */
    @Test
    fun an_attached_group_keeps_the_touch_target_around_buttons_that_keep_their_height() = runComposeUiTest {
        var presses = 0
        setContent {
            TestTheme {
                PantrixButtonGroup(
                    buttons = listOf(GroupButton("Copy", { presses++ }, tagKey = "copy"), GroupButton("Paste", {})),
                    tagKey = GROUP
                )
            }
        }
        val group = bounds(onNodeWithTag("ButtonGroup_$GROUP"))
        val copy = bounds(button("copy"))
        assertEquals(TOUCH_TARGET to BUTTON, group.height to copy.height)
        assertEquals((TOUCH_TARGET - BUTTON) / 2, copy.top - group.top, "the room above the buttons")
        // A press in the room above a button is the button's.
        button("copy").performTouchInput { click(Offset(centerX, -ABOVE_THE_BUTTONS.toPx())) }
        assertEquals(1, presses)
    }

    /**
     * Beside its neighbours a button has no room of its own to be reached in, so it is the touch target long itself:
     * wide in a row, tall in a column. Apart, each button is the button it is on its own, in its own room.
     */
    @Test
    fun attached_a_button_is_at_least_the_touch_target_long_along_the_group() = runComposeUiTest {
        setContent {
            Column {
                TestTheme {
                    Clipboard(group = "row")
                    Clipboard(orientation = Orientation.Vertical, group = "column")
                    Clipboard(attached = false, group = "apart")
                }
            }
        }
        val inARow = bounds(iconButton("more", "row"))
        assertEquals(TOUCH_TARGET to BUTTON, inARow.width to inARow.height)
        parts("column").forEach { assertEquals(TOUCH_TARGET, bounds(it).height) }
        val apart = bounds(iconButton("more", "apart"))
        assertEquals(BUTTON to BUTTON, apart.width to apart.height)
    }

    /**
     * A label set in a reader's larger type makes its button taller. Attached, the buttons of a row are all as tall as
     * the tallest then: an icon alone that kept its height would stand short of the group's edge.
     */
    @Test
    fun attached_the_buttons_of_a_row_are_as_tall_as_the_tallest_of_them() = runComposeUiTest {
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalDensity provides Density(density = 1f, fontScale = LARGE_TYPE)) {
                    Clipboard()
                }
            }
        }
        val (copy, paste, more) = parts().map { bounds(it) }
        val label = bounds(onNodeWithText("Copy", useUnmergedTree = true))
        assertTrue(label.height > BUTTON, "a label in large type is ${label.height} tall")
        assertEquals(List(3) { label.height }, listOf(copy.height, paste.height, more.height))
        assertEquals(listOf(copy.top, copy.top), listOf(paste.top, more.top))
    }

    /** In a column each button is as tall as its own label makes it, and they still stand on one another. */
    @Test
    fun in_a_column_a_label_in_larger_type_makes_its_own_button_taller() = runComposeUiTest {
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalDensity provides Density(density = 1f, fontScale = LARGE_TYPE)) {
                    Clipboard(orientation = Orientation.Vertical)
                }
            }
        }
        val (copy, paste, more) = parts().map { bounds(it) }
        val label = bounds(onNodeWithText("Copy", useUnmergedTree = true))
        assertTrue(label.height > TOUCH_TARGET, "a label in large type is ${label.height} tall")
        // An icon alone is as long as the touch target, as it is in type of any size.
        val heights = listOf(copy, paste, more).map { it.height }
        assertEquals(listOf(label.height, label.height, TOUCH_TARGET), heights)
        assertEquals(listOf(copy.bottom, paste.bottom), listOf(paste.top, more.top), "each stands on the one before")
    }

    /** Apart, each button is the button it is on its own: an icon alone keeps its height beside a taller label. */
    @Test
    fun apart_an_icon_alone_keeps_its_height_beside_a_label_in_larger_type() = runComposeUiTest {
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalDensity provides Density(density = 1f, fontScale = LARGE_TYPE)) {
                    Clipboard(attached = false)
                }
            }
        }
        val (copy, _, more) = parts().map { bounds(it) }
        assertTrue(copy.height > BUTTON, "a label in large type is ${copy.height} tall")
        assertEquals(BUTTON, more.height)
    }

    /** A group given a height its labels outgrow keeps to it: its buttons are as tall as it is, and no taller. */
    @Test
    fun attached_in_a_room_lower_than_its_labels_the_buttons_are_as_tall_as_the_room() = runComposeUiTest {
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalDensity provides Density(density = 1f, fontScale = LARGE_TYPE)) {
                    Column {
                        Clipboard(modifier = Modifier.height(TOUCH_TARGET))
                        Clipboard(group = "free")
                    }
                }
            }
        }
        val free = bounds(onNodeWithTag("ButtonGroup_free")).height
        assertTrue(free > TOUCH_TARGET, "left to itself, the group is $free tall in large type")
        assertEquals(TOUCH_TARGET, bounds(onNodeWithTag("ButtonGroup_$GROUP")).height)
        assertEquals(List(3) { TOUCH_TARGET }, parts().map { bounds(it).height })
    }

    @Test
    fun equal_width_gives_every_button_the_same_share_of_the_width_the_group_is_given() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    Column(Modifier.width(WIDE)) {
                        Footer(attached = true, group = "attached")
                        Footer(attached = false, group = "apart")
                    }
                    Footer(attached = false, group = "given", modifier = Modifier.width(WIDE))
                }
            }
        }
        val attached = listOf(button("no", "attached"), button("delete", "attached")).map { bounds(it) }
        assertEquals(listOf(WIDE / 2, WIDE / 2), attached.map { it.width })
        // Apart, the gap is in the width they share, whether the width is the most the group may be or all it may be.
        listOf("apart", "given").forEach { group ->
            val apart = listOf(button("no", group), button("delete", group)).map { bounds(it) }
            assertEquals(List(2) { (WIDE - GAP) / 2 }, apart.map { it.width }, "in $group")
            assertEquals(WIDE, apart.last().right - apart.first().left, "the buttons and their gap in $group")
            assertEquals(WIDE, bounds(onNodeWithTag("ButtonGroup_$group")).width, "the group $group itself")
        }
    }

    /** A row that scrolls has no width to share: the buttons are then all as wide as the widest of them. */
    @Test
    fun in_a_room_without_an_end_equal_width_is_the_width_of_the_widest_button() = runComposeUiTest {
        setContent {
            TestTheme {
                Row(Modifier.horizontalScroll(rememberScrollState())) { Footer(attached = true, group = GROUP) }
            }
        }
        val no = bounds(button("no")).width
        val delete = bounds(button("delete")).width
        assertEquals(delete, no)
        assertTrue(delete > TOUCH_TARGET * 2, "the widest button is $delete wide")
    }

    /** The last button is not left with whatever the ones before it did not take. */
    @Test
    fun in_a_room_too_narrow_a_short_label_stays_whole_and_the_long_ones_share_what_is_left() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixButtonGroup(LONG_AND_SHORT, tagKey = "free")
                    Box(Modifier.width(NARROW)) { PantrixButtonGroup(LONG_AND_SHORT, tagKey = "narrow") }
                }
            }
        }
        val keys = listOf("ok", "first", "second")
        val free = keys.map { bounds(button(it, "free")).width }
        val narrow = keys.map { bounds(button(it, "narrow")).width }
        assertEquals(free[0], narrow[0], "the button with the short label")
        assertEquals(NARROW, narrow[0] + narrow[1] + narrow[2], "the buttons fill the room, and no more")
        assertTrue(abs((narrow[1] - narrow[2]).value) <= 1f, "the long ones share alike: $narrow")
        assertTrue(narrow[1] < free[1], "a long label did not give way: $narrow")
    }

    /** An edge around buttons, and not around room: what the group is given beyond its buttons is theirs. */
    @Test
    fun an_attached_group_given_more_room_than_its_buttons_shares_it_between_them() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    Clipboard(group = "own")
                    Clipboard(modifier = Modifier.width(UNEVEN), group = "wide")
                    Clipboard(modifier = Modifier.width(UNEVEN + 1.dp), group = "wider")
                    Clipboard(modifier = Modifier.width(WIDE), attached = false, group = "apart")
                    Clipboard(modifier = Modifier.height(HIGH), group = "high")
                    Clipboard(modifier = Modifier.height(TALL), orientation = Orientation.Vertical, group = "tall")
                    Clipboard(modifier = Modifier.width(WIDE), orientation = Orientation.Vertical, group = "broad")
                }
            }
        }
        val own = parts("own").map { bounds(it).width }
        val wide = parts("wide").map { bounds(it) }
        // Of two widths a pixel apart one does not divide by three: the pixels left over are a button's too.
        assertEquals(UNEVEN, wide.last().right - wide.first().left, "the buttons from end to end")
        val wider = parts("wider").map { bounds(it) }
        assertEquals(UNEVEN + 1.dp, wider.last().right - wider.first().left, "the buttons of the wider one")
        val more = (UNEVEN - own[0] - own[1] - own[2]) / own.size
        wide.forEachIndexed { index, button -> assertNear(own[index] + more, button.width, "the button at $index") }
        // Apart, the buttons are as wide as on their own, from the start of the room.
        assertEquals(own.take(2), parts("apart").take(2).map { bounds(it).width })
        assertEquals(List(own.size) { HIGH }, parts("high").map { bounds(it).height }, "in a row given a height")
        val tall = parts("tall").map { bounds(it) }
        assertEquals(TALL, tall.last().bottom - tall.first().top, "the buttons from top to bottom")
        assertEquals(List(tall.size) { TALL / tall.size }, tall.map { it.height })
        assertEquals(List(own.size) { WIDE }, parts("broad").map { bounds(it).width }, "in a column given a width")
    }

    /** A column of actions is as wide as what it says, and not as the page it is on. */
    @Test
    fun a_column_s_buttons_are_under_one_another_and_all_as_wide_as_the_widest() = runComposeUiTest {
        setContent {
            TestTheme {
                Column(Modifier.width(WIDE)) {
                    Clipboard(group = "row")
                    Clipboard(orientation = Orientation.Vertical, equalWidth = true, group = "column")
                    Clipboard(orientation = Orientation.Vertical, attached = false, group = "apart")
                }
            }
        }
        val widest = parts("row").maxOf { bounds(it).width }
        val column = parts("column").map { bounds(it) }
        assertEquals(List(column.size) { widest }, column.map { it.width })
        assertEquals(listOf(column[0].bottom, column[1].bottom), listOf(column[1].top, column[2].top), "they touch")
        assertEquals(listOf(column[0].left, column[0].left), listOf(column[1].left, column[2].left))
        // Apart, each button has its own touch target around it, and the gap is between those.
        val apart = parts("apart").map { bounds(it) }
        assertEquals(List(apart.size) { widest }, apart.map { it.width })
        assertEquals(GAP + TOUCH_TARGET - BUTTON, apart[1].top - apart[0].bottom)
    }

    @Test
    fun right_to_left_the_first_button_is_at_the_right() = runComposeUiTest {
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { Clipboard() }
            }
        }
        val (copy, paste, more) = parts().map { bounds(it) }
        assertEquals(listOf(copy.left, paste.left), listOf(paste.right, more.right))
    }

    /** One edge, and one line where two buttons meet: no button draws a border of its own beside another's. */
    @Test
    fun attached_one_edge_goes_around_the_buttons_and_a_line_between_each_two() = runComposeUiTest {
        setContent { OnAPage { Clipboard(colors = PAINT) } }
        val pixels = page()
        val (copy, paste, more) = parts().map { onPage(it) }
        val middle = (copy.top + copy.bottom) / 2
        val clear = paste.left + px(CLEAR_OF_THE_LABEL)
        assertClose(EDGE, pixels[clear, paste.top + 1], "the edge along the buttons' top")
        assertClose(EDGE, pixels[clear, paste.bottom - 2], "the edge along the buttons' bottom")
        assertClose(EDGE, pixels[copy.left + 1, middle], "the edge at the group's start")
        assertClose(EDGE, pixels[more.right - 2, middle], "the edge at the group's end")
        assertClose(FILL, pixels[clear, paste.top + px(INSIDE_THE_EDGE)], "inside the edge")
        // The edge is around the buttons, and not around the room the group keeps for a finger.
        assertClose(PAGE, pixels[clear, paste.top - 2], "above the buttons")
        listOf(paste, more).forEach { button ->
            assertClose(EDGE, pixels[button.left + 1, middle], "the line before the button at ${button.left}")
            assertClose(FILL, pixels[button.left - 2, middle], "before the line at ${button.left}")
            assertClose(FILL, pixels[button.left + px(LINE) + 1, middle], "after the line at ${button.left}")
        }
    }

    /**
     * A group whose colours have no edge still has a line between its buttons, told by what is written on their fill.
     * The line is as tall as the buttons are, and no taller.
     */
    @Test
    fun the_line_between_two_buttons_is_as_tall_as_the_buttons() = runComposeUiTest {
        setContent { OnAPage { Clipboard(variant = ButtonVariant.Solid) } }
        val pixels = page()
        val paste = onPage(button("paste"))
        val primary = LIGHT.primary
        val drawn = primary.onColor.copy(alpha = LINE_SHARE).compositeOver(primary.color)
        val line = (0 until pixels.height).filter { y -> pixels[paste.left + 1, y].isCloseTo(drawn) }
        assertEquals(paste.top to paste.bottom - 1, line.first() to line.last(), "where the line starts and ends")
        assertEquals(paste.height, line.size, "the line is whole")
    }

    /** The group is one shape: its ends are the shape's, and where two buttons meet they are square. */
    @Test
    fun the_buttons_at_the_group_s_ends_keep_its_corners_and_the_others_are_square() = runComposeUiTest {
        setContent {
            OnAPage {
                Column {
                    Clipboard(colors = FILLED)
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Clipboard(colors = FILLED, group = "rtl")
                    }
                }
            }
        }
        val pixels = page()
        val (copy, paste, more) = parts().map { onPage(it) }
        // A pill: the corners of the group's two ends are the page's.
        assertClose(PAGE, pixels[copy.left + CORNER, copy.top + CORNER], "the first button's outer corner")
        assertClose(PAGE, pixels[more.right - 1 - CORNER, more.bottom - 1 - CORNER], "the last button's outer corner")
        assertClose(FILL, pixels[copy.right - 1 - CORNER, copy.top + CORNER], "the first button's inner corner")
        assertClose(FILL, pixels[paste.left + px(LINE) + CORNER, paste.bottom - 1 - CORNER], "the second's corner")
        assertClose(FILL, pixels[more.left + px(LINE) + CORNER, more.top + CORNER], "the last button's inner corner")
        // Right to left the first button is at the right, and keeps the corners there.
        val first = onPage(button("copy", "rtl"))
        assertClose(PAGE, pixels[first.right - 1 - CORNER, first.top + CORNER], "the first button's outer corner")
        assertClose(FILL, pixels[first.left + px(LINE) + CORNER, first.top + CORNER], "the first button's inner corner")
        // The line before a button is at its start: its right edge, right to left.
        val second = onPage(button("paste", "rtl"))
        val middle = (second.top + second.bottom) / 2
        assertClose(ON_THE_FILL, pixels[second.right - 2, middle], "the line at the second button's right")
        assertClose(FILL, pixels[second.left + 1, middle], "the second button's left, where the next one's line is not")
    }

    /**
     * A pill's corner is half of a button's height. Around a column of buttons the shape by itself would take half
     * of the column's width, and the group's edge would curve away from the buttons inside it.
     */
    @Test
    fun the_edge_around_a_column_has_the_corners_of_the_buttons_at_its_ends() = runComposeUiTest {
        setContent { OnAPage { Clipboard(orientation = Orientation.Vertical, colors = PAINT) } }
        val pixels = page()
        val copy = onPage(button("copy"))
        val more = onPage(iconButton("more"))
        // How far in a corner of half a button's height has curved, this far down from its top.
        val radius = px(TOUCH_TARGET) / 2f
        val curved = radius - sqrt(radius * radius - (radius - px(IN_THE_CORNER)).let { it * it })
        listOf(copy.top + px(IN_THE_CORNER), more.bottom - 1 - px(IN_THE_CORNER)).forEach { row ->
            val columns = copy.left until copy.right
            val edge = columns.filter { pixels[it, row].isCloseTo(EDGE) }
            val fill = columns.first { pixels[it, row].isCloseTo(FILL) }
            assertTrue(edge.first() < fill, "in the row $row the fill starts at $fill, outside the edge at $edge")
            listOf(edge.first() - copy.left, copy.right - 1 - edge.last()).forEach { fromTheSide ->
                val off = abs(fromTheSide - curved)
                assertTrue(off <= SOFT_EDGE, "in the row $row the edge is $fromTheSide in from a side, and not $curved")
            }
            assertClose(PAGE, pixels[copy.left + 1, row], "outside the corner at the start of the row $row")
            assertClose(PAGE, pixels[copy.right - 2, row], "outside the corner at the end of the row $row")
        }
    }

    /** In a column the buttons meet at their tops and bottoms: square there, with the line along the later one. */
    @Test
    fun a_column_s_buttons_are_square_where_they_meet_with_a_line_between_them() = runComposeUiTest {
        setContent { OnAPage { Clipboard(orientation = Orientation.Vertical, colors = PAINT) } }
        val pixels = page()
        val (copy, paste, more) = parts().map { onPage(it) }
        val inside = px(LINE) + CORNER
        assertClose(FILL, pixels[copy.left + inside, copy.bottom - 1 - CORNER], "the first button's lower corner")
        assertClose(FILL, pixels[more.right - 1 - inside, more.top + inside], "the last button's upper corner")
        listOf(paste, more).forEach { button ->
            val clear = button.left + px(CLEAR_OF_THE_LABEL)
            assertClose(EDGE, pixels[clear, button.top + 1], "the line along the top at ${button.top}")
            assertClose(FILL, pixels[clear, button.top + px(LINE) + 1], "under the line at ${button.top}")
            assertClose(FILL, pixels[clear, button.top - 2], "over the line at ${button.top}")
        }
    }

    /**
     * The ring is drawn outside its button: over the buttons beside it, the one drawn after it too, and past the
     * group's end. It is whole all the same.
     */
    @Test
    fun the_focus_ring_of_a_button_is_whole_over_its_neighbours_and_past_the_group_s_end() = runComposeUiTest {
        setKeyboardContent {
            OnAPage {
                Column {
                    Clipboard(colors = FILLED)
                    PantrixButtonGroup(
                        buttons = listOf(
                            GroupButton(PantrixIcons.Plus, "Add", {}, tagKey = "add"),
                            GroupButton("Next", {})
                        ),
                        colors = FILLED,
                        tagKey = "icons"
                    )
                }
            }
        }
        button("copy").requestFocus()
        waitForIdle()
        val copy = onPage(button("copy"))
        val middle = (copy.top + copy.bottom) / 2
        val first = page()
        assertClose(LIGHT.focusRing, first[copy.left - px(RING), middle], "the ring past the group's start")
        assertClose(LIGHT.focusRing, first[copy.right - 1 + px(RING), middle], "the ring over the button after")
        val above = first[copy.right - px(CLEAR_OF_THE_LABEL), copy.top - px(RING)]
        assertClose(LIGHT.focusRing, above, "the ring above the button")
        button("paste").requestFocus()
        waitForIdle()
        val paste = onPage(button("paste"))
        assertClose(LIGHT.focusRing, page()[paste.left - px(RING), middle], "the ring over the button before")
        iconButton("add", "icons").requestFocus()
        waitForIdle()
        val add = onPage(iconButton("add", "icons"))
        val beside = page()[add.right - 1 + px(RING), (add.top + add.bottom) / 2]
        assertClose(LIGHT.focusRing, beside, "the ring of an icon alone, over the button after")
    }

    /**
     * A button whose style shrinks it a little while it is held does not, attached: it would come away from the
     * buttons beside it and from the group's edge. Apart, it is the button it is on its own.
     */
    @Test
    fun an_attached_button_does_not_shrink_while_it_is_held() = runComposeUiTest {
        setContent {
            OnAPage {
                ProvidePantrixStyles(pantrixStyles(ButtonStyle.override(ButtonStyle(pressedScale = HELD_SCALE)))) {
                    Column {
                        Clipboard(colors = FILLED)
                        Clipboard(attached = false, colors = FILLED, group = "apart")
                    }
                }
            }
        }
        val copy = onPage(button("copy"))
        button("copy").performTouchInput { down(center) }
        advanceTimeBy(HELD_MILLIS)
        assertFalse(page()[copy.left + 1, (copy.top + copy.bottom) / 2].isCloseTo(PAGE), "the attached button shrank")
        button("copy").performTouchInput { up() }
        val apart = onPage(button("copy", "apart"))
        button("copy", "apart").performTouchInput { down(center) }
        advanceTimeBy(HELD_MILLIS)
        assertClose(PAGE, page()[apart.left + 1, (apart.top + apart.bottom) / 2], "the edge of a button apart, held")
    }

    @Test
    fun a_button_s_own_colours_and_its_own_variant_go_over_the_group_s() = runComposeUiTest {
        setContent {
            OnAPage {
                PantrixButtonGroup(
                    buttons = listOf(
                        GroupButton("Keep", {}, tagKey = "keep"),
                        GroupButton("Delete", {}, variant = ButtonVariant.Destructive, tagKey = "delete"),
                        GroupButton("Mark", {}, variant = ButtonVariant.Destructive, colors = OWN, tagKey = "mark"),
                        GroupButton(PantrixIcons.Plus, "Add", {}, colors = OWN, tagKey = "add")
                    ),
                    colors = PAINT,
                    tagKey = GROUP
                )
            }
        }
        val pixels = page()
        val fills = listOf(button("keep"), button("delete"), button("mark"), iconButton("add")).map { node ->
            val button = onPage(node)
            pixels[button.left + px(CLEAR_OF_THE_LABEL), (button.top + button.bottom) / 2]
        }
        listOf(PAINT.container, LIGHT.danger.color, OWN.container, OWN.container).forEachIndexed { index, expected ->
            assertClose(expected, fills[index], "the fill of the button at $index")
        }
        val inks = listOf("Keep", "Delete", "Mark").map { colorOfText(it) }
        assertEquals(listOf(PAINT.content, LIGHT.danger.onColor, OWN.content), inks)
    }

    /** A button apart is a button of its own: one that deletes is the danger colour to its edge. */
    @Test
    fun apart_a_button_of_its_own_variant_has_no_edge_in_the_group_s_colour() = runComposeUiTest {
        setContent {
            OnAPage {
                PantrixButtonGroup(
                    buttons = listOf(
                        GroupButton("Cancel", {}, tagKey = "cancel"),
                        GroupButton("Delete", {}, variant = ButtonVariant.Destructive, tagKey = "delete")
                    ),
                    attached = false,
                    tagKey = GROUP
                )
            }
        }
        val pixels = page()
        val cancel = onPage(button("cancel"))
        val delete = onPage(button("delete"))
        val middle = (delete.top + delete.bottom) / 2
        assertClose(LIGHT.primary.color, pixels[cancel.left + 1, middle], "the outlined button's own edge")
        assertClose(LIGHT.danger.color, pixels[delete.left + 1, middle], "the edge of the button that deletes")
        // Each has the whole shape: a pill's end where the two face each other.
        assertClose(PAGE, pixels[delete.left + CORNER, delete.top + CORNER], "the corner between the two")
        // Apart there is no one edge: the room between the buttons and around them is the page's.
        val between = (cancel.right + delete.left) / 2
        assertClose(PAGE, pixels[between, middle], "between the buttons")
        assertClose(PAGE, pixels[between, cancel.top - px(ROOM_ABOVE) + 1], "along the top of the room they keep")
    }

    /** The group draws the one edge only where its colours have one: without, a button's own edge is its own. */
    @Test
    fun in_a_group_without_an_edge_a_button_keeps_its_own() = runComposeUiTest {
        setContent {
            OnAPage {
                PantrixButtonGroup(
                    buttons = listOf(
                        GroupButton("Plain", {}, tagKey = "plain"),
                        GroupButton("Edged", {}, colors = PAINT, tagKey = "edged"),
                        GroupButton("Plain", {}, tagKey = "other")
                    ),
                    colors = FILLED,
                    tagKey = GROUP
                )
            }
        }
        val pixels = page()
        val edged = onPage(button("edged"))
        val other = onPage(button("other"))
        assertClose(EDGE, pixels[edged.left + px(CLEAR_OF_THE_LABEL), edged.top + 1], "the edged button's own edge")
        assertClose(FILL, pixels[other.left + px(CLEAR_OF_THE_LABEL), other.top + 1], "a button without one")
    }

    /** In [TOLD_APART], which tells the disabled content's colour from a disabled text's and a pointed edge's. */
    @Test
    fun the_edge_and_the_lines_of_a_disabled_group_are_in_the_disabled_colour() = runComposeUiTest {
        setContent { OnAPage(colors = TOLD_APART) { Clipboard(enabled = false) } }
        val pixels = page()
        val paste = onPage(button("paste"))
        val clear = paste.left + px(CLEAR_OF_THE_LABEL)
        val disabled = TOLD_APART.disabledContent
        assertClose(disabled, pixels[clear, paste.top + 1], "the edge")
        assertClose(disabled, pixels[paste.left + 1, (paste.top + paste.bottom) / 2], "the line")
    }

    @Test
    fun the_group_takes_the_shape_the_gap_and_the_line_it_is_given() = runComposeUiTest {
        setContent {
            OnAPage {
                Column {
                    Clipboard(colors = FILLED, style = ButtonGroupStyle(ShapeRole.Small, WIDE_LINE), group = "small")
                    Clipboard(colors = FILLED, shape = WEDGE, group = "wedge")
                    Clipboard(attached = false, colors = FILLED, shape = WEDGE, group = "wedges")
                    Clipboard(attached = false, style = ButtonGroupStyle(gap = WIDE_GAP), group = "apart")
                }
            }
        }
        val pixels = page()
        val copy = onPage(button("copy", "small"))
        val paste = onPage(button("paste", "small"))
        // Inside a corner of 4dp, and outside a pill's.
        assertClose(FILL, pixels[copy.left + px(IN_A_SMALL_CORNER), copy.top + px(IN_A_SMALL_CORNER)], "the corner")
        val middle = (paste.top + paste.bottom) / 2
        assertClose(ON_THE_FILL, pixels[paste.left + px(WIDE_LINE) - 1, middle], "the line's far side")
        // A shape without corners of its own is cut around the whole group.
        val first = onPage(button("copy", "wedge"))
        val last = onPage(iconButton("more", "wedge"))
        assertClose(PAGE, pixels[first.left + CORNER, first.bottom - 1 - CORNER], "what the wedge leaves out")
        assertClose(FILL, pixels[last.right - 1 - 2 * CORNER, last.top + CORNER], "what the wedge keeps")
        // One wedge over the group, and not one on every button: low in the last button's near side is inside it.
        val low = pixels[last.left + px(CLEAR_OF_THE_LABEL), last.top + last.height * LOWER / TENTHS]
        assertClose(FILL, low, "low at the last button's start")
        // Apart, each button has the shape whole: its own wedge, which one wedge over the group would cut into.
        val own = onPage(button("copy", "wedges"))
        val kept = pixels[own.left + own.width * NEAR_THE_END / TENTHS, own.top + own.height * LOW_DOWN / TENTHS]
        assertClose(FILL, kept, "low down near the end of the first button's own wedge")
        val apart = parts("apart").map { bounds(it) }
        assertEquals(WIDE_GAP, apart[1].left - apart[0].right)
    }

    @Test
    fun an_icon_before_a_label_is_the_button_s_icon_size_and_says_nothing() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixButtonGroup(
                    buttons = listOf(GroupButton("Paste", {}, icon = PantrixIcons.Check, tagKey = "paste")),
                    tagKey = GROUP
                )
            }
        }
        val icon = onNodeWithTag("ButtonGroup_$GROUP.Button_paste", useUnmergedTree = true)
            .onChildren()
            .filterToOne(hiddenFromScreenReaders)
            .let { bounds(it) }
        val label = bounds(onNodeWithText("Paste", useUnmergedTree = true))
        assertEquals(ICON to ICON, icon.width to icon.height)
        assertTrue(icon.right <= label.left, "the icon is before the label")
    }

    @Test
    fun a_group_without_buttons_draws_nothing_and_takes_no_room() = runComposeUiTest {
        setContent {
            TestTheme { Box(Modifier.testTag("around")) { PantrixButtonGroup(emptyList(), tagKey = GROUP) } }
        }
        onNodeWithTag("ButtonGroup_$GROUP").assertDoesNotExist()
        val around = bounds(onNodeWithTag("around"))
        assertEquals(0.dp to 0.dp, around.width to around.height)
    }

    @Test
    fun buttons_with_the_same_values_are_equal_and_say_what_they_are() {
        val press = {}
        val icon = PantrixIcons.Check
        val button = GroupButton("Copy", press, icon, false, true, ButtonVariant.Soft, PAINT, tagKey = "copy")
        val same = GroupButton("Copy", press, icon, false, true, ButtonVariant.Soft, PAINT, tagKey = "copy")
        assertEquals(button, same)
        assertEquals(button.hashCode(), same.hashCode())
        listOf(
            GroupButton("Cut", press, PantrixIcons.Check, false, true, ButtonVariant.Soft, PAINT, tagKey = "copy"),
            GroupButton("Copy", {}, PantrixIcons.Check, false, true, ButtonVariant.Soft, PAINT, tagKey = "copy"),
            GroupButton("Copy", press, PantrixIcons.Plus, false, true, ButtonVariant.Soft, PAINT, tagKey = "copy"),
            GroupButton("Copy", press, PantrixIcons.Check, true, true, ButtonVariant.Soft, PAINT, tagKey = "copy"),
            GroupButton("Copy", press, PantrixIcons.Check, false, false, ButtonVariant.Soft, PAINT, tagKey = "copy"),
            GroupButton("Copy", press, PantrixIcons.Check, false, true, ButtonVariant.Solid, PAINT, tagKey = "copy"),
            GroupButton("Copy", press, PantrixIcons.Check, false, true, ButtonVariant.Soft, OWN, tagKey = "copy"),
            GroupButton("Copy", press, PantrixIcons.Check, false, true, ButtonVariant.Soft, PAINT, tagKey = "cut")
        ).forEach { other -> assertNotEquals(button, other) }
        assertNotEquals<Any>(button, "Copy")
        assertNull(button.contentDescription)
        val described = GroupButton("+", press, contentDescription = "Add a row", tagKey = "add")
        assertEquals("Add a row", described.contentDescription)
        assertNotEquals(described, GroupButton("+", press, tagKey = "add"))
        assertEquals(
            "GroupButton(text=Copy, icon=${PantrixIcons.Check}, contentDescription=null, enabled=false, " +
                "loading=true, variant=Soft, colors=$PAINT, tagKey=copy)",
            button.toString()
        )
        // An icon alone has no label and never loads, and is told apart by what it is said to do.
        val more = GroupButton(PantrixIcons.MoreHorizontal, "More", press, tagKey = "more")
        assertEquals(more, GroupButton(PantrixIcons.MoreHorizontal, "More", press, tagKey = "more"))
        assertNotEquals(more, GroupButton(PantrixIcons.MoreHorizontal, "Menu", press, tagKey = "more"))
        assertEquals(listOf<Any?>(null, false, true), listOf(more.text, more.loading, more.enabled))
    }

    private fun ComposeUiTest.button(
        key: String,
        group: String = GROUP
    ): SemanticsNodeInteraction = onNodeWithTag("ButtonGroup_$group.Button_$key")

    private fun ComposeUiTest.iconButton(
        key: String,
        group: String = GROUP
    ): SemanticsNodeInteraction = onNodeWithTag("ButtonGroup_$group.IconButton_$key")

    /** The three buttons of the clipboard in [group], in order. */
    private fun ComposeUiTest.parts(group: String = GROUP): List<SemanticsNodeInteraction> =
        listOf(button("copy", group), button("paste", group), iconButton("more", group))

    private fun bounds(node: SemanticsNodeInteraction): DpRect = node.getUnclippedBoundsInRoot()

    /** The page as it is drawn, with what is on it and the room around that. */
    private fun ComposeUiTest.page(): PixelMap = onNodeWithTag(PAGE_TAG).captureToImage().toPixelMap()

    /** Where [node] is in the page's image, in pixels. */
    private fun ComposeUiTest.onPage(node: SemanticsNodeInteraction): IntRect {
        val page = bounds(onNodeWithTag(PAGE_TAG))
        val part = bounds(node)
        return IntRect(
            left = px(part.left - page.left),
            top = px(part.top - page.top),
            right = px(part.right - page.left),
            bottom = px(part.bottom - page.top)
        )
    }

    /** The colour the text [text] is drawn in. */
    private fun ComposeUiTest.colorOfText(text: String): Color =
        onNodeWithText(text, useUnmergedTree = true).textLayout().layoutInput.style.color

    private fun assertNear(
        expected: Dp,
        actual: Dp,
        what: String
    ) {
        assertTrue(abs(expected.value - actual.value) <= 1f, "$what is $actual, not $expected")
    }

    /**
     * A button's label is a text Android lays out its own way: a line that is cut says whether it was given an
     * ellipsis. In a room too narrow, the long label gives way inside its button, and says that it was cut.
     */
    @Test
    @Config(qualifiers = QUALIFIERS)
    fun a_label_too_long_for_its_share_ends_in_an_ellipsis_and_a_short_one_is_whole() = runComposeUiTest {
        setContent {
            PantrixTheme(darkTheme = false) {
                Box(Modifier.width(NARROWER)) {
                    PantrixButtonGroup(
                        buttons = listOf(
                            GroupButton(text = "OK", onClick = {}, tagKey = "ok"),
                            GroupButton(text = LONG, onClick = {}, tagKey = "long")
                        ),
                        tagKey = "actions"
                    )
                }
            }
        }
        val button = onNodeWithTag("ButtonGroup_actions.Button_long").getUnclippedBoundsInRoot()
        val label = onNodeWithText(LONG, useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue(label.right <= button.right, "the label is $label in the button $button")
        val short = onNodeWithTag("ButtonGroup_actions.Button_ok").getUnclippedBoundsInRoot()
        assertEquals(NARROWER, button.right - short.left)
        val long = layoutOf(LONG)
        assertEquals(1, long.lineCount)
        assertTrue(long.isLineEllipsized(0), "the long label is cut and does not say so")
        assertTrue(!layoutOf("OK").hasVisualOverflow, "the short label is cut")
    }

    /** The label [text] as it was laid out. */
    private fun ComposeUiTest.layoutOf(text: String): TextLayoutResult {
        val results = mutableListOf<TextLayoutResult>()
        onNodeWithText(text, useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
        return results.single()
    }
}

/** How many pixels [dp] is on the page the colours are read from. */
private fun px(dp: Dp): Int = (dp.value * MAGNIFIED).roundToInt()

/** Copy, paste and more: two labels and an icon alone, in the group `ButtonGroup_`[group]. */
@Composable
private fun Clipboard(
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Outline,
    orientation: Orientation = Orientation.Horizontal,
    attached: Boolean = true,
    equalWidth: Boolean = false,
    enabled: Boolean = true,
    style: ButtonGroupStyle? = null,
    shape: Shape? = null,
    colors: ButtonColors? = null,
    group: String = GROUP
) {
    val buttons = listOf(
        GroupButton("Copy", {}, tagKey = "copy"),
        GroupButton("Paste", {}, tagKey = "paste"),
        GroupButton(PantrixIcons.MoreHorizontal, "More", {}, tagKey = "more")
    )
    val paint = colors ?: variant.colors()
    if (shape == null) {
        PantrixButtonGroup(
            buttons = buttons,
            modifier = modifier,
            variant = variant,
            orientation = orientation,
            attached = attached,
            equalWidth = equalWidth,
            enabled = enabled,
            style = style,
            colors = paint,
            tagKey = group
        )
    } else {
        PantrixButtonGroup(
            buttons = buttons,
            modifier = modifier,
            variant = variant,
            orientation = orientation,
            attached = attached,
            equalWidth = equalWidth,
            enabled = enabled,
            style = style,
            shape = shape,
            colors = paint,
            tagKey = group
        )
    }
}

/** The two actions under a dialog, a short one and a long one, sharing the width of the group `ButtonGroup_`[group]. */
@Composable
private fun Footer(
    attached: Boolean,
    group: String,
    modifier: Modifier = Modifier
) {
    PantrixButtonGroup(
        buttons = listOf(
            GroupButton("No", {}, tagKey = "no"),
            GroupButton("Delete everything", {}, variant = ButtonVariant.Destructive, tagKey = "delete")
        ),
        modifier = modifier,
        attached = attached,
        equalWidth = true,
        tagKey = group
    )
}

/**
 * A page in a colour no theme has, magnified so that a hairline covers whole pixels, with room around what is on it
 * for what is drawn outside it. The light theme's colours unless [colors] are others.
 */
@Composable
private fun OnAPage(
    colors: PantrixColors = LIGHT,
    content: @Composable () -> Unit
) {
    TestTheme(colors = colors) {
        CompositionLocalProvider(LocalDensity provides Density(MAGNIFIED)) {
            Box(Modifier.testTag(PAGE_TAG).background(PAGE).padding(MARGIN)) { content() }
        }
    }
}

private const val GROUP = "actions"
private const val PAGE_TAG = "page"

private val IS_A_BUTTON = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button)
private val DELETES = ButtonVariant.Destructive

private val LIGHT = PantrixColors.Light

/** A colour no theme has, behind the group. */
private val PAGE = Color(0xFF00C853)

/** Colours no theme has, for a fill, what is written on it and an edge: each is told from the others and the page. */
private val FILL = Color(0xFFFFE082)
private val INK = Color(0xFF212121)
private val EDGE = Color(0xFF6A1B9A)
private val PAINT = ButtonColors(container = FILL, content = INK, border = EDGE)
private val FILLED = ButtonColors(container = FILL, content = INK)

/** The line between two buttons of [FILLED], which has no edge: told by what is written on the fill. */
private val ON_THE_FILL = INK.copy(alpha = LINE_SHARE).compositeOver(FILL)
private val OWN = ButtonColors(container = Color(0xFF004D40), content = Color(0xFFFFF59D))

/** A long label twice and a short one: more than a narrow room has for them. */
private val LONG_AND_SHORT = listOf(
    GroupButton("OK", {}, tagKey = "ok"),
    GroupButton("A label far too long for the room", {}, tagKey = "first"),
    GroupButton("Another that is as long as that", {}, tagKey = "second")
)

/** Half of the triangle a rectangle's diagonal makes: it keeps the top right corner, and leaves the bottom left out. */
private val WEDGE = GenericShape { size, _ ->
    moveTo(0f, 0f)
    lineTo(size.width, 0f)
    lineTo(size.width, size.height)
    close()
}

/** The presets: a button of the medium size, its icon, the group's gap, and the touch target. */
private val BUTTON = 40.dp
private val ICON = 24.dp
private val GAP = 8.dp
private val TOUCH_TARGET = 48.dp

/** Just above the buttons, and inside the room the group keeps for a finger. */
private val ABOVE_THE_BUTTONS = 3.dp

private val WIDE = 300.dp
private val UNEVEN = 301.dp
private val NARROW = 260.dp
private val HIGH = 60.dp
private val TALL = 180.dp
private val MARGIN = 12.dp

/** What a button of 40dp keeps above itself on Android: half of what the touch target has over it. */
private val ROOM_ABOVE = 4.dp

/** The line between two buttons, as every preset has it, and a wider one and a wider gap a style can ask for. */
private val LINE = 1.dp

/** How much of what is written on a fill a line on it takes. */
private const val LINE_SHARE = 0.3f
private val WIDE_LINE = 3.dp
private val WIDE_GAP = 20.dp

/** From a button's start, past the line before it and before its label: the padding of a medium button is 16dp. */
private val CLEAR_OF_THE_LABEL = 8.dp

/** Below the edge along a button's top, and above its label. */
private val INSIDE_THE_EDGE = 4.dp

/** Where the focus ring's line is, measured out from the button: past a gap as wide as the ring, in its middle. */
private val RING = 3.dp

/** Down from the top of a column whose corners are 24dp: where the corner has curved well in from the side. */
private val IN_THE_CORNER = 6.dp

/** In from a corner by this much each way a pixel is inside a corner of 4dp and outside a pill's. */
private val IN_A_SMALL_CORNER = 2.dp

/** Two pixels in from a corner each way: outside every rounded corner there is. */
private const val CORNER = 2

/** Nine tenths of the way along and eight tenths of the way down: inside the wedge, and past a label in the middle. */
private const val NEAR_THE_END = 9
private const val LOW_DOWN = 8
private const val LOWER = 6
private const val TENTHS = 10

/** How many pixels a curved edge may be from where it is worked out to be: its outermost pixels are not its colour. */
private const val SOFT_EDGE = 3

/** How many pixels a dp is on the page the colours are read from. */
private const val MAGNIFIED = 4f

/** A type three times the size it is set in: larger than any a user can ask Android for. */
private const val LARGE_TYPE = 3f

/** Long enough for a held button to have shrunk as far as it does. */
private const val HELD_MILLIS = 300L

/** How far a held button shrinks, where its style shrinks it. */
private const val HELD_SCALE = 0.97f

private const val LONG = "A label far too long for the share of the width it has"
private val NARROWER = 240.dp

/** The window of the test, and the SDK Robolectric draws natively, as the screenshot tests have them. */
private const val QUALIFIERS = "w400dp-h800dp-mdpi"
