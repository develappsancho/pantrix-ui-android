package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.ZeroCornerSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.toPixelMap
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
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.filter
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.container.accordion.AccordionLook
import com.pantrixui.android.components.container.accordion.AccordionPaint
import com.pantrixui.android.components.container.accordion.AccordionSection
import com.pantrixui.android.components.container.accordion.AccordionStyle
import com.pantrixui.android.components.container.accordion.AccordionVariant
import com.pantrixui.android.components.container.accordion.PantrixAccordion
import com.pantrixui.android.components.container.accordion.SectionPlace
import com.pantrixui.android.components.container.accordion.requireOneKeyEach
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.a11y.PantrixPlatform
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.advanceTimeBy
import com.pantrixui.android.testing.advanceTimeByFrame
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * An accordion: which of its sections are open is its caller's to say, a header asks for its section to be opened or
 * closed and says so to a screen reader, a closed section composes nothing, and the three variants tell the sections
 * apart by lines, by an edge and by cards.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class AccordionTest {
    @Test
    fun an_open_section_shows_what_it_holds_and_a_closed_one_composes_none_of_it() = runComposeUiTest {
        var composed = 0
        var open by mutableStateOf(setOf("delivery"))
        val counted = AccordionSection(key = "counted", title = "Counted") { composed++ }
        setContent { TestTheme { Faq(open = open, sections = SECTIONS + counted) } }
        onNodeWithText(DELIVERY_ANSWER).assertIsDisplayed()
        onNodeWithText(RETURNS_ANSWER).assertDoesNotExist()
        onNodeWithTag(content("returns")).assertDoesNotExist()
        assertEquals(0, composed, "what a closed section holds was composed")
        open = setOf("counted", "returns")
        waitForIdle()
        assertTrue(composed > 0, "what an open section holds was not composed")
        onNodeWithText(RETURNS_ANSWER).assertIsDisplayed()
        onNodeWithText(DELIVERY_ANSWER).assertDoesNotExist()
    }

    /** The state is the caller's: a press says which sections are to be open, and the accordion stays as it is told. */
    @Test
    fun a_press_asks_for_the_section_to_be_opened_or_closed_and_changes_nothing_by_itself() = runComposeUiTest {
        val asked = mutableListOf<Set<String>>()
        var open by mutableStateOf(setOf("delivery"))
        setContent { TestTheme { Faq(open = open, onChange = { asked += it }) } }
        onNodeWithTag(header("returns")).performClick()
        assertEquals(listOf(setOf("delivery", "returns")), asked)
        onNodeWithText(RETURNS_ANSWER).assertDoesNotExist()
        onNodeWithTag(header("delivery")).performClick()
        assertEquals(emptySet(), asked.last(), "a press on the open section")
        onNodeWithText(DELIVERY_ANSWER).assertIsDisplayed()
        open = setOf("returns")
        waitForIdle()
        onNodeWithTag(header("delivery")).performClick()
        assertEquals(setOf("returns", "delivery"), asked.last(), "a press, after what is open changed")
    }

    /** The accordion calls what its caller asks for now: a header is not built again for another callback. */
    @Test
    fun a_press_calls_what_the_caller_asks_for_now() = runComposeUiTest {
        val asked = mutableListOf<String>()
        var later by mutableStateOf(false)
        val first: (Set<String>) -> Unit = { asked += "first $it" }
        val second: (Set<String>) -> Unit = { asked += "second $it" }
        setContent { TestTheme { Faq(onChange = if (later) second else first) } }
        onNodeWithTag(header("delivery")).performClick()
        later = true
        waitForIdle()
        onNodeWithTag(header("delivery")).performClick()
        assertEquals(listOf("first [delivery]", "second [delivery]"), asked)
    }

    @Test
    fun one_at_a_time_opening_a_section_closes_whichever_was_open() = runComposeUiTest {
        val asked = mutableListOf<Set<String>>()
        var single by mutableStateOf(true)
        setContent { TestTheme { Faq(open = setOf("delivery"), single = single, onChange = { asked += it }) } }
        onNodeWithTag(header("returns")).performClick()
        onNodeWithTag(header("delivery")).performClick()
        assertEquals(listOf(setOf("returns"), emptySet()), asked)
        single = false
        waitForIdle()
        onNodeWithTag(header("returns")).performClick()
        assertEquals(setOf("delivery", "returns"), asked.last(), "once many may be open")
    }

    /**
     * A header is a button and a heading that carries its section's name. A screen reader is offered what a press
     * does, to open the section or to close it, and never both; a header that cannot be pressed offers neither.
     */
    @Test
    fun a_header_is_a_button_and_a_heading_that_says_what_a_press_does() = runComposeUiTest {
        setContent { TestTheme { StatefulFaq(open = setOf("delivery")) } }
        val expands = SemanticsMatcher.keyIsDefined(SemanticsActions.Expand)
        val collapses = SemanticsMatcher.keyIsDefined(SemanticsActions.Collapse)
        val heading = SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading)
        val button = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button)
        listOf("delivery", "returns", "billing").forEach { key ->
            onNodeWithTag(header(key)).assert(button).assert(heading)
        }
        onNodeWithTag(header("delivery")).assert(collapses).assert(!expands).assertIsEnabled()
        onNodeWithTag(header("returns")).assert(expands).assert(!collapses)
        onNodeWithTag(header("billing")).assert(!expands).assert(!collapses).assertIsNotEnabled()
        // The name is the title, the second line and what stands at the header's end, read as one.
        val said = onNodeWithTag(header("delivery")).fetchSemanticsNode().config[SemanticsProperties.Text]
        assertEquals(listOf("Delivery", DELIVERY_SUBTITLE, DELIVERY_COUNT), said.map { it.text })

        onNodeWithTag(header("returns")).performSemanticsAction(SemanticsActions.Expand)
        waitForIdle()
        onNodeWithText(RETURNS_ANSWER).assertIsDisplayed()
        onNodeWithTag(header("returns")).assert(collapses).assert(!expands)
        onNodeWithTag(header("returns")).performSemanticsAction(SemanticsActions.Collapse)
        waitForIdle()
        onNodeWithText(RETURNS_ANSWER).assertDoesNotExist()
        onNodeWithText(DELIVERY_ANSWER).assertIsDisplayed()
    }

    /**
     * Whether a section is open is told by the action its header offers, which the screen reader says in its own
     * words: the header says nothing of it in words of its own, in any language, of a header that cannot be pressed
     * either.
     */
    @Test
    fun a_header_tells_whether_its_section_is_open_by_its_action_alone() = runComposeUiTest {
        var locale by mutableStateOf(PantrixLocale.English)

        fun said(): List<String?> = listOf("delivery", "returns", "billing").map { key ->
            onNodeWithTag(header(key)).fetchSemanticsNode().config
                .getOrElseNullable(SemanticsProperties.StateDescription) { null }
        }
        setContent { TestTheme(locale = locale) { Faq(open = setOf("delivery")) } }
        assertEquals(listOf(null, null, null), said(), "what the headers say")
        locale = PantrixLocale.Turkish
        waitForIdle()
        assertEquals(listOf(null, null, null), said(), "in another language")
    }

    /** What a section shows is one thing under another, a little apart, as what a card holds is. */
    @Test
    fun the_things_a_section_shows_stand_a_little_apart() = runComposeUiTest {
        var gap = 0.dp
        val two = AccordionSection(key = "two", title = "Two") {
            Box(Modifier.fillMaxWidth().height(ROOM).testTag("first"))
            Box(Modifier.fillMaxWidth().height(ROOM).testTag("second"))
        }
        setContent {
            TestTheme {
                gap = PantrixTheme.spacing.sm
                Faq(open = setOf("two"), sections = SECTIONS + two)
            }
        }
        val first = bounds(onNodeWithTag("first"))
        assertTrue(gap > 0.dp, "the theme's small spacing is none")
        assertEquals(first.bottom + gap, bounds(onNodeWithTag("second")).top, "the second thing, under the first")
        assertEquals(bounds(onNodeWithTag(content("two"))).top, first.top, "no room over the first")
    }

    /** A section that cannot be pressed stays open or closed as it is told; so does every section of an accordion. */
    @Test
    fun a_header_that_cannot_be_pressed_asks_for_nothing_and_its_section_stays_as_it_is_told() = runComposeUiTest {
        val asked = mutableListOf<Set<String>>()
        var enabled by mutableStateOf(true)
        setContent {
            TestTheme { Faq(open = setOf("billing", "delivery"), enabled = enabled, onChange = { asked += it }) }
        }
        onNodeWithTag(header("billing")).assertIsNotEnabled().performClick()
        assertEquals(emptyList(), asked)
        onNodeWithText(BILLING_ANSWER).assertIsDisplayed()
        onNodeWithTag(header("delivery")).assertIsEnabled()
        enabled = false
        waitForIdle()
        listOf("delivery", "returns", "billing").forEach { key ->
            onNodeWithTag(header(key)).assertIsNotEnabled().performClick()
            onNodeWithTag(header(key)).assert(!SemanticsMatcher.keyIsDefined(SemanticsActions.Expand))
            onNodeWithTag(header(key)).assert(!SemanticsMatcher.keyIsDefined(SemanticsActions.Collapse))
        }
        assertEquals(emptyList(), asked)
        onNodeWithText(DELIVERY_ANSWER).assertIsDisplayed()
    }

    @Test
    fun a_press_is_reported_with_the_section_s_key_and_never_its_title() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        setContent { TestTheme(analytics = analytics) { StatefulFaq(open = setOf("delivery")) } }
        onNodeWithTag(header("returns")).performClick()
        onNodeWithTag(header("returns")).performSemanticsAction(SemanticsActions.Collapse)
        onNodeWithTag(header("billing")).performClick()
        val told = analytics.events.map { Told(it.component, it.action, it.testTag, it.props) }
        assertEquals(
            listOf(
                Told("Accordion", "expand", ACCORDION, mapOf("section" to "returns")),
                Told("Accordion", "collapse", ACCORDION, mapOf("section" to "returns"))
            ),
            told
        )
    }

    /** The parts are tagged inside the accordion's own tag, by the section's key or by a key given for the tag. */
    @Test
    fun the_parts_are_tagged_by_their_section_inside_the_accordion_s_tag() = runComposeUiTest {
        var key by mutableStateOf<String?>("faq")
        val renamed = AccordionSection(key = "terms", title = "Terms", tagKey = "legal") { PantrixText("Terms text") }
        setContent { TestTheme { Faq(open = setOf("delivery", "terms"), key = key, sections = SECTIONS + renamed) } }
        onNodeWithTag(ACCORDION).assertIsDisplayed()
        onNodeWithTag("Accordion_faq.Header_delivery").assertIsDisplayed()
        onNodeWithTag("Accordion_faq.Content_delivery").assertIsDisplayed()
        onNodeWithTag("Accordion_faq.Header_legal").assertIsDisplayed()
        onNodeWithTag("Accordion_faq.Content_legal").assertIsDisplayed()
        onNodeWithTag("Accordion_faq.Header_terms").assertDoesNotExist()
        key = null
        waitForIdle()
        onNodeWithTag("Header_delivery").assertIsDisplayed()
        onNodeWithTag("Content_legal").assertIsDisplayed()
        onNodeWithTag("Accordion_faq.Header_delivery").assertDoesNotExist()
    }

    /**
     * A header is as tall as Android's list row, and taller where its lines need it: the padding over and under them
     * is kept. A style that asks for less than a finger needs is given Android's touch target.
     */
    @Test
    fun a_header_is_a_list_row_and_never_lower_than_a_touch_target() = runComposeUiTest {
        var style by mutableStateOf<AccordionStyle?>(null)
        setContent { TestTheme { Faq(style = style) } }
        val preset = AccordionStyle.preset
        val target = PantrixPlatform().minTouchTarget
        val title = bounds(onNodeWithText("Returns", useUnmergedTree = true))
        val lines = title.height + preset.verticalPadding * 2
        val expected = max(max(preset.headerMinHeight, target), lines)
        assertEquals(expected, bounds(onNodeWithTag(header("returns"))).height, "a header")
        // Two lines and what stands at the end: the header grows by what they need, and no more.
        val tall = bounds(onNodeWithTag(header("delivery")))
        val first = bounds(onNodeWithText("Delivery", useUnmergedTree = true))
        val second = bounds(onNodeWithText(DELIVERY_SUBTITLE, useUnmergedTree = true))
        assertEquals(first.bottom, second.top, "the second line, under the title")
        val needed = second.bottom - first.top + preset.verticalPadding * 2
        assertEquals(max(max(preset.headerMinHeight, target), needed), tall.height, "two lines")
        style = AccordionStyle(headerMinHeight = 20.dp, verticalPadding = 0.dp)
        waitForIdle()
        val low = bounds(onNodeWithTag(header("returns"))).height
        assertEquals(target, low, "a header made low")
    }

    /** What a header holds, in order: its icon, its lines, what it has at its end, and the chevron. */
    @Test
    fun a_header_s_icon_its_lines_its_end_and_its_chevron_stand_in_a_row() = runComposeUiTest {
        setContent { TestTheme { Box(Modifier.width(WIDE)) { Faq() } } }
        val all = bounds(onNodeWithTag(ACCORDION))
        val row = bounds(onNodeWithTag(header("delivery")))
        assertEquals(WIDE to all.left, row.width to row.left, "a header is as wide as the accordion")
        val (icon, chevron) = marksOf("delivery")
        val title = bounds(onNodeWithText("Delivery", useUnmergedTree = true))
        val subtitle = bounds(onNodeWithText(DELIVERY_SUBTITLE, useUnmergedTree = true))
        val count = bounds(onNodeWithText(DELIVERY_COUNT, useUnmergedTree = true))
        assertEquals(row.left + PADDING, icon.left, "where the icon starts")
        assertEquals(ICON to ICON, icon.width to icon.height, "the icon's size")
        assertEquals(icon.right + GAP, title.left, "where the title starts")
        assertEquals(title.left, subtitle.left, "the second line, under the title")
        assertEquals(row.right - PADDING, chevron.right, "where the chevron ends")
        assertEquals(ICON to ICON, chevron.width to chevron.height, "the chevron's size")
        assertEquals(chevron.left - GAP, count.right, "what stands at the end, before the chevron")
        // Half way down, to the half pixel that a header of an odd height leaves.
        val middle = row.top + row.height / 2
        listOf("the icon" to icon, "the chevron" to chevron, "what stands at the end" to count).forEach { (what, it) ->
            val off = it.top + it.height / 2 - middle
            assertTrue(off >= -HALF_A_PIXEL && off <= HALF_A_PIXEL, "$what is $off from half way down")
        }
        // A header without an icon starts with its title.
        val plain = bounds(onNodeWithText("Returns", useUnmergedTree = true))
        assertEquals(row.left + PADDING, plain.left, "a title with no icon before it")
    }

    /** A title that does not fit goes on to another line, between the icon and the chevron, and the header grows. */
    @Test
    fun a_long_title_takes_more_lines_and_the_header_grows_with_it() = runComposeUiTest {
        val long = AccordionSection(key = "long", title = LONG, icon = PantrixIcons.Star) { PantrixText("Long") }
        setContent { TestTheme { Box(Modifier.width(NARROW)) { Faq(sections = SECTIONS + long) } } }
        val row = bounds(onNodeWithTag(header("long")))
        val title = onNodeWithText(LONG, useUnmergedTree = true)
        val (icon, chevron) = marksOf("long")
        val laidOut = title.textLayout()
        assertTrue(laidOut.lineCount > 1, "the title is on one line")
        assertEquals(LONG.length, laidOut.getLineEnd(laidOut.lineCount - 1), "the title is cut")
        assertEquals(icon.right + GAP, bounds(title).left, "where the title starts")
        assertTrue(bounds(title).right <= chevron.left - GAP, "the title runs under the chevron")
        assertEquals(bounds(title).height + VERTICAL_PADDING * 2, row.height, "the header, around its lines")
        assertEquals(NARROW, row.width)
    }

    /** What a section shows starts under its header, with the style's room at its sides and under it, and none over. */
    @Test
    fun what_a_section_shows_has_the_style_s_room_at_its_sides_and_under_it() = runComposeUiTest {
        val wide = AccordionSection(key = "wide", title = "Wide") {
            Box(Modifier.fillMaxWidth().height(ROOM).testTag("fill"))
        }
        val open = setOf("delivery", "wide")
        setContent { TestTheme { Box(Modifier.width(WIDE)) { Faq(open = open, sections = SECTIONS + wide) } } }
        val row = bounds(onNodeWithTag(header("delivery")))
        val shown = bounds(onNodeWithTag(content("delivery")))
        val answer = bounds(onNodeWithText(DELIVERY_ANSWER, useUnmergedTree = true))
        assertEquals(row.bottom, shown.top, "what is shown starts under the header")
        assertEquals(row.left to row.right, shown.left to shown.right, "as wide as the header")
        assertEquals(shown.left + PADDING, answer.left, "the room at its start")
        assertEquals(shown.top, answer.top, "no room over it")
        assertEquals(answer.bottom + PADDING, shown.bottom, "the room under it")
        // What fills the width it is given ends the same room short of the section's end.
        val around = bounds(onNodeWithTag(content("wide")))
        val fill = bounds(onNodeWithTag("fill"))
        assertEquals(around.left + PADDING to around.right - PADDING, fill.left to fill.right, "at both sides")
    }

    /**
     * Lines: a hairline between one section and the next and nothing around. An edge: the same lines inside one
     * hairline around the set. Cards: an edge around each section and a gap between them.
     */
    @Test
    fun the_sections_are_told_apart_by_lines_by_an_edge_or_as_cards() = runComposeUiTest {
        var variant by mutableStateOf(AccordionVariant.Plain)
        setContent { TestTheme { Box(Modifier.width(WIDE)) { Faq(open = setOf("delivery"), variant = variant) } } }

        fun rows(): List<DpRect> = listOf("delivery", "returns", "billing").map { bounds(onNodeWithTag(header(it))) }
        val all = bounds(onNodeWithTag(ACCORDION))
        val shown = bounds(onNodeWithTag(content("delivery")))
        val lines = rows()
        assertEquals(all.top to all.left, lines[0].top to lines[0].left, "the first header, at the accordion's top")
        assertEquals(shown.bottom + HAIRLINE, lines[1].top, "a line under an open section")
        assertEquals(lines[1].bottom + HAIRLINE, lines[2].top, "a line under a closed one")
        assertEquals(lines[2].bottom, bounds(onNodeWithTag(ACCORDION)).bottom, "nothing under the last")

        variant = AccordionVariant.Bordered
        waitForIdle()
        val edged = rows()
        val set = bounds(onNodeWithTag(ACCORDION))
        assertEquals(set.top + HAIRLINE to set.left + HAIRLINE, edged[0].top to edged[0].left, "inside the edge")
        assertEquals(WIDE - HAIRLINE * 2, edged[0].width, "a header inside the edge")
        assertEquals(bounds(onNodeWithTag(content("delivery"))).bottom + HAIRLINE, edged[1].top, "a line inside it")
        assertEquals(edged[2].bottom + HAIRLINE, set.bottom, "the edge under the last")

        variant = AccordionVariant.Separated
        waitForIdle()
        val cards = rows()
        val card = bounds(onNodeWithTag(ACCORDION))
        assertEquals(card.top + HAIRLINE to card.left + HAIRLINE, cards[0].top to cards[0].left, "inside a card")
        val under = bounds(onNodeWithTag(content("delivery"))).bottom + HAIRLINE
        assertEquals(under + SECTION_GAP + HAIRLINE, cards[1].top, "a gap between two cards")
        assertEquals(cards[1].bottom + HAIRLINE + SECTION_GAP + HAIRLINE, cards[2].top, "and between the next two")
        assertEquals(cards[2].bottom + HAIRLINE, card.bottom, "the last card's edge")
    }

    /** The chevron points down at a closed section and up at an open one, in the quieter colour. */
    @Test
    fun the_chevron_points_down_while_a_section_is_closed_and_up_while_it_is_open() = runComposeUiTest {
        var open by mutableStateOf(emptySet<String>())
        setContent { ColorPage { Faq(open = open) } }
        assertEquals(DOWN, drawnAs(header("returns")).chevronPoints(), "a closed section's chevron")
        open = setOf("returns")
        waitForIdle()
        assertEquals(UP, drawnAs(header("returns")).chevronPoints(), "an open section's chevron")
        assertEquals(DOWN, drawnAs(header("delivery")).chevronPoints(), "the chevron of the one that stays closed")
    }

    /**
     * With the theme's motion what a section shows comes in over the theme's time, the sections under it move down
     * with it and the chevron turns; with reduced motion all of it is there at once. The section is opened as a
     * screen reader opens it: a press would leave a pointer over the header.
     */
    @Test
    fun a_section_opens_over_the_theme_s_time_and_at_once_with_reduced_motion() = runComposeUiTest {
        var reduced by mutableStateOf(false)
        // No room under what a section shows: it comes in from its lower end, and its words are seen coming.
        val flush = AccordionStyle(contentPadding = 0.dp)
        setContent { ColorPage(motion = PantrixMotion(reduceMotion = reduced)) { StatefulFaq(style = flush) } }
        val closed = bounds(onNodeWithTag(header("billing"))).top
        mainClock.autoAdvance = false
        onNodeWithTag(header("returns")).performSemanticsAction(SemanticsActions.Expand)
        advanceTimeBy(PART_OF_THE_WAY_MS)
        val midway = bounds(onNodeWithTag(header("billing"))).top
        val ink = LIGHT_THEME.textPrimary
        assertEquals(null, drawnAs(header("returns")).chevronPoints(), "the chevron, on its way round")
        assertFalse(drawnAs(content("returns")).shows(ink), "what an opening section shows is there at once")
        advanceTimeBy(THE_REST_MS)
        val open = bounds(onNodeWithTag(header("billing"))).top
        assertTrue(midway > closed && midway < open, "the next header is at $midway, from $closed to $open")
        assertEquals(bounds(onNodeWithTag(content("returns"))).bottom + HAIRLINE, open, "once the section is open")
        assertEquals(UP, drawnAs(header("returns")).chevronPoints(), "the chevron, once the section is open")
        assertTrue(drawnAs(content("returns")).shows(ink), "what an open section shows, in its own colour")

        // It closes the same way: what it showed goes over the theme's time, fading as it goes.
        onNodeWithTag(header("returns")).performSemanticsAction(SemanticsActions.Collapse)
        advanceTimeBy(PART_OF_THE_WAY_MS)
        val closing = bounds(onNodeWithTag(header("billing"))).top
        assertTrue(closing > closed && closing < open, "the next header is at $closing, from $open to $closed")
        assertFalse(drawnAs(content("returns")).shows(ink), "what a closing section showed is gone at once")
        advanceTimeBy(THE_REST_MS)
        assertEquals(closed, bounds(onNodeWithTag(header("billing"))).top, "once the section is closed")
        onNodeWithTag(content("returns")).assertDoesNotExist()

        mainClock.autoAdvance = true
        onNodeWithTag(header("returns")).performSemanticsAction(SemanticsActions.Expand)
        waitForIdle()
        onNodeWithTag(header("returns")).performSemanticsAction(SemanticsActions.Collapse)
        reduced = true
        waitForIdle()
        assertEquals(closed, bounds(onNodeWithTag(header("billing"))).top, "once the section is closed again")
        mainClock.autoAdvance = false
        onNodeWithTag(header("returns")).performSemanticsAction(SemanticsActions.Expand)
        advanceTimeByFrame()
        advanceTimeByFrame()
        assertEquals(open, bounds(onNodeWithTag(header("billing"))).top, "a frame after, with reduced motion")
        assertEquals(UP, drawnAs(header("returns")).chevronPoints(), "the chevron, a frame after")
    }

    /**
     * What a section kept is there again when it is opened again, where it was kept to be restored: a field's text,
     * a step of a form. What it only remembered starts over, as it does wherever a composable leaves the screen.
     */
    @Test
    fun what_a_section_kept_to_be_restored_is_there_when_it_is_opened_again() = runComposeUiTest {
        val counting = AccordionSection(key = "counting", title = "Counting") {
            var kept by rememberSaveable { mutableIntStateOf(0) }
            var remembered by remember { mutableIntStateOf(0) }
            PantrixText(
                text = "Kept $kept, remembered $remembered",
                modifier = Modifier.testTag("count").clickable {
                    kept++
                    remembered++
                }
            )
        }
        setContent { TestTheme { StatefulFaq(open = setOf("counting"), sections = SECTIONS + counting) } }
        onNodeWithTag("count").performClick().performClick()
        onNodeWithText("Kept 2, remembered 2").assertIsDisplayed()
        onNodeWithTag(header("counting")).performClick()
        waitForIdle()
        onNodeWithTag("count").assertDoesNotExist()
        onNodeWithTag(header("counting")).performClick()
        waitForIdle()
        onNodeWithText("Kept 2, remembered 0").assertIsDisplayed()
    }

    /** A section is told by its key and not by its place: one that moves in the list keeps what it remembered. */
    @Test
    fun a_section_that_moves_in_the_list_keeps_what_it_remembered() = runComposeUiTest {
        val counting = AccordionSection(key = "counting", title = "Counting") {
            var count by remember { mutableIntStateOf(0) }
            PantrixText(text = "Pressed $count", modifier = Modifier.testTag("count").clickable { count++ })
        }
        var sections by mutableStateOf(SECTIONS + counting)
        setContent { TestTheme { Faq(open = setOf("counting", "delivery"), sections = sections) } }
        onNodeWithTag("count").performClick()
        onNodeWithText("Pressed 1").assertIsDisplayed()
        sections = listOf(counting) + SECTIONS
        waitForIdle()
        onNodeWithText("Pressed 1").assertIsDisplayed()
        val first = bounds(onNodeWithTag(header("counting"))).top
        assertEquals(bounds(onNodeWithTag(ACCORDION)).top, first, "the section that moved is the first now")
    }

    /**
     * The ring of keyboard focus is inside the header's own edges, and whole: under no line, and inside the edge of a
     * card, which cuts off what is drawn outside it. In a card it has the card's corners where the header lies along
     * them: all four while the card is closed, the upper two while it is open.
     */
    @Test
    fun the_focus_ring_is_inside_the_header_and_follows_the_corners_of_a_card() = runComposeUiTest {
        var variant by mutableStateOf(AccordionVariant.Plain)
        var open by mutableStateOf(emptySet<String>())
        setKeyboardContent {
            TestTheme {
                Box(Modifier.testTag("page").background(PAGE).padding(ROOM)) {
                    Faq(open = open, variant = variant, sections = SECTIONS.take(2))
                }
            }
        }
        val ring = LIGHT_THEME.focusRing

        fun focused(key: String = "returns"): Pair<PixelMap, IntRect> {
            onNodeWithTag(header(key)).requestFocus()
            waitForIdle()
            val page = onNodeWithTag("page").captureToImage().toPixelMap()
            val drawn = assertNotNull(page.boundsOf(ring), "no ring around a header with the focus")
            assertEquals(pixelsOf(bounds(onNodeWithTag(header(key)))), drawn, "the ring around $key, $variant")
            return page to drawn
        }

        // Whether the ring turns the corner at the start of its upper or its lower side by the card's round: a pixel
        // on that arc, which the two sides of a square ring do not reach.
        fun PixelMap.turns(
            place: IntRect,
            upper: Boolean
        ): Boolean {
            val y = if (upper) place.top + ARC_DOWN else place.bottom - 1 - ARC_DOWN
            return this[place.left + ARC_ALONG, y] == ring
        }

        fun PixelMap.corners(place: IntRect): Pair<Boolean, Boolean> =
            turns(place, upper = true) to turns(place, upper = false)
        assertEquals(null, onNodeWithTag("page").captureToImage().toPixelMap().boundsOf(ring), "a ring at rest")
        val (lines, square) = focused()
        assertEquals(ring, lines[square.left, square.top], "a corner of a ring between lines")
        assertEquals(false to false, lines.corners(square), "the corners of a ring between lines")

        variant = AccordionVariant.Separated
        waitForIdle()
        val (cards, round) = focused()
        assertEquals(true to true, cards.corners(round), "the corners of a ring in a closed card")
        assertEquals(ring, cards[round.left + round.width / 2, round.top], "the ring's top, between its corners")

        open = setOf("returns")
        waitForIdle()
        val (opened, half) = focused()
        assertEquals(true to false, opened.corners(half), "the corners of a ring in an open card")
        assertEquals(ring, opened[half.left, half.bottom - 1], "its lower corner, where what it opens is under it")

        // Inside one edge the first header has the edge's upper corners and the last its lower ones.
        variant = AccordionVariant.Bordered
        open = emptySet()
        waitForIdle()
        val (upper, first) = focused("delivery")
        assertEquals(true to false, upper.corners(first), "the corners of the first header's ring inside an edge")
        val (lower, last) = focused()
        assertEquals(false to true, lower.corners(last), "the corners of the last header's ring inside an edge")
    }

    /** The header under a pointer says which a press would choose; one that cannot be pressed says nothing. */
    @Test
    fun a_header_under_a_pointer_is_marked_and_one_that_cannot_be_pressed_is_not() = runComposeUiTest {
        setContent { ColorPage { Faq() } }
        assertEquals(COLOR_PAGE, drawnAs(header("returns"))[INSIDE, INSIDE], "a header at rest")
        onNodeWithTag(header("returns")).performMouseInput { moveTo(center) }
        waitForIdle()
        assertNotEquals(COLOR_PAGE, drawnAs(header("returns"))[INSIDE, INSIDE], "a header under a pointer")
        assertEquals(COLOR_PAGE, drawnAs(header("delivery"))[INSIDE, INSIDE], "the header over it")
        onNodeWithTag(header("billing")).performMouseInput { moveTo(center) }
        waitForIdle()
        assertEquals(COLOR_PAGE, drawnAs(header("billing"))[INSIDE, INSIDE], "one that cannot be pressed")
        assertEquals(COLOR_PAGE, drawnAs(header("returns"))[INSIDE, INSIDE], "the one the pointer left")
    }

    /** Where a language is written from the right, the icon is at the right and the chevron at the left. */
    @Test
    fun where_a_language_is_written_from_the_right_the_header_is_laid_out_from_the_right() = runComposeUiTest {
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(Modifier.width(WIDE)) { Faq() }
                }
            }
        }
        val row = bounds(onNodeWithTag(header("delivery")))
        val (icon, chevron) = marksOf("delivery")
        assertEquals(row.right - PADDING, icon.right, "where the icon starts")
        assertEquals(row.left + PADDING, chevron.left, "where the chevron ends")
        val title = bounds(onNodeWithText("Delivery", useUnmergedTree = true))
        assertEquals(icon.left - GAP, title.right, "the title, after the icon")
    }

    /**
     * A header's corners are the edge's where the header lies along the edge, and square where another section or
     * what the header opens is beside it. Lines have no edge. A shape whose corners cannot be told apart is used
     * whole or not at all.
     */
    @Test
    fun a_header_s_corners_are_the_edge_s_where_it_lies_along_the_edge() {
        val upper = EDGE.copy(bottomEnd = ZeroCornerSize, bottomStart = ZeroCornerSize)
        val lower = EDGE.copy(topStart = ZeroCornerSize, topEnd = ZeroCornerSize)
        val square: Shape = RectangleShape
        val whole: Shape = EDGE
        PLACES.forEach { place ->
            assertEquals(square, look(AccordionVariant.Plain).headerShape(place), "between lines, $place")
            val card = if (place.open) upper else whole
            assertEquals(card, look(AccordionVariant.Separated).headerShape(place), "in a card, $place")
            val set = when {
                place.first && place.last && !place.open -> whole
                place.first -> upper
                place.last && !place.open -> lower
                else -> square
            }
            assertEquals(set, look(AccordionVariant.Bordered).headerShape(place), "inside an edge, $place")
            val blob = look(AccordionVariant.Bordered, BLOB).headerShape(place)
            assertEquals(if (set == whole) BLOB else square, blob, "inside an edge that has no corners, $place")
        }
        assertNotEquals<Shape>(upper, lower)
        assertEquals(RoundedCornerShape(CORNER, CORNER, ZeroCornerSize, ZeroCornerSize), upper)
    }

    @Test
    fun two_sections_with_one_key_are_refused() {
        requireOneKeyEach(SECTIONS)
        requireOneKeyEach(emptyList())
        val twice = SECTIONS + AccordionSection(key = "returns", title = "Again") {}
        val refused = assertFailsWith<IllegalArgumentException> { requireOneKeyEach(twice + twice) }
        assertEquals("No two sections of an accordion have one key: [delivery, returns, billing]", refused.message)
        val once = assertFailsWith<IllegalArgumentException> { requireOneKeyEach(twice) }
        assertEquals("No two sections of an accordion have one key: [returns]", once.message)
    }

    @Test
    fun sections_with_the_same_values_are_equal_and_name_what_they_hold() {
        val shown: @Composable ColumnScope.() -> Unit = {}
        val end: @Composable () -> Unit = {}
        val one = AccordionSection("a", "Title", "Second", PantrixIcons.Star, false, end, "tag", shown)
        val same = AccordionSection("a", "Title", "Second", PantrixIcons.Star, false, end, "tag", shown)
        assertEquals(one, same)
        assertEquals(one.hashCode(), same.hashCode())
        val others = listOf(
            AccordionSection("b", "Title", "Second", PantrixIcons.Star, false, end, "tag", shown),
            AccordionSection("a", "Other", "Second", PantrixIcons.Star, false, end, "tag", shown),
            AccordionSection("a", "Title", null, PantrixIcons.Star, false, end, "tag", shown),
            AccordionSection("a", "Title", "Second", null, false, end, "tag", shown),
            AccordionSection("a", "Title", "Second", PantrixIcons.Star, true, end, "tag", shown),
            AccordionSection("a", "Title", "Second", PantrixIcons.Star, false, end, null, shown),
            AccordionSection("a", "Title", "Second", PantrixIcons.Star, false, null, "tag", shown),
            AccordionSection("a", "Title", "Second", PantrixIcons.Star, false, end, "tag") {}
        )
        others.forEach { other -> assertNotEquals(one, other) }
        assertEquals(others.size + 1, (others + one).map { it.hashCode() }.toSet().size, "two of them hash alike")
        assertNotEquals<Any>(one, "a")
        assertEquals("AccordionSection(key=a, title=Title, subtitle=Second, enabled=false, tagKey=tag)", "$one")
    }

    /** Two sections with one key could not each be told open or closed: an accordion given them is refused. */
    @Test
    fun an_accordion_with_two_sections_of_one_key_is_refused() = runComposeUiTest {
        val twice = SECTIONS + AccordionSection(key = "returns", title = "Again") {}
        val refused = assertFailsWith<IllegalArgumentException> {
            setContent { TestTheme { Faq(sections = twice) } }
        }
        assertEquals("No two sections of an accordion have one key: [returns]", refused.message)
    }

    /** A style of the call's own changes the room and the marks it sets, in every variant. */
    @Test
    fun a_style_of_the_call_s_own_sets_the_room_the_icons_and_the_edge() = runComposeUiTest {
        val own = AccordionStyle(
            horizontalPadding = OWN_PADDING,
            contentPadding = OWN_ROOM,
            iconGap = OWN_GAP,
            iconSize = OWN_ICON,
            borderWidth = OWN_EDGE,
            sectionGap = OWN_SECTION_GAP
        )
        var variant by mutableStateOf(AccordionVariant.Separated)
        setContent {
            TestTheme { Box(Modifier.width(WIDE)) { Faq(open = setOf("delivery"), variant = variant, style = own) } }
        }
        val all = bounds(onNodeWithTag(ACCORDION))
        val row = bounds(onNodeWithTag(header("delivery")))
        val icon = marksOf("delivery").first()
        val title = bounds(onNodeWithText("Delivery", useUnmergedTree = true))
        assertEquals(all.left + OWN_EDGE to all.top + OWN_EDGE, row.left to row.top, "inside the edge")
        assertEquals(row.left + OWN_PADDING, icon.left, "where the icon starts")
        assertEquals(OWN_ICON to OWN_ICON, icon.width to icon.height, "the icon's size")
        assertEquals(icon.right + OWN_GAP, title.left, "where the title starts")
        // The chevron of a closed section: one that has turned is placed by the corner it turned away from.
        val chevron = marksOf("returns").single()
        assertEquals(bounds(onNodeWithTag(header("returns"))).right - OWN_PADDING, chevron.right, "the chevron")
        assertEquals(OWN_ICON to OWN_ICON, chevron.width to chevron.height, "the chevron's size")
        val shown = bounds(onNodeWithTag(content("delivery")))
        val answer = bounds(onNodeWithText(DELIVERY_ANSWER, useUnmergedTree = true))
        assertEquals(shown.left + OWN_ROOM, answer.left, "the room beside what is shown")
        assertEquals(answer.bottom + OWN_ROOM, shown.bottom, "the room under it")
        val next = bounds(onNodeWithTag(header("returns")))
        assertEquals(shown.bottom + OWN_EDGE + OWN_SECTION_GAP + OWN_EDGE, next.top, "the gap between two cards")
        variant = AccordionVariant.Plain
        waitForIdle()
        val under = bounds(onNodeWithTag(content("delivery"))).bottom
        assertEquals(under + OWN_EDGE, bounds(onNodeWithTag(header("returns"))).top, "a line as wide as the edge")
    }

    /**
     * A style with no edge leaves no room for one, in any variant: the headers reach the accordion's own sides, with
     * nothing over the first, under the last or between two of them but the gap between two cards.
     */
    @Test
    fun a_style_with_no_edge_leaves_no_room_for_one() = runComposeUiTest {
        val bare = AccordionStyle(borderWidth = 0.dp)
        var variant by mutableStateOf(AccordionVariant.Plain)
        setContent { TestTheme { Box(Modifier.width(WIDE)) { Faq(variant = variant, style = bare) } } }
        AccordionVariant.entries.forEach { next ->
            variant = next
            waitForIdle()
            val all = bounds(onNodeWithTag(ACCORDION))
            val rows = listOf("delivery", "returns", "billing").map { bounds(onNodeWithTag(header(it))) }
            val gap = if (next == AccordionVariant.Separated) SECTION_GAP else 0.dp
            assertEquals(all.left to all.top, rows[0].left to rows[0].top, "the first header's corner, $next")
            assertEquals(all.right to all.bottom, rows[2].right to rows[2].bottom, "the last header's corner, $next")
            assertEquals(rows[0].bottom + gap, rows[1].top, "the second header, under the first, $next")
            assertEquals(rows[1].bottom + gap, rows[2].top, "the third header, under the second, $next")
        }
    }

    /**
     * The title is the body type made heavier, which sets it off from what the section shows under it; the second
     * line is a footnote.
     */
    @Test
    fun the_title_is_the_body_type_made_heavier_and_the_second_line_a_footnote() = runComposeUiTest {
        lateinit var body: TextStyle
        lateinit var footnote: TextStyle
        setContent {
            TestTheme {
                body = PantrixTheme.typography.body
                footnote = PantrixTheme.typography.footnote
                Faq()
            }
        }
        val title = onNodeWithText("Delivery", useUnmergedTree = true).textLayout().layoutInput.style
        val second = onNodeWithText(DELIVERY_SUBTITLE, useUnmergedTree = true).textLayout().layoutInput.style
        assertEquals(body.fontSize to body.lineHeight, title.fontSize to title.lineHeight)
        assertEquals(FontWeight.SemiBold, title.fontWeight)
        assertNotEquals(body.fontWeight, title.fontWeight, "the body type is as heavy as the title")
        assertEquals(footnote.fontSize to footnote.lineHeight, second.fontSize to second.lineHeight)
        assertEquals(footnote.fontWeight, second.fontWeight)
    }

    /**
     * A header's icon, where it has one, and its chevron: the things in it a screen reader passes over, in the order
     * they stand.
     */
    private fun ComposeUiTest.marksOf(key: String): List<DpRect> {
        val marks = onNodeWithTag(header(key), useUnmergedTree = true).onChildren().filter(hiddenFromScreenReaders)
        return marks.fetchSemanticsNodes().indices.map { bounds(marks[it]) }
    }

    /** Where a node is, whether or not all of it shows. */
    private fun bounds(node: SemanticsNodeInteraction): DpRect = node.getUnclippedBoundsInRoot()

    /** A place in pixels, on a page where a dp is one. */
    private fun pixelsOf(place: DpRect): IntRect = IntRect(
        left = place.left.value.toInt(),
        top = place.top.value.toInt(),
        right = place.right.value.toInt(),
        bottom = place.bottom.value.toInt()
    )
}

