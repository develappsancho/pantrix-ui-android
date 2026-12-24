package com.pantrixui.android.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.carousel.PantrixCarousel
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.advanceTimeBy
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * A carousel that turns by itself: when it asks for the next slide, what makes it wait, the button that stops it and
 * lets it turn again, and what it does not do where the theme's motion is reduced.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class CarouselAutoAdvanceTest {
    /**
     * So long after it came to a slide, and no sooner, the carousel asks for the slide after, saying that it asked
     * by itself; after the last slide it asks for the first, in a row as in a ring.
     */
    @Test
    fun a_carousel_that_turns_by_itself_asks_for_the_slide_after_when_its_time_is_up() = runComposeUiTest {
        var shown by mutableIntStateOf(2)
        val analytics = RecordingAnalytics()
        setContent {
            Moving(analytics = analytics::track) {
                Show(page = shown, onPageChange = { shown = it })
            }
        }
        stay(almost = true)
        val early = analytics.eventsOf("Carousel")
        assertTrue(early.isEmpty(), "a carousel asked for a slide before its time: $early")
        assertEquals(3, slideOnScreen())
        stay(rest = true)
        assertEquals(4, slideOnScreen())
        stay()
        assertEquals(1, slideOnScreen())
        stay()
        assertEquals(2, slideOnScreen())
        val changes = analytics.eventsOf("Carousel")
        assertEquals(
            listOf("3 by auto", "0 by auto", "1 by auto"),
            changes.map { "${it.props["page"]} by ${it.props["via"]}" }
        )
        assertEquals(listOf("change" to CAROUSEL), changes.map { it.action to it.testTag }.distinct())
    }

    /** A caller that keeps its slide is asked once, as for a swipe, and not again at every turn of the clock. */
    @Test
    fun a_caller_that_keeps_its_slide_is_asked_once_by_a_carousel_that_turns_by_itself() = runComposeUiTest {
        val asked = mutableListOf<Int>()
        setContent { Moving { Show(page = 1, onPageChange = { asked += it }) } }
        repeat(3) { stay() }
        assertEquals(listOf(2), asked)
        assertEquals(2, slideOnScreen())
    }

    /** A carousel that is given another time takes it at once, and does not wait out the time it had. */
    @Test
    fun a_carousel_given_another_time_takes_it_at_once() = runComposeUiTest {
        var millis by mutableIntStateOf(STAY * 4)
        var shown by mutableIntStateOf(0)
        setContent { Moving { Show(page = shown, onPageChange = { shown = it }, millis = millis) } }
        stay()
        assertEquals(1, slideOnScreen(), "a carousel turned in a quarter of its time")
        millis = STAY
        waitForIdle()
        stay()
        assertEquals(2, slideOnScreen(), "a carousel waits out the time it had before")
    }

    /** A turn by the reader begins the wait anew: the carousel does not turn again a moment after it was turned. */
    @Test
    fun a_turn_by_the_reader_begins_the_wait_anew() = runComposeUiTest {
        var shown by mutableIntStateOf(0)
        val asked = mutableListOf<String>()
        setContent {
            val heard: (PantrixUiEvent) -> Unit = { event ->
                if (event.component == "Carousel") asked += "${event.props["page"]} by ${event.props["via"]}"
            }
            Moving(analytics = heard) { Show(page = shown, onPageChange = { shown = it }) }
        }
        stay(almost = true)
        // Told a slide by its caller, as a reader's own button outside the carousel does.
        shown = 2
        waitForIdle()
        stay(almost = true)
        assertTrue(asked.isEmpty(), "a carousel that was turned a moment ago turned by itself: $asked")
        stay(rest = true)
        assertEquals(listOf("3 by auto"), asked)
    }

    /**
     * The carousel waits while a mouse is over it, while the keyboard's focus is in it and while a finger is on it,
     * and takes its whole time again when it is let go.
     */
    @Test
    fun a_carousel_that_turns_by_itself_waits_while_it_is_held() = runComposeUiTest {
        var shown by mutableIntStateOf(0)
        setKeyboardContent {
            Moving {
                Column {
                    Show(page = shown, onPageChange = { shown = it })
                    Box(Modifier.pantrixTestTag(OUTSIDE).size(40.dp).focusable())
                }
            }
        }

        fun held(
            what: String,
            take: () -> Unit,
            letGo: () -> Unit
        ) = Triple(what, take, letGo)
        val holds = listOf(
            held(
                "a mouse over it",
                { onNodeWithTag(VIEW).performMouseInput { moveTo(center) } },
                { onNodeWithTag(OUTSIDE).performMouseInput { moveTo(center) } }
            ),
            held(
                "the focus in it",
                { onNodeWithTag(VIEW).requestFocus() },
                { onNodeWithTag(OUTSIDE).requestFocus() }
            ),
            held(
                "the focus on what is in a slide",
                { onNodeWithTag("in${slideOnScreen() - 1}").requestFocus() },
                { onNodeWithTag(OUTSIDE).requestFocus() }
            ),
            held(
                "a finger on it",
                { onNodeWithTag(VIEW).performTouchInput { down(center) } },
                { onNodeWithTag(VIEW).performTouchInput { up() } }
            )
        )
        holds.forEachIndexed { turn, (what, take, letGo) ->
            stay(almost = true)
            take()
            waitForIdle()
            // Four slides, which the carousel goes round by itself: the first comes after the fourth.
            val held = turn % SLIDES + 1
            repeat(2) { stay() }
            assertEquals(held, slideOnScreen(), "with $what the carousel turned by itself")
            letGo()
            waitForIdle()
            stay(almost = true)
            assertEquals(held, slideOnScreen(), "let go by $what, the carousel did not take its whole time again")
            stay(rest = true)
            assertEquals(held % SLIDES + 1, slideOnScreen(), "let go by $what")
        }
    }

    /**
     * The focus a keyboard brings into the carousel holds it. A mouse pressed elsewhere takes that focus away, as
     * Android does with one pressed on nothing that takes it, and the carousel turns again.
     */
    @Test
    fun a_keyboard_s_focus_holds_the_carousel_until_a_mouse_is_pressed_elsewhere() = runComposeUiTest {
        setKeyboardContent {
            Moving {
                var shown by remember { mutableIntStateOf(0) }
                Column {
                    Show(page = shown, onPageChange = { shown = it })
                    Box(Modifier.pantrixTestTag(OUTSIDE).size(40.dp).focusable())
                }
            }
        }
        onNodeWithTag(VIEW).requestFocus()
        repeat(2) { stay() }
        assertEquals(1, slideOnScreen(), "with the keyboard in it the carousel turned by itself")
        onNodeWithTag(OUTSIDE).performMouseInput { click() }
        waitForIdle()
        onNodeWithTag(VIEW).assertIsNotFocused()
        stay()
        assertEquals(2, slideOnScreen(), "with the mouse gone the carousel stood still")
    }

    /**
     * Beside the dots is a button that stops the carousel and lets it turn again, named for what a press on it
     * does. Stopped, the carousel turns only when it is turned. Let to turn again by the reader's own word, it
     * turns with the focus on that button, which it would wait for otherwise.
     */
    @Test
    fun the_button_stops_the_carousel_and_lets_it_turn_again() = runComposeUiTest {
        var shown by mutableIntStateOf(0)
        val analytics = RecordingAnalytics()
        setKeyboardContent {
            Moving(analytics = analytics::track) {
                WithCarouselButtons {
                    Column {
                        Show(page = shown, onPageChange = { shown = it })
                        Box(Modifier.pantrixTestTag(OUTSIDE).size(40.dp).focusable())
                    }
                }
            }
        }
        onNodeWithTag(PAUSE).assert(hasContentDescription("Pause slides")).requestFocus()
        onNodeWithTag(PAUSE).performKeyInput { pressKey(Key.Enter) }
        waitForIdle()
        onNodeWithTag(PAUSE).assert(hasContentDescription("Play slides")).assertIsFocused()
        // With the focus taken elsewhere, nothing holds the carousel but the reader's word.
        onNodeWithTag(OUTSIDE).requestFocus()
        repeat(3) { stay() }
        assertEquals(1, slideOnScreen(), "a carousel that was stopped turned by itself")
        onNodeWithTag(NEXT).performClick()
        waitForIdle()
        onNodeWithTag(OUTSIDE).requestFocus()
        repeat(2) { stay() }
        assertEquals(2, slideOnScreen(), "a stopped carousel that was turned went on by itself")
        onNodeWithTag(PAUSE).requestFocus()
        onNodeWithTag(PAUSE).performKeyInput { pressKey(Key.Enter) }
        waitForIdle()
        onNodeWithTag(PAUSE).assert(hasContentDescription("Pause slides")).assertIsFocused()
        stay()
        assertEquals(3, slideOnScreen(), "let to turn again, the carousel waits for the focus to leave its button")
        assertEquals(
            listOf("pause" to emptyMap(), "change" to mapOf("page" to "1", "via" to "next"), "play" to emptyMap()),
            analytics.eventsOf("Carousel").take(3).map { it.action to it.props }
        )
        assertEquals(listOf(CAROUSEL), analytics.eventsOf("Carousel").map { it.testTag }.distinct())
    }

    /** The button is said in the theme's language, and stands between the two buttons that turn the slides. */
    @Test
    fun the_button_is_named_in_the_theme_s_language_and_is_a_stop_between_the_two_others() = runComposeUiTest {
        setKeyboardContent {
            Moving(locale = PantrixLocale.Turkish) {
                WithCarouselButtons {
                    Show(page = 1, onPageChange = {})
                }
            }
        }
        onNodeWithTag(PAUSE).assert(hasContentDescription("Slaytları duraklat")).performClick()
        waitForIdle()
        onNodeWithTag(PAUSE).assert(hasContentDescription("Slaytları oynat"))
        onNodeWithTag(VIEW).requestFocus()
        // After the slides, what is in the slide on screen, and nothing of the slides that are not; then the three
        // buttons, the one that stops the carousel between the two that turn it.
        listOf("in1", PREVIOUS, PAUSE, NEXT).forEach { stop ->
            onNode(isFocused()).performKeyInput { pressKey(Key.Tab) }
            onNodeWithTag(stop).assertIsFocused()
        }
    }

    /**
     * While the carousel turns by itself, where it is is not said anew at every turn: a screen reader reads it when
     * its reader asks. Stopped by the button, or held by the focus, it is turned by the reader, and says where it is
     * as any carousel does.
     */
    @Test
    fun a_carousel_that_is_turning_by_itself_does_not_break_in_on_a_screen_reader() = runComposeUiTest {
        setKeyboardContent { Moving { Show(page = 1, onPageChange = {}) } }
        val polite = SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite)
        val quiet = SemanticsMatcher.keyNotDefined(SemanticsProperties.LiveRegion)
        onNodeWithTag(POSITION).assert(hasContentDescription("Slide 2 of 4")).assert(quiet)
        onNodeWithTag(VIEW).requestFocus()
        waitForIdle()
        onNodeWithTag(POSITION).assert(polite)
        onNodeWithTag(PAUSE).performClick()
        waitForIdle()
        onNodeWithTag(POSITION).assert(polite)
        onNodeWithTag(PAUSE).performClick()
        waitForIdle()
        onNodeWithTag(POSITION).assert(quiet)
    }

    /**
     * Where the theme's motion is reduced the carousel does not turn by itself, and has no button for what it does
     * not do; neither does a carousel of one slide, which has nowhere to turn, or one that is given no time.
     */
    @Test
    fun a_carousel_does_not_turn_by_itself_where_motion_is_reduced_or_it_has_nowhere_to_turn() = runComposeUiTest {
        var reduced by mutableStateOf(true)
        var count by mutableIntStateOf(4)
        var millis by mutableIntStateOf(STAY)
        val asked = mutableListOf<Int>()
        setContent {
            TestTheme(motion = PantrixMotion(reduceMotion = reduced)) {
                Show(page = 0, onPageChange = { asked += it }, pageCount = count, millis = millis)
            }
        }
        listOf(Triple(true, 4, STAY), Triple(false, 1, STAY), Triple(false, 4, 0)).forEach { (still, slides, time) ->
            reduced = still
            count = slides
            millis = time
            waitForIdle()
            repeat(2) { stay() }
            onNodeWithTag(PAUSE).assertDoesNotExist()
            assertTrue(asked.isEmpty(), "reduced: $still, $slides slides, $time ms: asked for $asked")
        }
        reduced = false
        count = 4
        millis = STAY
        waitForIdle()
        onNodeWithTag(PAUSE).assertExists()
        stay()
        assertEquals(listOf(1), asked)
    }

    /**
     * A finger that is on the carousel as it stops turning by itself, and is lifted while nothing looks for it, has
     * let go: when the carousel turns by itself again, it does not wait for a finger that is long gone.
     */
    @Test
    fun a_hold_that_ends_while_the_carousel_does_not_turn_by_itself_is_over() = runComposeUiTest {
        var reduced by mutableStateOf(false)
        var shown by mutableIntStateOf(0)
        setContent {
            TestTheme(motion = PantrixMotion(reduceMotion = reduced)) {
                Show(page = shown, onPageChange = { shown = it })
            }
        }
        onNodeWithTag(VIEW).performTouchInput { down(center) }
        waitForIdle()
        reduced = true
        waitForIdle()
        onNodeWithTag(VIEW).performTouchInput { up() }
        waitForIdle()
        reduced = false
        waitForIdle()
        stay()
        assertEquals(2, slideOnScreen(), "the carousel waits for a finger that was lifted")
        // The same of a mouse that was over it, and went elsewhere while nothing looked for it.
        onNodeWithTag(VIEW).performMouseInput { moveTo(center) }
        waitForIdle()
        reduced = true
        waitForIdle()
        onNodeWithTag(VIEW).performMouseInput { moveTo(Offset(centerX, height + FAR_PX)) }
        waitForIdle()
        reduced = false
        waitForIdle()
        stay()
        assertEquals(3, slideOnScreen(), "the carousel waits for a mouse it last saw over it")
    }

    @Test
    fun less_than_no_time_is_refused_as_the_carousel_is_composed() = runComposeUiTest {
        val refused = assertFailsWith<IllegalArgumentException> {
            setContent { Moving { Show(page = 0, onPageChange = {}, millis = -1) } }
        }
        assertTrue("-1" in refused.message.orEmpty(), "the refusal says the number: ${refused.message}")
    }

    /** The button is as small as the smallest button, and a finger beside it presses it still. */
    @Test
    fun a_finger_beside_the_button_presses_it() = runComposeUiTest {
        setContent { Moving { Show(page = 1, onPageChange = {}) } }
        onNodeWithTag(PAUSE).assert(hasContentDescription("Pause slides"))
        onNodeWithTag(PAUSE).performTouchInput { click(Offset(-BESIDE_PX, centerY)) }
        waitForIdle()
        onNodeWithTag(PAUSE).assert(hasContentDescription("Play slides"))
    }

    /**
     * Lets the carousel's time on a slide pass, and the turn that follows it end. [almost] stops a little short of
     * the time, and [rest] is the little that was left.
     */
    private fun ComposeUiTest.stay(
        almost: Boolean = false,
        rest: Boolean = false
    ) {
        val time = when {
            almost -> STAY - SLACK
            rest -> SLACK * 2
            else -> STAY + SLACK
        }
        advanceTimeBy(time.toLong())
        waitForIdle()
    }

    private fun ComposeUiTest.slideOnScreen(): Int {
        val said = onNodeWithTag(POSITION).fetchSemanticsNode().config[SemanticsProperties.ContentDescription].single()
        return said.removePrefix("Slide ").substringBefore(" of").toInt()
    }
}

