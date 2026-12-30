package com.pantrixui.android.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.AbstractApplier
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Composition
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Recomposer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertRangeInfoEquals
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.data.datatable.ColumnAsk
import com.pantrixui.android.components.data.datatable.DataTableCell
import com.pantrixui.android.components.data.datatable.DataTableColors
import com.pantrixui.android.components.data.datatable.DataTableColumn
import com.pantrixui.android.components.data.datatable.DataTableExpander
import com.pantrixui.android.components.data.datatable.DataTableExpansion
import com.pantrixui.android.components.data.datatable.DataTableLayout
import com.pantrixui.android.components.data.datatable.DataTablePin
import com.pantrixui.android.components.data.datatable.DataTableSelection
import com.pantrixui.android.components.data.datatable.DataTableSort
import com.pantrixui.android.components.data.datatable.DataTableState
import com.pantrixui.android.components.data.datatable.DataTableStyle
import com.pantrixui.android.components.data.datatable.DataTableVariant
import com.pantrixui.android.components.data.datatable.PantrixDataTable
import com.pantrixui.android.components.data.datatable.rememberDataTableState
import com.pantrixui.android.components.data.datatable.rowKeys
import com.pantrixui.android.components.data.datatable.tableGeometry
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.divider.DividerDash
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.platform.PantrixPointerIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.android.testing.advanceTimeBy
import com.pantrixui.android.testing.advanceTimeByFrame
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * A data table: its rows and what is chosen, opened and ordered are its caller's to say, a press asks and changes
 * nothing, its columns share its width or scroll sideways under the ones that are pinned, and where there is no room
 * for a table it is a list of records.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Suppress("LargeClass") // Every behaviour of the table: its columns, its rows, its order, its choice and its list.
class DataTableTest {
    @Test
    fun a_table_shows_its_headers_over_its_rows_in_the_order_they_are_given() = runComposeUiTest {
        setContent { TestTheme { People() } }
        COLUMNS.forEach { onNodeWithTag(header(it.key)).assertIsDisplayed() }
        listOf("Name", "City", "Age", "Note").forEach { onNodeWithText(it).assertIsDisplayed() }
        val tops = PEOPLE.map { onNodeWithTag(row(it.id)).getUnclippedBoundsInRoot().top }
        assertEquals(tops.sorted(), tops, "the rows are in another order than they were given")
        assertEquals(PEOPLE.size, tops.toSet().size, "two rows stand in one place")
        assertTrue(onNodeWithTag(header("name")).getUnclippedBoundsInRoot().bottom <= tops.first(), "under the header")
        PEOPLE.forEach { person ->
            assertShows(cell(person.id, "name"), person.name)
            assertShows(cell(person.id, "city"), person.city)
            assertShows(cell(person.id, "age"), person.age.toString())
        }
    }

    /** Four columns without a width share 640dp: each a quarter, a value under its header. */
    @Test
    fun columns_share_the_table_s_width_and_a_value_stands_under_its_header() = runComposeUiTest {
        setContent { TestTheme { People() } }
        COLUMNS.forEachIndexed { index, column ->
            val head = onNodeWithTag(header(column.key)).getUnclippedBoundsInRoot()
            assertClose(160.dp * index, head.left, "where ${column.key} starts")
            assertClose(160.dp, head.width, "how wide ${column.key} is")
            PEOPLE.forEach { person ->
                val value = onNodeWithTag(cell(person.id, column.key)).getUnclippedBoundsInRoot()
                assertClose(head.left, value.left, "${person.id} under ${column.key}")
                assertClose(head.width, value.width, "${person.id} as wide as ${column.key}")
            }
        }
    }

    /**
     * A style's room at the sides stands between the table's edges and its first and last cells, in place of those
     * cells' own room there: the columns share what it leaves, and the header still runs to the edges.
     */
    @Test
    fun the_room_at_the_sides_is_the_style_s_and_the_columns_share_what_it_leaves() = runComposeUiTest {
        setContent { TestTheme { People(style = DataTableStyle(cellPadding = 6.dp, edgePadding = 16.dp)) } }
        val inset = 16.dp - 6.dp
        val share = (TABLE_WIDTH - inset * 2) / COLUMNS.size
        COLUMNS.forEachIndexed { index, column ->
            val head = onNodeWithTag(header(column.key)).getUnclippedBoundsInRoot()
            assertClose(inset + share * index, head.left, "where ${column.key} starts")
            assertClose(share, head.width, "how wide ${column.key} is")
        }
        assertClose(TABLE_WIDTH, onNodeWithTag(row("ada")).getUnclippedBoundsInRoot().width, "a row to the edges")
    }

