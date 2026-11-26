package com.pantrixui.android.components

import android.annotation.SuppressLint
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.data.carousel.CarouselControls
import com.pantrixui.android.components.data.carousel.CarouselIndicator
import com.pantrixui.android.components.data.carousel.CarouselRing
import com.pantrixui.android.components.data.carousel.CarouselStyle
import com.pantrixui.android.components.data.carousel.PantrixCarousel
import com.pantrixui.android.components.data.carousel.stepsAlong
import com.pantrixui.android.components.data.carousel.turnedFrom
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.advanceTimeByFrame
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A carousel: which slide is on screen and what turns it, what is asked of the caller and by what, what a screen
 * reader is told, and how the slides and what is under them stand in the carousel.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Suppress("LargeClass") // Every behaviour of the carousel: its slides, its turns, its dots, its buttons and its keys.
class CarouselTest {
    /**
     * The carousel shows the slide it is told, and goes to another when that changes: turning there, or at once
     * where motion is reduced. Being told is not asking: the caller hears nothing of it. A slide past an end is the
     * nearest one.
     */
    @Test
    fun the_slide_it_is_told_is_on_screen_and_it_goes_to_another_when_told() = runComposeUiTest {
        var shown by mutableIntStateOf(1)
        var reduced by mutableStateOf(true)
        val asked = mutableListOf<Int>()
        setContent {
            TestTheme(motion = PantrixMotion(reduceMotion = reduced)) {
                key(reduced) { News(page = shown, onPageChange = { asked += it }) }
            }
        }
        listOf(true, false).forEach { atOnce ->
            reduced = atOnce
            shown = 1
            waitForIdle()
            assertEquals(2, slideOnScreen())
            listOf(3 to 4, 0 to 1, 9 to 4, -2 to 1, 2 to 3).forEach { (told, slide) ->
                shown = told
                waitForIdle()
                assertEquals(slide, slideOnScreen(), "told $told, motion reduced: $atOnce")
                onNodeWithTag(page(slide - 1)).assertIsDisplayed()
                // What is in a slide's place is the caller's slide of that number, and no other.
                onNode(hasText("Slide $slide") and hasAnyAncestor(hasTestTag(page(slide - 1)))).assertIsDisplayed()
            }
        }
        assertTrue(asked.isEmpty(), "a carousel that was told a slide asked for $asked")
    }

    /**
     * A carousel starts on the slide it is told, and does not turn there from the first. Which slide is on screen is
     * the caller's to keep: a carousel that comes back, the reader having left it on a slide the caller did not
     * take, is on the caller's slide at once, and not on one of its own that it turns away from.
     */
    @Test
    fun a_carousel_starts_and_comes_back_on_the_slide_it_is_told() = runComposeUiTest {
        var there by mutableStateOf(true)
        val asked = mutableListOf<Int>()
        setContent {
            TestTheme(motion = PantrixMotion(reduceMotion = false)) {
                val kept = rememberSaveableStateHolder()
                if (there) kept.SaveableStateProvider("news") { News(page = 2, onPageChange = { asked += it }) }
            }
        }
        mainClock.autoAdvance = false
        assertEquals(3, slideOnScreen())
        assertInItsPlace(2)
        mainClock.autoAdvance = true
        onNodeWithTag(page(2)).performTouchInput { swipeLeft() }
        waitForIdle()
        assertEquals(listOf(3), asked)
        assertEquals(4, slideOnScreen())
        there = false
        waitForIdle()
        mainClock.autoAdvance = false
        there = true
        advanceTimeByFrame()
        assertEquals(3, slideOnScreen())
        assertInItsPlace(2)
        mainClock.autoAdvance = true
        waitForIdle()
        assertEquals(listOf(3), asked)
    }

    /**
     * A press while the carousel is turning goes on from the slide it is heading for, and not from the one it has
     * not left yet: two quick presses turn two slides. Told another slide half way to one, the carousel stops for a
     * moment where it is; that is not where the reader left it, and nobody is told of a swipe.
     */
    @Test
    fun a_press_on_the_way_goes_on_from_the_slide_the_carousel_is_heading_for() = runComposeUiTest {
        var shown by mutableIntStateOf(0)
        val asked = mutableListOf<String>()
        setKeyboardContent {
            TestTheme(
                motion = PantrixMotion(reduceMotion = false),
                analytics = { if (it.component == "Carousel") asked += "${it.props["page"]} by ${it.props["via"]}" }
            ) {
                WithCarouselButtons {
                    News(page = shown, onPageChange = { shown = it })
                }
            }
        }
        mainClock.autoAdvance = false
        onNodeWithTag(NEXT).performClick()
        advanceTimeByFrame()
        assertEquals(1, slideOnScreen(), "the first slide has not gone half way yet")
        onNodeWithTag(NEXT).performClick()
        // Past half way to the third slide, the dots say so, and the carousel is still turning.
        var frames = 0
        while (slideOnScreen() < 3 && frames++ < MANY_FRAMES) advanceTimeByFrame()
        assertEquals(3, slideOnScreen())
        assertTrue(bounds(page(2)).left > bounds(CAROUSEL).left, "the third slide is in its place already")
        onNodeWithTag(PREVIOUS).performClick()
        // A frame on, the carousel has heard of the second slide and is heading for it: a key goes on from there.
        // The slides are given the focus for it: a press by touch leaves the focus where it was, which is nowhere.
        advanceTimeByFrame()
        onNodeWithTag(SLIDES).requestFocus()
        onNodeWithTag(SLIDES).performKeyInput { pressKey(Key.DirectionLeft) }
        mainClock.autoAdvance = true
        waitForIdle()
        assertEquals(listOf("1 by next", "2 by next", "1 by previous", "0 by key"), asked)
        assertEquals(1, slideOnScreen())
        onNodeWithTag(PREVIOUS).assertIsNotEnabled()
    }

