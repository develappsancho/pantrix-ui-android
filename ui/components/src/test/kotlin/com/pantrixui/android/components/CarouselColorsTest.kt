package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.data.carousel.CarouselColors
import com.pantrixui.android.components.data.carousel.CarouselControls
import com.pantrixui.android.components.data.carousel.CarouselIndicator
import com.pantrixui.android.components.data.carousel.CarouselPlacement
import com.pantrixui.android.components.data.carousel.CarouselStyle
import com.pantrixui.android.components.data.carousel.PantrixCarousel
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * What is under a carousel's slides, as it is drawn: the dot of the slide on screen, the dots of the others, the two
 * buttons and the count. On the theme's own ground each is a colour of the theme's, on a fill they are what is
 * written on that fill, and a colour of the carousel's own goes over both. The slides are the caller's.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class CarouselColorsTest {
    /** In [TOLD_APART], where each of them is a colour no other role has. */
    @Test
    fun on_the_theme_s_ground_the_dots_the_buttons_and_the_count_are_each_the_theme_s() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Carousels(colors = null) } }
        val theme = TOLD_APART
        val unable = theme.disabledContent
        assertPainted(theme.primary.color, theme.borderStrong, theme.onSurface, unable, theme.textPrimary)
        assertDotsAreRound(ground = COLOR_PAGE)
        // A dot of the style's own size, in a room of that and the style's gap: 6dp in 16dp.
        assertDotsAreRound(ground = COLOR_PAGE, carousel = SIZED, dot = 24, room = 64)
        // Under the slides a button has no fill: around its chevron is what the carousel stands on.
        val next = drawnAs("$COUNTED.Control_next")
        assertClose(COLOR_PAGE, next[next.width / 2, 3], "a button under the slides")
        // The button that turns on points on, and the one that turns back points back.
        assertEquals(ON, drawnAs("$COUNTED.Control_next").pointOf(theme.onSurface))
        assertEquals(BACK, drawnAs("$COUNTED.Control_previous").pointOf(unable))
    }

    /**
     * A fill says what is written on it: the dot of the slide on screen, the buttons and the count are that, the
     * other dots a share of it, as a line on a fill is, and the button that cannot be pressed another share of it:
     * the theme's disabled colour is one for the theme's grounds.
     */
    @Test
    fun on_a_fill_all_of_it_is_what_is_written_on_the_fill() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { OnAFill { Carousels(colors = null) } } }
        assertPainted(WRITTEN, WRITTEN.asALine().compositeOver(FILL), WRITTEN, WRITTEN.unableOn(FILL), WRITTEN)
        assertDotsAreRound(ground = FILL)
    }

    /**
     * The focus rings are the theme's on the theme's ground, and on a fill what is written on it. The slides' ring
     * is inside their edges; a button's is a circle around the button.
     */
    @Test
    fun the_rings_are_the_theme_s_on_its_ground_and_what_is_written_on_a_fill() = runComposeUiTest {
        var filled by mutableStateOf(false)
        var round by mutableStateOf(0)
        setKeyboardContent {
            ColorPage(colors = TOLD_APART) {
                key(round) { if (filled) OnAFill { Carousels(colors = null) } else Carousels(colors = null) }
            }
        }
        val theme = TOLD_APART.focusRing
        val rings = listOf(theme, WRITTEN)
        val slides = "$DOTTED.Slides_view"
        listOf(false to theme, true to WRITTEN).forEach { (fill, ring) ->
            filled = fill
            listOf(slides to slides, COUNTED to "$COUNTED.Control_next").forEach { (stand, focus) ->
                // Composed anew, so that nothing has the focus before the one that is looked at takes it.
                round++
                waitForIdle()
                assertEquals(setOf(ring), ringOf(stand, focus, among = rings), "the ring of $focus, filled: $fill")
            }
        }
        // On the ground, where nothing else is the ring's colour: a circle around the button, and wider than it.
        filled = false
        round++
        waitForIdle()
        val button = drawnAs("$COUNTED.Control_next").width
        onNodeWithTag("$COUNTED.Control_next").requestFocus()
        waitForIdle()
        val whole = drawnAs(COUNTED)
        val drawn = assertNotNull(whole.boundsOf(theme), "a button with the focus has no ring")
        assertEquals(drawn.width, drawn.height, "the ring is as tall as it is wide")
        assertTrue(drawn.width > button, "the ring is around the button of $button pixels: ${drawn.width}")
        assertTrue(!whole[drawn.left, drawn.top].isCloseTo(theme), "the ring has a corner: it is no circle")
    }

    /**
     * A colour that is set changes its own part alone, on the theme's ground and on a fill. The buttons' colour is
     * the colour of the one that cannot be pressed too, which keeps a share of it wherever the carousel stands.
     */
    @Test
    fun a_colour_that_is_set_changes_its_own_part_and_leaves_the_others() = runComposeUiTest {
        var colors by mutableStateOf(CarouselColors(indicator = OWN_PURPLE))
        var filled by mutableStateOf(false)
        setContent {
            ColorPage(colors = TOLD_APART) { if (filled) OnAFill { Carousels(colors) } else Carousels(colors) }
        }
        val theme = TOLD_APART
        assertPainted(OWN_PURPLE, theme.borderStrong, theme.onSurface, theme.disabledContent, theme.textPrimary)
        colors = CarouselColors(indicatorTrack = OWN_TEAL)
        waitForIdle()
        assertPainted(theme.primary.color, OWN_TEAL, theme.onSurface, theme.disabledContent, theme.textPrimary)
        colors = CarouselColors(control = OWN_PINK)
        waitForIdle()
        val pink = OWN_PINK.unableOn(COLOR_PAGE)
        assertPainted(theme.primary.color, theme.borderStrong, OWN_PINK, pink, theme.textPrimary)
        filled = true
        waitForIdle()
        val share = WRITTEN.asALine().compositeOver(FILL)
        assertPainted(WRITTEN, share, OWN_PINK, OWN_PINK.unableOn(FILL), WRITTEN)
        colors = CarouselColors(indicator = OWN_PURPLE)
        waitForIdle()
        assertPainted(OWN_PURPLE, share, WRITTEN, WRITTEN.unableOn(FILL), WRITTEN)
        colors = CarouselColors(indicatorTrack = OWN_TEAL)
        waitForIdle()
        assertPainted(WRITTEN, OWN_TEAL, WRITTEN, WRITTEN.unableOn(FILL), WRITTEN)
    }

    /**
     * Over the slides the dots and the buttons stand on a fill of the carousel's own: the tone opposite the theme's
     * grounds, thinned so that the slide shows through. They are written in what reads on that fill, as on any
     * other; a colour of the carousel's own goes over that; and around them the slide is the caller's.
     */
    @Test
    fun over_the_slides_the_dots_and_the_buttons_stand_on_the_carousel_s_own_fill() = runComposeUiTest {
        var colors by mutableStateOf<CarouselColors?>(null)
        setContent { ColorPage(colors = TOLD_APART) { OverASlide(colors) } }
        val theme = TOLD_APART
        val usual = theme.onSurface.copy(alpha = OVERLAY_SHARE).compositeOver(SLIDE)
        assertOverTheSlide(usual, written = theme.textInverse)
        // A fill no role has: what reads on the carousel's usual fill is written on it still.
        colors = CarouselColors(overlay = OWN_TEAL)
        waitForIdle()
        assertOverTheSlide(OWN_TEAL, written = theme.textInverse)
        // A role's colour brings the colour the theme pairs with it.
        colors = CarouselColors(overlay = theme.primary.color)
        waitForIdle()
        assertOverTheSlide(theme.primary.color, written = theme.primary.onColor)
        colors = CarouselColors(indicator = OWN_PURPLE, indicatorTrack = OWN_AMBER, control = OWN_PINK)
        waitForIdle()
        assertOverTheSlide(usual, written = theme.textInverse, marks = listOf(OWN_PURPLE, OWN_AMBER, OWN_PINK))
    }

    /**
     * Over the slides a button's focus ring is inside the button, on its fill, in what is written there: around it,
     * the ring would be drawn on the slide, which says nothing of what reads on it.
     */
    @Test
    fun over_the_slides_a_button_s_ring_is_inside_it_in_what_is_written_on_its_fill() = runComposeUiTest {
        setKeyboardContent { ColorPage(colors = TOLD_APART) { OverASlide(colors = null) } }
        val written = TOLD_APART.textInverse
        val rings = listOf(TOLD_APART.focusRing, written)
        assertEquals(setOf(written), ringOf("$OVER.Control_next", "$OVER.Control_next", among = rings))
        assertNothingOfARingBeside("$OVER.Control_next", within = OVER, ring = written)
    }

    /**
     * Nothing beside the button tagged [button] is drawn in [ring]: 3dp before its edge, half way up, where a ring
     * around a button runs. A ring around a round button crosses the corners of the button's own square, so that it
     * is in the button's image wherever it is drawn; beside the button it is not.
     */
    private fun ComposeUiTest.assertNothingOfARingBeside(
        button: String,
        within: String,
        ring: Color
    ) {
        val whole = onNodeWithTag(within).getBoundsInRoot()
        val its = onNodeWithTag(button).getBoundsInRoot()
        val image = drawnAs(within)
        val scale = image.width / whole.width.value
        val beside = ((its.left - whole.left).value * scale).toInt() - RING_AROUND_PX
        val halfWay = (((its.top + its.bottom) / 2 - whole.top).value * scale).toInt()
        assertTrue(!image[beside, halfWay].isCloseTo(ring), "a ring is drawn around $button")
    }

    /**
     * The button that stops a carousel that turns by itself is drawn in the buttons' colour: two bars that stand
     * apart while the carousel turns, and a triangle, whose sides cross its middle, when a press lets it turn again.
     */
    @Test
    fun the_button_that_stops_the_carousel_shows_two_bars_and_then_a_triangle() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART, motion = PantrixMotion(reduceMotion = false)) {
                PantrixCarousel(
                    pageCount = SLIDES,
                    currentPage = 1,
                    onPageChange = {},
                    autoAdvanceMillis = 5_000,
                    tagKey = "moving"
                ) {
                    Box(Modifier.fillMaxWidth().height(8.dp))
                }
            }
        }
        val ink = TOLD_APART.onSurface
        val button = "Carousel_moving.Control_pause"

        fun downTheMiddle(): Int {
            val image = drawnAs(button)
            return (0 until image.height).count { y -> image[image.width / 2, y].isCloseTo(ink) }
        }
        assertEquals(setOf(ink), inkOf(button, INKS), "the button that stops the carousel")
        assertEquals(0, downTheMiddle(), "something is drawn between the two bars")
        onNodeWithTag(button).performClick()
        waitForIdle()
        assertEquals(setOf(ink), inkOf(button, INKS), "the button that lets the carousel turn again")
        assertTrue(downTheMiddle() > 0, "nothing of a triangle crosses the button's middle")
    }

    /**
     * The focus ring of the button that stops the carousel is around the button under the slides, in the theme's
     * ring colour, and inside it over them, on the carousel's own fill and in what is written there.
     */
    @Test
    fun the_stop_button_s_ring_is_around_it_under_the_slides_and_inside_it_over_them() = runComposeUiTest {
        var over by mutableStateOf(false)
        setKeyboardContent {
            ColorPage(colors = TOLD_APART, motion = PantrixMotion(reduceMotion = false)) {
                // Composed anew, so that nothing has the focus before the button takes it.
                key(over) {
                    PantrixCarousel(
                        pageCount = SLIDES,
                        currentPage = 1,
                        onPageChange = {},
                        modifier = Modifier.height(64.dp),
                        autoAdvanceMillis = 5_000,
                        style = if (over) CarouselStyle(placement = CarouselPlacement.Overlaid) else null,
                        tagKey = "moving"
                    ) { Box(Modifier.fillMaxSize().background(SLIDE)) }
                }
            }
        }
        val button = "Carousel_moving.Control_pause"
        val theme = TOLD_APART.focusRing
        val written = TOLD_APART.textInverse
        val rings = listOf(theme, written)
        assertEquals(setOf(theme), ringOf("Carousel_moving", button, among = rings), "under the slides")
        // A circle around the button is wider than the button, whose square it crosses at the corners.
        val around = assertNotNull(drawnAs("Carousel_moving").boundsOf(theme), "no ring under the slides").width
        assertTrue(around > drawnAs(button).width, "under the slides the ring is $around pixels wide, in the button")
        over = true
        waitForIdle()
        assertEquals(setOf(written), ringOf(button, button, among = rings), "over the slides")
        assertNothingOfARingBeside(button, within = "Carousel_moving", ring = written)
    }

    /**
     * Holds the carousel that stands over a slide to what it is drawn in: its dots and each button on [fill], the
     * dot of the slide on screen, the other dots and the chevrons in [marks], which are what is [written] on the
     * fill and a share of it unless they are given, and the slide around them.
     */
    private fun ComposeUiTest.assertOverTheSlide(
        fill: Color,
        written: Color,
        marks: List<Color> = listOf(written, written.asALine().compositeOver(fill), written)
    ) {
        val (current, others, control) = marks
        val dots = drawnAs("$OVER.Indicator_position")
        val drawn = List(SLIDES) { dot -> dots[dot * DOT_ROOM_PX + DOT_ROOM_PX / 2, dots.height / 2] }
        listOf(others, current, others).forEachIndexed { dot, expected ->
            assertClose(expected, drawn[dot], "over the slide, the dot of slide ${dot + 1}")
        }
        assertClose(fill, dots[DOT_ROOM_PX, 1], "the capsule between two dots")
        val whole = drawnAs(OVER)
        assertClose(SLIDE, whole[2, 2], "the slide's corner")
        // The capsule reaches a dot's gap past the dots at each side, and half of it over and under them. The
        // buttons, which have the same fill, are at the carousel's sides and not in its middle half.
        val middle = IntRect(whole.width / 4, 0, whole.width * 3 / 4, whole.height)
        val capsule = assertNotNull(whole.boundsOfAnythingBut(SLIDE, within = middle), "no capsule over the slide")
        val size = listOf(capsule.width, capsule.height)
        assertEquals(listOf(SLIDES * DOT_ROOM_PX + DOT_ROOM_PX, DOT_ROOM_PX * 3 / 2), size, "the capsule")
        assertClose(SLIDE, whole[capsule.left + 1, capsule.top + 1], "the corner of the capsule's square: it is round")
        listOf("previous", "next").forEach { side ->
            val button = drawnAs("$OVER.Control_$side")
            assertClose(fill, button[button.width / 2, 3], "the fill of the button $side")
            assertClose(SLIDE, button[1, 1], "the corner of the square of the button $side: its fill is a circle")
            // Not the other dots' share of what is written: the soft edge of a chevron passes through it. And not
            // the fill, which the button is full of.
            val among = (INKS + listOf(current, control, written)).filterNot { it == fill }
            assertEquals(setOf(control), inkOf("$OVER.Control_$side", among), "the chevron $side")
        }
    }

    /**
     * Holds the carousels on the page to what they are to be drawn in: the dot of the slide on screen, which is the
     * second of three, in [current]; the other two in [others]; the button that can be pressed in [control] and the
     * one that cannot in [unable]; and the count in [count].
     */
    private fun ComposeUiTest.assertPainted(
        current: Color,
        others: Color,
        control: Color,
        unable: Color,
        count: Color
    ) {
        val dots = drawnAs("$DOTTED.Indicator_position")
        val drawn = List(SLIDES) { dot -> dots[dot * DOT_ROOM_PX + DOT_ROOM_PX / 2, dots.height / 2] }
        listOf(others, current, others).forEachIndexed { dot, expected ->
            assertClose(expected, drawn[dot], "the dot of slide ${dot + 1}")
        }
        // Not the shares of what is written on a fill, the other dots' and the disabled button's: the soft edge of
        // anything written there passes through them.
        val among = INKS + listOf(current, control, count)
        assertEquals(setOf(control), inkOf("$COUNTED.Control_next", among), "the button that can be pressed")
        assertEquals(setOf(unable), inkOf("$COUNTED.Control_previous", among + unable), "the button at its end")
        // The share itself, and no other share whose soft edge passes through it: what most of the button is drawn in.
        assertClose(unable, drawnAs("$COUNTED.Control_previous").mostInk(), "most of the button at its end")
        assertEquals(setOf(count), inkOf("$COUNTED.Indicator_position", among), "the count")
    }

    /**
     * Each dot of [carousel] is a circle of [dot] pixels in the middle of its [room], on [ground]: as large as the
     * style's dot and no larger, and with nothing in the corners of its square. A dot of 8dp in a room of 16dp
     * where nothing else is said.
     */
    private fun ComposeUiTest.assertDotsAreRound(
        ground: Color,
        carousel: String = DOTTED,
        dot: Int = DOT_ROOM_PX / 2,
        room: Int = DOT_ROOM_PX
    ) {
        val dots = drawnAs("$carousel.Indicator_position")
        val around = (room - dot) / 2
        assertEquals(listOf(SLIDES * room, room), listOf(dots.width, dots.height), "the dots' rooms")
        repeat(SLIDES) { place ->
            val its = IntRect(place * room, 0, (place + 1) * room, room)
            val square = IntRect(its.left + around, around, its.right - around, room - around)
            assertEquals(square, dots.boundsOfAnythingBut(ground, within = its), "dot ${place + 1} of $carousel")
            assertClose(ground, dots[square.left, square.top], "the corner of the square of dot ${place + 1}")
        }
    }

    /** The colours, among [among], that the node tagged [tag] is drawn in. */
    private fun ComposeUiTest.inkOf(
        tag: String,
        among: List<Color>
    ): Set<Color> {
        val image = drawnAs(tag)
        return among.distinct().filter { image.shows(it) }.toSet()
    }
}