    /** Less room at the sides than the cells' own draws the first and the last cell's words at the table's edges. */
    @Test
    fun less_room_at_the_sides_than_a_cell_s_own_draws_the_words_at_the_edges() = runComposeUiTest {
        setContent { TestTheme { People(style = DataTableStyle(cellPadding = 4.dp, edgePadding = 0.dp)) } }
        val words = onNodeWithText("Ada", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertClose(0.dp, words.left, "the first cell's words at the table's start")
        val share = (TABLE_WIDTH + 4.dp * 2) / COLUMNS.size
        assertClose(share, onNodeWithTag(header("city")).getUnclippedBoundsInRoot().width, "the columns share the rest")
    }

    /** A quiet row is still a button that a press opens: it is drawn fainter alone (`DataTableColorsTest`). */
    @Test
    fun a_quiet_row_still_opens() = runComposeUiTest {
        val pressed = mutableListOf<String>()
        setContent { TestTheme { People(rowQuiet = { it.id == "grace" }, onRowClick = { pressed += it.id }) } }
        onNodeWithTag(row("grace")).assert(isA(Role.Button)).assertIsEnabled().performClick()
        assertEquals(listOf("grace"), pressed)
    }

    /**
     * A cell that spans stands across the columns after it in its row, which draws no cell for them; every other row
     * keeps its columns. The list a narrow table becomes has no line for them in that record.
     */
    @Test
    fun a_cell_that_spans_stands_across_the_columns_after_it_in_its_row() = runComposeUiTest {
        var layout by mutableStateOf(DataTableLayout.Table)
        val spanning = listOf(
            COLUMNS[0],
            DataTableColumn<Person>(key = "city", header = "City", span = { if (it.id == "grace") 2 else 1 }) {
                PantrixText(text = if (it.id == "grace") "Moved away" else it.city)
            }
        ) + COLUMNS.drop(2)
        setContent { TestTheme { People(columns = spanning, layout = layout) } }
        val quarter = TABLE_WIDTH / COLUMNS.size
        assertClose(quarter * 2, onNodeWithTag(cell("grace", "city")).getUnclippedBoundsInRoot().width, "two columns")
        onNodeWithTag(cell("grace", "age")).assertDoesNotExist()
        assertClose(quarter, onNodeWithTag(cell("ada", "city")).getUnclippedBoundsInRoot().width, "another row's")
        onNodeWithTag(cell("ada", "age")).assertExists()
        onNodeWithTag(cell("grace", "note")).assertExists()
        layout = DataTableLayout.List
        waitForIdle()
        onNodeWithTag(cell("grace", "city")).assertExists()
        onNodeWithTag(cell("grace", "age")).assertDoesNotExist()
        onNodeWithTag(cell("ada", "age")).assertExists()
    }

    /** A style's dash breaks the lines between the rows, and leaves the header's line solid. */
    @Test
    fun the_lines_between_the_rows_are_dashed_where_the_style_says() = runComposeUiTest {
        setContent {
            TestTheme {
                People(
                    style = DataTableStyle(borderWidth = 2.dp, rowDash = DividerDash(dash = 8.dp)),
                    colors = DataTableColors(divider = Color.Red)
                )
            }
        }
        val table = onNodeWithTag(TABLE).getUnclippedBoundsInRoot()
        val between = onNodeWithTag(row("grace")).getUnclippedBoundsInRoot().top - table.top
        val under = onNodeWithTag(row("ada")).getUnclippedBoundsInRoot().top - table.top
        val pixels = onNodeWithTag(TABLE).captureToImage().toPixelMap()

        fun at(x: Dp, y: Dp): Color = with(density) { pixels[x.roundToPx(), (y + 1.dp).roundToPx()] }
        assertTrue(at(4.dp, between).isCloseTo(Color.Red), "a dash between two rows")
        assertFalse(at(12.dp, between).isCloseTo(Color.Red), "a gap between two rows")
        assertTrue(at(12.dp, under - 2.dp).isCloseTo(Color.Red), "the header's line, solid")
    }

    /** A column given a width has it, and what it leaves is shared by the weights of the others. */
    @Test
    fun a_fixed_column_keeps_its_width_and_the_others_share_the_rest_by_weight() = runComposeUiTest {
        val columns = listOf(
            DataTableColumn.text<Person>(key = "name", header = "Name", width = 100.dp) { it.name },
            DataTableColumn.text(key = "city", header = "City", weight = 2f) { it.city },
            DataTableColumn.text(key = "age", header = "Age") { "${it.age}" }
        )
        setContent { TestTheme { People(columns = columns) } }
        assertClose(100.dp, onNodeWithTag(header("name")).getUnclippedBoundsInRoot().width, "the fixed one")
        assertClose(360.dp, onNodeWithTag(header("city")).getUnclippedBoundsInRoot().width, "two shares")
        assertClose(180.dp, onNodeWithTag(header("age")).getUnclippedBoundsInRoot().width, "one share")
    }

    /** The state is the caller's: a press says which order is asked for, and the table stays as it is told. */
    @Test
    fun a_press_on_a_header_asks_for_an_order_and_changes_nothing_by_itself() = runComposeUiTest {
        val asked = mutableListOf<List<DataTableSort>>()
        var sort by mutableStateOf(emptyList<DataTableSort>())
        setContent { TestTheme { People(sort = sort, onSortChange = { asked += it }) } }
        onNodeWithTag(header("name")).performClick()
        onNodeWithTag(header("name")).performClick()
        assertEquals(List(2) { listOf(DataTableSort("name")) }, asked, "the table went on by itself")
        sort = listOf(DataTableSort("name"))
        waitForIdle()
        onNodeWithTag(header("name")).performClick()
        assertEquals(listOf(DataTableSort("name", descending = true)), asked.last())
        sort = asked.last()
        waitForIdle()
        onNodeWithTag(header("name")).performClick()
        assertEquals(emptyList(), asked.last(), "the third press")
        onNodeWithTag(header("age")).performClick()
        assertEquals(listOf(DataTableSort("age")), asked.last(), "another column takes the whole order")
        // The rows are the caller's: no press moved one.
        val tops = PEOPLE.map { onNodeWithTag(row(it.id)).getUnclippedBoundsInRoot().top }
        assertEquals(tops.sorted(), tops)
    }

    /** Told nothing of it, a press orders by its column alone and no row is striped: the table as it is called. */
    @Test
    fun a_table_orders_by_one_column_unless_it_is_told_several() = runComposeUiTest {
        val asked = mutableListOf<List<DataTableSort>>()
        setContent {
            TestTheme {
                PantrixDataTable(
                    rows = PEOPLE,
                    columns = COLUMNS,
                    modifier = Modifier.width(TABLE_WIDTH),
                    sort = listOf(DataTableSort("city")),
                    onSortChange = { asked += it },
                    tagKey = "people"
                )
            }
        }
        onNodeWithTag(header("age")).performClick()
        assertEquals(listOf(listOf(DataTableSort("age"))), asked)
    }

    @Test
    fun with_several_columns_a_press_adds_its_column_to_the_order() = runComposeUiTest {
        val asked = mutableListOf<List<DataTableSort>>()
        val sort = listOf(DataTableSort("city", descending = true))
        setContent { TestTheme { People(sort = sort, onSortChange = { asked += it }, multiSort = true) } }
        onNodeWithTag(header("age")).performClick()
        assertEquals(listOf(sort + DataTableSort("age")), asked)
    }

    /** A header that sorts is a button that says how its column orders the rows, and among how many columns. */
    @Test
    fun a_header_says_how_its_column_is_ordered() = runComposeUiTest {
        var sort by mutableStateOf(emptyList<DataTableSort>())
        setContent { TestTheme { People(sort = sort, onSortChange = {}) } }
        onNodeWithTag(header("name")).assert(isA(Role.Button)).assert(says("Not sorted"))
        sort = listOf(DataTableSort("name"))
        waitForIdle()
        onNodeWithTag(header("name")).assert(says("Sorted ascending"))
        onNodeWithTag(header("city")).assert(says("Not sorted"))
        sort = listOf(DataTableSort("city", descending = true), DataTableSort("name"))
        waitForIdle()
        onNodeWithTag(header("city")).assert(says("Sorted descending, Sort order 1"))
        onNodeWithTag(header("name")).assert(says("Sorted ascending, Sort order 2"))
        // The place in the order is written beside the arrow, for the eye.
        assertShows(header("city"), "1")
        assertShows(header("name"), "2")
    }

    @Test
    fun a_header_that_does_not_sort_is_a_name_and_no_button() = runComposeUiTest {
        var sorts by mutableStateOf(true)
        setContent { TestTheme { People(onSortChange = if (sorts) ({}) else null) } }
        onNodeWithTag(header("name")).assertHasClickAction()
        onNodeWithTag(header("age")).assertHasClickAction()
        onNodeWithTag(header("note")).assertHasNoClickAction()
        onNodeWithTag(header("note")).assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.StateDescription))
        sorts = false
        waitForIdle()
        COLUMNS.forEach { onNodeWithTag(header(it.key)).assertHasNoClickAction() }
    }

    @Test
    fun a_box_asks_for_its_row_to_be_chosen_or_let_go() = runComposeUiTest {
        val asked = mutableListOf<Set<String>>()
        var chosen by mutableStateOf(setOf("grace"))
        setContent { TestTheme { People(selected = chosen, onSelectionChange = { asked += it }) } }
        onNodeWithTag(select("grace")).assertIsOn()
        onNodeWithTag(select("ada")).assertIsOff()
        onNodeWithTag(select("ada")).performClick()
        assertEquals(listOf(setOf("grace", "ada")), asked)
        onNodeWithTag(select("ada")).assertIsOff()
        onNodeWithTag(select("grace")).performClick()
        assertEquals(emptySet(), asked.last())
        chosen = setOf("ada", "alan")
        waitForIdle()
        onNodeWithTag(select("ada")).assertIsOn()
        onNodeWithTag(select("grace")).assertIsOff()
        onNodeWithTag(select("alan")).assertIsOn()
    }

    /** The rows given are the page: the box in the header chooses those, and keeps what was chosen on other pages. */
    @Test
    fun the_box_in_the_header_chooses_every_row_shown_and_lets_them_all_go() = runComposeUiTest {
        val asked = mutableListOf<Set<String>>()
        var chosen by mutableStateOf(setOf("elsewhere"))
        setContent { TestTheme { People(selected = chosen, onSelectionChange = { asked += it }) } }
        onNodeWithTag(SELECT_ALL).assertIsOff().assertContentDescriptionEquals("Select all rows")
        onNodeWithTag(SELECT_ALL).performClick()
        assertEquals(setOf("elsewhere", "ada", "grace", "alan"), asked.last())
        chosen = setOf("elsewhere", "grace")
        waitForIdle()
        onNodeWithTag(SELECT_ALL).assert(toggled(ToggleableState.Indeterminate))
        onNodeWithTag(SELECT_ALL).performClick()
        assertEquals(setOf("elsewhere", "ada", "grace", "alan"), asked.last(), "some chosen: the rest are added")
        chosen = asked.last()
        waitForIdle()
        onNodeWithTag(SELECT_ALL).assertIsOn()
        onNodeWithTag(SELECT_ALL).performClick()
        assertEquals(setOf("elsewhere"), asked.last(), "what was chosen elsewhere is let go too")
    }

    @Test
    fun a_table_without_rows_has_nothing_for_the_box_in_its_header_to_choose() = runComposeUiTest {
        setContent { TestTheme { People(rows = emptyList(), selected = setOf("elsewhere"), onSelectionChange = {}) } }
        onNodeWithTag(SELECT_ALL).assertIsOff().assertIsNotEnabled()
    }

    @Test
    fun where_one_row_is_chosen_at_a_time_the_boxes_are_radio_buttons() = runComposeUiTest {
        val asked = mutableListOf<Set<String>>()
        setContent {
            TestTheme {
                People(
                    selected = setOf("grace"),
                    onSelectionChange = { asked += it },
                    selection = DataTableSelection.Single
                )
            }
        }
        onNodeWithTag(SELECT_ALL).assertDoesNotExist()
        onNodeWithTag(select("grace")).assert(isA(Role.RadioButton)).assertIsSelected()
        onNodeWithTag(select("ada")).performClick()
        assertEquals(listOf(setOf("ada")), asked, "choosing another lets the first go")
        // The header's names stay over their values: the box's place is kept in it.
        val head = onNodeWithTag(header("name")).getUnclippedBoundsInRoot()
        assertClose(head.left, onNodeWithTag(cell("ada", "name")).getUnclippedBoundsInRoot().left, "the name")
    }

    @Test
    fun a_box_is_named_by_its_row_where_the_rows_have_names() = runComposeUiTest {
        var named by mutableStateOf(false)
        setContent {
            TestTheme {
                People(
                    rowLabel = if (named) ({ it.name }) else null,
                    onSelectionChange = {},
                    onExpandedChange = {},
                    rowDetail = {}
                )
            }
        }
        onNodeWithTag(select("ada")).assertContentDescriptionEquals("Select row")
        onNodeWithTag(toggle("ada")).assertContentDescriptionEquals("Details")
        named = true
        waitForIdle()
        onNodeWithTag(select("ada")).assertContentDescriptionEquals("Select Ada")
        onNodeWithTag(toggle("grace")).assertContentDescriptionEquals("Details of Grace")
    }

    @Test
    fun a_table_whose_rows_are_not_chosen_or_opened_has_no_boxes() = runComposeUiTest {
        setContent { TestTheme { People() } }
        onNodeWithTag(SELECT_ALL).assertDoesNotExist()
        PEOPLE.forEach { person ->
            onNodeWithTag(select(person.id)).assertDoesNotExist()
            onNodeWithTag(toggle(person.id)).assertDoesNotExist()
        }
        assertClose(0.dp, onNodeWithTag(cell("ada", "name")).getUnclippedBoundsInRoot().left, "the first column")
    }

    @Test
    fun a_chevron_asks_for_its_row_to_be_opened_and_a_closed_row_composes_no_detail() = runComposeUiTest {
        val asked = mutableListOf<Set<String>>()
        val composed = mutableListOf<String>()
        var open by mutableStateOf(setOf("grace"))
        setContent {
            TestTheme {
                People(expanded = open, onExpandedChange = { asked += it }) { person ->
                    composed += person.id
                    PantrixText("About ${person.name}")
                }
            }
        }
        onNodeWithText("About Grace").assertIsDisplayed()
        onNodeWithTag(detail("grace")).assertIsDisplayed()
        onNodeWithTag(detail("ada")).assertDoesNotExist()
        assertEquals(setOf("grace"), composed.toSet(), "a closed row's detail was composed")
        onNodeWithTag(toggle("ada")).performClick()
        assertEquals(listOf(setOf("grace", "ada")), asked)
        onNodeWithText("About Ada").assertDoesNotExist()
        onNodeWithTag(toggle("grace")).performClick()
        assertEquals(emptySet(), asked.last())
        open = setOf("ada")
        waitForIdle()
        onNodeWithText("About Ada").assertIsDisplayed()
        onNodeWithText("About Grace").assertDoesNotExist()
        // Under its own row, over the next, and as wide as the table.
        val about = onNodeWithTag(detail("ada")).getUnclippedBoundsInRoot()
        assertClose(onNodeWithTag(row("ada")).getUnclippedBoundsInRoot().bottom, about.top, "under its row")
        assertClose(about.bottom, onNodeWithTag(row("grace")).getUnclippedBoundsInRoot().top, "over the next")
        assertClose(TABLE_WIDTH, about.width, "as wide as the table")
        // The chevron has one box's room after the last column, 48dp, and the header keeps it too.
        assertClose(0.dp, onNodeWithTag(cell("ada", "name")).getUnclippedBoundsInRoot().left, "the first column")
        assertClose(0.dp, onNodeWithTag(header("name")).getUnclippedBoundsInRoot().left, "its header")
        val chevron = onNodeWithTag(toggle("ada")).getUnclippedBoundsInRoot()
        assertClose(TABLE_WIDTH - 24.dp, chevron.left + chevron.width / 2, "the chevron, in the middle of its room")
        val before = TABLE_WIDTH - 48.dp
        assertClose(before, onNodeWithTag(cell("ada", "note")).getUnclippedBoundsInRoot().right, "the last column")
        assertClose(before, onNodeWithTag(header("note")).getUnclippedBoundsInRoot().right, "its header too")
    }

    /**
     * A style that says the start has the chevron before the first column, after the box that chooses the row, and
     * what the row opens starts under that first column.
     */
    @Test
    fun a_style_puts_the_chevron_before_the_first_column() = runComposeUiTest {
        var boxed by mutableStateOf(false)
        setContent {
            TestTheme {
                People(
                    expanded = setOf("ada"),
                    onExpandedChange = {},
                    onSelectionChange = if (boxed) ({}) else null,
                    style = DataTableStyle(expander = DataTableExpander.Start, cellPadding = 0.dp)
                ) { person -> PantrixText("About ${person.name}") }
            }
        }
        val chevron = onNodeWithTag(toggle("ada")).getUnclippedBoundsInRoot()
        assertClose(24.dp, chevron.left + chevron.width / 2, "the chevron, in the middle of its room at the start")
        assertClose(48.dp, onNodeWithTag(cell("ada", "name")).getUnclippedBoundsInRoot().left, "the first column")
        assertClose(48.dp, onNodeWithTag(header("name")).getUnclippedBoundsInRoot().left, "its header")
        assertClose(TABLE_WIDTH, onNodeWithTag(cell("ada", "note")).getUnclippedBoundsInRoot().right, "the last column")
        assertClose(48.dp, onNodeWithText("About Ada").getUnclippedBoundsInRoot().left, "what it opens, under it")
        boxed = true
        waitForIdle()
        val after = onNodeWithTag(toggle("ada")).getUnclippedBoundsInRoot()
        assertClose(72.dp, after.left + after.width / 2, "after the box that chooses the row")
        assertClose(96.dp, onNodeWithTag(cell("ada", "name")).getUnclippedBoundsInRoot().left, "the first column")
        assertClose(96.dp, onNodeWithText("About Ada").getUnclippedBoundsInRoot().left, "what it opens")
    }

    /**
     * With the chevron at the row's end, what a row opens starts under the first column: after the box that chooses
     * the row and no further in.
     */
    @Test
    fun what_a_row_opens_starts_under_the_first_column() = runComposeUiTest {
        var boxed by mutableStateOf(false)
        setContent {
            TestTheme {
                People(
                    expanded = setOf("ada"),
                    onExpandedChange = {},
                    onSelectionChange = if (boxed) ({}) else null,
                    style = DataTableStyle(cellPadding = 0.dp)
                ) { person -> PantrixText("About ${person.name}") }
            }
        }
        assertClose(0.dp, onNodeWithText("About Ada").getUnclippedBoundsInRoot().left, "at the table's start")
        boxed = true
        waitForIdle()
        assertClose(48.dp, onNodeWithText("About Ada").getUnclippedBoundsInRoot().left, "after the box")
        assertClose(48.dp, onNodeWithTag(cell("ada", "name")).getUnclippedBoundsInRoot().left, "as the first column")
    }

    /** The chevron at the row's end stays there while the columns scroll under it. */
    @Test
    fun the_chevron_at_the_row_s_end_stays_while_the_columns_scroll() = runComposeUiTest {
        setContent {
            TestTheme {
                val columns = List(4) { index ->
                    DataTableColumn.text<Person>(key = "c$index", header = "C$index", width = 200.dp) { it.name }
                }
                People(columns = columns, width = 500.dp, onExpandedChange = {}, layout = DataTableLayout.Table) { }
            }
        }
        // Four columns of 200dp in the 452dp the chevron's 48dp leaves.
        assertPixels(px(348.dp), scrollRange(), "how far the columns scroll")

        fun chevron(): Float = onNodeWithTag(toggle("ada")).fetchSemanticsNode().boundsInRoot.center.x
        assertPixels(px(476.dp), chevron(), "the chevron, in its room at the end")
        scrollBy(200.dp)
        assertPixels(px(476.dp), chevron(), "after the columns scrolled")
        assertClose(0.dp, onNodeWithTag(header("c1")).getUnclippedBoundsInRoot().left, "the second, at the start")
        scrollBy(1000.dp)
        val last = onNodeWithTag(cell("ada", "c3")).fetchSemanticsNode().boundsInRoot
        assertPixels(px(452.dp), last.right, "the last column ends where the chevron's room starts")
    }

    /** What a press does is offered to a screen reader: to expand a closed row, to collapse an open one. */
    @Test
    fun a_chevron_offers_to_expand_a_closed_row_and_to_collapse_an_open_one() = runComposeUiTest {
        val asked = mutableListOf<Set<String>>()
        setContent { TestTheme { People(expanded = setOf("grace"), onExpandedChange = { asked += it }) { } } }
        onNodeWithTag(toggle("ada")).assert(isA(Role.Button))
        onNodeWithTag(toggle("ada")).assert(SemanticsMatcher.keyIsDefined(SemanticsActions.Expand))
        onNodeWithTag(toggle("ada")).assert(SemanticsMatcher.keyNotDefined(SemanticsActions.Collapse))
        onNodeWithTag(toggle("grace")).assert(SemanticsMatcher.keyIsDefined(SemanticsActions.Collapse))
        onNodeWithTag(toggle("grace")).assert(SemanticsMatcher.keyNotDefined(SemanticsActions.Expand))
        onNodeWithTag(toggle("ada")).performSemanticsAction(SemanticsActions.Expand)
        onNodeWithTag(toggle("grace")).performSemanticsAction(SemanticsActions.Collapse)
        assertEquals(listOf(setOf("grace", "ada"), emptySet()), asked)
    }

    /** Rows that are open and cannot be closed: a detail that is always there, with no chevron before the row. */
    @Test
    fun rows_named_open_show_their_detail_where_nothing_asks_to_open_them() = runComposeUiTest {
        setContent { TestTheme { People(expanded = setOf("alan")) { PantrixText("About ${it.name}") } } }
        onNodeWithText("About Alan").assertIsDisplayed()
        PEOPLE.forEach { onNodeWithTag(toggle(it.id)).assertDoesNotExist() }
    }

    /**
     * A table told that one row is open at a time asks, when a chevron opens a row, for that row alone: the row that
     * was open closes. A press on the open row closes it. Told nothing, a table keeps every row it opened.
     */
    @Test
    fun a_table_of_one_open_row_asks_for_the_opened_row_alone() = runComposeUiTest {
        val asked = mutableListOf<Set<String>>()
        var open by mutableStateOf(setOf("grace"))
        var expansion by mutableStateOf(DataTableExpansion.Single)
        setContent {
            TestTheme {
                People(
                    expanded = open,
                    onExpandedChange = {
                        asked += it
                        open = it
                    },
                    expansion = expansion
                ) { PantrixText("About ${it.name}") }
            }
        }
        onNodeWithTag(toggle("ada")).performClick()
        assertEquals(listOf(setOf("ada")), asked, "the row that was open is let go")
        onNodeWithText("About Ada").assertIsDisplayed()
        onNodeWithText("About Grace").assertDoesNotExist()
        onNodeWithTag(toggle("ada")).performClick()
        assertEquals(emptySet(), asked.last(), "a press on the open row closes it")
        onNodeWithText("About Ada").assertDoesNotExist()
        expansion = DataTableExpansion.Multiple
        open = setOf("grace")
        waitForIdle()
        onNodeWithTag(toggle("alan")).performClick()
        assertEquals(setOf("grace", "alan"), asked.last(), "many rows are open where the table is told so")
        onNodeWithText("About Grace").assertIsDisplayed()
        onNodeWithText("About Alan").assertIsDisplayed()
    }

    /**
     * The rows a caller names open are open, however many, where one is to be open at a time: the table draws what
     * it is given. The next row a chevron opens is asked for alone, and a row a chevron closes leaves the others.
     */
    @Test
    fun rows_named_open_are_open_where_one_is_open_at_a_time() = runComposeUiTest {
        val asked = mutableListOf<Set<String>>()
        setContent {
            TestTheme {
                People(
                    expanded = setOf("ada", "grace"),
                    onExpandedChange = { asked += it },
                    expansion = DataTableExpansion.Single
                ) { PantrixText("About ${it.name}") }
            }
        }
        onNodeWithText("About Ada").assertIsDisplayed()
        onNodeWithText("About Grace").assertIsDisplayed()
        onNodeWithTag(toggle("alan")).performClick()
        onNodeWithTag(toggle("ada")).performClick()
        assertEquals(listOf(setOf("alan"), setOf("grace")), asked)
    }

    /**
     * The list a narrow table becomes opens one record at a time as the table does, a screen reader's own action
     * asks as a press does, and the press is told once, as the opening of the row that was pressed.
     */
    @Test
    fun a_list_of_one_open_record_and_a_screen_reader_ask_for_the_opened_one_alone() = runComposeUiTest {
        val asked = mutableListOf<Set<String>>()
        val told = mutableListOf<Told>()
        var open by mutableStateOf(setOf("grace"))
        setContent {
            TestTheme(analytics = { told += Told(it.component, it.action, it.testTag, it.props) }) {
                People(
                    width = 360.dp,
                    expanded = open,
                    onExpandedChange = {
                        asked += it
                        open = it
                    },
                    expansion = DataTableExpansion.Single
                ) { PantrixText("About ${it.name}") }
            }
        }
        onNodeWithTag(toggle("alan")).performClick()
        onNodeWithText("About Alan").assertIsDisplayed()
        onNodeWithText("About Grace").assertDoesNotExist()
        onNodeWithTag(toggle("ada")).performSemanticsAction(SemanticsActions.Expand)
        assertEquals(listOf(setOf("alan"), setOf("ada")), asked)
        assertEquals(
            listOf(
                Told("DataTable", "expand", TABLE, mapOf("row" to "alan")),
                Told("DataTable", "expand", TABLE, mapOf("row" to "ada"))
            ),
            told
        )
    }

    @Test
    fun a_row_is_a_button_only_where_a_press_on_it_is_asked_for() = runComposeUiTest {
        val pressed = mutableListOf<Person>()
        var presses by mutableStateOf(false)
        setContent {
            TestTheme {
                People(
                    selected = setOf("ada"),
                    onSelectionChange = {},
                    onRowClick = if (presses) ({ pressed += it }) else null
                )
            }
        }
        PEOPLE.forEach { onNodeWithTag(row(it.id)).assertHasNoClickAction() }
        presses = true
        waitForIdle()
        onNodeWithTag(row("alan")).assert(isA(Role.Button)).performClick()
        assertEquals(listOf(PEOPLE[2]), pressed)
        // A row that is one button says whether it is chosen, and its box is still a thing of its own.
        onNodeWithTag(row("ada")).assertIsSelected()
        onNodeWithTag(select("grace")).performClick()
        assertEquals(1, pressed.size, "a press on a row's box pressed the row")
    }

    @Test
    fun the_chosen_cell_is_told_as_chosen_and_read_on_its_own_where_its_row_is_one_button() = runComposeUiTest {
        var presses by mutableStateOf(false)
        var layout by mutableStateOf(DataTableLayout.Table)
        setContent {
            TestTheme {
                PantrixDataTable(
                    rows = PEOPLE,
                    columns = COLUMNS,
                    modifier = Modifier.width(TABLE_WIDTH),
                    rowKey = { it.id },
                    onRowClick = if (presses) ({}) else null,
                    layout = layout,
                    selectedCell = DataTableCell("grace", "city"),
                    tagKey = "people"
                )
            }
        }
        onNodeWithTag(cell("grace", "city")).assertIsSelected()
        presses = true
        waitForIdle()
        onNodeWithTag(cell("grace", "city")).assertIsSelected().assertTextEquals("New York")
        val button = onNodeWithTag(row("grace")).assert(isA(Role.Button)).fetchSemanticsNode().config
        val read = button[SemanticsProperties.Text].map { it.text }.filter { it.isNotEmpty() }
        assertEquals(listOf("Grace", "85"), read, "the row's reading")
        assertEquals(null, button.getOrNull(SemanticsProperties.Selected), "the row took the cell's choice")
        // In the list the record's line of that column is the cell, and the one read on its own.
        layout = DataTableLayout.List
        waitForIdle()
        onNodeWithTag(cell("grace", "city")).assertIsSelected().assertTextEquals("City", "New York")
        onNodeWithTag(cell("grace", "name"), useUnmergedTree = true).assert(hasAnyAncestor(hasTestTag(row("grace"))))
        val record = onNodeWithTag(row("grace")).fetchSemanticsNode().config
        assertTrue("New York" !in record[SemanticsProperties.Text].map { it.text }, "the record read the chosen line")
    }

    @Test
    fun rows_that_are_chosen_or_opened_need_keys_and_no_two_rows_have_one_key() {
        assertEquals(listOf("0", "1", "2"), rowKeys(PEOPLE, rowKey = null, needed = false), "by their places")
        assertEquals(listOf("ada", "grace", "alan"), rowKeys(PEOPLE, rowKey = { it.id }, needed = true))
        assertEquals(emptyList(), rowKeys(emptyList<Person>(), rowKey = { it.id }, needed = true))
        assertFailsWith<IllegalArgumentException> { rowKeys(PEOPLE, rowKey = null, needed = true) }
        val twice = assertFailsWith<IllegalArgumentException> { rowKeys(PEOPLE, rowKey = { it.city }, needed = false) }
        assertTrue("[London]" in twice.message.orEmpty(), "it does not name the key: ${twice.message}")
    }

    @Test
    fun a_table_that_is_loading_shows_blocks_in_place_of_its_rows() = runComposeUiTest {
        var loading by mutableStateOf(true)
        setContent { TestTheme { People(loading = loading, loadingRows = 4, onSelectionChange = {}) } }
        onNodeWithTag(LOADING).assertIsDisplayed().assertContentDescriptionEquals("Loading")
        PEOPLE.forEach { onNodeWithTag(row(it.id)).assertDoesNotExist() }
        onNodeWithTag(header("name")).assertIsDisplayed()
        // Four rows of blocks, each a row's height, and one sentence for a screen reader.
        assertClose(52.dp * 4, onNodeWithTag(LOADING).getUnclippedBoundsInRoot().height, "four rows of blocks")
        onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf("Loading")))
            .assertCountEquals(1)
        loading = false
        waitForIdle()
        onNodeWithTag(LOADING).assertDoesNotExist()
        onNodeWithTag(row("ada")).assertIsDisplayed()
    }

    /** Told no number, a table that is loading shows five rows of blocks. */
    @Test
    fun a_table_that_is_loading_shows_five_rows_of_blocks_unless_told() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixDataTable(
                    rows = PEOPLE,
                    columns = COLUMNS,
                    modifier = Modifier.width(TABLE_WIDTH),
                    loading = true,
                    tagKey = "people"
                )
            }
        }
        assertClose(52.dp * 5, onNodeWithTag(LOADING).getUnclippedBoundsInRoot().height, "five rows of blocks")
    }

    @Test
    fun a_table_without_rows_says_so_or_shows_what_it_is_given_for_that() = runComposeUiTest {
        var own by mutableStateOf(false)
        setContent {
            TestTheme { People(rows = emptyList(), empty = if (own) ({ PantrixText("Nothing matches") }) else null) }
        }
        onNodeWithText("No rows").assertIsDisplayed()
        onNodeWithTag(header("name")).assertIsDisplayed()
        // As tall as a few rows: a table a filter has emptied does not fold to its header.
        assertTrue(onNodeWithTag(EMPTY).getUnclippedBoundsInRoot().height >= 52.dp * 3, "the place of no rows")
        own = true
        waitForIdle()
        onNodeWithText("Nothing matches").assertIsDisplayed()
        onNodeWithText("No rows").assertDoesNotExist()
    }

    @Test
    fun a_table_that_is_loading_and_has_no_rows_yet_shows_the_blocks() = runComposeUiTest {
        setContent { TestTheme { People(rows = emptyList(), loading = true) } }
        onNodeWithTag(LOADING).assertIsDisplayed()
        onNodeWithTag(EMPTY).assertDoesNotExist()
    }

    @Test
    fun what_stands_over_the_header_and_under_the_rows_is_inside_the_table() = runComposeUiTest {
        setContent {
            TestTheme {
                People(
                    toolbar = { PantrixText("Three people") },
                    footer = { PantrixText("Page 1 of 1") },
                    variant = DataTableVariant.Bordered
                )
            }
        }
        val table = onNodeWithTag(TABLE).getUnclippedBoundsInRoot()
        val over = onNodeWithTag("$TABLE.Slot_toolbar").getUnclippedBoundsInRoot()
        val under = onNodeWithTag("$TABLE.Slot_footer").getUnclippedBoundsInRoot()
        onNodeWithText("Three people").assertIsDisplayed()
        onNodeWithText("Page 1 of 1").assertIsDisplayed()
        // Inside the edge, which is a dp wide.
        assertClose(table.top + 1.dp, over.top, "the toolbar's top")
        assertClose(over.bottom, onNodeWithTag(header("name")).getUnclippedBoundsInRoot().top, "over the header")
        assertClose(onNodeWithTag(row("alan")).getUnclippedBoundsInRoot().bottom, under.top, "under the last row")
        assertClose(table.bottom - 1.dp, under.bottom, "the footer's bottom")
        assertClose(TABLE_WIDTH - 2.dp, over.width, "as wide as the table inside its edge")
    }

    /** Narrower than the style's `compactWidth` it is a list: a column's name before each of its values. */
    @Test
    fun a_table_too_narrow_for_its_columns_is_a_list_of_records() = runComposeUiTest {
        var width by mutableStateOf(600.dp)
        setContent { TestTheme { People(width = width) } }
        onAllNodesWithText("City").assertCountEquals(1)
        onNodeWithTag(header("city")).assertIsDisplayed()
        width = 599.dp
        waitForIdle()
        onNodeWithTag(header("city")).assertDoesNotExist()
        onAllNodesWithText("City").assertCountEquals(PEOPLE.size)
        onAllNodesWithText("Name").assertCountEquals(PEOPLE.size)
        PEOPLE.forEach { person ->
            onNodeWithTag(row(person.id)).assertIsDisplayed()
            assertShows(row(person.id), person.name)
            assertShows(row(person.id), person.city)
        }
        // One record under another, each as wide as the list.
        val records = PEOPLE.map { onNodeWithTag(row(it.id)).getUnclippedBoundsInRoot() }
        assertEquals(records.sortedBy { it.top }, records)
        records.forEach { assertClose(599.dp, it.width, "a record's width") }
        assertTrue(records[0].bottom <= records[1].top, "two records overlap")
    }

    /** The width that decides is the table's own, with the edge around it: an edge makes no table a list. */
    @Test
    fun an_edge_around_the_table_takes_nothing_from_the_width_that_decides() = runComposeUiTest {
        var width by mutableStateOf(600.dp)
        setContent { TestTheme { People(width = width, variant = DataTableVariant.Bordered) } }
        onNodeWithTag(header("city")).assertIsDisplayed()
        onAllNodesWithText("City").assertCountEquals(1)
        width = 599.dp
        waitForIdle()
        onNodeWithTag(header("city")).assertDoesNotExist()
        onAllNodesWithText("City").assertCountEquals(PEOPLE.size)
    }

    @Test
    fun a_table_is_told_to_stay_a_table_or_to_be_a_list_at_any_width() = runComposeUiTest {
        var layout by mutableStateOf(DataTableLayout.Table)
        var width by mutableStateOf(300.dp)
        setContent { TestTheme { People(width = width, layout = layout) } }
        onNodeWithTag(header("city")).assertIsDisplayed()
        onAllNodesWithText("Name").assertCountEquals(1)
        // Its columns keep their least widths, 96dp each, and the table scrolls sideways.
        assertClose(96.dp, onNodeWithTag(header("name")).getUnclippedBoundsInRoot().width, "the least width")
        assertPixels(px(84.dp), scrollRange(), "how far it scrolls")
        layout = DataTableLayout.List
        width = 900.dp
        waitForIdle()
        onNodeWithTag(header("city")).assertDoesNotExist()
        onAllNodesWithText("Name").assertCountEquals(PEOPLE.size)
    }

    /** The list keeps what the table could do: the boxes, the chevrons, and the order by a strip of names over it. */
    @Test
    fun the_list_keeps_its_boxes_its_chevrons_and_its_order() = runComposeUiTest {
        val orders = mutableListOf<List<DataTableSort>>()
        val chosen = mutableListOf<Set<String>>()
        val opened = mutableListOf<Set<String>>()
        setContent {
            TestTheme {
                People(
                    width = 360.dp,
                    sort = listOf(DataTableSort("name")),
                    onSortChange = { orders += it },
                    onSelectionChange = { chosen += it },
                    expanded = setOf("grace"),
                    onExpandedChange = { opened += it }
                ) { PantrixText("About ${it.name}") }
            }
        }
        // The names of the columns that sort stand over the list, each as wide as it is written.
        onNodeWithTag(header("name")).assertIsDisplayed().assert(says("Sorted ascending"))
        onNodeWithTag(header("note")).assertDoesNotExist()
        assertTrue(onNodeWithTag(header("city")).getUnclippedBoundsInRoot().width > 40.dp, "a name of no width")
        onNodeWithTag(header("city")).performClick()
        assertEquals(listOf(listOf(DataTableSort("city"))), orders)
        onNodeWithTag(SELECT_ALL).performClick()
        onNodeWithTag(select("ada")).performClick()
        assertEquals(listOf(setOf("ada", "grace", "alan"), setOf("ada")), chosen)
        onNodeWithText("About Grace").assertIsDisplayed()
        onNodeWithTag(toggle("alan")).performClick()
        assertEquals(listOf(setOf("grace", "alan")), opened)
    }

    /** A list is told a height or none as a table is: all its records in a page that scrolls, those in view else. */
    @Test
    fun a_list_builds_all_its_records_unless_it_is_told_a_height() = runComposeUiTest {
        var told by mutableStateOf(false)
        val many = people(60)
        setContent {
            TestTheme {
                if (told) {
                    People(rows = many, modifier = Modifier.height(400.dp), width = 360.dp)
                } else {
                    Column(Modifier.height(400.dp).verticalScroll(rememberScrollState())) {
                        People(rows = many, width = 360.dp)
                    }
                }
            }
        }
        onNodeWithTag(row("p0")).assertIsDisplayed()
        onNodeWithTag(row("p59")).assertExists()
        told = true
        waitForIdle()
        onNodeWithTag(row("p0")).assertIsDisplayed()
        onNodeWithTag(row("p59")).assertDoesNotExist()
        assertClose(400.dp, onNodeWithTag(TABLE).getUnclippedBoundsInRoot().height, "the list's height")
    }

    @Test
    fun a_list_without_records_says_so_and_one_that_is_loading_shows_blocks() = runComposeUiTest {
        var loading by mutableStateOf(false)
        setContent { TestTheme { People(rows = emptyList(), width = 360.dp, loading = loading, loadingRows = 2) } }
        onNodeWithText("No rows").assertIsDisplayed()
        onNodeWithTag(EMPTY).assertIsDisplayed()
        loading = true
        waitForIdle()
        onNodeWithTag(LOADING).assertIsDisplayed().assertContentDescriptionEquals("Loading")
        onNodeWithText("No rows").assertDoesNotExist()
    }

    @Test
    fun a_column_can_stay_out_of_the_list_and_a_record_can_be_drawn_another_way() = runComposeUiTest {
        var own by mutableStateOf(false)
        val columns = COLUMNS.dropLast(1) + DataTableColumn<Person>(key = "open", header = "Open", showInList = false) {
            PantrixText("Open ${it.name}")
        }
        setContent {
            TestTheme {
                PantrixDataTable(
                    rows = PEOPLE,
                    columns = columns,
                    modifier = Modifier.width(360.dp),
                    listContent = if (own) ({ PantrixText("${it.name} of ${it.city}") }) else null,
                    tagKey = "people"
                )
            }
        }
        onAllNodesWithText("Open").assertCountEquals(0)
        onNodeWithText("Open Ada").assertDoesNotExist()
        onAllNodesWithText("City").assertCountEquals(PEOPLE.size)
        own = true
        waitForIdle()
        onNodeWithText("Grace of New York").assertIsDisplayed()
        onAllNodesWithText("City").assertCountEquals(0)
    }

    /**
     * Four columns of 200dp between a name pinned at the start and a button pinned at the end, in a table of 500dp:
     * the four scroll in a window of 300dp, and the pinned ones stay.
     */
    @Test
    fun columns_that_do_not_fit_scroll_sideways_under_the_ones_that_are_pinned() = runComposeUiTest {
        setContent { TestTheme { Wide() } }
        assertPixels(px(500.dp), scrollRange(), "how far it scrolls")
        val name = onNodeWithTag(cell("ada", "name")).getUnclippedBoundsInRoot()
        val open = onNodeWithTag(cell("ada", "open")).getUnclippedBoundsInRoot()
        assertClose(0.dp, name.left, "the pinned start")
        assertClose(420.dp, open.left, "the pinned end")
        assertClose(120.dp, onNodeWithTag(cell("ada", "a")).getUnclippedBoundsInRoot().left, "the first that scrolls")
        onNodeWithTag(cell("ada", "c")).assertIsNotDisplayed()
        scrollBy(250.dp)
        assertPixels(px(250.dp), scrolled(), "how far it is scrolled")
        assertEquals(name, onNodeWithTag(cell("ada", "name")).getUnclippedBoundsInRoot(), "the pinned start moved")
        assertEquals(open, onNodeWithTag(cell("ada", "open")).getUnclippedBoundsInRoot(), "the pinned end moved")
        // The header and every row move together.
        listOf(header("a"), cell("ada", "a"), cell("alan", "a")).forEach { tag ->
            assertClose((-130).dp, onNodeWithTag(tag).getUnclippedBoundsInRoot().left, "$tag, scrolled")
        }
        // What has passed under a pinned column is cut there: it is not seen, and not pressed.
        onNodeWithTag(cell("ada", "a")).assertIsNotDisplayed()
        onNodeWithTag(cell("ada", "c")).assertIsDisplayed()
        scrollBy(900.dp)
        assertPixels(px(500.dp), scrolled(), "scrolled past its end")
        assertClose(220.dp, onNodeWithTag(cell("ada", "d")).getUnclippedBoundsInRoot().left, "the last, at the end")
        scrollBy((-900).dp)
        assertEquals(0f, scrolled(), "it scrolled before its start")
        // Whoever asks the table to scroll, as a screen reader does, is told that it did.
        val asked = runOnIdle { onNode(SCROLLS).fetchSemanticsNode().config[SemanticsActions.ScrollBy].action }
        assertEquals(true, runOnIdle { asked?.invoke(0f, 0f) })
    }

    /** Columns that fit are no thing that scrolls: a drag across them is left to whatever the table stands in. */
    @Test
    fun a_table_whose_columns_fit_says_nothing_of_scrolling() = runComposeUiTest {
        setContent { TestTheme { People() } }
        onAllNodes(SCROLLS).assertCountEquals(0)
    }

    /** More than six tenths of a table that scrolls would stay in place: the pinned columns scroll with the others. */
    @Test
    fun a_table_too_narrow_to_scroll_between_its_pinned_columns_lets_them_go() = runComposeUiTest {
        setContent { TestTheme { Wide(width = 320.dp) } }
        assertPixels(px(680.dp), scrollRange(), "how far it scrolls")
        scrollBy(100.dp)
        assertClose((-100).dp, onNodeWithTag(cell("ada", "name")).getUnclippedBoundsInRoot().left, "the name scrolls")
        assertClose(820.dp, onNodeWithTag(cell("ada", "open")).getUnclippedBoundsInRoot().left, "and so does the end")
    }

    /** A row is read from the right there: the pinned name stands at the right edge, and the columns scroll from it. */
    @Test
    fun from_the_right_the_columns_start_at_the_right_edge() = runComposeUiTest {
        setContent {
            TestTheme { CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { Wide() } }
        }
        assertClose(380.dp, onNodeWithTag(cell("ada", "name")).getUnclippedBoundsInRoot().left, "the pinned start")
        assertClose(0.dp, onNodeWithTag(cell("ada", "open")).getUnclippedBoundsInRoot().left, "the pinned end")
        assertClose(180.dp, onNodeWithTag(cell("ada", "a")).getUnclippedBoundsInRoot().left, "the first that scrolls")
        scrollBy(250.dp)
        assertClose(430.dp, onNodeWithTag(cell("ada", "a")).getUnclippedBoundsInRoot().left, "scrolled")
        onNodeWithTag(cell("ada", "a")).assertIsNotDisplayed()
        assertClose(380.dp, onNodeWithTag(cell("ada", "name")).getUnclippedBoundsInRoot().left, "the pin stays")
    }

    /**
     * A finger drags the columns with it: to the left towards their end, and to the right where a row is read from
     * there. The header is dragged as the rows are.
     */
    @Test
    fun a_finger_drags_the_columns_with_it() = runComposeUiTest {
        var direction by mutableStateOf(LayoutDirection.Ltr)
        setContent { TestTheme { CompositionLocalProvider(LocalLayoutDirection provides direction) { Wide() } } }
        onNodeWithTag(row("grace")).performTouchInput { swipeLeft() }
        waitForIdle()
        val dragged = scrolled()
        assertTrue(dragged > 0f, "a drag to the left moved nothing")
        // By a header that is in view wherever the columns are: a pinned one's.
        onNodeWithTag(header("name")).performTouchInput { swipeRight() }
        waitForIdle()
        assertTrue(scrolled() < dragged, "a drag of the header to the right moved nothing back")
        direction = LayoutDirection.Rtl
        scrollBy((-2000).dp)
        assertEquals(0f, scrolled())
        onNodeWithTag(row("grace")).performTouchInput { swipeRight() }
        waitForIdle()
        assertTrue(scrolled() > 0f, "read from the right, a drag to the right moved nothing")
    }

    /** The keyboard scrolls the columns: a button that takes the focus outside their window is brought into it. */
    @Test
    fun a_cell_that_takes_the_focus_outside_the_window_is_scrolled_into_it() = runComposeUiTest {
        setKeyboardContent { TestTheme { Wide() } }
        onNodeWithTag(press("grace")).assertIsNotDisplayed()
        onNodeWithTag(press("grace")).requestFocus()
        waitForIdle()
        onNodeWithTag(press("grace")).assertIsFocused().assertIsDisplayed()
        // No further than it has to: the column's end comes to the window's end.
        assertTrue(scrolled() in px(300.dp)..px(500.dp), "it scrolled to ${scrolled()}")
        val button = onNodeWithTag(press("grace")).getUnclippedBoundsInRoot()
        assertTrue(button.left >= 120.dp && button.right <= 420.dp, "the button is under a pinned column: $button")
    }

    /** Read from the right, the columns scroll the other way, and the focus still brings its cell into the window. */
    @Test
    fun from_the_right_a_cell_that_takes_the_focus_is_scrolled_into_the_window() = runComposeUiTest {
        setKeyboardContent {
            TestTheme { CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { Wide() } }
        }
        onNodeWithTag(press("grace")).assertIsNotDisplayed()
        onNodeWithTag(press("grace")).requestFocus()
        waitForIdle()
        onNodeWithTag(press("grace")).assertIsFocused().assertIsDisplayed()
        assertTrue(scrolled() in px(300.dp)..px(500.dp), "it scrolled to ${scrolled()}")
        // The window is between the pinned end, at the left, and the pinned start, at the right.
        val button = onNodeWithTag(press("grace")).getUnclippedBoundsInRoot()
        assertTrue(button.left >= 80.dp && button.right <= 380.dp, "the button is under a pinned column: $button")
    }

    /** Under a finger the columns are dragged themselves, and the table has no strip under its rows for a bar. */
    @Test
    fun the_table_has_no_strip_under_its_rows() = runComposeUiTest {
        setContent { TestTheme { Column(Modifier.verticalScroll(rememberScrollState())) { Wide(500.dp) } } }
        val touched = onNodeWithTag(row("alan")).getUnclippedBoundsInRoot().bottom
        assertClose(touched, onNodeWithTag(TABLE).getUnclippedBoundsInRoot().bottom, "under a finger")
    }

    @Test
    fun a_table_told_a_height_keeps_its_header_and_builds_only_the_rows_in_view() = runComposeUiTest {
        val many = people(200)
        setContent {
            TestTheme {
                People(rows = many, modifier = Modifier.height(400.dp), footer = { PantrixText("200 people") })
            }
        }
        onNodeWithTag(row("p0")).assertIsDisplayed()
        onNodeWithTag(row("p199")).assertDoesNotExist()
        val head = onNodeWithTag(header("name")).getUnclippedBoundsInRoot()
        assertClose(400.dp, onNodeWithTag(TABLE).getUnclippedBoundsInRoot().height, "the table's height")
        onNode(hasScrollToIndexAction()).performScrollToIndex(199)
        waitForIdle()
        onNodeWithTag(row("p199")).assertIsDisplayed()
        onNodeWithTag(row("p0")).assertDoesNotExist()
        assertEquals(head, onNodeWithTag(header("name")).getUnclippedBoundsInRoot(), "the header scrolled away")
        // The foot stays under the rows' window, at the table's foot.
        val foot = onNodeWithTag("$TABLE.Slot_footer").getUnclippedBoundsInRoot()
        assertClose(400.dp, foot.bottom, "the footer's bottom")
        assertTrue(onNodeWithTag(row("p199")).getUnclippedBoundsInRoot().bottom <= foot.top + 1.dp, "under the foot")
    }

    @Test
    fun a_table_told_no_height_is_as_tall_as_its_rows_and_builds_them_all() = runComposeUiTest {
        val many = people(60)
        setContent {
            TestTheme {
                Column(Modifier.height(400.dp).verticalScroll(rememberScrollState())) { People(rows = many) }
            }
        }
        onNodeWithTag(row("p59")).assertExists()
        assertClose(56.dp + 52.dp * 60, onNodeWithTag(TABLE).getUnclippedBoundsInRoot().height, "header and rows")
    }

    /** A height it may not pass is no height it has to fill: three rows do not make a table of 400dp. */
    @Test
    fun a_table_that_may_be_no_taller_than_a_height_is_as_tall_as_its_rows_under_it() = runComposeUiTest {
        var rows by mutableStateOf(PEOPLE)
        setContent {
            TestTheme {
                People(rows = rows, modifier = Modifier.heightIn(max = 400.dp), footer = { PantrixText("Foot") })
            }
        }
        val few = onNodeWithTag(TABLE).getUnclippedBoundsInRoot().height
        assertTrue(few < 300.dp, "three rows fill the height they may not pass: $few")
        val foot = onNodeWithTag("$TABLE.Slot_footer").getUnclippedBoundsInRoot()
        assertClose(onNodeWithTag(row("alan")).getUnclippedBoundsInRoot().bottom, foot.top, "the foot under the rows")
        rows = people(200)
        waitForIdle()
        assertClose(400.dp, onNodeWithTag(TABLE).getUnclippedBoundsInRoot().height, "many rows")
        onNodeWithTag(row("p199")).assertDoesNotExist()
    }

    /** A column's width is set at the end of its header, as a screen reader sets it, and the table keeps it. */
    @Test
    fun the_end_of_a_resizable_header_sets_a_width() = runComposeUiTest {
        setContent { TestTheme { Resizable() } }
        assertClose(200.dp, onNodeWithTag(header("name")).getUnclippedBoundsInRoot().width, "before")
        onNodeWithTag(resize("city")).assertDoesNotExist()
        widen(resize("name"), by = 60.dp)
        val wider = onNodeWithTag(header("name")).getUnclippedBoundsInRoot().width
        assertTrue(abs((wider - 260.dp).value) <= SLOP, "set 60dp wider, it is $wider")
        assertClose(wider, onNodeWithTag(cell("ada", "name")).getUnclippedBoundsInRoot().width, "the values with it")
        // The others share what it leaves: the table is as wide as it was.
        val rest = onNodeWithTag(header("city")).getUnclippedBoundsInRoot()
        assertClose(wider, rest.left, "the next column starts where it ends")
        assertClose(TABLE_WIDTH - wider, rest.width, "the next column takes the rest")
        // No narrower than the least a column is: 96dp.
        widen(resize("name"), by = (-600).dp)
        assertClose(96.dp, onNodeWithTag(header("name")).getUnclippedBoundsInRoot().width, "at its least")
    }

    /**
     * Under a finger a header's end is too small a thing to catch: a drag there changes no width. The end is there
     * all the same for a keyboard and a screen reader, which make the column wider by it, and for a mouse that is
     * connected to a tablet, once it points at the table.
     */
    @Test
    fun a_finger_does_not_drag_a_header_s_end_and_a_mouse_and_a_keyboard_move_it() = runComposeUiTest {
        setContent { TestTheme { Resizable() } }
        onNodeWithTag(header("name")).assertIsDisplayed()
        assertFalse(onNodeWithTag(resize("name")).showsPointer(PantrixPointerIcons.ResizeHorizontal), "no pointer")
        onNodeWithTag(resize("name")).performTouchInput { swipeRight(startX = centerX, endX = centerX + 200f) }
        waitForIdle()
        assertClose(200.dp, onNodeWithTag(header("name")).getUnclippedBoundsInRoot().width, "after a finger's drag")
        onNodeWithTag(resize("name")).performMouseInput { moveTo(center) }
        waitForIdle()
        assertTrue(onNodeWithTag(resize("name")).showsPointer(PantrixPointerIcons.ResizeHorizontal), "a mouse")
        onNodeWithTag(resize("name")).performMouseInput {
            press()
            moveBy(Offset(60f, 0f))
            moveBy(Offset(60f, 0f))
            release()
        }
        waitForIdle()
        val dragged = onNodeWithTag(header("name")).getUnclippedBoundsInRoot().width
        assertTrue(dragged > 280.dp, "after a mouse's drag by 120: $dragged")
        onNodeWithTag(resize("name")).requestFocus()
        onNodeWithTag(resize("name")).performKeyInput { pressKey(Key.DirectionRight) }
        waitForIdle()
        val stepped = onNodeWithTag(header("name")).getUnclippedBoundsInRoot().width
        assertClose(dragged + 16.dp, stepped, "after an arrow key")
    }

    /**
     * Tab comes to the end of a resizable header after the column's name. There the arrow keys along the row make
     * the column a step of 16dp wider or narrower, no narrower than its least, and the other arrows are not its own.
     */
    @Test
    fun the_arrow_keys_make_a_column_wider_and_narrower_at_its_header_s_end() = runComposeUiTest {
        setKeyboardContent { TestTheme { Resizable() } }

        fun width(): Dp = onNodeWithTag(header("name")).getUnclippedBoundsInRoot().width
        onNodeWithTag(resize("name")).requestFocus()
        onNodeWithTag(resize("name")).assertIsFocused()
        onNodeWithTag(resize("name")).performKeyInput { pressKey(Key.DirectionRight) }
        waitForIdle()
        assertClose(216.dp, width(), "one step wider")
        onNodeWithTag(resize("name")).performKeyInput {
            pressKey(Key.DirectionRight)
            pressKey(Key.DirectionRight)
        }
        waitForIdle()
        assertClose(248.dp, width(), "three steps wider")
        onNodeWithTag(resize("name")).performKeyInput { pressKey(Key.DirectionLeft) }
        waitForIdle()
        assertClose(232.dp, width(), "and one back")
        onNodeWithTag(resize("name")).assertIsFocused()
        repeat(12) { onNodeWithTag(resize("name")).performKeyInput { pressKey(Key.DirectionLeft) } }
        waitForIdle()
        assertClose(96.dp, width(), "no narrower than a column is at its least")
        // Another key is not the handle's: the width stays.
        onNodeWithTag(resize("name")).performKeyInput { pressKey(Key.A) }
        waitForIdle()
        assertClose(96.dp, width(), "after a key that is not an arrow")
    }

    /** Read from the right, it is the left arrow that points to the row's end, and widens. */
    @Test
    fun from_the_right_the_left_arrow_makes_a_column_wider() = runComposeUiTest {
        setKeyboardContent {
            TestTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { Resizable() }
            }
        }
        onNodeWithTag(resize("name")).requestFocus()
        onNodeWithTag(resize("name")).performKeyInput { pressKey(Key.DirectionLeft) }
        waitForIdle()
        assertClose(216.dp, onNodeWithTag(header("name")).getUnclippedBoundsInRoot().width, "the left arrow")
        onNodeWithTag(resize("name")).performKeyInput {
            pressKey(Key.DirectionRight)
            pressKey(Key.DirectionRight)
        }
        waitForIdle()
        assertClose(184.dp, onNodeWithTag(header("name")).getUnclippedBoundsInRoot().width, "the right one, twice")
    }

    /**
     * A screen reader is told what the end of a header is, the column's width, and how far that goes, and is given a
     * way to set it: from the column's least to the table's own width.
     */
    @Test
    fun a_screen_reader_is_told_a_column_s_width_and_can_set_it() = runComposeUiTest {
        setContent { TestTheme { Resizable() } }
        val end = onNodeWithTag(resize("name"))
        end.assertContentDescriptionEquals("Width of Name")
        end.assert(says("200"))
        end.assertRangeInfoEquals(ProgressBarRangeInfo(200f, 96f..640f))
        end.performSemanticsAction(SemanticsActions.SetProgress) { assertTrue(it(320f)) }
        waitForIdle()
        assertClose(320.dp, onNodeWithTag(header("name")).getUnclippedBoundsInRoot().width, "set to 320")
        onNodeWithTag(resize("name")).assert(says("320"))
        onNodeWithTag(resize("name")).assertRangeInfoEquals(ProgressBarRangeInfo(320f, 96f..640f))
        onNodeWithTag(resize("name")).performSemanticsAction(SemanticsActions.SetProgress) { assertTrue(it(10f)) }
        waitForIdle()
        assertClose(96.dp, onNodeWithTag(header("name")).getUnclippedBoundsInRoot().width, "no narrower than its least")
    }

    @Test
    fun from_the_right_a_column_grows_to_the_left() = runComposeUiTest {
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { Resizable() }
            }
        }
        widen(resize("name"), by = 60.dp)
        val wider = onNodeWithTag(header("name")).getUnclippedBoundsInRoot()
        assertTrue(abs((wider.width - 260.dp).value) <= SLOP, "set 60dp wider, it is ${wider.width}")
        assertClose(TABLE_WIDTH, wider.right, "it still starts at the right edge")
    }

    /** One press is one event, under the table's name: the checkbox inside says nothing of its own. */
    @Test
    fun each_press_is_reported_once_as_the_table_s_own() = runComposeUiTest {
        val told = mutableListOf<Told>()
        setContent {
            TestTheme(analytics = { told += Told(it.component, it.action, it.testTag, it.props) }) {
                People(
                    sort = listOf(DataTableSort("name")),
                    onSortChange = {},
                    selected = setOf("grace"),
                    onSelectionChange = {},
                    expanded = setOf("grace"),
                    onExpandedChange = {},
                    onRowClick = {}
                ) { }
            }
        }
        onNodeWithTag(header("name")).performClick()
        onNodeWithTag(header("city")).performClick()
        onNodeWithTag(select("ada")).performClick()
        onNodeWithTag(select("grace")).performClick()
        onNodeWithTag(SELECT_ALL).performClick()
        onNodeWithTag(toggle("ada")).performClick()
        onNodeWithTag(toggle("grace")).performClick()
        onNodeWithTag(row("alan")).performClick()

        fun table(
            action: String,
            vararg props: Pair<String, String>
        ) = Told("DataTable", action, TABLE, mapOf(*props))
        assertEquals(
            listOf(
                table("sort", "column" to "name", "direction" to "descending"),
                table("sort", "column" to "city", "direction" to "ascending"),
                table("select", "row" to "ada", "selected" to "true"),
                table("select", "row" to "grace", "selected" to "false"),
                table("selectAll", "selected" to "true", "rows" to "3"),
                table("expand", "row" to "ada"),
                table("collapse", "row" to "grace"),
                table("open", "row" to "alan")
            ),
            told
        )
    }

    @Test
    fun a_press_that_takes_a_column_out_of_the_order_and_one_that_lets_every_row_go_say_so() = runComposeUiTest {
        val told = mutableListOf<Told>()
        setContent {
            TestTheme(analytics = { told += Told(it.component, it.action, it.testTag, it.props) }) {
                People(
                    sort = listOf(DataTableSort("name", descending = true)),
                    onSortChange = {},
                    selected = setOf("ada", "grace", "alan"),
                    onSelectionChange = {}
                )
            }
        }
        onNodeWithTag(header("name")).performClick()
        onNodeWithTag(SELECT_ALL).performClick()
        assertEquals(mapOf("column" to "name", "direction" to "none"), told[0].props)
        assertEquals(mapOf("selected" to "false", "rows" to "3"), told[1].props)
    }

    /** A table without a key leaves its parts tagged by their own keys alone, which a test can still name. */
    @Test
    fun the_parts_of_a_table_without_a_key_are_tagged_by_their_own_keys() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixDataTable(
                    rows = PEOPLE,
                    columns = COLUMNS,
                    modifier = Modifier.width(TABLE_WIDTH),
                    rowKey = { it.id },
                    onSelectionChange = {},
                    onExpandedChange = {},
                    rowDetail = {}
                )
            }
        }
        listOf("Header_name", "Row_ada", "Cell_ada/city", "Select_grace", "Toggle_alan", "SelectAll_rows").forEach {
            onNodeWithTag(it).assertExists()
        }
    }

    /** Rows without keys are known by their places. */
    @Test
    fun rows_without_keys_are_tagged_by_their_places() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixDataTable(rows = PEOPLE, columns = COLUMNS, modifier = Modifier.width(640.dp), tagKey = "people")
            }
        }
        assertShows(cell("1", "name"), "Grace")
        onNodeWithTag(row("2")).assertIsDisplayed()
    }

    @Test
    fun a_screen_reader_is_told_how_many_rows_and_columns_there_are_and_where_a_cell_is() = runComposeUiTest {
        var presses by mutableStateOf(false)
        setContent { TestTheme { People(onRowClick = if (presses) ({}) else null) } }
        val tables = onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.CollectionInfo))
        tables.assertCountEquals(1)
        val told = tables.fetchSemanticsNodes().single().config[SemanticsProperties.CollectionInfo]
        assertEquals(PEOPLE.size to COLUMNS.size, told.rowCount to told.columnCount)
        val cell = onNodeWithTag(cell("grace", "age")).fetchSemanticsNode().config
        val at = cell[SemanticsProperties.CollectionItemInfo]
        assertEquals(listOf(1, 1, 2, 1), listOf(at.rowIndex, at.rowSpan, at.columnIndex, at.columnSpan))
        // A row that is one button is read as one thing, and is no cell of three.
        presses = true
        waitForIdle()
        val merged = onNodeWithTag(cell("grace", "age"), useUnmergedTree = true).fetchSemanticsNode().config
        assertNull(merged.getOrNull(SemanticsProperties.CollectionItemInfo))
    }

    /**
     * A screen reader reads a cell as one thing: what a table's cell shows, and in the list a narrow table becomes, a
     * record's line with its column's name before its value. In a row that is one button the row holds them all.
     */
    @Test
    fun a_cell_and_a_record_s_line_are_each_read_as_one_thing() = runComposeUiTest {
        var width by mutableStateOf(TABLE_WIDTH)
        var presses by mutableStateOf(false)
        setContent { TestTheme { People(width = width, onRowClick = if (presses) ({}) else null) } }
        val read = { onNodeWithTag(cell("ada", "city")).fetchSemanticsNode().config[SemanticsProperties.Text] }
        assertEquals(listOf("London"), read().map { it.text }, "a table's cell")
        width = 320.dp
        waitForIdle()
        assertEquals(listOf("City", "London"), read().map { it.text }, "a record's line")
        presses = true
        waitForIdle()
        val record = onNodeWithTag(row("ada")).fetchSemanticsNode().config[SemanticsProperties.Text].map { it.text }
        assertTrue("London" in record, "the record that is one button holds its lines: $record")
        onNodeWithTag(cell("ada", "city")).assertDoesNotExist()
    }

    /** Where the rows scroll in a list, the list's own count of one column is not what is told. */
    @Test
    fun a_table_that_scrolls_its_rows_tells_all_its_rows_and_columns() = runComposeUiTest {
        setContent { TestTheme { People(rows = people(200), modifier = Modifier.height(300.dp)) } }
        val tables = onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.CollectionInfo))
        tables.assertCountEquals(1)
        val told = tables.fetchSemanticsNodes().single().config[SemanticsProperties.CollectionInfo]
        assertEquals(200 to COLUMNS.size, told.rowCount to told.columnCount)
        val at = onNodeWithTag(cell("p3", "city")).fetchSemanticsNode().config[SemanticsProperties.CollectionItemInfo]
        assertEquals(3 to 1, at.rowIndex to at.columnIndex)
    }

    /** A row that holds a box is a place a finger presses, and is no lower than the platform's touch target. */
    @Test
    fun a_row_is_as_tall_as_the_style_says_and_no_lower_than_a_finger_where_it_holds_a_box() = runComposeUiTest {
        var boxed by mutableStateOf(false)
        val low = DataTableStyle(headerMinHeight = 24.dp, rowMinHeight = 24.dp, cellVerticalPadding = 0.dp)
        setContent { TestTheme { People(onSelectionChange = if (boxed) ({}) else null, style = low) } }
        assertClose(24.dp, onNodeWithTag(row("ada")).getUnclippedBoundsInRoot().height, "a row of one line")
        assertClose(24.dp, onNodeWithTag(header("name")).getUnclippedBoundsInRoot().height, "the header")
        boxed = true
        waitForIdle()
        assertClose(48.dp, onNodeWithTag(row("ada")).getUnclippedBoundsInRoot().height, "a row with a box")
        assertClose(48.dp, onNodeWithTag(header("name")).getUnclippedBoundsInRoot().height, "the header with a box")
        // The box has a finger's room, and the first column starts after it.
        assertClose(48.dp, onNodeWithTag(cell("ada", "name")).getUnclippedBoundsInRoot().left, "after the box")
    }

    /**
     * What a cell shows makes its row taller, and the cells beside it stand half way down the row: the ones that
     * scroll, and the ones pinned at the two edges.
     */
    @Test
    fun a_row_is_as_tall_as_its_tallest_cell() = runComposeUiTest {
        val columns = listOf(
            DataTableColumn.text<Person>(key = "name", header = "Name", width = 120.dp, pin = DataTablePin.Start) {
                it.name
            },
            DataTableColumn<Person>(key = "tall", header = "Tall") { Box(Modifier.height(100.dp).width(10.dp)) },
            DataTableColumn.text(key = "city", header = "City") { it.city },
            DataTableColumn.text(key = "end", header = "End", width = 80.dp, pin = DataTablePin.End) { "At the end" }
        )
        setContent { TestTheme { People(columns = columns) } }
        val row = onNodeWithTag(row("ada")).getUnclippedBoundsInRoot()
        assertClose(116.dp, row.height, "the cell and the room over and under it")
        listOf("Ada", "London", "At the end").forEach { text ->
            val written = onNode(hasText(text) and hasAnyAncestor(hasTestTag(row("ada"))), useUnmergedTree = true)
                .getUnclippedBoundsInRoot()
            assertClose(row.top + row.height / 2, written.top + written.height / 2, "$text, half way down the row")
        }
        // The header is no taller for it: its names stand over a row of their own height.
        assertClose(56.dp, onNodeWithTag(header("name")).getUnclippedBoundsInRoot().height, "the header")
    }

    /** A pinned cell makes its row taller as one that scrolls does, and two pinned at the end stand side by side. */
    @Test
    fun a_row_is_as_tall_as_a_tall_cell_that_is_pinned() = runComposeUiTest {
        val columns = listOf(
            DataTableColumn.text<Person>(key = "name", header = "Name") { it.name },
            DataTableColumn<Person>(key = "tall", header = "Tall", width = 60.dp, pin = DataTablePin.End) {
                Box(Modifier.height(100.dp).width(10.dp))
            },
            DataTableColumn.text(key = "last", header = "Last", width = 80.dp, pin = DataTablePin.End) { "Last" }
        )
        setContent { TestTheme { People(columns = columns) } }
        val row = onNodeWithTag(row("ada")).getUnclippedBoundsInRoot()
        assertClose(116.dp, row.height, "the pinned cell and the room over and under it")
        val name = onNodeWithText("Ada").getUnclippedBoundsInRoot()
        assertClose(row.top + row.height / 2, name.top + name.height / 2, "the name, half way down the row")
        // The two at the end, in the order they are given: the first 140dp from the end, the second 80dp.
        assertClose(TABLE_WIDTH - 140.dp, onNodeWithTag(cell("ada", "tall")).getUnclippedBoundsInRoot().left, "tall")
        assertClose(TABLE_WIDTH - 80.dp, onNodeWithTag(cell("ada", "last")).getUnclippedBoundsInRoot().left, "last")
        assertClose(TABLE_WIDTH - 80.dp, onNodeWithTag(header("last")).getUnclippedBoundsInRoot().left, "its header")
    }

    /** A header's name is cut on one line where its column is too narrow for it, and stands half way down it. */
    @Test
    fun a_header_s_name_is_cut_to_its_column_and_stands_half_way_down_the_header() = runComposeUiTest {
        val long = "A header far too long for a column a hundred dp wide"
        val columns = listOf(
            DataTableColumn.text<Person>(key = "long", header = long, width = 100.dp, sortable = true) { it.name },
            DataTableColumn<Person>(key = "tall", header = "Tall") { Box(Modifier.height(100.dp).width(10.dp)) }
        )
        setContent { TestTheme { People(columns = columns, onSortChange = {}) } }
        val name = onNodeWithText(long, useUnmergedTree = true)
        assertEquals(1, name.textLayout().lineCount, "the lines of a header's name")
        assertTrue(name.textLayout().multiParagraph.didExceedMaxLines, "the name was not cut")
        val header = onNodeWithTag(header("long")).getUnclippedBoundsInRoot()
        val written = name.getUnclippedBoundsInRoot()
        assertTrue(written.right <= header.right - 16.dp + 0.5.dp, "the name runs into the cell's room: $written")
        assertClose(header.top + header.height / 2, written.top + written.height / 2, "half way down the header")
    }

    /** Read from the right, the boxes stand at the right edge, before the first column. */
    @Test
    fun from_the_right_the_boxes_stand_at_the_right_edge() = runComposeUiTest {
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    People(onSelectionChange = {}, onExpandedChange = {}) { }
                }
            }
        }
        // Each box has a finger's width, 48dp, and stands in the middle of it.
        val box = onNodeWithTag(select("ada")).getUnclippedBoundsInRoot()
        val chevron = onNodeWithTag(toggle("ada")).getUnclippedBoundsInRoot()
        assertClose(TABLE_WIDTH - 24.dp, box.left + box.width / 2, "the box that chooses a row, at the right edge")
        assertClose(24.dp, chevron.left + chevron.width / 2, "the chevron, at the row's end: the left edge")
        val name = onNodeWithTag(cell("ada", "name")).getUnclippedBoundsInRoot()
        assertClose(TABLE_WIDTH - 48.dp, name.right, "the first column after the box")
        assertClose(48.dp, onNodeWithTag(cell("ada", "note")).getUnclippedBoundsInRoot().left, "the last column")
    }

    /** Read from the right with the chevron at the start, both boxes stand at the right edge. */
    @Test
    fun from_the_right_a_chevron_at_the_start_stands_after_the_box_at_the_right_edge() = runComposeUiTest {
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    People(
                        onSelectionChange = {},
                        onExpandedChange = {},
                        style = DataTableStyle(expander = DataTableExpander.Start)
                    ) { }
                }
            }
        }
        val chevron = onNodeWithTag(toggle("ada")).getUnclippedBoundsInRoot()
        assertClose(TABLE_WIDTH - 72.dp, chevron.left + chevron.width / 2, "the chevron after the box")
        val name = onNodeWithTag(cell("ada", "name")).getUnclippedBoundsInRoot()
        assertClose(TABLE_WIDTH - 96.dp, name.right, "the first column after the two boxes")
        assertClose(0.dp, onNodeWithTag(cell("ada", "note")).getUnclippedBoundsInRoot().left, "the last, at the left")
    }

    /** A text too long for its column is cut on one line, unless its column gives it more lines. */
    @Test
    fun a_long_text_is_cut_to_one_line_unless_its_column_gives_it_more() = runComposeUiTest {
        val long = "A name far too long for a column a hundred dp wide"
        val columns = listOf(
            DataTableColumn.text<Person>(key = "one", header = "One", width = 100.dp) { long },
            DataTableColumn.text(key = "two", header = "Two", width = 100.dp, maxLines = 2) { long }
        )
        setContent { TestTheme { People(rows = PEOPLE.take(1), columns = columns) } }
        val one = onNode(hasText(long) and hasAnyAncestor(hasTestTag(cell("ada", "one"))), useUnmergedTree = true)
            .textLayout()
        val two = onNode(hasText(long) and hasAnyAncestor(hasTestTag(cell("ada", "two"))), useUnmergedTree = true)
            .textLayout()
        assertEquals(1, one.lineCount, "the lines of a column that says nothing of them")
        assertTrue(one.multiParagraph.didExceedMaxLines, "the text was not cut")
        assertEquals(2, two.lineCount, "the lines of a column that gives two")
        assertTrue(two.multiParagraph.didExceedMaxLines, "the text of two lines was not cut")
        // No wider than its column leaves it: 100dp less the cell's room at each side.
        assertTrue(one.size.width <= px(68.dp) + 1f, "the text is ${one.size.width} pixels wide")
    }

    /** The arrows move the focus among what the table holds: down a column of boxes. */
    @Test
    fun the_arrow_keys_move_the_focus_to_the_nearest_thing_that_way() = runComposeUiTest {
        setKeyboardContent { TestTheme { People(onSelectionChange = {}) } }
        onNodeWithTag(select("ada")).requestFocus()
        onNodeWithTag(select("ada")).performKeyInput { pressKey(Key.DirectionDown) }
        onNodeWithTag(select("grace")).assertIsFocused()
        onNodeWithTag(select("grace")).performKeyInput { pressKey(Key.DirectionDown) }
        onNodeWithTag(select("alan")).assertIsFocused()
        onNodeWithTag(select("alan")).performKeyInput { pressKey(Key.DirectionUp) }
        onNodeWithTag(select("grace")).assertIsFocused()
        // As the key goes down, and not as it comes up: a key held down goes on through the rows.
        onNodeWithTag(select("grace")).performKeyInput { keyDown(Key.DirectionUp) }
        onNodeWithTag(select("ada")).assertIsFocused()
        onNodeWithTag(select("ada")).performKeyInput { keyUp(Key.DirectionUp) }
        onNodeWithTag(select("ada")).assertIsFocused()
    }

    /**
     * A table is composed as it is measured, and such a layout cannot be asked what it would be: the table answers
     * for itself, so that a parent that asks, as a row of the height of its content does, does not fail.
     */
    @Test
    fun a_parent_that_asks_the_table_how_tall_it_would_be_is_answered() = runComposeUiTest {
        setContent {
            TestTheme {
                Row(Modifier.width(TABLE_WIDTH + 10.dp).height(IntrinsicSize.Min)) {
                    People(modifier = Modifier.weight(1f))
                    Box(Modifier.width(10.dp).fillMaxHeight())
                }
            }
        }
        onNodeWithTag(row("alan")).assertIsDisplayed()
        assertClose(56.dp + 52.dp * 3, onNodeWithTag(TABLE).getUnclippedBoundsInRoot().height, "header and rows")
    }

    /**
     * Asked how wide it would be, the table says as wide as its columns at their least and the boxes before them,
     * and that it can be as narrow as it is made: it scrolls there, or is a list.
     */
    @Test
    fun a_parent_that_asks_the_table_how_wide_it_would_be_is_answered() = runComposeUiTest {
        var boxed by mutableStateOf(false)
        var opened by mutableStateOf(false)
        var least by mutableStateOf(false)
        setContent {
            TestTheme {
                val width = if (least) IntrinsicSize.Min else IntrinsicSize.Max
                Column(Modifier.width(width)) {
                    PantrixDataTable(
                        rows = PEOPLE,
                        columns = COLUMNS,
                        rowKey = { it.id },
                        onSelectionChange = if (boxed) ({}) else null,
                        onExpandedChange = if (opened) ({}) else null,
                        rowDetail = if (opened) ({}) else null,
                        layout = DataTableLayout.Table,
                        tagKey = "people"
                    )
                }
            }
        }
        // Four columns of the style's least width, 96dp each.
        assertClose(384.dp, onNodeWithTag(TABLE).getUnclippedBoundsInRoot().width, "the columns at their least")
        assertClose(96.dp, onNodeWithTag(header("city")).getUnclippedBoundsInRoot().width, "one of them")
        boxed = true
        waitForIdle()
        assertClose(432.dp, onNodeWithTag(TABLE).getUnclippedBoundsInRoot().width, "and the box before them")
        opened = true
        waitForIdle()
        assertClose(480.dp, onNodeWithTag(TABLE).getUnclippedBoundsInRoot().width, "and the chevron after them")
        boxed = false
        waitForIdle()
        assertClose(432.dp, onNodeWithTag(TABLE).getUnclippedBoundsInRoot().width, "the chevron alone")
        least = true
        waitForIdle()
        assertClose(0.dp, onNodeWithTag(TABLE).getUnclippedBoundsInRoot().width, "as narrow as it is made")
    }

    /**
     * A row that is not enabled can be neither chosen nor pressed: its box is closed, a press on it asks for
     * nothing, and where the rows are buttons it says that it is one that cannot be pressed.
     */
    @Test
    fun a_closed_row_is_neither_chosen_nor_pressed() = runComposeUiTest {
        val chosen = mutableListOf<Set<String>>()
        val pressed = mutableListOf<String>()
        val told = mutableListOf<String>()
        setContent {
            TestTheme(analytics = { told += it.action }) {
                People(
                    rowEnabled = { it.id != "grace" },
                    onSelectionChange = { chosen += it },
                    onRowClick = { pressed += it.id }
                )
            }
        }
        onNodeWithTag(select("grace")).assertIsNotEnabled()
        onNodeWithTag(select("ada")).assertIsEnabled()
        onNodeWithTag(row("grace")).assertIsNotEnabled()
        onNodeWithTag(row("ada")).assertIsEnabled()
        onNodeWithTag(select("grace")).performTouchInput { click() }
        onNodeWithTag(row("grace")).performTouchInput { click() }
        waitForIdle()
        assertEquals(emptyList(), chosen, "a closed row was chosen")
        assertEquals(emptyList(), pressed, "a closed row was pressed")
        assertEquals(emptyList(), told, "a press on a closed row was reported")
        onNodeWithTag(row("ada")).performClick()
        onNodeWithTag(select("alan")).performClick()
        assertEquals(listOf("ada"), pressed)
        assertEquals(listOf(setOf("alan")), chosen)
        assertEquals(listOf("open", "select"), told)
    }

    /** Every row is open to a press unless the table is told otherwise, and a row told open is as the others. */
    @Test
    fun a_row_is_open_to_a_press_unless_it_is_told_closed() = runComposeUiTest {
        var enabled by mutableStateOf<((Person) -> Boolean)?>(null)
        setContent { TestTheme { People(rowEnabled = enabled, onSelectionChange = {}, onRowClick = {}) } }
        PEOPLE.forEach { person ->
            onNodeWithTag(select(person.id)).assertIsEnabled()
            onNodeWithTag(row(person.id)).assertIsEnabled()
        }
        enabled = { true }
        waitForIdle()
        PEOPLE.forEach { person -> onNodeWithTag(select(person.id)).assertIsEnabled() }
        enabled = { false }
        waitForIdle()
        PEOPLE.forEach { person ->
            onNodeWithTag(select(person.id)).assertIsNotEnabled()
            onNodeWithTag(row(person.id)).assertIsNotEnabled()
        }
    }

    /**
     * The box in the header chooses the rows that can be chosen and lets those go: it counts them alone, and a
     * closed row that is chosen stays so.
     */
    @Test
    fun the_box_in_the_header_neither_chooses_a_closed_row_nor_lets_it_go() = runComposeUiTest {
        var selected by mutableStateOf(emptySet<String>())
        val asked = mutableListOf<Set<String>>()
        val told = mutableListOf<Map<String, String>>()
        setContent {
            TestTheme(analytics = { told += it.props }) {
                People(rowEnabled = { it.id != "grace" }, selected = selected, onSelectionChange = { asked += it })
            }
        }
        onNodeWithTag(SELECT_ALL).assert(toggled(ToggleableState.Off))
        onNodeWithTag(SELECT_ALL).performClick()
        assertEquals(setOf("ada", "alan"), asked.last(), "every row but the closed one")
        assertEquals(mapOf("selected" to "true", "rows" to "2"), told.last())
        selected = setOf("ada")
        waitForIdle()
        onNodeWithTag(SELECT_ALL).assert(toggled(ToggleableState.Indeterminate))
        selected = setOf("ada", "alan")
        waitForIdle()
        onNodeWithTag(SELECT_ALL).assert(toggled(ToggleableState.On))
        // A closed row the screen holds chosen is neither counted nor let go.
        selected = setOf("grace")
        waitForIdle()
        onNodeWithTag(SELECT_ALL).assert(toggled(ToggleableState.Off))
        onNodeWithTag(select("grace")).assertIsOn()
        selected = setOf("ada", "alan", "grace")
        waitForIdle()
        onNodeWithTag(SELECT_ALL).assert(toggled(ToggleableState.On))
        onNodeWithTag(SELECT_ALL).performClick()
        assertEquals(setOf("grace"), asked.last(), "the closed row stays chosen")
        assertEquals(mapOf("selected" to "false", "rows" to "2"), told.last())
    }

    /**
     * A table whose every row is closed has nothing for the box in its header to choose. What closes a row may be
     * something the screen holds and changes: the rows and the box in the header follow it together.
     */
    @Test
    fun a_table_whose_rows_are_all_closed_has_nothing_for_the_box_in_its_header() = runComposeUiTest {
        var busy by mutableStateOf(setOf("ada", "grace", "alan"))
        val asked = mutableListOf<Set<String>>()
        setContent { TestTheme { People(rowEnabled = { it.id !in busy }, onSelectionChange = { asked += it }) } }
        onNodeWithTag(SELECT_ALL).assertIsNotEnabled()
        onNodeWithTag(SELECT_ALL).assert(toggled(ToggleableState.Off))
        busy = setOf("grace")
        waitForIdle()
        onNodeWithTag(SELECT_ALL).assertIsEnabled()
        onNodeWithTag(select("ada")).assertIsEnabled()
        onNodeWithTag(select("grace")).assertIsNotEnabled()
        onNodeWithTag(SELECT_ALL).performClick()
        assertEquals(listOf(setOf("ada", "alan")), asked, "the rows that are open now")
    }

    /** Reading what a row holds changes nothing of it: the chevron opens a closed row as it does any other. */
    @Test
    fun a_closed_row_s_chevron_still_opens_it() = runComposeUiTest {
        val asked = mutableListOf<Set<String>>()
        setContent { TestTheme { People(rowEnabled = { false }, onExpandedChange = { asked += it }) { } } }
        onNodeWithTag(toggle("grace")).assertIsEnabled()
        onNodeWithTag(toggle("grace")).performClick()
        assertEquals(listOf(setOf("grace")), asked)
    }

    /** In the list a closed record's box is closed too, and the record is not pressed. */
    @Test
    fun a_closed_record_of_the_list_is_neither_chosen_nor_pressed() = runComposeUiTest {
        val pressed = mutableListOf<String>()
        setContent {
            TestTheme {
                People(
                    width = 320.dp,
                    rowEnabled = { it.id != "grace" },
                    onSelectionChange = {},
                    onRowClick = { pressed += it.id }
                )
            }
        }
        onNodeWithTag(select("grace")).assertIsNotEnabled()
        onNodeWithTag(select("ada")).assertIsEnabled()
        onNodeWithTag(row("grace")).assertIsNotEnabled()
        onNodeWithTag(row("grace")).performTouchInput { click() }
        onNodeWithTag(row("ada")).performClick()
        assertEquals(listOf("ada"), pressed)
    }

    /**
     * A column's header is told to a screen reader as a heading, the nearest thing to a column's header it knows:
     * the button of a column that sorts, and the name of one that does not. No value under them is one.
     */
    @Test
    fun a_column_s_header_is_a_heading_to_a_screen_reader() = runComposeUiTest {
        setContent { TestTheme { People(onSortChange = {}) } }
        onNodeWithTag(header("name")).assert(HEADING)
        onNodeWithTag(header("city")).assert(HEADING)
        onNodeWithTag(header("age")).assert(HEADING)
        onNode(hasText("Note") and HEADING, useUnmergedTree = true).assertExists()
        onAllNodes(HEADING, useUnmergedTree = true).assertCountEquals(COLUMNS.size)
    }

    /** Headers that do not sort are headings all the same: each name is one, and there are no more. */
    @Test
    fun headers_that_are_no_buttons_are_headings_too() = runComposeUiTest {
        setContent { TestTheme { People() } }
        onAllNodes(HEADING, useUnmergedTree = true).assertCountEquals(COLUMNS.size)
        COLUMNS.forEach { column ->
            onNode(hasText(column.header) and HEADING, useUnmergedTree = true).assertExists()
        }
        onNodeWithTag(header("name")).assertHasNoClickAction()
    }

    /**
     * A column's subtitle stands under its header in the table, and a screen reader reads it after the header: with
     * the button of a column that sorts, and with the heading of one that does not. The list a narrow table becomes
     * writes the headers alone.
     */
    @Test
    fun a_column_s_subtitle_stands_under_its_header_and_is_read_after_it() = runComposeUiTest {
        var width by mutableStateOf(TABLE_WIDTH)
        setContent { TestTheme { People(columns = TYPED, width = width, onSortChange = {}) } }
        val name = onNode(hasText("Name"), useUnmergedTree = true).getUnclippedBoundsInRoot()
        val kind = onAllNodes(hasText("text"), useUnmergedTree = true)[0].getUnclippedBoundsInRoot()
        assertTrue(kind.top >= name.bottom, "under the header: ${kind.top} under ${name.bottom}")
        onNodeWithTag(header("name")).assert(hasText("Name") and hasText("text"))
        onNode(hasText("Note") and hasText("text, null") and HEADING).assertExists()
        onNode(hasText("City") and hasText("text") and HEADING).assertExists()
        onAllNodes(HEADING, useUnmergedTree = true).assertCountEquals(TYPED.size)
        width = 320.dp
        waitForIdle()
        onAllNodes(hasText("text"), useUnmergedTree = true).assertCountEquals(0)
        onAllNodes(hasText("number"), useUnmergedTree = true).assertCountEquals(0)
    }

    /** Over the list the names are buttons that order the records, and no column's headers: none is a heading. */
    @Test
    fun the_names_over_the_list_are_no_headings() = runComposeUiTest {
        setContent { TestTheme { People(width = 320.dp, onSortChange = {}) } }
        onNodeWithTag(header("name")).assertHasClickAction()
        onAllNodes(HEADING, useUnmergedTree = true).assertCountEquals(0)
    }

    /**
     * The headers are written in the control label's type, a little heavier, unless the table is given another:
     * small capitals set apart, say. What the rows show is not touched by it.
     */
    @Test
    fun the_headers_are_written_in_the_type_the_table_is_given() = runComposeUiTest {
        var type by mutableStateOf<TextStyle?>(null)
        lateinit var label: TextStyle
        setContent {
            TestTheme {
                label = PantrixTheme.typography.label
                val given = type
                if (given == null) {
                    PantrixDataTable(rows = PEOPLE, columns = COLUMNS, tagKey = "people")
                } else {
                    PantrixDataTable(rows = PEOPLE, columns = COLUMNS, headerTextStyle = given, tagKey = "people")
                }
            }
        }

        fun header(): TextStyle = onNodeWithText("City", useUnmergedTree = true).textLayout().layoutInput.style
        assertEquals(FontWeight.SemiBold, header().fontWeight)
        assertEquals(label.fontSize, header().fontSize)
        assertEquals(label.letterSpacing, header().letterSpacing)
        type = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.sp)
        waitForIdle()
        assertEquals(FontWeight.Medium, header().fontWeight)
        assertEquals(11.sp, header().fontSize)
        assertEquals(1.sp, header().letterSpacing)
        val value = onAllNodesWithText("London", useUnmergedTree = true).onFirst().textLayout().layoutInput.style
        assertEquals(label.fontSize, value.fontSize, "what a row shows")
        assertEquals(label.fontWeight, value.fontWeight, "what a row shows")
    }

    /**
     * The name of the column the rows are in the order of is written in the sorting header's type laid over the
     * headers' own: only what it sets changes, and the other names stay as they are.
     */
    @Test
    fun the_sorting_header_is_written_in_its_type_over_the_headers() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixDataTable(
                    rows = PEOPLE,
                    columns = COLUMNS,
                    sort = listOf(DataTableSort("city")),
                    onSortChange = {},
                    sortedHeaderTextStyle = TextStyle(fontWeight = FontWeight.ExtraBold),
                    tagKey = "people"
                )
            }
        }

        fun type(name: String): TextStyle = onNodeWithText(name, useUnmergedTree = true).textLayout().layoutInput.style
        assertEquals(FontWeight.ExtraBold, type("City").fontWeight)
        assertEquals(type("Name").fontSize, type("City").fontSize, "the size, the headers'")
        assertEquals(FontWeight.SemiBold, type("Name").fontWeight, "a header the rows are not in the order of")
    }

    /**
     * A column that fits its content is as wide as its widest cell, with the cell's room at its sides, where its cells
     * are wider than its header, and as its header, with the place of its order's arrow, where the header is wider; the
     * column that shares takes the rest. The cells measured for it are hidden from what a screen reader reads: each
     * name is found once there.
     */
    @Test
    fun a_column_that_fits_its_content_is_as_wide_as_its_widest_cell_or_its_header() = runComposeUiTest {
        var widest = 0.dp
        var heading = 0.dp
        setContent {
            TestTheme {
                val measurer = rememberTextMeasurer()
                val density = LocalDensity.current

                fun width(words: String, style: TextStyle): Dp =
                    with(density) { measurer.measure(words, style).size.width.toDp() }
                widest = listOf("Ada", "Grace", "Alan").maxOf { width(it, PantrixTheme.typography.label) }
                heading = width(LONG_HEADER, PantrixTheme.typography.label.copy(fontWeight = FontWeight.SemiBold))
                Fitting(least = Dp.Unspecified)
            }
        }

        fun width(column: String): Dp = onNodeWithTag(header(column)).getUnclippedBoundsInRoot().width
        assertClose(widest + FIT_PADDING * 2, width("name"), "the names' column")
        assertClose(heading + FIT_ARROW + FIT_PADDING * 2, width("city"), "the city's column")
        assertClose(FIT_TABLE - width("name") - width("city"), width("note"), "the column that shares")
        assertEquals(1, onAllNodesWithText("Grace").fetchSemanticsNodes().size, "Grace, as a screen reader reads")
    }

    /**
     * A header has its room in both its types, whichever is the wider: the column keeps its width as the rows come into
     * its order and go out of it, and its name is never cut.
     */
    @Test
    fun a_column_that_fits_its_content_has_room_for_its_header_in_both_its_types() = runComposeUiTest {
        var small = 0.dp
        var large = 0.dp
        var sort by mutableStateOf(emptyList<DataTableSort>())
        var sortedType by mutableStateOf(TextStyle(fontSize = 10.sp))
        setContent {
            TestTheme {
                val measurer = rememberTextMeasurer()
                val density = LocalDensity.current
                val type = PantrixTheme.typography.label.copy(fontWeight = FontWeight.SemiBold)

                fun width(style: TextStyle): Dp =
                    with(density) { measurer.measure(LONG_HEADER, style).size.width.toDp() }
                small = width(type)
                large = width(type.copy(fontSize = 20.sp))
                Fitting(sort = sort, sortedType = sortedType)
            }
        }

        fun assertWide(
            name: Dp,
            what: String
        ) {
            waitForIdle()
            val column = onNodeWithTag(header("city")).getUnclippedBoundsInRoot().width
            assertClose(name + FIT_ARROW + FIT_PADDING * 2, column, what)
        }
        assertWide(small, "a sorting type smaller than the others', in no order")
        sort = listOf(DataTableSort("city"))
        assertWide(small, "and in the column's order")
        sortedType = TextStyle(fontSize = 20.sp)
        assertWide(large, "a sorting type larger than the others', in the column's order")
        sort = emptyList()
        assertWide(large, "and in no order")
    }

    /** Where the rows can be in the order of several columns, a header has room for its place in the order too. */
    @Test
    fun a_column_that_fits_its_content_has_room_for_its_place_in_the_order() = runComposeUiTest {
        var several by mutableStateOf(false)
        var place = 0.dp
        setContent {
            TestTheme {
                val measurer = rememberTextMeasurer()
                val type = PantrixTheme.typography.footnote
                place = with(LocalDensity.current) { measurer.measure("2", type).size.width.toDp() }
                Fitting(several = several)
            }
        }

        fun width(): Dp = onNodeWithTag(header("city")).getUnclippedBoundsInRoot().width
        val alone = width()
        several = true
        waitForIdle()
        assertClose(alone + place, width(), "the header with the number after its arrow")
    }

    /** A column that fits its content is no narrower than the least width it names. */
    @Test
    fun a_column_that_fits_its_content_keeps_its_least_width() = runComposeUiTest {
        setContent { TestTheme { Fitting(least = FIT_LEAST) } }

        assertClose(FIT_LEAST, onNodeWithTag(header("name")).getUnclippedBoundsInRoot().width, "the names' column")
    }

    /**
     * The widths the columns were set to are the state's, where a screen reads them, writes its own and gives every
     * column its width back.
     */
    @Test
    fun a_screen_reads_and_writes_the_widths_of_the_columns() = runComposeUiTest {
        val state = DataTableState()
        setContent { TestTheme { Resizable(state) } }

        fun width(column: String): Dp = onNodeWithTag(header(column)).getUnclippedBoundsInRoot().width
        assertEquals(emptyMap(), state.columnWidths)
        widen(resize("name"), by = 60.dp)
        assertEquals(setOf("name"), state.columnWidths.keys)
        val dragged = state.columnWidths.getValue("name")
        assertTrue(abs((dragged - 260.dp).value) <= SLOP, "set 60dp wider, the state says $dragged")
        assertClose(dragged, width("name"), "the column, as wide as the state says")
        runOnIdle { state.columnWidths = mapOf("name" to 300.dp) }
        waitForIdle()
        assertClose(300.dp, width("name"), "the width a screen wrote")
        assertClose(340.dp, width("city"), "the other takes the rest")
        // A column that cannot be resized is given a width all the same: the widths are the screen's to write.
        runOnIdle { state.columnWidths = mapOf("city" to 150.dp) }
        waitForIdle()
        assertClose(200.dp, width("name"), "a column that is no longer named has its own width back")
        assertClose(150.dp, width("city"), "and one that was never dragged has the width it is given")
        runOnIdle { state.columnWidths = emptyMap() }
        waitForIdle()
        assertClose(200.dp, width("name"), "as the table makes it")
        assertClose(440.dp, width("city"), "as the table makes it")
        // A width that is set goes on from the width that was written.
        runOnIdle { state.columnWidths = mapOf("name" to 120.dp) }
        waitForIdle()
        widen(resize("name"), by = 60.dp)
        assertTrue(abs((width("name") - 180.dp).value) <= SLOP, "from 120dp, set 60dp wider: ${width("name")}")
    }

    /** A width that was set is kept while the table is a list, and is there when it is a table again. */
    @Test
    fun the_widths_are_kept_while_the_table_is_a_list() = runComposeUiTest {
        var layout by mutableStateOf(DataTableLayout.Table)
        setContent { TestTheme { Resizable(layout = layout) } }
        widen(resize("name"), by = 60.dp)
        val dragged = onNodeWithTag(header("name")).getUnclippedBoundsInRoot().width
        assertTrue(abs((dragged - 260.dp).value) <= SLOP, "set to $dragged")
        layout = DataTableLayout.List
        waitForIdle()
        onNodeWithTag(resize("name")).assertDoesNotExist()
        layout = DataTableLayout.Table
        waitForIdle()
        assertClose(dragged, onNodeWithTag(header("name")).getUnclippedBoundsInRoot().width, "back as a table")
    }

    /**
     * How far the columns are scrolled is the state's, where a screen reads it and scrolls them: by a distance, and
     * to a column, which is brought into view by the shorter way and no further.
     */
    @Test
    fun a_screen_scrolls_the_columns_and_reads_how_far_they_are() = runComposeUiTest {
        val state = DataTableState()
        setContent { TestTheme { Wide(state = state) } }
        // Four columns of 200dp in the 300dp the two pinned ones leave.
        assertEquals(0f, state.columnScroll)
        assertPixels(px(500.dp), state.columnScrollRange, "how far they can go")
        assertPixels(px(100.dp), state.scrollColumnsBy(px(100.dp)), "how far they went")
        waitForIdle()
        assertPixels(px(100.dp), state.columnScroll, "how far they are")
        assertPixels(px(100.dp), scrolled(), "what the table says")
        assertPixels(px(-100.dp), state.scrollColumnsBy(px(-900.dp)), "back, no further than their start")
        assertEquals(0f, state.columnScroll)
        assertPixels(px(500.dp), state.scrollColumnsBy(px(900.dp)), "on, no further than their end")
        assertPixels(state.columnScrollRange, state.columnScroll, "at their end")
        state.scrollColumnsBy(-state.columnScrollRange)
        // The third column stands 200dp to 400dp along: its end is brought to the window's, 300dp along.
        state.scrollToColumn("b")
        waitForIdle()
        assertPixels(px(100.dp), state.columnScroll, "the third column, by its end")
        val third = onNodeWithTag(header("b")).fetchSemanticsNode().boundsInRoot
        assertPixels(px(420.dp), third.right, "at the window's end")
        state.scrollToColumn("b")
        assertPixels(px(100.dp), state.columnScroll, "a column that is in view stays")
        state.scrollToColumn("d")
        assertPixels(px(500.dp), state.columnScroll, "the last column")
        // Back to one that is past the window's start: its start is brought to the window's.
        state.scrollToColumn("b")
        assertPixels(px(200.dp), state.columnScroll, "the third column, by its start")
        state.scrollToColumn("a")
        assertEquals(0f, state.columnScroll, "the first column")
        // A pinned column is in view wherever the others are, and a column the table has not is nowhere.
        state.scrollColumnsBy(px(50.dp))
        state.scrollToColumn("name")
        state.scrollToColumn("open")
        state.scrollToColumn("nothing")
        assertPixels(px(50.dp), state.columnScroll, "nothing to scroll to")
    }

    /** The two that move with a motion end where the two that jump do. */
    @Test
    fun a_screen_scrolls_the_columns_with_a_motion() = runComposeUiTest {
        val state = DataTableState()
        lateinit var scope: CoroutineScope
        setContent {
            TestTheme {
                scope = rememberCoroutineScope()
                Wide(state = state)
            }
        }
        runOnIdle { scope.launch { state.animateScrollToColumn("d") } }
        waitForIdle()
        assertPixels(px(500.dp), state.columnScroll, "to the last column")
        runOnIdle { scope.launch { state.animateScrollColumnsBy(px(-150.dp)) } }
        waitForIdle()
        assertPixels(px(350.dp), state.columnScroll, "and 150dp back")
        runOnIdle { scope.launch { state.animateScrollToColumn("a") } }
        waitForIdle()
        assertEquals(0f, state.columnScroll, "to the first")
    }

    /** A state that scrolls nothing yet answers nothing: a table that is not laid out has no column to go to. */
    @Test
    fun a_state_no_table_has_shown_scrolls_nothing() = runComposeUiTest {
        val state = DataTableState()
        assertEquals(0f, state.columnScroll)
        assertEquals(0f, state.columnScrollRange)
        assertEquals(0f, state.scrollColumnsBy(100f))
        state.scrollToColumn("a")
        assertEquals(0f, state.columnScroll)
        assertEquals(emptyMap(), state.columnWidths)
    }

    /**
     * A state that is saved comes back with the widths its columns were given and as far along as they were, around
     * the same list. Columns that were further along than a narrower table lets them go come back inside it.
     */
    @Test
    fun a_saved_state_comes_back_with_its_widths_and_its_scroll() {
        val list = LazyListState()
        val state = DataTableState(list)
        assertSame(list, state.listState)
        state.columnWidths = mapOf("name" to 212.5.dp, "city" to 96.dp)
        val wide = tableGeometry(listOf(asked("a", 400), asked("b", 400)), viewport = 300, controls = 0)
        state.shows(wide)
        state.scroll.moveBy(120f)
        val saver = DataTableState.saver(list)
        val saved = checkNotNull(with(saver) { SaverScope { true }.save(state) })
        val restored = checkNotNull(saver.restore(saved))
        assertSame(list, restored.listState)
        assertEquals(mapOf("name" to 212.5.dp, "city" to 96.dp), restored.columnWidths)
        assertEquals(120f, restored.columnScroll)
        // What is saved is what a platform can keep: numbers and texts in a list.
        assertEquals(listOf<Any>(120f, "name", 212.5f, "city", 96f), saved)
        restored.shows(tableGeometry(listOf(asked("a", 400)), viewport = 350, controls = 0))
        assertEquals(50f, restored.columnScroll, "no further than the table lets them go")
        // A state nothing was done to comes back as one.
        val untouched = DataTableState(list)
        val again = checkNotNull(saver.restore(checkNotNull(with(saver) { SaverScope { true }.save(untouched) })))
        assertEquals(emptyMap(), again.columnWidths)
        assertEquals(0f, again.columnScroll)
    }

    /** The state a table makes for itself is kept over what a saved state is kept over: here, a visit away. */
    @Test
    fun a_table_s_own_state_comes_back_when_the_table_does() = runComposeUiTest {
        var shown by mutableStateOf(true)
        val states = mutableListOf<DataTableState>()
        setContent {
            TestTheme {
                val holder = rememberSaveableStateHolder()
                if (shown) {
                    holder.SaveableStateProvider("table") {
                        val state = rememberDataTableState()
                        if (states.lastOrNull() !== state) states += state
                        Resizable(state)
                    }
                }
            }
        }
        widen(resize("name"), by = 60.dp)
        val dragged = states.single().columnWidths.getValue("name")
        shown = false
        waitForIdle()
        onNodeWithTag(TABLE).assertDoesNotExist()
        shown = true
        waitForIdle()
        assertEquals(2, states.size, "the table came back with the state it had")
        assertEquals(mapOf("name" to dragged), states.last().columnWidths)
        assertClose(dragged, onNodeWithTag(header("name")).getUnclippedBoundsInRoot().width, "as it was set")
    }

    /**
     * No two columns of a table have one key, and rows that are chosen or opened are told apart by their keys: a
     * table given neither refuses to be composed, with the words that say which.
     */
    @Test
    fun a_table_refuses_columns_that_share_a_key_and_rows_it_cannot_tell_apart() {
        val twice = listOf(COLUMNS.first(), COLUMNS.first())
        val shared = assertFailsWith<IllegalArgumentException> {
            composedBare { PantrixDataTable(rows = PEOPLE, columns = twice) }
        }
        assertTrue("name" in shared.message.orEmpty(), "it names the key: ${shared.message}")
        val chosen = assertFailsWith<IllegalArgumentException> {
            composedBare { PantrixDataTable(rows = PEOPLE, columns = COLUMNS, onSelectionChange = {}) }
        }
        assertTrue("rowKey" in chosen.message.orEmpty(), "it says what to give: ${chosen.message}")
        assertFailsWith<IllegalArgumentException> {
            composedBare { PantrixDataTable(rows = PEOPLE, columns = COLUMNS, rowDetail = {}) }
        }
        assertFailsWith<IllegalArgumentException> {
            composedBare { PantrixDataTable(rows = PEOPLE + PEOPLE, columns = COLUMNS, rowKey = { it.id }) }
        }
    }

    /**
     * A cell that asked to be brought into view and was taken out of the table before the answer came is asked
     * nothing more: what scrolls the page goes on without it.
     */
    @Test
    fun a_cell_that_asked_to_be_seen_and_went_away_is_asked_nothing_more() = runComposeUiTest {
        val requester = BringIntoViewRequester()
        var there by mutableStateOf(true)
        lateinit var scope: CoroutineScope
        val page = ScrollState(0)
        setContent {
            TestTheme {
                scope = rememberCoroutineScope()
                val columns = listOf(
                    DataTableColumn.text<Person>(key = "name", header = "Name", width = 600.dp) { it.name },
                    DataTableColumn(key = "far", header = "Far", width = 200.dp) {
                        if (there && it.id == "ada") Box(Modifier.size(20.dp).bringIntoViewRequester(requester))
                    }
                )
                Box(Modifier.width(300.dp).horizontalScroll(page)) {
                    People(columns = columns, width = 800.dp, layout = DataTableLayout.Table)
                }
            }
        }
        mainClock.autoAdvance = false
        runOnIdle { scope.launch { requester.bringIntoView(Rect(0f, 0f, 20f, 20f)) } }
        advanceTimeByFrame()
        advanceTimeByFrame()
        assertTrue(page.value > 0, "the page is on its way to the cell")
        there = false
        advanceTimeBy(A_SECOND)
        mainClock.autoAdvance = true
        waitForIdle()
        onNodeWithTag(TABLE).assertExists()
        onNodeWithTag(cell("ada", "name"), useUnmergedTree = true).assertExists()
    }

    /**
     * Where nothing bounds its width, in a row that scrolls sideways, a table is as wide as its columns need at the
     * least, and its rows show their cells.
     */
    @Test
    fun in_a_row_that_scrolls_sideways_a_table_is_as_wide_as_its_columns_need() = runComposeUiTest {
        setContent {
            TestTheme {
                Row(Modifier.horizontalScroll(rememberScrollState())) {
                    PantrixDataTable(
                        rows = PEOPLE,
                        columns = COLUMNS,
                        rowKey = { it.id },
                        layout = DataTableLayout.Table,
                        tagKey = "people"
                    )
                }
            }
        }
        val table = onNodeWithTag(TABLE).fetchSemanticsNode().size
        assertTrue(table.width in 1 until UNBOUNDED_GUARD, "the table's width: ${table.width}")
        onNodeWithTag(cell("ada", "name"), useUnmergedTree = true).assertExists()
    }

    /**
     * A table of plain values holds nothing to take the focus, and a keyboard scrolls it all the same: while a
     * keyboard leads, the rows' window is a stop while there are rows out of view. There the arrows go by a row,
     * Page Down and Page Up by a window of rows, and End and Home to the last row and the first.
     */
    @Test
    fun a_keyboard_scrolls_the_rows_of_a_table_that_holds_nothing_to_focus() = runComposeUiTest {
        val state = DataTableState()
        setKeyboardContent {
            TestTheme {
                People(modifier = Modifier.height(200.dp), rows = people(60), state = state)
            }
        }
        val list = state.listState

        fun press(key: Key) {
            onNodeWithTag(WINDOW).performKeyInput { pressKey(key) }
            waitForIdle()
        }
        onNodeWithTag(WINDOW).requestFocus()
        onNodeWithTag(WINDOW).assertIsFocused()
        press(Key.DirectionDown)
        assertEquals(1 to 0, list.firstVisibleItemIndex to list.firstVisibleItemScrollOffset, "one row down")
        press(Key.DirectionUp)
        assertEquals(0 to 0, list.firstVisibleItemIndex to list.firstVisibleItemScrollOffset, "and back")
        // A window of 144dp under a header of 56dp shows two rows of 52dp and a part of the third.
        press(Key.PageDown)
        assertEquals(2, list.firstVisibleItemIndex, "a window of rows down")
        assertPixels(px(40.dp), list.firstVisibleItemScrollOffset.toFloat(), "and what is left of a window")
        press(Key.PageUp)
        assertEquals(0 to 0, list.firstVisibleItemIndex to list.firstVisibleItemScrollOffset, "a window back")
        press(Key.MoveEnd)
        onNodeWithTag(row("p59")).assertIsDisplayed()
        assertTrue(!list.canScrollForward, "at the last row")
        press(Key.MoveHome)
        onNodeWithTag(row("p0")).assertIsDisplayed()
        assertEquals(0 to 0, list.firstVisibleItemIndex to list.firstVisibleItemScrollOffset, "at the first row")
        // Up at the first row has nowhere to go: the rows stay, and the key is the table's to move the focus by.
        press(Key.DirectionUp)
        press(Key.PageUp)
        press(Key.MoveHome)
        assertEquals(0 to 0, list.firstVisibleItemIndex to list.firstVisibleItemScrollOffset, "still at the first")
    }

    /** With the focus on the rows' window the arrows along the row scroll the columns, by a step of 80dp. */
    @Test
    fun a_keyboard_scrolls_the_columns_from_the_rows_window() = runComposeUiTest {
        var direction by mutableStateOf(LayoutDirection.Ltr)
        val state = DataTableState()
        setKeyboardContent {
            TestTheme {
                CompositionLocalProvider(LocalLayoutDirection provides direction) { Wide(state = state) }
            }
        }

        fun press(key: Key) {
            onNodeWithTag(WINDOW).performKeyInput { pressKey(key) }
            waitForIdle()
        }
        onNodeWithTag(WINDOW).requestFocus()
        press(Key.DirectionRight)
        assertPixels(px(80.dp), state.columnScroll, "a step along")
        press(Key.DirectionRight)
        assertPixels(px(160.dp), state.columnScroll, "two steps")
        press(Key.DirectionLeft)
        assertPixels(px(80.dp), state.columnScroll, "and one back")
        press(Key.DirectionLeft)
        press(Key.DirectionLeft)
        assertEquals(0f, state.columnScroll, "no further than their start")
        // Read from the right the columns start at the right, and it is the left arrow that goes on from there.
        direction = LayoutDirection.Rtl
        waitForIdle()
        onNodeWithTag(WINDOW).requestFocus()
        press(Key.DirectionRight)
        assertEquals(0f, state.columnScroll, "the right arrow, back towards a start they are at")
        press(Key.DirectionLeft)
        assertPixels(px(80.dp), state.columnScroll, "the left arrow, a step along")
        press(Key.DirectionRight)
        assertEquals(0f, state.columnScroll, "the right arrow, back")
    }

    /**
     * The rows' window is a stop only while there is something to scroll and only while a keyboard leads: a table
     * that shows all it has needs none, and under a finger TalkBack walks the cells themselves.
     */
    @Test
    fun the_rows_window_is_a_stop_only_while_a_keyboard_leads_and_something_scrolls() = runComposeUiTest {
        var rows by mutableStateOf(people(60))
        setKeyboardContent {
            TestTheme { People(modifier = Modifier.height(200.dp), rows = rows) }
        }
        onNodeWithTag(WINDOW).assertExists()
        rows = people(2)
        waitForIdle()
        onNodeWithTag(WINDOW).assertDoesNotExist()
        rows = people(60)
        waitForIdle()
        onNodeWithTag(WINDOW).assertExists()
    }

    @Test
    fun the_rows_window_is_no_stop_under_a_finger() = runComposeUiTest {
        setContent { TestTheme { People(modifier = Modifier.height(200.dp), rows = people(60)) } }
        onNodeWithTag(WINDOW).assertDoesNotExist()
        onNodeWithTag(row("p0")).assertIsDisplayed()
    }

    /**
     * The rows' window scrolls as a key goes down, once for a press, and keeps no key that is not its own: Tab goes
     * on from it to what stands after the rows.
     */
    @Test
    fun the_rows_window_scrolls_as_a_key_goes_down_and_lets_tab_go_on() = runComposeUiTest {
        val state = DataTableState()
        setKeyboardContent {
            TestTheme {
                People(
                    modifier = Modifier.height(240.dp),
                    rows = people(60),
                    footer = { PantrixButton(text = "After", onClick = {}, tagKey = "after") },
                    state = state
                )
            }
        }
        val list = state.listState
        onNodeWithTag(WINDOW).requestFocus()
        onNodeWithTag(WINDOW).performKeyInput { keyDown(Key.DirectionDown) }
        waitForIdle()
        assertEquals(1, list.firstVisibleItemIndex, "as the key goes down")
        onNodeWithTag(WINDOW).performKeyInput { keyUp(Key.DirectionDown) }
        waitForIdle()
        assertEquals(1, list.firstVisibleItemIndex, "and not again as it comes up")
        onNodeWithTag(WINDOW).performKeyInput { pressKey(Key.Tab) }
        waitForIdle()
        onNodeWithTag("Button_after").assertIsFocused()
        assertEquals(1, list.firstVisibleItemIndex, "Tab scrolls nothing")
    }

    /**
     * An arrow that has nowhere to scroll to is not the window's: at the columns' start the arrow back, and at
     * their end the arrow on, is left to the table and to what stands around it.
     */
    @Test
    fun an_arrow_with_nowhere_to_scroll_is_left_to_what_stands_around() = runComposeUiTest {
        val state = DataTableState()
        val passed = mutableListOf<Key>()
        setKeyboardContent {
            TestTheme {
                Box(
                    Modifier.onKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown) passed += event.key
                        false
                    }
                ) { Wide(state = state) }
            }
        }

        fun press(key: Key) {
            onNodeWithTag(WINDOW).performKeyInput { pressKey(key) }
            waitForIdle()
        }
        onNodeWithTag(WINDOW).requestFocus()
        press(Key.DirectionLeft)
        assertEquals(listOf(Key.DirectionLeft), passed, "at the columns' start, the arrow back")
        press(Key.DirectionRight)
        assertEquals(listOf(Key.DirectionLeft), passed, "an arrow that scrolls is the window's own")
        state.scrollColumnsBy(state.columnScrollRange)
        waitForIdle()
        press(Key.DirectionRight)
        assertEquals(listOf(Key.DirectionLeft, Key.DirectionRight), passed, "at their end, the arrow on")
        press(Key.DirectionLeft)
        assertEquals(listOf(Key.DirectionLeft, Key.DirectionRight), passed, "and back from there scrolls")
    }

    /** What a row holds keeps its own keys: the window answers only while the focus is on the window itself. */
    @Test
    fun the_rows_window_leaves_the_keys_to_what_has_the_focus_inside_it() = runComposeUiTest {
        val state = DataTableState()
        setKeyboardContent {
            TestTheme {
                People(modifier = Modifier.height(200.dp), rows = people(60), onSelectionChange = {}, state = state)
            }
        }
        onNodeWithTag(select("p0")).requestFocus()
        onNodeWithTag(select("p0")).performKeyInput { pressKey(Key.MoveEnd) }
        waitForIdle()
        assertEquals(0, state.listState.firstVisibleItemIndex, "End on a box scrolled the rows")
        onNodeWithTag(row("p0")).assertIsDisplayed()
    }

    /**
     * A record of the list is laid out by the style's measures: its box half way down, its lines after the box and
     * before the chevron, a line's name before its value at its share of the width and on two lines at the most,
     * the lines 4dp apart, and the cell's room over and under them. What it opens starts under its lines.
     */
    @Test
    fun a_record_s_lines_are_laid_out_by_the_style_s_measures() = runComposeUiTest {
        var boxed by mutableStateOf(true)
        val long = "A name long enough to need more than two lines of the room it has"
        setContent {
            TestTheme {
                val columns = listOf(
                    DataTableColumn<Person>(key = "fill", header = long) {
                        Box(Modifier.fillMaxWidth().height(60.dp).testTag("fill_${it.id}"))
                    },
                    DataTableColumn.text(key = "city", header = "City") { it.city }
                )
                People(
                    columns = columns,
                    width = 320.dp,
                    rows = PEOPLE.take(1),
                    onSelectionChange = if (boxed) ({}) else null,
                    expanded = setOf("ada"),
                    onExpandedChange = {}
                ) { PantrixText("About ${it.name}") }
            }
        }
        // A box and a chevron of 48dp leave 224dp: a name has 38 of a hundred of that less the 16dp between the two.
        val record = onNodeWithTag(row("ada")).getUnclippedBoundsInRoot()
        val fill = onNodeWithTag("fill_ada", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val name = onNodeWithText(long, useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertClose(48.dp, name.left, "a name starts after the box")
        assertClose(79.04.dp, name.width, "a name's share of the line")
        assertClose(143.04.dp, fill.left, "a value after its name")
        assertClose(272.dp, fill.right, "a value ends where the chevron's room starts")
        assertEquals(2, onNodeWithText(long, useUnmergedTree = true).textLayout().lineCount, "a name's lines")
        assertClose(fill.top + fill.height / 2, name.top + name.height / 2, "a name half way down its line")
        assertClose(8.dp, fill.top - record.top, "the cell's room over the lines")
        val city = onNodeWithText("London", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertClose(fill.bottom + 4.dp, city.top, "the next line, 4dp under")
        assertClose(city.bottom + 8.dp, record.bottom, "the cell's room under the last line")
        val box = onNodeWithTag(select("ada")).getUnclippedBoundsInRoot()
        assertClose(record.top + record.height / 2, box.top + box.height / 2, "the box half way down the record")
        assertClose(64.dp, onNodeWithText("About Ada").getUnclippedBoundsInRoot().left, "what it opens, after the box")
        boxed = false
        waitForIdle()
        assertClose(16.dp, onNodeWithText(long, useUnmergedTree = true).getUnclippedBoundsInRoot().left, "no box")
        assertClose(
            272.dp,
            onNodeWithTag("fill_ada", useUnmergedTree = true).getUnclippedBoundsInRoot().right,
            "the chevron still at its end"
        )
        assertClose(16.dp, onNodeWithText("About Ada").getUnclippedBoundsInRoot().left, "what it opens, at the start")
    }

    /** A record of one short line is as tall as a row, and one that ends in no chevron has a cell's room there. */
    @Test
    fun a_record_is_no_lower_than_a_row_and_keeps_a_cell_s_room_at_its_end() = runComposeUiTest {
        setContent {
            TestTheme {
                val columns = listOf(
                    DataTableColumn<Person>(key = "fill", header = "Fill") {
                        Box(Modifier.fillMaxWidth().height(20.dp).testTag("fill_${it.id}"))
                    }
                )
                People(columns = columns, width = 320.dp)
            }
        }
        assertClose(52.dp, onNodeWithTag(row("ada")).getUnclippedBoundsInRoot().height, "one line, in a row's height")
        assertClose(
            304.dp,
            onNodeWithTag("fill_ada", useUnmergedTree = true).getUnclippedBoundsInRoot().right,
            "16dp before the list's end"
        )
        assertClose(52.dp, onNodeWithTag(row("grace")).getUnclippedBoundsInRoot().top, "the next record under it")
    }

    /**
     * The strip over the list is there for a box alone and for an order alone, and not where the list has neither.
     * It is as tall as a header, and the box stands half way down it.
     */
    @Test
    fun the_strip_over_the_list_is_there_for_a_box_or_an_order_alone() = runComposeUiTest {
        var chooses by mutableStateOf(true)
        var sorts by mutableStateOf(false)
        setContent {
            TestTheme {
                People(
                    width = 320.dp,
                    onSelectionChange = if (chooses) ({}) else null,
                    onSortChange = if (sorts) ({}) else null
                )
            }
        }
        onNodeWithTag(SELECT_ALL).assertExists()
        onNodeWithTag(header("name")).assertDoesNotExist()
        sorts = true
        waitForIdle()
        val box = onNodeWithTag(SELECT_ALL).getUnclippedBoundsInRoot()
        assertClose(28.dp, box.top + box.height / 2, "the box, half way down a strip as tall as a header")
        assertClose(56.dp, onNodeWithTag(row("ada")).getUnclippedBoundsInRoot().top, "the first record under the strip")
        chooses = false
        waitForIdle()
        onNodeWithTag(SELECT_ALL).assertDoesNotExist()
        onNodeWithTag(header("name")).assertExists()
        assertClose(56.dp, onNodeWithTag(row("ada")).getUnclippedBoundsInRoot().top, "under a strip of names alone")
        sorts = false
        waitForIdle()
        onNodeWithTag(header("name")).assertDoesNotExist()
        assertClose(0.dp, onNodeWithTag(row("ada")).getUnclippedBoundsInRoot().top, "no strip: the list starts at once")
    }

    /**
     * Over the list a name is as wide as it is written, with a cell's room at its sides, and keeps no place for an
     * arrow. The arrow is there while the records are in the column's order, after the name whichever way the column
     * is aligned, and the name is that much wider for it.
     */
    @Test
    fun over_the_list_a_name_has_its_arrow_after_it_and_only_while_its_column_is_in_the_order() = runComposeUiTest {
        var sort by mutableStateOf(emptyList<DataTableSort>())
        setContent { TestTheme { People(width = 360.dp, sort = sort, onSortChange = {}) } }

        fun name(key: String) = onNodeWithTag(header(key)).getUnclippedBoundsInRoot()

        fun written(
            key: String,
            text: String
        ) = onNode(hasText(text) and hasAnyAncestor(hasTestTag(header(key))), useUnmergedTree = true)
            .getUnclippedBoundsInRoot()
        val bare = name("age").width
        assertClose(written("age", "Age").width + 32.dp, bare, "what is written, and a cell's room at its sides")
        assertClose(name("city").right, name("age").left, "the names stand side by side")
        sort = listOf(DataTableSort("age"))
        waitForIdle()
        // A gap of 4dp and an arrow of 16dp, the scale's md, after the name of a column that ends at its end as after
        // any other.
        assertClose(bare + 20.dp, name("age").width, "the name with its arrow")
        assertClose(name("age").left + 16.dp, written("age", "Age").left, "the arrow stands after the name")
        sort = listOf(DataTableSort("name"))
        waitForIdle()
        assertClose(bare, name("age").width, "the name out of the order again")
        assertClose(name("name").left + 16.dp, written("name", "Name").left, "after a name that starts at its start")
        assertClose(name("name").right, name("city").left, "the next name stands after the arrow")
    }

    /**
     * A strip whose names do not fit opens with the name of the column the records are ordered by in view, however
     * far along it stands, and no further along than that takes: the name ends where the strip does. It is the first
     * column of the order that has a name in the strip: an order may start with a column the list does not sort by.
     */
    @Test
    fun the_strip_opens_with_the_name_of_the_order_in_view() = runComposeUiTest {
        setContent {
            TestTheme {
                People(
                    width = 320.dp,
                    columns = MANY,
                    sort = listOf(DataTableSort("elsewhere"), DataTableSort("fifth")),
                    onSortChange = {}
                )
            }
        }
        onNodeWithTag(header("fifth")).assertIsDisplayed()
        assertClose(320.dp, onNodeWithTag(header("fifth")).getUnclippedBoundsInRoot().right, "the name's end")
        onNodeWithTag(header("first")).assertIsNotDisplayed()
        assertPixels(scrollRange(), scrolled(), "the strip, at its end")
    }

    /**
     * A mouse whose wheel turns up and down alone reaches the names that do not fit by the thumb along the strip's
     * foot, and a press on it presses no name. Names that fit have no thumb there.
     */
    @Test
    fun a_mouse_drags_the_strip_s_thumb_to_the_names_that_do_not_fit() = runComposeUiTest {
        val asked = mutableListOf<List<DataTableSort>>()
        setContent {
            TestTheme {
                People(width = 320.dp, columns = MANY, onSortChange = { asked.add(it) })
            }
        }
        onNodeWithTag(header("fifth")).assertIsNotDisplayed()
        val foot = onNodeWithTag(header("first")).getUnclippedBoundsInRoot().bottom
        onNodeWithTag(TABLE).performMouseInput {
            moveTo(Offset(THUMB_IN_PX, foot.toPx() - THUMB_IN_PX))
            press()
            moveBy(Offset(width.toFloat(), 0f))
            release()
        }
        waitForIdle()
        assertPixels(scrollRange(), scrolled(), "the strip, at its end")
        onNodeWithTag(header("fifth")).assertIsDisplayed()
        assertEquals(emptyList(), asked, "the press on the thumb ordered the records")
    }

    /**
     * A column that is not in the list has no name over it though it sorts: a list is not ordered by what it does
     * not show. In the table its header is the button it was. A list whose only column that sorts is out of it has
     * no strip at all.
     */
    @Test
    fun a_column_that_is_not_in_the_list_has_no_name_over_it() = runComposeUiTest {
        var layout by mutableStateOf(DataTableLayout.List)
        var named by mutableStateOf(true)
        setContent {
            TestTheme {
                val columns = listOf(
                    DataTableColumn.text<Person>(key = "name", header = "Name", sortable = named) { it.name },
                    DataTableColumn.text(key = "city", header = "City", sortable = true, showInList = false) { it.city }
                )
                People(columns = columns, layout = layout, sort = listOf(DataTableSort("city")), onSortChange = {})
            }
        }
        onNodeWithTag(header("name")).assertHasClickAction()
        onNodeWithTag(header("city")).assertDoesNotExist()
        assertClose(56.dp, onNodeWithTag(row("ada")).getUnclippedBoundsInRoot().top, "the first record under the strip")
        named = false
        waitForIdle()
        onNodeWithTag(header("name")).assertDoesNotExist()
        assertClose(0.dp, onNodeWithTag(row("ada")).getUnclippedBoundsInRoot().top, "no name: no strip")
        layout = DataTableLayout.Table
        waitForIdle()
        onNodeWithTag(header("city")).assertHasClickAction().assert(says("Sorted ascending"))
    }

    /**
     * A strip that has no room yet, as one in a pane that opens from no width, answers the order when it is given
     * its room: the name is in view then, and the names have not gone past it.
     */
    @Test
    fun a_strip_of_no_width_shows_the_name_of_the_order_once_it_has_room() = runComposeUiTest {
        var width by mutableStateOf(48.dp)
        setContent {
            TestTheme {
                People(
                    width = width,
                    columns = MANY,
                    sort = listOf(DataTableSort("third")),
                    onSortChange = {},
                    onSelectionChange = {}
                )
            }
        }
        width = 320.dp
        waitForIdle()
        val name = onNodeWithTag(header("third")).getUnclippedBoundsInRoot()
        assertTrue(name.left >= 47.5.dp && name.right <= 320.5.dp, "the name of the order is out of the strip: $name")
    }

    /** Names that fit the strip are not scrolled, and the strip offers no scrolling. */
    @Test
    fun a_strip_whose_names_fit_does_not_scroll() = runComposeUiTest {
        setContent {
            TestTheme { People(width = 360.dp, sort = listOf(DataTableSort("age")), onSortChange = {}) }
        }
        assertClose(0.dp, onNodeWithTag(header("name")).getUnclippedBoundsInRoot().left, "the first name")
        onAllNodes(SCROLLS).assertCountEquals(0)
    }

    /**
     * A column that comes into the order, or is turned round in it, has its name brought into the strip, by the
     * shorter way and no further. A column that leaves the order moves nothing: the eye is on the name it pressed.
     */
    @Test
    fun a_name_that_comes_into_the_order_is_brought_into_view_and_one_that_leaves_moves_nothing() = runComposeUiTest {
        var sort by mutableStateOf(listOf(DataTableSort("first")))
        setContent { TestTheme { People(width = 320.dp, columns = MANY, sort = sort, onSortChange = {}) } }

        fun name(key: String) = onNodeWithTag(header(key)).getUnclippedBoundsInRoot()
        assertEquals(0f, scrolled(), "the names at rest")
        sort = listOf(DataTableSort("fifth"))
        waitForIdle()
        assertClose(320.dp, name("fifth").right, "a name past the strip's end comes to its end")
        sort = listOf(DataTableSort("second"))
        waitForIdle()
        assertClose(0.dp, name("second").left, "a name before its start comes to its start")
        val there = scrolled()
        sort = listOf(DataTableSort("second"), DataTableSort("third"))
        waitForIdle()
        assertEquals(there, scrolled(), "a name that is in view already moved the strip")
        // Dragged back to its start, the strip stays there when a column leaves the order...
        scrollBy((-2000).dp)
        sort = listOf(DataTableSort("third"))
        waitForIdle()
        assertEquals(0f, scrolled(), "a column that left the order moved the strip")
        // ...and goes to a column that is turned round.
        scrollBy(2000.dp)
        onNodeWithTag(header("first")).assertIsNotDisplayed()
        sort = listOf(DataTableSort("first", descending = true), DataTableSort("third"))
        waitForIdle()
        assertClose(0.dp, name("first").left, "the column that came in before the others")
        scrollBy(2000.dp)
        sort = listOf(DataTableSort("first"), DataTableSort("third"))
        waitForIdle()
        assertClose(0.dp, name("first").left, "the column that was turned round")
    }

    /**
     * A press on a name that is cut at the strip's end brings the whole of it into view with its arrow: the arrow is
     * what the press shows for itself.
     */
    @Test
    fun a_pressed_name_that_was_cut_at_the_strip_s_end_is_whole_with_its_arrow() = runComposeUiTest {
        var sort by mutableStateOf(emptyList<DataTableSort>())
        setContent {
            TestTheme { People(width = 320.dp, columns = MANY, sort = sort, onSortChange = { sort = it }) }
        }

        fun name(key: String) = onNodeWithTag(header(key)).getUnclippedBoundsInRoot()
        val cut = MANY.map { it.key }.first { name(it).right > 320.dp }
        assertTrue(name(cut).left < 320.dp, "no name is cut at the strip's end: the test needs one")
        onNodeWithTag(header(cut)).performTouchInput { click(Offset(1f, centerY)) }
        waitForIdle()
        assertEquals(listOf(DataTableSort(cut)), sort)
        assertClose(320.dp, name(cut).right, "the pressed name, whole")
    }

    /**
     * The box that chooses every record stays at the strip's start while the names scroll beside it: a name that
     * has passed under it is not drawn over it, and the focus brings a name back from there.
     */
    @Test
    fun the_box_stays_at_the_strip_s_start_while_the_names_scroll() = runComposeUiTest {
        setKeyboardContent {
            TestTheme {
                People(
                    width = 320.dp,
                    columns = MANY,
                    sort = listOf(DataTableSort("fifth")),
                    onSortChange = {},
                    onSelectionChange = {}
                )
            }
        }

        fun box() = onNodeWithTag(SELECT_ALL).getUnclippedBoundsInRoot()
        assertClose(24.dp, box().left + box().width / 2, "the box, in the middle of its room of 48dp")
        onNodeWithTag(SELECT_ALL).assertIsDisplayed()
        onNodeWithTag(header("fifth")).assertIsDisplayed()
        onNodeWithTag(header("first")).assertIsNotDisplayed()
        scrollBy((-2000).dp)
        assertClose(24.dp, box().left + box().width / 2, "the box, with the names at their start")
        assertClose(48.dp, onNodeWithTag(header("first")).getUnclippedBoundsInRoot().left, "the first name, after it")
        scrollBy(2000.dp)
        onNodeWithTag(header("first")).requestFocus()
        // The name glides back: a wait alone may end while it is still on its way.
        waitForIdle()
        advanceTimeBy(GLIDE_MILLIS)
        onNodeWithTag(header("first")).assertIsFocused().assertIsDisplayed()
        assertClose(48.dp, onNodeWithTag(header("first")).getUnclippedBoundsInRoot().left, "brought back by the focus")
    }

    /**
     * Read from the right the names start at the right, the box stays there, and the name of the order is brought
     * into the strip from the left.
     */
    @Test
    fun from_the_right_the_strip_shows_the_name_of_the_order_at_its_left_end() = runComposeUiTest {
        var sort by mutableStateOf(listOf(DataTableSort("fifth")))
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    People(width = 320.dp, columns = MANY, sort = sort, onSortChange = {}, onSelectionChange = {})
                }
            }
        }

        fun name(key: String) = onNodeWithTag(header(key)).getUnclippedBoundsInRoot()
        val box = onNodeWithTag(SELECT_ALL).getUnclippedBoundsInRoot()
        assertClose(296.dp, box.left + box.width / 2, "the box, at the right")
        onNodeWithTag(header("fifth")).assertIsDisplayed()
        assertClose(0.dp, name("fifth").left, "the last name ends at the strip's left end")
        onNodeWithTag(header("first")).assertIsNotDisplayed()
        sort = listOf(DataTableSort("first"))
        waitForIdle()
        assertClose(272.dp, name("first").right, "the first name starts at the box's side")
        assertEquals(0f, scrolled(), "the strip, at its start")
    }

    /**
     * What stands for no rows is as wide as the table and three rows tall, with the theme's words half way along
     * and half way down it, in the table's quiet colour.
     */
    @Test
    fun what_stands_for_no_rows_is_three_rows_tall_with_its_words_in_the_middle() = runComposeUiTest {
        var quiet = Color.Unspecified
        setContent {
            TestTheme {
                quiet = PantrixTheme.colors.textSecondary
                People(rows = emptyList())
            }
        }
        val place = onNodeWithTag(EMPTY).getUnclippedBoundsInRoot()
        assertClose(TABLE_WIDTH, place.width, "as wide as the table")
        assertClose(156.dp, place.height, "three rows of 52dp")
        val words = onNodeWithText("No rows").getUnclippedBoundsInRoot()
        assertClose(place.left + place.width / 2, words.left + words.width / 2, "half way along")
        assertClose(place.top + place.height / 2, words.top + words.height / 2, "half way down")
        val written = onNodeWithText("No rows", useUnmergedTree = true).textLayout().layoutInput.style.color
        assertEquals(quiet, written, "in the table's quiet colour")
    }

    /** A radio button that chooses a row is named by the row, as a checkbox is. */
    @Test
    fun a_radio_button_is_named_by_its_row() = runComposeUiTest {
        setContent {
            TestTheme {
                People(rowLabel = { it.name }, onSelectionChange = {}, selection = DataTableSelection.Single)
            }
        }
        onNodeWithTag(select("ada")).assertContentDescriptionEquals("Select Ada")
        onNodeWithTag(select("grace")).assertContentDescriptionEquals("Select Grace")
    }

    /**
     * The button that opens a row is as large as a finger needs, with its chevron in its middle. What a row opens has
     * the cell's room over it and a cell's side under it.
     */
    @Test
    fun the_chevron_s_button_is_as_large_as_a_finger_needs() = runComposeUiTest {
        setContent {
            TestTheme {
                People(expanded = setOf("ada"), onExpandedChange = {}) { PantrixText("About ${it.name}") }
            }
        }
        val finger = onNodeWithTag(toggle("ada")).getUnclippedBoundsInRoot()
        assertClose(48.dp, finger.width, "under a finger")
        assertClose(48.dp, finger.height, "under a finger")
        val about = onNodeWithTag(detail("ada")).getUnclippedBoundsInRoot()
        val words = onNodeWithText("About Ada").getUnclippedBoundsInRoot()
        assertClose(8.dp, words.top - about.top, "the cell's room over what a row opens")
        assertClose(16.dp, about.bottom - words.bottom, "a cell's side under it")
    }

    /** A list that is waiting for its records says so once: the blocks themselves say nothing. */
    @Test
    fun a_list_on_its_way_says_once_that_it_is_loading() = runComposeUiTest {
        setContent { TestTheme { People(width = 320.dp, loading = true) } }
        onAllNodes(hasContentDescription("Loading"), useUnmergedTree = true).assertCountEquals(1)
        onNodeWithTag(LOADING).assertContentDescriptionEquals("Loading")
    }

    /**
     * The box in the header stands over the boxes of the rows, wherever the chevron stands: the header keeps a
     * place for each box a row has, at the side the row has it.
     */
    @Test
    fun the_box_in_the_header_stands_over_the_boxes_of_the_rows() = runComposeUiTest {
        var style by mutableStateOf<DataTableStyle?>(null)
        setContent { TestTheme { People(onSelectionChange = {}, onExpandedChange = {}, style = style) { } } }

        fun middle(tag: String): Dp = onNodeWithTag(tag).getUnclippedBoundsInRoot().let { it.left + it.width / 2 }
        assertClose(24.dp, middle(SELECT_ALL), "with the chevron at the row's end")
        assertClose(middle(select("ada")), middle(SELECT_ALL), "over the rows' boxes")
        assertClose(48.dp, onNodeWithTag(header("name")).getUnclippedBoundsInRoot().left, "the first name after it")
        style = DataTableStyle(expander = DataTableExpander.Start)
        waitForIdle()
        assertClose(24.dp, middle(SELECT_ALL), "with the chevron at the row's start")
        assertClose(middle(select("ada")), middle(SELECT_ALL), "over the rows' boxes")
        assertClose(96.dp, onNodeWithTag(header("name")).getUnclippedBoundsInRoot().left, "the first name after both")
    }

    /**
     * The end of a header widens its column as an arrow goes down, keeps that arrow to itself, and lets every other
     * key go on: Tab is not held there.
     */
    @Test
    fun the_end_of_a_header_keeps_its_arrows_and_lets_every_other_key_go_on() = runComposeUiTest {
        val passed = mutableListOf<Key>()
        setKeyboardContent {
            TestTheme {
                Box(
                    Modifier.onKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown) passed += event.key
                        false
                    }
                ) { Resizable() }
            }
        }

        fun width(): Dp = onNodeWithTag(header("name")).getUnclippedBoundsInRoot().width
        onNodeWithTag(resize("name")).requestFocus()
        onNodeWithTag(resize("name")).performKeyInput { keyDown(Key.DirectionRight) }
        waitForIdle()
        assertClose(216.dp, width(), "as the arrow goes down")
        onNodeWithTag(resize("name")).performKeyInput { keyUp(Key.DirectionRight) }
        waitForIdle()
        assertClose(216.dp, width(), "and not again as it comes up")
        assertEquals(emptyList(), passed, "the arrow is the handle's own")
        onNodeWithTag(resize("name")).assertIsFocused()
        onNodeWithTag(resize("name")).performKeyInput { pressKey(Key.A) }
        waitForIdle()
        assertEquals(listOf(Key.A), passed, "another key goes on to what stands around")
        assertClose(216.dp, width(), "and changes no width")
    }

    /** The text under the node tagged [tag]: what a cell shows, a header's name. */
    private fun ComposeUiTest.assertShows(
        tag: String,
        text: String
    ) {
        onAllNodes(hasText(text) and hasAnyAncestor(hasTestTag(tag)), useUnmergedTree = true).assertCountEquals(1)
    }

    /** Sets the width at the header's end tagged [tag] [by] wider, as a screen reader sets it. */
    private fun ComposeUiTest.widen(
        tag: String,
        by: Dp
    ) {
        val now = onNodeWithTag(tag).fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo].current
        onNodeWithTag(tag).performSemanticsAction(SemanticsActions.SetProgress) { it(now + by.value) }
        waitForIdle()
    }

    private fun ComposeUiTest.scrollBy(distance: Dp) {
        onNode(SCROLLS).performSemanticsAction(SemanticsActions.ScrollBy) { assertTrue(it(px(distance), 0f)) }
        waitForIdle()
    }

    /** How far the columns are scrolled, and how far they can go, in pixels. */
    private fun ComposeUiTest.scrolled(): Float =
        onNode(SCROLLS).fetchSemanticsNode().config[SemanticsProperties.HorizontalScrollAxisRange].value()

    private fun ComposeUiTest.scrollRange(): Float =
        onNode(SCROLLS).fetchSemanticsNode().config[SemanticsProperties.HorizontalScrollAxisRange].maxValue()

    /** [dp] in the pixels of where the test runs. */
    private fun ComposeUiTest.px(dp: Dp): Float = with(density) { dp.toPx() }
}