    /**
     * The buttons know where the carousel is heading before the dots do. From the moment it starts on its way to a
     * slide, a button can be pressed or not by that slide, and a press goes on from it, while the dots still say
     * the slide the carousel is leaving.
     */
    @Test
    fun a_button_goes_by_the_slide_the_carousel_is_heading_for() = runComposeUiTest {
        var shown by mutableIntStateOf(0)
        var style by mutableStateOf<CarouselStyle?>(null)
        val asked = mutableListOf<Int>()
        setContent {
            TestTheme(motion = PantrixMotion(reduceMotion = false)) {
                WithCarouselButtons {
                    News(page = shown, onPageChange = { asked += it }, style = style)
                }
            }
        }

        fun canBePressed(button: String): Boolean =
            SemanticsProperties.Disabled !in onNodeWithTag(button).fetchSemanticsNode().config

        fun advanceUntilPressed(button: String) {
            var frames = 0
            while (!canBePressed(button) && frames++ < MANY_FRAMES) advanceTimeByFrame()
            assertTrue(canBePressed(button), "$button cannot be pressed on the way")
        }
        mainClock.autoAdvance = false
        shown = 1
        advanceUntilPressed(PREVIOUS)
        assertEquals(1, slideOnScreen(), "the dots say the slide the carousel is leaving")
        // The dot that is marked is the first one still: the others are not the brand's colour.
        val dots = drawnAs(POSITION)
        val marked = List(4) { dot -> dots[dots.width * (2 * dot + 1) / 8, dots.height / 2] }
        val brand = LIGHT_THEME.primary.color
        assertEquals(listOf(true, false, false, false), marked.map { it.isCloseTo(brand) }, "the marked dot")
        // Pressed as a screen reader presses, which takes no time: the carousel is where it was a line ago.
        onNodeWithTag(NEXT).performSemanticsAction(SemanticsActions.OnClick)
        assertEquals(listOf(2), asked)
        mainClock.autoAdvance = true
        shown = 3
        style = CarouselStyle(indicator = CarouselIndicator.Count)
        waitForIdle()
        onNodeWithTag(NEXT).assertIsNotEnabled()
        mainClock.autoAdvance = false
        shown = 2
        advanceUntilPressed(NEXT)
        assertEquals(4, slideOnScreen(), "the count says the slide the carousel is leaving")
        onNodeWithTag(POSITION).assertTextEquals("4 / 4")
        onNodeWithTag(PREVIOUS).performSemanticsAction(SemanticsActions.OnClick)
        assertEquals(listOf(2, 1), asked)
        mainClock.autoAdvance = true
        waitForIdle()
        assertEquals(3, slideOnScreen())
    }

    /**
     * Told the slide it came from before it is half way to another, the carousel goes back there: it counts itself
     * on that slide still, and is not left between the two for that.
     */
    @Test
    fun told_the_slide_it_came_from_on_its_way_to_another_the_carousel_goes_back() = runComposeUiTest {
        var shown by mutableIntStateOf(0)
        val asked = mutableListOf<Int>()
        setContent {
            TestTheme(motion = PantrixMotion(reduceMotion = false)) {
                News(page = shown, onPageChange = { asked += it })
            }
        }
        mainClock.autoAdvance = false
        shown = 1
        // The second slide comes in at the edge as the first one starts on its way out.
        var frames = 0
        while (!isOnScreen(page(1)) && frames++ < MANY_FRAMES) advanceTimeByFrame()
        assertTrue(isOnScreen(page(1)), "the carousel is not on its way to the second slide")
        assertEquals(1, slideOnScreen(), "the first slide has not gone half way yet")
        shown = 0
        mainClock.autoAdvance = true
        waitForIdle()
        assertInItsPlace(0)
        assertTrue(!isOnScreen(page(1)), "the second slide is still at the edge")
        assertTrue(asked.isEmpty(), "a carousel that was told two slides asked for $asked")
    }

    /**
     * A reader who catches a slide on its way and takes it back has left the carousel on another slide than it was
     * told. The caller hears of it, though the carousel rests where it rested before it was told.
     */
    @Test
    fun a_reader_who_takes_a_slide_back_on_its_way_is_heard() = runComposeUiTest {
        var shown by mutableIntStateOf(0)
        val asked = mutableListOf<Int>()
        setContent {
            TestTheme(motion = PantrixMotion(reduceMotion = false)) {
                News(page = shown, onPageChange = { asked += it })
            }
        }
        mainClock.autoAdvance = false
        shown = 1
        advanceTimeByFrame()
        advanceTimeByFrame()
        onNodeWithTag(SLIDES).performTouchInput {
            down(center)
            moveBy(Offset(width / 2f, 0f))
            up()
        }
        mainClock.autoAdvance = true
        waitForIdle()
        assertEquals(1, slideOnScreen())
        assertEquals(listOf(0), asked)
    }

    /**
     * Where motion is reduced the carousel does not turn to the slide it is told: it is there at once, in its
     * place, with nothing of the slides between on screen.
     */
    @Test
    fun where_motion_is_reduced_the_carousel_is_on_the_slide_it_is_told_at_once() = runComposeUiTest {
        var shown by mutableIntStateOf(0)
        setContent { TestTheme(motion = PantrixMotion(reduceMotion = true)) { News(page = shown) } }
        mainClock.autoAdvance = false
        shown = 2
        repeat(FRAMES_TO_BE_TOLD) { advanceTimeByFrame() }
        assertEquals(3, slideOnScreen())
        assertInItsPlace(2)
        assertTrue(!isOnScreen(page(0)) && !isOnScreen(page(1)), "a slide on the way there is on screen")
    }

    /** A slide that is taken most of the way to the next and brought back was never left: nobody is told of it. */
    @Test
    fun a_swipe_that_comes_back_tells_nothing() = runComposeUiTest {
        val asked = mutableListOf<Int>()
        setContent { TestTheme { News(page = 1, onPageChange = { asked += it }) } }
        onNodeWithTag(SLIDES).performTouchInput {
            down(center)
            moveBy(Offset(-width * 0.8f, 0f))
            advanceEventTime(AT_REST_MILLIS)
            moveBy(Offset(width * 0.8f, 0f))
            // Held still before it is let go, so that the slide is not thrown on.
            advanceEventTime(AT_REST_MILLIS)
            up()
        }
        waitForIdle()
        assertEquals(2, slideOnScreen())
        assertInItsPlace(1)
        assertTrue(asked.isEmpty(), "a carousel that was left where it was asked for $asked")
    }

    /** A swipe turns the slides by itself, and tells where it ended, with what turned them. */
    @Test
    fun a_swipe_turns_the_slides_and_tells_where_it_ended() = runComposeUiTest {
        var shown by mutableIntStateOf(1)
        val asked = mutableListOf<Int>()
        val analytics = RecordingAnalytics()
        setContent {
            TestTheme(analytics = analytics) {
                TestScope("Home") {
                    News(
                        page = shown,
                        onPageChange = {
                            asked += it
                            shown = it
                        }
                    )
                }
            }
        }
        onNodeWithTag("Home.$CAROUSEL.Page_1").performTouchInput { swipeLeft() }
        waitForIdle()
        assertEquals(listOf(2), asked)
        onNodeWithTag("Home.$CAROUSEL.Page_2").assertIsDisplayed()
        onNodeWithTag("Home.$CAROUSEL.Page_2").performTouchInput { swipeRight() }
        waitForIdle()
        assertEquals(listOf(2, 1), asked)
        val swiped = listOf("2", "1").map { slide -> mapOf("page" to slide, "via" to "swipe") }
        assertEquals(
            swiped.map { props -> Told("Carousel", "change", "Home.$CAROUSEL", props) },
            analytics.events.map { Told(it.component, it.action, it.testTag, it.props) }
        )
        assertEquals(listOf("Home", "Home"), analytics.events.map { it.screen })
        // At the first slide there is nothing to swipe back to.
        shown = 0
        waitForIdle()
        onNodeWithTag("Home.$CAROUSEL.Page_0").performTouchInput { swipeRight() }
        waitForIdle()
        assertEquals(listOf(2, 1), asked)
    }

