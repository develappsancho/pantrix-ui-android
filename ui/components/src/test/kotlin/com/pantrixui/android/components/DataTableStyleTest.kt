package com.pantrixui.android.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.datatable.DataTableChevron
import com.pantrixui.android.components.data.datatable.DataTableExpander
import com.pantrixui.android.components.data.datatable.DataTableSortArrowPlace
import com.pantrixui.android.components.data.datatable.DataTableSortMark
import com.pantrixui.android.components.data.datatable.DataTableStyle
import com.pantrixui.android.components.elements.divider.DividerDash
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.foundation.token.iconsize.IconSizeRole
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.pantrixStyles
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * A data table's style: how tall a header and a row are, the room in a cell, the least width of a column and the edge,
 * of which density scales the heights and the room and leaves the rest, and which a brand, a theme or a call can change
 * one at a time.
 */
@RunWith(RobolectricTestRunner::class)
class DataTableStyleTest {
    /** Material's data table: 52dp rows under a header of 56dp. */
    @Test
    fun a_row_is_material_s_data_table_s() {
        assertEquals(ANDROID, DataTableStyle.preset)
    }

    /** A line of text and the room over and under it fit the least height: a row of one line is no taller for it. */
    @Test
    fun a_row_of_one_line_is_as_tall_as_the_least() {
        val preset = DataTableStyle.preset
        assertTrue(LINE + preset.cellVerticalPadding * 2 <= preset.rowMinHeight, "a row")
        assertTrue(preset.rowMinHeight <= preset.headerMinHeight, "the header is lower than a row")
        assertTrue(preset.sortIconSize.onOwnScale <= LINE, "the arrow is taller than the header's name")
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        CHANGES.forEach { (name, one) ->
            val expected = one(ANDROID)
            assertNotEquals(ANDROID, expected, "$name is changed to what it was")
            assertEquals(expected, ANDROID.merge(one(DataTableStyle())), "$name alone")
        }
        assertEquals(ANDROID, ANDROID.merge(DataTableStyle()))
        assertSame(ANDROID, ANDROID.merge(null))
    }

    @Test
    fun a_style_given_nothing_sets_nothing() {
        val unset = DataTableStyle()
        assertEquals(ShapeSpec.Unspecified, unset.shape)
        assertEquals(List(DIMENSIONS) { Dp.Unspecified }, unset.dimensions())
        assertNull(unset.expander)
        assertEquals(Dp.Unspecified, unset.edgePadding)
        assertNull(unset.rowDash)
        assertNull(unset.sortMark)
        assertNull(unset.sortArrowPlace)
        assertNull(unset.expanderChevron)
    }

    /**
     * The preset marks no column that sorts before it does, writes the arrow after an end column's name or points the
     * chevron along the row: each is a design's own choice, which a style makes on every platform at once, and which
     * density leaves as it is.
     */
    @Test
    fun the_sort_s_mark_and_place_and_the_chevron_s_way_are_a_style_s_to_set() {
        val preset = DataTableStyle.preset
        assertNull(preset.sortMark)
        assertNull(preset.sortArrowPlace)
        assertNull(preset.expanderChevron)
        val design = DataTableStyle(
            sortMark = DataTableSortMark.Always,
            sortArrowPlace = DataTableSortArrowPlace.AfterName,
            expanderChevron = DataTableChevron.Along
        )
        val styles = pantrixStyles(DataTableStyle.override(design))
        val resolved = DataTableStyle.resolve(styles = styles)
        assertEquals(DataTableSortMark.Always, resolved.sortMark)
        assertEquals(DataTableSortArrowPlace.AfterName, resolved.sortArrowPlace)
        assertEquals(DataTableChevron.Along, resolved.expanderChevron)
        assertEquals(DataTableStyle.preset.dimensions(), resolved.dimensions())
        assertEquals(design, design.scaled(1.5f))
        assertEquals(listOf(DataTableSortMark.OnHover, DataTableSortMark.Always), DataTableSortMark.entries)
        assertEquals(
            listOf(DataTableSortArrowPlace.Inner, DataTableSortArrowPlace.AfterName),
            DataTableSortArrowPlace.entries
        )
        assertEquals(listOf(DataTableChevron.Down, DataTableChevron.Along), DataTableChevron.entries)
    }

