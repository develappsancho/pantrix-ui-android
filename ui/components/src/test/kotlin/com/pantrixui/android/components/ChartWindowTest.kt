package com.pantrixui.android.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.cartesian.Grip
import com.pantrixui.android.components.chart.cartesian.Kept
import com.pantrixui.android.components.chart.cartesian.Places
import com.pantrixui.android.components.chart.cartesian.PlacesAlong
import com.pantrixui.android.components.chart.cartesian.PlotGeometry
import com.pantrixui.android.components.chart.cartesian.PlotMetrics
import com.pantrixui.android.components.chart.cartesian.PlotWords
import com.pantrixui.android.components.chart.cartesian.Track
import com.pantrixui.android.components.chart.cartesian.ValueScale
import com.pantrixui.android.components.chart.cartesian.firstIn
import com.pantrixui.android.components.chart.cartesian.gripAt
import com.pantrixui.android.components.chart.cartesian.plotGeometry
import com.pantrixui.android.components.chart.cartesian.stretchedFor
import com.pantrixui.android.components.chart.cartesian.thinned
import com.pantrixui.android.components.chart.cartesian.widestOf
import com.pantrixui.android.components.chart.common.LEAST_WINDOW
import com.pantrixui.android.components.chart.common.WHOLE
import com.pantrixui.android.components.chart.common.about
import com.pantrixui.android.components.chart.common.endMovedBy
import com.pantrixui.android.components.chart.common.movedBy
import com.pantrixui.android.components.chart.common.share
import com.pantrixui.android.components.chart.common.showing
import com.pantrixui.android.components.chart.common.startMovedBy
import com.pantrixui.android.components.chart.common.turnedBy
import com.pantrixui.android.components.chart.common.windowOf
import com.pantrixui.android.components.chart.common.zoomedBy
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * The part of a chart's places that is in view: how it is made, looked at closer and further off, moved along the
 * places, and how a plot is laid out for it.
 */
@RunWith(RobolectricTestRunner::class)
class ChartWindowTest {
    private fun assertPart(
        from: Float,
        to: Float,
        part: ClosedFloatingPointRange<Float>?,
        what: String
    ) {
        val close = part != null && abs(part.start - from) < HAIR && abs(part.endInclusive - to) < HAIR
        assertTrue(close, "$what: $part, and not $from..$to")
    }

    private fun assertAt(
        expected: List<Float>,
        actual: List<Float>,
        what: String
    ) {
        val close = expected.size == actual.size && expected.zip(actual).all { (one, other) -> abs(one - other) < HAIR }
        assertTrue(close, "$what: $actual, and not $expected")
    }

    /** A part has its two ends in order and within the whole; an end that is no number leaves the whole. */
    @Test
    fun a_part_has_its_ends_in_order_and_within_the_whole() {
        assertPart(0.2f, 0.8f, windowOf(0.2f, 0.8f), "as it is told")
        assertPart(0.2f, 0.8f, windowOf(0.8f, 0.2f), "its ends the other way round")
        assertPart(0f, 0.5f, windowOf(-1f, 0.5f), "a start before the first place")
        assertPart(0.5f, 1f, windowOf(0.5f, 3f), "an end after the last")
        assertEquals(WHOLE, windowOf(0f, 1f), "all of it")
        assertEquals(WHOLE, windowOf(-4f, 9f), "more than all of it")
        assertEquals(WHOLE, windowOf(0.00002f, 0.99997f), "all of it but a hair")
        assertPart(0.001f, 0.999f, windowOf(0.001f, 0.999f), "all of it but a little")
        assertEquals(WHOLE, windowOf(Float.NaN, 0.5f), "a start that is no number")
        assertEquals(WHOLE, windowOf(0.3f, Float.NaN), "an end that is no number")
        assertEquals(0.6f, windowOf(0.2f, 0.8f).share, HAIR, "how much of the whole it is")
    }

    /**
     * A part that reaches an end of the whole ends there exactly, however it was come by: a hair short of the last
     * place is not the last place, and whoever asks whether there is further to go is told there is.
     */
    @Test
    fun a_part_that_reaches_an_end_of_the_whole_ends_there_exactly() {
        (1..99).forEach { hundredth ->
            val share = hundredth / 100f
            assertEquals(1f, windowOf(share, 1f).endInclusive, "from $share to the end")
            assertEquals(0f, windowOf(0f, share).start, "from the start to $share")
            assertEquals(1f, WHOLE.zoomedBy(1f / share, at = 1f).endInclusive, "$share of the whole, about its end")
            assertEquals(0f, WHOLE.zoomedBy(1f / share, at = 0f).start, "$share of the whole, about its start")
            assertEquals(1f, windowOf(0f, share).movedBy(1f).endInclusive, "$share of the whole, moved to the end")
            assertEquals(0f, windowOf(1f - share, 1f).movedBy(-1f).start, "$share of the whole, moved to the start")
            assertEquals(1f, windowOf(0.5f, 0.5f, least = share).about(1f).endInclusive, "brought to the end")
            assertEquals(1f, windowOf(0f, share).showing(0.99f, 1f).endInclusive, "shown the last place")
        }
        // And as wide as it was, to what a float keeps.
        assertEquals(0.3f, windowOf(0f, 0.3f).movedBy(1f).share, HAIR / 100)
        assertPart(0.7f, 1f, windowOf(0f, 0.3f).movedBy(1f), "three tenths, at the end")
        // A part in the middle is where it was put.
        assertPart(0.3f, 0.6f, windowOf(0f, 0.3f).movedBy(0.3f), "three tenths, in the middle")
    }

