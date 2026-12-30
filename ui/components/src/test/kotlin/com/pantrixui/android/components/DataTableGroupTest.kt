package com.pantrixui.android.components

import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.datatable.DataTableColors
import com.pantrixui.android.components.data.datatable.DataTableColumn
import com.pantrixui.android.components.data.datatable.DataTableGroup
import com.pantrixui.android.components.data.datatable.DataTableLayout
import com.pantrixui.android.components.data.datatable.DataTableState
import com.pantrixui.android.components.data.datatable.DataTableStyle
import com.pantrixui.android.components.data.datatable.PantrixDataTable
import com.pantrixui.android.components.data.datatable.groupRuns
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The headings `rowGroup` puts over the groups of a table's rows: one over each run of rows in one group, across the
 * table and in its place while the columns scroll, and read as a heading. It is no row: it is not chosen, not counted,
 * and has no place of its own in the list's state.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class DataTableGroupTest {
    /** A heading stands right over its group's first row, from side to side of the table, and is as tall as a row. */
    @Test
    fun a_heading_stands_over_the_rows_of_each_group_as_wide_as_the_table() = runComposeUiTest {
        setContent { TestTheme { Alerts() } }
        assertInTheirOrder()
        val table = bounds(TABLE)
        for (heading in listOf(bounds(heading("open")), bounds(heading("earlier")))) {
            assertEquals(table.left, heading.left, ONE_PIXEL)
            assertEquals(table.right, heading.right, ONE_PIXEL)
            assertEquals(dp(LOW.rowMinHeight), heading.height, ONE_PIXEL, "as tall as a row")
        }
    }

    /** The list a narrow table becomes has the same headings. */
    @Test
    fun the_list_of_records_has_the_headings_too() = runComposeUiTest {
        setContent { TestTheme { Alerts(layout = DataTableLayout.List) } }
        assertInTheirOrder()
        assertEquals(listOf("Open now", "2"), told("open"))
    }

    /** The style's `groupMinHeight` makes a heading lower than a row or taller, and leaves the rows as they are. */
    @Test
    fun a_heading_is_as_tall_as_the_style_says_and_the_rows_stay() = runComposeUiTest {
        var height by mutableStateOf(34.dp)
        var layout by mutableStateOf(DataTableLayout.Table)
        setContent {
            TestTheme {
                Alerts(style = DataTableStyle(rowMinHeight = 60.dp, groupMinHeight = height), layout = layout)
            }
        }
        for (shown in listOf(DataTableLayout.Table, DataTableLayout.List)) {
            for (asked in listOf(34.dp, 72.dp)) {
                layout = shown
                height = asked
                waitForIdle()
                assertEquals(dp(asked), bounds(heading("open")).height, ONE_PIXEL, "the first, $shown")
                assertEquals(dp(asked), bounds(heading("earlier")).height, ONE_PIXEL, "the second, $shown")
                assertEquals(dp(60.dp), bounds(row("1")).height, ONE_PIXEL, "a row, $shown")
            }
        }
    }

    /** What asks the table how tall it is at its least is told its headings with its rows. */
    @Test
    fun a_table_asked_for_its_height_counts_its_headings() = runComposeUiTest {
        setContent {
            TestTheme {
                Alerts(style = DataTableStyle(groupMinHeight = 40.dp), modifier = Modifier.height(IntrinsicSize.Min))
            }
        }
        val rows = LOW.headerMinHeight + LOW.rowMinHeight * ALERTS.size
        assertEquals(dp(rows + 40.dp * 2), bounds(TABLE).height, ONE_PIXEL)
    }

    /** TalkBack reads a heading as one: the group's name, with its count where the caller gives one. */
    @Test
    fun a_heading_is_read_as_one_with_the_group_s_name_and_count() = runComposeUiTest {
        setContent { TestTheme { Alerts() } }
        assertEquals(listOf("Open now", "2"), told("open"))
        assertEquals(listOf("Earlier"), told("earlier"), "no count given")
        for (group in listOf("open", "earlier")) {
            val said = onNodeWithTag(heading(group)).fetchSemanticsNode().config
            assertNotNull(said.getOrNull(SemanticsProperties.Heading), "$group is a heading")
            assertNull(said.getOrNull(SemanticsProperties.CollectionItemInfo), "$group is no row")
        }
    }

    @Test
    fun a_count_is_written_in_the_theme_s_digits() = runComposeUiTest {
        setContent { TestTheme(locale = PantrixLocale.Arabic) { Alerts() } }
        assertEquals(listOf("Open now", "٢"), told("open"))
    }

    /** The box in the header chooses the rows alone, a heading has nothing to press, and TalkBack counts the rows. */
    @Test
    fun a_heading_is_neither_chosen_nor_pressed_nor_counted() = runComposeUiTest {
        var chosen by mutableStateOf(emptySet<String>())
        setContent { TestTheme { Alerts(selected = chosen, onSelectionChange = { chosen = it }) } }
        onNodeWithTag("$TABLE.SelectAll_rows").performClick()
        assertEquals(setOf("1", "2", "3"), chosen)
        onNodeWithTag(heading("open")).assertHasNoClickAction()
        val list = onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.CollectionInfo)).fetchSemanticsNode()
        assertEquals(ALERTS.size, list.config[SemanticsProperties.CollectionInfo].rowCount, "the rows alone")
    }

    /** Rows that are in no group have no heading, whether they come first or after a group. */
    @Test
    fun rows_in_no_group_have_no_heading() = runComposeUiTest {
        setContent { TestTheme { Alerts(rowGroup = { alert -> groupOf(alert).takeIf { alert.id == "2" } }) } }
        assertEquals(bounds(row("1")).bottom, bounds(heading("open")).top, ONE_PIXEL)
        assertEquals(bounds(row("2")).bottom, bounds(row("3")).top, ONE_PIXEL)
        onNodeWithTag(heading("earlier")).assertDoesNotExist()
    }

    /** A group whose rows are apart has a heading over each part, with that part's rows; the first row names it. */
    @Test
    fun each_run_of_a_group_s_rows_has_its_own_heading() {
        val rows = listOf("a1", "a2", "b1", "a3", "-", "a4")
        val runs = groupRuns(rows) { row -> DataTableGroup(row.take(1), row).takeIf { row != "-" } }
        assertEquals(
            mapOf(0 to listOf("a1", "a2"), 2 to listOf("b1"), 3 to listOf("a3"), 5 to listOf("a4")),
            runs.mapValues { it.value.rows }
        )
        assertEquals(listOf("a1", "b1", "a3", "a4"), runs.values.map { it.group.header })
        assertEquals(emptyMap(), groupRuns<String>(rows, null))
        assertEquals(emptyMap(), groupRuns(emptyList<String>()) { DataTableGroup("a", it) })
    }

    /** A heading is part of its first row's item: a row's place in the list's state is its place among the rows. */
    @Test
    fun a_row_s_place_in_the_list_s_state_is_its_place_among_the_rows() = runComposeUiTest {
        val list = LazyListState()
        val many = List(40) { Alert("$it", open = it < 20) }
        val state = DataTableState(list)
        setContent { TestTheme { Alerts(rows = many, state = state, modifier = Modifier.height(160.dp)) } }
        assertEquals(many.size, list.layoutInfo.totalItemsCount)
        list.scrollToItem(20)
        waitForIdle()
        assertEquals("20", list.layoutInfo.visibleItemsInfo.first().key)
        assertEquals(bounds(heading("earlier")).bottom, bounds(row("20")).top, ONE_PIXEL)
        onNodeWithTag(heading("open")).assertDoesNotExist()
    }

    @Test
    fun a_heading_stays_while_the_columns_scroll_sideways() = runComposeUiTest {
        val state = DataTableState()
        setContent { TestTheme { Alerts(state = state, columnWidth = 300.dp) } }
        val before = bounds(heading("open"))
        state.scrollToColumn("since")
        waitForIdle()
        assertTrue(state.columnScroll > 0f, "the columns scrolled")
        assertEquals(before, bounds(heading("open")))
        assertEquals(bounds(TABLE).width, before.width, ONE_PIXEL)
    }

    /** What the caller puts in a heading stands in place of its name and count, and is given the group and its rows. */
    @Test
    fun a_heading_of_the_caller_s_own_is_given_the_group_and_its_rows() = runComposeUiTest {
        setContent {
            TestTheme {
                Alerts(groupHeader = { group, rows -> PantrixText(rows.joinToString("+", "${group.key}: ") { it.id }) })
            }
        }
        assertEquals(listOf("open: 1+2"), told("open"))
        assertEquals(listOf("earlier: 3"), told("earlier"))
        val said = onNodeWithTag(heading("open")).fetchSemanticsNode().config
        assertNotNull(said.getOrNull(SemanticsProperties.Heading), "a heading still")
    }

    /** What names the groups may read a state the caller holds, and the headings follow it. */
    @Test
    fun the_headings_follow_what_names_the_groups() = runComposeUiTest {
        var words by mutableStateOf("Open now")
        setContent { TestTheme { Alerts(rowGroup = { DataTableGroup("all", words) }) } }
        assertEquals(listOf("Open now"), told("all"))
        words = "Şimdi açık"
        waitForIdle()
        assertEquals(listOf("Şimdi açık"), told("all"))
    }

    /** There is no heading over blocks that stand for rows on their way, nor in a table of no rows. */
    @Test
    fun a_table_without_its_rows_has_no_headings() = runComposeUiTest {
        var loading by mutableStateOf(true)
        setContent { TestTheme { Alerts(rows = if (loading) ALERTS else emptyList(), loading = loading) } }
        onNodeWithTag(heading("open")).assertDoesNotExist()
        loading = false
        waitForIdle()
        onNodeWithTag(heading("open")).assertDoesNotExist()
    }

    /** Where the layout is read from the right a heading starts at the right, as the first column's cells do. */
    @Test
    fun from_the_right_a_heading_starts_at_the_right() = runComposeUiTest {
        setContent {
            TestTheme { CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { Alerts() } }
        }

        fun written(text: String): Rect =
            onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        assertEquals(written("Alert 1").right, written("Open now").right, ONE_PIXEL)
        assertTrue(written("2").right < written("Open now").left, "the count after the name")
    }

    /** The name is in the table's text and the count in its quieter one, on its stripe, under a line where rows end. */
    @Test
    fun a_heading_is_drawn_in_the_table_s_own_colours() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Alerts() } }
        assertEquals(TOLD_APART.textPrimary, inkOf("Open now"))
        assertEquals(TOLD_APART.textSecondary, inkOf("2"))
        val first = drawnAs(heading("open"))
        val stripe = TOLD_APART.textPrimary.copy(alpha = STRIPE).compositeOver(COLOR_PAGE)
        assertClose(stripe, first[2, first.height / 2], "its fill")
        assertClose(stripe, first[first.width / 2, 1], "no line over the first heading")
        assertEquals(TOLD_APART.divider, drawnAs(heading("earlier"))[2, 1], "the line over the second")
        val row = drawnAs(row("1"))
        assertEquals(TOLD_APART.divider, row[2, 1], "the line under the heading, the first row's")
        assertEquals(COLOR_PAGE, row[2, row.height / 2], "a row has none of the fill")
    }

    /** On a table in the brand's colour the caller's own heading is given what is written there, and else no colour. */
    @Test
    fun a_heading_of_the_caller_s_own_is_given_the_table_s_colour() = runComposeUiTest {
        var filled = Color.Black
        var plain = Color.Black
        setContent {
            TestTheme(colors = TOLD_APART) {
                Alerts(filled = true, groupHeader = { _, _ -> filled = LocalPantrixContentColor.current })
                Alerts(groupHeader = { _, _ -> plain = LocalPantrixContentColor.current })
            }
        }
        waitForIdle()
        assertEquals(TOLD_APART.primary.onColor to Color.Unspecified, filled to plain)
    }

    /** The first group's heading, its two rows, the second's heading and its row, each right under the one before. */
    private fun ComposeUiTest.assertInTheirOrder() {
        val order = listOf(heading("open"), row("1"), row("2"), heading("earlier"), row("3")).map { bounds(it) }
        order.zipWithNext().forEach { (over, under) -> assertEquals(over.bottom, under.top, ONE_PIXEL) }
    }

    private fun ComposeUiTest.bounds(tag: String): Rect =
        onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    private fun ComposeUiTest.told(group: String): List<String> = onNodeWithTag(heading(group))
        .fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text }

    private fun ComposeUiTest.dp(value: Dp): Float = with(density) { value.toPx() }
}

