package com.pantrixui.android.components.data.datatable

import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.common.PreviewPage
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun DataTablePreview() {
    DataTableSample(dark = false)
}

@Preview
@Composable
private fun DataTableDarkPreview() {
    DataTableSample(dark = true)
}

/** A table inside an edge, ordered by its total, with its second row chosen and what is chosen written over it. */
@Composable
private fun DataTableSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixDataTable(
            rows = ROWS,
            columns = COLUMNS,
            rowKey = { it.name },
            sort = listOf(DataTableSort("total", descending = true)),
            onSortChange = {},
            selected = setOf("Grace"),
            onSelectionChange = {},
            toolbar = { PantrixText(PantrixTheme.strings.selectedCount(1)) },
            variant = DataTableVariant.Bordered,
            layout = DataTableLayout.Table
        )
    }
}

/** A row of the table: a name, which is its key, a city and a total. */
private data class Guest(
    val name: String,
    val city: String,
    val total: Int
)

private val ROWS = listOf(
    Guest(name = "Ada", city = "London", total = 1240),
    Guest(name = "Grace", city = "New York", total = 320),
    Guest(name = "Alan", city = "London", total = 8750)
)

/** Three columns narrow enough to stand side by side beside a box; the total sorts. */
private val COLUMNS = listOf(
    DataTableColumn.text<Guest>(key = "name", header = "Name", weight = 0.8f, minWidth = 60.dp) { it.name },
    DataTableColumn.text(key = "city", header = "City", weight = 1.1f, minWidth = 60.dp) { it.city },
    DataTableColumn.text(
        key = "total",
        header = "Total",
        weight = 1.1f,
        minWidth = 60.dp,
        alignment = Alignment.End,
        comparator = compareBy { it.total }
    ) { it.total.toString() }
)