    /** A part narrower than the least is widened about its middle, and stays within the whole. */
    @Test
    fun a_part_too_narrow_is_widened_about_its_middle() {
        assertPart(0.45f, 0.55f, windowOf(0.5f, 0.5f, least = 0.1f), "a point in the middle")
        assertPart(0.25f, 0.35f, windowOf(0.29f, 0.31f, least = 0.1f), "a narrow part")
        assertPart(0f, 0.1f, windowOf(0f, 0f, least = 0.1f), "at the start")
        assertPart(0.9f, 1f, windowOf(1f, 1f, least = 0.1f), "at the end")
        assertPart(0.2f, 0.8f, windowOf(0.2f, 0.8f, least = 0.1f), "a part wide enough")
        assertEquals(LEAST_WINDOW, windowOf(0.5f, 0.5f).share, HAIR / 10, "told no least, a thousandth")
        assertEquals(WHOLE, windowOf(0.5f, 0.5f, least = 7f), "a least past the whole is the whole")
        assertEquals(0f, windowOf(0.5f, 0.5f, least = -1f).share, "a least under nought is none")
    }

    /** Looking closer keeps the place it is about where it is: as far along the part after as before. */
    @Test
    fun looking_closer_keeps_the_place_where_it_is() {
        assertPart(0.25f, 0.75f, WHOLE.zoomedBy(2f, at = 0.5f), "about the middle")
        assertPart(0f, 0.5f, WHOLE.zoomedBy(2f, at = 0f), "about the first place")
        assertPart(0.5f, 1f, WHOLE.zoomedBy(2f, at = 1f), "about the last")
        assertPart(0.1875f, 0.4375f, WHOLE.zoomedBy(4f, at = 0.25f), "about a quarter of the way")
        // A quarter of the way along 0.2..0.6 is 0.3, and a quarter of the way along 0.25..0.45 too.
        assertPart(0.25f, 0.45f, (0.2f..0.6f).zoomedBy(2f, at = 0.3f), "a part of a part")
        assertPart(0.2f, 0.4f, (0.2f..0.6f).zoomedBy(2f, at = 0.2f), "about the part's start")
        assertPart(0.4f, 0.6f, (0.2f..0.6f).zoomedBy(2f, at = 0.6f), "about the part's end")
        // A place outside the part is as good as its nearest end.
        assertPart(0.4f, 0.6f, (0.2f..0.6f).zoomedBy(2f, at = 0.9f), "about a place after the part")
        assertPart(0.2f, 0.4f, (0.2f..0.6f).zoomedBy(2f, at = 0.05f), "about a place before the part")
    }

    /** Looking further off stops at the whole, and stays within it on the way. */
    @Test
    fun looking_further_off_stops_at_the_whole() {
        assertEquals(WHOLE, (0.25f..0.75f).zoomedBy(0.5f, at = 0.5f), "twice as far off from a half")
        assertEquals(WHOLE, (0.4f..0.6f).zoomedBy(0.01f, at = 0.5f), "a hundred times as far off")
        // Closer by a half and further off by as much, about any place: a float's sliver is not a part out of view.
        listOf(0f, 0.25f, 0.3f, 0.7f, 1f).forEach { at ->
            val back = WHOLE.zoomedBy(1.5f, at).zoomedBy(1.5f, at).zoomedBy(1f / 1.5f, at).zoomedBy(1f / 1.5f, at)
            assertEquals(WHOLE, back, "in twice and out twice about $at")
        }
        assertPart(0.0005f, 0.9995f, (0.25f..0.75f).zoomedBy(0.5005f, at = 0.5f), "all but a little is a part")
        assertPart(0.1f, 0.5f, (0.1f..0.3f).zoomedBy(0.5f, at = 0.1f), "about the part's start")
        assertPart(0f, 0.4f, (0.1f..0.3f).zoomedBy(0.5f, at = 0.3f), "about its end, held at the whole's start")
        assertPart(0.6f, 1f, (0.8f..1f).zoomedBy(0.5f, at = 0.8f), "held at the whole's end")
    }

    /** Looking closer stops at the least of the whole a chart shows. */
    @Test
    fun looking_closer_stops_at_the_closest() {
        assertPart(0.475f, 0.525f, WHOLE.zoomedBy(100f, at = 0.5f, least = 0.05f), "no closer than a twentieth")
        assertPart(0.25f, 0.75f, WHOLE.zoomedBy(2f, at = 0.5f, least = 0.05f), "not yet there")
        assertPart(0f, 0.5f, (0f..0.5f).zoomedBy(2f, at = 0.25f, least = 0.5f), "already there")
        assertEquals(LEAST_WINDOW, WHOLE.zoomedBy(1e9f, at = 0.5f).share, HAIR / 10, "told no least, a thousandth")
        // A least past the whole is the whole, and one under nought is none.
        assertEquals(WHOLE, (0.25f..0.75f).zoomedBy(2f, at = 0.5f, least = 7f), "a least of seven wholes")
        assertPart(0.5f, 0.5f, (0.25f..0.75f).zoomedBy(1e12f, at = 0.5f, least = -3f), "a least under nought")
    }

    /** A part of no width is looked at from further off about its one place, and stays a part of numbers. */
    @Test
    fun a_part_of_no_width_stays_where_it_is() {
        val point = windowOf(0.5f, 0.5f, least = 0f)
        assertEquals(0f, point.share)
        assertPart(0.5f, 0.5f, point.zoomedBy(0.5f, at = 0.5f, least = 0f), "from further off")
        assertPart(0.5f, 0.5f, point.zoomedBy(2f, at = 0.5f, least = 0f), "closer")
        // Given a least, it is widened about its middle.
        assertPart(0.45f, 0.55f, point.zoomedBy(1f, at = 0.5f, least = 0.1f), "with a least")
    }

