package com.pantrixui.android.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.common.SidewaysScroll
import com.pantrixui.android.components.data.datatable.ColumnAsk
import com.pantrixui.android.components.data.datatable.DataTableColumn
import com.pantrixui.android.components.data.datatable.DataTablePin
import com.pantrixui.android.components.data.datatable.DataTableSort
import com.pantrixui.android.components.data.datatable.DataTableTone
import com.pantrixui.android.components.data.datatable.PINNED_SHARE
import com.pantrixui.android.components.data.datatable.PlacedColumn
import com.pantrixui.android.components.data.datatable.Zone
import com.pantrixui.android.components.data.datatable.awayFromTheWindow
import com.pantrixui.android.components.data.datatable.comparator
import com.pantrixui.android.components.data.datatable.nameToShow
import com.pantrixui.android.components.data.datatable.pressed
import com.pantrixui.android.components.data.datatable.requireOneKeyEach
import com.pantrixui.android.components.data.datatable.tableGeometry
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * What a data table works out without drawing anything: the width and the place of each column for a width of the
 * table, the order a press on a header asks for, how two rows compare in an order, and how far the columns scroll.
 */
@RunWith(RobolectricTestRunner::class)
class DataTableGeometryTest {
    @Test
    fun columns_without_a_width_share_the_table_by_their_weights() {
        val even = tableGeometry(listOf(share("a"), share("b"), share("c")), viewport = 600, controls = 0)
        assertEquals(listOf(200, 200, 200), even.columns.map { it.width })
        assertEquals(listOf(0, 200, 400), even.columns.map { it.x })
        val weighted = tableGeometry(listOf(share("a", weight = 2f), share("b"), share("c")), 600, 0)
        assertEquals(listOf(300, 150, 150), weighted.columns.map { it.width })
        assertEquals(0, weighted.scrollRange, "columns that fit scroll")
    }

    /** No pixel of the table is left over: what a division leaves goes to the first columns, one each. */
    @Test
    fun the_pixels_a_division_leaves_over_go_to_the_first_columns() {
        val table = tableGeometry(listOf(share("a"), share("b"), share("c")), viewport = 302, controls = 0)
        assertEquals(listOf(101, 101, 100), table.columns.map { it.width })
        assertEquals(302, table.columns.sumOf { it.width })
    }

    @Test
    fun a_column_with_a_width_has_it_and_the_others_share_the_rest() {
        val table = tableGeometry(listOf(fixed("id", 120), share("a"), share("b", weight = 3f)), 520, 0)
        assertEquals(listOf(120, 100, 300), table.columns.map { it.width })
        assertEquals(listOf(0, 120, 220), table.columns.map { it.x })
    }

    /** One that would be narrower than its least takes the least, and the others share again what that leaves. */
    @Test
    fun no_column_is_narrower_than_its_least_width() {
        val asks = listOf(share("wide", min = 300), share("a"), share("b"))
        val table = tableGeometry(asks, viewport = 600, controls = 0)
        assertEquals(listOf(300, 150, 150), table.columns.map { it.width })
        // Taking the least of one can leave another short of its own.
        val chained = tableGeometry(listOf(share("a", min = 250), share("b", min = 190), share("c")), 600, 0)
        assertEquals(listOf(250, 190, 160), chained.columns.map { it.width })
    }

    @Test
    fun where_the_least_widths_do_not_fit_the_columns_keep_them_and_the_table_scrolls() {
        val asks = listOf(fixed("id", 120), share("a", min = 200), share("b", min = 200, weight = 5f))
        val table = tableGeometry(asks, viewport = 400, controls = 0)
        assertEquals(listOf(120, 200, 200), table.columns.map { it.width })
        assertEquals(520, table.middleWidth)
        assertEquals(400, table.middleViewport)
        assertEquals(120, table.scrollRange)
        // At the very width of the least widths nothing scrolls yet, and one pixel under it the table does.
        assertEquals(0, tableGeometry(asks, viewport = 520, controls = 0).scrollRange)
        assertEquals(1, tableGeometry(asks, viewport = 519, controls = 0).scrollRange)
    }