/** A theme that moves, which a carousel turns by itself in. */
@Composable
private fun Moving(
    locale: PantrixLocale = PantrixLocale.English,
    analytics: (PantrixUiEvent) -> Unit = {},
    content: @Composable () -> Unit
) {
    TestTheme(
        locale = locale,
        motion = PantrixMotion(reduceMotion = false),
        analytics = analytics,
        content = content
    )
}

/** A carousel of four slides that stays [millis] on each, keyed `show`. */
@Composable
private fun Show(
    page: Int,
    onPageChange: (Int) -> Unit,
    pageCount: Int = SLIDES,
    millis: Int = STAY
) {
    PantrixCarousel(
        pageCount = pageCount,
        currentPage = page,
        onPageChange = onPageChange,
        autoAdvanceMillis = millis,
        tagKey = "show"
    ) { index ->
        Box(Modifier.fillMaxWidth().height(80.dp)) {
            PantrixText("Slide ${index + 1}", Modifier.pantrixTestTag("in$index").clickable {})
        }
    }
}

private const val CAROUSEL = "Carousel_show"
private const val VIEW = "$CAROUSEL.Slides_view"
private const val PREVIOUS = "$CAROUSEL.Control_previous"
private const val NEXT = "$CAROUSEL.Control_next"
private const val PAUSE = "$CAROUSEL.Control_pause"
private const val POSITION = "$CAROUSEL.Indicator_position"
private const val OUTSIDE = "outside"

/** How many slides the carousel has unless a test says. */
private const val SLIDES = 4

/** How long the carousel stays on a slide, and how much of that a test stops short of or goes past. */
private const val STAY = 5_000
private const val SLACK = 300

/** Far enough under the slides to be under the whole carousel, and over nothing. */
private const val FAR_PX = 600f

/** A few pixels beside the button: outside it, and nearer it than anything else. */
private const val BESIDE_PX = 3f