    /** The carousel asks its caller of now: what the caller answers a swipe with may change between two swipes. */
    @Test
    fun a_swipe_asks_what_the_caller_asks_for_now() = runComposeUiTest {
        var later by mutableStateOf(false)
        val first = mutableListOf<Int>()
        val second = mutableListOf<Int>()
        setContent {
            val heard: (Int) -> Unit = if (later) { slide -> second += slide } else { slide -> first += slide }
            TestTheme { News(page = 1, onPageChange = heard) }
        }
        onNodeWithTag(page(1)).performTouchInput { swipeLeft() }
        waitForIdle()
        later = true
        waitForIdle()
        onNodeWithTag(page(2)).performTouchInput { swipeLeft() }
        waitForIdle()
        assertEquals(listOf(2) to listOf(3), first to second)
    }

    /**
     * A caller that keeps the slide it had is asked once, and the carousel stays where the reader left it: it goes
     * to the caller's slide when that next changes.
     */
    @Test
    fun a_caller_that_keeps_its_slide_is_asked_once_and_the_carousel_stays_where_it_was_left() = runComposeUiTest {
        var shown by mutableIntStateOf(1)
        val asked = mutableListOf<Int>()
        setContent { TestTheme { News(page = shown, onPageChange = { asked += it }) } }
        onNodeWithTag(page(1)).performTouchInput { swipeLeft() }
        waitForIdle()
        assertEquals(listOf(2), asked)
        assertEquals(3, slideOnScreen())
        shown = 0
        waitForIdle()
        assertEquals(1, slideOnScreen())
        assertEquals(listOf(2), asked)
    }

    @Test
    fun a_swipe_turns_nothing_where_it_is_turned_off() = runComposeUiTest {
        val asked = mutableListOf<Int>()
        setContent { TestTheme { News(page = 1, onPageChange = { asked += it }, swipeEnabled = false) } }
        onNodeWithTag(page(1)).performTouchInput { swipeLeft() }
        waitForIdle()
        assertTrue(asked.isEmpty(), "a carousel that is not swiped asked for $asked")
        assertEquals(2, slideOnScreen())
    }