    /** A factor that is none, or a place that is no number, changes nothing. */
    @Test
    fun a_factor_that_is_none_changes_nothing() {
        val part = 0.2f..0.6f
        assertSame(part, part.zoomedBy(0f, at = 0.4f), "by nought")
        assertSame(part, part.zoomedBy(-2f, at = 0.4f), "by less than nought")
        assertSame(part, part.zoomedBy(Float.NaN, at = 0.4f), "by no number")
        assertSame(part, part.zoomedBy(Float.POSITIVE_INFINITY, at = 0.4f), "by no end")
        assertSame(part, part.zoomedBy(2f, at = Float.NaN), "about no place")
        assertPart(0.2f, 0.6f, part.zoomedBy(1f, at = 0.4f), "by one")
    }

    /** A part moves along the places as wide as it was, and no further than their ends. */
    @Test
    fun a_part_moves_along_no_further_than_the_ends() {
        val part = 0.2f..0.5f
        assertPart(0.3f, 0.6f, part.movedBy(0.1f), "onwards")
        assertPart(0.1f, 0.4f, part.movedBy(-0.1f), "back")
        assertPart(0f, 0.3f, part.movedBy(-0.5f), "back past the start")
        assertPart(0.7f, 1f, part.movedBy(1f), "onwards past the end")
        assertSame(part, part.movedBy(Float.NaN), "by no number")
        assertEquals(WHOLE, WHOLE.movedBy(0.3f), "the whole has nowhere to go")
    }

    /** A part moves as little as shows a stretch of the places: not at all where the stretch is in it. */
    @Test
    fun a_part_moves_as_little_as_shows_a_stretch() {
        val part = 0.2f..0.5f
        assertSame(part, part.showing(0.3f, 0.4f), "a stretch in it")
        assertSame(part, part.showing(0.2f, 0.5f), "a stretch as long as it is, where it is")
        assertPart(0.1f, 0.4f, part.showing(0.1f, 0.15f), "a stretch before it")
        assertPart(0.15f, 0.45f, part.showing(0.15f, 0.25f), "a stretch that starts before it")
        assertPart(0.4f, 0.7f, part.showing(0.6f, 0.7f), "a stretch after it")
        assertPart(0.25f, 0.55f, part.showing(0.45f, 0.55f), "a stretch that ends after it")
        // A stretch longer than the part is shown from its start.
        assertPart(0f, 0.3f, part.showing(0f, 0.9f), "a longer stretch around it")
        assertPart(0.3f, 0.6f, part.showing(0.3f, 0.9f), "a longer stretch that starts in it")
    }

    /**
     * A wheel held with the key that looks closer looks closer by a turn away from the reader, about the place
     * under the pointer, and further off by a turn towards them: by no more than three notches at once.
     */
    @Test
    fun a_wheel_with_the_key_looks_closer_and_further_off() {
        // A notch is a fifth closer: five sixths of the whole.
        assertPart(1f / 12f, 11f / 12f, WHOLE.turnedBy(0f, -1f, at = 0.5f, zooming = true), "a notch away")
        assertPart(0f, 5f / 6f, WHOLE.turnedBy(0f, -1f, at = 0f, zooming = true), "a notch away, at the start")
        assertPart(0.2f, 0.8f, (0.25f..0.75f).turnedBy(0f, 1f, at = 0.5f, zooming = true), "a notch towards the reader")
        val most = WHOLE.turnedBy(0f, -3f, at = 0.5f, zooming = true)
        assertEquals(1f / 1.728f, most?.share ?: 0f, HAIR, "three notches")
        assertEquals(most, WHOLE.turnedBy(0f, -40f, at = 0.5f, zooming = true), "a flick is three notches")
        val furthest = (0.25f..0.75f).turnedBy(0f, 40f, at = 0.5f, zooming = true)
        assertPart(0.068f, 0.932f, furthest, "and no more the other way: 1.728 times as far off")
        assertEquals(WHOLE, (0.25f..0.75f).turnedBy(0f, 3f, at = 0.5f, zooming = true, least = 1f), "to the whole")
        val closest = (0.4f..0.6f).turnedBy(0f, -3f, at = 0.5f, zooming = true, least = 0.15f)
        assertPart(0.425f, 0.575f, closest, "no closer than the least")
        // With the key, a turn along the places as well as away still looks closer.
        assertPart(1f / 12f, 11f / 12f, WHOLE.turnedBy(5f, -1f, at = 0.5f, zooming = true), "a turn both ways")
    }

    /**
     * A wheel turned along the places moves a part that is in view along them, a fifth of itself a notch. Any
     * other turn is none of the chart's.
     */
    @Test
    fun a_wheel_turned_along_the_places_moves_the_part_in_view() {
        val part = 0.2f..0.6f
        assertPart(0.28f, 0.68f, part.turnedBy(1f, 0f, at = 0.4f, zooming = false), "a notch onwards")
        assertPart(0.12f, 0.52f, part.turnedBy(-1f, 0f, at = 0.4f, zooming = false), "a notch back")
        assertPart(0.44f, 0.84f, part.turnedBy(30f, 0f, at = 0.4f, zooming = false), "a flick is three notches")
        assertPart(0.28f, 0.68f, part.turnedBy(1f, 0.5f, at = 0.4f, zooming = false), "more along than not")
        assertPart(0.28f, 0.68f, part.turnedBy(1f, 0f, at = 0.4f, zooming = true), "with the key, and no turn away")
        assertNull(part.turnedBy(1f, 1f, at = 0.4f, zooming = false), "as much down the page as along")
        assertNull(part.turnedBy(0.5f, -1f, at = 0.4f, zooming = false), "more up the page than along")
        assertNull(part.turnedBy(0f, 1f, at = 0.4f, zooming = false), "down the page, with no key")
        assertNull(part.turnedBy(0f, 0f, at = 0.4f, zooming = true), "no turn at all")
        assertNull(WHOLE.turnedBy(1f, 0f, at = 0.4f, zooming = false), "along a chart that shows all its places")
        assertNull(WHOLE.turnedBy(0f, -1f, at = 0.4f, zooming = false), "away, with no key")
    }