private data class Person(
    val id: String,
    val name: String,
    val city: String,
    val age: Int
)

private val PEOPLE = listOf(
    Person("ada", "Ada", "London", 36),
    Person("grace", "Grace", "New York", 85),
    Person("alan", "Alan", "London", 41)
)

private fun people(count: Int): List<Person> = List(count) {
    Person("p$it", "Person $it", "City ${it % 7}", 20 + it % 50)
}

/** Two columns of text that sort by it, one of numbers that sorts by its own comparator, and one that does not sort. */
private val COLUMNS = listOf(
    DataTableColumn.text<Person>(key = "name", header = "Name", sortable = true) { it.name },
    DataTableColumn.text(key = "city", header = "City", sortable = true) { it.city },
    DataTableColumn.text(key = "age", header = "Age", alignment = Alignment.End, comparator = compareBy { it.age }) {
        "${it.age}"
    },
    DataTableColumn.text(key = "note", header = "Note") { "" }
)

/**
 * The kind of each column's values under its header: two that sort, one that does not, and one drawn its own way.
 */
private val TYPED = listOf(
    DataTableColumn.text<Person>(key = "name", header = "Name", sortable = true, subtitle = "text") { it.name },
    DataTableColumn<Person>(key = "city", header = "City", subtitle = "text") { PantrixText(text = it.city) },
    DataTableColumn.text(
        key = "age",
        header = "Age",
        alignment = Alignment.End,
        comparator = compareBy { it.age },
        subtitle = "number"
    ) { "${it.age}" },
    DataTableColumn.text(key = "note", header = "Note", subtitle = "text, null") { "" }
)