    @Test
    fun the_boxes_come_out_of_the_table_s_width_before_the_columns_share_it() {
        val table = tableGeometry(listOf(share("a"), share("b")), viewport = 500, controls = 100)
        assertEquals(listOf(200, 200), table.columns.map { it.width })
        assertEquals(100, table.controls)
        assertEquals(100, table.startWidth, "the boxes stay at the start")
        assertEquals(400, table.middleViewport)
        // A table narrower than its boxes has no room, and is not given less than none.
        val none = tableGeometry(listOf(share("a", min = 80)), viewport = 60, controls = 100)
        assertEquals(listOf(80), none.columns.map { it.width })
        assertEquals(0, none.middleViewport)
        assertEquals(80, none.scrollRange)
    }

    /**
     * The box after the last column, which opens a row from its end, comes out of the table's width as the boxes
     * before the first column do, and stays at the end: the columns scroll in what the two leave.
     */
    @Test
    fun a_box_after_the_last_column_takes_its_room_at_the_row_s_end() {
        val table = tableGeometry(listOf(share("a"), share("b")), viewport = 500, controls = 60, endControls = 40)
        assertEquals(listOf(200, 200), table.columns.map { it.width })
        assertEquals(60, table.controls)
        assertEquals(40, table.endControls)
        assertEquals(60, table.startWidth, "the boxes before the first column")
        assertEquals(40, table.endWidth, "the box after the last")
        assertEquals(400, table.middleViewport)
        assertEquals(0, table.scrollRange)
        // With a column pinned before it, the box is the last thing of the row.
        val pinned = tableGeometry(
            asks = listOf(share("a"), fixed("actions", 80, DataTablePin.End)),
            viewport = 500,
            controls = 0,
            endControls = 40
        )
        assertEquals(PlacedColumn("actions", Zone.End, x = 0, width = 80), pinned.columns.last())
        assertEquals(120, pinned.endWidth, "the pinned column and the box after it")
        assertEquals(380, pinned.middleViewport)
        // Columns that do not fit scroll in the window the box leaves them.
        val wide = tableGeometry(listOf(fixed("a", 300), fixed("b", 300)), 400, controls = 0, endControls = 40)
        assertEquals(360, wide.middleViewport)
        assertEquals(240, wide.scrollRange)
        // A table told no width is as wide as its columns and both its boxes.
        val unbounded = tableGeometry(listOf(fixed("a", 300)), Constraints.Infinity, controls = 60, endControls = 40)
        assertEquals(400, unbounded.viewport)
        assertEquals(40, tableGeometry(listOf(share("a")), viewport = 500, controls = 40).controls)
        assertEquals(0, tableGeometry(listOf(share("a")), viewport = 500, controls = 40).endControls, "unless told")
    }

    /** Both kinds of boxes count as what stays in place, when a table that scrolls decides whether to keep its pins. */
    @Test
    fun the_box_at_the_end_counts_among_what_stays_in_place() {
        val asks = listOf(fixed("name", 200, DataTablePin.Start), fixed("a", 300), fixed("b", 300))
        // 200 of 400 pinned is half: under the share that may stay. With a box of 60 more, 260 of 400 is over it.
        assertEquals(Zone.Start, tableGeometry(asks, viewport = 400, controls = 0).columns.first().zone)
        val withABox = tableGeometry(asks, viewport = 400, controls = 0, endControls = 60)
        assertEquals(listOf(Zone.Middle, Zone.Middle, Zone.Middle), withABox.columns.map { it.zone })
        assertEquals(60, withABox.endWidth, "the box stays where the pins are let go")
        assertEquals(340, withABox.middleViewport)
        assertEquals(460, withABox.scrollRange)
        // At the very share the pins stay: 240 of 400.
        val atTheShare = tableGeometry(asks, viewport = 400, controls = 0, endControls = 40)
        assertEquals(Zone.Start, atTheShare.columns.first().zone)
    }

