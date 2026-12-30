package com.pantrixui.android.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.datatable.DataTableCell
import com.pantrixui.android.components.data.datatable.DataTableChevron
import com.pantrixui.android.components.data.datatable.DataTableColors
import com.pantrixui.android.components.data.datatable.DataTableColumn
import com.pantrixui.android.components.data.datatable.DataTableLayout
import com.pantrixui.android.components.data.datatable.DataTablePaint
import com.pantrixui.android.components.data.datatable.DataTablePin
import com.pantrixui.android.components.data.datatable.DataTableSort
import com.pantrixui.android.components.data.datatable.DataTableSortArrowPlace
import com.pantrixui.android.components.data.datatable.DataTableSortMark
import com.pantrixui.android.components.data.datatable.DataTableStyle
import com.pantrixui.android.components.data.datatable.DataTableTone
import com.pantrixui.android.components.data.datatable.DataTableVariant
import com.pantrixui.android.components.data.datatable.PantrixDataTable
import com.pantrixui.android.components.data.datatable.orTheme
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A data table's colours. One that is set is drawn on its part and what follows from it follows, one that is left
 * out stays the theme's, and a table with no fill of its own is written as what stands around it is.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Suppress("LargeClass") // Every colour of the table: its header, its rows, its tones, its marks and its list.
class DataTableColorsTest {
    /**
     * In [TOLD_APART], where a text's colour, the second text's and the divider's are each a colour no other role
     * has. A table has no fill: it stands on what is behind it.
     */
    @Test
    fun a_table_given_no_colours_is_drawn_in_the_theme_s() = runComposeUiTest {
        lateinit var none: DataTablePaint
        lateinit var empty: DataTablePaint
        setContent {
            TestTheme(colors = TOLD_APART) {
                val nothing: DataTableColors? = null
                none = nothing.orTheme()
                empty = DataTableColors().orTheme()
            }
        }
        assertEquals(THEME, none)
        assertEquals(THEME, empty)
    }

    @Test
    fun a_colour_that_is_set_is_used_and_what_follows_from_it_follows() = runComposeUiTest {
        val given = listOf(
            DataTableColors(container = OWN_PURPLE),
            DataTableColors(content = OWN_AMBER),
            DataTableColors(headerContent = OWN_ORANGE),
            DataTableColors(stripe = OWN_BROWN),
            DataTableColors(selected = OWN_PINK),
            DataTableColors(divider = OWN_TEAL),
            DataTableColors(sortedHeaderContent = OWN_PURPLE)
        )
        lateinit var painted: List<DataTablePaint>
        setContent { TestTheme(colors = TOLD_APART) { painted = given.map { it.orTheme() } } }
        val expected = listOf(
            // A fill no role has: the table keeps a text's colour, and the rest is told by it.
            THEME.written(TOLD_APART.textPrimary).copy(container = OWN_PURPLE),
            // A colour for what the table holds, on the theme's own ground: the lines and the ring stay the theme's.
            THEME.copy(
                ink = OWN_AMBER,
                quiet = OWN_AMBER,
                slots = OWN_AMBER,
                headerInk = OWN_AMBER,
                sortedHeaderInk = OWN_AMBER,
                stripe = OWN_AMBER.copy(alpha = STRIPE)
            ),
            // The sorting header is written as the others are unless given: given, the others stay as they were.
            THEME.copy(headerInk = OWN_ORANGE, sortedHeaderInk = OWN_ORANGE),
            THEME.copy(stripe = OWN_BROWN),
            THEME.copy(selected = OWN_PINK),
            THEME.copy(divider = OWN_TEAL),
            THEME.copy(sortedHeaderInk = OWN_PURPLE)
        )
        assertEquals(expected, painted)
        assertEquals(given.size + 1, (painted + THEME).toSet().size, "every change shows")
    }

    /** A fill that is a role's brings what the role pairs with it, and the theme's own grounds are grounds still. */
    @Test
    fun a_fill_that_is_a_role_s_brings_its_pair_and_a_ground_stays_a_ground() = runComposeUiTest {
        val primary = TOLD_APART.primary
        val given = listOf(
            DataTableColors(container = primary.color),
            DataTableColors(container = primary.color, content = OWN_AMBER),
            DataTableColors(container = primary.container),
            DataTableColors(container = TOLD_APART.surface),
            DataTableColors(container = TOLD_APART.background),
            DataTableColors(container = TOLD_APART.background, content = OWN_PINK)
        )
        lateinit var painted: List<DataTablePaint>
        setContent { TestTheme(colors = TOLD_APART) { painted = given.map { it.orTheme() } } }
        val ground = THEME.copy(container = TOLD_APART.background)
        val expected = listOf(
            THEME.written(primary.onColor).copy(container = primary.color),
            THEME.written(OWN_AMBER).copy(container = primary.color),
            THEME.written(primary.onContainer).copy(container = primary.container),
            THEME.copy(container = TOLD_APART.surface),
            ground,
            ground.copy(
                ink = OWN_PINK,
                quiet = OWN_PINK,
                slots = OWN_PINK,
                headerInk = OWN_PINK,
                sortedHeaderInk = OWN_PINK,
                stripe = OWN_PINK.copy(alpha = STRIPE)
            )
        )
        assertEquals(expected, painted)
        assertTrue(TOLD_APART.background != TOLD_APART.surface, "the two grounds are one colour: one is not told")
    }

    /**
     * The header's band is written in its own pair, whatever the table is written in: the neutral band of a report
     * in the neutral role's content, and a band that is a ground in the theme's second text, on a table of any fill.
     */
    @Test
    fun a_header_s_band_is_written_in_what_reads_on_the_band() = runComposeUiTest {
        val neutral = TOLD_APART.neutral
        val primary = TOLD_APART.primary
        val given = listOf(
            DataTableColors(headerContainer = neutral.container),
            DataTableColors(headerContainer = neutral.container, headerContent = OWN_ORANGE),
            DataTableColors(headerContainer = TOLD_APART.surface),
            DataTableColors(headerContainer = OWN_TEAL),
            DataTableColors(container = primary.color, headerContainer = TOLD_APART.surface),
            DataTableColors(container = primary.color, headerContainer = TOLD_APART.background),
            DataTableColors(container = primary.color, headerContainer = neutral.container)
        )
        lateinit var painted: List<DataTablePaint>
        setContent { TestTheme(colors = TOLD_APART) { painted = given.map { it.orTheme() } } }
        val filled = THEME.written(primary.onColor).copy(container = primary.color)
        val second = TOLD_APART.textSecondary
        val ring = TOLD_APART.focusRing
        val expected = listOf(
            THEME.copy(header = neutral.container).headed(neutral.onContainer, ring = neutral.onContainer),
            THEME.copy(header = neutral.container).headed(OWN_ORANGE, ring = OWN_ORANGE),
            THEME.copy(header = TOLD_APART.surface),
            // A band no role has says nothing of what reads on it: the names stay what they were.
            THEME.copy(header = OWN_TEAL, headerRing = second),
            filled.copy(header = TOLD_APART.surface).headed(second, ring = ring),
            filled.copy(header = TOLD_APART.background).headed(second, ring = ring),
            filled.copy(header = neutral.container).headed(neutral.onContainer, ring = neutral.onContainer)
        )
        assertEquals(expected, painted)
        assertTrue(primary.onColor != second, "a filled table's text is the second text: the band's is not told")
    }

    /** A table has no fill of its own: on a fill that gives what stands on it a colour, it is written in that. */
    @Test
    fun without_a_fill_of_its_own_a_table_is_written_as_what_stands_around_it_is() = runComposeUiTest {
        lateinit var open: DataTablePaint
        lateinit var covered: DataTablePaint
        setContent {
            TestTheme(colors = TOLD_APART) {
                ProvidePantrixContentColor(OWN_AMBER) {
                    val nothing: DataTableColors? = null
                    open = nothing.orTheme()
                    covered = DataTableColors(container = TOLD_APART.surface).orTheme()
                }
            }
        }
        assertEquals(THEME.written(OWN_AMBER), open)
        assertEquals(THEME.copy(container = TOLD_APART.surface), covered, "a ground that is given covers the fill")
    }

