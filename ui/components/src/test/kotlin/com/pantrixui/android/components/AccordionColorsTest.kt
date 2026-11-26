package com.pantrixui.android.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.accordion.AccordionColors
import com.pantrixui.android.components.container.accordion.AccordionPaint
import com.pantrixui.android.components.container.accordion.AccordionSection
import com.pantrixui.android.components.container.accordion.AccordionStyle
import com.pantrixui.android.components.container.accordion.AccordionVariant
import com.pantrixui.android.components.container.accordion.PantrixAccordion
import com.pantrixui.android.components.container.accordion.orTheme
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * An accordion's colours. One that is set is drawn on its part and what follows from it follows, one that is left
 * out stays the theme's, and an accordion with no fill of its own is written as what stands around it is.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class AccordionColorsTest {
    /**
     * In [TOLD_APART], where a text's colour, the second text's, the disabled text's, an icon's, the surface's and
     * the divider's are each a colour no other role has. Lines and an edge have no fill: a card has the surface.
     */
    @Test
    fun an_accordion_given_no_colours_is_drawn_in_the_theme_s() = runComposeUiTest {
        lateinit var none: Map<AccordionVariant, AccordionPaint>
        lateinit var empty: Map<AccordionVariant, AccordionPaint>
        setContent {
            TestTheme(colors = TOLD_APART) {
                val nothing: AccordionColors? = null
                none = AccordionVariant.entries.associateWith { nothing.orTheme(it) }
                empty = AccordionVariant.entries.associateWith { AccordionColors().orTheme(it) }
            }
        }
        val expected = mapOf(
            AccordionVariant.Plain to THEME,
            AccordionVariant.Bordered to THEME,
            AccordionVariant.Separated to THEME.copy(container = TOLD_APART.surface)
        )
        assertEquals(expected, none)
        assertEquals(expected, empty)
    }

    @Test
    fun a_colour_that_is_set_is_used_and_what_follows_from_it_follows() = runComposeUiTest {
        val given = listOf(
            AccordionColors(container = OWN_PURPLE),
            AccordionColors(content = OWN_AMBER),
            AccordionColors(divider = OWN_BROWN)
        )
        lateinit var painted: List<AccordionPaint>
        setContent {
            TestTheme(colors = TOLD_APART) { painted = given.map { it.orTheme(AccordionVariant.Plain) } }
        }
        val text = TOLD_APART.textPrimary
        val expected = listOf(
            // A fill no role has: the title keeps a text's colour, and the rest is told by it.
            THEME.written(text).copy(container = OWN_PURPLE),
            // A colour for what the accordion holds, on the theme's own ground: a header that cannot be pressed is
            // still the theme's disabled text there.
            THEME.copy(title = OWN_AMBER, quiet = OWN_AMBER, slots = OWN_AMBER),
            THEME.copy(divider = OWN_BROWN)
        )
        assertEquals(expected, painted)
        assertEquals(given.size + 1, (painted + THEME).toSet().size, "every change shows")
    }

    /**
     * A fill that is a role's brings what the role pairs with it, and what is given goes before the pair. The theme's
     * own grounds, given, are grounds still, in every variant.
     */
    @Test
    fun a_fill_that_is_a_role_s_brings_its_pair_and_a_ground_stays_a_ground() = runComposeUiTest {
        val primary = TOLD_APART.primary
        val given = listOf(
            AccordionColors(container = primary.color),
            AccordionColors(container = primary.color, content = OWN_AMBER),
            AccordionColors(container = primary.container),
            AccordionColors(container = TOLD_APART.surface),
            AccordionColors(container = TOLD_APART.background),
            AccordionColors(container = TOLD_APART.background, content = OWN_PINK)
        )
        lateinit var painted: List<AccordionPaint>
        lateinit var cards: List<AccordionPaint>
        setContent {
            TestTheme(colors = TOLD_APART) {
                painted = given.map { it.orTheme(AccordionVariant.Bordered) }
                cards = given.map { it.orTheme(AccordionVariant.Separated) }
            }
        }
        val ground = THEME.copy(container = TOLD_APART.background)
        val expected = listOf(
            THEME.written(primary.onColor).copy(container = primary.color),
            THEME.written(OWN_AMBER).copy(container = primary.color),
            THEME.written(primary.onContainer).copy(container = primary.container),
            THEME.copy(container = TOLD_APART.surface),
            ground,
            ground.copy(title = OWN_PINK, quiet = OWN_PINK, slots = OWN_PINK)
        )
        assertEquals(expected, painted)
        assertEquals(expected, cards, "a fill that is given is the fill of a card too")
        assertTrue(TOLD_APART.background != TOLD_APART.surface, "the two grounds are one colour: one is not told")
    }

    /**
     * Lines and an edge have no fill of their own: on a fill that gives what stands on it a colour, they are written
     * in that colour. A card covers the fill with a ground, and so does a fill that is given: there the theme's own
     * colours read again.
     */
    @Test
    fun without_a_fill_of_its_own_an_accordion_is_written_as_what_stands_around_it_is() = runComposeUiTest {
        lateinit var open: List<AccordionPaint>
        lateinit var covered: List<AccordionPaint>
        lateinit var told: AccordionPaint
        setContent {
            TestTheme(colors = TOLD_APART) {
                ProvidePantrixContentColor(OWN_PINK) {
                    val nothing: AccordionColors? = null
                    open = listOf(AccordionVariant.Plain, AccordionVariant.Bordered).map { nothing.orTheme(it) }
                    covered = listOf(
                        nothing.orTheme(AccordionVariant.Separated),
                        AccordionColors(container = TOLD_APART.surface).orTheme(AccordionVariant.Plain)
                    )
                    told = AccordionColors(content = OWN_AMBER).orTheme(AccordionVariant.Plain)
                }
            }
        }
        val around = THEME.written(OWN_PINK)
        assertEquals(listOf(around, around), open)
        val ground = THEME.copy(container = TOLD_APART.surface)
        assertEquals(listOf(ground, ground), covered)
        // What the caller gives goes before what stands around.
        assertEquals(THEME.written(OWN_AMBER), told)
    }

    /** On the theme's own ground each part has its own colour, and lines have no fill: the page shows through. */
    @Test
    fun on_the_theme_s_ground_each_part_is_drawn_in_its_own_colour() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Faq(colors = null) } }
        val theme = TOLD_APART
        assertEquals(theme.textPrimary, inkOf(TITLE))
        assertEquals(theme.textSecondary, inkOf(SUBTITLE))
        assertEquals(theme.textPrimary, inkOf(COUNT), "a text at the header's end")
        assertEquals(theme.textPrimary, inkOf(ANSWER), "a text the section shows")
        val header = drawnAs(HEADER)
        assertNotNull(header.boundsOf(theme.textPrimary, within = header.iconAtTheStart()), "the icon, as the title")
        assertNull(header.boundsOf(theme.onSurface, within = header.iconAtTheStart()), "the icon, in an icon's own")
        assertNotNull(header.boundsOf(theme.textSecondary, within = header.chevron()), "the chevron, quieter")
        assertNull(header.boundsOf(theme.textPrimary, within = header.chevron()), "the chevron, as the title")
        assertEquals(COLOR_PAGE, header[header.width / 2, INSIDE], "the header has no fill")
        val all = drawnAs(ACCORDION)
        // Two sections, and a hairline between them, from side to side.
        val lines = (0 until all.height).filter { y -> all[INSIDE, y] == theme.divider }
        assertEquals(HAIRLINE_PX, lines.size, "the rows the line covers")
        lines.forEach { y -> assertEquals(0 until all.width, all.columnsOf(theme.divider, y = y), "a line's run") }
    }

    /** A card is a ground, with an edge around it; an edge around the set has the lines inside it and no fill. */
    @Test
    fun a_card_has_the_surface_and_an_edge_and_an_edge_around_the_set_has_no_fill() = runComposeUiTest {
        var variant by mutableStateOf(AccordionVariant.Separated)
        setContent { ColorPage(colors = TOLD_APART) { Faq(colors = null, variant = variant) } }
        val theme = TOLD_APART
        val cards = drawnAs(ACCORDION)
        assertEquals(theme.divider, cards[cards.width / 2, 0], "a card's edge")
        assertEquals(COLOR_PAGE, cards[0, 0], "the corner of a card, outside its round")
        assertEquals(theme.divider, cards[ON_THE_ARC, ON_THE_ARC], "a card's edge, round its corner")
        assertEquals(theme.surface, cards[cards.width / 2, HAIRLINE_PX + INSIDE], "a card's fill")
        val onACard = drawnAs(HEADER)
        assertEquals(theme.surface, onACard[onACard.width / 2, INSIDE], "the header, on the card")
        // Between two cards the page shows: the gap is no part of either.
        val gaps = (0 until cards.height).filter { y -> cards[cards.width / 2, y] == COLOR_PAGE }
        assertEquals(GAP_PX, gaps.size, "the rows between the two cards")

        variant = AccordionVariant.Bordered
        waitForIdle()
        val set = drawnAs(ACCORDION)
        assertEquals(theme.divider, set[set.width / 2, 0], "the edge around the set")
        assertEquals(COLOR_PAGE, set[0, 0], "the corner of the set, outside its round")
        assertEquals(theme.divider, set[ON_THE_ARC, ON_THE_ARC], "the edge around the set, round its corner")
        assertEquals(theme.divider, set[0, set.height / 2], "the edge at the set's side")
        assertEquals(theme.divider, set[set.width / 2, set.height - 1], "the edge under the set")
        val inTheSet = drawnAs(HEADER)
        assertEquals(COLOR_PAGE, inTheSet[inTheSet.width / 2, INSIDE], "the header, on what is behind the set")
        assertFalse(set.shows(theme.surface), "a fill inside the edge")
        // The edge over and under, and the line between the two sections.
        val lines = (0 until set.height).filter { y -> set[set.width / 2, y] == theme.divider }
        assertEquals(3 * HAIRLINE_PX, lines.size, "the rows the edge and the line cover")
    }

    /**
     * On a fill the theme's line would not read: the edge of a card is a share of what is written there, drawn over
     * the fill.
     */
    @Test
    fun on_a_fill_the_edge_is_a_share_of_what_is_written_there() = runComposeUiTest {
        val primary = TOLD_APART.primary
        setContent {
            ColorPage(colors = TOLD_APART) {
                Faq(colors = AccordionColors(container = primary.container), variant = AccordionVariant.Separated)
            }
        }
        val cards = drawnAs(ACCORDION)
        val edge = primary.onContainer.asALine().compositeOver(primary.container)
        assertClose(edge, cards[cards.width / 2, 0], "a card's edge, on the role's soft fill")
        assertEquals(primary.container, cards[cards.width / 2, HAIRLINE_PX + INSIDE], "the fill under it")
        assertFalse(cards.shows(TOLD_APART.divider), "the theme's line on a fill")
    }

    @Test
    fun each_colour_is_drawn_on_its_own_part() = runComposeUiTest {
        var variant by mutableStateOf(AccordionVariant.Plain)
        setContent { ColorPage { Faq(colors = OWN, variant = variant) } }
        AccordionVariant.entries.forEach { next ->
            variant = next
            waitForIdle()
            val header = drawnAs(HEADER)
            assertEquals(OWN.container, header[header.width / 2, INSIDE], "the fill behind a header, $next")
            assertEquals(OWN.content, inkOf(TITLE), "the title, $next")
            assertEquals(OWN.content, inkOf(SUBTITLE), "the subtitle, $next")
            assertEquals(OWN.content, inkOf(COUNT), "a text at the header's end, $next")
            assertEquals(OWN.content, inkOf(ANSWER), "a text the section shows, $next")
            assertNotNull(header.boundsOf(OWN.content, within = header.iconAtTheStart()), "the icon, $next")
            assertNotNull(header.boundsOf(OWN.content, within = header.chevron()), "the chevron, $next")
            val all = drawnAs(ACCORDION)
            assertTrue(all.shows(OWN.divider), "the lines or the edges, $next")
            val theme = LIGHT_THEME
            assertFalse(all.shows(theme.divider) || all.shows(theme.surface), "the theme's line or fill, $next")
            val themes = all.shows(theme.textPrimary) || all.shows(theme.textSecondary)
            assertFalse(themes, "a text in the theme's colours, $next")
        }
    }

    /**
     * A style whose edge has no width has none drawn: no line between two sections, no edge around the set and none
     * around a card. Compose draws a border of no width as a hairline, a pixel wide, so the edge is left out there.
     * At the preset's width each of the three is drawn in the colour that is given: a line that is not found at no
     * width is one that was not drawn, and not one the picture would not show.
     */
    @Test
    fun a_line_and_an_edge_of_no_width_are_not_drawn() = runComposeUiTest {
        var variant by mutableStateOf(AccordionVariant.Plain)
        var style by mutableStateOf<AccordionStyle?>(null)
        setContent {
            ColorPage(colors = TOLD_APART) {
                Faq(colors = AccordionColors(divider = OWN_BROWN), variant = variant, style = style)
            }
        }

        fun lined(): List<AccordionVariant> = AccordionVariant.entries.filter { next ->
            variant = next
            waitForIdle()
            drawnAs(ACCORDION).shows(OWN_BROWN)
        }
        assertEquals(AccordionVariant.entries, lined(), "the variants that draw a line of the preset's width")
        style = AccordionStyle(borderWidth = 0.dp)
        assertEquals(emptyList(), lined(), "the variants that draw a line of no width")
    }

    /**
     * A header that cannot be pressed is written in the theme's disabled text on a ground, all of it: its title, its
     * second line, what it has at its end and its chevron. On a fill it keeps a share of the title's colour.
     */
    @Test
    fun a_header_that_cannot_be_pressed_is_written_in_the_disabled_colour() = runComposeUiTest {
        var colors by mutableStateOf<AccordionColors?>(null)
        setContent { ColorPage(colors = TOLD_APART) { Faq(colors = colors, locked = true) } }
        val disabled = TOLD_APART.textDisabled
        val locked = listOf(LOCKED, LOCKED_SUBTITLE, LOCKED_COUNT)
        assertEquals(listOf(disabled, disabled, disabled), locked.map { inkOf(it) })
        val header = drawnAs(LOCKED_HEADER)
        assertNotNull(header.boundsOf(disabled, within = header.chevron()), "the chevron of a disabled header")
        assertNull(header.boundsOf(TOLD_APART.textSecondary, within = header.chevron()), "a chevron that is not")
        assertFalse(header.shows(TOLD_APART.disabledContent), "a disabled control's colour, and not a text's")

        colors = AccordionColors(container = TOLD_APART.primary.color)
        waitForIdle()
        val faded = TOLD_APART.primary.onColor.copy(alpha = DISABLED_ON_A_FILL)
        assertEquals(listOf(faded, faded, faded), locked.map { inkOf(it) })
        assertEquals(TOLD_APART.primary.onColor, inkOf(TITLE), "a header that can be pressed, beside it")
    }

    /**
     * What a section shows, and what a header has at its end, are given no colour on a ground, where a text has its
     * own, whatever is around the accordion's cards; on a fill, and where the caller gave one, the accordion's.
     */
    @Test
    fun what_a_section_holds_is_given_a_colour_only_where_its_own_would_not_read() = runComposeUiTest {
        var variant by mutableStateOf(AccordionVariant.Separated)
        var colors by mutableStateOf<AccordionColors?>(null)
        setContent {
            ColorPage(colors = TOLD_APART) {
                ProvidePantrixContentColor(OWN_PINK) { Faq(colors = colors, variant = variant) }
            }
        }
        val text = TOLD_APART.textPrimary
        assertEquals(listOf(text, text, text), listOf(TITLE, COUNT, ANSWER).map { inkOf(it) }, "on a card")
        variant = AccordionVariant.Plain
        waitForIdle()
        val around = listOf(OWN_PINK, OWN_PINK, OWN_PINK)
        assertEquals(around, listOf(TITLE, COUNT, ANSWER).map { inkOf(it) }, "on the fill")
        assertEquals(OWN_PINK, inkOf(SUBTITLE), "the second line, on the fill")
        colors = AccordionColors(container = TOLD_APART.primary.color)
        waitForIdle()
        val paired = TOLD_APART.primary.onColor
        assertEquals(listOf(paired, paired, paired), listOf(TITLE, COUNT, ANSWER).map { inkOf(it) }, "on a role's fill")
    }
}