    /**
     * A grid has a line before the box at the row's end, and a table without one shows a line at that box's edge
     * while columns are still to come from under it.
     */
    @Test
    fun the_box_at_the_end_has_a_line_before_it() {
        val fits = tableGeometry(listOf(share("a"), share("b")), viewport = 500, controls = 60, endControls = 40)
        assertEquals(listOf(60, 460), fits.linesDown(grid = true, gone = 0f))
        assertEquals(emptyList(), fits.linesDown(grid = false, gone = 0f), "nothing is under the box")
        val wide = tableGeometry(listOf(fixed("a", 300), fixed("b", 300)), 400, controls = 0, endControls = 40)
        assertEquals(listOf(360), wide.linesDown(grid = false, gone = 0f), "more to come from under the box")
        assertEquals(listOf(360), wide.linesDown(grid = false, gone = 239f))
        assertEquals(emptyList(), wide.linesDown(grid = false, gone = 240f), "the last column is out from under it")
        assertEquals(listOf(360), wide.linesDown(grid = true, gone = 0f))
    }

    /** Whatever their place among the others: the ones pinned at the start are drawn first, those at the end last. */
    @Test
    fun pinned_columns_are_drawn_at_the_two_edges_and_stay_there() {
        val asks = listOf(
            share("a"),
            fixed("actions", 80, DataTablePin.End),
            share("b"),
            fixed("name", 120, DataTablePin.Start)
        )
        val table = tableGeometry(asks, viewport = 600, controls = 40)
        assertEquals(
            listOf(
                PlacedColumn("name", Zone.Start, x = 40, width = 120),
                PlacedColumn("a", Zone.Middle, x = 0, width = 180),
                PlacedColumn("b", Zone.Middle, x = 180, width = 180),
                PlacedColumn("actions", Zone.End, x = 0, width = 80)
            ),
            table.columns
        )
        assertEquals(160, table.startWidth)
        assertEquals(360, table.middleWidth)
        assertEquals(80, table.endWidth)
        assertEquals(360, table.middleViewport)
        assertEquals(listOf("name"), table.of(Zone.Start).map { it.key })
        assertEquals(listOf("a", "b"), table.of(Zone.Middle).map { it.key })
        assertEquals(listOf("actions"), table.of(Zone.End).map { it.key })
    }

    /**
     * A window too narrow to scroll anything in is no table to read: a table that scrolls and would keep more than
     * [PINNED_SHARE] of itself in place lets its pinned columns go, and keeps only the boxes.
     */
    @Test
    fun a_table_that_would_keep_most_of_itself_in_place_lets_its_pinned_columns_scroll() {
        val asks = listOf(
            fixed("name", 200, DataTablePin.Start),
            fixed("a", 300),
            fixed("actions", 100, DataTablePin.End)
        )
        // 300 of 500 stay: exactly the share, and the pins hold.
        val held = tableGeometry(asks, viewport = 500, controls = 0)
        assertEquals(listOf(Zone.Start, Zone.Middle, Zone.End), held.columns.map { it.zone })
        assertEquals(100, held.scrollRange)
        // One pixel narrower it is more than the share.
        val let = tableGeometry(asks, viewport = 499, controls = 0)
        assertEquals(listOf(Zone.Middle, Zone.Middle, Zone.Middle), let.columns.map { it.zone })
        assertEquals(listOf("name", "a", "actions"), let.columns.map { it.key }, "the pinned ones are first and last")
        assertEquals(listOf(0, 200, 500), let.columns.map { it.x })
        assertEquals(0, let.startWidth)
        assertEquals(0, let.endWidth)
        assertEquals(101, let.scrollRange)
        // The boxes count as what stays, and stay where the pins are let go.
        val boxed = tableGeometry(asks, viewport = 540, controls = 48)
        assertEquals(listOf(Zone.Middle, Zone.Middle, Zone.Middle), boxed.columns.map { it.zone })
        assertEquals(48, boxed.startWidth)
        assertEquals(108, boxed.scrollRange)
    }