    /** On the theme's own ground each part has its own colour, and the table has no fill: the page shows through. */
    @Test
    fun on_the_theme_s_ground_each_part_is_drawn_in_its_own_colour() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Colours() } }
        val theme = TOLD_APART
        assertEquals(theme.textSecondary, inkOf("Name"), "a header's name")
        assertEquals(theme.textPrimary, inkOf("Ada"), "a value")
        val table = drawnAs(TABLE)
        assertEquals(COLOR_PAGE, table[INSIDE, HEADER_PX / 2], "the header has no fill")
        assertEquals(COLOR_PAGE, table[INSIDE, HEADER_PX + ROW_PX / 2], "a row has no fill")
        // A line under the header and one between each two rows, from side to side, and none after the last.
        val lines = (0 until table.height).filter { y -> table[INSIDE, y] == theme.divider }
        val under = (HEADER_PX - HAIRLINE_PX until HEADER_PX).toList()
        val between = (1 until ROWS).flatMap { row -> List(HAIRLINE_PX) { HEADER_PX + row * ROW_PX + it } }
        assertEquals(under + between, lines, "the rows of pixels the lines cover")
        lines.forEach { y -> assertEquals(0 until table.width, table.columnsOf(theme.divider, y = y), "a line's run") }
        assertEquals(HEADER_PX + ROWS * ROW_PX, table.height, "the table's height")
    }

    /** An edge around the table in its shape, and in a grid a line between the columns as well. */
    @Test
    fun an_edge_goes_around_the_table_and_a_grid_has_a_line_between_its_columns() = runComposeUiTest {
        var variant by mutableStateOf(DataTableVariant.Bordered)
        setContent { ColorPage(colors = TOLD_APART) { Colours(variant = variant) } }
        val line = TOLD_APART.divider
        val edged = drawnAs(TABLE)
        assertEquals(line, edged[edged.width / 2, 0], "the edge over the table")
        assertEquals(line, edged[0, edged.height / 2], "the edge at its side")
        assertEquals(line, edged[edged.width - 1, edged.height / 2], "the edge at its other side")
        assertEquals(line, edged[edged.width / 2, edged.height - 1], "the edge under it")
        assertEquals(COLOR_PAGE, edged[0, 0], "the corner, outside its round")
        // The edge over and under, the line under the header, and the two between the three rows.
        val down = (0 until edged.height).count { y -> edged[edged.width / 2, y] == line }
        assertEquals((ROWS + 2) * HAIRLINE_PX, down, "the rows of pixels the edge and the lines cover")
        val middle = HAIRLINE_PX + HEADER_PX + ROW_PX / 2
        assertEquals(2 * HAIRLINE_PX, (0 until edged.width).count { x -> edged[x, middle] == line }, "no line between")

        variant = DataTableVariant.Grid
        waitForIdle()
        val grid = drawnAs(TABLE)
        // The edge at the two sides and a line at the end of the first of the two columns: in the header too.
        listOf(HAIRLINE_PX + HEADER_PX / 2, middle).forEach { y ->
            val across = (0 until grid.width).filter { x -> grid[x, y] == line }
            val inner = (grid.width - 2 * HAIRLINE_PX) / 2
            val between = List(HAIRLINE_PX) { HAIRLINE_PX + inner - HAIRLINE_PX + it }
            val expected = List(HAIRLINE_PX) { it } + between + List(HAIRLINE_PX) { grid.width - HAIRLINE_PX + it }
            assertEquals(expected, across, "the columns of pixels the edge and the line cover, at $y")
        }
    }

    /**
     * The chosen cell has a frame round the whole of it in the theme's primary colour, as tall as its row where the
     * other cell of the row is taller than its own words: right under the line between the rows, which covers none of
     * it, and as thick on each of its sides. No other cell has one, and a screen reader is told it is the chosen one.
     * In the list, the record's line of that column has the frame, and the record's other lines none.
     */
    @Test
    fun the_chosen_cell_is_framed_in_the_primary_colour_as_tall_as_its_row() = runComposeUiTest {
        var layout by mutableStateOf(DataTableLayout.Table)
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixDataTable(
                    rows = GUESTS.take(3),
                    columns = remember {
                        listOf(
                            // A name over two lines: its row is taller than the city's words.
                            DataTableColumn(key = "name", header = "Name") { guest ->
                                Column {
                                    PantrixText(guest.name)
                                    PantrixText("of ${guest.city}")
                                }
                            },
                            DataTableColumn.text(key = "city", header = "City") { it.city }
                        )
                    },
                    modifier = Modifier.width(200.dp),
                    rowKey = { it.id },
                    layout = layout,
                    style = LOW,
                    selectedCell = DataTableCell("grace", "city"),
                    tagKey = "colours"
                )
            }
        }
        val primary = TOLD_APART.primary.color
        val chosen = drawnAs(row("grace"))
        val frame = assertNotNull(chosen.boundsOf(primary), "the frame")
        assertTrue(chosen.height > ROW_PX * 3 / 2, "the name runs over two lines: ${chosen.height}")
        val inTheColumn = frame.left >= COLUMN_OF_TWO_PX - 2 && frame.right >= chosen.width - 2
        assertTrue(inTheColumn, "in the city's column: $frame")
        // From right under the line the row draws over its top to its foot.
        assertEquals(HAIRLINE_PX, frame.top, "right under the line between the rows: $frame")
        assertTrue(frame.bottom >= chosen.height - 2, "to the row's foot: $frame in ${chosen.height}")
        val across = frame.center.x
        val down = frame.center.y
        val sides = mapOf(
            "top" to (frame.top until frame.bottom).takeWhile { chosen[across, it] == primary }.size,
            "bottom" to (frame.bottom - 1 downTo frame.top).takeWhile { chosen[across, it] == primary }.size,
            "start" to (frame.left until frame.right).takeWhile { chosen[it, down] == primary }.size,
            "end" to (frame.right - 1 downTo frame.left).takeWhile { chosen[it, down] == primary }.size
        )
        assertEquals(mapOf("top" to FRAME_PX, "bottom" to FRAME_PX, "start" to FRAME_PX, "end" to FRAME_PX), sides)
        assertNull(drawnAs(row("ada")).boundsOf(primary), "a frame in another row")
        onNodeWithTag("$TABLE.Cell_grace/city").assert(SemanticsMatcher.expectValue(SemanticsProperties.Selected, true))
        onNodeWithTag("$TABLE.Cell_grace/name").assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Selected))
        layout = DataTableLayout.List
        waitForIdle()
        val record = drawnAs(row("grace"))
        val line = assertNotNull(record.boundsOf(primary), "the frame of the record's line")
        assertTrue(line.height < record.height / 2, "the line alone, and not the record: $line in ${record.height}")
        // The frame has the room between two lines, and does not reach the words of the line over it.
        val top = onNodeWithTag(row("grace")).fetchSemanticsNode().boundsInRoot.top
        val over = onNodeWithTag("$TABLE.Cell_grace/name", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val end = over.bottom - top
        assertTrue(line.top >= end - 1, "under the line over it: $line, which ends at $end")
    }

    /** Every other row of a striped table lies on a faint share of its text, and a chosen row on the theme's tint. */
    @Test
    fun a_striped_row_and_a_chosen_row_are_laid_on_their_fills() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Colours(striped = true, selected = setOf("alan", "grace")) } }
        val theme = TOLD_APART
        val stripe = theme.textPrimary.copy(alpha = STRIPE).compositeOver(COLOR_PAGE)
        val tint = theme.primary.color.copy(alpha = SELECTED).compositeOver(COLOR_PAGE)
        assertEquals(COLOR_PAGE, drawnAs(row("ada"))[INSIDE, ROW_PX / 2], "the first row")
        // A chosen row is tinted, striped or not: the tint says more.
        assertClose(tint, drawnAs(row("grace"))[INSIDE, ROW_PX / 2], "the second row, chosen")
        assertClose(tint, drawnAs(row("alan"))[INSIDE, ROW_PX / 2], "the third row, chosen")
        assertClose(stripe, drawnAs(row("lin"))[INSIDE, ROW_PX / 2], "the fourth row, striped")
        assertTrue(stripe != COLOR_PAGE && tint != stripe, "the fills are not told apart")
    }

    /** A line stands between the rows and what is over the header, and between them and what is under them. */
    @Test
    fun a_line_stands_between_the_table_and_what_is_over_and_under_it() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Colours(slots = true) } }
        val line = TOLD_APART.divider
        val over = drawnAs("$TABLE.Slot_toolbar")
        assertEquals(line, over[INSIDE, over.height - 1], "under what stands over the header")
        assertEquals(COLOR_PAGE, over[INSIDE, 0], "over it")
        val under = drawnAs("$TABLE.Slot_footer")
        assertEquals(line, under[INSIDE, 0], "over what stands under the rows")
        assertEquals(COLOR_PAGE, under[INSIDE, under.height - 1], "under it")
        assertEquals(TOLD_APART.textPrimary, inkOf("Over"), "a text over the header")
    }

    /** Told nothing of it, a table has no stripes and no edge. */
    @Test
    fun a_table_told_nothing_of_it_has_no_stripes_and_no_edge() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixDataTable(
                    rows = GUESTS,
                    columns = listOf(DataTableColumn.text(key = "name", header = "Name") { it.name }),
                    modifier = Modifier.width(200.dp),
                    rowKey = { it.id },
                    layout = DataTableLayout.Table,
                    style = LOW,
                    tagKey = "colours"
                )
            }
        }
        GUESTS.forEach { guest ->
            assertEquals(COLOR_PAGE, drawnAs(row(guest.id))[INSIDE, ROW_PX / 2], "the row of ${guest.name}")
        }
        val table = drawnAs(TABLE)
        assertEquals(COLOR_PAGE, table[table.width / 2, 0], "an edge over the table")
        assertEquals(HEADER_PX + ROWS * ROW_PX, table.height, "the height without an edge")
    }

    /** A table that is told a height scrolls its rows, and under a finger shows no thumb along its side at rest. */
    @Test
    fun a_table_that_scrolls_its_rows_shows_no_thumb_at_rest() = runComposeUiTest {
        val many = List(MANY) { GUESTS[0].copy(id = "g$it") }
        setContent { ColorPage(colors = TOLD_APART) { Colours(rows = many) } }
        val thumb = TOLD_APART.textPrimary.copy(alpha = AT_REST).compositeOver(COLOR_PAGE)

        fun covered(): List<Int> {
            val table = drawnAs(TABLE)
            return (0 until table.height).filter { y -> table[table.width - THUMB_MIDDLE_PX, y].isCloseTo(thumb) }
        }
        assertEquals(emptyList(), covered(), "a thumb at rest under a finger")
    }

    /** What an open row shows lies on the table's stripe, so that it reads as the row's own, and the row does not. */
    @Test
    fun what_an_open_row_shows_lies_on_the_stripe() = runComposeUiTest {
        var colors by mutableStateOf<DataTableColors?>(null)
        setContent { ColorPage(colors = TOLD_APART) { Colours(colors = colors, expanded = setOf("ada")) } }
        val stripe = TOLD_APART.textPrimary.copy(alpha = STRIPE).compositeOver(COLOR_PAGE)
        val detail = drawnAs(DETAIL)
        assertClose(stripe, detail[INSIDE, detail.height / 2], "what the row opens")
        assertEquals(COLOR_PAGE, drawnAs(row("ada"))[INSIDE, ROW_PX / 2], "the row itself")
        assertEquals(TOLD_APART.textPrimary, inkOf("About Ada"), "a text the row opens")
        colors = OWN
        waitForIdle()
        val own = drawnAs(DETAIL)
        assertEquals(OWN.stripe, own[INSIDE, own.height / 2], "what the row opens, in the table's own stripe")
        assertEquals(OWN.content, inkOf("About Ada"), "a text the row opens, in the table's own colour")
    }

    @Test
    fun each_colour_is_drawn_on_its_own_part() = runComposeUiTest {
        var variant by mutableStateOf(DataTableVariant.Plain)
        setContent {
            ColorPage { Colours(colors = OWN, variant = variant, striped = true, selected = setOf("alan")) }
        }
        DataTableVariant.entries.forEach { next ->
            variant = next
            waitForIdle()
            val table = drawnAs(TABLE)
            val edge = if (next == DataTableVariant.Plain) 0 else HAIRLINE_PX
            assertEquals(OWN.headerContainer, table[edge + INSIDE, edge + HEADER_PX / 2], "the header's band, $next")
            assertEquals(OWN.headerContent, inkOf("Name"), "a header's name, $next")
            assertEquals(OWN.content, inkOf("Ada"), "a value, $next")
            assertEquals(OWN.container, drawnAs(row("ada"))[INSIDE, ROW_PX / 2], "the fill behind a row, $next")
            assertEquals(OWN.stripe, drawnAs(row("lin"))[INSIDE, ROW_PX / 2], "the stripe, $next")
            assertEquals(OWN.selected, drawnAs(row("alan"))[INSIDE, ROW_PX / 2], "a chosen row, $next")
            assertTrue(table.shows(OWN.divider), "the lines, $next")
            val theme = LIGHT_THEME
            assertFalse(table.shows(theme.divider) || table.shows(theme.surface), "the theme's line or fill, $next")
            assertFalse(table.shows(theme.textPrimary) || table.shows(theme.textSecondary), "the theme's text, $next")
        }
    }

    /** On a fill the theme's line would not read: the lines are a share of what is written there. */
    @Test
    fun on_a_fill_the_lines_are_a_share_of_what_is_written_there() = runComposeUiTest {
        val primary = TOLD_APART.primary
        setContent {
            ColorPage(colors = TOLD_APART) { Colours(colors = DataTableColors(container = primary.container)) }
        }
        val table = drawnAs(TABLE)
        val line = primary.onContainer.asALine().compositeOver(primary.container)
        assertClose(line, table[INSIDE, HEADER_PX - 1], "the line under the header, on the role's soft fill")
        assertEquals(primary.container, table[INSIDE, HEADER_PX / 2], "the fill")
        assertFalse(table.shows(TOLD_APART.divider), "the theme's line on a fill")
        assertEquals(primary.onContainer, inkOf("Name"), "a header's name, as the table is written")
    }

    /**
     * A style whose line has no width has none drawn: no line under the header or between the rows, none between
     * the columns and no edge. At the preset's width each of them is there, so a line that is not found at no width
     * is one that was not drawn.
     */
    @Test
    fun lines_and_an_edge_of_no_width_are_not_drawn() = runComposeUiTest {
        var variant by mutableStateOf(DataTableVariant.Plain)
        var style by mutableStateOf<DataTableStyle?>(null)
        setContent { ColorPage(colors = TOLD_APART) { Colours(variant = variant, style = style) } }
        DataTableVariant.entries.forEach { next ->
            variant = next
            style = null
            waitForIdle()
            assertTrue(drawnAs(TABLE).shows(TOLD_APART.divider), "the lines of $next")
            style = DataTableStyle(borderWidth = 0.dp)
            waitForIdle()
            val table = drawnAs(TABLE)
            assertFalse(table.shows(TOLD_APART.divider), "a line of no width, $next")
            assertEquals(HEADER_PX + ROWS * ROW_PX, table.height, "the height without an edge, $next")
        }
    }

    /**
     * A table that has no line between its columns shows one at the edge of what stays in place while something has
     * passed under that edge: at rest there is more to the end only, and at the end more to the start only.
     */
    @Test
    fun a_pinned_column_shows_a_line_at_its_edge_while_something_is_under_it() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Pinned() } }
        val line = TOLD_APART.divider
        val y = HEADER_PX + ROW_PX / 2
        val atStart = PINNED_PX - 1
        val atEnd = PINNED_TABLE_PX - PINNED_PX - 1
        val rest = drawnAs(TABLE)
        assertEquals(COLOR_PAGE, rest[atStart, y], "the edge of the pinned start, at rest")
        assertEquals(line, rest[atEnd, y], "the edge of the pinned end, at rest")
        assertEquals(line, rest[atEnd, HEADER_PX / 2], "the same in the header")
        scrollBy(HALF_WAY_PX)
        val between = drawnAs(TABLE)
        assertEquals(line, between[atStart, y], "the edge of the pinned start, half way")
        assertEquals(line, between[atEnd, y], "the edge of the pinned end, half way")
        scrollBy(FAR_PX)
        val end = drawnAs(TABLE)
        assertEquals(line, end[atStart, y], "the edge of the pinned start, at the end")
        assertEquals(COLOR_PAGE, end[atEnd, y], "the edge of the pinned end, at the end")
    }

    /** Read from the right, the row starts there: so do the lines at the edges of what stays in place. */
    @Test
    fun from_the_right_the_lines_stand_where_the_pinned_columns_end_there() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { Pinned() }
            }
        }
        val line = TOLD_APART.divider
        val y = HEADER_PX + ROW_PX / 2
        scrollBy(HALF_WAY_PX)
        val table = drawnAs(TABLE)
        val lines = (0 until table.width).filter { x -> table[x, y] == line }
        // The pinned start is at the right and the pinned end at the left: each line is on the side of its column.
        val atStart = List(HAIRLINE_PX) { PINNED_TABLE_PX - PINNED_PX + it }
        val atEnd = List(HAIRLINE_PX) { PINNED_PX + it }
        assertEquals(atEnd + atStart, lines, "the columns of pixels the two lines cover")
    }

    /** A grid's lines move with the columns that scroll, and are cut where a pinned column begins. */
    @Test
    fun a_grid_s_lines_move_with_the_columns_that_scroll() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Pinned(DataTableVariant.Grid) } }
        val line = TOLD_APART.divider
        val y = HAIRLINE_PX + HEADER_PX + ROW_PX / 2

        fun lines(): List<Int> {
            val table = drawnAs(TABLE)
            return (0 until table.width).filter { x -> table[x, y] == line }
        }

        // A line ends where its column does, counted inside the edge, and is as wide as the edge.
        fun at(end: Int): List<Int> = List(HAIRLINE_PX) { end + it }
        // Inside an edge of a dp, 198dp are left: 40dp pinned at each side, and 118dp between for columns of 80dp.
        // At rest the first column's line is in that window; scrolled by 75dp, the first two columns' are.
        val edges = List(HAIRLINE_PX) { it } + List(HAIRLINE_PX) { PINNED_TABLE_PX - HAIRLINE_PX + it }
        val inner = PINNED_TABLE_PX - 2 * HAIRLINE_PX
        val pinned = at(PINNED_PX) + at(inner - PINNED_PX)
        assertEquals((edges + pinned + at(PINNED_PX + COLUMN_PX)).sorted(), lines(), "at rest")
        scrollBy(GRID_STEP_PX)
        val gone = GRID_STEP_PX.toInt()
        val moved = at(PINNED_PX + COLUMN_PX - gone) + at(PINNED_PX + 2 * COLUMN_PX - gone)
        assertEquals((edges + pinned + moved).sorted(), lines(), "scrolled by $gone pixels")
    }

    /** A table that scrolls sideways has no strip under its rows, and under a finger shows no thumb at rest. */
    @Test
    fun a_table_that_scrolls_sideways_has_no_strip_under_its_rows() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Pinned() } }
        val thumb = TOLD_APART.textPrimary.copy(alpha = AT_REST).compositeOver(COLOR_PAGE)
        val touched = drawnAs(TABLE)
        assertEquals(HEADER_PX + ROWS * ROW_PX, touched.height, "no strip under a finger")
        assertFalse(touched.shows(thumb), "a thumb at rest under a finger")
    }

    /**
     * The arrow of the order: none on a column the rows are not in the order of, one that points up where the
     * smallest comes first, with its head over its shaft, and one that points down where the largest does. It is
     * taller than it is wide, as an arrow that stands is, and points the same way where the row is read from the
     * right: up is up in every language.
     */
    @Test
    fun the_arrow_points_up_for_the_smallest_first_and_down_for_the_largest() = runComposeUiTest {
        var sort by mutableStateOf(emptyList<DataTableSort>())
        var direction by mutableStateOf(LayoutDirection.Ltr)
        setContent {
            ColorPage(colors = TOLD_APART) {
                CompositionLocalProvider(LocalLayoutDirection provides direction) { Sorted(sort) }
            }
        }
        val ink = TOLD_APART.textSecondary
        assertFalse(drawnAs(NAMELESS).shows(ink), "an arrow on a column that is not sorted")

        // How wide the arrow is drawn near its top and near its foot: its head has two arms, its shaft is one line.
        fun spread(): Pair<Int, Int> {
            val header = drawnAs(NAMELESS)
            val arrow = checkNotNull(header.boundsOf(ink)) { "no arrow is drawn" }
            assertTrue(arrow.height > arrow.width, "an arrow that stands: it is ${arrow.width} by ${arrow.height}")

            fun wide(y: Int): Int = header.columnsOf(ink, y)?.let { it.last - it.first } ?: 0
            return wide(arrow.top + INTO_THE_ARROW) to wide(arrow.bottom - 1 - INTO_THE_ARROW)
        }
        listOf(LayoutDirection.Ltr, LayoutDirection.Rtl).forEach { read ->
            direction = read
            sort = listOf(DataTableSort("a"))
            waitForIdle()
            val up = spread()
            assertTrue(up.first > up.second, "smallest first, $read: top ${up.first} wide, foot ${up.second}")
            sort = listOf(DataTableSort("a", descending = true))
            waitForIdle()
            val down = spread()
            assertTrue(down.first < down.second, "largest first, $read: top ${down.first} wide, foot ${down.second}")
        }
    }

    /**
     * The arrow stands after the name, and before it in a column that ends at its end, so that the name stays over
     * the values.
     */
    @Test
    fun the_arrow_stands_after_the_name_and_before_it_in_a_column_that_ends_at_its_end() = runComposeUiTest {
        var alignment by mutableStateOf(Alignment.Start)
        setContent {
            ColorPage(colors = TOLD_APART) { Sorted(listOf(DataTableSort("a")), name = "Name", alignment = alignment) }
        }
        val ink = TOLD_APART.textSecondary

        fun sides(): Pair<Boolean, Boolean> {
            val header = drawnAs(NAMELESS)
            val cell = onNodeWithTag(NAMELESS).fetchSemanticsNode().boundsInRoot
            val name = onNodeWithText("Name", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
            val before = IntRect(0, 0, (name.left - cell.left).toInt(), header.height)
            val after = IntRect((name.right - cell.left).toInt() + 1, 0, header.width, header.height)
            return (header.boundsOf(ink, within = before) != null) to (header.boundsOf(ink, within = after) != null)
        }
        assertEquals(false to true, sides(), "an arrow before the name, and one after it")
        alignment = Alignment.End
        waitForIdle()
        assertEquals(true to false, sides(), "at the column's end: an arrow before the name, and one after it")
    }

    /** Where the style says so the arrow stands after the name in a column that ends at its end too, at its end. */
    @Test
    fun a_style_puts_the_arrow_after_the_name_in_every_column() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                Sorted(
                    listOf(DataTableSort("a")),
                    name = "Name",
                    alignment = Alignment.End,
                    style = DataTableStyle(sortArrowPlace = DataTableSortArrowPlace.AfterName)
                )
            }
        }
        val ink = TOLD_APART.textSecondary
        val header = drawnAs(NAMELESS)
        val cell = onNodeWithTag(NAMELESS).fetchSemanticsNode().boundsInRoot
        val name = onNodeWithText("Name", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val before = IntRect(0, 0, (name.left - cell.left).toInt(), header.height)
        val after = IntRect((name.right - cell.left).toInt() + 1, 0, header.width, header.height)
        assertNull(header.boundsOf(ink, within = before), "an arrow before the name")
        assertNotNull(header.boundsOf(ink, within = after), "an arrow after the name")
    }

    /**
     * Where the style marks every column that sorts, one the rows are not in the order of shows a mark of both ways
     * at full strength: a chevron up over a chevron down, taller than it is wide, with nothing between the two where
     * an arrow has its shaft. Without it, or with the mark left to a pointer, there is none.
     */
    @Test
    fun a_style_marks_every_column_that_sorts_with_both_ways() = runComposeUiTest {
        var mark by mutableStateOf<DataTableSortMark?>(null)
        setContent {
            ColorPage(colors = TOLD_APART) { Sorted(emptyList(), style = DataTableStyle(sortMark = mark)) }
        }
        val ink = TOLD_APART.textSecondary
        assertFalse(drawnAs(NAMELESS).shows(ink), "a mark without the style")
        mark = DataTableSortMark.OnHover
        waitForIdle()
        assertFalse(drawnAs(NAMELESS).shows(ink), "a mark that waits for a pointer")
        mark = DataTableSortMark.Always
        waitForIdle()
        val header = drawnAs(NAMELESS)
        val drawn = assertNotNull(header.boundsOf(ink), "the mark of both ways")
        assertTrue(drawn.height > drawn.width, "one chevron over the other: ${drawn.width} by ${drawn.height}")
        assertNull(header.columnsOf(ink, drawn.top + drawn.height / 2), "a line between the two chevrons")
    }

    /**
     * The name of the column the rows are in the order of is written in the sorting header's colour where it is
     * given, and in the header's once the order is another's. A column with a tone keeps the colour its fill pairs.
     */
    @Test
    fun the_sorting_header_is_written_in_its_own_colour() = runComposeUiTest {
        var sort by mutableStateOf(listOf(DataTableSort("a")))
        var tone by mutableStateOf<DataTableTone?>(null)
        setContent {
            ColorPage(colors = TOLD_APART) {
                Sorted(sort, name = "Name", colors = DataTableColors(sortedHeaderContent = OWN_PURPLE), tone = tone)
            }
        }
        assertEquals(OWN_PURPLE, inkOf("Name"), "the sorting header")
        sort = emptyList()
        waitForIdle()
        assertEquals(TOLD_APART.textSecondary, inkOf("Name"), "a header the rows are not in the order of")
        sort = listOf(DataTableSort("a"))
        tone = DataTableTone.Warning
        waitForIdle()
        assertEquals(TOLD_APART.warning.onContainer, inkOf("Name"), "the sorting header of a column with a tone")
    }

    /**
     * Over the list the arrow is drawn after the name of the column the records are ordered by, where the column
     * ends at its end too. A name out of the order has none, under a pointer either: the strip keeps no place for
     * one, and what a press would do cannot be shown without moving the names. The pointer marks the name all the
     * same.
     */
    @Test
    fun over_the_list_the_arrow_is_drawn_after_the_name_and_none_is_hinted_under_a_pointer() = runComposeUiTest {
        var sort by mutableStateOf(listOf(DataTableSort("a")))
        setContent {
            ColorPage(colors = TOLD_APART) {
                Sorted(sort, name = "Name", alignment = Alignment.End, layout = DataTableLayout.List)
            }
        }
        val ink = TOLD_APART.textSecondary

        // Whether something is drawn in [color] before the name, and after it.
        fun sides(color: Color): Pair<Boolean, Boolean> {
            val header = drawnAs(NAMELESS)
            val cell = onNodeWithTag(NAMELESS).fetchSemanticsNode().boundsInRoot
            val name = onNodeWithText("Name", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
            val before = IntRect(0, 0, (name.left - cell.left).toInt(), header.height)
            val after = IntRect((name.right - cell.left).toInt() + 1, 0, header.width, header.height)
            return (header.boundsOf(color, within = before) != null) to
                (header.boundsOf(color, within = after) != null)
        }
        assertEquals(false to true, sides(ink), "an arrow before the name, and one after it")
        sort = emptyList()
        waitForIdle()
        assertEquals(false to false, sides(ink), "the arrow of a name that is out of the order")
        onNodeWithTag(NAMELESS).performMouseInput { moveTo(center) }
        waitForIdle()
        val marked = ink.copy(alpha = UNDER_A_POINTER).compositeOver(COLOR_PAGE)
        assertClose(marked, drawnAs(NAMELESS)[INSIDE, INSIDE], "the name under the pointer")
        assertEquals(false to false, sides(ink.copy(alpha = HINT).compositeOver(marked)), "a faint arrow")
    }

    /**
     * While names have passed under the box that chooses every record a line stands at the box's end, as a table
     * has one at the edge of what stays in place. With the names at rest there is none.
     */
    @Test
    fun a_line_stands_at_the_box_s_end_while_names_have_passed_under_it() = runComposeUiTest {
        var sort by mutableStateOf(emptyList<DataTableSort>())
        setContent { ColorPage(colors = TOLD_APART) { Strip(sort) } }
        val line = TOLD_APART.divider
        val rest = drawnAs(TABLE)
        repeat(HAIRLINE_PX) { assertEquals(COLOR_PAGE, rest[STRIP_BOX_PX - 1 - it, INSIDE], "a line at rest") }
        // What stands in the strip is drawn under where the line goes: its names, beside the box.
        val names = IntRect(STRIP_BOX_PX, 0, rest.width, STRIP_BOX_PX)
        assertTrue(rest.boundsOf(TOLD_APART.textSecondary, within = names) != null, "the names are not drawn")
        // A pixel is enough: the line is there as soon as anything has passed under the box.
        onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.HorizontalScrollAxisRange))
            .performSemanticsAction(SemanticsActions.ScrollBy) { assertTrue(it(1f, 0f)) }
        waitForIdle()
        val moved = drawnAs(TABLE)
        repeat(HAIRLINE_PX) { assertEquals(line, moved[STRIP_BOX_PX - 1 - it, INSIDE], "the line, a pixel on") }
        sort = listOf(DataTableSort("fourth"))
        waitForIdle()
        val passed = drawnAs(TABLE)
        repeat(HAIRLINE_PX) { assertEquals(line, passed[STRIP_BOX_PX - 1 - it, INSIDE], "the line at the box's end") }
        assertEquals(COLOR_PAGE, passed[STRIP_BOX_PX - 1 - HAIRLINE_PX, INSIDE], "the box's room before the line")
        // After it the names' window starts, with the shade of an end the names have gone past and no line.
        assertTrue(passed[STRIP_BOX_PX, INSIDE] != line, "the line goes on into the names' window")
    }

    /**
     * Names that go on past an end of the strip fade out towards it, under a shade of the header's ink at the edge
     * itself, and are whole at an end they stop at. At rest the last names fade at the strip's end; scrolled to
     * their end, the first fade beside the box.
     */
    @Test
    fun the_names_fade_towards_an_end_of_the_strip_they_go_on_past() = runComposeUiTest {
        var sort by mutableStateOf(emptyList<DataTableSort>())
        setContent { ColorPage(colors = TOLD_APART) { Strip(sort, tone = DataTableTone.Info) } }
        val band = TOLD_APART.info.container
        val half = band.copy(alpha = HALF).compositeOver(COLOR_PAGE)
        val shade = TOLD_APART.textSecondary.copy(alpha = SHADE).compositeOver(COLOR_PAGE)
        val rest = drawnAs(TABLE)
        assertEquals(band, rest[STRIP_BOX_PX + 1, INSIDE], "the first name's band, whole where the names start")
        assertEquals(band, rest[rest.width - FADE_PX - 2, INSIDE], "the band before it fades")
        assertClose(half, rest[rest.width - FADE_PX / 2, INSIDE], "half way through the fade")
        assertClose(shade, rest[rest.width - 1, INSIDE], "the strip's end: the band gone, and the shade")
        sort = listOf(DataTableSort("fourth"))
        waitForIdle()
        val ended = drawnAs(TABLE)
        assertEquals(band, ended[ended.width - 1, INSIDE], "whole at the end the names stop at")
        assertClose(shade, ended[STRIP_BOX_PX, INSIDE], "beside the box: the band gone, and the shade")
        assertClose(half, ended[STRIP_BOX_PX + FADE_PX / 2, INSIDE], "half way through the fade at the start")
        assertEquals(band, ended[STRIP_BOX_PX + FADE_PX + 2, INSIDE], "whole past the fade")
    }

    /**
     * The shade is there whatever is under it: the strip's edge can fall in the room between two names, where
     * nothing is drawn to fade. It stands at the end the names go on past and not at the one they stop at.
     */
    @Test
    fun a_shade_marks_the_end_the_names_go_on_past_where_nothing_is_under_it() = runComposeUiTest {
        var sort by mutableStateOf(emptyList<DataTableSort>())
        setContent { ColorPage(colors = TOLD_APART) { Strip(sort) } }
        val shade = TOLD_APART.textSecondary.copy(alpha = SHADE).compositeOver(COLOR_PAGE)
        val rest = drawnAs(TABLE)
        assertClose(shade, rest[rest.width - 1, INSIDE], "the end the names go on past")
        assertEquals(COLOR_PAGE, rest[rest.width - FADE_PX / 2 - 2, INSIDE], "the shade, over within half the fade")
        assertEquals(COLOR_PAGE, rest[STRIP_BOX_PX, INSIDE], "the start, where the names stop")
        // A pixel is enough: the names have gone past their start as soon as they have moved.
        onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.HorizontalScrollAxisRange))
            .performSemanticsAction(SemanticsActions.ScrollBy) { assertTrue(it(1f, 0f)) }
        waitForIdle()
        assertClose(shade, drawnAs(TABLE)[STRIP_BOX_PX, INSIDE], "the start, a pixel on")
        sort = listOf(DataTableSort("fourth"))
        waitForIdle()
        val ended = drawnAs(TABLE)
        assertEquals(COLOR_PAGE, ended[ended.width - 1, INSIDE], "the end, where the names now stop")
        assertClose(shade, ended[STRIP_BOX_PX, INSIDE], "the start, which the names have gone past")
    }

    /** Read from the right the names start at the right, and at rest it is at the left that they go on and fade. */
    @Test
    fun from_the_right_the_names_fade_at_the_left() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Strip(emptyList(), tone = DataTableTone.Info)
                }
            }
        }
        val band = TOLD_APART.info.container
        val shade = TOLD_APART.textSecondary.copy(alpha = SHADE).compositeOver(COLOR_PAGE)
        val rest = drawnAs(TABLE)
        assertClose(shade, rest[0, INSIDE], "the strip's left end: the band gone, and the shade")
        assertEquals(band, rest[FADE_PX + 2, INSIDE], "whole past the fade")
        assertEquals(band, rest[rest.width - STRIP_BOX_PX - 2, INSIDE], "whole beside the box, where the names start")
    }

    /**
     * Under a pointer a header that sorts is marked, as a row is, and shows faintly which way a press would order
     * the rows; a header that does not sort is no thing to press, and is not marked.
     */
    @Test
    fun a_pointer_marks_the_header_that_sorts_and_the_row_under_it() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Sorted(emptyList(), rows = GUESTS.take(2)) } }
        val ink = TOLD_APART.textSecondary
        val marked = ink.copy(alpha = UNDER_A_POINTER).compositeOver(COLOR_PAGE)
        assertEquals(COLOR_PAGE, drawnAs(NAMELESS)[INSIDE, INSIDE], "a header no pointer is over")
        onNodeWithTag(NAMELESS).performMouseInput { moveTo(center) }
        waitForIdle()
        val header = drawnAs(NAMELESS)
        assertClose(marked, header[INSIDE, INSIDE], "the header under the pointer")
        val hint = ink.copy(alpha = HINT).compositeOver(marked)
        assertTrue(header.countOf(hint) > A_FEW_PIXELS, "no faint arrow under the pointer")
        // A row is marked in its own text's colour, and the header lets go as the pointer leaves it.
        onNodeWithTag(row("ada")).performMouseInput { moveTo(center) }
        waitForIdle()
        val rowMark = TOLD_APART.textPrimary.copy(alpha = UNDER_A_POINTER).compositeOver(COLOR_PAGE)
        assertClose(rowMark, drawnAs(row("ada"))[INSIDE, ROW_PX / 2], "the row under the pointer")
        assertEquals(COLOR_PAGE, drawnAs(row("grace"))[INSIDE, ROW_PX / 2], "the row beside it")
        assertEquals(COLOR_PAGE, drawnAs(NAMELESS)[INSIDE, INSIDE], "the header the pointer has left")
    }

    /**
     * The focus ring is inside a header that sorts and inside a row that can be pressed: the theme's on the theme's
     * ground, and what is written there on a fill.
     */
    @Test
    fun the_focus_ring_is_inside_the_header_and_the_row_in_what_reads_where_they_stand() = runComposeUiTest {
        var colors by mutableStateOf<DataTableColors?>(null)
        val two = GUESTS.take(2)
        setKeyboardContent {
            ColorPage(colors = TOLD_APART) { Sorted(emptyList(), rows = two, colors = colors, pressed = true) }
        }
        val theme = TOLD_APART
        val among = listOf(theme.focusRing, OWN.content, OWN.headerContent)
        assertEquals(setOf(theme.focusRing), ringOf(stand = NAMELESS, focus = NAMELESS, among = among), "the header")
        assertEquals(setOf(theme.focusRing), ringOf(stand = row("ada"), focus = row("ada"), among = among), "a row")
        colors = OWN
        waitForIdle()
        assertEquals(setOf(OWN.content), ringOf(stand = row("grace"), focus = row("grace"), among = among), "a row")
        assertEquals(setOf(OWN.headerContent), ringOf(stand = NAMELESS, focus = NAMELESS, among = among), "the header")
    }

    /**
     * A row with a tone lies on the soft fill of the tone's role, over the stripe a striped table would give it, and
     * is written in the colour the theme pairs with that fill. A chosen row has the table's tint over its tone.
     */
    @Test
    fun a_row_with_a_tone_lies_on_its_role_s_soft_fill_and_is_written_in_its_pair() = runComposeUiTest {
        val tones = mapOf(
            "grace" to DataTableTone.Danger,
            "alan" to DataTableTone.Success,
            "lin" to DataTableTone.Warning
        )
        setContent {
            ColorPage(colors = TOLD_APART) {
                Colours(striped = true, selected = setOf("lin"), rowTone = { tones[it.id] })
            }
        }
        val theme = TOLD_APART
        assertEquals(COLOR_PAGE, drawnAs(row("ada"))[INSIDE, ROW_PX / 2], "a row without a tone")
        assertEquals(theme.textPrimary, inkOf("Ada"), "a row without a tone")
        // The second row would be striped: its tone lies over the stripe and shows none of it.
        assertEquals(theme.danger.container, drawnAs(row("grace"))[INSIDE, ROW_PX / 2], "over the stripe")
        assertEquals(theme.danger.onContainer, inkOf("Grace"))
        assertEquals(theme.danger.onContainer, inkOf("Boston"), "every cell of the row")
        assertEquals(theme.success.container, drawnAs(row("alan"))[INSIDE, ROW_PX / 2])
        assertEquals(theme.success.onContainer, inkOf("Alan"))
        val tinted = theme.primary.color.copy(alpha = SELECTED).compositeOver(theme.warning.container)
        assertClose(tinted, drawnAs(row("lin"))[INSIDE, ROW_PX / 2], "a chosen row: the tint over the tone")
        assertEquals(theme.warning.onContainer, inkOf("Lin"))
    }

    /**
     * A row with a fill of the caller's own lies on it in place of the stripe, and is written as the table is; a
     * chosen one has the table's tint over it, and a row with a tone lies on the tone's fill all the same.
     */
    @Test
    fun a_row_lies_on_a_fill_of_the_caller_s_own() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                Colours(
                    striped = true,
                    selected = setOf("alan"),
                    rowTone = { if (it.id == "lin") DataTableTone.Danger else null },
                    rowFill = { OWN_AMBER }
                )
            }
        }
        val theme = TOLD_APART
        assertEquals(OWN_AMBER, drawnAs(row("ada"))[INSIDE, ROW_PX / 2], "a row on its own fill")
        assertEquals(theme.textPrimary, inkOf("Ada"), "a row on its own fill is written as the table is")
        assertEquals(OWN_AMBER, drawnAs(row("grace"))[INSIDE, ROW_PX / 2], "over the stripe")
        val tinted = theme.primary.color.copy(alpha = SELECTED).compositeOver(OWN_AMBER)
        assertClose(tinted, drawnAs(row("alan"))[INSIDE, ROW_PX / 2], "a chosen row: the tint over its fill")
        assertEquals(theme.danger.container, drawnAs(row("lin"))[INSIDE, ROW_PX / 2], "a row with a tone")
    }

    /**
     * Where the style points the chevron along the row, a closed row's points to its end, taller than it is wide with
     * its tip at the end, the left one where the row is read from the right; an open row's points down. The theme's
     * points down, wider than it is tall.
     */
    @Test
    fun a_style_points_the_chevron_along_the_row_and_down_once_it_is_open() = runComposeUiTest {
        var chevron by mutableStateOf<DataTableChevron?>(null)
        var open by mutableStateOf(emptySet<String>())
        var direction by mutableStateOf(LayoutDirection.Ltr)
        setContent {
            ColorPage(colors = TOLD_APART) {
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    Sorted(
                        emptyList(),
                        rows = GUESTS.take(1),
                        opens = true,
                        expanded = open,
                        style = DataTableStyle(expanderChevron = chevron)
                    )
                }
            }
        }
        val ink = TOLD_APART.textSecondary
        val toggle = "$TABLE.Toggle_ada"

        // The chevron's box, and whether its middle line touches the box's left and its right: where its tip is.
        fun drawn(): Pair<IntRect, Pair<Boolean, Boolean>> {
            val image = drawnAs(toggle)
            val box = assertNotNull(image.boundsOf(ink), "no chevron is drawn")
            val middle = assertNotNull(image.columnsOf(ink, box.top + box.height / 2), "the chevron's middle line")
            return box to ((middle.first <= box.left + TIP_PX) to (middle.last >= box.right - 1 - TIP_PX))
        }
        val down = drawn().first
        assertTrue(down.width > down.height, "the theme's chevron points down: ${down.width} by ${down.height}")
        chevron = DataTableChevron.Along
        waitForIdle()
        val (along, tip) = drawn()
        assertTrue(along.height > along.width, "a chevron along the row: ${along.width} by ${along.height}")
        assertEquals(false to true, tip, "its tip, at the left and at the right")
        direction = LayoutDirection.Rtl
        waitForIdle()
        assertEquals(true to false, drawn().second, "read from the right, its tip at the left and at the right")
        open = setOf("ada")
        waitForIdle()
        val opened = drawn().first
        assertTrue(opened.width > opened.height, "an open row's points down: ${opened.width} by ${opened.height}")
    }

    /** Each tone is one of the theme's roles: its soft fill behind the row, and its pair on it. */
    @Test
    fun each_tone_is_drawn_in_its_own_role() = runComposeUiTest {
        var tone by mutableStateOf<DataTableTone?>(null)
        setContent { ColorPage(colors = TOLD_APART) { Colours(rowTone = { tone }) } }
        val theme = TOLD_APART
        val roles = mapOf(
            DataTableTone.Info to theme.info,
            DataTableTone.Success to theme.success,
            DataTableTone.Warning to theme.warning,
            DataTableTone.Danger to theme.danger,
            DataTableTone.Neutral to theme.neutral
        )
        assertEquals(DataTableTone.entries.toSet(), roles.keys)
        assertEquals(roles.size, roles.values.map { it.container }.toSet().size, "two roles share a fill")
        assertEquals(COLOR_PAGE, drawnAs(row("ada"))[INSIDE, ROW_PX / 2], "no tone")
        roles.forEach { (given, role) ->
            tone = given
            waitForIdle()
            assertEquals(role.container, drawnAs(row("ada"))[INSIDE, ROW_PX / 2], "the fill of $given")
            assertEquals(role.onContainer, inkOf("Ada"), "what is written on $given")
        }
    }

    /**
     * A row with a tone is marked, pressed and ringed in what is written on its tone, and its chevron is drawn in
     * that colour too: the theme's own marks would not read there.
     */
    @Test
    fun a_row_s_own_marks_are_drawn_in_what_is_written_on_its_tone() = runComposeUiTest {
        setKeyboardContent {
            ColorPage(colors = TOLD_APART) {
                Sorted(emptyList(), rows = GUESTS.take(2), pressed = true, rowTone = DataTableTone.Danger, opens = true)
            }
        }
        val role = TOLD_APART.danger
        val among = listOf(TOLD_APART.focusRing, role.onContainer, TOLD_APART.textPrimary)
        assertEquals(setOf(role.onContainer), ringOf(stand = row("ada"), focus = row("ada"), among = among), "the ring")
        onNodeWithTag(row("grace")).performMouseInput { moveTo(center) }
        waitForIdle()
        val marked = role.onContainer.copy(alpha = UNDER_A_POINTER).compositeOver(role.container)
        assertClose(marked, drawnAs(row("grace"))[INSIDE, ROW_PX / 2], "the row under the pointer")
        val chevron = drawnAs("$TABLE.Toggle_grace")
        assertTrue(chevron.countOf(role.onContainer) > A_FEW_PIXELS, "the chevron, in what is written on the tone")
        assertEquals(0, chevron.countOf(TOLD_APART.textSecondary), "the chevron, in the table's quiet colour")
    }

    /**
     * The header of a column with a tone lies on the soft fill of the tone's role, as wide and as tall as the
     * header's cell, and its name, its arrow and its focus ring are in the colour the theme pairs with that fill.
     */
    @Test
    fun a_column_s_tone_paints_its_header_and_what_stands_in_it() = runComposeUiTest {
        var tone by mutableStateOf<DataTableTone?>(null)
        setKeyboardContent {
            ColorPage(colors = TOLD_APART) {
                Sorted(listOf(DataTableSort("a")), name = "Name", rows = GUESTS.take(1), tone = tone)
            }
        }
        val theme = TOLD_APART
        assertEquals(COLOR_PAGE, drawnAs(NAMELESS)[INSIDE, INSIDE], "a header without a tone")
        assertEquals(theme.textSecondary, inkOf("Name"))
        tone = DataTableTone.Info
        waitForIdle()
        val header = drawnAs(NAMELESS)
        val role = theme.info
        listOf(INSIDE to INSIDE, header.width - INSIDE to INSIDE, INSIDE to HEADER_PX - HAIRLINE_PX - INSIDE).forEach {
            assertEquals(role.container, header[it.first, it.second], "the header's cell at $it")
        }
        assertEquals(role.onContainer, inkOf("Name"), "the name")
        assertTrue(header.countOf(role.onContainer) > A_FEW_PIXELS, "the name and the arrow")
        assertEquals(0, header.countOf(theme.textSecondary), "anything in the header's usual colour")
        val written = drawnAs(NAMELESS).countOf(role.onContainer)
        onNodeWithTag(NAMELESS).requestFocus()
        waitForIdle()
        assertTrue(drawnAs(NAMELESS).countOf(role.onContainer) > written + A_FEW_PIXELS, "the ring, in the tone's pair")
        assertEquals(0, drawnAs(NAMELESS).countOf(theme.focusRing), "the theme's ring on a tone")
        // The rows under it are not the tone's: it marks the header alone.
        assertEquals(COLOR_PAGE, drawnAs(row("ada"))[INSIDE, ROW_PX / 2], "a row under the header")
    }

    /**
     * What a closed row shows is drawn at half its strength, whatever it is, and the row's own fill is not: a
     * closed row of a striped table lies on as much of a stripe as any other.
     */
    @Test
    fun what_a_closed_row_shows_is_drawn_fainter_and_its_fill_is_not() = runComposeUiTest {
        var closed by mutableStateOf(false)
        setContent {
            ColorPage(colors = TOLD_APART) { Colours(striped = true, rowEnabled = { !closed || it.id != "grace" }) }
        }
        val ink = TOLD_APART.textPrimary
        val stripe = ink.copy(alpha = STRIPE).compositeOver(COLOR_PAGE)
        val faint = ink.copy(alpha = CLOSED).compositeOver(stripe)
        val open = drawnAs(row("grace"))
        assertTrue(open.countOf(ink) > A_FEW_PIXELS, "an open row is written at full strength")
        closed = true
        waitForIdle()
        val row = drawnAs(row("grace"))
        assertEquals(0, row.countOf(ink), "a closed row shows something at full strength")
        assertTrue(row.countOf(faint) > A_FEW_PIXELS, "what it shows, at half its strength")
        assertClose(stripe, row[INSIDE, ROW_PX / 2], "the row's own stripe")
        assertTrue(drawnAs(row("ada")).countOf(ink) > A_FEW_PIXELS, "the row beside it is as it was")
    }

    /** What a quiet row shows is drawn as faint as a closed row's, at half its strength, and its fill is not. */
    @Test
    fun what_a_quiet_row_shows_is_drawn_as_faint_as_a_closed_row_s() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Colours(rowQuiet = { it.id == "grace" }) } }
        val ink = TOLD_APART.textPrimary
        val faint = ink.copy(alpha = CLOSED).compositeOver(COLOR_PAGE)
        val row = drawnAs(row("grace"))
        assertEquals(0, row.countOf(ink), "a quiet row shows something at full strength")
        assertTrue(row.countOf(faint) > A_FEW_PIXELS, "what it shows, at half its strength")
        assertTrue(drawnAs(row("ada")).countOf(ink) > A_FEW_PIXELS, "the row beside it is as it was")
    }

    /** A closed row is not marked under a pointer: it is nothing to press and nothing to choose. */
    @Test
    fun a_closed_row_is_not_marked_under_a_pointer() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Colours(rowEnabled = { it.id != "grace" }) } }
        onNodeWithTag(row("grace")).performMouseInput { moveTo(center) }
        waitForIdle()
        assertEquals(COLOR_PAGE, drawnAs(row("grace"))[INSIDE, ROW_PX / 2], "a closed row under the pointer")
        onNodeWithTag(row("ada")).performMouseInput { moveTo(center) }
        waitForIdle()
        val marked = TOLD_APART.textPrimary.copy(alpha = UNDER_A_POINTER).compositeOver(COLOR_PAGE)
        assertClose(marked, drawnAs(row("ada"))[INSIDE, ROW_PX / 2], "an open row under the pointer")
    }

    /**
     * With the focus, the mark at a header's end is as tall as the header and in the focus ring's colour: there the
     * arrow keys change the column's width. There is no mark until the focus comes.
     */
    @Test
    fun the_end_of_a_header_shows_the_focus_as_a_line_as_tall_as_the_header() = runComposeUiTest {
        setKeyboardContent { ColorPage(colors = TOLD_APART) { Sorted(emptyList(), resizable = true) } }
        val ring = TOLD_APART.focusRing

        fun marks(color: Color): Int {
            val header = drawnAs(NAMELESS)
            val x = header.width - GRIP_MIDDLE_PX
            return (0 until header.height).count { y -> header[x, y] == color }
        }
        assertEquals(0, marks(ring), "a ring where nothing has the focus")
        onNodeWithTag("$TABLE.Resize_a").requestFocus()
        waitForIdle()
        assertEquals(HEADER_PX - HAIRLINE_PX, marks(ring), "the mark with the focus, down to the line under the header")
        assertEquals(HAIRLINE_PX, marks(TOLD_APART.divider), "the line under the header, and no mark in its colour")
    }

    /**
     * The strip over the list lies on the header's band, as wide as the list, with a line at its foot and none at
     * its top; and a line stands over every record but the first, and under none.
     */
    @Test
    fun the_list_s_strip_lies_on_the_header_s_band_and_a_line_parts_two_records() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) { Colours(colors = OWN, layout = DataTableLayout.List, sorts = true) }
        }
        val list = drawnAs(TABLE)
        assertEquals(OWN.headerContainer, list[INSIDE, INSIDE], "the strip, at its start")
        assertEquals(OWN.headerContainer, list[list.width - INSIDE, INSIDE], "the strip, at the list's end")
        assertEquals(OWN.headerContainer, list[INSIDE, 0], "no line at the strip's top")
        repeat(HAIRLINE_PX) { assertEquals(OWN.divider, list[INSIDE, HEADER_PX - 1 - it], "the line at its foot") }
        val first = drawnAs(row("ada"))
        val second = drawnAs(row("grace"))
        assertEquals(OWN.container, first[INSIDE, 0], "no line over the first record")
        repeat(HAIRLINE_PX) { assertEquals(OWN.divider, second[INSIDE, it], "the line over the second") }
        assertEquals(OWN.container, second[INSIDE, second.height - 1], "no line under it")
        val last = drawnAs(row("lin"))
        repeat(HAIRLINE_PX) { assertEquals(OWN.divider, last[INSIDE, it], "the line over the last") }
    }

    /**
     * Rows on their way are parted as rows are: a line over each but the first. Their blocks stand half way down,
     * at their column's side, and are not all as wide, so that they do not end in one line as no values would.
     */
    @Test
    fun rows_on_their_way_are_parted_by_lines_and_their_blocks_differ_in_width() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Colours(loading = true) } }
        val rows = drawnAs("$TABLE.State_loading")
        val line = TOLD_APART.divider
        assertEquals(LOADING_ROWS * ROW_PX, rows.height, "five rows of blocks")
        assertEquals(COLOR_PAGE, rows[INSIDE, 0], "no line over the first row")
        for (row in 1 until LOADING_ROWS) {
            repeat(HAIRLINE_PX) { assertEquals(line, rows[INSIDE, row * ROW_PX + it], "the line over row $row") }
            assertEquals(COLOR_PAGE, rows[INSIDE, row * ROW_PX - 1], "no line under row ${row - 1}")
        }
        assertEquals(COLOR_PAGE, rows[INSIDE, rows.height - 1], "no line under the last row")

        // The block of a row in a column: the pixels along the row's middle that are not the page.
        fun block(
            row: Int,
            column: Int
        ): IntRange {
            val y = row * ROW_PX + ROW_PX / 2
            val across = column * COLUMN_OF_TWO_PX until (column + 1) * COLUMN_OF_TWO_PX
            val drawn = across.filter { rows[it, y] != COLOR_PAGE }
            return drawn.first()..drawn.last()
        }
        // A column of 400 pixels has 272 inside its room of 16dp at each side: a block takes 45 of a hundred of that,
        // and 15 more for each step of its row and its column, four steps round.
        val inner = COLUMN_OF_TWO_PX - 2 * CELL_ROOM_PX
        listOf(
            Triple(0, 0, 0.45f),
            Triple(0, 1, 0.6f),
            Triple(1, 0, 0.6f),
            Triple(1, 1, 0.75f),
            Triple(3, 0, 0.9f),
            Triple(3, 1, 0.45f)
        ).forEach { (row, column, share) ->
            val drawn = block(row, column)
            val wide = drawn.last - drawn.first + 1
            assertTrue(abs(wide - inner * share) <= SOFT_END_PX, "row $row, column $column: $wide pixels wide")
            assertEquals(column * COLUMN_OF_TWO_PX + CELL_ROOM_PX, drawn.first, "at its column's start")
        }
        val across = block(0, 0)
        val x = (across.first + across.last) / 2
        val down = (0 until ROW_PX).filter { rows[x, it] != COLOR_PAGE }
        assertTrue(abs((down.first() + down.last()) / 2 - ROW_PX / 2) <= SOFT_END_PX, "half way down: $down")
    }

    /**
     * The button that opens a row is round: with the focus its ring is inside it, and under a pointer it is marked
     * out to its round edge and no further. Its chevron stands in its middle.
     */
    @Test
    fun the_chevron_s_button_is_round_ringed_inside_and_marked_under_a_pointer() = runComposeUiTest {
        setKeyboardContent {
            ColorPage(colors = TOLD_APART) {
                Sorted(emptyList(), rows = GUESTS.take(1), opens = true)
            }
        }
        val toggle = "$TABLE.Toggle_ada"
        val theme = TOLD_APART
        val chevron = checkNotNull(drawnAs(toggle).boundsOf(theme.textSecondary)) { "no chevron is drawn" }
        val whole = drawnAs(toggle)
        assertTrue(abs((chevron.left + chevron.right) / 2 - whole.width / 2) <= SOFT_END_PX, "half way along: $chevron")
        assertTrue(abs((chevron.top + chevron.bottom) / 2 - whole.height / 2) <= SOFT_END_PX, "half way down: $chevron")
        val among = listOf(theme.focusRing, theme.textPrimary, theme.textSecondary)
        assertEquals(setOf(theme.focusRing), ringOf(stand = toggle, focus = toggle, among = among), "the ring, inside")
        onNodeWithTag(toggle).performMouseInput { moveTo(center) }
        waitForIdle()
        // The row under the pointer is marked too: the button is marked once more over that, inside its round edge.
        val once = theme.textPrimary.copy(alpha = UNDER_A_POINTER).compositeOver(COLOR_PAGE)
        val twice = theme.textPrimary.copy(alpha = UNDER_A_POINTER).compositeOver(once)
        val button = drawnAs(toggle)
        assertClose(twice, button[button.width / 2, button.height / 5], "inside the button")
        assertClose(once, button[1, 1], "at its corner, outside the round edge")
    }

    /** With the focus, the rows' window shows the focus ring inside its own edges. */
    @Test
    fun the_rows_window_shows_the_focus_inside_its_edges() = runComposeUiTest {
        val many = List(MANY) { GUESTS[0].copy(id = "g$it") }
        setKeyboardContent { ColorPage(colors = TOLD_APART) { Colours(rows = many) } }
        val window = "$TABLE.Rows_window"
        val among = listOf(TOLD_APART.focusRing, TOLD_APART.textPrimary, TOLD_APART.divider)
        assertEquals(setOf(TOLD_APART.focusRing), ringOf(stand = window, focus = window, among = among))
    }

    /**
     * The records of a list on its way are parted as records are, a line over each but the first, and their blocks
     * are as wide as the list has room for.
     */
    @Test
    fun records_on_their_way_are_parted_by_lines_and_as_wide_as_the_list() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Colours(loading = true, layout = DataTableLayout.List) } }
        val records = drawnAs("$TABLE.State_loading")
        val line = TOLD_APART.divider
        assertEquals(drawnAs(TABLE).width, records.width, "as wide as the list")
        assertEquals(COLOR_PAGE, records[INSIDE, 0], "no line over the first record")
        // The page is lower than five records: how tall one is, is read from where the first line stands.
        val tall = (0 until records.height).first { records[INSIDE, it] == line }
        val whole = (records.height - HAIRLINE_PX) / tall
        assertTrue(whole >= 2, "the page shows $whole records")
        for (record in 1..whole) {
            repeat(HAIRLINE_PX) { assertEquals(line, records[INSIDE, record * tall + it], "over record $record") }
            assertEquals(COLOR_PAGE, records[INSIDE, record * tall - 1], "no line under record ${record - 1}")
            assertEquals(COLOR_PAGE, records[INSIDE, record * tall + HAIRLINE_PX], "a line of the line's own width")
        }
        // A record's first block runs from the room at one side to the room at the other.
        val y = (0 until tall).first { records[CELL_ROOM_PX + INSIDE, it] != COLOR_PAGE } + HAIRLINE_PX
        val across = (0 until records.width).filter { records[it, y] != COLOR_PAGE }
        assertEquals(CELL_ROOM_PX, across.first(), "a block starts after the room at the list's side")
        assertEquals(records.width - CELL_ROOM_PX - 1, across.last(), "and ends before the room at its other side")
    }

    private fun ComposeUiTest.scrollBy(pixels: Float) {
        onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.HorizontalScrollAxisRange))
            .performSemanticsAction(SemanticsActions.ScrollBy) { assertTrue(it(pixels, 0f)) }
        waitForIdle()
    }
}