/**
 * A carousel of three slides on its second, with a dot for each; under it one on its first slide that counts its
 * slides and shows its buttons, the one that turns back at its end; and one whose dots are of another size.
 */
@Composable
private fun ColumnScope.Carousels(colors: CarouselColors?) {
    PantrixCarousel(
        pageCount = SLIDES,
        currentPage = 1,
        onPageChange = {},
        style = CarouselStyle(controls = CarouselControls.Never),
        colors = colors,
        tagKey = "dotted"
    ) { Box(Modifier.fillMaxWidth().height(8.dp)) }
    PantrixCarousel(
        pageCount = SLIDES,
        currentPage = 0,
        onPageChange = {},
        style = CarouselStyle(indicator = CarouselIndicator.Count, controls = CarouselControls.Always),
        colors = colors,
        tagKey = "counted"
    ) { Box(Modifier.fillMaxWidth().height(8.dp)) }
    PantrixCarousel(
        pageCount = SLIDES,
        currentPage = 1,
        onPageChange = {},
        style = CarouselStyle(indicatorSize = 6.dp, indicatorGap = 10.dp, controls = CarouselControls.Never),
        colors = colors,
        tagKey = "sized"
    ) { Box(Modifier.fillMaxWidth().height(8.dp)) }
}

/** A carousel of three slides of one colour, on its second, with its dots and its buttons over the slides. */
@Composable
private fun OverASlide(colors: CarouselColors?) {
    PantrixCarousel(
        pageCount = SLIDES,
        currentPage = 1,
        onPageChange = {},
        modifier = Modifier.height(64.dp),
        style = CarouselStyle(controls = CarouselControls.Always, placement = CarouselPlacement.Overlaid),
        colors = colors,
        tagKey = "over"
    ) { Box(Modifier.fillMaxSize().background(SLIDE)) }
}