    /** Where everything fits nothing scrolls, and pins take nothing from anyone: they are kept however wide. */
    @Test
    fun a_table_whose_columns_fit_keeps_its_pins_however_wide_they_are() {
        val asks = listOf(fixed("name", 400, DataTablePin.Start), share("a", min = 50))
        val table = tableGeometry(asks, viewport = 500, controls = 0)
        assertEquals(listOf(Zone.Start, Zone.Middle), table.columns.map { it.zone })
        assertEquals(0, table.scrollRange)
        // At the very width of their least widths they fit still: nothing scrolls, and no pin is let go.
        val exact = tableGeometry(asks, viewport = 450, controls = 0)
        assertEquals(listOf(Zone.Start, Zone.Middle), exact.columns.map { it.zone })
        assertEquals(listOf(400, 50), exact.columns.map { it.width })
        assertEquals(0, exact.scrollRange)
        assertEquals(listOf(Zone.Middle, Zone.Middle), tableGeometry(asks, 449, 0).columns.map { it.zone })
    }

    /** A grid has a line after the boxes and between every two columns that stay, wherever the others are. */
    @Test
    fun a_grid_has_a_line_after_the_boxes_and_at_the_end_of_every_column_that_stays() {
        val asks = listOf(
            fixed("first", 100, DataTablePin.Start),
            fixed("second", 60, DataTablePin.Start),
            fixed("a", 300),
            fixed("b", 300),
            fixed("open", 70, DataTablePin.End),
            fixed("more", 50, DataTablePin.End)
        )
        val table = tableGeometry(asks, viewport = 600, controls = 40)
        assertEquals(200 to 120, table.startWidth to table.endWidth)
        // After the boxes, after each pinned start, and before each pinned end: the first of them 480 pixels in.
        val lines = listOf(40, 140, 200, 480, 550)
        assertEquals(lines, table.linesDown(grid = true, gone = 0f))
        assertEquals(lines, table.linesDown(grid = true, gone = 80f))
        // Nothing stays in a table without boxes and pins: there is no line at its very start or its very end.
        val loose = tableGeometry(listOf(share("a"), share("b")), viewport = 600, controls = 0)
        assertEquals(emptyList(), loose.linesDown(grid = true, gone = 0f))
    }

    /** It tells that there is more to that side: at rest to the end only, at the end to the start only. */
    @Test
    fun without_a_grid_a_line_shows_at_a_pinned_edge_only_while_something_is_under_it() {
        val asks = listOf(
            fixed("name", 100, DataTablePin.Start),
            fixed("a", 400),
            fixed("b", 400),
            fixed("open", 60, DataTablePin.End)
        )
        val table = tableGeometry(asks, viewport = 500, controls = 0)
        assertEquals(460, table.scrollRange)
        assertEquals(listOf(440), table.linesDown(grid = false, gone = 0f), "at rest")
        assertEquals(listOf(100, 440), table.linesDown(grid = false, gone = 1f), "a pixel along")
        assertEquals(listOf(100, 440), table.linesDown(grid = false, gone = 459f), "a pixel before the end")
        assertEquals(listOf(100), table.linesDown(grid = false, gone = 460f), "at the end")
        // Where nothing stays there is no edge for a line to stand at, wherever the columns are.
        val loose = tableGeometry(listOf(fixed("a", 400), fixed("b", 400)), viewport = 500, controls = 0)
        listOf(0f, 100f, 300f).forEach { gone ->
            assertEquals(emptyList(), loose.linesDown(grid = false, gone = gone), "nothing pinned, $gone along")
        }
        // The boxes alone stay too, and what passes under them is told the same way.
        val boxed = tableGeometry(listOf(fixed("a", 400), fixed("b", 400)), viewport = 500, controls = 48)
        assertEquals(emptyList(), boxed.linesDown(grid = false, gone = 0f))
        assertEquals(listOf(48), boxed.linesDown(grid = false, gone = 10f))
    }

    @Test
    fun a_table_told_no_width_is_as_wide_as_its_columns_at_their_least() {
        val asks = listOf(fixed("id", 120), share("a", min = 90), share("b", min = 110))
        val table = tableGeometry(asks, viewport = Constraints.Infinity, controls = 48)
        assertEquals(listOf(120, 90, 110), table.columns.map { it.width })
        assertEquals(368, table.viewport)
        assertEquals(0, table.scrollRange)
    }