private data class Guest(
    val id: String,
    val name: String,
    val city: String
)

private val GUESTS = listOf(
    Guest("ada", "Ada", "London"),
    Guest("grace", "Grace", "Boston"),
    Guest("alan", "Alan", "London"),
    Guest("lin", "Lin", "Taipei")
)

/**
 * A table of four rows in two columns, 200dp wide: 800 pixels on the colour page, four to a dp. Its header and its
 * rows are 24dp tall, so that all of it fits the page: a table taller than its window scrolls its rows in it.
 */
@Composable
private fun Colours(
    colors: DataTableColors? = null,
    variant: DataTableVariant = DataTableVariant.Plain,
    striped: Boolean = false,
    selected: Set<String> = emptySet(),
    expanded: Set<String> = emptySet(),
    style: DataTableStyle? = null,
    slots: Boolean = false,
    rows: List<Guest> = GUESTS,
    layout: DataTableLayout = DataTableLayout.Table,
    rowEnabled: ((Guest) -> Boolean)? = null,
    rowTone: ((Guest) -> DataTableTone?)? = null,
    sorts: Boolean = false,
    loading: Boolean = false,
    selectedCell: DataTableCell? = null,
    rowQuiet: ((Guest) -> Boolean)? = null,
    rowFill: ((Guest) -> Color)? = null
) {
    PantrixDataTable(
        rows = rows,
        columns = listOf(
            DataTableColumn.text(key = "name", header = "Name", sortable = sorts) { it.name },
            DataTableColumn.text(key = "city", header = "City") { it.city }
        ),
        modifier = Modifier.width(200.dp),
        rowKey = { it.id },
        rowEnabled = rowEnabled,
        rowTone = rowTone,
        onSortChange = if (sorts) ({}) else null,
        loading = loading,
        selected = selected,
        expanded = expanded,
        rowDetail = if (expanded.isEmpty()) null else ({ PantrixText("About ${it.name}") }),
        toolbar = if (slots) ({ PantrixText("Over") }) else null,
        footer = if (slots) ({ PantrixText("Under") }) else null,
        variant = variant,
        striped = striped,
        layout = layout,
        style = LOW.merge(style),
        colors = colors,
        selectedCell = selectedCell,
        rowQuiet = rowQuiet,
        rowFill = rowFill,
        tagKey = "colours"
    )
}

