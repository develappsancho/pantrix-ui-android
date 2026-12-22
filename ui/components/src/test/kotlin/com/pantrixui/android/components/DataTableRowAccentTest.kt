package com.pantrixui.android.components

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.printToString
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.datatable.DataTableColumn
import com.pantrixui.android.components.data.datatable.DataTableLayout
import com.pantrixui.android.components.data.datatable.DataTablePin
import com.pantrixui.android.components.data.datatable.DataTableStyle
import com.pantrixui.android.components.data.datatable.DataTableTone
import com.pantrixui.android.components.data.datatable.PantrixDataTable
import com.pantrixui.android.components.elements.text.PantrixText
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

/**
 * The mark at a row's start edge, `rowAccent`: a bar in its tone's role colour, as wide and as far from the row's top
 * and foot as the style says, over whatever the row lies on, at the right where the row is read from there, at a
 * record's start in the list, and never under an open row or in what a screen reader is told.
 */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class DataTableRowAccentTest {
    /**
     * A row with an accent has a bar of 3dp down the whole of its start in the tone's role colour, and nothing past
     * it; a row without one has none.
     */
    @Test
    fun a_row_s_mark_stands_at_its_start_in_its_tone_s_role_down_the_whole_row() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                Accented(rowAccent = { if (it.id == "ada") DataTableTone.Danger else null })
            }
        }
        val mark = TOLD_APART.danger.color
        val ada = drawnAs(row("ada"))
        (0 until ada.height).forEach { y ->
            (0 until MARK_PX).forEach { x -> assertEquals(mark, ada[x, y], "the mark at $x, $y") }
            assertNotEquals(mark, ada[MARK_PX, y], "past the mark at $y")
        }
        val grace = drawnAs(row("grace"))
        assertEquals(COLOR_PAGE, grace[0, grace.height / 2], "a row without an accent")
        assertEquals(0, (0 until grace.height).count { grace[0, it] == mark }, "a row without an accent")
    }

    /** Each tone's mark is its role's colour. */
    @Test
    fun each_tone_marks_a_row_in_its_own_role() = runComposeUiTest {
        var tone by mutableStateOf(DataTableTone.Info)
        setContent { ColorPage(colors = TOLD_APART) { Accented(rowAccent = { tone }) } }
        val theme = TOLD_APART
        val roles = mapOf(
            DataTableTone.Info to theme.info.color,
            DataTableTone.Success to theme.success.color,
            DataTableTone.Warning to theme.warning.color,
            DataTableTone.Danger to theme.danger.color,
            DataTableTone.Neutral to theme.neutral.color
        )
        assertEquals(DataTableTone.entries.toSet(), roles.keys)
        roles.forEach { (given, color) ->
            tone = given
            waitForIdle()
            assertEquals(color, drawnAs(row("ada"))[1, ROW_PX / 2], "the mark of $given")
        }
    }

    /**
     * The mark is drawn over what the row lies on and what stands in it: a tone's fill, a chosen row's tint, a
     * column pinned at the start, the box that chooses the row.
     */
    @Test
    fun the_mark_is_drawn_over_the_row_s_fill_its_tint_and_a_pinned_column() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                Accented(
                    rowAccent = { DataTableTone.Success },
                    rowTone = { DataTableTone.Danger },
                    selected = setOf("ada"),
                    selects = true,
                    pinned = true
                )
            }
        }
        val mark = TOLD_APART.success.color
        listOf("ada", "grace").forEach { key ->
            val drawn = drawnAs(row(key))
            assertEquals(mark, drawn[1, ROW_PX / 2], "the mark of $key")
            assertEquals(mark, drawn[MARK_PX - 1, ROW_PX / 2], "the mark of $key")
            assertNotEquals(mark, drawn[MARK_PX, ROW_PX / 2], "past the mark of $key")
        }
    }

    /**
     * The style's `accentInset` keeps the mark that far from the row's top and foot, its `accentWidth` makes it that
     * wide, and its `accentCorner` rounds the two corners away from the edge and leaves the two at the edge square.
     */
    @Test
    fun a_style_sets_the_mark_s_width_its_inset_and_its_corners() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                Accented(
                    rowAccent = { DataTableTone.Warning },
                    style = DataTableStyle(accentWidth = 4.dp, accentInset = 4.dp, accentCorner = 2.dp)
                )
            }
        }
        val mark = TOLD_APART.warning.color
        val drawn = drawnAs(row("ada"))
        val down = (0 until drawn.height).filter { drawn[0, it] == mark }
        assertEquals(INSET_PX until ROW_PX - INSET_PX, down.first()..down.last(), "from the inset to the inset")
        val across = (0 until drawn.width).filter { drawn[it, ROW_PX / 2] == mark }
        assertEquals(0 until WIDE_PX, across.first()..across.last(), "as wide as the style says")
        assertEquals(mark, drawn[0, INSET_PX], "the corner at the edge is square")
        assertEquals(mark, drawn[0, ROW_PX - INSET_PX - 1], "the corner at the edge is square")
        assertNotEquals(mark, drawn[WIDE_PX - 1, INSET_PX], "the corner away from the edge is round")
        assertNotEquals(mark, drawn[WIDE_PX - 1, ROW_PX - INSET_PX - 1], "the corner away from the edge is round")
    }

    /** Where the row is read from the right, its mark stands at the right, rounded at its left. */
    @Test
    fun from_the_right_the_mark_stands_at_the_right() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Accented(
                        rowAccent = { DataTableTone.Danger },
                        style = DataTableStyle(accentWidth = 4.dp, accentInset = 4.dp, accentCorner = 2.dp)
                    )
                }
            }
        }
        val mark = TOLD_APART.danger.color
        val drawn = drawnAs(row("ada"))
        val last = drawn.width - 1
        val across = (0 until drawn.width).filter { drawn[it, ROW_PX / 2] == mark }
        assertEquals(drawn.width - WIDE_PX..last, across.first()..across.last(), "at the right")
        assertEquals(mark, drawn[last, INSET_PX], "the corner at the edge is square")
        assertNotEquals(mark, drawn[drawn.width - WIDE_PX, INSET_PX], "the corner away from the edge is round")
    }

    /** A record of the list has its mark at its start, and what an open row or record shows under it has none. */
    @Test
    fun a_record_has_its_mark_and_what_a_row_opens_has_none() = runComposeUiTest {
        var layout by mutableStateOf(DataTableLayout.Table)
        setContent {
            ColorPage(colors = TOLD_APART) {
                Accented(rowAccent = { DataTableTone.Danger }, layout = layout, expanded = setOf("ada"))
            }
        }
        val mark = TOLD_APART.danger.color
        listOf(DataTableLayout.Table, DataTableLayout.List).forEach { given ->
            layout = given
            waitForIdle()
            val record = drawnAs(row("ada"))
            assertEquals(mark, record[1, record.height / 2], "the mark of a row in a $given")
            val detail = drawnAs("$TABLE.Detail_ada")
            assertEquals(0, (0 until detail.height).count { detail[1, it] == mark }, "under an open row in a $given")
        }
    }

    /** The mark is only drawn: a screen reader is told of a row with one what it is told of a row without. */
    @Test
    fun a_screen_reader_is_told_nothing_of_the_mark() = runComposeUiTest {
        var accent by mutableStateOf<DataTableTone?>(null)
        setContent {
            ColorPage(colors = TOLD_APART) {
                Accented(rowAccent = { accent }, selects = true, clicks = true)
            }
        }

        fun told(): String = onNodeWithTag(TABLE).printToString(maxDepth = Int.MAX_VALUE)
        val without = told()
        accent = DataTableTone.Danger
        waitForIdle()
        assertEquals(TOLD_APART.danger.color, drawnAs(row("ada"))[1, ROW_PX / 2], "the mark is drawn")
        assertEquals(without, told())
    }
}