    /** Read from the right, the slides run from the right: the next one comes in from the left. */
    @Test
    fun read_from_the_right_a_swipe_to_the_right_turns_on() = runComposeUiTest {
        val asked = mutableListOf<Int>()
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    News(page = 1, onPageChange = { asked += it })
                }
            }
        }
        onNodeWithTag(page(1)).performTouchInput { swipeRight() }
        waitForIdle()
        assertEquals(listOf(2), asked)
        onNodeWithTag(SLIDES).requestFocus()
        onNodeWithTag(SLIDES).performKeyInput { pressKey(Key.DirectionLeft) }
        assertEquals(listOf(2, 3), asked)
    }

    /** A swipe turns the slides, so the two buttons are shown only where a style asks for them. */
    @Test
    fun the_buttons_are_shown_only_where_a_style_asks_for_them() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    News()
                    Styled(CarouselStyle(controls = CarouselControls.Always), "always")
                    Styled(CarouselStyle(controls = CarouselControls.Never), "never")
                }
            }
        }
        listOf(PREVIOUS, NEXT).forEach { button -> onNodeWithTag(button).assertDoesNotExist() }
        onNodeWithTag("Carousel_always.Control_previous").assertExists()
        onNodeWithTag("Carousel_always.Control_next").assertExists()
        onNodeWithTag("Carousel_never.Control_previous").assertDoesNotExist()
        onNodeWithTag("Carousel_never.Control_next").assertDoesNotExist()
        // Under a finger a button has Android's touch target around it: the slide of 24dp, the room of 12dp under it,
        // and that.
        assertDps(listOf(36.dp + TOUCH_TARGET), listOf(bounds("Carousel_always").height), "the carousel")
    }

    /**
     * A button asks for the slide before or after the one on screen and turns nothing by itself; at an end, the one
     * that would turn past it cannot be pressed.
     */
    @Test
    fun a_button_asks_for_the_slide_beside_the_one_on_screen() = runComposeUiTest {
        var shown by mutableIntStateOf(0)
        var follows by mutableStateOf(true)
        val asked = mutableListOf<Int>()
        val analytics = RecordingAnalytics()
        setContent {
            TestTheme(analytics = analytics) {
                WithCarouselButtons {
                    News(
                        page = shown,
                        onPageChange = {
                            asked += it
                            if (follows) shown = it
                        }
                    )
                }
            }
        }
        onNodeWithTag(PREVIOUS).assertIsNotEnabled()
        onNodeWithTag(NEXT).assertIsEnabled().performClick()
        waitForIdle()
        assertEquals(listOf(1), asked)
        assertEquals(2, slideOnScreen())
        onNodeWithTag(PREVIOUS).assertIsEnabled()
        // A caller that keeps its slide: the button asked, and nothing turned.
        follows = false
        onNodeWithTag(NEXT).performClick()
        waitForIdle()
        assertEquals(listOf(1, 2), asked)
        assertEquals(2, slideOnScreen())
        follows = true
        shown = 3
        waitForIdle()
        onNodeWithTag(NEXT).assertIsNotEnabled()
        onNodeWithTag(PREVIOUS).performClick()
        waitForIdle()
        assertEquals(listOf(1, 2, 2), asked)
        val changes = analytics.eventsOf("Carousel")
        assertEquals(listOf("next", "next", "previous"), changes.map { it.props["via"] })
        assertEquals(listOf("1", "2", "2"), changes.map { it.props["page"] })
        assertEquals(listOf(CAROUSEL), changes.map { it.testTag }.distinct())
        // The press itself is a button's, reported under the name the carousel gives the button.
        val presses = analytics.eventsOf("IconButton")
        assertEquals(listOf(NEXT, NEXT, PREVIOUS), presses.map { it.testTag })
        assertEquals(listOf("Text"), presses.map { it.props["variant"] }.distinct())
    }

    /**
     * A dot stands for each slide, in a room that reaches half way to the dots beside it, and the dots are one thing
     * to press: after their middle for the next slide, before it for the one before. More slides than ten are
     * counted, as a style counts any number of them; a style shows nothing; and one slide has nothing to tell.
     */
    @Test
    fun the_dots_stand_for_the_slides_and_a_press_on_them_asks_for_the_slide_beside() = runComposeUiTest {
        var count by mutableIntStateOf(4)
        var style by mutableStateOf<CarouselStyle?>(null)
        val asked = mutableListOf<String>()
        setContent {
            val heard: (PantrixUiEvent) -> Unit = { event ->
                if (event.component == "Carousel") asked += "${event.props["page"]} by ${event.props["via"]}"
            }
            TestTheme(analytics = heard) {
                Column {
                    News(pageCount = count, style = style)
                    PantrixText("1 / 4", Modifier.pantrixTestTag(FOOTNOTE), style = PantrixTheme.typography.footnote)
                }
            }
        }
        assertDps(listOf(64.dp, 16.dp), bounds(POSITION).let { listOf(it.width, it.height) }, "four dots")
        // The dots are one thing to read: none of them is a thing of its own for a screen reader.
        onNodeWithTag(POSITION).onChildren().assertCountEquals(0)
        // A dot is too small a thing to touch: a press after the dots' middle asks for the next slide, and one before
        // it for the slide before, which the first has none of.
        onNodeWithTag(POSITION).performTouchInput { click(Offset(width * 7 / 8f, centerY)) }
        onNodeWithTag(POSITION).performTouchInput { click(Offset(width / 8f, centerY)) }
        assertEquals(listOf("1 by indicator"), asked)
        style = CarouselStyle(indicatorSize = 6.dp, indicatorGap = 12.dp)
        waitForIdle()
        assertDps(listOf(72.dp, 18.dp), bounds(POSITION).let { listOf(it.width, it.height) }, "of another size")
        style = null
        count = 10
        waitForIdle()
        assertDps(listOf(160.dp), listOf(bounds(POSITION).width), "ten dots")
        count = 11
        waitForIdle()
        val counted = bounds(POSITION).width
        assertTrue(counted < 80.dp, "eleven slides are counted, and not dotted: $counted wide")
        count = 4
        style = CarouselStyle(indicator = CarouselIndicator.Count)
        waitForIdle()
        assertTrue(bounds(POSITION).width < 64.dp, "four slides, counted by the style")
        // The count is written in the theme's footnote, and is said as the dots are, anew whenever it changes.
        val footnote = bounds(FOOTNOTE)
        assertDps(listOf(footnote.width, footnote.height), bounds(POSITION).let { listOf(it.width, it.height) })
        onNodeWithTag(POSITION)
            .assertTextEquals("1 / 4")
            .assert(hasContentDescription("Slide 1 of 4"))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
        style = CarouselStyle(indicator = CarouselIndicator.None)
        waitForIdle()
        onNodeWithTag(POSITION).assertDoesNotExist()
        style = null
        count = 1
        waitForIdle()
        onNodeWithTag(POSITION).assertDoesNotExist()
    }

    /**
     * Under a finger a dot is too small a thing to touch, and the dots are one thing to press: before their middle
     * for the slide before, after it for the slide after, mirrored where the reading runs from the right. The
     * platform makes a small thing as large as its touch target, so a press over or under the dots reaches them.
     */
    @Test
    fun under_a_finger_the_dots_are_one_thing_to_press_of_two_halves() = runComposeUiTest {
        var shown by mutableIntStateOf(1)
        var rtl by mutableStateOf(false)
        var loop by mutableStateOf(false)
        val asked = mutableListOf<String>()
        setContent {
            val heard: (PantrixUiEvent) -> Unit = { event ->
                if (event.component == "Carousel") asked += "${event.props["page"]} by ${event.props["via"]}"
            }
            TestTheme(analytics = heard) {
                val way = if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr
                CompositionLocalProvider(LocalLayoutDirection provides way) {
                    PantrixCarousel(
                        pageCount = 4,
                        currentPage = shown,
                        onPageChange = {},
                        loop = loop,
                        tagKey = "news"
                    ) {
                        Box(Modifier.fillMaxWidth().height(80.dp))
                    }
                }
            }
        }

        fun press(
            across: Float,
            over: Float = 0f
        ) {
            onNodeWithTag(POSITION).performTouchInput { click(Offset(width * across, centerY + over.dp.toPx())) }
            waitForIdle()
        }
        // On the fourth dot and on the first: the slides beside the second, and not the dots' own.
        press(across = 7 / 8f)
        press(across = 1 / 8f)
        // Just before the middle and just after it, and outside the dots: 6dp over them, in the room between them
        // and the slides, and 14dp under them. A press on the slides themselves is the slides' own.
        press(across = 0.49f, over = -14f)
        press(across = 0.51f, over = 22f)
        assertEquals(listOf("2 by indicator", "0 by indicator", "0 by indicator", "2 by indicator"), asked)
        asked.clear()
        // At an end of a row, the half that would turn past it asks for nothing; in a ring it goes round.
        shown = 0
        waitForIdle()
        press(across = 1 / 8f)
        press(across = 7 / 8f)
        loop = true
        waitForIdle()
        press(across = 1 / 8f)
        assertEquals(listOf("1 by indicator", "3 by indicator"), asked)
        asked.clear()
        loop = false
        shown = 1
        rtl = true
        waitForIdle()
        press(across = 7 / 8f)
        press(across = 1 / 8f)
        assertEquals(listOf("0 by indicator", "2 by indicator"), asked)
    }

    /**
     * An arrow that turns a slide away would leave the focus of what is in that slide off the screen, and the next
     * key with it. The slides take the focus instead. The focus of what is not in a slide, a button, stays.
     */
    @Test
    fun the_focus_of_what_is_in_a_slide_that_an_arrow_turns_away_goes_to_the_slides() = runComposeUiTest {
        var shown by mutableIntStateOf(0)
        setKeyboardContent {
            TestTheme {
                WithCarouselButtons {
                    PantrixCarousel(
                        pageCount = 3,
                        currentPage = shown,
                        onPageChange = { shown = it },
                        tagKey = "news"
                    ) { index ->
                        Box(Modifier.fillMaxWidth().height(80.dp)) {
                            PantrixText("Open ${index + 1}", Modifier.pantrixTestTag("open$index").clickable {})
                        }
                    }
                }
            }
        }
        onNodeWithTag("open0").requestFocus()
        onNodeWithTag("open0").assertIsFocused().performKeyInput { pressKey(Key.DirectionRight) }
        waitForIdle()
        assertEquals(2, slideOnScreen())
        onNodeWithTag(SLIDES).assertIsFocused()
        // From the slides themselves the arrows go on, and the focus is where it was.
        onNodeWithTag(SLIDES).performKeyInput { pressKey(Key.DirectionRight) }
        waitForIdle()
        assertEquals(3, slideOnScreen())
        onNodeWithTag(SLIDES).assertIsFocused()
        onNodeWithTag(PREVIOUS).requestFocus()
        onNodeWithTag(PREVIOUS).performKeyInput { pressKey(Key.DirectionLeft) }
        waitForIdle()
        assertEquals(2, slideOnScreen())
        onNodeWithTag(PREVIOUS).assertIsFocused()
    }

    /**
     * Told no height, the carousel is as tall as the slide on screen. On its way to a taller slide or a lower one it
     * is as tall as the way between the two is far gone: it does not jump to the taller as the turn begins, nor drop
     * from it as the turn ends, and what is under it does not jump with it.
     */
    @Test
    fun on_the_way_to_a_taller_slide_the_carousel_grows_with_the_way() = runComposeUiTest {
        growsWithTheWay(loop = false)
    }

    /** The same of a ring, whose slides stand in the pager's pages over and over. */
    @Test
    fun on_the_way_to_a_taller_slide_a_ring_grows_with_the_way() = runComposeUiTest {
        growsWithTheWay(loop = true)
    }

    private fun ComposeUiTest.growsWithTheWay(loop: Boolean) {
        var shown by mutableIntStateOf(0)
        setContent {
            TestTheme(motion = PantrixMotion(reduceMotion = false)) {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    PantrixCarousel(
                        pageCount = 3,
                        currentPage = shown,
                        onPageChange = {},
                        loop = loop,
                        tagKey = "news"
                    ) { index ->
                        Box(Modifier.fillMaxWidth().height(if (index == 1) 120.dp else 40.dp))
                    }
                    PantrixText("Under the carousel", Modifier.pantrixTestTag("under"))
                }
            }
        }

        fun heightsOnTheWayTo(slide: Int): List<Float> {
            mainClock.autoAdvance = false
            shown = slide
            val seen = mutableListOf<Float>()
            repeat(MANY_FRAMES) {
                advanceTimeByFrame()
                seen += bounds(SLIDES).height.value
                // What is under the carousel is under it at every frame: 12dp and the dots' 16dp further down.
                assertDps(listOf(bounds(SLIDES).bottom + 28.dp), listOf(bounds("under").top), "frame ${seen.size}")
                // A slide taller than the slides have come to is cut at their foot, and not drawn over the dots.
                val foot = bounds(SLIDES).bottom
                val deepest = (0..2).filter { isOnScreen(page(it)) }.maxOf { bounds(page(it)).bottom }
                assertTrue(deepest <= foot + 0.5.dp, "frame ${seen.size}: a slide reaches $deepest, under $foot")
            }
            mainClock.autoAdvance = true
            waitForIdle()
            return seen
        }
        assertDps(listOf(40.dp), listOf(bounds(SLIDES).height))
        val up = heightsOnTheWayTo(1)
        assertEquals(up.sorted(), up, "to a taller slide the carousel grows, and never back")
        assertEquals(listOf(40f, 120f), listOf(up.first(), up.last()))
        val steps = up.zipWithNext { one, next -> next - one }
        assertTrue(steps.max() < 40f, "the carousel jumps ${steps.max()}dp in a frame on its way up")
        assertTrue(up.distinct().size > 5, "the carousel is of ${up.distinct().size} heights on its way up")
        val down = heightsOnTheWayTo(2)
        assertEquals(down.sortedDescending(), down, "to a lower slide the carousel comes down, and never back")
        assertEquals(listOf(120f, 40f), listOf(down.first(), down.last()))
        val drops = down.zipWithNext { one, next -> one - next }
        assertTrue(drops.max() < 40f, "the carousel drops ${drops.max()}dp in a frame on its way down")
        assertTrue(down.distinct().size > 5, "the carousel is of ${down.distinct().size} heights on its way down")
    }

    /**
     * The slides are one stop for the keyboard. The arrows ask for the slide before and after, Home and End for
     * the first and the last, and at an end an arrow asks for nothing.
     */
    @Test
    fun the_arrow_keys_ask_for_the_slides_beside_and_home_and_end_for_the_first_and_the_last() = runComposeUiTest {
        var shown by mutableIntStateOf(1)
        val asked = mutableListOf<String>()
        val passed = mutableListOf<Key>()
        setContent {
            TestTheme(analytics = { asked += "${it.props["page"]} by ${it.props["via"]}" }) {
                val around = Modifier.onKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown) passed += event.key
                    false
                }
                Box(around) { News(page = shown, onPageChange = { shown = it }) }
            }
        }
        onNodeWithTag(SLIDES).requestFocus()

        fun press(key: Key) {
            onNodeWithTag(SLIDES).performKeyInput { pressKey(key) }
            waitForIdle()
        }
        press(Key.DirectionRight)
        press(Key.DirectionLeft)
        press(Key.MoveEnd)
        press(Key.DirectionRight)
        press(Key.MoveEnd)
        press(Key.MoveHome)
        press(Key.DirectionLeft)
        press(Key.Spacebar)
        assertEquals(listOf("2 by key", "1 by key", "3 by key", "0 by key"), asked)
        assertEquals(1, slideOnScreen())
        // A key that turned the slides is the carousel's own. One that turned nothing goes on to what is around
        // the carousel: an arrow at an end, and a key that is no arrow.
        assertEquals(listOf(Key.DirectionRight, Key.MoveEnd, Key.DirectionLeft, Key.Spacebar), passed)
    }

    /** Tab stops at the slides and at each button that can be pressed, and at no dot: the arrows are for those. */
    @Test
    fun the_keyboard_stops_at_the_slides_and_the_buttons_and_at_no_dot() = runComposeUiTest {
        setKeyboardContent { TestTheme { WithCarouselButtons { News(page = 1) } } }
        onNodeWithTag(SLIDES).requestFocus()
        onNodeWithTag(SLIDES).assertIsFocused()
        listOf(PREVIOUS, NEXT).forEach { stop ->
            onNode(isFocused()).performKeyInput { pressKey(Key.Tab) }
            onNodeWithTag(stop).assertIsFocused()
        }
    }

    /**
     * A button at the end it turns to can no longer be pressed, and what cannot be pressed takes no focus. The
     * focus it had goes to the slides, which the arrows turn: it is not dropped, for Tab to begin again at the
     * window's start. A button that reaches its end without the focus takes it from nothing.
     */
    @Test
    fun the_focus_of_a_button_that_reaches_its_end_goes_to_the_slides() = runComposeUiTest {
        var shown by mutableIntStateOf(2)
        setKeyboardContent {
            TestTheme {
                WithCarouselButtons {
                    Column {
                        News(page = shown, onPageChange = { shown = it })
                        Styled(CarouselStyle(controls = CarouselControls.Always), "other")
                    }
                }
            }
        }
        onNodeWithTag(NEXT).requestFocus()
        onNodeWithTag(NEXT).performKeyInput { pressKey(Key.Enter) }
        waitForIdle()
        assertEquals(4, slideOnScreen())
        onNodeWithTag(NEXT).assertIsNotEnabled()
        onNodeWithTag(SLIDES).assertIsFocused()
        onNodeWithTag(PREVIOUS).requestFocus()
        repeat(3) {
            onNodeWithTag(PREVIOUS).assertIsFocused().performKeyInput { pressKey(Key.Enter) }
            waitForIdle()
        }
        assertEquals(1, slideOnScreen())
        onNodeWithTag(SLIDES).assertIsFocused()
        // The focus is on another carousel's button while this one is told its last slide: it stays there.
        onNodeWithTag("Carousel_other.Control_next").requestFocus()
        shown = 3
        waitForIdle()
        onNodeWithTag(NEXT).assertIsNotEnabled()
        onNodeWithTag("Carousel_other.Control_next").assertIsFocused()
    }

    /** What a key turns to, by the way the reading runs: an arrow at an end stays, and another key turns nothing. */
    @Test
    fun a_key_turns_to_the_slide_beside_by_the_way_the_reading_runs() {
        fun turned(
            key: Key,
            from: Int,
            forward: Int = 1,
            count: Int = 5,
            loop: Boolean = false
        ) = key.turnedFrom(from, forward, CarouselRing(count, loop))
        val right = Key.DirectionRight
        val left = Key.DirectionLeft
        val four = listOf(right, left, Key.MoveHome, Key.MoveEnd)
        assertEquals(listOf(3, 1, 0, 4), four.map { turned(it, 2) })
        assertEquals(listOf(1, 3), listOf(right, left).map { turned(it, 2, forward = -1) })
        assertEquals(listOf(4, 0), listOf(turned(right, 4), turned(left, 0)), "at an end")
        assertEquals(listOf(0, 4), listOf(turned(right, 0, forward = -1), turned(left, 4, forward = -1)))
        assertEquals(listOf(0, 0, 0, 0), four.map { turned(it, 0, count = 0) }, "among no slides")
        // In a ring the arrows go round its ends, and Home and End go where they go in a row.
        assertEquals(listOf(0, 3, 0, 4), four.map { turned(it, 4, loop = true) }, "at a ring's last slide")
        assertEquals(listOf(1, 4, 0, 4), four.map { turned(it, 0, loop = true) }, "at a ring's first slide")
        assertEquals(listOf(4, 1), listOf(right, left).map { turned(it, 0, forward = -1, loop = true) })
        // An arrow is a step on or back, by the way the reading runs; no other key is a step.
        assertEquals(listOf(1, -1, 0, 0), four.map { it.stepsAlong(1) })
        assertEquals(listOf(-1, 1, 0, 0), four.map { it.stepsAlong(-1) })
        assertEquals(0, Key.Enter.stepsAlong(1))
        listOf(Key.Enter, Key.Spacebar, Key.Tab, Key.DirectionUp, Key.DirectionDown).forEach { other ->
            assertNull(turned(other, 2), "$other turns the slides")
        }
    }

    /**
     * A screen reader is told the carousel's name before what it holds. Where the carousel is, is one thing to read,
     * in the theme's language, and it is said again when the slide changes.
     */
    @Test
    fun a_screen_reader_is_told_the_carousel_s_name_and_where_it_is() = runComposeUiTest {
        var shown by mutableIntStateOf(1)
        setContent {
            TestTheme {
                Column {
                    News(page = shown, contentDescription = "Latest news")
                    Styled(null, "unnamed")
                }
            }
        }
        val carousel = onNodeWithTag(CAROUSEL)
        carousel.assert(SemanticsMatcher.expectValue(SemanticsProperties.IsTraversalGroup, true))
        val named = SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf("Latest news"))
        val unnamed = SemanticsMatcher.keyNotDefined(SemanticsProperties.ContentDescription)
        carousel.assert(named)
        onNodeWithTag("Carousel_unnamed").assert(unnamed)
        onNodeWithTag(POSITION)
            .assert(hasContentDescription("Slide 2 of 4"))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
        shown = 3
        waitForIdle()
        onNodeWithTag(POSITION).assert(hasContentDescription("Slide 4 of 4"))
    }

    @Test
    fun the_buttons_and_where_the_carousel_is_are_said_in_the_theme_s_language() = runComposeUiTest {
        setContent { TestTheme(locale = PantrixLocale.Turkish) { WithCarouselButtons { News(page = 1) } } }
        onNodeWithTag(PREVIOUS).assert(hasContentDescription("Önceki slayt"))
        onNodeWithTag(NEXT).assert(hasContentDescription("Sonraki slayt"))
        onNodeWithTag(POSITION).assert(hasContentDescription("Slayt 2 / 4"))
    }

    /**
     * A slide is as wide as the carousel, less the style's room at each side, in which its neighbours show; the
     * style's spacing is between two slides. The rooms follow the density.
     */
    @Test
    fun a_slide_is_as_wide_as_the_carousel_less_the_room_its_neighbours_show_in() = runComposeUiTest {
        var style by mutableStateOf<CarouselStyle?>(null)
        var density by mutableStateOf(PantrixDensity.Comfortable)
        lateinit var pixels: Density
        setContent {
            TestTheme(density = density) {
                pixels = LocalDensity.current
                Box(Modifier.requiredWidth(300.dp)) { News(page = 1, style = style) }
            }
        }
        val whole = bounds(CAROUSEL)
        assertDps(listOf(300.dp, whole.left, whole.right), bounds(page(1)).let { listOf(it.width, it.left, it.right) })
        style = CarouselStyle(peek = 24.dp, pageSpacing = 12.dp)
        waitForIdle()
        val slide = bounds(page(1))
        assertDps(listOf(252.dp, 24.dp), listOf(slide.width, slide.left - whole.left), "beside its neighbours")
        assertDps(listOf(12.dp, 12.dp), listOf(bounds(page(2)).left - slide.right, slide.left - bounds(page(0)).right))
        density = PantrixDensity.Spacious
        waitForIdle()
        val scaled = CarouselStyle(peek = 24.dp, pageSpacing = 12.dp).scaled(PantrixDensity.Spacious.scale)
        val peek = with(pixels) { scaled.peek.roundToPx().toDp() }
        val spacing = with(pixels) { scaled.pageSpacing.roundToPx().toDp() }
        assertTrue(peek > 24.dp && spacing > 12.dp, "a spacious theme is no roomier: $peek, $spacing")
        val roomy = bounds(page(1))
        assertDps(listOf(300.dp - peek * 2, peek), listOf(roomy.width, roomy.left - whole.left), "in a spacious theme")
        assertDps(listOf(spacing), listOf(bounds(page(2)).left - roomy.right), "between two slides there")
    }

    /**
     * Under the slides, the style's room away: what says where the carousel is in the middle, and the buttons at
     * the two ends. The slides take what is left of a height the carousel is told, and their own where it is told
     * none.
     */
    @Test
    @Suppress("LongMethod") // Each room, under the slides of a carousel told no height and of one told its height.
    fun what_is_under_the_slides_stands_the_style_s_room_from_them() = runComposeUiTest {
        var style by mutableStateOf<CarouselStyle?>(null)
        val swiped = mutableListOf<Int>()
        setContent {
            TestTheme {
                WithCarouselButtons {
                    Column {
                        Box(Modifier.requiredWidth(300.dp)) { News(page = 1, style = style) }
                        Box(Modifier.requiredWidth(300.dp).height(200.dp)) {
                            PantrixCarousel(
                                pageCount = 3,
                                currentPage = 0,
                                onPageChange = {},
                                style = style,
                                tagKey = "tall"
                            ) {
                                Box(Modifier.fillMaxSize())
                            }
                        }
                        PantrixCarousel(
                            pageCount = 3,
                            currentPage = 0,
                            onPageChange = { swiped += it },
                            modifier = Modifier.requiredWidth(300.dp).height(120.dp),
                            style = style,
                            tagKey = "own"
                        ) {
                            Box(Modifier.fillMaxWidth().height(40.dp))
                        }
                    }
                }
            }
        }

        fun rooms(): List<Dp> {
            val whole = bounds(CAROUSEL)
            val slides = bounds(SLIDES)
            val position = bounds(POSITION)
            val previous = bounds(PREVIOUS)
            val next = bounds(NEXT)
            return listOf(
                slides.top - whole.top,
                slides.height,
                previous.top - slides.bottom,
                whole.bottom - previous.bottom,
                previous.left - whole.left,
                whole.right - next.right,
                (position.left + position.right) / 2 - (whole.left + whole.right) / 2,
                (position.top + position.bottom) / 2 - (previous.top + previous.bottom) / 2,
                next.top - previous.top
            )
        }
        // A button is drawn 8dp inside its touch target of 48dp, which stands the style's 12dp under the slides.
        assertDps(listOf(0.dp, 80.dp, 20.dp, 8.dp, 8.dp, 8.dp, 0.dp, 0.dp, 0.dp), rooms(), "under the slides")
        // The slides have what is left of 200dp over the room and the buttons' targets.
        val tall = "Carousel_tall.Slides_view"
        assertDps(listOf(200.dp, 140.dp), listOf(bounds("Carousel_tall").height, bounds(tall).height))
        // A height its own modifier tells it is one the carousel is to have: the slides have what is left of it
        // though they ask for 40dp, the buttons stand at its foot, and a lower slide is at the slides' top.
        val own = "Carousel_own.Slides_view"
        assertDps(listOf(120.dp, 60.dp), listOf(bounds("Carousel_own").height, bounds(own).height))
        assertDps(listOf(300.dp, 300.dp), listOf(bounds("Carousel_own").width, bounds(own).width))
        val foot = bounds("Carousel_own.Control_previous")
        val rooms = listOf(bounds("Carousel_own").bottom - foot.bottom, foot.top - bounds(own).bottom)
        assertDps(listOf(8.dp, 20.dp), rooms, "the buttons at the foot of a height that is told")
        val low = bounds("Carousel_own.Page_0")
        assertDps(listOf(40.dp, 0.dp), listOf(low.height, low.top - bounds(own).top), "a slide lower than its room")
        // The room is the slides' to be swiped in, under a lower slide too: 8 pixels over its foot.
        onNodeWithTag(own).performTouchInput {
            swipe(start = Offset(width * 0.8f, height - 8f), end = Offset(width * 0.2f, height - 8f))
        }
        waitForIdle()
        assertEquals(listOf(1), swiped, "a swipe under a lower slide")
        style = CarouselStyle(indicatorSpacing = 20.dp)
        waitForIdle()
        assertDps(listOf(0.dp, 80.dp, 28.dp, 8.dp, 8.dp, 8.dp, 0.dp, 0.dp, 0.dp), rooms(), "further under them")
        assertDps(listOf(132.dp), listOf(bounds(tall).height), "of a height it is told")
        // Without the buttons the dots alone are under the slides, and nothing where the style shows neither.
        style = CarouselStyle(controls = CarouselControls.Never)
        waitForIdle()
        val dots = bounds(POSITION)
        assertDps(listOf(12.dp, 0.dp), listOf(dots.top - bounds(SLIDES).bottom, bounds(CAROUSEL).bottom - dots.bottom))
        style = CarouselStyle(controls = CarouselControls.Never, indicator = CarouselIndicator.None)
        waitForIdle()
        assertDps(listOf(80.dp, 200.dp), listOf(bounds(CAROUSEL).height, bounds(tall).height))
        // Without what says where the carousel is, the buttons are under the slides still, at the two ends.
        style = CarouselStyle(indicator = CarouselIndicator.None)
        waitForIdle()
        onNodeWithTag(POSITION).assertDoesNotExist()
        val whole = bounds(CAROUSEL)
        val ends = listOf(bounds(PREVIOUS).left, bounds(NEXT).right)
        assertDps(listOf(whole.left + 8.dp, whole.right - 8.dp), ends, "the buttons alone")
    }

    /**
     * On a page that scrolls the carousel is told no height. The slides are as tall as they ask to be there, with
     * what is under them the style's room away: they do not give way to it, and are not left with no height.
     */
    @Test
    fun on_a_page_that_scrolls_the_slides_are_as_tall_as_they_ask_to_be() = runComposeUiTest {
        var style by mutableStateOf<CarouselStyle?>(null)
        setContent {
            TestTheme {
                WithCarouselButtons {
                    Column(Modifier.verticalScroll(rememberScrollState())) { News(page = 1, style = style) }
                }
            }
        }
        // A button's touch target is 48dp, 12dp under the slides, and the button is drawn 8dp inside it.
        assertDps(listOf(80.dp, 140.dp), listOf(bounds(SLIDES).height, bounds(CAROUSEL).height))
        assertDps(listOf(20.dp), listOf(bounds(PREVIOUS).top - bounds(SLIDES).bottom))
        onNodeWithTag(page(1)).assertIsDisplayed()
        style = CarouselStyle(controls = CarouselControls.Never, indicator = CarouselIndicator.None)
        waitForIdle()
        assertDps(listOf(80.dp, 80.dp), listOf(bounds(SLIDES).height, bounds(CAROUSEL).height))
    }

    /** One slide has nothing to turn to and nothing to tell; none is an empty carousel; fewer than none is refused. */
    @Test
    fun a_carousel_of_one_slide_or_of_none_has_nothing_under_it() = runComposeUiTest {
        var count by mutableIntStateOf(1)
        val asked = mutableListOf<Int>()
        setContent {
            TestTheme {
                WithCarouselButtons {
                    News(page = 3, onPageChange = { asked += it }, pageCount = count)
                }
            }
        }
        listOf(1, 0).forEach { slides ->
            count = slides
            waitForIdle()
            listOf(PREVIOUS, NEXT, POSITION).forEach { part -> onNodeWithTag(part).assertDoesNotExist() }
            onNodeWithTag(CAROUSEL).assertExists()
        }
        // With slides again, and fewer than the caller's slide: the carousel is on the last, and asks for nothing.
        count = 2
        waitForIdle()
        assertEquals(2, slideOnScreen())
        onNodeWithTag(POSITION).assert(hasContentDescription("Slide 2 of 2"))
        onNodeWithTag(NEXT).assertIsNotEnabled()
        assertTrue(asked.isEmpty(), "a carousel whose slides changed asked for $asked")
    }

    /** A carousel that begins with no slides has no slide to be as tall as: it is there, and takes no room. */
    @Test
    fun a_carousel_that_begins_with_no_slides_is_there_and_takes_no_room() = runComposeUiTest {
        setContent { TestTheme { News(pageCount = 0) } }
        onNodeWithTag(CAROUSEL).assertExists()
        assertDps(listOf(0.dp, 0.dp), listOf(bounds(CAROUSEL).height, bounds(SLIDES).height), "with no slides")
        listOf(PREVIOUS, NEXT, POSITION).forEach { part -> onNodeWithTag(part).assertDoesNotExist() }
    }

    @Test
    fun fewer_slides_than_none_are_refused_as_the_carousel_is_composed() = runComposeUiTest {
        val refused = assertFailsWith<IllegalArgumentException> {
            setContent { TestTheme { News(pageCount = -1) } }
        }
        assertTrue("-1" in refused.message.orEmpty(), "the refusal says the number: ${refused.message}")
    }

    /** The parts are named inside a carousel with a key, and by themselves in one without. */
    @Test
    fun the_parts_are_named_inside_their_carousel() = runComposeUiTest {
        setContent {
            TestTheme {
                WithCarouselButtons {
                    Column {
                        News(page = 1, modifier = Modifier.requiredWidth(200.dp))
                        PantrixCarousel(pageCount = 2, currentPage = 0, onPageChange = {}) {
                            Box(Modifier.height(40.dp))
                        }
                    }
                }
            }
        }
        listOf(CAROUSEL, SLIDES, page(1), PREVIOUS, NEXT, POSITION).forEach { tag -> onNodeWithTag(tag).assertExists() }
        // The caller's modifier is the carousel's own: the node that has its tag is as wide as it is told.
        assertDps(listOf(200.dp), listOf(bounds(CAROUSEL).width), "as wide as its modifier says")
        listOf("Slides_view", "Page_0", "Control_previous", "Control_next", "Indicator_position").forEach { tag ->
            onNodeWithTag(tag).assertExists()
        }
    }

    /** The slides' focus ring is inside their edges, where a ring around them would be cut at the window's sides. */
    @Test
    fun the_slides_ring_is_inside_their_edges() = runComposeUiTest {
        setKeyboardContent { ColorPage { News(page = 1, modifier = Modifier.requiredWidth(160.dp)) } }
        val ring = LIGHT_THEME.focusRing
        assertNull(drawnAs(CAROUSEL).boundsOf(ring), "a ring where nothing has the focus")
        onNodeWithTag(SLIDES).requestFocus()
        waitForIdle()
        val slides = drawnAs(SLIDES)
        val drawn = slides.boundsOf(ring)?.let { listOf(it.left, it.top, it.right, it.bottom) }
        assertEquals(listOf(0, 0, slides.width, slides.height), drawn, "the ring runs along the slides' own edges")
        assertEquals(ring, slides[slides.width / 2, 1], "the ring along the top edge")
        assertEquals(ring, slides[1, 1], "the ring in the slides' corner: it is a rectangle, as the slides are")
    }

    /** The slide the carousel says it is on, counted from one: what a screen reader is told. */
    private fun ComposeUiTest.slideOnScreen(): Int {
        val said = onNodeWithTag(POSITION).fetchSemanticsNode().config[SemanticsProperties.ContentDescription].single()
        return said.removePrefix("Slide ").substringBefore(" of").toInt()
    }

    private fun ComposeUiTest.bounds(tag: String): DpRect = onNodeWithTag(tag).getBoundsInRoot()

    private fun ComposeUiTest.isOnScreen(tag: String): Boolean =
        onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    /**
     * The slide [index] fills the carousel from side to side. A slide on its way is cut at the carousel's edge, and
     * its bounds end there: both of its edges say whether it is in its place.
     */
    private fun ComposeUiTest.assertInItsPlace(index: Int) {
        val whole = bounds(CAROUSEL)
        val slide = bounds(page(index))
        assertDps(listOf(whole.left, whole.right), listOf(slide.left, slide.right), "slide ${index + 1} in its place")
    }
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