private data class Alert(
    val id: String,
    val open: Boolean
)

private val ALERTS = listOf(Alert("1", open = true), Alert("2", open = true), Alert("3", open = false))

private fun groupOf(alert: Alert): DataTableGroup =
    if (alert.open) DataTableGroup("open", "Open now", count = 2) else DataTableGroup("earlier", "Earlier")

/** A table of alerts, the open ones first: 200dp wide with low rows, so that the colour page holds it. */
@Composable
private fun Alerts(
    modifier: Modifier = Modifier,
    rows: List<Alert> = ALERTS,
    rowGroup: (Alert) -> DataTableGroup? = ::groupOf,
    groupHeader: (@Composable (DataTableGroup, List<Alert>) -> Unit)? = null,
    layout: DataTableLayout = DataTableLayout.Table,
    selected: Set<String> = emptySet(),
    onSelectionChange: ((Set<String>) -> Unit)? = null,
    loading: Boolean = false,
    columnWidth: Dp = 80.dp,
    state: DataTableState = remember { DataTableState() },
    style: DataTableStyle? = null,
    filled: Boolean = false
) {
    PantrixDataTable(
        rows = rows,
        columns = listOf(
            DataTableColumn.text(key = "name", header = "Name", width = columnWidth) { "Alert ${it.id}" },
            DataTableColumn.text(key = "since", header = "Since", width = columnWidth) { "2 h" }
        ),
        modifier = modifier.width(200.dp),
        rowKey = { it.id },
        selected = selected,
        onSelectionChange = onSelectionChange,
        loading = loading,
        layout = layout,
        state = state,
        style = LOW.merge(style),
        colors = if (filled) DataTableColors(container = TOLD_APART.primary.color) else null,
        rowGroup = rowGroup,
        groupHeader = groupHeader,
        tagKey = "alerts"
    )
}

private const val TABLE = "DataTable_alerts"

private fun heading(group: String): String = "$TABLE.Group_$group"

private fun row(key: String): String = "$TABLE.Row_$key"

/** Rows as low as a line. */
private val LOW = DataTableStyle(headerMinHeight = 24.dp, rowMinHeight = 24.dp, cellVerticalPadding = 2.dp)

/** How much of the table's text its stripe is. */
private const val STRIPE = 0.04f

private const val ONE_PIXEL = 1f
