package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.LastBaseline
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.elements.badge.BadgeOverlap
import com.pantrixui.android.components.elements.badge.PantrixBadge
import com.pantrixui.android.components.elements.badge.PantrixBadgedBox
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.theme.PantrixTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * A badged box puts a badge on a corner of what it holds and takes no room for it: on the corner of the box around
 * it, or on the circle in that box, with a wide badge's round end there and the rest of it beyond. It is as large as
 * what it holds, and stands on that thing's baseline.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class BadgedBoxTest {
    @Test
    fun the_badge_s_middle_is_on_the_top_corner_where_lines_end() = runComposeUiTest {
        setContent { TestTheme { Margin { Badged(key = "corner") } } }
        val anchor = boundsOf("anchor_corner")
        assertMiddle(DpOffset(anchor.right, anchor.top), "Badge_corner")
    }

    @Test
    fun in_a_right_to_left_layout_the_badge_is_on_the_top_left_corner() = runComposeUiTest {
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Margin { Badged(key = "corner") }
                }
            }
        }
        val anchor = boundsOf("anchor_corner")
        assertMiddle(DpOffset(anchor.left, anchor.top), "Badge_corner")
    }

    @Test
    fun an_alignment_puts_the_badge_on_another_corner_or_on_an_edge() = runComposeUiTest {
        setContent {
            TestTheme {
                Margin {
                    Column { ALIGNMENTS.forEach { (name, alignment) -> Badged(key = name, alignment = alignment) } }
                }
            }
        }
        ALIGNMENTS.keys.forEach { name ->
            val anchor = boundsOf("anchor_$name")
            val middle = DpOffset((anchor.left + anchor.right) / 2, (anchor.top + anchor.bottom) / 2)
            val expected = when (name) {
                "top_start" -> DpOffset(anchor.left, anchor.top)
                "bottom_end" -> DpOffset(anchor.right, anchor.bottom)
                "bottom_start" -> DpOffset(anchor.left, anchor.bottom)
                "center_end" -> DpOffset(anchor.right, middle.y)
                "top_center" -> DpOffset(middle.x, anchor.top)
                else -> middle
            }
            assertMiddle(expected, "Badge_$name")
        }
    }

    /**
     * A round avatar's own edge is well inside the corners of the box around it: a badge on the corner hangs beside
     * the avatar. On the circle, it is where a line from the middle to the corner leaves the avatar.
     */
    @Test
    fun on_a_circle_the_badge_lies_where_the_corner_s_direction_leaves_it() = runComposeUiTest {
        setContent {
            TestTheme {
                Margin {
                    Column {
                        Badged(key = "top", overlap = BadgeOverlap.Circular)
                        Badged(key = "bottom", alignment = Alignment.BottomEnd, overlap = BadgeOverlap.Circular)
                        Badged(key = "start", alignment = Alignment.TopStart, overlap = BadgeOverlap.Circular)
                        // The middle of an edge is on the circle already.
                        Badged(key = "edge", alignment = Alignment.CenterEnd, overlap = BadgeOverlap.Circular)
                        Badged(key = "middle", alignment = Alignment.Center, overlap = BadgeOverlap.Circular)
                        // What is not square holds an ellipse.
                        Badged(key = "wide", overlap = BadgeOverlap.Circular, width = ANCHOR * 2)
                    }
                }
            }
        }
        val reach = ANCHOR / 2 / sqrt(2f)
        mapOf("top" to DpOffset(reach, -reach), "bottom" to DpOffset(reach, reach), "start" to DpOffset(-reach, -reach))
            .forEach { (name, from) ->
                val anchor = boundsOf("anchor_$name")
                val middle = DpOffset((anchor.left + anchor.right) / 2, (anchor.top + anchor.bottom) / 2)
                assertMiddle(DpOffset(middle.x + from.x, middle.y + from.y), "Badge_$name")
            }
        val edge = boundsOf("anchor_edge")
        assertMiddle(DpOffset(edge.right, (edge.top + edge.bottom) / 2), "Badge_edge")
        val whole = boundsOf("anchor_middle")
        assertMiddle(DpOffset((whole.left + whole.right) / 2, (whole.top + whole.bottom) / 2), "Badge_middle")
        val wide = boundsOf("anchor_wide")
        assertMiddle(
            DpOffset((wide.left + wide.right) / 2 + reach * 2, (wide.top + wide.bottom) / 2 - reach),
            "Badge_wide"
        )
    }

    /**
     * A count that grows covers no more of what it sits on than one digit does: the round end nearer the content
     * stays on the corner, and the rest of the pill is beyond it.
     */
    @Test
    fun a_wide_badge_has_its_round_end_on_the_corner_and_grows_away_from_the_content() = runComposeUiTest {
        setContent {
            TestTheme {
                Margin {
                    Column {
                        Badged(key = "end", count = WIDE)
                        Badged(key = "start", count = WIDE, alignment = Alignment.TopStart)
                        Badged(key = "middle", count = WIDE, alignment = Alignment.TopCenter)
                        Badged(key = "round", count = WIDE, overlap = BadgeOverlap.Circular)
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Badged(key = "rtl", count = WIDE)
                        }
                    }
                }
            }
        }
        val end = boundsOf("Badge_end")
        assertTrue(end.width > end.height * 1.5f, "the badge is $end, which is too near a circle to test with")
        val half = end.height / 2
        assertNear(boundsOf("anchor_end").right - half, end.left, "the left edge of a badge on the end corner")
        assertNear(boundsOf("anchor_start").left + half, boundsOf("Badge_start").right, "the right edge on the start")
        val middle = boundsOf("anchor_middle")
        val centred = boundsOf("Badge_middle")
        assertNear((middle.left + middle.right) / 2, (centred.left + centred.right) / 2, "the middle of a badge on top")
        // On a circle the point is further in, and the badge grows from there the same way.
        val round = boundsOf("anchor_round")
        val onCircle = (round.left + round.right) / 2 + ANCHOR / 2 / sqrt(2f)
        assertNear(onCircle - half, boundsOf("Badge_round").left, "the left edge of a badge on the circle")
        assertNear(boundsOf("anchor_rtl").left + half, boundsOf("Badge_rtl").right, "the right edge, right to left")
        // Top to bottom it is on the corner as a badge of one digit is.
        assertNear(boundsOf("anchor_end").top, (end.top + end.bottom) / 2, "the middle of the wide badge, downwards")
    }

    @Test
    fun the_box_is_as_large_as_what_it_holds_whatever_its_badge() = runComposeUiTest {
        setContent {
            TestTheme {
                Margin {
                    Column {
                        PantrixBadgedBox(badge = { PantrixBadge(count = WIDE) }, modifier = Modifier.testTag("box")) {
                            Box(Modifier.size(SMALL))
                        }
                        PantrixBadgedBox(badge = {}, modifier = Modifier.testTag("bare")) { Box(Modifier.size(SMALL)) }
                    }
                }
            }
        }
        onNodeWithTag("box").assertWidthIsEqualTo(SMALL).assertHeightIsEqualTo(SMALL)
        onNodeWithTag("bare").assertWidthIsEqualTo(SMALL).assertHeightIsEqualTo(SMALL)
    }

    /** Squeezed into what it is the badge of, a number could not be read. */
    @Test
    fun a_badge_is_as_large_as_it_is_by_itself_on_something_smaller_than_it() = runComposeUiTest {
        setContent {
            TestTheme {
                Margin {
                    Column {
                        PantrixBadge(count = WIDE, tagKey = "alone")
                        PantrixBadgedBox(badge = { PantrixBadge(count = WIDE, tagKey = "on_a_speck") }) {
                            Box(Modifier.size(2.dp))
                        }
                        // The box is given its size, and so is what it holds: its badge is not.
                        PantrixBadgedBox(
                            badge = { PantrixBadge(count = WIDE, tagKey = "in_a_speck") },
                            modifier = Modifier.padding(top = MARGIN).size(2.dp)
                        ) {
                            Box(Modifier.fillMaxSize())
                        }
                    }
                }
            }
        }
        val alone = boundsOf("Badge_alone")
        val onASpeck = boundsOf("Badge_on_a_speck")
        assertEquals(alone.width to alone.height, onASpeck.width to onASpeck.height, "the badge on something small")
        val inASpeck = boundsOf("Badge_in_a_speck")
        assertEquals(alone.width to alone.height, inASpeck.width to inASpeck.height, "the badge of a small box")
    }

    /**
     * A label with a badge stands on the line of the text beside it. A box takes its children's baselines for its own
     * unless it says which is its own, and the highest of them: a badge with a number in it, above the label, gave
     * the box its number's, and the label hung by it.
     */
    @Test
    fun the_box_stands_on_the_baseline_of_what_it_holds_and_not_on_its_badge_s() = runComposeUiTest {
        setContent {
            TestTheme {
                Margin {
                    Row {
                        PantrixText("Inbox", modifier = Modifier.alignByBaseline(), style = LARGE, tagKey = "large")
                        // Of a label of two lines it is the first that stands on the line beside it.
                        PantrixBadgedBox(badge = { PantrixBadge(count = 3) }, modifier = Modifier.alignByBaseline()) {
                            PantrixText(text = "new\nmail", style = SMALL_TYPE, tagKey = "counted")
                        }
                        // A badge of the caller's own, with a text in it.
                        PantrixBadgedBox(badge = { PantrixText(text = "!") }, modifier = Modifier.alignByBaseline()) {
                            PantrixText(text = "new", style = SMALL_TYPE, tagKey = "marked")
                        }
                    }
                }
            }
        }
        val large = onNodeWithTag("Text_large")
        val line = large.getUnclippedBoundsInRoot().top.value + large.textLayout().firstBaseline
        listOf("counted", "marked").forEach { key ->
            val small = onNodeWithTag("Text_$key")
            val baseline = small.getUnclippedBoundsInRoot().top.value + small.textLayout().firstBaseline
            assertTrue(abs(line - baseline) <= 1f, "the $key label stands at $baseline and its neighbour at $line")
        }
    }

    /** The line a text of several lines ends on is the box's too, whatever a badge under it would say. */
    @Test
    fun the_box_stands_on_the_last_baseline_of_what_it_holds_too() = runComposeUiTest {
        setContent {
            TestTheme {
                Margin {
                    Row {
                        PantrixText("Inbox", modifier = Modifier.alignBy(LastBaseline), style = LARGE, tagKey = "large")
                        PantrixBadgedBox(
                            badge = { PantrixText(text = "!") },
                            modifier = Modifier.alignBy(LastBaseline),
                            alignment = Alignment.BottomEnd
                        ) {
                            PantrixText(text = "new\nmail", style = SMALL_TYPE, tagKey = "marked")
                        }
                    }
                }
            }
        }
        val large = onNodeWithTag("Text_large")
        val small = onNodeWithTag("Text_marked")
        assertEquals(2, small.textLayout().lineCount, "the lines of the label, which has to have two to test with")
        val line = large.getUnclippedBoundsInRoot().top.value + large.textLayout().lastBaseline
        val baseline = small.getUnclippedBoundsInRoot().top.value + small.textLayout().lastBaseline
        assertTrue(abs(line - baseline) <= 1f, "the label ends on $baseline and its neighbour on $line")
    }

    /**
     * What has no text has no baseline, and a box around it has none either, whatever is written on its badge: it is
     * put at the top of its row, and not hung by its badge's text.
     */
    @Test
    fun a_box_that_holds_no_text_has_no_baseline_whatever_its_badge() = runComposeUiTest {
        setContent {
            TestTheme {
                Row(Modifier.testTag("row")) {
                    PantrixText("Inbox", modifier = Modifier.alignByBaseline(), style = LARGE)
                    PantrixBadgedBox(badge = { PantrixBadge() }, modifier = Modifier.alignByBaseline()) {
                        Box(Modifier.testTag("blank").size(SMALL))
                    }
                    PantrixBadgedBox(
                        badge = { PantrixText(text = "!") },
                        modifier = Modifier.alignByBaseline(),
                        alignment = Alignment.BottomEnd
                    ) {
                        Box(Modifier.testTag("marked").size(SMALL))
                    }
                }
            }
        }
        assertEquals(boundsOf("row").top, boundsOf("blank").top, "the top of what the box with a dot holds")
        assertEquals(boundsOf("row").top, boundsOf("marked").top, "the top of what the box with a text on it holds")
    }

    /** Of several things in the box the first is what it is the box of: its baseline is the box's. */
    @Test
    fun the_box_stands_on_the_baseline_of_the_first_thing_it_holds() = runComposeUiTest {
        setContent {
            TestTheme {
                Margin {
                    Row {
                        PantrixText("Inbox", modifier = Modifier.alignByBaseline(), style = LARGE, tagKey = "large")
                        PantrixBadgedBox(badge = { PantrixBadge() }, modifier = Modifier.alignByBaseline()) {
                            PantrixText(text = "new", style = SMALL_TYPE, tagKey = "first")
                            PantrixText(text = "new", style = LARGE, color = Color.Transparent)
                        }
                    }
                }
            }
        }
        val large = onNodeWithTag("Text_large")
        val first = onNodeWithTag("Text_first")
        val line = large.getUnclippedBoundsInRoot().top.value + large.textLayout().firstBaseline
        val baseline = first.getUnclippedBoundsInRoot().top.value + first.textLayout().firstBaseline
        assertTrue(abs(line - baseline) <= 1f, "the first label stands at $baseline and its neighbour at $line")
    }

    /** What the box is given, it gives to what it holds: a size to fill, and a room to keep to. */
    @Test
    fun the_box_hands_the_room_it_is_given_to_what_it_holds() = runComposeUiTest {
        setContent {
            TestTheme {
                Margin {
                    Column {
                        PantrixBadgedBox(badge = { PantrixBadge(tagKey = "filled") }, modifier = Modifier.size(SMALL)) {
                            Box(Modifier.testTag("fills"))
                        }
                        PantrixBadgedBox(
                            badge = { PantrixBadge(tagKey = "squeezed") },
                            modifier = Modifier.padding(top = MARGIN).width(SMALL)
                        ) {
                            Box(Modifier.testTag("too_wide").size(ANCHOR))
                        }
                    }
                }
            }
        }
        onNodeWithTag("fills").assertWidthIsEqualTo(SMALL).assertHeightIsEqualTo(SMALL)
        onNodeWithTag("too_wide").assertWidthIsEqualTo(SMALL).assertHeightIsEqualTo(ANCHOR)
        val squeezed = boundsOf("too_wide")
        assertMiddle(DpOffset(squeezed.right, squeezed.top), "Badge_squeezed")
    }

    /** A badge of the caller's own that is taller than it is wide has no round end to keep on the corner. */
    @Test
    fun a_badge_taller_than_it_is_wide_has_its_middle_on_the_corner() = runComposeUiTest {
        setContent {
            TestTheme {
                Margin {
                    PantrixBadgedBox(badge = { Box(Modifier.testTag("mark").size(8.dp, 24.dp)) }) {
                        Box(Modifier.testTag("anchor").size(ANCHOR))
                    }
                }
            }
        }
        val anchor = boundsOf("anchor")
        assertMiddle(DpOffset(anchor.right, anchor.top), "mark")
    }

    /** A parent that asks how large the box wants to be is told what its content wants. */
    @Test
    fun the_box_asks_for_the_room_its_content_asks_for() = runComposeUiTest {
        setContent {
            TestTheme {
                Margin {
                    Column {
                        Row(Modifier.testTag("as_tall").height(IntrinsicSize.Min)) { Unpadded() }
                        Row(Modifier.testTag("as_wide").width(IntrinsicSize.Min)) { Unpadded() }
                    }
                }
            }
        }
        onNodeWithTag("as_tall").assertHeightIsEqualTo(ANCHOR)
        onNodeWithTag("as_wide").assertWidthIsEqualTo(ANCHOR)
    }

    @Test
    fun a_box_with_nothing_in_it_has_no_size_and_fails_nothing() = runComposeUiTest {
        setContent {
            TestTheme {
                Margin {
                    Column {
                        PantrixBadgedBox(badge = {}, modifier = Modifier.testTag("empty")) {}
                        PantrixBadgedBox(
                            badge = { PantrixBadge(tagKey = "lone") },
                            modifier = Modifier.testTag("bare")
                        ) {}
                        // A box of no size holds a circle of no size: the badge is where the box is.
                        PantrixBadgedBox(
                            badge = { PantrixBadge(tagKey = "round") },
                            modifier = Modifier.testTag("hollow"),
                            alignment = Alignment.BottomEnd,
                            overlap = BadgeOverlap.Circular
                        ) {}
                    }
                }
            }
        }
        onNodeWithTag("empty").assertWidthIsEqualTo(0.dp).assertHeightIsEqualTo(0.dp)
        val bare = boundsOf("bare")
        assertEquals(0.dp to 0.dp, bare.width to bare.height, "the size of a box that holds only a badge")
        assertMiddle(DpOffset(bare.left, bare.top), "Badge_lone")
        val hollow = boundsOf("hollow")
        assertEquals(0.dp to 0.dp, hollow.width to hollow.height, "the size of a round box that holds only a badge")
        assertMiddle(DpOffset(hollow.left, hollow.top), "Badge_round")
    }

    /** What the box holds is laid one over the other, as in a box, and the badge goes on the corner of all of it. */
    @Test
    fun several_things_in_the_box_lie_over_one_another_and_the_badge_is_on_the_corner_of_them_all() =
        runComposeUiTest {
            setContent {
                TestTheme {
                    Margin {
                        PantrixBadgedBox(
                            badge = { PantrixBadge(tagKey = "corner") },
                            modifier = Modifier.testTag("box")
                        ) {
                            Box(Modifier.testTag("wide").size(ANCHOR, SMALL))
                            Box(Modifier.testTag("tall").size(SMALL, ANCHOR))
                        }
                    }
                }
            }
            val box = boundsOf("box")
            assertEquals(ANCHOR to ANCHOR, box.width to box.height, "the size of the box")
            assertEquals(box.left to box.top, boundsOf("wide").let { it.left to it.top }, "where the wide one is")
            assertEquals(box.left to box.top, boundsOf("tall").let { it.left to it.top }, "where the tall one is")
            assertMiddle(DpOffset(box.right, box.top), "Badge_corner")
        }

    /** The middle of the node [tag] is at [expected], to the pixel a half is rounded to. */
    private fun ComposeUiTest.assertMiddle(
        expected: DpOffset,
        tag: String
    ) {
        val bounds = boundsOf(tag)
        assertNear(expected.x, (bounds.left + bounds.right) / 2, "the middle of $tag, across")
        assertNear(expected.y, (bounds.top + bounds.bottom) / 2, "the middle of $tag, down")
    }

    private fun ComposeUiTest.boundsOf(tag: String): DpRect = onNodeWithTag(tag).getUnclippedBoundsInRoot()

    private fun assertNear(
        expected: Dp,
        actual: Dp,
        what: String
    ) {
        assertTrue(abs(expected.value - actual.value) <= 1f, "$what is at $actual, not at $expected")
    }
}