    /** An end of a part is moved by itself: the other stays, and the two come no nearer than the least. */
    @Test
    fun an_end_of_a_part_is_moved_by_itself() {
        val part = 0.2f..0.6f
        assertPart(0.3f, 0.6f, part.startMovedBy(0.1f, least = 0.05f), "the start onwards")
        assertPart(0.1f, 0.6f, part.startMovedBy(-0.1f, least = 0.05f), "the start back")
        assertPart(0f, 0.6f, part.startMovedBy(-0.9f, least = 0.05f), "the start back past the first place")
        assertPart(0.55f, 0.6f, part.startMovedBy(0.9f, least = 0.05f), "the start up to the end, less the least")
        assertPart(0.2f, 0.7f, part.endMovedBy(0.1f, least = 0.05f), "the end onwards")
        assertPart(0.2f, 0.5f, part.endMovedBy(-0.1f, least = 0.05f), "the end back")
        assertPart(0.2f, 1f, part.endMovedBy(0.9f, least = 0.05f), "the end past the last place")
        assertPart(0.2f, 0.25f, part.endMovedBy(-0.9f, least = 0.05f), "the end down to the start, plus the least")
        assertSame(part, part.startMovedBy(Float.NaN), "the start by no number")
        assertSame(part, part.endMovedBy(Float.NaN), "the end by no number")
        // Both ends back at the whole's are the whole itself: nothing is out of view.
        assertEquals(WHOLE, (0.2f..1f).startMovedBy(-0.5f), "the start back to the first place")
        assertEquals(WHOLE, (0f..0.6f).endMovedBy(0.5f), "the end on to the last")
        // A hair short of them, the same: and a little short of them, a part still.
        assertEquals(WHOLE, (0.2f..1f).startMovedBy(-0.19998f), "the start a hair from the first place")
        assertEquals(WHOLE, (0f..0.6f).endMovedBy(0.39998f), "the end a hair from the last")
        assertPart(0.001f, 1f, (0.2f..1f).startMovedBy(-0.199f), "the start a little from the first place")
        assertTrue((0.2f..1f).startMovedBy(-0.199f) != WHOLE && (0f..0.6f).endMovedBy(0.399f) != WHOLE)
        assertPart(0f, 0.001f, (0f..0.6f).endMovedBy(-0.9f), "told no least, a thousandth")
        assertPart(0.599f, 0.6f, (0f..0.6f).startMovedBy(0.9f), "and the same for the start")
        // A least that the part is already narrower than is kept all the same.
        assertPart(0.1f, 0.6f, (0.5f..0.6f).startMovedBy(0.05f, least = 0.5f), "a part narrower than the least")
        assertPart(0.5f, 1f, (0.5f..0.6f).endMovedBy(0.05f, least = 0.9f), "and by its end, no further than the last")
    }

    /** A part is brought to a place: its middle there, or as near as the first place and the last let it. */
    @Test
    fun a_part_is_brought_to_a_place() {
        val part = 0.2f..0.4f
        assertPart(0.6f, 0.8f, part.about(0.7f), "about a place after it")
        assertPart(0f, 0.2f, part.about(0.05f), "about a place near the start")
        assertPart(0.8f, 1f, part.about(0.99f), "about a place near the end")
        assertPart(0.2f, 0.4f, part.about(0.3f), "about its own middle")
    }

    /**
     * A pointer on the navigator takes hold of an end of the part where it is near one, of the part elsewhere in
     * it, and of nothing outside it. A part that is narrow can still be taken by its middle.
     */
    @Test
    fun a_pointer_takes_hold_of_an_end_or_of_the_part() {
        assertEquals(Grip.Start, gripAt(0.21f, start = 0.2f, end = 0.6f, reach = 0.03f), "just inside the start")
        assertEquals(Grip.Start, gripAt(0.18f, start = 0.2f, end = 0.6f, reach = 0.03f), "just outside it")
        assertEquals(Grip.End, gripAt(0.58f, start = 0.2f, end = 0.6f, reach = 0.03f), "just inside the end")
        assertEquals(Grip.End, gripAt(0.625f, start = 0.2f, end = 0.6f, reach = 0.03f), "just outside it")
        assertEquals(Grip.Part, gripAt(0.4f, start = 0.2f, end = 0.6f, reach = 0.03f), "the middle")
        assertEquals(Grip.Part, gripAt(0.24f, start = 0.2f, end = 0.6f, reach = 0.03f), "past the start's reach")
        assertNull(gripAt(0.1f, start = 0.2f, end = 0.6f, reach = 0.03f), "before the part")
        assertNull(gripAt(0.7f, start = 0.2f, end = 0.6f, reach = 0.03f), "after it")
        // A part of 0.03: an end is taken within a third of it inside, 0.01, and within the reach outside.
        assertEquals(Grip.Part, gripAt(0.515f, start = 0.5f, end = 0.53f, reach = 0.05f), "a narrow part's middle")
        assertEquals(Grip.Start, gripAt(0.505f, start = 0.5f, end = 0.53f, reach = 0.05f), "its start, inside")
        assertEquals(Grip.Start, gripAt(0.509f, start = 0.5f, end = 0.53f, reach = 0.05f), "a third of it inside")
        assertEquals(Grip.Part, gripAt(0.511f, start = 0.5f, end = 0.53f, reach = 0.05f), "and just past a third")
        assertEquals(Grip.End, gripAt(0.525f, start = 0.5f, end = 0.53f, reach = 0.05f), "its end, inside")
        assertEquals(Grip.Start, gripAt(0.46f, start = 0.5f, end = 0.53f, reach = 0.05f), "its start, outside")
        assertEquals(Grip.End, gripAt(0.57f, start = 0.5f, end = 0.53f, reach = 0.05f), "its end, outside")
        // Halfway between two ends that are both in reach, the start.
        assertEquals(Grip.Start, gripAt(0.5f, start = 0.5f, end = 0.5f, reach = 0.05f), "a part of no width")
    }