private data class Session(
    val id: String,
    val name: String
)

private val SESSIONS = listOf(Session("ada", "Ada"), Session("grace", "Grace"))

/** A table of two rows, 200dp wide: 800 pixels on the colour page. Its header and rows are 24dp tall. */
@Composable
private fun Accented(
    rowAccent: (Session) -> DataTableTone?,
    rowTone: ((Session) -> DataTableTone?)? = null,
    style: DataTableStyle? = null,
    layout: DataTableLayout = DataTableLayout.Table,
    selected: Set<String> = emptySet(),
    selects: Boolean = false,
    expanded: Set<String> = emptySet(),
    pinned: Boolean = false,
    clicks: Boolean = false
) {
    PantrixDataTable(
        rows = SESSIONS,
        columns = listOf(
            DataTableColumn.text(
                key = "name",
                header = "Name",
                width = 80.dp,
                pin = if (pinned) DataTablePin.Start else DataTablePin.None
            ) { it.name },
            DataTableColumn.text(key = "state", header = "State") { "Crashed" }
        ),
        modifier = Modifier.width(200.dp),
        rowKey = { it.id },
        rowTone = rowTone,
        selected = selected,
        onSelectionChange = if (selects) ({}) else null,
        expanded = expanded,
        rowDetail = if (expanded.isEmpty()) null else ({ PantrixText("About ${it.name}") }),
        onRowClick = if (clicks) ({}) else null,
        layout = layout,
        style = LOW.merge(style),
        rowAccent = rowAccent,
        tagKey = "accents"
    )
}

private const val TABLE = "DataTable_accents"

private fun row(key: String): String = "$TABLE.Row_$key"

/** Rows as low as a line, so that the colour page holds them. */
private val LOW = DataTableStyle(headerMinHeight = 24.dp, rowMinHeight = 24.dp, cellVerticalPadding = 2.dp)

/** On the colour page, four pixels to a dp: a row of 24dp, the preset's mark of 3dp, and a style's of 4dp. */
private const val ROW_PX = 96
private const val MARK_PX = 12
private const val WIDE_PX = 16
private const val INSET_PX = 16