    @Test
    fun a_press_on_a_header_goes_from_no_order_to_ascending_to_descending_and_back() {
        val none = emptyList<DataTableSort>()
        val ascending = none.pressed("name", multiple = false)
        assertEquals(listOf(DataTableSort("name", descending = false)), ascending)
        val descending = ascending.pressed("name", multiple = false)
        assertEquals(listOf(DataTableSort("name", descending = true)), descending)
        assertEquals(none, descending.pressed("name", multiple = false))
        // Another column takes the whole order, from its start.
        assertEquals(listOf(DataTableSort("total")), descending.pressed("total", multiple = false))
    }

    @Test
    fun with_several_columns_a_press_adds_its_column_last_and_keeps_the_others() {
        val one = listOf(DataTableSort("city", descending = true))
        val two = one.pressed("total", multiple = true)
        assertEquals(listOf(DataTableSort("city", descending = true), DataTableSort("total")), two)
        // A column of the order is turned round where it stands, and leaves from there.
        val turned = two.pressed("city", multiple = true)
        assertEquals(listOf(DataTableSort("total")), turned)
        val both = two.pressed("total", multiple = true)
        assertEquals(listOf(DataTableSort("city", true), DataTableSort("total", true)), both)
        assertEquals(one, both.pressed("total", multiple = true))
    }

    @Test
    fun rows_compare_by_the_first_column_of_the_order_and_then_by_the_next() {
        val columns = listOf(
            DataTableColumn.text<Pair<String, Int>>(key = "city", header = "City", sortable = true) { it.first },
            DataTableColumn.text(key = "total", header = "Total", comparator = compareBy { it.second }) {
                "${it.second}"
            },
            DataTableColumn.text(key = "note", header = "Note") { "" }
        )
        val rows = listOf("izmir" to 3, "Ankara" to 10, "İzmir" to 1, "ankara" to 9, "Izmir" to 2)

        fun sorted(vararg sort: DataTableSort): List<Pair<String, Int>> =
            rows.sortedWith(sort.toList().comparator(columns))
        assertEquals(rows, sorted(), "no order at all moves a row")
        assertEquals(rows, sorted(DataTableSort("note")), "a column that cannot compare moves a row")
        assertEquals(rows, sorted(DataTableSort("gone")), "a column that is not there moves a row")
        // Without regard to case, and rows that are equal stay as they were given.
        assertEquals(
            listOf("Ankara" to 10, "ankara" to 9, "izmir" to 3, "Izmir" to 2, "İzmir" to 1),
            sorted(DataTableSort("city"))
        )
        assertEquals(
            listOf("ankara" to 9, "Ankara" to 10, "Izmir" to 2, "izmir" to 3, "İzmir" to 1),
            sorted(DataTableSort("city"), DataTableSort("total"))
        )
        assertEquals(
            listOf("İzmir" to 1, "izmir" to 3, "Izmir" to 2, "Ankara" to 10, "ankara" to 9),
            sorted(DataTableSort("city", descending = true), DataTableSort("total", descending = true))
        )
        // As numbers and not as texts: 10 after 9.
        assertEquals(listOf(1, 2, 3, 9, 10), sorted(DataTableSort("total")).map { it.second })
        // Two rows an order holds equal are equal, whichever is asked first: a sort that is told so keeps them.
        val none = emptyList<DataTableSort>().comparator(columns)
        assertEquals(0, none.compare(rows[0], rows[1]))
        assertEquals(0, none.compare(rows[1], rows[0]))
        val byCity = listOf(DataTableSort("city")).comparator(columns)
        assertEquals(0, byCity.compare("izmir" to 3, "Izmir" to 2))
        assertTrue(byCity.compare("izmir" to 3, "Ankara" to 10) > 0)
        assertTrue(listOf(DataTableSort("city", descending = true)).comparator(columns).compare(rows[0], rows[1]) < 0)
    }

