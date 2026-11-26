package com.pantrixui.android.components.chart.heatmap

/**
 * The rows of data a heatmap is given, read once: its columns and its rows in the order they are first named, and
 * for each cell the datum that fills it.
 *
 * A datum whose value is no number, or has no end, fills no cell. Of two that name the same cell, the later is the
 * cell's.
 *
 * @property columns What the data's `x` names, each once, in the order it is first named.
 * @property rows What its `y` names, in the same way.
 * @property values Each datum's value, or what is no number where it has none to fill a cell with.
 */
internal class HeatmapModel(
    val columns: List<Any>,
    val rows: List<Any>,
    val values: List<Double>,
    private val columnOf: List<Int>,
    private val rowOf: List<Int>
) {
    /** The datum that fills each cell, row after row, or -1 for a cell that nothing fills. */
    private val owners: List<Int> = MutableList(columns.size * rows.size) { NO_DATUM }.also { cells ->
        values.forEachIndexed { index, value ->
            if (!value.isNaN()) cells[rowOf[index] * columns.size + columnOf[index]] = index
        }
    }

    /** The data that fill a cell, row after row and along each row in its columns' order. */
    val filled: List<Int> = owners.filter { it >= 0 }
    private val fills: Set<Int> = filled.toSet()

    /** The least and the most of the values that fill a cell, or null where none does. */
    val least: Double? = filled.minOfOrNull { values[it] }
    val most: Double? = filled.maxOfOrNull { values[it] }

    /** The datum that fills the cell at [column] and [row], or -1 where nothing does. */
    fun owner(
        column: Int,
        row: Int
    ): Int = owners[row * columns.size + column]

    /** The column and the row of the cell the datum [index] fills, or null where it fills none. */
    fun cellOf(index: Int): Pair<Int, Int>? = if (index in fills) columnOf[index] to rowOf[index] else null
}

/** Reads [data] into a model: where each datum stands, by [x] and [y], and its [value]. */
internal fun <T> heatmapModel(
    data: List<T>,
    x: (T) -> Any,
    y: (T) -> Any,
    value: (T) -> Number?
): HeatmapModel {
    val columns = LinkedHashMap<Any, Int>()
    val rows = LinkedHashMap<Any, Int>()
    val columnOf = data.map { datum -> columns.getOrPut(x(datum)) { columns.size } }
    val rowOf = data.map { datum -> rows.getOrPut(y(datum)) { rows.size } }
    val values = data.map { datum -> value(datum)?.toDouble()?.takeIf(Double::isFinite) ?: Double.NaN }
    return HeatmapModel(columns.keys.toList(), rows.keys.toList(), values, columnOf, rowOf)
}

/** What a cell that nothing fills has for its datum. */
private const val NO_DATUM = -1