/**
 * Five columns that sort, whose names do not fit the strip over a list of 320dp. The last ends at its end, as a
 * column of numbers does.
 */
private val MANY = listOf("first", "second", "third", "fourth").map { key ->
    DataTableColumn.text<Person>(key = key, header = "The $key", sortable = true) { it.name }
} + DataTableColumn.text(key = "fifth", header = "The fifth", alignment = Alignment.End, sortable = true) { it.name }

/** The table the tests look at: three people in four columns, 640dp wide unless [width] says otherwise. */
@Composable
private fun People(
    modifier: Modifier = Modifier,
    rows: List<Person> = PEOPLE,
    columns: List<DataTableColumn<Person>> = COLUMNS,
    width: Dp = TABLE_WIDTH,
    rowLabel: ((Person) -> String)? = null,
    sort: List<DataTableSort> = emptyList(),
    onSortChange: ((List<DataTableSort>) -> Unit)? = null,
    multiSort: Boolean = false,
    selected: Set<String> = emptySet(),
    onSelectionChange: ((Set<String>) -> Unit)? = null,
    selection: DataTableSelection = DataTableSelection.Multiple,
    expanded: Set<String> = emptySet(),
    onExpandedChange: ((Set<String>) -> Unit)? = null,
    expansion: DataTableExpansion = DataTableExpansion.Multiple,
    onRowClick: ((Person) -> Unit)? = null,
    loading: Boolean = false,
    loadingRows: Int = 3,
    empty: (@Composable () -> Unit)? = null,
    toolbar: (@Composable () -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
    variant: DataTableVariant = DataTableVariant.Plain,
    layout: DataTableLayout = DataTableLayout.Auto,
    style: DataTableStyle? = null,
    rowEnabled: ((Person) -> Boolean)? = null,
    state: DataTableState? = null,
    rowQuiet: ((Person) -> Boolean)? = null,
    colors: DataTableColors? = null,
    rowDetail: (@Composable (Person) -> Unit)? = null
) {
    PantrixDataTable(
        rows = rows,
        columns = columns,
        modifier = modifier.width(width),
        rowKey = { it.id },
        rowLabel = rowLabel,
        rowEnabled = rowEnabled,
        sort = sort,
        onSortChange = onSortChange,
        multiSort = multiSort,
        selected = selected,
        onSelectionChange = onSelectionChange,
        selection = selection,
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        expansion = expansion,
        rowDetail = rowDetail,
        onRowClick = onRowClick,
        loading = loading,
        loadingRows = loadingRows,
        empty = empty,
        toolbar = toolbar,
        footer = footer,
        variant = variant,
        layout = layout,
        state = state ?: rememberDataTableState(),
        style = style,
        colors = colors,
        rowQuiet = rowQuiet,
        tagKey = "people"
    )
}

/**
 * A table whose columns do not fit: a name of 120dp pinned at the start, four columns of 200dp, the last of which
 * holds a button, and a column of 80dp pinned at the end, in 500dp unless [width] says otherwise.
 */
@Composable
private fun Wide(
    width: Dp = 500.dp,
    state: DataTableState? = null
) {
    val columns = listOf(
        DataTableColumn.text<Person>(key = "name", header = "Name", width = 120.dp, pin = DataTablePin.Start) {
            it.name
        },
        DataTableColumn.text(key = "a", header = "A", width = 200.dp) { it.city },
        DataTableColumn.text(key = "b", header = "B", width = 200.dp) { it.city },
        DataTableColumn.text(key = "c", header = "C", width = 200.dp) { "${it.age}" },
        DataTableColumn(key = "d", header = "D", width = 200.dp) {
            PantrixButton(text = "Press", onClick = {}, tagKey = "press_${it.id}")
        },
        DataTableColumn.text(key = "open", header = "Open", width = 80.dp, pin = DataTablePin.End) { "Open" }
    )
    People(columns = columns, width = width, layout = DataTableLayout.Table, state = state)
}

/**
 * A table with a name of 200dp whose header's end can be dragged, and a city that takes the rest and is no narrower
 * than 120dp: the name's own least is the style's.
 */
@Composable
private fun Resizable(
    state: DataTableState? = null,
    layout: DataTableLayout = DataTableLayout.Table
) {
    val columns = remember {
        listOf(
            DataTableColumn.text<Person>(key = "name", header = "Name", width = 200.dp, resizable = true) { it.name },
            DataTableColumn.text(key = "city", header = "City", minWidth = 120.dp) { it.city }
        )
    }
    People(columns = columns, layout = layout, state = state)
}

/** A column that keeps its least width, for a table laid out without a screen. */
private fun asked(
    key: String,
    width: Int
): ColumnAsk = ColumnAsk(key = key, fixed = width, min = width, weight = 1f, pin = DataTablePin.None)

/**
 * Composes [content] with nothing to draw it on, and hands back what it throws: a table checks what it is given
 * before it builds anything, and a refusal thrown there is caught alike on every platform.
 */
private fun composedBare(content: @Composable () -> Unit) {
    val recomposer = Recomposer(Job())
    val composition = Composition(NothingToBuild, recomposer)
    try {
        composition.setContent(content)
    } finally {
        composition.dispose()
        recomposer.cancel()
    }
}

/** An applier with no tree behind it: the checks under test come before the table has a node to add. */
private object NothingToBuild : AbstractApplier<Unit>(Unit) {
    override fun insertTopDown(
        index: Int,
        instance: Unit
    ) = Unit

    override fun insertBottomUp(
        index: Int,
        instance: Unit
    ) = Unit

    override fun remove(
        index: Int,
        count: Int
    ) = Unit

    override fun move(
        from: Int,
        to: Int,
        count: Int
    ) = Unit

    override fun onClear() = Unit
}

private val HEADING = SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading)