    @Test
    fun a_column_sorts_when_it_says_so_or_can_compare() {
        val plain = DataTableColumn.text<String>(key = "a", header = "A") { it }
        assertFalse(plain.sorts)
        assertNull(plain.comparator)
        assertFalse(DataTableColumn<String>(key = "a", header = "A") {}.sorts, "a column that says nothing of it")
        val sortable = DataTableColumn.text<String>(key = "a", header = "A", sortable = true) { it }
        assertTrue(sortable.sorts)
        assertTrue(checkNotNull(sortable.comparator).compare("b", "A") > 0, "b is put before A")
        val own = Comparator<String> { first, second -> first.length - second.length }
        val compared = DataTableColumn.text(key = "a", header = "A", sortable = true, comparator = own) { it }
        assertTrue(compared.sorts)
        assertSame(own, compared.comparator)
        assertTrue(DataTableColumn<String>(key = "a", header = "A", comparator = own) {}.sorts)
        // Elsewhere, as on a server: it sorts, and has nothing to compare by here.
        val asked = DataTableColumn<String>(key = "a", header = "A", sortable = true) {}
        assertTrue(asked.sorts)
        assertNull(asked.comparator)
    }

    @Test
    fun columns_with_the_same_values_are_equal_and_a_column_names_its_fields() {
        val cell: @Composable (String) -> Unit = {}

        fun column(
            key: String = "a",
            header: String = "A",
            sortable: Boolean = false,
            pin: DataTablePin = DataTablePin.None
        ) = DataTableColumn(key = key, header = header, width = 120.dp, sortable = sortable, pin = pin, cell = cell)
        assertEquals(column(), column())
        assertEquals(column().hashCode(), column().hashCode())
        val others = listOf(
            column(key = "b"),
            column(header = "B"),
            column(sortable = true),
            column(pin = DataTablePin.End),
            DataTableColumn(key = "a", header = "A", width = 121.dp, cell = cell),
            DataTableColumn(key = "a", header = "A", width = 120.dp, alignment = Alignment.End, cell = cell),
            DataTableColumn(key = "a", header = "A", width = 120.dp, weight = 2f, cell = cell),
            DataTableColumn(key = "a", header = "A", width = 120.dp, minWidth = 2.dp, cell = cell),
            DataTableColumn(key = "a", header = "A", width = 120.dp, resizable = true, cell = cell),
            DataTableColumn(key = "a", header = "A", width = 120.dp, showInList = false, cell = cell),
            DataTableColumn(key = "a", header = "A", width = 120.dp, tone = DataTableTone.Info, cell = cell),
            DataTableColumn(key = "a", header = "A", width = 120.dp, tone = DataTableTone.Danger, cell = cell),
            DataTableColumn(key = "a", header = "A", width = 120.dp, comparator = naturalOrder(), cell = cell),
            DataTableColumn(key = "a", header = "A", width = 120.dp, subtitle = "text", cell = cell),
            DataTableColumn<String>(key = "a", header = "A", width = 120.dp) {}
        )
        others.forEach { other -> assertNotEquals(column(), other) }
        assertEquals(others.size, others.map { it.hashCode() }.toSet().size, "two of them hash alike")
        assertNotEquals<Any>(column(), "a")
        assertEquals(
            "DataTableColumn(key=a, header=A, width=${120.dp}, weight=${1f}, minWidth=${Dp.Unspecified}, " +
                "alignment=${Alignment.Start}, sortable=false, pin=None, resizable=false, showInList=true, " +
                "tone=null, subtitle=null, fitsContent=false)",
            column().toString()
        )
        assertTrue(column() == column() && column().equals(column()), "equal to another of the same")
        val same = column()
        assertEquals(same, same)
    }