/** Room around [content], so that a badge that hangs over its box is still in the window. */
@Composable
private fun Margin(content: @Composable () -> Unit) {
    Box(Modifier.padding(MARGIN)) { content() }
}

/**
 * A box `anchor_[key]` of [width] by the anchor's height with a badge `Badge_[key]` on it: a dot, or [count], with
 * room under it for the next.
 */
@Composable
private fun Badged(
    key: String,
    count: Int? = null,
    alignment: Alignment = Alignment.TopEnd,
    overlap: BadgeOverlap = BadgeOverlap.Rectangular,
    width: Dp = ANCHOR
) {
    PantrixBadgedBox(
        badge = { PantrixBadge(count = count, maxCount = 999, tagKey = key) },
        modifier = Modifier.padding(bottom = MARGIN),
        alignment = alignment,
        overlap = overlap
    ) {
        Box(Modifier.testTag("anchor_$key").size(width, ANCHOR))
    }
}

/** A badge of three digits on a box as large as the anchor, with no room around it. */
@Composable
private fun Unpadded() {
    PantrixBadgedBox(badge = { PantrixBadge(count = WIDE, maxCount = 999) }) { Box(Modifier.size(ANCHOR)) }
}

private val ALIGNMENTS = mapOf(
    "top_start" to Alignment.TopStart,
    "bottom_end" to Alignment.BottomEnd,
    "bottom_start" to Alignment.BottomStart,
    "center_end" to Alignment.CenterEnd,
    "top_center" to Alignment.TopCenter,
    "center" to Alignment.Center
)

/** What a badge sits on in these tests: as large as an avatar. */
private val ANCHOR = 40.dp
private val SMALL = 12.dp
private val MARGIN = 32.dp

/** A count of three digits: a badge well wider than it is tall. */
private const val WIDE = 888

/** Two type roles far enough apart in size for their tops to differ where their baselines agree. */
private val LARGE
    @Composable get() = PantrixTheme.typography.headline
private val SMALL_TYPE
    @Composable get() = PantrixTheme.typography.footnote