    /**
     * No preset has room at the sides of its own or dashed rows: a table's sides are its cells' room, and its lines
     * solid. The room at the sides is air, and follows the density; a dash is a mark, and stays.
     */
    @Test
    fun the_room_at_the_sides_follows_the_density_and_a_dash_stays_as_it_is() {
        val preset = DataTableStyle.preset
        assertEquals(Dp.Unspecified, preset.edgePadding)
        assertNull(preset.rowDash)
        val dashed = DataTableStyle(edgePadding = 16.dp, rowDash = DividerDash(dash = 3.dp))
        assertEquals(DataTableStyle(edgePadding = 24.dp, rowDash = DividerDash(dash = 3.dp)), dashed.scaled(1.5f))
        assertEquals(DividerDash(dash = 3.dp, gap = 3.dp), dashed.rowDash, "a gap as long as the dash unless told")
    }

    /** The preset leaves the height of a group's heading to a row's. One that is given is air, as a row's height is. */
    @Test
    fun a_group_s_heading_has_no_height_of_its_own_unless_given_and_follows_the_density() {
        assertEquals(Dp.Unspecified, DataTableStyle.preset.groupMinHeight)
        assertEquals(DataTableStyle(groupMinHeight = 48.dp), DataTableStyle(groupMinHeight = 32.dp).scaled(1.5f))
    }

    /**
     * The button that opens a row stands at the row's end, where a list's chevron does, and a
     * style that says the start moves it there without touching anything else. Density leaves it where it is.
     */
    @Test
    fun the_button_that_opens_a_row_stands_at_its_end_unless_a_style_says_the_start() {
        assertEquals(DataTableExpander.End, DataTableStyle.preset.expander)
        val start = DataTableStyle(expander = DataTableExpander.Start)
        val atTheStart = pantrixStyles(DataTableStyle.override(start))
        val resolved = DataTableStyle.resolve(styles = atTheStart)
        assertEquals(DataTableExpander.Start, resolved.expander)
        assertEquals(DataTableStyle.preset.dimensions(), resolved.dimensions())
        assertEquals(DataTableExpander.Start, DataTableStyle(expander = DataTableExpander.Start).scaled(1.5f).expander)
        assertEquals(listOf(DataTableExpander.Start, DataTableExpander.End), DataTableExpander.entries)
    }

    /**
     * The room around the words is air. A column's width, an arrow, a line, the mark at a row's start and a shape are
     * marks, and stay.
     */
    @Test
    fun density_scales_the_heights_and_the_room_in_a_cell_and_leaves_the_rest() {
        assertSame(ANDROID, ANDROID.scaled(1f))
        val scaled = ANDROID.scaled(1.5f)
        val dimensions = listOf(84.dp, 78.dp, 24.dp, 12.dp, 96.dp, 16.dp, 1.dp, 600.dp, 3.dp, 0.dp, 0.dp)
        assertEquals(dimensions, scaled.dimensions())
        assertEquals(ANDROID.shape, scaled.shape)
        PantrixDensity.entries.forEach { density ->
            val resolved = DataTableStyle.resolve(density = density)
            assertEquals(ANDROID.scaled(density.scale), resolved, "at $density")
        }
    }