    /** The navigator's strip has the first place at its start, which is its right in a language read from there. */
    @Test
    fun a_strip_has_the_first_place_at_its_start() {
        val strip = Track(left = 40f, right = 440f, rtl = false)
        assertEquals(400f, strip.wide)
        assertEquals(listOf(40f, 140f, 440f), listOf(0f, 0.25f, 1f).map(strip::x))
        assertEquals(listOf(0f, 0.25f, 1f), listOf(40f, 140f, 440f).map(strip::share))
        assertEquals(listOf(0f, 1f), listOf(0f, 900f).map(strip::share), "a point past the strip's ends")
        val turned = Track(left = 40f, right = 440f, rtl = true)
        assertEquals(listOf(440f, 340f, 40f), listOf(0f, 0.25f, 1f).map(turned::x))
        assertEquals(listOf(0f, 0.25f, 1f), listOf(440f, 340f, 40f).map(turned::share))
        assertEquals(0f, Track(left = 40f, right = 40f, rtl = false).share(40f), "a strip of no width")
    }

    /**
     * A line of more points than it is told is thinned to the first, the highest, the lowest and the last of each
     * column of pixels, in the order they came in: what it covers stays, and most of its points go.
     */
    @Test
    fun a_line_of_many_points_keeps_four_to_a_column() {
        // Three columns: five points in the first, one in the second, three in the third.
        val points = listOf(
            Offset(0.1f, 50f),
            Offset(0.3f, 10f),
            Offset(0.5f, 90f),
            Offset(0.7f, 40f),
            Offset(0.9f, 60f),
            Offset(1.5f, 20f),
            Offset(2.1f, 30f),
            Offset(2.4f, 30f),
            Offset(2.8f, 70f)
        )
        val few = thinned(points, most = 4) { it }
        assertEquals(listOf(0, 1, 2, 4, 5, 6, 8).map(points::get), few)
        assertSame(points, thinned(points, most = 9) { it }, "no more points than it is told")
        assertEquals(points.take(2), thinned(points.take(2), most = 1) { it }, "two points of one column")
        assertEquals(emptyList(), thinned(emptyList<Offset>(), most = 0) { it })
        // The highest before the lowest, or after it: in the order they came in.
        val falling = listOf(50f, 90f, 10f, 40f, 45f).mapIndexed { index, y -> Offset(0.1f + index / 10f, y) }
        assertEquals(listOf(0, 1, 2, 4).map(falling::get), thinned(falling, most = 1) { it })
        // Ten thousand points across a hundred pixels: four hundred at the most, the first and the last among them,
        // and the highest and the lowest of them all.
        val many = List(10_000) { Offset(it / 100f, ((it * 7919) % 1000).toFloat()) }
        val kept = thinned(many, most = 200) { it }
        assertTrue(kept.size <= 400, "kept ${kept.size} of ten thousand")
        assertEquals(many.first(), kept.first())
        assertEquals(many.last(), kept.last())
        assertEquals(many.minOf { it.y }, kept.minOf { it.y })
        assertEquals(many.maxOf { it.y }, kept.maxOf { it.y })
        assertEquals(kept.sortedBy { it.x }, kept, "in the order they came in")
    }

    /** What is kept is made once for a key, and anew for another. */
    @Test
    fun what_is_kept_is_made_once_for_a_key() {
        var made = 0
        val kept = Kept<String>()

        fun of(key: Any): String = kept.of(key) { "made ${++made}" }
        assertEquals("made 1", of(listOf(1, 2)))
        assertEquals("made 1", of(listOf(1, 2)), "the same key again")
        assertEquals("made 2", of(listOf(1, 3)), "another key")
        assertEquals("made 2", of(listOf(1, 3)))
        assertEquals("made 3", of(listOf(1, 2)), "the first key, after another")
        assertEquals(3, made)
    }

    /** The first of a row of things that something holds of is found by halving. */
    @Test
    fun the_first_that_holds_is_found_by_halving() {
        assertEquals(0, firstIn(0) { true })
        assertEquals(0, firstIn(5) { true })
        assertEquals(5, firstIn(5) { false })
        (0..9).forEach { first -> assertEquals(first, firstIn(9) { it >= first }.coerceAtMost(9)) }
        var asked = 0
        assertEquals(700_000, firstIn(1_000_000) { asked++ >= 0 && it >= 700_000 })
        assertTrue(asked <= 21, "a million halved in $asked askings")
    }