/** A fill that is no ground of the theme's, and says what is written on it: [WRITTEN]. */
@Composable
private fun OnAFill(content: @Composable ColumnScope.() -> Unit) {
    PantrixSurface(color = FILL, contentColor = WRITTEN) { Column(content = content) }
}

private const val DOTTED = "Carousel_dotted"
private const val COUNTED = "Carousel_counted"
private const val SIZED = "Carousel_sized"
private const val OVER = "Carousel_over"
private const val SLIDES = 3

/**
 * The colour most of what is drawn here is drawn in: the one colour of a shape, and not the colours its soft edge
 * passes through. The image's corner is what it is drawn on.
 */
private fun PixelMap.mostInk(): Color {
    val ground = this[0, 0]
    val all = (0 until height).flatMap { y -> (0 until width).map { x -> this[x, y] } }
    return all.filterNot { it.isCloseTo(ground) }.groupingBy { it }.eachCount().maxBy { it.value }.key
}

/**
 * Which way the chevron drawn in [ink] points: its two lines meet at the side it points to, where what is drawn of
 * it is lower than at the side its lines end on.
 */
@Suppress("ReturnCount") // No chevron, and one whose two sides are alike, point nowhere.
private fun PixelMap.pointOf(ink: Color): String? {
    val drawn = boundsOf(ink) ?: return null
    val start = boundsOf(ink, within = IntRect(drawn.left, drawn.top, drawn.left + EDGE_PX, drawn.bottom))
    val end = boundsOf(ink, within = IntRect(drawn.right - EDGE_PX, drawn.top, drawn.right, drawn.bottom))
    if (start == null || end == null || start.height == end.height) return null
    return if (end.height < start.height) ON else BACK
}