/** Four slides of 80dp, each with its number written in it, in a carousel keyed `news`. */
@Composable
@SuppressLint("ModifierParameter") // The helper's own modifier, given by name where a test needs it.
private fun News(
    page: Int = 0,
    onPageChange: (Int) -> Unit = {},
    pageCount: Int = 4,
    style: CarouselStyle? = null,
    modifier: Modifier = Modifier,
    swipeEnabled: Boolean = true,
    contentDescription: String? = null
) {
    PantrixCarousel(
        pageCount = pageCount,
        currentPage = page,
        onPageChange = onPageChange,
        modifier = modifier,
        contentDescription = contentDescription,
        swipeEnabled = swipeEnabled,
        style = style,
        tagKey = "news"
    ) { index ->
        Box(Modifier.fillMaxWidth().height(80.dp)) { PantrixText("Slide ${index + 1}") }
    }
}

/** A carousel of three low slides in [style], keyed [key]. */
@Composable
private fun Styled(
    style: CarouselStyle?,
    key: String
) {
    PantrixCarousel(pageCount = 3, currentPage = 0, onPageChange = {}, style = style, tagKey = key) {
        Box(Modifier.fillMaxWidth().height(24.dp))
    }
}

private fun page(index: Int): String = "$CAROUSEL.Page_$index"

/** Android's touch target. */
private val TOUCH_TARGET = 48.dp

/** The frames in which a carousel hears of a slide and is on it, where it does not turn: far fewer than a turn. */
private const val FRAMES_TO_BE_TOLD = 3

/** How long a finger is held still for what it holds to have no speed left. */
private const val AT_REST_MILLIS = 500L

/** More frames than a carousel takes to turn a slide: a turn that does not end is a failure, and not a hang. */
private const val MANY_FRAMES = 120

private const val CAROUSEL = "Carousel_news"
private const val SLIDES = "$CAROUSEL.Slides_view"
private const val PREVIOUS = "$CAROUSEL.Control_previous"
private const val NEXT = "$CAROUSEL.Control_next"
private const val POSITION = "$CAROUSEL.Indicator_position"

/** A text in the theme's footnote, beside the carousel: what a count is as large as. */
private const val FOOTNOTE = "footnote"