/** A table of 200dp whose three columns of 80dp scroll between a column of 40dp pinned at each edge. */
@Composable
private fun Pinned(variant: DataTableVariant = DataTableVariant.Plain) {
    PantrixDataTable(
        rows = GUESTS,
        columns = listOf(
            DataTableColumn.text(key = "name", header = "", width = 40.dp, pin = DataTablePin.Start) { "" },
            DataTableColumn.text(key = "a", header = "", width = 80.dp) { "" },
            DataTableColumn.text(key = "b", header = "", width = 80.dp) { "" },
            DataTableColumn.text(key = "c", header = "", width = 80.dp) { "" },
            DataTableColumn.text(key = "end", header = "", width = 40.dp, pin = DataTablePin.End) { "" }
        ),
        modifier = Modifier.width(200.dp),
        rowKey = { it.id },
        variant = variant,
        layout = DataTableLayout.Table,
        style = LOW,
        tagKey = "colours"
    )
}

/**
 * A table of one column that sorts, 200dp wide, whose header has no name unless it is given one: what is drawn in
 * the header is then the arrow alone.
 */
@Composable
private fun Sorted(
    sort: List<DataTableSort>,
    name: String = "",
    alignment: Alignment.Horizontal = Alignment.Start,
    rows: List<Guest> = emptyList(),
    colors: DataTableColors? = null,
    pressed: Boolean = false,
    resizable: Boolean = false,
    tone: DataTableTone? = null,
    rowTone: DataTableTone? = null,
    opens: Boolean = false,
    layout: DataTableLayout = DataTableLayout.Table,
    expanded: Set<String> = emptySet(),
    style: DataTableStyle? = null
) {
    PantrixDataTable(
        rows = rows,
        columns = listOf(
            DataTableColumn.text(
                key = "a",
                header = name,
                alignment = alignment,
                sortable = true,
                resizable = resizable,
                tone = tone
            ) { "" }
        ),
        modifier = Modifier.width(200.dp),
        rowKey = { it.id },
        rowTone = { rowTone },
        sort = sort,
        onSortChange = {},
        expanded = expanded,
        onExpandedChange = if (opens) ({}) else null,
        rowDetail = if (opens) ({}) else null,
        onRowClick = if (pressed) ({}) else null,
        empty = {},
        layout = layout,
        style = LOW.merge(style),
        colors = colors,
        tagKey = "colours"
    )
}

