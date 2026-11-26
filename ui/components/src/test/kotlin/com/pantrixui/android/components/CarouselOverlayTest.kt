package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.data.carousel.CarouselControls
import com.pantrixui.android.components.data.carousel.CarouselIndicator
import com.pantrixui.android.components.data.carousel.CarouselPlacement
import com.pantrixui.android.components.data.carousel.CarouselStyle
import com.pantrixui.android.components.data.carousel.PantrixCarousel
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Where a carousel's buttons and what says where it is stand: over the slides, where a style puts them there, and
 * between the two buttons with the button that stops a carousel that turns by itself.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class CarouselOverlayTest {
    /**
     * Over the slides nothing takes room of its own: the slides have all of the carousel. The two buttons stand at
     * their sides, half way up, and what says where the carousel is at their foot, in the middle, each the style's
     * room from the slides' edges.
     */
    @Test
    fun over_the_slides_the_buttons_stand_at_the_sides_and_the_dots_at_the_foot() = runComposeUiTest {
        var style by mutableStateOf(OVER)
        setContent {
            TestTheme {
                Column {
                    Gallery(Modifier.requiredWidth(300.dp).height(200.dp), style = style)
                    Gallery(Modifier.requiredWidth(300.dp), style = style, key = "low", tall = false)
                    Gallery(Modifier.requiredWidth(300.dp).height(120.dp), style = style, key = "roomy", tall = false)
                }
            }
        }

        fun rooms(): List<Dp> {
            val whole = bounds(CAROUSEL)
            val previous = bounds(PREVIOUS)
            val next = bounds(NEXT)
            val dots = bounds(POSITION)
            return listOf(
                previous.left - whole.left,
                whole.right - next.right,
                (previous.top + previous.bottom) / 2 - (whole.top + whole.bottom) / 2,
                (next.top + next.bottom) / 2 - (whole.top + whole.bottom) / 2,
                (dots.left + dots.right) / 2 - (whole.left + whole.right) / 2,
                whole.bottom - dots.bottom
            )
        }
        val whole = bounds(CAROUSEL)
        assertDps(listOf(200.dp, 200.dp, 300.dp), bounds(SLIDES).let { listOf(whole.height, it.height, it.width) })
        // A button is drawn 8dp inside its touch target, 12dp from the slides' side. The dots are in a capsule that
        // reaches 4dp under them: 12dp from the slides' foot, and that.
        assertDps(listOf(20.dp, 20.dp, 0.dp, 0.dp, 0.dp, 16.dp), rooms(), "over the slides")
        // Told no height, the carousel is as tall as its slide, which is 80dp, with nothing under it.
        val low = listOf(bounds("Carousel_low").height, bounds("Carousel_low.Slides_view").height)
        assertDps(listOf(80.dp, 80.dp), low, "told no height")
        // A height it is to have is the slides' own, though the slide is lower: the dots stand at that height's foot.
        val roomy = bounds("Carousel_roomy")
        val foot = roomy.bottom - bounds("Carousel_roomy.Indicator_position").bottom
        val slides = bounds("Carousel_roomy.Slides_view").height
        assertDps(listOf(120.dp, 120.dp, 16.dp), listOf(roomy.height, slides, foot), "of a height it is to have")
        style = OVER.merge(CarouselStyle(indicatorSpacing = 20.dp))
        waitForIdle()
        assertDps(listOf(28.dp, 28.dp, 0.dp, 0.dp, 0.dp, 24.dp), rooms(), "further from the slides' edges")
        // Under the slides again, the same carousel gives the row its room.
        style = CarouselStyle(controls = CarouselControls.Always)
        waitForIdle()
        assertDps(listOf(200.dp, 140.dp), listOf(bounds(CAROUSEL).height, bounds(SLIDES).height), "under the slides")
    }

    /** Read from the right, the button that turns back is at the right side, and the one that turns on at the left. */
    @Test
    fun read_from_the_right_the_buttons_over_the_slides_change_sides() = runComposeUiTest {
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Gallery(Modifier.requiredWidth(300.dp).height(200.dp), style = OVER)
                }
            }
        }
        val whole = bounds(CAROUSEL)
        assertDps(listOf(20.dp, 20.dp), listOf(whole.right - bounds(PREVIOUS).right, bounds(NEXT).left - whole.left))
    }

    /**
     * At an end of a row, the button that would turn past it is not drawn over the slide, though it is there for a
     * screen reader, which is told it cannot be pressed. In a ring there is no such end.
     */
    @Test
    fun over_the_slides_a_button_at_its_end_is_not_drawn() = runComposeUiTest {
        var shown by mutableIntStateOf(0)
        var loop by mutableStateOf(false)
        setContent {
            ColorPage(colors = TOLD_APART) {
                Gallery(Modifier.height(48.dp), style = OVER, page = shown, onPageChange = { shown = it }, loop = loop)
            }
        }
        onNodeWithTag(PREVIOUS).assertIsNotEnabled()
        assertTrue(drawnAs(PREVIOUS).showsNothingBut(SLIDE), "a button that cannot be pressed is drawn over the slide")
        assertTrue(!drawnAs(NEXT).showsNothingBut(SLIDE), "the button that can be pressed is not drawn")
        onNodeWithTag(NEXT).performClick()
        waitForIdle()
        onNodeWithTag(PREVIOUS).assertIsEnabled()
        assertTrue(!drawnAs(PREVIOUS).showsNothingBut(SLIDE), "away from the end, the button is not drawn")
        shown = 0
        loop = true
        waitForIdle()
        onNodeWithTag(PREVIOUS).assertIsEnabled()
        assertTrue(!drawnAs(PREVIOUS).showsNothingBut(SLIDE), "in a ring the button at the first slide is not drawn")
    }

    /**
     * The button that stops a carousel that turns by itself stands before what says where the carousel is, a dot's
     * gap from it, and the two are in the middle together, under the slides and over them. Where the style shows
     * nothing of where the carousel is, the button is in the middle alone.
     */
    @Test
    fun the_button_that_stops_the_carousel_stands_before_the_dots_in_the_middle() = runComposeUiTest {
        var style by mutableStateOf(CarouselStyle(controls = CarouselControls.Always))
        setContent {
            TestTheme(motion = PantrixMotion(reduceMotion = false)) {
                Gallery(Modifier.requiredWidth(300.dp).height(200.dp), style = style, millis = 5_000)
            }
        }

        fun places(): List<Dp> {
            val whole = bounds(CAROUSEL)
            val pause = bounds(PAUSE)
            val dots = bounds(POSITION)
            return listOf(
                pause.width,
                pause.height,
                dots.left - pause.right,
                (pause.left + dots.right) / 2 - (whole.left + whole.right) / 2,
                (pause.top + pause.bottom) / 2 - (dots.top + dots.bottom) / 2
            )
        }
        // The smallest button, 24dp, 8dp before the dots.
        assertDps(listOf(24.dp, 24.dp, 8.dp, 0.dp, 0.dp), places(), "under the slides")
        val row = bounds(PREVIOUS)
        assertDps(listOf(0.dp), listOf((row.top + row.bottom) / 2 - bounds(PAUSE).let { (it.top + it.bottom) / 2 }))
        style = OVER
        waitForIdle()
        assertDps(listOf(24.dp, 24.dp, 8.dp, 0.dp, 0.dp), places(), "over the slides")
        // The capsule is 4dp over and under the button, the taller of the two in it, and 12dp from the slides' foot.
        assertDps(listOf(16.dp), listOf(bounds(CAROUSEL).bottom - bounds(PAUSE).bottom))
        style = OVER.merge(CarouselStyle(indicator = CarouselIndicator.None))
        waitForIdle()
        onNodeWithTag(POSITION).assertDoesNotExist()
        val whole = bounds(CAROUSEL)
        val alone = bounds(PAUSE)
        val middle = (alone.left + alone.right - whole.left - whole.right) / 2
        assertDps(listOf(0.dp, 16.dp), listOf(middle, whole.bottom - alone.bottom), "the button alone")
    }

    /**
     * What says where the carousel is has the room the two buttons leave between them, and no more: in a carousel
     * too narrow for its dots they are cut short, and are not drawn over the buttons.
     */
    @Test
    fun what_is_between_the_buttons_has_the_room_they_leave() = runComposeUiTest {
        setContent {
            TestTheme {
                val under = CarouselStyle(controls = CarouselControls.Always)
                Gallery(Modifier.requiredWidth(132.dp), style = under, tall = false)
            }
        }
        // Two buttons in touch targets of 48dp in 132dp leave 36dp, and four dots ask for 64dp. A button is drawn 8dp
        // inside its target.
        val dots = bounds(POSITION)
        assertDps(listOf(36.dp), listOf(dots.width), "the dots' room")
        val buttons = listOf(bounds(PREVIOUS).right + 8.dp, bounds(NEXT).left - 8.dp)
        assertDps(buttons, listOf(dots.left, dots.right), "between the buttons")
    }

    /** Over the slides, what is written is written in what reads on the carousel's own fill: the count is. */
    @Test
    fun over_the_slides_the_count_is_written_in_what_reads_on_the_fill() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                Gallery(Modifier.height(64.dp), style = OVER.merge(CarouselStyle(indicator = CarouselIndicator.Count)))
            }
        }
        val count = drawnAs(POSITION)
        val theme = TOLD_APART
        val inks = listOf(theme.textInverse, theme.textPrimary, theme.onSurface, theme.primary.color)
        assertEquals(listOf(theme.textInverse), inks.filter { count.shows(it) }, "the count over the slides")
    }

    private fun ComposeUiTest.bounds(tag: String): DpRect = onNodeWithTag(tag).getBoundsInRoot()
}

