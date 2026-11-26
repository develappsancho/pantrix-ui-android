package com.pantrixui.android.components.chart.funnel

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPattern
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.common.chartOf
import com.pantrixui.android.components.chart.common.drawsPatterns
import com.pantrixui.android.components.chart.common.orTheme
import com.pantrixui.android.components.chart.common.rememberChartState
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.components.chart.tile.TileBox
import com.pantrixui.android.components.chart.tile.TileFrame
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * One stage of a [PantrixFunnelChart]: a step of what is followed, and how many reached it.
 *
 * ```
 * FunnelStage("signups", "Sign-ups", 1240)
 * ```
 *
 * @property key What tells the stage from the others of its funnel, and stays the same while its value changes:
 *   what a selection names, and what an event reports. Written as a test tag's key is, in small letters and digits.
 * @property name What the stage is called: at the stage, in the tooltip and to a screen reader.
 * @property value How many reached the stage. One that is no number, has no end or is under nought counts for
 *   nothing.
 * @property color The colour the stage is drawn in. Left out, it is the theme's chart colour for its place among
 *   the stages.
 * @property pattern The texture the stage is drawn with besides its colour. Left out, none, and where the chart's
 *   patterns are on (`ChartStyle.patterns`), its turn by its place among the stages: none for the first.
 */
@Immutable
public class FunnelStage(
    public val key: String,
    public val name: String,
    public val value: Number,
    public val color: Color = Color.Unspecified,
    public val pattern: ChartPattern? = null
) {
    /** Everything a stage is: two that agree in all of it are one stage. */
    private val all: List<Any?> get() = listOf(key, name, value.toDouble(), color, pattern)

    override fun equals(other: Any?): Boolean = this === other || (other is FunnelStage && all == other.all)

    override fun hashCode(): Int = all.hashCode()

    override fun toString(): String = "FunnelStage(key=$key, name=$name, value=$value)"
}

/** How the stages of a [PantrixFunnelChart] are drawn. */
public enum class FunnelShape {
    /** As one funnel: each stage narrows or widens to the size of the stage after it. */
    Funnel,

    /** As bars, each as large as it counts for all along its row. */
    Bars
}

/** Which shares a stage's value is written with in a [PantrixFunnelChart]. */
public enum class FunnelRate {
    /** Of the first stage: how much of all that was followed reached it. */
    First,

    /** Of the stage before it: how much of those that reached that one went on to it. The first stage has none. */
    Previous,

    /** Of the first stage and of the stage before it. */
    Both
}

/**
 * A funnel: the stages of something that fewer and fewer get through, one under another, each as wide as the
 * number that reached it. It shows where the others were lost: the visitors who signed up, the sign-ups who
 * tried, the trials who paid.
 *
 * The chart is given its [stages], in the order they follow one another. The largest is as wide as the chart,
 * and each narrows down to the width of the one after it, so that the stages make one funnel; the last keeps its
 * width. A stage that is larger than the one before it widens instead: the funnel draws what it is given. Drawn as
 * [FunnelShape.Bars], each stage is a bar as wide as it counts for. A [horizontal] funnel lays its stages side by
 * side from where lines start, each as tall as it counts for.
 *
 * A stage has its name and its value written in it, the value with its shares after it as [rate] says, in the one
 * of black and white that reads better on its colour. A stage too small for them has them beside it, or under it
 * in a horizontal funnel, the name over the value where its column is too narrow for one line; where they have room
 * in none of these places its name is written by itself, and a stage with no room for that has nothing. The
 * [tooltip] and a screen reader always have both.
 *
 * **Pointing at a stage.** A pointer over a stage's row points at it; a finger does by a tap, and a tap on the
 * stage it points at lets go of it. With the keyboard the chart is one stop for Tab: the arrows go from stage to
 * stage, up and down, or right and left in a horizontal funnel; Home and End go to the first and the last, and
 * Escape lets go. The stage is ringed, the tooltip shown for it, and it is told to [state], as a selection whose
 * `x` is the stage's key. A press, Enter or Space on it calls [onSelect].
 *
 * **To a screen reader** the chart is its [description], then each stage with its name, its value and its shares,
 * in their order: a share says which stage it is of, but where the funnel writes the first stage's alone.
 *
 * **Its size.** The chart is as wide as it is given room, and as tall as its modifier says or, given no height,
 * as the chart's style says.
 *
 * ```
 * PantrixFunnelChart(
 *     stages = listOf(
 *         FunnelStage("visits", "Visits", 3000),
 *         FunnelStage("signups", "Sign-ups", 1240),
 *         FunnelStage("paid", "Paid", 310)
 *     ),
 *     description = "From a visit to a payment",
 *     tagKey = "sales"
 * )
 * ```
 *
 * @param stages the stages, in the order they follow one another. Their keys tell them apart, and two with one
 *   key are refused.
 * @param modifier the chart's modifier. A height here is the chart's.
 * @param labels what is written at the stages: each stage's name and its value, written as `format` says or in
 *   the theme's language where it says nothing, with its shares. `null` writes nothing at them.
 * @param tooltip what is shown for the stage that is pointed at: its name and its value with its shares. With both
 *   shares the value stands alone on the stage's row and each share on a row of its own under it, which a tooltip
 *   of the caller's own is handed as a point of the stage named by the share, with the share as its value and no
 *   text. A stage has no place to share and no line through it: `shared` and `crosshair` are not read. `null`
 *   shows none.
 * @param empty what the chart shows while it has no value to draw, in the place of the theme's words for it ("No
 *   data"), which a screen reader is then not told either. `null` writes the words.
 * @param state what the reader points at: the chart's own where none is given.
 * @param description what the chart shows, in a few words, for a screen reader: the first thing it says of the
 *   chart. Left out, the chart is announced by the names of its stages.
 * @param onSelect called with the stage that is pressed: its key is its `series` and its `x`, its name its `name`
 *   and its `label`, and its `text` its value with its shares after it.
 * @param style this chart's own geometry: the fields set here, with the theme's for the rest. Two stages are a
 *   `sliceGap` apart.
 * @param colors this chart's own colours, where they are not the theme's.
 * @param shape how the stages are drawn: as one funnel, or as bars.
 * @param horizontal whether the stages stand side by side, from where lines start, and not one under another.
 * @param rate which shares a stage's value is written with: of the first stage, of the stage before it, or both.
 *   At a stage they stand in brackets after the value, two of them apart by a dot; to a tooltip and a screen reader
 *   one of the stage before it, and each of two, says which it is (`PantrixStrings.shareOfFirst` and
 *   `shareOfPrevious`).
 * @param export what lets the reader take the chart out of the app as a PNG, an SVG or a PDF: a button over the
 *   chart makes the file of it as it is and hands it over (see `ChartExport`). `null`, the chart has no such
 *   button.
 * @param tagKey the chart's automation key: the chart is `Funnel_<tagKey>`, its stages together
 *   `Funnel_<tagKey>.Plot`, a stage `Funnel_<tagKey>.Stage_<number>`, counted from one, and the tooltip
 *   `Funnel_<tagKey>.Tooltip`. A press on a stage is reported as a `Funnel` `select` event with the stage's key.
 *   Nothing of the values is reported.
 */
