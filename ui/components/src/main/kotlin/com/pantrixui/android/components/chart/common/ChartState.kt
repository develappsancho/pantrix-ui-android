package com.pantrixui.android.components.chart.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

/**
 * What a reader has done to a chart: the series they have put out of sight from its legend, and the place a pointer,
 * a finger or the keys are on.
 *
 * A chart keeps one for itself. A screen that wants to know either, or to say them, makes its own with
 * [rememberChartState] and gives it to the chart. Two charts given the same state are one to their reader: a series
 * hidden in the one is hidden in the other, and the place pointed at in the one is marked in both, where both have
 * it.
 *
 * A chart with axes that is given a `zoom` keeps the part of its places that is in view here too, as [window]: two
 * such charts given the same state are looked at closer together. A Gantt chart keeps the part of its time there,
 * and a scatter chart the part of its values across in [window] and up its side in [valueWindow].
 *
 * To a pie its slices are what its series are to a chart with axes: a slice is put out of sight by its key, and the
 * slice that is pointed at is the selection whose `x` is that key.
 *
 * In a scatter chart the point that is pointed at is the selection whose `series` is the key of its series and whose
 * `x` is its place among that series' rows, counted from nought.
 *
 * @param hidden the keys of the series that are out of sight to begin with.
 */
@Stable
public class ChartState(hidden: Set<String> = emptySet()) {
    /** The keys of the series that are not drawn: what the legend's entries turn on and off. */
    public var hidden: Set<String> by mutableStateOf(hidden)

    /**
     * The place that is pointed at, and the tooltip is shown for: null while none is. A pointer over the chart, a
     * finger on it and the arrow keys set it; a pointer that leaves, and Escape, clear it. Where the chart's tooltip
     * pins (`ChartTooltip.pin`), a place pressed, gone to by the keys or set here by the screen stays, its tooltip
     * open, until the reader closes it or presses another.
     */
    public var selection: ChartSelection? by mutableStateOf(null)

    /**
     * What a mouse over the chart last pointed at by being over it, and nothing where a press, a finger, the keys or
     * the screen set [selection] since: a selection that is not this one is held where the chart's tooltip pins.
     */
    internal var hovered: ChartSelection? by mutableStateOf(null)

    /**
     * Whether the selection is held where the tooltip [pin]s: a place was pressed, gone to by the keys or set by the
     * screen, and not only passed over. A held selection is kept while a mouse moves and when it leaves, and its
     * tooltip has a close.
     */
    internal fun holds(pin: Boolean): Boolean = pin && selection != null && selection != hovered

    /**
     * The part of the chart's places that is in view, from a share of the way along them to another: `0f..1f`, the
     * whole of them, unless the chart is looked at closer. A chart with axes that is given a `zoom` lets its reader
     * change it; a screen changes it with [zoomTo] and [resetZoom].
     */
    public var window: ClosedFloatingPointRange<Float> by mutableStateOf(WHOLE)
        private set

    /** Whether a part of the chart's places, or of its values, is in view, and not all of them. */
    public val zoomed: Boolean get() = window != WHOLE || valueWindow != WHOLE

    /** Puts the series with the key [series] out of sight where it is drawn, and back where it is not. */
    public fun toggle(series: String) {
        hidden = if (series in hidden) hidden - series else hidden + series
    }

    /**
     * Brings the part of the places from [start] to [end] into view, each a share of the way along them from
     * nought to one: `zoomTo(0.5f, 1f)` shows the later half. The two are taken in order and kept within the
     * whole, and a part narrower than a thousandth of it is widened to that.
     */
    public fun zoomTo(
        start: Float,
        end: Float
    ) {
        window = windowOf(start, end)
    }

    /** Shows all the places, and all the values, again. */
    public fun resetZoom() {
        window = WHOLE
        valueWindow = WHOLE
    }

    /** Shows [part], which is a part of the whole already as [windowOf] and its like make one. */
    internal fun show(part: ChartWindow) {
        window = part
    }

    /**
     * Looks [by] times closer, or under one that many times further off, as [zoom] lets it: about the share [at]
     * of all the places, or about the middle of the part in view where none is told.
     */
    internal fun zoomBy(
        zoom: ChartZoom,
        by: Float,
        at: Float? = null
    ) {
        show(window.zoomedBy(by, at ?: ((window.start + window.endInclusive) / 2f), zoom.least))
    }

    /** Moves the part in view along the places by [steps] of [MOVE_STEP] of itself, onwards or, under nought, back. */
    internal fun moveBy(steps: Float) {
        show(window.movedBy(steps * MOVE_STEP * window.share))
    }

    /**
     * The part of the chart's values that is in view up its side, from a share of the way up them to another:
     * `0f..1f`, all of them, unless the chart is looked at closer. Only a scatter chart given a `zoom` looks closer
     * at its values up its side; a screen changes the part with [zoomValuesTo] and [resetZoom].
     */
    public var valueWindow: ClosedFloatingPointRange<Float> by mutableStateOf(WHOLE)
        private set

