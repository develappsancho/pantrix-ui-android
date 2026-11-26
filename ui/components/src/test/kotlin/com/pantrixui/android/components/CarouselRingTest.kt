package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.carousel.CarouselRing
import com.pantrixui.android.components.data.carousel.CarouselStyle
import com.pantrixui.android.components.data.carousel.PantrixCarousel
import com.pantrixui.android.components.data.carousel.RING_PAGES
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.testing.advanceTimeBy
import com.pantrixui.android.testing.advanceTimeByFrame
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * A carousel whose slides go round: how the slides stand in the pager's pages, which way a ring turns to a slide,
 * and what a reader sees of it: no end to either button, a last slide that goes on to the first, and slides that
 * come in from the side they were sent from.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class CarouselRingTest {
    @Test
    fun in_a_row_a_slide_is_the_page_of_its_number_and_an_end_is_an_end() {
        val row = CarouselRing(count = 5, loop = false)
        assertFalse(row.turns)
        assertEquals(5, row.pages)
        assertEquals(listOf(0, 3, 4), listOf(0, 3, 4).map { row.slideOf(it) })
        assertEquals(listOf(3, 3, 3), listOf(row.pageOf(3), row.pageOf(3, from = 0, towards = -1), row.pageOf(3, 4, 1)))
        val beside = listOf(row.beside(4, 1), row.beside(3, 5), row.beside(0, -1), row.beside(2, -9), row.beside(1, 1))
        assertEquals(listOf(4, 4, 0, 0, 2), beside)
    }

    /** One slide has nowhere to go round to, and no slides have none: a ring of them is a row. */
    @Test
    fun a_ring_of_one_slide_or_of_none_is_a_row() {
        listOf(0, 1).forEach { count ->
            val ring = CarouselRing(count, loop = true)
            assertFalse(ring.turns, "a ring of $count turns")
            assertEquals(count, ring.pages)
            assertEquals(listOf(0, 0, 0), listOf(ring.beside(0, 1), ring.beside(0, -1), ring.pageOf(0)))
        }
        assertTrue(CarouselRing(count = 2, loop = true).turns)
    }

    /**
     * A ring's pager has pages without end, and the slides stand in them over and over, side by side. A carousel
     * begins far from either end of them.
     */
    @Test
    fun in_a_ring_a_slide_is_every_page_that_leaves_its_number() {
        val ring = CarouselRing(count = 4, loop = true)
        assertEquals(RING_PAGES, ring.pages)
        val third = ring.pageOf(2)
        assertEquals(ring.pageOf(0) + 2, third)
        assertEquals(listOf(2, 3, 0, 1, 2), (0..4).map { ring.slideOf(third + it) })
        assertEquals(listOf(2, 1, 0, 3, 2), (0..4).map { ring.slideOf(third - it) })
        assertTrue(third in RING_PAGES / 4..RING_PAGES / 4 * 3, "a ring begins at an end of its pages: $third")
        // Whatever the number of slides, the first of them stands in the page a ring begins on.
        listOf(2, 3, 7, 12).forEach { count ->
            val other = CarouselRing(count, loop = true)
            assertEquals(0, other.slideOf(other.pageOf(0)), "a ring of $count")
        }
    }

    /**
     * A ring turns to a slide the nearest way round, and on where both ways are as near. Sent to a slide by a step
     * on or back, it goes that way though the other is shorter: a ring of two is as near its other slide either way.
     */
    @Test
    fun a_ring_turns_the_nearest_way_or_the_way_it_was_sent() {
        val ring = CarouselRing(count = 4, loop = true)
        val last = ring.pageOf(3)

        fun steps(
            slide: Int,
            towards: Int = 0
        ) = ring.pageOf(slide, last, towards) - last
        assertEquals(listOf(1, 2, -1, 0), (0..3).map { steps(it) })
        assertEquals(listOf(1, 2, 3, 0), (0..3).map { steps(it, towards = 1) })
        assertEquals(listOf(-3, -2, -1, 0), (0..3).map { steps(it, towards = -1) })
        val five = CarouselRing(count = 5, loop = true)
        val first = five.pageOf(0)
        assertEquals(listOf(0, 1, 2, -2, -1), (0..4).map { five.pageOf(it, first, 0) - first })
        val two = CarouselRing(count = 2, loop = true)
        val one = two.pageOf(0)
        assertEquals(listOf(1, 1, -1), listOf(0, 1, -1).map { way -> two.pageOf(1, one, way) - one })
        // From a page that is not the one a ring began on: the same, from where it is.
        val elsewhere = listOf(ring.pageOf(0, last + 8, 0) - last - 8, ring.pageOf(2, last - 4, 0) - last + 4)
        assertEquals(listOf(1, -1), elsewhere)
    }

    @Test
    fun a_ring_s_slides_are_beside_one_another_round_its_ends() {
        val ring = CarouselRing(count = 4, loop = true)
        val steps = listOf(3 to 1, 0 to -1, 3 to 2, 0 to -6, 1 to 1)
        assertEquals(listOf(0, 3, 1, 2, 2), steps.map { (slide, by) -> ring.beside(slide, by) })
    }

    /**
     * In a ring neither button is at an end: the one that turns on goes from the last slide to the first, and the
     * one that turns back from the first to the last; so do the arrows, and Home and End go to the two as in a row.
     */
    @Test
    fun in_a_ring_the_buttons_and_the_arrows_go_round_its_ends() = runComposeUiTest {
        var shown by mutableIntStateOf(3)
        val asked = mutableListOf<String>()
        setKeyboardContent {
            TestTheme(
                analytics = { if (it.component == "Carousel") asked += "${it.props["page"]} by ${it.props["via"]}" }
            ) {
                WithCarouselButtons {
                    Ring(page = shown, onPageChange = { shown = it })
                }
            }
        }
        onNodeWithTag(NEXT).assertIsEnabled().performClick()
        waitForIdle()
        assertEquals(1, slideOnScreen())
        onNode(hasText("Slide 1") and hasAnyAncestor(hasTestTag(page(0)))).assertIsDisplayed()
        onNodeWithTag(NEXT).assertIsEnabled()
        onNodeWithTag(PREVIOUS).assertIsEnabled().performClick()
        waitForIdle()
        assertEquals(4, slideOnScreen())
        onNodeWithTag(SLIDES).requestFocus()
        val keys = listOf(Key.DirectionRight to 1, Key.DirectionLeft to 4, Key.MoveHome to 1, Key.MoveEnd to 4)
        keys.forEach { (key, slide) ->
            onNodeWithTag(SLIDES).performKeyInput { pressKey(key) }
            waitForIdle()
            assertEquals(slide, slideOnScreen(), "after $key")
        }
        // End on the last slide, and Home on the first, ask for nothing: the ring is there.
        onNodeWithTag(SLIDES).performKeyInput { pressKey(Key.MoveEnd) }
        onNodeWithTag(SLIDES).performKeyInput { pressKey(Key.MoveHome) }
        waitForIdle()
        onNodeWithTag(SLIDES).performKeyInput { pressKey(Key.MoveHome) }
        waitForIdle()
        val byKeys = listOf("0 by key", "3 by key", "0 by key", "3 by key", "0 by key")
        assertEquals(listOf("0 by next", "3 by previous") + byKeys, asked)
    }

    /** A swipe goes round too, and tells the slide it ended on by its own number. */
    @Test
    fun in_a_ring_a_swipe_goes_on_from_the_last_slide_to_the_first() = runComposeUiTest {
        var shown by mutableIntStateOf(3)
        val asked = mutableListOf<Int>()
        setContent {
            TestTheme {
                Ring(
                    page = shown,
                    onPageChange = {
                        asked += it
                        shown = it
                    }
                )
            }
        }
        onNodeWithTag(page(3)).performTouchInput { swipeLeft() }
        waitForIdle()
        assertEquals(listOf(0), asked)
        assertEquals(1, slideOnScreen())
        onNodeWithTag(page(0)).performTouchInput { swipeRight() }
        waitForIdle()
        assertEquals(listOf(0, 3), asked)
        assertEquals(4, slideOnScreen())
    }

    /**
     * From the last slide to the first a ring goes on: the first slide comes in from the end, beside the last, and
     * the slides between are not gone back through. Told a slide by its caller alone, it goes the nearest way.
     */
    @Test
    fun a_ring_goes_on_to_its_first_slide_and_the_nearest_way_to_a_slide_it_is_told() = runComposeUiTest {
        var shown by mutableIntStateOf(3)
        setContent {
            TestTheme(motion = PantrixMotion(reduceMotion = false)) {
                WithCarouselButtons {
                    Ring(page = shown, onPageChange = { shown = it })
                }
            }
        }
        mainClock.autoAdvance = false
        onNodeWithTag(NEXT).performClick()
        advanceUntilOnScreen(page(0))
        assertTrue(comesInFromTheEnd(page(0)), "the first slide does not come in from the end")
        assertFalse(isOnScreen(page(2)), "the ring goes back through its slides to the first")
        mainClock.autoAdvance = true
        waitForIdle()
        assertEquals(1, slideOnScreen())
        // Told the last slide by the caller, with no button's word on the way: back, which is one slide and not three.
        mainClock.autoAdvance = false
        shown = 3
        advanceUntilOnScreen(page(3))
        assertFalse(comesInFromTheEnd(page(3)), "the last slide comes in from the end, three slides on")
        assertFalse(isOnScreen(page(1)), "the ring goes on through its slides to the last")
        mainClock.autoAdvance = true
        waitForIdle()
        assertEquals(4, slideOnScreen())
    }

    /**
     * A ring of two slides is as near its other slide one way as the other. It goes the way it was sent: on by the
     * button that turns on, and back by the one that turns back.
     */
    @Test
    fun a_ring_of_two_slides_goes_the_way_its_button_sends_it() = runComposeUiTest {
        var shown by mutableIntStateOf(0)
        setKeyboardContent {
            TestTheme(motion = PantrixMotion(reduceMotion = false)) {
                WithCarouselButtons {
                    Ring(page = shown, onPageChange = { shown = it }, pageCount = 2)
                }
            }
        }
        listOf(PREVIOUS to false, NEXT to true, PREVIOUS to false, NEXT to true).forEachIndexed { press, (button, on) ->
            val to = if (press % 2 == 0) 1 else 0
            mainClock.autoAdvance = false
            onNodeWithTag(button).performClick()
            advanceUntilOnScreen(page(to))
            assertEquals(on, comesInFromTheEnd(page(to)), "press ${press + 1}, on $button")
            mainClock.autoAdvance = true
            waitForIdle()
            assertEquals(to + 1, slideOnScreen())
        }
        // An arrow sends it as a button does: the left one back.
        onNodeWithTag(SLIDES).requestFocus()
        mainClock.autoAdvance = false
        onNodeWithTag(SLIDES).performKeyInput { pressKey(Key.DirectionLeft) }
        advanceUntilOnScreen(page(1))
        assertFalse(comesInFromTheEnd(page(1)), "the left arrow sends the ring on")
        mainClock.autoAdvance = true
        waitForIdle()
        assertEquals(2, slideOnScreen())
        // The way a button sent the ring is the way of that one turn. Told that slide again by its caller, with no
        // button's word, the ring goes on, as it does where two ways are as near.
        onNodeWithTag(PREVIOUS).performClick()
        waitForIdle()
        assertEquals(1, slideOnScreen())
        shown = 1
        waitForIdle()
        mainClock.autoAdvance = false
        shown = 0
        advanceUntilOnScreen(page(0))
        assertTrue(comesInFromTheEnd(page(0)), "the ring goes the way a button sent it a turn ago")
        mainClock.autoAdvance = true
        waitForIdle()
    }

    /**
     * A ring that turns by itself goes round: from each slide to the one after, and from the last to the first. A
     * ring of two slides is a ring that turns, by itself too.
     */
    @Test
    fun a_ring_that_turns_by_itself_goes_round() = runComposeUiTest {
        var shown by mutableIntStateOf(0)
        val asked = mutableListOf<String>()
        setContent {
            val heard: (PantrixUiEvent) -> Unit = { event ->
                if (event.component == "Carousel") asked += "${event.props["page"]} by ${event.props["via"]}"
            }
            TestTheme(motion = PantrixMotion(reduceMotion = false), analytics = heard) {
                PantrixCarousel(
                    pageCount = 2,
                    currentPage = shown,
                    onPageChange = { shown = it },
                    loop = true,
                    autoAdvanceMillis = STAY_MILLIS,
                    tagKey = "ring"
                ) { index ->
                    Box(Modifier.fillMaxWidth().height(80.dp)) { PantrixText("Slide ${index + 1}") }
                }
            }
        }
        repeat(3) {
            advanceTimeBy(STAY_MILLIS + SLACK_MILLIS)
            waitForIdle()
        }
        assertEquals(listOf("1 by auto", "0 by auto", "1 by auto"), asked)
        assertEquals(2, slideOnScreen())
    }

    /**
     * Under a finger the two halves of the dots send a ring of two as the two buttons do: the half before the
     * middle back, and the other on.
     */
    @Test
    fun a_ring_of_two_slides_goes_the_way_the_dots_halves_send_it() = runComposeUiTest {
        var shown by mutableIntStateOf(0)
        setContent {
            TestTheme(motion = PantrixMotion(reduceMotion = false)) {
                Ring(page = shown, onPageChange = { shown = it }, pageCount = 2)
            }
        }
        listOf(0.25f to false, 0.75f to true).forEachIndexed { press, (across, on) ->
            val to = if (press == 0) 1 else 0
            mainClock.autoAdvance = false
            onNodeWithTag(POSITION).performTouchInput { click(Offset(width * across, centerY)) }
            advanceUntilOnScreen(page(to))
            assertEquals(on, comesInFromTheEnd(page(to)), "press ${press + 1} on the dots")
            mainClock.autoAdvance = true
            waitForIdle()
            assertEquals(to + 1, slideOnScreen())
        }
    }

    /**
     * A ring of another number of slides, and a row made a ring, are on the slide they are told at once, and ask
     * for nothing. A screen reader is told the slides there are, and not the pager's pages without end.
     */
    @Test
    fun a_ring_whose_slides_change_is_on_the_slide_it_is_told() = runComposeUiTest {
        var count by mutableIntStateOf(4)
        var loop by mutableStateOf(true)
        val asked = mutableListOf<Int>()
        setContent {
            TestTheme(motion = PantrixMotion(reduceMotion = false)) {
                Ring(page = 3, onPageChange = { asked += it }, pageCount = count, loop = loop)
            }
        }
        assertEquals(4, slideOnScreen())
        assertEquals(4, slidesSaid())
        count = 3
        waitForIdle()
        assertEquals("Slide 3 of 3", said())
        onNodeWithTag(page(2)).assertIsDisplayed()
        // At once, and not by a turn from the slide its old pages leave it on: two frames are no time to turn in.
        mainClock.autoAdvance = false
        count = 6
        repeat(2) { advanceTimeByFrame() }
        assertEquals("Slide 4 of 6", said())
        assertFalse(isOnScreen(page(2)) || isOnScreen(page(4)), "the ring turns to the slide it is told")
        mainClock.autoAdvance = true
        waitForIdle()
        assertEquals("Slide 4 of 6", said())
        assertEquals(6, slidesSaid())
        loop = false
        waitForIdle()
        assertEquals("Slide 4 of 6", said())
        assertEquals(6, slidesSaid())
        onNodeWithTag(page(3)).assertIsDisplayed()
        loop = true
        waitForIdle()
        assertEquals("Slide 4 of 6", said())
        assertTrue(asked.isEmpty(), "a ring whose slides changed asked for $asked")
    }

    /** Whether the slide tagged [tag] has its far edge still outside: it is coming in from the end of the slides. */
    private fun ComposeUiTest.comesInFromTheEnd(tag: String): Boolean {
        val whole = bounds(CAROUSEL)
        val slide = bounds(tag)
        return slide.left > whole.left + 1.dp
    }

    private fun ComposeUiTest.advanceUntilOnScreen(tag: String) {
        var frames = 0
        while (!isOnScreen(tag) && frames++ < MANY_FRAMES) advanceTimeByFrame()
        assertTrue(isOnScreen(tag), "$tag does not come on screen")
        // A frame more, for the slide to be a pixel or two in and not at the very edge.
        advanceTimeByFrame()
    }

    private fun ComposeUiTest.isOnScreen(tag: String): Boolean =
        onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    private fun ComposeUiTest.bounds(tag: String): DpRect = onNodeWithTag(tag).getBoundsInRoot()

    private fun ComposeUiTest.said(): String =
        onNodeWithTag(POSITION).fetchSemanticsNode().config[SemanticsProperties.ContentDescription].single()

    private fun ComposeUiTest.slideOnScreen(): Int = said().removePrefix("Slide ").substringBefore(" of").toInt()

    /** How many slides the pager says it has, to a screen reader. */
    private fun ComposeUiTest.slidesSaid(): Int {
        val counted = SemanticsMatcher.keyIsDefined(SemanticsProperties.CollectionInfo)
        val pager = onNode(counted and hasAnyAncestor(hasTestTag(SLIDES))).fetchSemanticsNode()
        return pager.config[SemanticsProperties.CollectionInfo].columnCount
    }
}

