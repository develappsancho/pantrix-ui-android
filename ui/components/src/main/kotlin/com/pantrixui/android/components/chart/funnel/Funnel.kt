package com.pantrixui.android.components.chart.funnel

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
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
import com.pantrixui.android.components.chart.tile.TileEnds
import com.pantrixui.android.components.chart.tile.TileFrame
import com.pantrixui.android.components.elements.divider.DividerDash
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

    /** As bars, each as large as it counts for all along its row, in the middle of the chart across it. */
    Bars,

    /**
     * As bars standing on one edge of the chart, each as large as it counts for: on its bottom where the stages stand
     * side by side, and at the edge where lines start where they go down. A product's funnel is read so, each step
     * as tall as its share of those who entered, what it lost since the step before over it ([FunnelLoss]).
     */
    Steps
}

/**
 * How a [PantrixFunnelChart] drawn as bars shows what a stage lost against the stage before it: a box as large as
 * that stage, behind the stage's own bar, so that what the bar does not cover is those who did not go on. In a
 * [FunnelShape.Steps] chart it stands over the bar, and in a [FunnelShape.Bars] one on both of its sides. A funnel
 * drawn as one funnel narrows by itself and draws no box. The first stage has none before it, and a stage larger
 * than the one before it lost nothing.
 *
 * ```
 * FunnelLoss(dash = DividerDash(dash = 4.dp, gap = 3.dp))
 * ```
 *
 * @property color What the box is filled with: the danger role's soft fill, its container, unless given.
 * @property border The colour of the box's edge: the danger role's colour unless given. `Color.Transparent` draws no
 *   edge.
 * @property dash How the edge is broken into dashes, or null for a solid edge. Neither length follows the density.
 * @property writesCount Whether how many were lost is written in the box, where the part the bar leaves of it has room
 *   for it: at the top of what is left over a standing bar, and in the middle of it beside a bar. The tooltip and a
 *   screen reader do not say it: it is the difference of two values they say.
 * @property format How the count is written, given how many were lost: short and signed, `−17.4K`, as a product's
 *   funnel writes a drop. Left out, as the stages' values are written, or in the theme's whole numbers where the
 *   stages write none.
 * @property countColor The colour the count is written in: the chart's label colour unless given, as the danger
 *   role's colour for a drop that is to be seen.
 * @property countWeight The weight the count is written in: the chart's type's own unless given.
 */