/**
 * A list of 200dp whose strip has the box that chooses every record, in a room of 48dp, and four names that do not
 * fit the 152dp beside it.
 */
@Composable
private fun Strip(
    sort: List<DataTableSort>,
    tone: DataTableTone? = null
) {
    PantrixDataTable(
        rows = GUESTS.take(1),
        columns = listOf("first", "second", "third", "fourth").map { key ->
            DataTableColumn.text(key = key, header = "The $key", sortable = true, tone = tone) { it.name }
        },
        modifier = Modifier.width(200.dp),
        rowKey = { it.id },
        sort = sort,
        onSortChange = {},
        onSelectionChange = {},
        layout = DataTableLayout.List,
        style = LOW,
        tagKey = "colours"
    )
}

private const val TABLE = "DataTable_colours"
private const val NAMELESS = "$TABLE.Header_a"

private const val DETAIL = "$TABLE.Detail_ada"

private fun row(key: String): String = "$TABLE.Row_$key"

/** What a table is drawn in on the theme's own ground, in [TOLD_APART]. */
private val THEME = DataTablePaint(
    container = Color.Transparent,
    ink = TOLD_APART.textPrimary,
    quiet = TOLD_APART.textSecondary,
    slots = Color.Unspecified,
    header = Color.Transparent,
    headerInk = TOLD_APART.textSecondary,
    stripe = TOLD_APART.textPrimary.copy(alpha = STRIPE),
    selected = TOLD_APART.primary.color.copy(alpha = SELECTED),
    divider = TOLD_APART.divider,
    ring = TOLD_APART.focusRing,
    headerRing = TOLD_APART.focusRing,
    cellFrame = TOLD_APART.primary.color,
    sortedHeaderInk = TOLD_APART.textSecondary
)