@PantrixComponent(
    name = "FunnelChart",
    category = "chart",
    description = "The stages of something that fewer and fewer get through, one under another, each as wide as " +
        "the number that reached it, with its share of the first, a tooltip for the stage pointed at and every " +
        "stage reachable by keys and by a screen reader.",
    keywords = ["conversion", "sales funnel", "pipeline", "drop off", "stages"]
)
@PantrixExample(
    title = "From a visit to a payment",
    code = """
PantrixFunnelChart(
    stages = listOf(
        FunnelStage("visits", stringResource(R.string.visits), report.visits),
        FunnelStage("signups", stringResource(R.string.signups), report.signups),
        FunnelStage("trials", stringResource(R.string.trials), report.trials),
        FunnelStage("paid", stringResource(R.string.paid), report.paid)
    ),
    description = stringResource(R.string.sales_funnel),
    tagKey = "sales"
)
"""
)
@PantrixExample(
    title = "Values written short, and a stage that is pressed",
    code = """
val strings = PantrixTheme.strings
PantrixFunnelChart(
    stages = steps.map { FunnelStage(it.id, it.name, it.count) },
    labels = ChartDataLabels(format = { strings.compact(it) }),
    onSelect = { stage -> openStep(stage.series) },
    tagKey = "checkout"
)
"""
)
@Composable
public fun PantrixFunnelChart(
    stages: List<FunnelStage>,
    modifier: Modifier = Modifier,
    labels: ChartDataLabels? = ChartDataLabels(),
    tooltip: ChartTooltip? = ChartTooltip(),
    empty: (@Composable () -> Unit)? = null,
    state: ChartState = rememberChartState(),
    description: String? = null,
    onSelect: ((ChartPoint) -> Unit)? = null,
    style: ChartStyle? = null,
    colors: ChartColors? = null,
    shape: FunnelShape = FunnelShape.Funnel,
    horizontal: Boolean = false,
    rate: FunnelRate = FunnelRate.First,
    export: ChartExport? = null,
    tagKey: String? = null
) {
    val tag = rememberPantrixTestTag("Funnel", tagKey = tagKey)
    val resolved = PantrixTheme.style(ChartStyle, style)
    val paint = colors.orTheme()
    val patterns = resolved.drawsPatterns()
    val look = remember(resolved, paint, tag, patterns) { ChartLook(resolved, paint, tag, patterns = patterns) }
    val strings = PantrixTheme.strings
    val model = remember(stages) { FunnelModel(stages) }
    val words = remember(strings, tooltip?.format, labels, rate) { FunnelWords(strings, tooltip?.format, labels, rate) }
    val drawn = remember(shape, horizontal) { FunnelDrawn(shape == FunnelShape.Bars, horizontal) }
    val parts = remember(model, look, words, drawn) { FunnelParts(model, look, words, drawn) }
    TileBox(
        parts = parts,
        frame = TileFrame(
            legend = null,
            side = null,
            tooltip = tooltip,
            component = "Funnel",
            part = "Stage",
            empty = empty,
            export = export
        ),
        state = state,
        description = description ?: strings.chartOf(stages.map { it.name }),
        onSelect = onSelect,
        modifier = modifier
    )
}