    /**
     * A column of text that sorts compares its rows by their texts without regard to case, and in the order of a
     * language where it is given one: what puts a name that starts with `Ç` after the ones that start with `C`.
     */
    @Test
    fun a_column_of_text_orders_its_rows_in_the_order_it_is_given() {
        val names = listOf("zeytin", "Çay", "cam", "Zil", "çilek")
        val plain = DataTableColumn.text<String>(key = "a", header = "A", sortable = true) { it }
        assertEquals(listOf("cam", "zeytin", "Zil", "Çay", "çilek"), names.sortedWith(checkNotNull(plain.comparator)))
        // An order that is told is asked each time, with the two texts as the rows show them.
        val asked = mutableListOf<Pair<String, String>>()
        val byLength = Comparator<String> { first, second ->
            asked += first to second
            first.length - second.length
        }
        val told = DataTableColumn.text<String>("a", "A", sortable = true, textOrder = byLength) { "<$it>" }
        assertEquals(listOf("Çay", "cam", "Zil", "çilek", "zeytin"), names.sortedWith(checkNotNull(told.comparator)))
        assertTrue(asked.isNotEmpty() && asked.all { (first, second) -> first.startsWith("<") && second.endsWith(">") })
        // A comparator of the column's own goes before both, and a column that does not sort has none.
        val own = DataTableColumn.text<String>("a", "A", comparator = reverseOrder(), textOrder = byLength) { it }
        assertEquals(listOf("çilek", "Çay", "zeytin", "cam", "Zil"), names.sortedWith(checkNotNull(own.comparator)))
        assertNull(DataTableColumn.text<String>(key = "a", header = "A", textOrder = byLength) { it }.comparator)
    }

    /** A column's tone is its own, and the factory for a column of text hands it on. */
    @Test
    fun a_column_s_tone_is_kept_as_it_is_given() {
        assertNull(DataTableColumn<String>(key = "a", header = "A") {}.tone)
        assertNull(DataTableColumn.text<String>(key = "a", header = "A") { it }.tone)
        DataTableTone.entries.forEach { tone ->
            assertEquals(tone, DataTableColumn<String>(key = "a", header = "A", tone = tone) {}.tone)
            assertEquals(tone, DataTableColumn.text<String>(key = "a", header = "A", tone = tone) { it }.tone)
        }
        assertEquals(
            listOf("Info", "Success", "Warning", "Danger", "Neutral"),
            DataTableTone.entries.map { it.name }
        )
    }

    @Test
    fun a_column_s_weight_is_more_than_nothing_and_no_two_columns_have_one_key() {
        assertFailsWith<IllegalArgumentException> { DataTableColumn<String>(key = "a", header = "A", weight = 0f) {} }
        assertFailsWith<IllegalArgumentException> { DataTableColumn<String>(key = "a", header = "A", weight = -1f) {} }
        val a = DataTableColumn.text<String>(key = "a", header = "A") { it }
        val b = DataTableColumn.text<String>(key = "b", header = "B") { it }
        requireOneKeyEach(listOf(a, b))
        val failure = assertFailsWith<IllegalArgumentException> { requireOneKeyEach(listOf(a, b, a)) }
        assertTrue("[a]" in failure.message.orEmpty(), "it does not name the key: ${failure.message}")
    }

    @Test
    fun the_columns_scroll_no_further_than_their_two_ends() {
        val scroll = SidewaysScroll()
        assertNull(scroll.span(fromTheRight = false), "columns that fit have a scroll bar")
        scroll.limitTo(range = 300, window = 100)
        assertEquals(120f, scroll.moveBy(120f))
        assertEquals(180f, scroll.moveBy(500f), "it took more than was left")
        assertEquals(300f, scroll.value)
        assertEquals(-300f, scroll.moveBy(-900f))
        assertEquals(0f, scroll.value)
        assertEquals(0f, scroll.moveBy(-1f), "it went before its start")
    }

    /** A table made narrower, or with a column less, has less to scroll: the columns are brought back inside it. */
    @Test
    fun columns_that_were_scrolled_further_than_a_new_range_come_back_inside_it() {
        val scroll = SidewaysScroll()
        scroll.limitTo(range = 300, window = 100)
        scroll.moveBy(250f)
        scroll.limitTo(range = 400, window = 100)
        assertEquals(250f, scroll.value, "a longer range moved them")
        scroll.limitTo(range = 100, window = 100)
        assertEquals(100f, scroll.value)
        scroll.limitTo(range = 0, window = 400)
        assertEquals(0f, scroll.value)
        assertNull(scroll.span(fromTheRight = false))
    }