/** The questions of a help page: an open one with all a header can hold, a plain one, and one that is locked. */
@Composable
private fun Faq(
    open: Set<String> = emptySet(),
    variant: AccordionVariant = AccordionVariant.Plain,
    single: Boolean = false,
    enabled: Boolean = true,
    style: AccordionStyle? = null,
    key: String? = "faq",
    sections: List<AccordionSection> = SECTIONS,
    onChange: (Set<String>) -> Unit = {}
) {
    PantrixAccordion(
        sections = sections,
        expanded = open,
        onExpandedChange = onChange,
        variant = variant,
        singleExpanded = single,
        enabled = enabled,
        style = style,
        tagKey = key
    )
}

/** The same accordion, which does as its headers ask. */
@Composable
private fun StatefulFaq(
    open: Set<String> = emptySet(),
    style: AccordionStyle? = null,
    sections: List<AccordionSection> = SECTIONS
) {
    var expanded by remember { mutableStateOf(open) }
    Faq(open = expanded, style = style, sections = sections, onChange = { expanded = it })
}

/**
 * Which way the chevron of a header of the Android preset points on the colour page, by where its two lines meet:
 * under the middle of what is drawn of it, or over it. Null while it is on its way round, and its lines meet at
 * neither.
 */
private fun PixelMap.chevronPoints(): String? {
    val left = width - PADDING_PX - ICON_PX
    val top = (height - ICON_PX) / 2
    val box = IntRect(left, top, left + ICON_PX, top + ICON_PX)
    val ink = LIGHT_THEME.textSecondary
    val drawn = boundsOf(ink, within = box)
    val middle = left + ICON_PX / 2
    val meet = boundsOf(ink, within = IntRect(middle - 1, box.top, middle + 1, box.bottom))
    // A chevron half way round is as wide as it is tall, and its lines meet at its side.
    return when {
        drawn == null || meet == null -> null
        drawn.width <= drawn.height * UPRIGHT -> null
        meet.center.y > drawn.center.y -> DOWN
        else -> UP
    }
}