    /** The places in view are the first to the last of those between the plot's sides: none, where none is. */
    @Test
    fun the_places_in_view_run_from_the_first_to_the_last() {
        assertEquals(0..4, plotOf(places = 5).seen)
        assertEquals(1..3, plotOf(places = 5, window = 0.25f..0.75f).seen)
        assertEquals(1..3, plotOf(places = 5, window = 0.25f..0.75f, rtl = true).seen)
        assertEquals(0..1, plotOf(places = 5, window = 0f..0.25f).seen)
        assertEquals(3..4, plotOf(places = 5, window = 0.75f..1f, rtl = true).seen)
        assertEquals(2..3, plotOf(places = 4, window = 0.5f..1f, banded = true).seen)
        // Between two places, none: a part a tenth of the way wide, between the first place and the second.
        assertTrue(plotOf(places = 3, window = 0.2f..0.3f).seen.isEmpty(), "no place in view")
        assertTrue(plotOf(places = 0).seen.isEmpty(), "no places at all")
        assertEquals(0..0, plotOf(places = 1).seen)
        val time = PlacesAlong(listOf(0.0, 10_000.0, 40_000.0), { _, _, _ -> emptyList() })
        assertEquals(0..1, plotOf(places = 3, window = 0f..0.5f, time = time).seen)
        assertEquals(2..2, plotOf(places = 3, window = 0.5f..1f, rtl = true, time = time).seen)
    }

    /**
     * What is drawn is what is in view and two places more at each side, so that a line goes on past the plot's
     * sides as it would with all its points: all the places, in a chart that shows them all.
     */
    @Test
    fun what_is_drawn_is_what_is_in_view_and_two_places_past_it() {
        assertEquals(0..4, plotOf(places = 5).inSight)
        assertEquals(0..40, plotOf(places = 41).inSight)
        assertEquals(14..22, plotOf(places = 41, window = 0.4f..0.5f).inSight, "the places 16 to 20 in view")
        assertEquals(14..22, plotOf(places = 41, window = 0.4f..0.5f, rtl = true).inSight, "and from the right")
        assertEquals(0..6, plotOf(places = 41, window = 0f..0.1f).inSight, "none before the first")
        assertEquals(34..40, plotOf(places = 41, window = 0.9f..1f).inSight, "none after the last")
        // Between two places, with none in view: the two at each side all the same, for the line between them.
        assertEquals(0..2, plotOf(places = 3, window = 0.2f..0.3f).inSight)
        assertEquals(19..22, plotOf(places = 41, window = 0.51f..0.52f).inSight, "between the places 20 and 21")
        assertTrue(plotOf(places = 0).inSight.isEmpty(), "no places at all")
    }

    /** Where a chart's places stand is worked out as it is asked for, and not kept. */
    @Test
    fun where_the_places_stand_is_worked_out_as_it_is_asked() {
        var asked = 0
        val places = Places(1_000_000) {
            asked++
            it * 2f
        }
        assertEquals(1_000_000, places.size)
        assertEquals(0, asked, "a million places worked out for nobody")
        assertEquals(10f, places[5])
        assertEquals(1, asked)
        assertFailsWith<IndexOutOfBoundsException> { places[-1] }
        assertFailsWith<IndexOutOfBoundsException> { places[1_000_000] }
        assertNull(places.getOrNull(1_000_000))
        assertEquals(listOf(0f, 2f, 4f), Places(3) { it * 2f }.toList())
        // A plot of a hundred thousand places with a thousandth of them in view measures a few dozen names.
        var measured = 0
        val plot = plotOf(places = 100_000, window = 0.5f..0.501f, labels = true) { text ->
            measured++
            IntSize(text.length * 6, 10)
        }
        assertEquals(50_000..50_099, plot.seen)
        // A hundred places four apart, their names thirty-six wide and turned: a line and a gap across their slant
        // are twenty, and every fifth is written. The first in view, at the plot's very side, has no room to reach
        // down to the left and is left out.
        assertEquals((50_010..50_095 step 5).map { "P$it" }, plot.placeLabels.map { it.text })
        assertTrue(measured < 64, "$measured names measured")
    }

    /** The widest of a few names is the widest; of many, the widest of the longest of them. */
    @Test
    fun the_widest_of_many_names_is_found_among_the_longest() {
        var measured = 0
        val measure: (String) -> IntSize = { text ->
            measured++
            IntSize(text.length * 6, 10)
        }
        assertEquals(30, widestOf(listOf("a", "abcde", "abc"), measure))
        assertEquals(3, measured)
        measured = 0
        // The longest are not the first in the list: the names of five letters come before those of six.
        assertEquals(36, widestOf(List(100_000) { "P$it" }, measure), "six letters, six pixels each")
        assertEquals(32, measured, "the names measured of a hundred thousand")
        measured = 0
        widestOf(List(256) { "n$it" }, measure)
        assertEquals(256, measured, "the names measured of 256")
        measured = 0
        widestOf(List(257) { "n$it" }, measure)
        assertEquals(32, measured, "the names measured of 257")
        measured = 0
        assertEquals(18, widestOf(List(300) { "abc" }, measure), "names that are all the same")
        assertEquals(1, measured, "the same name measured again and again")
        // A name a letter shorter than the longest is measured too, and different names rather than the same again.
        val byLetters: (String) -> IntSize = { text -> IntSize(text.length + 9 * text.count { it == 'W' }, 10) }
        assertEquals(30, widestOf(List(300) { "iiii" } + "WWW", byLetters), "three wide letters among narrow fours")
        assertEquals(4, widestOf(List(300) { "iiii" } + "WW", byLetters), "two letters shorter is not measured")
    }

    /** The moment nearest a pointer is found by halving, from the left and from the right, and of two the earlier. */
    @Test
    fun the_nearest_moment_is_found_from_either_side() {
        val time = PlacesAlong(listOf(0.0, 10_000.0, 40_000.0), { _, _, _ -> emptyList() })
        val plot = plotOf(places = 3, time = time)
        assertAt(listOf(0f, 100f, 400f), plot.xs, "the moments")
        val along = listOf(-9f, 0f, 50f, 51f, 100f, 250f, 251f, 900f)
        assertEquals(listOf(0, 0, 0, 1, 1, 1, 2, 2), along.map(plot::nearest))
        val turned = plotOf(places = 3, rtl = true, time = time)
        assertAt(listOf(400f, 300f, 0f), turned.xs, "the moments from the right")
        val back = listOf(-9f, 149f, 150f, 300f, 349f, 350f, 400f, 900f)
        assertEquals(listOf(2, 2, 1, 1, 1, 0, 0, 0), back.map(turned::nearest))
        val one = plotOf(places = 1, time = PlacesAlong(listOf(5.0), { _, _, _ -> emptyList() }))
        assertEquals(0, one.nearest(123f))
    }