/**
 * An accordion with every part there is to colour: an open section with all a header can hold, and a plain one
 * under it. Where one is [locked], a header that cannot be pressed stands over them and nothing is open: three
 * sections with one open are taller than the window is, at four pixels to a dp.
 */
@Composable
private fun Faq(
    colors: AccordionColors?,
    variant: AccordionVariant = AccordionVariant.Plain,
    locked: Boolean = false,
    style: AccordionStyle? = null
) {
    val closed = AccordionSection(
        key = "billing",
        title = LOCKED,
        subtitle = LOCKED_SUBTITLE,
        enabled = false,
        trailing = { PantrixText(text = LOCKED_COUNT) }
    ) { PantrixText(text = "By card") }
    PantrixAccordion(
        sections = listOfNotNull(closed.takeIf { locked }) + listOf(
            AccordionSection(
                key = "delivery",
                title = TITLE,
                subtitle = SUBTITLE,
                icon = PantrixIcons.Star,
                trailing = { PantrixText(text = COUNT) }
            ) { PantrixText(text = ANSWER) },
            AccordionSection(key = "returns", title = "Returns") { PantrixText(text = "Within thirty days") }
        ),
        expanded = if (locked) emptySet() else setOf("delivery"),
        onExpandedChange = {},
        variant = variant,
        style = style,
        colors = colors,
        tagKey = "faq"
    )
}

