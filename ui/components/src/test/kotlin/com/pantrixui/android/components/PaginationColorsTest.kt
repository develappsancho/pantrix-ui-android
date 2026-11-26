package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.data.pagination.PaginationColors
import com.pantrixui.android.components.data.pagination.PaginationLayout
import com.pantrixui.android.components.data.pagination.PaginationStyle
import com.pantrixui.android.components.data.pagination.PantrixPagination
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * What a pagination is drawn in: the theme's colours on the theme's grounds, what is written on a fill where it
 * stands on one, and a colour of its own on the part it is for. Read in [TOLD_APART], where no two of the theme's
 * roles are one colour, and from the pixels: a page's digits are for the eye alone, and say nothing to a test.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = WIDE_QUALIFIERS)
class PaginationColorsTest {
    @Test
    fun on_the_theme_s_ground_each_part_has_the_theme_s_colour() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Rows(colors = null) } }
        val theme = TOLD_APART
        assertEquals(
            Drawn(
                number = theme.textPrimary,
                control = theme.textSecondary,
                selectedContainer = theme.primary.container,
                selectedContent = theme.primary.onContainer,
                words = theme.textPrimary
            ),
            drawn(on = COLOR_PAGE)
        )
    }

    /** A fill says what is written on it: the row is written in that, and the page on screen has a share of it. */
    @Test
    fun on_a_fill_the_row_is_what_is_written_on_the_fill() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) { OnAFill { Rows(colors = null) } }
        }
        assertEquals(
            Drawn(
                number = OWN_AMBER,
                control = OWN_AMBER,
                selectedContainer = OWN_AMBER.copy(alpha = SELECTED_SHARE).compositeOver(OWN_BROWN),
                selectedContent = OWN_AMBER,
                words = OWN_AMBER
            ),
            drawn(on = OWN_BROWN)
        )
    }

    /** A card writes in the theme's own ink on the theme's ground: the row in it is on a ground still. */
    @Test
    fun where_what_is_written_is_the_theme_s_own_ink_the_row_is_on_a_ground() = runComposeUiTest {
        var ink by mutableStateOf(TOLD_APART.textPrimary)
        setContent {
            ColorPage(colors = TOLD_APART) {
                CompositionLocalProvider(LocalPantrixContentColor provides ink) { Rows(colors = null) }
            }
        }
        val theme = TOLD_APART
        val onAGround = Drawn(
            number = theme.textPrimary,
            control = theme.textSecondary,
            selectedContainer = theme.primary.container,
            selectedContent = theme.primary.onContainer,
            words = theme.textPrimary
        )
        listOf(theme.textPrimary, theme.onSurface, theme.textSecondary, Color.Unspecified).forEach { own ->
            ink = own
            waitForIdle()
            assertEquals(onAGround, drawn(on = COLOR_PAGE), "written in $own")
        }
    }

    @Test
    fun each_colour_of_its_own_is_drawn_on_its_own_part_of_the_row() = runComposeUiTest {
        var filled by mutableStateOf(false)
        setContent {
            ColorPage(colors = TOLD_APART) {
                if (filled) OnAFill { Rows(colors = OWN) } else Rows(colors = OWN)
            }
        }
        val own = Drawn(OWN.content, OWN.control, OWN.selectedContainer, OWN.selectedContent, words = OWN.content)
        assertEquals(own, drawn(on = COLOR_PAGE))
        filled = true
        waitForIdle()
        assertEquals(own, drawn(on = OWN_BROWN), "on a fill")
    }

    /** A colour that is set changes its own part alone; the fill of the page on screen brings its pair with it. */
    @Test
    fun a_colour_that_is_set_leaves_the_others_the_theme_s() = runComposeUiTest {
        var colors by mutableStateOf(PaginationColors(content = OWN.content))
        setContent { ColorPage(colors = TOLD_APART) { Rows(colors = colors) } }
        val theme = TOLD_APART
        val themes = Drawn(
            number = theme.textPrimary,
            control = theme.textSecondary,
            selectedContainer = theme.primary.container,
            selectedContent = theme.primary.onContainer,
            words = theme.textPrimary
        )
        assertEquals(themes.copy(number = OWN.content, words = OWN.content), drawn(on = COLOR_PAGE))
        colors = PaginationColors(control = OWN.control)
        waitForIdle()
        assertEquals(themes.copy(control = OWN.control), drawn(on = COLOR_PAGE))
        colors = PaginationColors(selectedContent = OWN.selectedContent)
        waitForIdle()
        assertEquals(themes.copy(selectedContent = OWN.selectedContent), drawn(on = COLOR_PAGE))
        // A role's fill is written on in what the theme pairs with it; a fill no role has, as the brand's is.
        colors = PaginationColors(selectedContainer = theme.success.container)
        waitForIdle()
        val success = theme.success
        val paired = themes.copy(selectedContainer = success.container, selectedContent = success.onContainer)
        assertEquals(paired, drawn(on = COLOR_PAGE))
        colors = PaginationColors(selectedContainer = OWN.selectedContainer)
        waitForIdle()
        assertEquals(themes.copy(selectedContainer = OWN.selectedContainer), drawn(on = COLOR_PAGE))
    }

    @Test
    fun a_row_that_cannot_be_pressed_is_drawn_in_the_theme_s_disabled_colours() = runComposeUiTest {
        var filled by mutableStateOf(false)
        setContent {
            ColorPage(colors = TOLD_APART) {
                if (filled) OnAFill { Rows(colors = null, enabled = false) } else Rows(colors = null, enabled = false)
            }
        }
        val theme = TOLD_APART
        assertEquals(
            Drawn(
                number = theme.textDisabled,
                control = theme.textDisabled,
                selectedContainer = theme.disabledContainer,
                selectedContent = theme.disabledContent,
                words = theme.textDisabled
            ),
            drawn(on = COLOR_PAGE)
        )
        // On a fill the theme's disabled colours are no more for it than its others: a share of what is written.
        filled = true
        waitForIdle()
        val faded = OWN_AMBER.copy(alpha = DISABLED_SHARE)
        val written = listOf(faded.compositeOver(OWN_BROWN), OWN_AMBER)
        listOf("$FEW.Page_1", "$FEW.Step_previous", "$FEW.Step_next").forEach { part ->
            assertEquals(setOf(written.first()), inksOf(part, written), part)
        }
        assertEquals(faded, inkOf(WORDS))
        // The page on screen keeps a fill, fainter still: a share of the faded colour.
        val fill = current().let { it[it.width / 2, EDGE_PX] }
        assertClose(faded.copy(alpha = DISABLED_SHARE * SELECTED_SHARE).compositeOver(OWN_BROWN), fill, "its fill")
        assertTrue(!fill.isCloseTo(OWN_BROWN), "the page on screen has no fill")
    }

    /** Previous on the first page and next on the last are there, and drawn as what cannot be pressed. */
    @Test
    fun a_button_at_the_row_s_end_is_drawn_disabled_and_the_other_is_not() = runComposeUiTest {
        var page by mutableIntStateOf(1)
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixPagination(page = page, pageCount = 3, onPageChange = {}, tagKey = "few")
            }
        }
        val theme = TOLD_APART
        val inks = listOf(theme.textSecondary, theme.textDisabled, theme.disabledContent, theme.textPrimary)
        assertEquals(setOf(theme.textDisabled), inksOf("$FEW.Step_previous", inks))
        assertEquals(setOf(theme.textSecondary), inksOf("$FEW.Step_next", inks))
        page = 3
        waitForIdle()
        assertEquals(setOf(theme.textSecondary), inksOf("$FEW.Step_previous", inks))
        assertEquals(setOf(theme.textDisabled), inksOf("$FEW.Step_next", inks))
    }

    /**
     * The ring is around the item that has the focus, in the theme's colour on a ground and in what is written on a
     * fill. It goes with the focus when next has taken the row to its end: the button it leaves has none.
     */
    @Test
    fun the_ring_is_around_the_item_that_has_the_focus_and_leaves_a_button_at_the_row_s_end() = runComposeUiTest {
        var page by mutableIntStateOf(2)
        var filled by mutableStateOf(false)
        setKeyboardContent {
            ColorPage(colors = TOLD_APART) {
                val row = @Composable {
                    Box(Modifier.testTag(STAGE).padding(8.dp)) {
                        PantrixPagination(page = page, pageCount = 3, onPageChange = { page = it }, tagKey = "few")
                    }
                }
                if (filled) OnAFill { row() } else row()
            }
        }
        val ring = TOLD_APART.focusRing
        assertEquals(emptyList(), ringed(ring))
        onNodeWithTag("$FEW.Step_next").requestFocus()
        waitForIdle()
        assertEquals(listOf("$FEW.Step_next"), ringed(ring))
        onNodeWithTag("$FEW.Step_next").performKeyInput { pressKey(Key.Enter) }
        waitForIdle()
        assertEquals(3, page)
        onNodeWithTag("$FEW.Page_3").assertIsFocused()
        assertEquals(listOf("$FEW.Page_3"), ringed(ring))
        // On a fill the theme's ring is no colour for it: the ring is what is written there.
        filled = true
        waitForIdle()
        onNodeWithTag("$FEW.Page_1").requestFocus()
        waitForIdle()
        assertEquals(listOf("$FEW.Page_1"), ringed(OWN_AMBER))
        assertEquals(emptyList(), ringed(ring))
    }

    /**
     * What the rows on the page are drawn in, each part one colour: a page's number, previous, next and the gaps'
     * marks, the fill of the page on screen and the number on it, and the words of the short row. [on] is what the
     * rows stand on.
     */
    private fun ComposeUiTest.drawn(on: Color): Drawn {
        val inks = INKS
        val current = current()
        val gaps = drawnAs(GAPS)
        val item = (ITEM * PX).toInt()
        // The marks of the two gaps: the row is previous, a gap, the page on screen, a gap and next.
        val marks = listOf(1, 3).flatMap { place ->
            val left = place * (item + GAP_PX)
            inks.filter { gaps.boundsOf(it, within = IntRect(left, 0, left + item, gaps.height)) != null }
        }
        val controls = inksOf("$FEW.Step_previous", inks) + inksOf("$FEW.Step_next", inks) + marks +
            inksOf("$SHORT.Step_previous", inks) + inksOf("$SHORT.Step_next", inks)
        val numbers = inksOf("$FEW.Page_1", inks) + inksOf("$FEW.Page_3", inks)
        // A page that is not on screen has no fill: what the row stands on is seen in it.
        assertClose(on, drawnAs("$FEW.Page_1").let { it[it.width / 2, EDGE_PX] }, "the first page's fill")
        // The fill of the page on screen has the item's corners, and its number is in the middle of it.
        assertClose(on, current[1, 1], "the corner of the page on screen")
        val number = inks.firstNotNullOf { ink -> current.boundsOf(ink) }
        val off = (number.left + number.right - current.width) / 2 to (number.top + number.bottom - current.height) / 2
        assertTrue(abs(off.first) <= OFF_PX && abs(off.second) <= OFF_PX, "the number is $off from the middle")
        return Drawn(
            number = numbers.single(),
            control = controls.toSet().single(),
            selectedContainer = current[current.width / 2, EDGE_PX].nearestOf(fillsOn(on)),
            selectedContent = inksOf("$FEW.Page_2", inks).single(),
            words = inkOf(WORDS)
        )
    }

    /** The page on screen of the row of three, as it is drawn. */
    private fun ComposeUiTest.current() = drawnAs("$FEW.Page_2")

    /** The colours among [inks] that the node tagged [tag] shows. */
    private fun ComposeUiTest.inksOf(
        tag: String,
        inks: List<Color>
    ): Set<Color> = drawnAs(tag).let { image -> inks.filter { image.shows(it) }.toSet() }

    /** The items of the few-pages row that have a ring of [color] around them, from the row's start. */
    private fun ComposeUiTest.ringed(color: Color): List<String> {
        val stage = onNodeWithTag(STAGE).getBoundsInRoot()
        val image = drawnAs(STAGE)
        val items = listOf("Step_previous", "Page_1", "Page_2", "Page_3", "Step_next").map { "$FEW.$it" }
        return items.filter { item ->
            // Over the item, where no neighbour's ring can be: a ring is the width of the gap away, and as wide.
            val bounds = onNodeWithTag(item).getBoundsInRoot()
            val left = ((bounds.left - stage.left).value * PX).toInt()
            val right = ((bounds.right - stage.left).value * PX).toInt()
            val top = ((bounds.top - stage.top).value * PX).toInt()
            image.boundsOf(color, within = IntRect(left, top - RING_PX, right, top)) != null
        }
    }

    /** This colour as the one of [colors] it is nearest to: a fill is read from one pixel, which rounding moves. */
    private fun Color.nearestOf(colors: List<Color>): Color = colors.firstOrNull { isCloseTo(it) } ?: this

    /** What the parts of the rows are drawn in. */
    private data class Drawn(
        val number: Color,
        val control: Color,
        val selectedContainer: Color,
        val selectedContent: Color,
        val words: Color
    )

    private companion object {
        const val FEW = "Pagination_few"
        const val GAPS = "Pagination_gaps"
        const val SHORT = "Pagination_short"
        const val STAGE = "stage"
        const val WORDS = "Page 2 of 3"

        /** How many pixels a dp is on a colour page, an item's room in dp, and its gap and an edge's inset. */
        const val PX = 4f
        const val ITEM = 48f
        const val GAP_PX = 16
        const val EDGE_PX = 6

        /** How far from the middle of its item a number may be drawn: a digit is not as wide as it is spaced. */
        const val OFF_PX = 8

        /** How far outside an item its ring ends: a gap of 2dp and a ring of 2dp. */
        const val RING_PX = 16

        const val SELECTED_SHARE = 0.16f
        const val DISABLED_SHARE = 0.38f

        val OWN = PaginationColors(
            content = OWN_PURPLE,
            control = OWN_TEAL,
            selectedContainer = OWN_ORANGE,
            selectedContent = OWN_PINK
        )

        /** What a part may be written in: the theme's inks that are told apart, and the tests' own. */
        val INKS = listOf(
            TOLD_APART.textPrimary,
            TOLD_APART.textSecondary,
            TOLD_APART.textDisabled,
            TOLD_APART.disabledContent,
            TOLD_APART.onSurface,
            TOLD_APART.primary.onContainer,
            TOLD_APART.success.onContainer,
            OWN_AMBER,
            OWN_PURPLE,
            OWN_TEAL,
            OWN_PINK
        )

        /** What the page on screen may be filled with, on [on]. */
        fun fillsOn(on: Color): List<Color> = listOf(
            TOLD_APART.primary.container,
            TOLD_APART.success.container,
            TOLD_APART.disabledContainer,
            OWN_ORANGE,
            OWN_AMBER.copy(alpha = SELECTED_SHARE).compositeOver(on),
            OWN_AMBER.copy(alpha = DISABLED_SHARE * SELECTED_SHARE).compositeOver(on)
        )
    }
}