    /**
     * A plot four hundred wide and two hundred tall of [places] places, with the part [window] of them in view and
     * nothing written beside it; under it the places, where [labels] says so, in a writing of six pixels to a letter
     * and ten to a line, four from the plot.
     */
    @Suppress("LongParameterList") // A test's one place to lay a plot out, with what each test says of it.
    private fun plotOf(
        places: Int,
        window: ClosedFloatingPointRange<Float> = WHOLE,
        banded: Boolean = false,
        rtl: Boolean = false,
        labels: Boolean = false,
        time: PlacesAlong? = null,
        valueLabels: Boolean = false,
        measure: (String) -> IntSize = { text -> IntSize(text.length * 6, 10) }
    ): PlotGeometry = plotGeometry(
        size = IntSize(400, 200),
        words = PlotWords(
            places = List(places) { "P$it" },
            placeLabels = labels,
            valueLabels = valueLabels,
            banded = banded,
            along = time,
            window = window
        ),
        metrics = PlotMetrics(labelGap = 4f, tickSpacing = 40f, reach = 0f),
        rtl = rtl,
        measure = measure,
        scale = { ValueScale(0.0, 400.0, 100.0, listOf(0.0, 100.0, 200.0, 300.0, 400.0)) },
        write = { _, value -> value.toInt().toString() }
    )

    /** A chart that shows all its places lays them out in its plot, and cuts nothing. */
    @Test
    fun all_the_places_fill_the_plot() {
        val plot = plotOf(places = 5)
        assertFalse(plot.windowed, "a chart that shows all its places is cut at its sides")
        assertEquals(plot.plot, plot.whole)
        assertAt(listOf(0f, 100f, 200f, 300f, 400f), plot.xs, "the places")
        assertAt(listOf(0f, 100f, 200f, 300f, 400f), plot.placeMarks, "the lines at the places")
        assertEquals(0.25f, plot.shareAt(100f), HAIR)
        val rect = Rect(10f, 0f, 410f, 200f)
        assertEquals(rect, rect.stretchedFor(WHOLE, rtl = false))
        assertEquals(rect, rect.stretchedFor(WHOLE, rtl = true))
        assertEquals(rect, rect.stretchedFor(0.5f..0.5f, rtl = false), "a part of no width has no plot of its own")
    }

    /**
     * A part of the places fills the plot: the places before it and after it stand past the plot's sides, where
     * they are not in view, and the lines at the places are drawn at those that are.
     */
    @Test
    fun a_part_in_view_fills_the_plot() {
        val plot = plotOf(places = 5, window = 0.25f..0.75f)
        assertTrue(plot.windowed, "a part in view is not cut at the plot's sides")
        assertEquals(Rect(0f, 0f, 400f, 200f), plot.plot)
        assertEquals(Rect(-200f, 0f, 600f, 200f), plot.whole)
        assertAt(listOf(-200f, 0f, 200f, 400f, 600f), plot.xs, "the places")
        assertAt(listOf(0f, 200f, 400f), plot.placeMarks, "the lines at the places in view")
        assertEquals(listOf(false, true, true, true, false), plot.xs.map(plot::inView))
        assertEquals(200f, plot.band, HAIR, "from a place to the next")
        assertEquals(listOf(0.25f, 0.5f, 0.75f), listOf(0f, 200f, 400f).map(plot::shareAt))
        assertEquals(2, plot.nearest(170f), "the place under a pointer")
        // A part at the start, and one at the end.
        assertAt(listOf(0f, 400f, 800f, 1200f, 1600f), plotOf(5, window = 0f..0.25f).xs, "the first quarter")
        assertAt(listOf(-1200f, -800f, -400f, 0f, 400f), plotOf(5, window = 0.75f..1f).xs, "the last quarter")
        // In view to half a pixel: a place a hair past the plot's side is still at it.
        assertTrue(plot.inView(-0.4f) && plot.inView(400.4f) && !plot.inView(-0.6f) && !plot.inView(400.6f))
    }

    /** In a language read from the right the first place stands at the right, in view or out of it. */
    @Test
    fun a_part_in_view_fills_the_plot_from_the_right() {
        val plot = plotOf(places = 5, window = 0.25f..0.75f, rtl = true)
        assertEquals(Rect(-200f, 0f, 600f, 200f), plot.whole)
        assertAt(listOf(600f, 400f, 200f, 0f, -200f), plot.xs, "the places")
        assertAt(listOf(400f, 200f, 0f), plot.placeMarks, "the lines at the places in view")
        assertEquals(listOf(0.25f, 0.5f, 0.75f), listOf(400f, 200f, 0f).map(plot::shareAt))
        val first = plotOf(places = 5, window = 0f..0.5f, rtl = true)
        assertEquals(Rect(-400f, 0f, 400f, 200f), first.whole, "the first half: the first place at the plot's right")
        assertAt(listOf(400f, 200f, 0f, -200f, -400f), first.xs, "the places of the first half")
        val last = plotOf(places = 5, window = 0.5f..1f, rtl = true)
        assertEquals(Rect(0f, 0f, 800f, 200f), last.whole, "the last half: the last place at the plot's left")
    }