    /** A style that sets one field is still a style that sets one field after it is scaled. */
    @Test
    fun what_a_style_does_not_set_stays_unset_when_it_is_scaled() {
        assertEquals(DataTableStyle(rowMinHeight = 60.dp), DataTableStyle(rowMinHeight = 40.dp).scaled(1.5f))
        assertEquals(DataTableStyle(cellPadding = 18.dp), DataTableStyle(cellPadding = 12.dp).scaled(1.5f))
        assertEquals(DataTableStyle(columnMinWidth = 80.dp), DataTableStyle(columnMinWidth = 80.dp).scaled(1.5f))
        val round = DataTableStyle(shape = ShapeRole.Full)
        assertEquals(round, round.scaled(1.5f))
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        val same = ANDROID.with()
        assertEquals(ANDROID, same)
        assertEquals(ANDROID.hashCode(), same.hashCode())
        val others = CHANGES.map { (_, one) -> one(ANDROID) }
        others.forEach { other -> assertNotEquals(ANDROID, other) }
        assertEquals(others.size + 1, (others + ANDROID).map { it.hashCode() }.toSet().size, "two of them hash alike")
        assertNotEquals<Any>(ANDROID, ShapeRole.Medium)
        assertEquals(
            "DataTableStyle(shape=Medium, headerMinHeight=${56.dp}, rowMinHeight=${52.dp}, cellPadding=${16.dp}, " +
                "cellVerticalPadding=${8.dp}, columnMinWidth=${96.dp}, sortIconSize=${IconSizeRole.Medium}, " +
                "borderWidth=${1.dp}, compactWidth=${600.dp}, expander=End, edgePadding=${Dp.Unspecified}, " +
                "rowDash=null, sortMark=null, sortArrowPlace=null, expanderChevron=null, accentWidth=${3.dp}, " +
                "accentInset=${0.dp}, accentCorner=${0.dp}, groupMinHeight=${Dp.Unspecified})",
            ANDROID.toString()
        )
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            shapes = mapOf("dataTable.shape" to ShapeRole.Full),
            dimensions = mapOf(
                "dataTable.headerMinHeight" to 64.dp,
                "dataTable.rowMinHeight" to 60.dp,
                "dataTable.cellPadding" to 20.dp,
                "dataTable.cellVerticalPadding" to 10.dp,
                "dataTable.columnMinWidth" to 120.dp,
                "dataTable.sortIconSize" to 22.dp,
                "dataTable.borderWidth" to 2.dp,
                "dataTable.compactWidth" to 480.dp,
                "dataTable.edgePadding" to 24.dp,
                "dataTable.accentWidth" to 4.dp,
                "dataTable.accentInset" to 6.dp,
                "dataTable.accentCorner" to 2.dp,
                "dataTable.groupMinHeight" to 30.dp
            )
        )
        val branded = DataTableStyle(
            shape = ShapeRole.Full,
            headerMinHeight = 64.dp,
            rowMinHeight = 60.dp,
            cellPadding = 20.dp,
            cellVerticalPadding = 10.dp,
            columnMinWidth = 120.dp,
            sortIconSize = IconSizeSpec.Fixed(22.dp),
            borderWidth = 2.dp,
            compactWidth = 480.dp,
            edgePadding = 24.dp,
            accentWidth = 4.dp,
            accentInset = 6.dp,
            accentCorner = 2.dp,
            groupMinHeight = 30.dp
        )
        assertEquals(branded, DataTableStyle.brandOverride(brand))
        // One token is enough: the other fields stay unset, and the preset keeps them.
        val widthOnly = ComponentTokenOverrides(dimensions = mapOf("dataTable.compactWidth" to 480.dp))
        assertEquals(DataTableStyle(compactWidth = 480.dp), DataTableStyle.brandOverride(widthOnly))
        assertNull(DataTableStyle.brandOverride(ComponentTokenOverrides(dimensions = mapOf("card.elevation" to 4.dp))))
    }

    @Test
    fun a_theme_s_override_goes_over_the_brand_s_and_the_density_over_both() {
        val brand = ComponentTokenOverrides(dimensions = mapOf("dataTable.rowMinHeight" to 64.dp))
        val styles = pantrixStyles(
            DataTableStyle.override(DataTableStyle(compactWidth = 480.dp))
        )
        val branded = ANDROID.with(rowMinHeight = 64.dp)
        assertEquals(branded, DataTableStyle.resolve(brand))
        assertEquals(branded.with(compactWidth = 480.dp), DataTableStyle.resolve(brand, styles))
        assertEquals(
            DataTableStyle.resolve(brand, styles).scaled(PantrixDensity.Spacious.scale),
            DataTableStyle.resolve(brand, styles, PantrixDensity.Spacious)
        )
    }
}

/** Android's preset, which the tests change a field at a time. */
private val ANDROID = DataTableStyle(
    shape = ShapeRole.Medium,
    headerMinHeight = 56.dp,
    rowMinHeight = 52.dp,
    cellPadding = 16.dp,
    cellVerticalPadding = 8.dp,
    columnMinWidth = 96.dp,
    sortIconSize = IconSizeRole.Medium,
    borderWidth = 1.dp,
    compactWidth = 600.dp,
    expander = DataTableExpander.End,
    accentWidth = 3.dp,
    accentInset = 0.dp,
    accentCorner = 0.dp
)

