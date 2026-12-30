package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.listitem.ListItemDivider
import com.pantrixui.android.components.data.listitem.ListItemSize
import com.pantrixui.android.components.data.listitem.ListItemStyle
import com.pantrixui.android.components.data.listitem.PantrixListItem
import com.pantrixui.android.components.data.tag.PantrixTag
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.a11y.PantrixPlatform
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.testing.RecordingAnalytics
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A list's row: as tall as each platform's list for the lines it has, read as one node in the order its lines stand,
 * pressed as one target and reported by its key, selected where it says so, and parted from the next by the line it
 * draws.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ListItemTest {
    /** One, two and three lines: Android's least heights, a pressed row never under the touch target. */
    @Test
    fun a_row_is_as_tall_as_android_s_list_for_the_lines_it_has() = runComposeUiTest {
        setContent {
            TestTheme {
                Column(Modifier.width(WIDTH)) {
                    PantrixListItem("One", tagKey = "one")
                    PantrixListItem("Two", supportingText = "Under it", tagKey = "two")
                    PantrixListItem("Three", overline = "Over it", supportingText = "Under it", tagKey = "three")
                }
            }
        }
        val style = ListItemStyle.preset.medium
        assertEquals(style.oneLineHeight.value, height("ListItem_one").value, HALF_A_PIXEL, "one line")
        assertEquals(style.twoLineHeight.value, height("ListItem_two").value, HALF_A_PIXEL, "two")
        assertEquals(style.threeLineHeight.value, height("ListItem_three").value, HALF_A_PIXEL, "three")
    }

    /**
     * Each size is its step's least height for a row of one line, which is read and not pressed; a row of two lines is
     * at least its step's, and taller where its two lines need more.
     */
    @Test
    fun a_row_is_as_tall_as_the_step_of_its_size() = runComposeUiTest {
        setContent {
            TestTheme {
                Column(Modifier.width(WIDTH)) {
                    ListItemSize.entries.forEach { size ->
                        PantrixListItem("One", size = size, tagKey = "one_${size.ordinal}")
                        PantrixListItem("Two", supportingText = "Under it", size = size, tagKey = "two_${size.ordinal}")
                    }
                }
            }
        }
        val style = ListItemStyle.preset
        listOf(
            ListItemSize.ExtraSmall to style.extraSmall,
            ListItemSize.Small to style.small,
            ListItemSize.Medium to style.medium,
            ListItemSize.Large to style.large
        ).forEach { (size, step) ->
            val one = height("ListItem_one_${size.ordinal}").value
            assertEquals(step.oneLineHeight.value, one, HALF_A_PIXEL, "one line, $size")
            val two = height("ListItem_two_${size.ordinal}").value
            assertTrue(two >= step.twoLineHeight.value - HALF_A_PIXEL, "two lines, $size")
        }
    }

    /** A pressed row of a step lower than Android's touch target is as tall as the target. */
    @Test
    fun a_pressed_row_of_a_low_step_is_as_tall_as_the_touch_target() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixListItem("One", onClick = {}, size = ListItemSize.ExtraSmall, tagKey = "low")
            }
        }
        val target = PantrixPlatform.of().minTouchTarget
        assertEquals(target.value, height("ListItem_low").value, HALF_A_PIXEL)
    }

    @Test
    fun a_screen_reader_hears_the_overline_the_title_the_trailing_text_and_the_supporting_text() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixListItem(
                    "Ayşe",
                    overline = "Today",
                    supportingText = "The plan for Monday",
                    trailingText = "12:40",
                    tagKey = "mail"
                )
            }
        }
        val texts = onNodeWithTag("ListItem_mail").fetchSemanticsNode().config[SemanticsProperties.Text]
        assertEquals(listOf("Today", "Ayşe", "12:40", "The plan for Monday"), texts.map { it.text })
    }

    @Test
    fun a_press_is_reported_by_the_row_s_key_and_a_row_that_cannot_be_pressed_takes_none() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        var pressed = 0
        setContent {
            TestTheme(analytics = analytics) {
                Column {
                    PantrixListItem("Inbox", onClick = { pressed++ }, tagKey = "inbox")
                    PantrixListItem("Drafts", onClick = { pressed++ }, enabled = false, tagKey = "drafts")
                    PantrixListItem("Read", tagKey = "read")
                }
            }
        }
        onNodeWithTag("ListItem_inbox").performClick()
        onNodeWithTag("ListItem_drafts").performClick()
        assertEquals(1, pressed)
        val events = analytics.eventsOf("ListItem")
        assertEquals(listOf("click" to "ListItem_inbox"), events.map { it.action to it.testTag })
        assertTrue(events.single().props.isEmpty(), "the row's words are never reported")
        val read = onNodeWithTag("ListItem_read").fetchSemanticsNode().config
        assertNull(read.getOrNull(SemanticsActions.OnClick), "a row read and not pressed")
    }

    @Test
    fun a_selected_row_says_so_and_one_that_is_not_says_nothing() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixListItem("Open", selected = true, onClick = {}, tagKey = "open")
                    PantrixListItem("Other", onClick = {}, tagKey = "other")
                }
            }
        }
        assertEquals(true, onNodeWithTag("ListItem_open").fetchSemanticsNode().config[SemanticsProperties.Selected])
        val other = onNodeWithTag("ListItem_other").fetchSemanticsNode().config
        assertNull(other.getOrNull(SemanticsProperties.Selected), "a row that is not chosen")
    }

    /** The trailing text ends the title's line, on its baseline; the title takes the rest and wraps there. */
    @Test
    fun the_trailing_text_ends_the_title_s_line_on_its_baseline() = runComposeUiTest {
        setContent {
            TestTheme {
                Box(Modifier.width(WIDTH)) {
                    PantrixListItem("Ayşe", supportingText = "The plan", trailingText = "12:40", tagKey = "mail")
                }
            }
        }
        val row = bounds("ListItem_mail")
        val title = textBounds("Ayşe")
        val time = textBounds("12:40")
        val padding = dp(ListItemStyle.preset.horizontalPadding)
        assertEquals(row.right - padding, time.right, HALF_A_PIXEL, "at the row's end")
        val titleBaseline = onNodeWithText("Ayşe", useUnmergedTree = true).textLayout().firstBaseline + title.top
        val timeBaseline = onNodeWithText("12:40", useUnmergedTree = true).textLayout().firstBaseline + time.top
        // A row places its children on whole pixels: the two baselines are a pixel apart at the most.
        assertEquals(titleBaseline, timeBaseline, ONE_PIXEL, "on the title's baseline")
    }

    /** What leads a row of two lines stands in its middle; of three, at its top. */
    @Test
    fun what_leads_a_row_stands_in_its_middle_and_at_the_top_of_a_row_of_three() = runComposeUiTest {
        setContent {
            TestTheme {
                Column(Modifier.width(WIDTH)) {
                    PantrixListItem("Two", supportingText = "Under", leading = { Square("two") }, tagKey = "two")
                    PantrixListItem(
                        "Three",
                        overline = "Over",
                        supportingText = "Under",
                        leading = { Square("three") },
                        tagKey = "three"
                    )
                }
            }
        }
        val two = bounds("ListItem_two")
        assertEquals((two.top + two.bottom) / 2, bounds("square_two").center.y, HALF_A_PIXEL, "in the middle")
        val three = bounds("ListItem_three")
        val padding = dp(ListItemStyle.preset.verticalPadding)
        assertEquals(three.top + padding, bounds("square_three").top, HALF_A_PIXEL, "at the top")
        assertTrue(textBounds("Two").left >= bounds("square_two").right, "the text after what leads it")
    }

    /** A long supporting text is cut at the lines it is given: two unless it is told otherwise. */
    @Test
    fun a_supporting_text_is_cut_at_the_lines_it_is_given() = runComposeUiTest {
        setContent {
            TestTheme {
                Column(Modifier.width(NARROW)) {
                    PantrixListItem("Two", supportingText = LONG, tagKey = "two")
                    PantrixListItem("One", supportingText = LONG + " ", supportingMaxLines = 1, tagKey = "one")
                }
            }
        }
        assertEquals(2, onNodeWithText(LONG, useUnmergedTree = true).textLayout().lineCount)
        assertEquals(1, onNodeWithText("$LONG ", useUnmergedTree = true).textLayout().lineCount)
    }

    /**
     * A long title runs to every line it needs unless it is told otherwise; cut at one, it ends in an ellipsis and its
     * row stands as tall as a row of a short title, with a trailing text beside it as without.
     */
    @Test
    fun a_title_is_cut_at_the_lines_it_is_given() = runComposeUiTest {
        setContent {
            TestTheme {
                Column(Modifier.width(NARROW)) {
                    PantrixListItem(LONG, tagKey = "all")
                    PantrixListItem("$LONG ", headlineMaxLines = 1, tagKey = "cut")
                    PantrixListItem("$LONG  ", trailingText = "2h", headlineMaxLines = 1, tagKey = "beside")
                    PantrixListItem("Short", tagKey = "short")
                }
            }
        }
        assertTrue(onNodeWithText(LONG, useUnmergedTree = true).textLayout().lineCount > 1, "every line it needs")
        val cut = onNodeWithText("$LONG ", useUnmergedTree = true).textLayout()
        assertEquals(1, cut.lineCount)
        assertTrue(cut.isLineEllipsized(0), "the cut line ends in an ellipsis")
        assertEquals(1, onNodeWithText("$LONG  ", useUnmergedTree = true).textLayout().lineCount)
        assertEquals(height("ListItem_short"), height("ListItem_cut"))
    }

    /** The title and the supporting text are set in the types given; a colour in them is not theirs. */
    @Test
    fun the_title_and_the_supporting_text_are_set_in_the_types_given() = runComposeUiTest {
        lateinit var title: TextStyle
        setContent {
            TestTheme {
                title = PantrixTheme.typography.title.copy(color = Color.Magenta)
                PantrixListItem(
                    "Styled",
                    supportingText = "Mono",
                    headlineStyle = title,
                    supportingTextStyle = PantrixTheme.typography.code,
                    tagKey = "styled"
                )
            }
        }
        val drawn = onNodeWithText("Styled", useUnmergedTree = true).textLayout().layoutInput.style
        assertEquals(title.fontSize, drawn.fontSize)
        assertTrue(drawn.color != Color.Magenta, "the title is in the row's colour")
        val mono = onNodeWithText("Mono", useUnmergedTree = true).textLayout().layoutInput.style
        assertEquals(LIGHT_THEME.textSecondary, mono.color)
    }

    /** The trailing text is set in the supporting text's type, or in its own where one is given. */
    @Test
    fun the_trailing_text_takes_the_supporting_type_unless_given_its_own() = runComposeUiTest {
        lateinit var supporting: TextStyle
        lateinit var trailing: TextStyle
        setContent {
            TestTheme {
                supporting = PantrixTheme.typography.code
                trailing = PantrixTheme.typography.caption
                Column {
                    PantrixListItem("Same", trailingText = "9:00", supportingTextStyle = supporting, tagKey = "same")
                    PantrixListItem(
                        "Own",
                        trailingText = "9:30",
                        supportingTextStyle = supporting,
                        trailingTextStyle = trailing.copy(color = Color.Magenta),
                        tagKey = "own"
                    )
                }
            }
        }
        val same = onNodeWithText("9:00", useUnmergedTree = true).textLayout().layoutInput.style
        assertEquals(supporting.fontFamily, same.fontFamily, "the supporting type")
        assertEquals(supporting.fontSize, same.fontSize)
        val own = onNodeWithText("9:30", useUnmergedTree = true).textLayout().layoutInput.style
        assertEquals(trailing.fontSize, own.fontSize, "its own type")
        assertEquals(trailing.fontFamily, own.fontFamily)
        assertEquals(LIGHT_THEME.textSecondary, own.color, "in the row's quiet colour")
    }

    /** A title with spans keeps them. */
    @Test
    fun a_title_with_spans_keeps_them() = runComposeUiTest {
        val marked = buildAnnotatedString {
            append("Text ")
            withStyle(SpanStyle(fontWeight = FontWeight.Black)) { append("Area") }
        }
        setContent { TestTheme { PantrixListItem(marked, onClick = {}, tagKey = "found") } }
        val drawn = onNodeWithText("Text Area", useUnmergedTree = true).textLayout().layoutInput.text
        assertEquals(marked, drawn)
        assertEquals(listOf(AnnotatedString("Text Area")), listOf(AnnotatedString(drawn.text)))
    }

    /** A switch at the row's end stays a control of its own: the row's node does not take it in. */
    @Test
    fun a_control_at_the_end_stays_a_node_of_its_own() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixListItem(
                    "Wi-Fi",
                    trailing = { PantrixSwitchButton(true, {}, contentDescription = "Wi-Fi", tagKey = "wifi") },
                    tagKey = "wifi"
                )
            }
        }
        val row = onNodeWithTag("ListItem_wifi").fetchSemanticsNode()
        assertNull(row.config.getOrNull(SemanticsProperties.ToggleableState), "the row is not the switch")
        val switch = onNodeWithTag("SwitchButton_wifi").fetchSemanticsNode().config
        assertNotNull(switch.getOrNull(SemanticsProperties.ToggleableState), "the switch is a node of its own")
    }

    /** A line across the row, or one from where its text starts, the right where the layout is read from the right. */
    @Test
    fun the_line_under_a_row_runs_across_it_or_from_where_its_text_starts() = runComposeUiTest {
        setContent {
            TestTheme {
                Column(Modifier.width(WIDTH).background(LIGHT_THEME.surface)) {
                    PantrixListItem("Full", leading = { Square("a") }, divider = ListItemDivider.Full, tagKey = "full")
                    PantrixListItem("Inset", leading = { Square("b") }, divider = ListItemDivider.Inset, tagKey = "in")
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        PantrixListItem(
                            "Right",
                            leading = { Square("c") },
                            divider = ListItemDivider.Inset,
                            tagKey = "rtl"
                        )
                    }
                }
            }
        }
        val full = lineUnder("ListItem_full")
        assertEquals(0 until widthOf("ListItem_full"), full, "across the row")
        val inset = lineUnder("ListItem_in")
        val start = (textBounds("Inset").left - bounds("ListItem_in").left).toInt()
        assertEquals(start, inset.first, "from where the text starts")
        val right = lineUnder("ListItem_rtl")
        val end = (textBounds("Right").right - bounds("ListItem_rtl").left).toInt()
        assertEquals(0, right.first, "from the left")
        assertTrue(right.last in end - 1..end, "to where the text starts at the right: ${right.last}, $end")
    }

    /**
     * What leads the supporting text stands before it, from where the title starts, a small step away. Each stands in
     * the other's middle: the words beside a taller mark, and a lower mark beside the first line of the words, however
     * many they run to.
     */
    @Test
    fun what_leads_the_supporting_text_stands_before_it_in_the_middle_of_its_first_line() = runComposeUiTest {
        setContent {
            TestTheme {
                Column(Modifier.width(WIDTH)) {
                    PantrixListItem("Tall", supportingText = "By tall", supportingLeading = { Mark("tall", 40.dp) })
                    PantrixListItem("Low", supportingText = "By low", supportingLeading = { Mark("low", 6.dp) })
                    PantrixListItem("Two", supportingText = LONG, supportingLeading = { Mark("two", 6.dp) })
                }
            }
        }
        val step = dp(8.dp)
        for ((key, title) in listOf("tall" to "Tall", "low" to "Low")) {
            val mark = bounds("mark_$key")
            val text = textBounds("By $key")
            assertEquals(textBounds(title).left, mark.left, HALF_A_PIXEL, "$key, from where the title starts")
            assertEquals(mark.right + step, text.left, ONE_PIXEL, "$key, a step away")
            assertEquals(mark.center.y, text.center.y, ONE_PIXEL, "$key, in the middle")
        }
        assertEquals(textBounds("Tall").bottom, bounds("mark_tall").top, ONE_PIXEL, "a tall mark under the title")
        val layout = onNodeWithText(LONG, useUnmergedTree = true).textLayout()
        assertEquals(2, layout.lineCount)
        val firstLine = textBounds(LONG).top + (layout.getLineTop(0) + layout.getLineBottom(0)) / 2
        assertEquals(firstLine, bounds("mark_two").center.y, ONE_PIXEL, "beside the first of two lines")
    }

    /** Where the two have no room it is the words that are cut. */
    @Test
    fun the_supporting_text_is_cut_before_what_leads_it() = runComposeUiTest {
        setContent {
            TestTheme {
                Column(Modifier.width(NARROW)) {
                    PantrixListItem(
                        "Cut",
                        supportingText = LONG,
                        supportingMaxLines = 1,
                        supportingLeading = { Mark("cut", 12.dp, width = 80.dp) },
                        tagKey = "cut"
                    )
                }
            }
        }
        assertEquals(dp(80.dp), bounds("mark_cut").width, HALF_A_PIXEL, "whole")
        val end = bounds("ListItem_cut").right - dp(ListItemStyle.preset.horizontalPadding)
        assertTrue(textBounds(LONG).right <= end + ONE_PIXEL, "inside the row")
        assertTrue(onNodeWithText(LONG, useUnmergedTree = true).textLayout().hasVisualOverflow, "the words are cut")
    }

    /** A mark with no text is a line of the row too, and one that shows nothing leaves the text where it stands. */
    @Test
    fun what_leads_the_supporting_text_is_a_line_alone_and_takes_no_room_where_it_is_empty() = runComposeUiTest {
        setContent {
            TestTheme {
                Column(Modifier.width(WIDTH)) {
                    PantrixListItem("Alone", supportingLeading = { Mark("alone", 12.dp) }, tagKey = "alone")
                    PantrixListItem("Empty", supportingText = "By nothing", supportingLeading = {}, tagKey = "empty")
                    PantrixListItem("Plain", supportingText = "By itself", tagKey = "plain")
                }
            }
        }
        val two = ListItemStyle.preset.medium.twoLineHeight
        assertEquals(two.value, height("ListItem_alone").value, HALF_A_PIXEL, "as tall as a row of two lines")
        assertEquals(textBounds("Alone").bottom, bounds("mark_alone").top, ONE_PIXEL)
        assertEquals(textBounds("By itself").left, textBounds("By nothing").left, HALF_A_PIXEL)
        assertEquals(height("ListItem_plain"), height("ListItem_empty"))
    }

    /** TalkBack says words that lead the supporting text right before it, and a tag there on its own. */
    @Test
    fun a_screen_reader_hears_what_leads_the_supporting_text_before_it() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixListItem(
                    "NullPointerException",
                    trailingText = "1.2K",
                    supportingText = "CartFragment",
                    supportingLeading = { PantrixText("Back in 4.2.2") },
                    tagKey = "crash"
                )
                PantrixListItem(
                    "Budget",
                    supportingLeading = { PantrixTag("Draft", tagKey = "draft") },
                    tagKey = "file"
                )
            }
        }

        fun told(tag: String): List<String> = onNodeWithTag(tag).fetchSemanticsNode().config
            .getOrNull(SemanticsProperties.Text).orEmpty().map { it.text }
        assertEquals(listOf("NullPointerException", "1.2K", "Back in 4.2.2", "CartFragment"), told("ListItem_crash"))
        assertEquals(listOf("Budget"), told("ListItem_file"))
        assertEquals(listOf("Draft"), told("Tag_draft"), "one thing to hear by itself")
    }

    /** Where the layout is read from the right, what leads the supporting text stands at its right. */
    @Test
    fun from_the_right_what_leads_the_supporting_text_stands_at_its_right() = runComposeUiTest {
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    PantrixListItem("Title", supportingText = "Under", supportingLeading = { Mark("rtl", 12.dp) })
                }
            }
        }
        assertEquals(textBounds("Title").right, bounds("mark_rtl").right, ONE_PIXEL)
        assertEquals(bounds("mark_rtl").left - dp(8.dp), textBounds("Under").right, ONE_PIXEL)
    }

    /** The pixels of the row's last line that are not the surface: where the line under it is drawn. */
    private fun ComposeUiTest.lineUnder(tag: String): IntRange {
        val pixels = onNodeWithTag(tag).captureToImage().toPixelMap()
        val y = pixels.height - 1
        val drawn = (0 until pixels.width).filter { x -> !pixels[x, y].isCloseTo(LIGHT_THEME.surface) }
        return drawn.first()..drawn.last()
    }

    private fun ComposeUiTest.widthOf(tag: String): Int = onNodeWithTag(tag).captureToImage().width

    private fun ComposeUiTest.height(tag: String): Dp =
        with(density) { onNodeWithTag(tag).fetchSemanticsNode().size.height.toDp() }

    private fun ComposeUiTest.bounds(tag: String): Rect =
        onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    private fun ComposeUiTest.textBounds(text: String): Rect =
        onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    private fun ComposeUiTest.dp(value: Dp): Float = with(density) { value.toPx() }
}

/** A square what leads a row is, tagged `square_<key>`. */
@Composable
private fun Square(key: String) {
    Box(Modifier.size(24.dp).background(Color.Black).testTag("square_$key"))
}

/** What leads a supporting text: a block [height] tall, tagged `mark_<key>`. */
@Composable
private fun Mark(
    key: String,
    height: Dp,
    width: Dp = 20.dp
) {
    Box(Modifier.size(width, height).background(Color.Black).testTag("mark_$key"))
}

private val WIDTH = 360.dp
private val NARROW = 160.dp
private const val LONG = "A supporting text long enough to run to more lines than a narrow row has room for"
private const val HALF_A_PIXEL = 0.5f
private const val ONE_PIXEL = 1f