private fun look(
    variant: AccordionVariant,
    edge: Shape = EDGE
): AccordionLook = AccordionLook(AccordionStyle(), PAINT, variant, edge, tag = null, tagKey = null)

private val SECTIONS = listOf(
    AccordionSection(
        key = "delivery",
        title = "Delivery",
        subtitle = DELIVERY_SUBTITLE,
        icon = PantrixIcons.Star,
        trailing = { PantrixText(text = DELIVERY_COUNT) }
    ) { PantrixText(text = DELIVERY_ANSWER) },
    AccordionSection(key = "returns", title = "Returns") { PantrixText(text = RETURNS_ANSWER) },
    AccordionSection(key = "billing", title = "Billing", enabled = false) { PantrixText(text = BILLING_ANSWER) }
)

/** Every place a section can have: open or closed, the first, the last, both or neither. */
private val PLACES = listOf(true, false).flatMap { open ->
    listOf(true, false).flatMap { first ->
        listOf(true, false).map { last -> SectionPlace(open = open, enabled = true, first = first, last = last) }
    }
}

private val CORNER = CornerSize(8.dp)
private val EDGE = RoundedCornerShape(CORNER)

/** A shape with no corners to tell apart. */
private val BLOB: Shape = GenericShape { size, _ -> addOval(Rect(0f, 0f, size.width, size.height)) }