/** Long enough for a scroll that was on its way to end. */
private const val A_SECOND = 1000L

private val TABLE_WIDTH = 640.dp
private const val TABLE = "DataTable_people"

/** Wider than any table of these columns could be, and far from a width with no end. */
private const val UNBOUNDED_GUARD = 100_000
private const val SELECT_ALL = "$TABLE.SelectAll_rows"
private const val LOADING = "$TABLE.State_loading"
private const val EMPTY = "$TABLE.State_empty"
private const val WINDOW = "$TABLE.Rows_window"

private fun header(column: String): String = "$TABLE.Header_$column"

/**
 * A table [FIT_TABLE] wide of people whose names' column and city's column fit their content, the city's under a
 * header longer than anything it holds and with an arrow of [FIT_ARROW]'s room, and a column that shares the rest. The
 * last one sorts as well where the rows can be in the order of [several] columns.
 */
@Composable
private fun Fitting(
    least: Dp = Dp.Unspecified,
    sort: List<DataTableSort> = emptyList(),
    sortedType: TextStyle? = null,
    several: Boolean = false
) {
    PantrixDataTable(
        rows = PEOPLE,
        columns = listOf(
            DataTableColumn.text<Person>(key = "name", header = "N", minWidth = least, fitsContent = true) { it.name },
            DataTableColumn.text(key = "city", header = LONG_HEADER, sortable = true, fitsContent = true) { "x" },
            DataTableColumn.text(key = "note", header = "Note", sortable = several) { "" }
        ),
        modifier = Modifier.width(FIT_TABLE),
        sort = sort,
        multiSort = several,
        sortedHeaderTextStyle = sortedType,
        style = DataTableStyle(cellPadding = FIT_PADDING, sortIconSize = IconSizeSpec.Fixed(12.dp)),
        tagKey = "people"
    )
}