    /**
     * Brings the part of the values up the chart's side from [start] to [end] into view, each a share of the way
     * up them from nought to one: `zoomValuesTo(0f, 0.5f)` shows the lower half. The two are taken as [zoomTo]
     * takes its two.
     */
    public fun zoomValuesTo(
        start: Float,
        end: Float
    ) {
        valueWindow = windowOf(start, end)
    }

    /** Shows [part] of the values up the chart's side, a part of the whole as [windowOf] and its like make one. */
    internal fun showValues(part: ChartWindow) {
        valueWindow = part
    }

    internal companion object {
        /**
         * The hidden series and the parts in view outlive the screen: what is pointed at is of the moment. The two
         * ends of the part along the places, and the two of the part of the values up the side, are kept as the
         * first four of a list of texts, and the keys of the hidden series after them.
         */
        val Saver: Saver<ChartState, List<String>> = Saver(
            save = { state ->
                listOf(FORM) +
                    listOf(state.window, state.valueWindow).flatMap { listOf("${it.start}", "${it.endInclusive}") } +
                    state.hidden
            },
            restore = { saved ->
                val kept = saved.drop(1)
                val ends = kept.take(ENDS).mapNotNull(String::toFloatOrNull)
                ChartState(kept.drop(ENDS).toSet()).also { state ->
                    if (ends.size == ENDS) {
                        val (start, end) = ends
                        val (low, high) = ends.drop(2)
                        state.zoomTo(start, end)
                        state.zoomValuesTo(low, high)
                    }
                }
            }
        )

        /** The form of a saved state, its first text, so that a later version can tell one an earlier one saved. */
        private const val FORM = "form:1"

        /** Two parts have four ends. */
        private const val ENDS = 4
    }
}

/** How far a step along the places moves the part in view: a quarter of itself. */
internal const val MOVE_STEP = 0.25f

/** How many times closer a press of a key or of a button looks, and how many times further off. */
internal const val ZOOM_STEP = 1.5f

/**
 * A chart's state, kept while the screen is, and its hidden series as long as the screen's saved state is.
 *
 * @param hidden the keys of the series that are out of sight to begin with.
 */
@Composable
public fun rememberChartState(hidden: Set<String> = emptySet()): ChartState =
    rememberSaveable(saver = ChartState.Saver) { ChartState(hidden) }

/**
 * A place on a chart that is pointed at.
 *
 * @property x The place, as the series' rows name it: what their `x` gave. In a pie, the key of the slice. In a
 *   scatter chart, the point's place among its series' rows, counted from nought. In a heatmap, the place among
 *   the chart's data of the datum that fills the cell, counted from nought. In a treemap, the key of the tile.
 * @property series The key of the series that is pointed at there, where the chart tells them apart, and null where
 *   every series at the place is pointed at together, and in a pie.
 */
@Immutable
public data class ChartSelection(
    public val x: Any,
    public val series: String? = null
)

/**
 * A value of a chart, as it is handed to what a screen does with one: a press on it, a tooltip of the screen's own.
 *
 * A slice of a pie is handed over as one too: its key is its `series` and its `x`, its name its `name` and its
 * `label`, and its `text` its value with its share of the whole after it.
 *
 * So is a point of a scatter chart: its `x` is its place among its series' rows, counted from nought, its `label`
 * what the point is called, or its series' name where it is called nothing, and its `value` its value up the chart.
 *
 * So is a cell of a heatmap: its `x` is its datum's place among the chart's data, counted from nought, its `label`
 * its column as the chart writes it and its `name` its row; it is of no series, and its `series` is empty.
 *
 * And a tile of a treemap: its key is its `series` and its `x`, its name its `name` and its `label`, and its
 * `text` its value with its share of the whole after it.
 *
 * A range is handed over as its higher value, with its lower as [from], and its `text` is the two with a dash
 * between them. A step of a waterfall is what the step adds, with the level it starts from as [from]; its `text`
 * has the step's sign. A total of a waterfall is what it comes to. A candle is handed over as its close, with its
 * opening as [from] and the two ends of its wick as [high] and [low]; its `text` is the four, each called by what
 * it is.
 *
 * What a stack comes to at a place, which a tooltip of the place writes after the stack's values, is handed to the
 * tooltip's own content as one too: it is of no series, and its `series` is empty; its name is the theme's word for
 * a total, its `value` the sum of the stack's values and its colour unspecified. In a stack that stands as shares,
 * a value's `text` has its share after it.
 *
 * @property series The key of the series the value is of.
 * @property name The name of that series.
 * @property x Where the value stands, as the series' rows name it.
 * @property label That place as the chart writes it.
 * @property value The value.
 * @property text The value as the chart writes it.
 * @property color The colour the series is drawn in, and for a step of a waterfall the colour of the way it goes.
 * @property from Where the value's mark starts, for a value that is drawn neither from nought nor on a stack: the
 *   lower value of a range, the level a step of a waterfall starts from, and the opening of a candle. Null for any
 *   other value.
 * @property high The highest a candle reached. Null for any other value.
 * @property low The lowest a candle reached. Null for any other value.
 */
@Immutable
public data class ChartPoint(
    public val series: String,
    public val name: String,
    public val x: Any,
    public val label: String,
    public val value: Double,
    public val text: String,
    public val color: Color,
    public val from: Double? = null,
    public val high: Double? = null,
    public val low: Double? = null
)