/** The height of a line of the control label's type, which a cell of plain text is written in. */
private val LINE = 20.dp

/** How many of the preset's fields are sizes. */
private const val DIMENSIONS = 11

/** Each field changed by itself, by its name. */
private val CHANGES: List<Pair<String, (DataTableStyle) -> DataTableStyle>> = listOf(
    "shape" to { it.with(shape = ShapeRole.Full) },
    "headerMinHeight" to { it.with(headerMinHeight = 64.dp) },
    "rowMinHeight" to { it.with(rowMinHeight = 60.dp) },
    "cellPadding" to { it.with(cellPadding = 20.dp) },
    "cellVerticalPadding" to { it.with(cellVerticalPadding = 10.dp) },
    "columnMinWidth" to { it.with(columnMinWidth = 120.dp) },
    "sortIconSize" to { it.with(sortIconSize = IconSizeSpec.Fixed(22.dp)) },
    "borderWidth" to { it.with(borderWidth = 2.dp) },
    "compactWidth" to { it.with(compactWidth = 480.dp) },
    "expander" to { it.with(expander = DataTableExpander.Start) },
    "edgePadding" to { it.with(edgePadding = 24.dp) },
    "rowDash" to { it.with(rowDash = DividerDash(dash = 3.dp)) },
    "sortMark" to { it.with(sortMark = DataTableSortMark.Always) },
    "sortArrowPlace" to { it.with(sortArrowPlace = DataTableSortArrowPlace.AfterName) },
    "expanderChevron" to { it.with(expanderChevron = DataTableChevron.Along) },
    "accentWidth" to { it.with(accentWidth = 4.dp) },
    "accentInset" to { it.with(accentInset = 6.dp) },
    "accentCorner" to { it.with(accentCorner = 2.dp) },
    "groupMinHeight" to { it.with(groupMinHeight = 30.dp) }
)

private fun DataTableStyle.dimensions(): List<Dp> = listOf(
    headerMinHeight,
    rowMinHeight,
    cellPadding,
    cellVerticalPadding,
    columnMinWidth,
    sortIconSize.onOwnScale,
    borderWidth,
    compactWidth,
    accentWidth,
    accentInset,
    accentCorner
)

/** This style with the fields that are given changed: what `copy` would be, had a style one. */
@Suppress("LongParameterList") // One for each field of the style.
private fun DataTableStyle.with(
    shape: ShapeSpec = this.shape,
    headerMinHeight: Dp = this.headerMinHeight,
    rowMinHeight: Dp = this.rowMinHeight,
    cellPadding: Dp = this.cellPadding,
    cellVerticalPadding: Dp = this.cellVerticalPadding,
    columnMinWidth: Dp = this.columnMinWidth,
    sortIconSize: IconSizeSpec = this.sortIconSize,
    borderWidth: Dp = this.borderWidth,
    compactWidth: Dp = this.compactWidth,
    expander: DataTableExpander? = this.expander,
    edgePadding: Dp = this.edgePadding,
    rowDash: DividerDash? = this.rowDash,
    sortMark: DataTableSortMark? = this.sortMark,
    sortArrowPlace: DataTableSortArrowPlace? = this.sortArrowPlace,
    expanderChevron: DataTableChevron? = this.expanderChevron,
    accentWidth: Dp = this.accentWidth,
    accentInset: Dp = this.accentInset,
    accentCorner: Dp = this.accentCorner,
    groupMinHeight: Dp = this.groupMinHeight
): DataTableStyle = DataTableStyle(
    shape = shape,
    headerMinHeight = headerMinHeight,
    rowMinHeight = rowMinHeight,
    cellPadding = cellPadding,
    cellVerticalPadding = cellVerticalPadding,
    columnMinWidth = columnMinWidth,
    sortIconSize = sortIconSize,
    borderWidth = borderWidth,
    compactWidth = compactWidth,
    expander = expander,
    edgePadding = edgePadding,
    rowDash = rowDash,
    sortMark = sortMark,
    sortArrowPlace = sortArrowPlace,
    expanderChevron = expanderChevron,
    accentWidth = accentWidth,
    accentInset = accentInset,
    accentCorner = accentCorner,
    groupMinHeight = groupMinHeight
)