private const val LONG_HEADER = "The city a person lives in"

/** How far inside the strip a mouse takes the thumb, from its start and from its foot. */
private const val THUMB_IN_PX = 6f
private val FIT_TABLE = 600.dp
private val FIT_PADDING = 8.dp
private val FIT_LEAST = 200.dp

/** The room of a header's arrow: the gap before it and the arrow itself. */
private val FIT_ARROW = 4.dp + 12.dp

private fun resize(column: String): String = "$TABLE.Resize_$column"

private fun row(key: String): String = "$TABLE.Row_$key"

private fun cell(
    row: String,
    column: String
): String = "$TABLE.Cell_$row/$column"

private fun select(row: String): String = "$TABLE.Select_$row"

private fun toggle(row: String): String = "$TABLE.Toggle_$row"

private fun detail(row: String): String = "$TABLE.Detail_$row"

private fun press(row: String): String = "Button_press_$row"

/** The part of a table that scrolls its columns sideways. */
private val SCROLLS = SemanticsMatcher.keyIsDefined(SemanticsProperties.HorizontalScrollAxisRange)

private fun isA(role: Role): SemanticsMatcher = SemanticsMatcher.expectValue(SemanticsProperties.Role, role)

private fun says(state: String): SemanticsMatcher =
    SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, state)

private fun toggled(state: ToggleableState): SemanticsMatcher =
    SemanticsMatcher.expectValue(SemanticsProperties.ToggleableState, state)

/** Two places that are the same but for what a division of pixels leaves. */
private fun assertClose(
    expected: Dp,
    actual: Dp,
    what: String
) {
    assertTrue(abs((expected - actual).value) <= HALF_A_DP, "$what: expected $expected, was $actual")
}

private const val HALF_A_DP = 0.5f

/** How far a drag's start may take from what it moves, in dp: the slop a pointer is given before it drags. */
private const val SLOP = 4f

/** Two distances in pixels that are the same but for what rounding each column to whole pixels leaves. */
private fun assertPixels(
    expected: Float,
    actual: Float,
    what: String
) {
    assertTrue(abs(expected - actual) <= A_PIXEL, "$what: expected $expected, was $actual")
}

private const val A_PIXEL = 1f

/** Longer than the columns take to be brought to what has the focus. */
private const val GLIDE_MILLIS = 1_000L