/**
 * [this] with all the accordion holds written in [content], and its lines a share of it: on a fill that is no ground
 * of the theme's.
 */
private fun AccordionPaint.written(content: Color): AccordionPaint = copy(
    title = content,
    quiet = content,
    disabled = content.copy(alpha = DISABLED_ON_A_FILL),
    divider = content.asALine(),
    slots = content,
    ring = content
)

/** Where a header of the Android preset has its icon, on the colour page: its padding in, half way down. */
private fun PixelMap.iconAtTheStart(): IntRect = iconFrom(left = PADDING_PX)

/** Where a header of the Android preset has its chevron: an icon large, its padding from the end. */
private fun PixelMap.chevron(): IntRect = iconFrom(left = width - PADDING_PX - ICON_PX)

private fun PixelMap.iconFrom(left: Int): IntRect {
    val top = (height - ICON_PX) / 2
    return IntRect(left, top, left + ICON_PX, top + ICON_PX)
}

/** What an accordion of lines given no colours is drawn in, in [TOLD_APART]. */
private val THEME = AccordionPaint(
    container = Color.Transparent,
    title = TOLD_APART.textPrimary,
    quiet = TOLD_APART.textSecondary,
    disabled = TOLD_APART.textDisabled,
    divider = TOLD_APART.divider,
    slots = Color.Unspecified,
    ring = TOLD_APART.focusRing
)