/** A carousel of slides that go round, each with its number written in it, keyed `ring`. */
@Composable
private fun Ring(
    page: Int,
    onPageChange: (Int) -> Unit,
    pageCount: Int = 4,
    loop: Boolean = true,
    style: CarouselStyle? = null
) {
    PantrixCarousel(
        pageCount = pageCount,
        currentPage = page,
        onPageChange = onPageChange,
        loop = loop,
        style = style,
        tagKey = "ring"
    ) { index ->
        Box(Modifier.fillMaxWidth().height(80.dp)) { PantrixText("Slide ${index + 1}") }
    }
}

private fun page(index: Int): String = "$CAROUSEL.Page_$index"

private const val CAROUSEL = "Carousel_ring"
private const val SLIDES = "$CAROUSEL.Slides_view"
private const val PREVIOUS = "$CAROUSEL.Control_previous"
private const val NEXT = "$CAROUSEL.Control_next"
private const val POSITION = "$CAROUSEL.Indicator_position"

/** How long a ring that turns by itself stays on a slide, and how far past that a test goes. */
private const val STAY_MILLIS = 5_000
private const val SLACK_MILLIS = 300L

/** More frames than a carousel takes to turn a slide: a turn that does not begin is a failure, and not a hang. */
private const val MANY_FRAMES = 120