/** [actual] are [expected], each to within a third of a dp: a pixel is not always a whole dp. */
private fun assertDps(
    expected: List<Dp>,
    actual: List<Dp>,
    message: String = ""
) {
    val apart = expected.zip(actual).map { (one, other) -> abs((one - other).value) }
    val same = expected.size == actual.size && apart.all { it <= 0.34f }
    assertTrue(same, "$message: expected $expected, and it is $actual")
}

/** Whether every pixel of this image is [color]: nothing is drawn on it. */
private fun PixelMap.showsNothingBut(color: Color): Boolean = boundsOfAnythingBut(color) == null

/** A carousel of four slides of one colour, on its second unless it is told, keyed `gallery`. */
@Composable
private fun Gallery(
    modifier: Modifier,
    style: CarouselStyle,
    key: String = "gallery",
    tall: Boolean = true,
    page: Int = 1,
    onPageChange: (Int) -> Unit = {},
    loop: Boolean = false,
    millis: Int = 0
) {
    PantrixCarousel(
        pageCount = 4,
        currentPage = page,
        onPageChange = onPageChange,
        modifier = modifier,
        loop = loop,
        autoAdvanceMillis = millis,
        style = style,
        tagKey = key
    ) {
        val filled = Modifier.background(SLIDE)
        Box(if (tall) filled.fillMaxSize() else filled.fillMaxWidth().height(80.dp))
    }
}

/** The dots and the buttons over the slides, the buttons on every platform. */
private val OVER = CarouselStyle(controls = CarouselControls.Always, placement = CarouselPlacement.Overlaid)

/** What a slide is filled with: no colour of the theme's. */
private val SLIDE = OWN_BROWN

private const val CAROUSEL = "Carousel_gallery"
private const val SLIDES = "$CAROUSEL.Slides_view"
private const val PREVIOUS = "$CAROUSEL.Control_previous"
private const val NEXT = "$CAROUSEL.Control_next"
private const val PAUSE = "$CAROUSEL.Control_pause"
private const val POSITION = "$CAROUSEL.Indicator_position"