private const val ON = "on"
private const val BACK = "back"

/** Where a ring around a button runs, counted from the button's edge: 3dp, in the colour page's pixels. */
private const val RING_AROUND_PX = 12

/** How much of a chevron's side is looked at, in the colour page's pixels. */
private const val EDGE_PX = 3

/** What a button that cannot be pressed keeps of this colour, as it is drawn on [fill]. */
private fun Color.unableOn(fill: Color): Color = copy(alpha = alpha * DISABLED_SHARE).compositeOver(fill)

/** How much of the buttons' colour one that cannot be pressed keeps, on a fill and in a colour of the carousel's. */
private const val DISABLED_SHARE = 0.38f

/** A dot of 8dp and the 8dp around it, in the colour page's pixels. */
private const val DOT_ROOM_PX = 64

private val FILL = OWN_BROWN
private val WRITTEN = OWN_AMBER

/** What a slide is filled with under the dots and the buttons: no colour of the theme's. */
private val SLIDE = OWN_ORANGE

/** How much of the tone opposite the theme's grounds the fill over the slides keeps. */
private const val OVERLAY_SHARE = 0.6f

/** What a part under the slides could be drawn in beside what it is to be: the theme's own inks and marks. */
private val INKS = listOf(
    TOLD_APART.primary.color,
    TOLD_APART.borderStrong,
    TOLD_APART.onSurface,
    TOLD_APART.textPrimary,
    TOLD_APART.textSecondary,
    TOLD_APART.disabledContent
)