    /** Places with bands keep their bands: a band of the part in view is as much wider as the part is narrower. */
    @Test
    fun bands_are_as_much_wider_as_the_part_is_narrower() {
        val plot = plotOf(places = 4, window = 0.5f..1f, banded = true)
        assertEquals(Rect(-400f, 0f, 400f, 200f), plot.whole)
        assertAt(listOf(-300f, -100f, 100f, 300f), plot.xs, "the middles of the bands")
        assertEquals(200f, plot.band, HAIR)
        assertAt(listOf(100f, 300f), plot.placeMarks, "the bands in view")
        assertEquals(Rect(0f, 0f, 200f, 200f), plot.strip(2), "the strip of a place in view")
        assertEquals(Rect(200f, 0f, 400f, 200f), plot.bandAt(3), "the band of a place in view")
        // A band half in view: its place is in view, and its strip ends at the plot's side.
        val half = plotOf(places = 4, window = 0.375f..0.875f, banded = true)
        assertAt(listOf(-200f, 0f, 200f, 400f), half.xs, "the middles of the bands, half a band on")
        assertEquals(Rect(0f, 0f, 100f, 200f), half.strip(1), "the strip of a band that is half in view")
    }

    /**
     * Under the plot the places in view are written, each under where it stands: the same ones wherever the part
     * in view is moved to, so that a name does not come and go as the chart is moved along.
     */
    @Test
    fun the_places_in_view_are_written_under_the_plot() {
        val plot = plotOf(places = 5, window = 0.25f..0.75f, labels = true)
        assertEquals(listOf("P1", "P2", "P3"), plot.placeLabels.map { it.text })
        // Twelve wide, each with its middle under its place, and moved in where it would stand out of the box.
        assertAt(listOf(0f, 194f, 388f), plot.placeLabels.map { it.x }, "where they are written")
        assertEquals(listOf("P0", "P1", "P2", "P3", "P4"), plotOf(5, labels = true).placeLabels.map { it.text })
        // All forty-one are ten apart and turned: every second has room, and the first and the last, moved in, for
        // which the second and the last but one give way. Looked at closer, a tenth of them are a hundred apart, and
        // each is written, flat.
        val all = listOf("P0") + (4..36 step 2).map { "P$it" } + "P40"
        assertEquals(all, plotOf(places = 41, labels = true).placeLabels.map { it.text }, "every second of them all")
        val closer = plotOf(places = 41, window = 0.1f..0.2f, labels = true).placeLabels.map { it.text }
        assertEquals(listOf("P4", "P5", "P6", "P7", "P8"), closer, "every one of a tenth of them")
    }

    /**
     * Where the places in view do not all have room, every so many of ALL the places is written: the same ones
     * wherever the part in view is moved to, so that a name does not come and go as the chart is moved along.
     */
    @Test
    fun the_same_places_are_written_wherever_the_part_is_moved_to() {
        // Four hundred and one places, ten apart once a tenth of them is in view; their names are turned, and need
        // twenty across their slant, so every second has room: those whose number two goes into. The one at the
        // plot's very side has no room to reach down to the left.
        val part = plotOf(places = 401, window = 0.1f..0.2f, labels = true).placeLabels.map { it.text }
        assertEquals((42..78 step 2).map { "P$it" }, part, "the places 40 to 80 in view")
        val moved = plotOf(places = 401, window = 0.1025f..0.2025f, labels = true).placeLabels.map { it.text }
        assertEquals((44..80 step 2).map { "P$it" }, moved, "a place on: the places 41 to 81 in view")
    }

    /**
     * A chart whose places are moments shows a part of its time: the moments stand where their times are along
     * all of it, a moment is found by it, and the axis is marked for the time that is in view.
     */
    @Test
    fun a_part_of_the_time_fills_the_plot() {
        val asked = mutableListOf<Pair<Long, Long>>()
        val time = PlacesAlong(listOf(0.0, 10_000.0, 40_000.0), { from, to, _ ->
            asked += from.toLong() to to.toLong()
            emptyList()
        })
        val plot = plotOf(places = 3, window = 0f..0.5f, time = time)
        assertEquals(Rect(0f, 0f, 800f, 200f), plot.whole)
        assertAt(listOf(0f, 200f, 800f), plot.xs, "the moments")
        assertEquals(listOf(0L to 20_000L), asked, "the time the marks are asked for")
        assertEquals(400f, plot.xOf(20_000L) ?: 0f, HAIR, "a moment at the plot's end")
        assertEquals(600f, plot.xOf(30_000L) ?: 0f, HAIR, "a moment out of view has its place past the plot")
        assertNull(plot.xOf(40_001L), "a moment after the last")
        assertEquals(200f, plot.band, HAIR, "the nearest two moments apart")
        // From the right, the later half.
        asked.clear()
        val later = plotOf(places = 3, window = 0.5f..1f, rtl = true, time = time)
        assertAt(listOf(800f, 600f, 0f), later.xs, "the moments from the right")
        assertEquals(listOf(20_000L to 40_000L), asked, "the time in view from the right")
        assertEquals(200f, later.xOf(30_000L) ?: 0f, HAIR)
        // With the values written beside it the plot does not begin at the box's side, and the time in view is the
        // same: it is read from the plot's own sides.
        asked.clear()
        val beside = plotOf(places = 3, window = 0f..0.5f, time = time, valueLabels = true)
        assertTrue(beside.plot.left > 0f, "the values take no room beside the plot")
        assertEquals(listOf(0L to 20_000L), asked, "the time in view of a plot with its values written")
        asked.clear()
        plotOf(places = 3, window = 0.5f..1f, rtl = true, time = time, valueLabels = true)
        assertEquals(listOf(20_000L to 40_000L), asked, "and from the right")
    }

    private companion object {
        /** Floats are told apart by more than this. */
        const val HAIR = 1e-3f
    }
}