private val PAINT = AccordionPaint(
    container = Color.Transparent,
    title = Color.Black,
    quiet = Color.Gray,
    disabled = Color.LightGray,
    divider = Color.Gray,
    slots = Color.Unspecified,
    ring = Color.Blue
)

private const val ACCORDION = "Accordion_faq"

private fun header(key: String): String = "Accordion_faq.Header_$key"

private fun content(key: String): String = "Accordion_faq.Content_$key"

private const val DELIVERY_SUBTITLE = "Two working days"
private const val DELIVERY_COUNT = "3"
private const val DELIVERY_ANSWER = "Before noon, the next day"
private const val RETURNS_ANSWER = "Within thirty days"
private const val BILLING_ANSWER = "By card"
private const val LONG = "When will an order that was placed late on a Friday evening before a holiday arrive"

/** A colour no theme has, behind the accordion: a header with no fill shows it. */
private val PAGE = Color(0xFF00C853)
private val ROOM = 8.dp

/** The Android preset. */
private val PADDING = 16.dp
private val VERTICAL_PADDING = 12.dp
private val GAP = 12.dp
private val ICON = 24.dp
private val SECTION_GAP = 8.dp
private val HAIRLINE = 1.dp

private val WIDE = 360.dp

/** A style of a call's own: no number in it is a preset's. */
private val OWN_PADDING = 20.dp
private val OWN_ROOM = 10.dp
private val OWN_GAP = 6.dp
private val OWN_ICON = 30.dp
private val OWN_EDGE = 3.dp
private val OWN_SECTION_GAP = 14.dp
private val HALF_A_PIXEL = 0.5.dp
private val NARROW = 240.dp

/** On the colour page, which has four pixels to a dp: the Android preset's padding and its icon. */
private const val PADDING_PX = 64
private const val ICON_PX = 96

/** This far inside a header, in pixels: clear of its edge and of what it holds. */
private const val INSIDE = 2

/**
 * A pixel all of which is in a ring 2 wide that turns a corner of the Android preset's 8dp: this far along and down
 * from the corner, where the sides of a square ring are not.
 */
private const val ARC_ALONG = 2
private const val ARC_DOWN = 3

private const val DOWN = "down"
private const val UP = "up"

/** How much wider than it is tall a chevron is while it points up or down, at the least. */
private const val UPRIGHT = 1.4f

private const val PART_OF_THE_WAY_MS = 100L
private const val THE_REST_MS = 300L