    /** As a scroll bar draws it: a table read from the right starts there, and so does its thumb. */
    @Test
    fun the_scroll_bar_is_told_how_much_is_in_view_and_where() {
        val scroll = SidewaysScroll()
        scroll.limitTo(range = 300, window = 100)
        scroll.moveBy(75f)
        val span = checkNotNull(scroll.span(fromTheRight = false))
        assertEquals(0.25f, span.shown)
        assertEquals(0.25f, span.before)
        assertEquals(300f, span.hidden)
        assertEquals(0.75f, checkNotNull(scroll.span(fromTheRight = true)).before)
        // The least there is to scroll is a pixel, and that has a bar too.
        scroll.limitTo(range = 1, window = 100)
        assertEquals(1f, checkNotNull(scroll.span(fromTheRight = false)).hidden)
    }

    /**
     * The strip over the list shows the name of the first column of the order when it is first laid out. After that
     * it shows the first column that was not in the order as it is now, one that came in or was turned round, and
     * none where the order only lost a column or stayed as it was.
     */
    @Test
    fun the_strip_shows_the_first_column_and_then_the_one_that_came_into_the_order() {
        val name = DataTableSort("name")
        val city = DataTableSort("city")
        assertEquals("name", nameToShow(now = listOf(name, city), before = null), "a strip that is first laid out")
        assertNull(nameToShow(now = emptyList(), before = null), "a list in no order")
        assertEquals("city", nameToShow(now = listOf(name, city), before = listOf(name)), "the column that came in")
        assertEquals("city", nameToShow(now = listOf(city), before = listOf(name)), "the column that took its place")
        val turned = DataTableSort("name", descending = true)
        assertEquals("name", nameToShow(now = listOf(turned, city), before = listOf(name, city)), "turned round")
        assertNull(nameToShow(now = listOf(city), before = listOf(name, city)), "a column that left the order")
        assertNull(nameToShow(now = emptyList(), before = listOf(name)), "the last column that left it")
        assertNull(nameToShow(now = listOf(city, name), before = listOf(name, city)), "the same columns, the other way")
        assertNull(nameToShow(now = listOf(name, city), before = listOf(name, city)), "the order it has answered")
        assertEquals("name", nameToShow(now = listOf(name), before = emptyList()), "the first column of an order")
    }

    /**
     * What takes the focus is brought into the window by the shorter way and no further: nothing where it is in
     * the window, or wider than it and over both edges; to the edge it is past otherwise.
     */
    @Test
    fun what_is_outside_the_window_is_moved_to_the_edge_it_is_past() {
        assertEquals(0f, awayFromTheWindow(left = 0f, right = 300f, width = 300f), "from edge to edge")
        assertEquals(0f, awayFromTheWindow(left = 20f, right = 120f, width = 300f), "in the window")
        assertEquals(0f, awayFromTheWindow(left = -40f, right = 340f, width = 300f), "over both edges")
        assertEquals(-1f, awayFromTheWindow(left = -1f, right = 99f, width = 300f), "a pixel before the start")
        assertEquals(-250f, awayFromTheWindow(left = -250f, right = -150f, width = 300f), "far before the start")
        assertEquals(1f, awayFromTheWindow(left = 201f, right = 301f, width = 300f), "a pixel past the end")
        assertEquals(400f, awayFromTheWindow(left = 600f, right = 700f, width = 300f), "far past the end")
        // Wider than the window and past one edge only: its start comes to the window's start, its end to the end.
        assertEquals(-50f, awayFromTheWindow(left = -50f, right = 300f, width = 300f))
        assertEquals(50f, awayFromTheWindow(left = 0f, right = 350f, width = 300f))
    }
}

private fun share(
    key: String,
    min: Int = 50,
    weight: Float = 1f,
    pin: DataTablePin = DataTablePin.None
): ColumnAsk = ColumnAsk(key = key, fixed = null, min = min, weight = weight, pin = pin)

private fun fixed(
    key: String,
    width: Int,
    pin: DataTablePin = DataTablePin.None
): ColumnAsk = ColumnAsk(key = key, fixed = width, min = 50, weight = 1f, pin = pin)