@Immutable
public class FunnelLoss(
    public val color: Color = Color.Unspecified,
    public val border: Color = Color.Unspecified,
    public val dash: DividerDash? = null,
    public val writesCount: Boolean = true,
    public val format: ((Double) -> String)? = null,
    public val countColor: Color = Color.Unspecified,
    public val countWeight: FontWeight? = null
) {
    private val all: List<Any?> get() = listOf(color, border, dash, writesCount, format, countColor, countWeight)

    override fun equals(other: Any?): Boolean = this === other || (other is FunnelLoss && all == other.all)

    override fun hashCode(): Int = all.hashCode()

    override fun toString(): String = "FunnelLoss(color=$color, border=$border, dash=$dash, " +
        "writesCount=$writesCount, countColor=$countColor, countWeight=$countWeight)"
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
 * The chart is given its [stages], in the order they follow one another. The largest is as wide as the chart, and each
 * narrows down to the width of the one after it, so that the stages make one funnel; the last keeps its width. A stage
 * that is larger than the one before it widens instead: the funnel draws what it is given. Drawn as [FunnelShape.Bars],
 * each stage is a bar as wide as it counts for, and drawn as [FunnelShape.Steps] each bar stands on the chart's edge. A
 * funnel whose [orientation] is horizontal lays its stages side by side from where lines start, each as tall as it
 * counts for. Drawn as bars, a funnel given a [loss] shows what each stage lost against the one before it.
 *
 * **Around a stage.** [stageHead] and [stageFoot] put what the caller has of a stage at its two ends, outside the
 * chart's plot: over and under its column where the stages stand side by side, as a step's reach over it and its
 * number and name under it, and before and after its row where they go down. The plot gives them the room they ask
 * for. They are the caller's: they are not in the chart's file where it is taken out of the app, and a screen reader
 * reads them where they stand, before and after the stages.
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
 * **To a screen reader** the chart is its [description], then each stage with its name, its value and its shares, in
 * their order: a share says which stage it is of, but where the funnel writes the first stage's alone. What the keys go
 * to is said as they go to it.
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
 * @param shape how the stages are drawn: as one funnel, or as bars.
 * @param orientation which way the stages follow one another: down the chart, one under another, or across it, side by
 *   side from where lines start.
 * @param rate which shares a stage's value is written with: of the first stage, of the stage before it, or both.
 *   At a stage they stand in brackets after the value, two of them apart by a dot; to a tooltip and a screen reader
 *   one of the stage before it, and each of two, says which it is (`PantrixStrings.shareOfFirst` and
 *   `shareOfPrevious`).
 * @param loss how a funnel drawn as bars shows what each stage lost against the one before it, or null for nothing.
 * @param labels what is written at the stages: each stage's name and its value, written as `format` says or in
 *   the theme's language where it says nothing, with its shares. `null` writes nothing at them.
 * @param stageHead what stands at a stage's start, outside the plot: over its column where the stages stand side by
 *   side, its foot on the plot's edge, and before its row, in its middle, where they go down. Given the chart's label
 *   colour and the caption type, which it may set otherwise. Null for nothing there.
 * @param stageFoot what stands at a stage's end, outside the plot: under its column, or after its row. As
 *   [stageHead] otherwise.
 * @param tooltip what is shown for the stage that is pointed at: its name and its value with its shares. With both
 *   shares the value stands alone on the stage's row and each share on a row of its own under it, which a tooltip
 *   of the caller's own is handed as a point of the stage named by the share, with the share as its value and no
 *   text. A stage has no place to share and no line through it: `shared` and `crosshair` are not read. `null`
 *   shows none.
 * @param export what lets the reader take the chart out of the app as a PNG, an SVG or a PDF: a button over the
 *   chart makes the file of it as it is and hands it over (see `ChartExport`). `null`, the chart has no such
 *   button.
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
    shape: FunnelShape = FunnelShape.Funnel,
    orientation: Orientation = Orientation.Vertical,
    rate: FunnelRate = FunnelRate.First,
    loss: FunnelLoss? = null,
    labels: ChartDataLabels? = ChartDataLabels(),
    stageHead: (@Composable (FunnelStage) -> Unit)? = null,
    stageFoot: (@Composable (FunnelStage) -> Unit)? = null,
    tooltip: ChartTooltip? = ChartTooltip(),
    export: ChartExport? = null,
    empty: (@Composable () -> Unit)? = null,
    state: ChartState = rememberChartState(),
    description: String? = null,
    onSelect: ((ChartPoint) -> Unit)? = null,
    style: ChartStyle? = null,
    colors: ChartColors? = null,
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
    val theme = PantrixTheme.colors
    val lost = remember(loss, theme, shape) { loss?.takeIf { shape != FunnelShape.Funnel }?.paintedBy(theme) }
    val horizontal = orientation == Orientation.Horizontal
    val drawn = remember(shape, horizontal, lost) {
        FunnelDrawn(shape != FunnelShape.Funnel, horizontal, standing = shape == FunnelShape.Steps, loss = lost)
    }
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
            export = export,
            ends = stageEnds(stages, horizontal, stageHead, stageFoot)
        ),
        state = state,
        description = description ?: strings.chartOf(stages.map { it.name }),
        onSelect = onSelect,
        modifier = modifier
    )
}

/** What stands at the stages' two ends, where the caller gives anything: the stage of a place, by its place. */
private fun stageEnds(
    stages: List<FunnelStage>,
    horizontal: Boolean,
    head: (@Composable (FunnelStage) -> Unit)?,
    foot: (@Composable (FunnelStage) -> Unit)?
): TileEnds? = if (head == null && foot == null) {
    null
} else {
    TileEnds(
        turned = horizontal,
        head = head?.let { slot -> { index -> stages.getOrNull(index)?.let { slot(it) } } },
        foot = foot?.let { slot -> { index -> stages.getOrNull(index)?.let { slot(it) } } }
    )
}