/** A fill that is no ground of the theme's, and says what is written on it: [OWN_AMBER]. */
@Composable
private fun OnAFill(content: @Composable ColumnScope.() -> Unit) {
    PantrixSurface(color = OWN_BROWN, contentColor = OWN_AMBER) { Column(content = content) }
}

/**
 * A row of three pages on its second, where every item is pressed somewhere; a row that is the page on screen
 * between two gaps; and the short row.
 */
@Composable
private fun ColumnScope.Rows(
    colors: PaginationColors?,
    enabled: Boolean = true
) {
    PantrixPagination(page = 2, pageCount = 3, onPageChange = {}, enabled = enabled, colors = colors, tagKey = "few")
    PantrixPagination(
        page = 10,
        pageCount = 20,
        onPageChange = {},
        siblingCount = 0,
        boundaryCount = 0,
        enabled = enabled,
        colors = colors,
        tagKey = "gaps"
    )
    PantrixPagination(
        page = 2,
        pageCount = 3,
        onPageChange = {},
        enabled = enabled,
        style = PaginationStyle(layout = PaginationLayout.Compact),
        colors = colors,
        tagKey = "short"
    )
}

/** A window wide enough at a colour page's four pixels to a dp for a row of three pages and their buttons. */
private const val WIDE_QUALIFIERS = "w1200dp-h1000dp-mdpi"