/** A table on a fill that is written in [content]: every part of it is told by that colour. */
private fun DataTablePaint.written(content: Color): DataTablePaint = copy(
    ink = content,
    quiet = content,
    slots = content,
    headerInk = content,
    stripe = content.copy(alpha = STRIPE),
    selected = content.copy(alpha = SELECTED),
    divider = content.asALine(),
    ring = content,
    headerRing = content,
    cellFrame = content,
    sortedHeaderInk = content
)

/** This paint with every header's name, a sorting one's too, written in [ink], and its focus ring in [ring]. */
private fun DataTablePaint.headed(ink: Color, ring: Color): DataTablePaint =
    copy(headerInk = ink, sortedHeaderInk = ink, headerRing = ring)

/** Colours no theme has, one for each part. */
private val OWN = DataTableColors(
    container = OWN_PURPLE,
    content = OWN_AMBER,
    headerContainer = OWN_TEAL,
    headerContent = OWN_ORANGE,
    stripe = OWN_BROWN,
    selected = OWN_PINK,
    divider = Color(0xFF263238)
)

/** How many rows of blocks a table that is loading shows unless told, and how wide one of two columns is. */
private const val LOADING_ROWS = 5
private const val COLUMN_OF_TWO_PX = 400

/** The room at a cell's side: 16dp. */
private const val CELL_ROOM_PX = 64

