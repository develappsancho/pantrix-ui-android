package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartLegendAlignment
import com.pantrixui.android.components.chart.common.ChartLegendPosition
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.metergroup.MeterItem
import com.pantrixui.android.components.chart.metergroup.MeterPart
import com.pantrixui.android.components.chart.metergroup.PantrixMeterGroup
import com.pantrixui.android.components.chart.metergroup.amount
import com.pantrixui.android.components.chart.metergroup.partsOf
import com.pantrixui.android.foundation.l10n.PantrixLocale
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * A meter group: how its items share its bar, what its legend writes and a screen reader hears, where its legend
 * stands, and, in pixels, the bar's parts, their gaps and its track.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class MeterGroupTest {
    private val colors = TOLD_APART.chart.take(3)
    private val track = TOLD_APART.divider

    /**
     * The items take their values of the bar one after the other. One that counts for nothing has no part and
     * keeps its number, and what they come to past the bar's end is cut off there.
     */
    @Test
    fun the_items_take_their_values_of_the_bar_one_after_the_other() {
        assertEquals(
            listOf(MeterPart(0, 0f, 0.25f), MeterPart(1, 0.25f, 0.75f)),
            partsOf(listOf(16.0, 32.0), max = 64.0)
        )
        assertEquals(
            listOf(MeterPart(0, 0f, 0.5f), MeterPart(2, 0.5f, 0.75f)),
            partsOf(listOf(50.0, 0.0, 25.0), max = 100.0)
        )
        // Past the bar's end: the second is cut off, and the third has no room at all.
        assertEquals(
            listOf(MeterPart(0, 0f, 0.6f), MeterPart(1, 0.6f, 1f)),
            partsOf(listOf(60.0, 70.0, 20.0), max = 100.0)
        )
        assertEquals(emptyList(), partsOf(emptyList(), max = 100.0))
        val counted = listOf<Number?>(3, 2.5, 0.5, 0, -4, null, Double.NaN, Double.POSITIVE_INFINITY)
        assertEquals(listOf(3.0, 2.5, 0.5, 0.0, 0.0, 0.0, 0.0, 0.0), counted.map { MeterItem("k", "K", it).amount })
    }

    @Test
    fun items_with_the_same_values_are_equal() {
        val item = MeterItem("apps", "Apps", 16, OWN_PURPLE)
        assertEquals(item, item)
        assertEquals(item, MeterItem("apps", "Apps", 16.0, OWN_PURPLE))
        assertEquals(item.hashCode(), MeterItem("apps", "Apps", 16L, OWN_PURPLE).hashCode())
        val others = listOf(
            MeterItem("photos", "Apps", 16, OWN_PURPLE),
            MeterItem("apps", "Photos", 16, OWN_PURPLE),
            MeterItem("apps", "Apps", 17, OWN_PURPLE),
            MeterItem("apps", "Apps", null, OWN_PURPLE),
            MeterItem("apps", "Apps", 16)
        )
        others.forEach { other -> assertNotEquals(item, other) }
        assertEquals(others.size + 1, (others + item).map { it.hashCode() }.toSet().size, "two of them hash alike")
        assertNotEquals<Any>(item, "apps")
        assertEquals("MeterItem(key=apps, name=Apps, value=16)", item.toString())
    }

    /**
     * The legend writes each item's name with its value after it, as the group's format writes it or as a number in
     * the theme's language; an item with no value has its name alone. Its entries are no switches.
     */
    @Test
    fun the_legend_writes_each_item_with_its_value() = runComposeUiTest {
        var format by mutableStateOf<((Double) -> String)?>({ "${it.toInt()} GB" })
        var locale by mutableStateOf(PantrixLocale.English)
        val items = listOf(
            MeterItem("apps", "Apps", 1600.5),
            MeterItem("photos", "Photos", 24),
            MeterItem("none", "None", null)
        )
        setContent {
            TestTheme(locale = locale) { Storage(items = items, max = 6400, format = format) }
        }
        assertEquals(listOf("Apps: 1600 GB", "Photos: 24 GB", "None"), textsUnder(METER))
        format = null
        waitForIdle()
        assertEquals(listOf("Apps: 1,600.5", "Photos: 24", "None"), textsUnder(METER))
        locale = PantrixLocale.Turkish
        waitForIdle()
        assertEquals(listOf("Apps: 1.600,5", "Photos: 24", "None"), textsUnder(METER))
        // An entry is no switch: a press on it does nothing, and it has no state to say.
        onNodeWithTag("$METER.Legend_apps").performClick()
        waitForIdle()
        val entry = onNodeWithTag("$METER.Legend_apps", useUnmergedTree = true).fetchSemanticsNode().config
        assertTrue(SemanticsProperties.ToggleableState !in entry, "a meter's legend has no switches")
        assertEquals(listOf("Apps: 1.600,5", "Photos: 24", "None"), textsUnder(METER))
    }

    /**
     * To a screen reader the bar is a picture with the group's description; with no legend to say the items, the
     * bar says them too.
     */
    @Test
    fun the_bar_is_a_picture_that_says_the_items_where_no_legend_does() = runComposeUiTest {
        var legend by mutableStateOf<ChartLegend?>(ChartLegend())
        var description by mutableStateOf<String?>("Storage")
        setContent { TestTheme { Storage(legend = legend, description = description) } }
        assertEquals("Storage", saidOf(BAR))
        assertEquals(Role.Image, onNodeWithTag(BAR).fetchSemanticsNode().config[SemanticsProperties.Role])
        legend = null
        waitForIdle()
        assertEquals("Storage: Apps: 16, Photos: 32", saidOf(BAR))
        onNodeWithTag("$METER.Legend_apps").assertDoesNotExist()
        description = null
        waitForIdle()
        assertEquals("Chart: Apps: 16, Photos: 32", saidOf(BAR))
    }

    /**
     * The legend stands under the bar, a gap from it, or above it where it is asked to be at the top or at the
     * start; the bar is as wide as the group and as tall as the style says.
     */
    @Test
    fun the_legend_stands_under_the_bar_or_above_it() = runComposeUiTest {
        var position by mutableStateOf(ChartLegendPosition.Bottom)
        setContent { TestTheme { Storage(legend = ChartLegend(position = position)) } }
        ChartLegendPosition.entries.forEach { next ->
            position = next
            waitForIdle()
            val bar = boundsOf(BAR)
            val entry = boundsOf("$METER.Legend_apps")
            assertEquals(listOf(0.dp, WIDE, 8.dp), listOf(bar.left, bar.right, bar.bottom - bar.top), "the bar, $next")
            if (next == ChartLegendPosition.Top || next == ChartLegendPosition.Start) {
                assertTrue(entry.bottom <= bar.top - 8.dp, "above the bar, a gap from it, at $next: $entry, $bar")
                assertEquals(boundsOf(METER).bottom, bar.bottom, "the bar is the group's foot")
            } else {
                assertEquals(0.dp, bar.top, "the bar is the group's top, at $next")
                assertTrue(entry.top >= bar.bottom + 8.dp, "under the bar, a gap from it, at $next: $entry, $bar")
            }
        }
    }

    /** The legend's entries stand along the bar where its alignment says: in the bar's middle unless told. */
    @Test
    fun the_legend_is_aligned_along_the_bar() = runComposeUiTest {
        var alignment by mutableStateOf<ChartLegendAlignment?>(null)
        setContent {
            TestTheme { Storage(legend = alignment?.let { ChartLegend(alignment = it) } ?: ChartLegend()) }
        }

        fun room(): Pair<Dp, Dp> {
            waitForIdle()
            val first = onNodeWithTag("$METER.Legend_apps").getUnclippedBoundsInRoot()
            val last = onNodeWithTag("$METER.Legend_photos").getUnclippedBoundsInRoot()
            return first.left to WIDE - last.right
        }
        val (before, after) = room()
        assertTrue(before > 8.dp && abs((before - after).value) <= 1f, "in the middle: $before before, $after after")
        alignment = ChartLegendAlignment.Start
        assertEquals(0.dp, room().first, "from the bar's start")
        alignment = ChartLegendAlignment.End
        assertEquals(0.dp, room().second, "to the bar's end")
    }

    /** A whole of nothing is refused, and so are two items with one key. */
    @Test
    fun a_bar_of_no_length_is_refused() = runComposeUiTest {
        val refused = assertFailsWith<IllegalArgumentException> { setContent { TestTheme { Storage(max = 0) } } }
        assertTrue("${0.0}" in refused.message.orEmpty(), "the refusal says what it was given: ${refused.message}")
    }

    @Test
    fun two_items_with_one_key_are_refused() = runComposeUiTest {
        val twice = listOf(MeterItem("a", "A", 1), MeterItem("a", "B", 2))
        val refused = assertFailsWith<IllegalArgumentException> { setContent { TestTheme { Storage(items = twice) } } }
        assertTrue("[a]" in refused.message.orEmpty(), "the refusal names the key: ${refused.message}")
    }

    /**
     * Each item is drawn in the chart colour of its place, as much of the bar as its value is of the whole, from
     * where lines start. The parts lie on the bar's track, a gap from each other: the track shows between them, and
     * where no item is.
     */
    @Test
    fun each_item_takes_its_share_of_the_bar_in_its_colour() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Storage(width = 200.dp, legend = null) } }
        val drawn = bar()
        // Sixteen and thirty-two of sixty-four, on a bar 800 pixels long: a quarter, a half, and a quarter left.
        val row = drawn.height / 2
        val first = checkNotNull(drawn.columnsOf(colors[0], row))
        val second = checkNotNull(drawn.columnsOf(colors[1], row))
        assertTrue(first.first <= 4 && first.last == 195, "the first quarter, less half a gap: $first")
        // The last part has no part after it to keep a gap from: it ends where its value does, at three quarters.
        assertEquals(204..599, second, "the next half, half a gap in and then to its end")
        assertEquals(8, drawn.trackAlong(190..210), "two dp of the track between the two parts")
        assertTrue(drawn.trackAlong(600 until 800) >= 198, "and the track from there to the bar's end")
        assertEquals(32, drawn.height, "eight dp tall")
    }

    /**
     * A bar is a hundred long where nothing says how long, and a whole of less than one is a whole too, with parts
     * of less than one for its items.
     */
    @Test
    fun a_bar_is_a_hundred_long_where_nothing_says() = runComposeUiTest {
        var whole by mutableStateOf<Number?>(null)
        var value by mutableStateOf<Number>(50)
        setContent {
            ColorPage(colors = TOLD_APART) {
                Box(Modifier.width(200.dp)) {
                    val items = listOf(MeterItem("a", "A", value))
                    when (val max = whole) {
                        null -> PantrixMeterGroup(items = items, legend = null, tagKey = "storage")
                        else -> PantrixMeterGroup(items = items, max = max, legend = null, tagKey = "storage")
                    }
                }
            }
        }

        fun filled(): IntRange? = bar().let { it.columnsOf(colors[0], y = it.height / 2) }
        assertEquals(399, filled()?.last, "fifty of a hundred is half the bar")
        whole = 0.5
        value = 0.25
        waitForIdle()
        assertEquals(399, filled()?.last, "and a quarter is half of a half")
    }

    /** The legend's entry of an item is a patch of the item's colour beside its name, as of what the bar shows. */
    @Test
    fun the_legend_s_entry_has_a_patch_of_the_item_s_colour() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Storage(width = 200.dp) } }
        val entry = drawnAs("$METER.Legend_photos")
        val patch = assertNotNull(entry.boundsOf(colors[1]), "the second item's colour beside its name")
        assertTrue(abs(patch.width - 48) <= 2 && abs(patch.height - 48) <= 2, "a square of twelve dp: $patch")
    }

    /** A part narrower than the gap it keeps from the part before it has no room on the bar, and is not drawn. */
    @Test
    fun a_part_narrower_than_its_gap_is_not_drawn() = runComposeUiTest {
        val items = listOf(MeterItem("a", "A", 50), MeterItem("b", "B", 0.1))
        setContent {
            ColorPage(colors = TOLD_APART) { Storage(items = items, max = 100, width = 200.dp, legend = null) }
        }
        val drawn = bar()
        assertTrue(drawn.shows(colors[0]) && !drawn.shows(colors[1]), "the half, and nothing of the sliver after it")
    }

    /** A corner rounder than the bar is tall makes the bar's two ends half circles, and no more than that. */
    @Test
    fun a_corner_too_round_for_the_bar_is_half_its_height() = runComposeUiTest {
        val full = listOf(MeterItem("a", "A", 100))
        val style = ChartStyle(barRadius = 100.dp)
        setContent {
            ColorPage(colors = TOLD_APART) {
                Storage(items = full, max = 100, width = 200.dp, legend = null, style = style)
            }
        }
        // Thirty-two pixels tall: its ends are half circles of sixteen, which two pixels down begin some eight in.
        val top = assertNotNull(bar().columnsOf(colors[0], y = 2))
        assertTrue(top.first in 6..9 && 799 - top.last in 6..9, "the top of two half circles of 16 pixels: $top")
    }

    /** The bar's two ends are round, and a part at an end has the end's round. */
    @Test
    fun the_bar_has_round_ends() = runComposeUiTest {
        val full = listOf(MeterItem("a", "A", 50), MeterItem("b", "B", 50))
        setContent {
            ColorPage(colors = TOLD_APART) { Storage(items = full, max = 100, width = 200.dp, legend = null) }
        }
        val drawn = bar()
        assertClose(COLOR_PAGE, drawn[0, 0], "the corner at the start")
        assertClose(COLOR_PAGE, drawn[drawn.width - 1, drawn.height - 1], "the corner at the end")
        assertClose(colors[0], drawn[8, drawn.height / 2], "the first part reaches the start")
        assertClose(colors[1], drawn[drawn.width - 8, drawn.height / 2], "the last part reaches the end")
        // A full bar shows its track in the gap between its parts, and nowhere else.
        assertEquals(8, drawn.trackAlong(0 until drawn.width), "the track only between the two parts")
    }

    /**
     * An item draws in its own colour where it names one, the others keep the colours of their places; the style
     * gives the bar's height, its corners and the gap between its parts.
     */
    @Test
    fun an_item_s_own_colour_and_the_style_s_sizes_are_the_bar_s() = runComposeUiTest {
        val items = listOf(MeterItem("a", "A", 50), MeterItem("b", "B", 50, OWN_PURPLE))
        var style by mutableStateOf<ChartStyle?>(null)
        setContent {
            ColorPage(colors = TOLD_APART) {
                Storage(items = items, max = 100, width = 200.dp, legend = null, style = style)
            }
        }
        val plain = bar()
        assertClose(OWN_PURPLE, plain[600, plain.height / 2], "its own colour")
        assertClose(colors[0], plain[200, plain.height / 2], "beside the colour of the first place")
        assertEquals(8, plain.trackAlong(390..410), "two dp of the track between two parts")
        style = ChartStyle(meterHeight = 16.dp, barRadius = 0.dp, sliceGap = 0.dp)
        waitForIdle()
        val own = bar()
        assertEquals(64, own.height, "sixteen dp tall")
        assertClose(colors[0], own[0, 0], "with square corners")
        assertEquals(0, own.trackAlong(390..410), "and no gap between its parts")
    }

    /** In a language read from the right the first item stands at the right. */
    @Test
    fun the_first_item_stands_at_the_right_in_a_language_read_from_the_right() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Storage(width = 200.dp, legend = null)
                }
            }
        }
        val drawn = bar()
        val row = drawn.height / 2
        assertClose(colors[0], drawn[700, row], "the first quarter at the right")
        assertClose(colors[1], drawn[400, row], "the half before it")
        assertClose(track, drawn[100, row], "and the track at the left")
    }

    /** The tests' group: sixteen and thirty-two of a storage of sixty-four, in a box [width] wide. */
    @Composable
    private fun Storage(
        items: List<MeterItem> = listOf(MeterItem("apps", "Apps", 16), MeterItem("photos", "Photos", 32)),
        max: Number = 64,
        width: Dp = WIDE,
        format: ((Double) -> String)? = null,
        legend: ChartLegend? = ChartLegend(),
        description: String? = null,
        style: ChartStyle? = null
    ) {
        Box(Modifier.width(width)) {
            PantrixMeterGroup(
                items = items,
                max = max,
                format = format,
                legend = legend,
                description = description,
                style = style,
                tagKey = "storage"
            )
        }
    }

    private fun ComposeUiTest.bar(): PixelMap = drawnAs(BAR)

    /** How many pixels of the bar's track show along its middle row among the columns [columns]. */
    private fun PixelMap.trackAlong(columns: IntRange): Int =
        columns.count { x -> this[x, height / 2].isCloseTo(track) }

    private companion object {
        const val METER = "MeterGroup_storage"
        const val BAR = "$METER.Bar"
        val WIDE = 400.dp
    }
}