private val OWN = AccordionColors(container = OWN_PURPLE, content = OWN_AMBER, divider = OWN_TEAL)

private const val ACCORDION = "Accordion_faq"
private const val HEADER = "Accordion_faq.Header_delivery"
private const val LOCKED_HEADER = "Accordion_faq.Header_billing"
private const val TITLE = "Delivery"
private const val SUBTITLE = "Two working days"
private const val COUNT = "3"
private const val ANSWER = "Before noon, the next day"
private const val LOCKED = "Billing"
private const val LOCKED_SUBTITLE = "Not open yet"
private const val LOCKED_COUNT = "7"

/** How much of the title's colour a disabled header keeps on a fill. */
private const val DISABLED_ON_A_FILL = 0.38f

/** On the colour page, which has four pixels to a dp: a hairline, the Android preset's padding, icon and gap. */
private const val HAIRLINE_PX = 4
private const val PADDING_PX = 64
private const val ICON_PX = 96
private const val GAP_PX = 32

/** This far inside a part, in pixels: clear of its edge. */
private const val INSIDE = 2

/**
 * A pixel all of which is in a hairline that turns a corner of the Android preset's 8dp on the colour page: this
 * far along and down from the corner, where the sides of a square edge are not.
 */
private const val ON_THE_ARC = 10