/** How strongly what a closed row shows is drawn. */
private const val CLOSED = 0.5f

/** How much of a table's text is laid behind every other row, and of its tint behind a chosen one. */
private const val STRIPE = 0.04f
private const val SELECTED = 0.1f

private const val ROWS = 4

/** A header and rows of 24dp: a line of a cell's text, and two dp over and under it. */
private val LOW = DataTableStyle(headerMinHeight = 24.dp, rowMinHeight = 24.dp, cellVerticalPadding = 2.dp)

/** On the colour page, four pixels to a dp: a header and a row of 24dp, and a line of one. */
private const val HEADER_PX = 96
private const val ROW_PX = 96
private const val HAIRLINE_PX = 4

/** The chosen cell's frame on the colour page: 2dp, at four pixels to a dp. */
private const val FRAME_PX = 8

/** A place inside a cell's room at its start, where nothing is written. */
private const val INSIDE = 8

/** The room of the box that chooses every record, at the strip's start: 48dp wide, in a strip as tall. */
private const val STRIP_BOX_PX = 192

/**
 * How far from an end the names of the strip fade: 24dp. Half way through it, half of a name is left, and the shade
 * that stands at the edge itself, of this much of the header's ink, is over.
 */
private const val FADE_PX = 96
private const val HALF = 0.5f
private const val SHADE = 0.16f

/** The pinned table: 200dp wide, 40dp pinned at each edge, and 120dp for its columns to scroll by. */
private const val PINNED_TABLE_PX = 800
private const val PINNED_PX = 160
private const val COLUMN_PX = 320

/** How far from the table's edge the middle of a thumb is drawn. */
private const val THUMB_MIDDLE_PX = 16

/** How much of the table's text a thumb at rest is drawn in. */
private const val AT_REST = 0.4f

/** How far into the arrow's own bounds its width is read: past the soft ends of its strokes. */
private const val INTO_THE_ARROW = 6

/** How far from the chevron's box its tip may be drawn: the soft edge of its round end. */
private const val TIP_PX = 3

/** How much of a header's or a row's colour is laid under it while a pointer is over it, and of an arrow's. */
private const val UNDER_A_POINTER = 0.08f
private const val HINT = 0.4f
private const val A_FEW_PIXELS = 12

/** The middle of the mark at a resizable header's end: 4dp from the end. */
private const val GRIP_MIDDLE_PX = 16

/** What antialiasing may take from each end of a round thumb. */
private const val SOFT_END_PX = 2

/** Forty rows: far more than the page's window shows. */
private const val MANY = 40

private const val HALF_WAY_PX = 240f
private const val GRID_STEP_PX = 300f
private const val FAR_PX = 4000f
