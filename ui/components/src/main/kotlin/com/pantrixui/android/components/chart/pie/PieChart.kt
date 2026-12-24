package com.pantrixui.android.components.chart.pie

import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartEmpty
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartLegendEntries
import com.pantrixui.android.components.chart.common.ChartLegendPosition
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPattern
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartReport
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.common.ChartTooltipCard
import com.pantrixui.android.components.chart.common.ChartWithTools
import com.pantrixui.android.components.chart.common.ChartWriting
import com.pantrixui.android.components.chart.common.LegendEntry
import com.pantrixui.android.components.chart.common.SaidByKeys
import com.pantrixui.android.components.chart.common.Swatch
import com.pantrixui.android.components.chart.common.Texture
import com.pantrixui.android.components.chart.common.ValuesInMotion
import com.pantrixui.android.components.chart.common.WHOLE_TURN
import com.pantrixui.android.components.chart.common.chartOf
import com.pantrixui.android.components.chart.common.checkChartContrast
import com.pantrixui.android.components.chart.common.drawNoData
import com.pantrixui.android.components.chart.common.drawsPatterns
import com.pantrixui.android.components.chart.common.exportTools
import com.pantrixui.android.components.chart.common.orTheme
import com.pantrixui.android.components.chart.common.patternOf
import com.pantrixui.android.components.chart.common.rememberChartReport
import com.pantrixui.android.components.chart.common.rememberChartState
import com.pantrixui.android.components.chart.common.rememberChartWriting
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.components.chart.export.PictureLegend
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * A slice of a [PantrixPieChart]: one of the parts of the whole the pie shows.
 *
 * ```
 * PieSlice("search", "Search", 310)
 * ```
 *
 * Two are the same slice where everything they were built from is the same; a whole number and the same number
 * with a fraction of nought are one value.
 *
 * @property key What tells the slice from the others of its pie, and stays the same while its value changes: what
 *   the legend keeps a hidden slice by, what a selection names, and what an event reports. Written as a test tag's
 *   key is, in small letters and digits.
 * @property name What the slice is called: in the legend, in the tooltip and to a screen reader.
 * @property value How much the slice is of the whole. A slice whose value is no number, or is not over nought, has
 *   no part of the pie: a share of a whole is no less than nothing.
 * @property color The colour the slice is drawn in. Left out, it is the theme's chart colour for its place among
 *   the slices of the pie: the first of them for the first.
 * @property pattern The texture the slice is drawn with besides its colour. Left out, none, and where the chart's
 *   patterns are on (`ChartStyle.patterns`), its turn by its place among the slices: none for the first.
 */
@Immutable
public class PieSlice(
    public val key: String,
    public val name: String,
    public val value: Number?,
    public val color: Color = Color.Unspecified,
    public val pattern: ChartPattern? = null
) {
    /** Everything a slice is: two that agree in all of it are one slice. */
    private val all: List<Any?> get() = listOf(key, name, value?.toDouble(), color, pattern)

    override fun equals(other: Any?): Boolean = this === other || (other is PieSlice && all == other.all)

    override fun hashCode(): Int = all.hashCode()

    override fun toString(): String = "PieSlice(key=$key, name=$name, value=$value)"
}

/** The order a pie's slices lie in, from where they begin. */
public enum class PieSort {
    /** As they are given. */
    Given,

    /** The largest first. */
    Descending,

    /** The smallest first. */
    Ascending
}

/**
 * How a pie gathers its smallest slices into one, so that a crowd of slivers is read as one slice: every slice that
 * is less of the whole than [share] goes into a slice after all the others, which the tooltip and a screen reader
 * open into the slices it holds. A single slice that small keeps its own place.
 *
 * ```
 * PieOthers(share = 0.05f)
 * ```
 *
 * The gathered slice's key is `others`: a pie that gathers keeps that key for it, and refuses a slice of its own
 * with it. Its legend's entry takes the gathered slices out together.
 *
 * @property share How much of the whole a slice is at the least to stand on its own: three hundredths, and from
 *   nought, where none is gathered, to one.
 * @property name What the gathered slice is called. Left out, it is the theme's word for it (`PantrixStrings.others`,
 *   "Other").
 * @property color The gathered slice's colour. Left out, it is the theme's chart colour for its place: the last.
 */
@Immutable
public class PieOthers(
    public val share: Float = 0.03f,
    public val name: String? = null,
    public val color: Color = Color.Unspecified
) {
    init {
        require(share in 0f..1f) { "A slice is a share of the whole from nought to one: $share" }
    }

    /** Everything a gathering is: two that agree in all of it gather alike. */
    private val all: List<Any?> get() = listOf(share, name, color)

    override fun equals(other: Any?): Boolean = this === other || (other is PieOthers && all == other.all)

    override fun hashCode(): Int = all.hashCode()

    override fun toString(): String = "PieOthers(share=$share, name=$name, color=$color)"
}

/**
 * A pie chart: the parts of a whole as the slices of a disc, each as much of the turn as its value is of their sum.
 * With a [hole] in its middle it is a ring, a donut, which has room in the hole for a total or a title.
 *
 * The pie is given its [slices], each with a key, a name and a value. They lie in the order they are given, or
 * the order [sort] says, clockwise from [startAngle], and take a whole turn or the [sweepAngle] it is given: half of
 * one for a half pie. Each is in the theme's chart colour for its place unless it names its own. A slice whose value
 * is no number, or is not over nought, has no part of the pie, and keeps its place in the legend. Where the pie is
 * given [others], its smallest slices are gathered into one, last.
 *
 * Around the pie stand the parts a chart with axes has, each given by what describes it and taken away by `null`:
 * the [legend], which lists the slices and takes one out of the pie when its entry is pressed, and the [tooltip],
 * which shows the value of the slice that is pointed at and its share of the whole.
 *
 * **Pointing at a slice.** A pointer over a slice points at it; a finger does by a tap, and a tap on the slice it
 * points at lets go of it. With the keyboard the pie is one stop for Tab: the arrows go from slice to slice round
 * the pie, and past the last to the first again, Home and End to the first and the last, and Escape lets go. The
 * slice stands out past the pie's rim, the tooltip is shown for it, and it is told to [state]. A press, Enter or
 * Space on it calls [onSelect].
 *
 * **To a screen reader** the pie is its [description], then each slice with its value and its share, in the slices'
 * order; the legend's entries are switches. What the keys go to is said as they go to it.
 *
 * **Its size.** The chart is as wide as it is given room. A height on its modifier is the whole chart's, the
 * legend's with it; given none, it is as tall as the chart's style says and a legend above or under it adds its
 * own. The pie is the largest that has room in what the legend leaves, in the middle of it: of a half pie, the half
 * that is drawn. Where its labels are written outside it, it keeps room for them at its sides, and where that room
 * would leave it less than half as large, it writes on its slices only.
 *
 * The pie turns the same way in a language read from the right; its legend and its tooltip follow the reading
 * direction.
 *
 * ```
 * PantrixPieChart(
 *     slices = listOf(
 *         PieSlice("direct", "Direct", 420),
 *         PieSlice("search", "Search", 310),
 *         PieSlice("social", "Social", 150)
 *     ),
 *     hole = 0.6f,
 *     description = "Visits by where they came from",
 *     tagKey = "sources"
 * )
 * ```
 *
 * @param slices the slices, in the order they lie in the pie where [sort] keeps it, clockwise from [startAngle]. Their
 *   keys tell them apart, and two with one key are refused.
 * @param modifier the chart's modifier. A height here is the chart's, the legend's with it.
 * @param hole how much of the pie's radius is cut out of its middle: nought for a whole pie, and six tenths for a
 *   ring with room to write in. No more than nine tenths.
 * @param startAngle where the first slice begins, in degrees clockwise from twelve o'clock: 270 begins at nine
 *   o'clock.
 * @param sweepAngle how many degrees the slices take together: a whole turn, 360, or 180 for a half pie, from over
 *   nought up to a whole turn.
 * @param sort the order the slices lie in: as given, the largest first or the smallest first.
 * @param others how the smallest slices are gathered into one. `null` gathers none.
 * @param center what stands in the hole of a ring: a total, a title. It has the largest box the hole holds, of a
 *   half ring in the half that is drawn. A whole pie has no place for it.
 * @param labels what is written about the slices: each slice's share of the whole, or its value as the labels'
 *   `format` writes it. On a slice it is written in black or white, whichever reads on the slice; outside it, the
 *   slice's name comes before it, with a line in the slice's colour leading to it. Their `position` says where:
 *   `Outside` outside every slice, `Auto` on each slice that holds its words and outside the others, and any other on
 *   the slices only, where a slice too small to hold its words has none. Words outside stand in a column at each
 *   side; where a side has no room for all of them, one under another, the smallest slices there have none. `null`
 *   writes nothing about them.
 * @param legend where the names of the slices stand. `null` shows none.
 * @param tooltip what is shown for the slice that is pointed at: its value, as the tooltip's `format` writes it or
 *   in the theme's language, and its share of the whole. `null` shows none. Whether a tooltip is `shared` and
 *   whether it has a `crosshair` say nothing to a pie.
 * @param export what lets the reader take the chart out of the app as a PNG, an SVG or a PDF: a button over the
 *   chart makes the file of it as it is and hands it over (see `ChartExport`). `null`, the chart has no such
 *   button. What stands in the hole, [center], is not in the file.
 * @param empty what the chart shows while it has no value to draw, in the place of the theme's words for it ("No
 *   data"), which a screen reader is then not told either. `null` writes the words.
 * @param state what the reader has hidden and what they point at: the chart's own where none is given. A slice is
 *   hidden by its key, and pointed at by a selection whose `x` is its key.
 * @param description what the pie shows, in a few words, for a screen reader: the first thing it says of the
 *   chart. Left out, the chart is announced by the names of its slices.
 * @param onSelect called with the slice that is pressed: its key as the point's `series` and its `x`, its name, its
 *   value, and what the pie writes for it.
 * @param style this chart's own geometry: the fields set here, with the theme's for the rest.
 * @param colors this chart's own colours, where they are not the theme's.
 * @param tagKey the chart's automation key: the chart is `PieChart_<tagKey>`, the pie `PieChart_<tagKey>.Plot`, a
 *   slice `PieChart_<tagKey>.Slice_<number>` counted from one, the legend's entry of a slice
 *   `PieChart_<tagKey>.Legend_<slice's key>` and the tooltip `PieChart_<tagKey>.Tooltip`. A press on a slice is
 *   reported as a `PieChart` `select` event with the slice's key, and a press on a legend's entry as a `toggle`
 *   event with the key and whether the slice is shown. Nothing of the values is reported.
 */
@PantrixComponent(
    name = "PieChart",
    category = "chart",
    description = "The parts of a whole as the slices of a pie, or of a ring with a total in its middle, with a " +
        "legend that takes slices out and brings them back, a tooltip for the slice pointed at, and every slice " +
        "reachable by keys and by a screen reader.",
    keywords = ["donut chart", "doughnut", "ring chart", "share", "proportion", "slices"]
)
@PantrixExample(
    title = "The shares of a whole",
    code = """
PantrixPieChart(
    slices = sources.map { PieSlice(it.id, it.name, it.visits) },
    description = stringResource(R.string.visits_by_source),
    tagKey = "sources"
)
"""
)
@PantrixExample(
    title = "A ring with its total in the middle and the shares written on it",
    code = """
PantrixPieChart(
    slices = sources.map { PieSlice(it.id, it.name, it.visits) },
    hole = 0.6f,
    center = { PantrixText(text = total, style = PantrixTheme.typography.title) },
    labels = ChartDataLabels(),
    legend = ChartLegend(position = ChartLegendPosition.End),
    tagKey = "sources"
)
"""
)
@Composable
public fun PantrixPieChart(
    slices: List<PieSlice>,
    modifier: Modifier = Modifier,
    hole: Float = 0f,
    startAngle: Float = 0f,
    sweepAngle: Float = 360f,
    sort: PieSort = PieSort.Given,
    others: PieOthers? = null,
    center: (@Composable () -> Unit)? = null,
    labels: ChartDataLabels? = null,
    legend: ChartLegend? = ChartLegend(),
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
    require(hole in 0f..MOST_HOLE) { "A pie's hole is from nought to nine tenths of its radius: $hole" }
    require(sweepAngle > 0f && sweepAngle <= WHOLE_TURN) { "A pie takes some of a turn, and no more: $sweepAngle" }
    val tag = rememberPantrixTestTag("PieChart", tagKey = tagKey)
    val resolved = PantrixTheme.style(ChartStyle, style)
    val paint = colors.orTheme()
    val patterns = resolved.drawsPatterns()
    val look = remember(resolved, paint, tag, patterns) { ChartLook(resolved, paint, tag, patterns = patterns) }
    val strings = PantrixTheme.strings
    val model = remember(slices, sort, others, strings.others) { pieModelOf(slices, sort, others, strings.others) }
    val words = remember(strings, tooltip?.format, labels) { PieWords(strings, tooltip?.format, labels) }
    val turn = PieTurn(startAngle, sweepAngle)
    val pie = remember(model, state.hidden, look, words, turn) { PieParts(model, state.hidden, look, words, turn) }
    val entries = legend?.takeIf { it.always || slices.size > 1 }?.let { remember(pie) { pie.entries() } }
    PieBox(
        pie = pie,
        frame = PieFrame(hole, center.takeIf { hole > 0f }, legend.takeIf { entries != null }, tooltip, empty, export),
        entries = entries.orEmpty(),
        state = state,
        description = description ?: strings.chartOf(slices.map { it.name }),
        onSelect = onSelect,
        modifier = modifier
    )
}

/**
 * What stands about a pie and in it.
 *
 * @property hole How much of its radius is cut out of its middle.
 * @property center What stands in the hole, where there is a hole and something to stand in it.
 * @property legend The legend, where the pie has one.
 * @property tooltip The tooltip, where it has one.
 * @property empty What the chart shows while it has no value to draw, in the place of the theme's words for it.
 * @property export What lets the reader take the chart out of the app as a file, where it can be.
 */
@Stable
private class PieFrame(
    val hole: Float,
    val center: (@Composable () -> Unit)?,
    val legend: ChartLegend?,
    val tooltip: ChartTooltip?,
    val empty: (@Composable () -> Unit)? = null,
    val export: ChartExport? = null
)

/**
 * What a pie is drawn with.
 *
 * @property holder Where the pie was last laid out.
 * @property writing What is written on its slices.
 * @property moving Its values, on their way where they are changing.
 * @property sizes How large the words written about its slices are, where any are.
 * @property gliding Where the words outside it are, on their way where its values are changing.
 */
@Stable
private class PieScene(
    val holder: PieHolder,
    val writing: ChartWriting,
    val moving: ValuesInMotion,
    val sizes: PieLabelSizes?,
    val gliding: GlidingLabels = GlidingLabels()
)

/** The chart itself: its legend, the pie, the boxes a screen reader finds its slices by, and its tooltip. */
@Composable
private fun PieBox(
    pie: PieParts,
    frame: PieFrame,
    entries: List<LegendEntry>,
    state: ChartState,
    description: String,
    onSelect: ((ChartPoint) -> Unit)?,
    modifier: Modifier
) {
    val look = pie.look
    val legend = frame.legend
    val holder = remember { PieHolder() }
    val moving = rememberPieMotion(pie)
    val gliding = remember { GlidingLabels() }
    val report = rememberChartReport(look.tag, component = "PieChart", what = "slice")
    val writing = rememberChartWriting()
    val sizes = remember(pie, writing) { pie.labelSizes(writing) }
    val policy = rememberPiePolicy(pie, sizes, legend, frame.hole, holder, state)
    // A screen reader goes through the chart's parts in the order they are built, as the keys go through them in
    // the order they are placed (PieMeasurePolicy): the legend before the pie where it stands above it or where
    // lines start, and after it otherwise.
    val legendFirst = legend?.position == ChartLegendPosition.Top || legend?.position == ChartLegendPosition.Start
    val legendEntries: @Composable () -> Unit = {
        if (legend != null) {
            ChartLegendEntries(
                entries = entries,
                legend = legend,
                look = look,
                onToggle = { key ->
                    state.toggle(key)
                    report.toggled(key, shown = key !in state.hidden)
                },
                modifier = Modifier.layoutId(PieSlot.Legend)
            )
        }
    }
    val noData = PantrixTheme.strings.noData.takeIf { pie.arcs.isEmpty() }
    val tools = exportTools(frame.export, look, report) { of ->
        // The values as they are: a picture is of the chart, not of a moment of its coming in.
        val still = PieScene(holder, writing, ValuesInMotion(still = true), sizes)
        holder.geometry?.let { geometry ->
            of.picture(holder.box, PictureLegend(entries, look, writing)) {
                drawPieChart(pie, still, geometry, NONE, noData)
            }
        }
    }
    val whole = modifier.pantrixTestTag(look.tag).checkChartContrast(look.paint).semantics { isTraversalGroup = true }
    ChartWithTools(tools, look.style.labelGap, whole) { laid ->
        Layout(
            content = {
                if (legendFirst) legendEntries()
                PieCanvas(
                    pie = pie,
                    scene = PieScene(holder, writing, moving, sizes, gliding),
                    pointing = PiePointing(state, onSelect, report, frame.tooltip?.pin ?: false),
                    description = description,
                    empty = frame.empty,
                    modifier = Modifier.layoutId(PieSlot.Plot)
                )
                PieSlices(pie, state, onSelect, report)
                // A pie with nothing in it has nothing to say of it in its hole: what it says of having nothing
                // stands there.
                frame.center?.takeIf { pie.arcs.isNotEmpty() }?.let { content ->
                    Box(Modifier.layoutId(PieSlot.Center)) { content() }
                }
                if (!legendFirst) legendEntries()
                frame.tooltip?.let { PieTooltip(pie, state, it) }
            },
            modifier = laid,
            measurePolicy = policy
        )
    }
}

/** What lays [pie] out, kept while what it goes by stays the same. */
@Composable
@Suppress("LongParameterList") // The pie, the words about it, what stands about it, and where it is kept.
private fun rememberPiePolicy(
    pie: PieParts,
    sizes: PieLabelSizes?,
    legend: ChartLegend?,
    hole: Float,
    holder: PieHolder,
    state: ChartState
): PieMeasurePolicy = remember(pie, sizes, legend, hole, holder, state) {
    PieMeasurePolicy(
        legend = legend,
        style = pie.look.style,
        hole = hole,
        holder = holder,
        laid = { PieLaid(pie.arcs, pie.turn, sizes) },
        pointed = { state.selection?.let { pie.model.indexOf(it.x) } ?: -1 }
    )
}

/** The values of [pie]'s slices on their way: they come in, and go where they are going whenever they change. */
@Composable
private fun rememberPieMotion(pie: PieParts): ValuesInMotion {
    val motion = PantrixTheme.motion
    val moving = remember { ValuesInMotion(still = motion.reduceMotion) }
    LaunchedEffect(moving, motion) { moving.comeIn(motion) }
    LaunchedEffect(pie.amounts, pie.model.keys, motion) {
        moving.moveTo(mapOf(SLICES to pie.amounts), pie.model.keys, motion)
    }
    return moving
}

/**
 * The pie: its slices, drawn where the chart laid them out, and what points at them. One stop for Tab, and to a
 * screen reader the chart's [description].
 */
@Composable
private fun PieCanvas(
    pie: PieParts,
    scene: PieScene,
    pointing: PiePointing,
    description: String,
    empty: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier
) {
    val look = pie.look
    val platform = PantrixTheme.platform
    // A pie with nothing to share out says so, in its middle and to a screen reader, unless its caller shows their
    // own there.
    val strings = PantrixTheme.strings
    val noData = strings.noData.takeIf { pie.arcs.isEmpty() && empty == null }
    val source = remember { MutableInteractionSource() }
    val hand = remember(scene.holder) { PieHand(scene.holder, pie, pointing) }
    SideEffect {
        hand.pie = pie
        hand.pointing = pointing
    }
    Box(
        modifier = modifier
            .pantrixTestTag(look.tag?.let { "$it.Plot" })
            .focusRing(source, PantrixTheme.shapes.sm, look.paint.ring, platform.focusRingWidth)
            .onFocusChanged { if (!it.isFocused) hand.leftByFocus() }
            .focusable(interactionSource = source)
            .onKeyEvent(hand::key)
            .pointerInput(hand) { followPointer(hand) }
            .pointerInput(hand) { detectTapGestures { hand.press(it) } }
            .semantics {
                contentDescription = listOfNotNull(description, noData).joinToString(strings.sentenceSeparator)
                role = Role.Image
            }
            .drawBehind {
                val geometry = scene.holder.geometry ?: return@drawBehind
                val pointed = pointing.state.selection?.let { pie.model.indexOf(it.x) } ?: NONE
                drawPieChart(pie, scene, geometry, pointed, noData)
            }
    ) {
        if (empty != null && pie.arcs.isEmpty()) ChartEmpty({ scene.holder.geometry?.center }, look, empty)
        SaidByKeys(source) { hand.goneTo?.let { pie.said(pie.model.indexOf(it.x)) } }
    }
}

/**
 * The pie laid out as [geometry]: its slices, the one [pointed] at drawn out of it, and the words about them once it
 * is whole; or, with nothing to share out, an empty ring, and the theme's words for having no data, [noData], in its
 * middle.
 */
private fun DrawScope.drawPieChart(
    pie: PieParts,
    scene: PieScene,
    geometry: PieGeometry,
    pointed: Int,
    noData: String?
) {
    val look = pie.look
    noData?.let { drawNoData(scene.writing, it, look.paint.label, geometry.center) }
    // As they lie at this moment, with the values that are on their way where they are changing.
    val arcs = arcsOf(scene.moving.valuesOf(SLICES, pie.amounts).map { it ?: 0.0 }, pie.turn)
    val shown = scene.moving.shown.value
    if (arcs.isEmpty()) {
        drawEmptyPie(geometry, look.paint.grid)
    } else {
        drawPie(geometry, arcs, pointed, shown, Texture(look.paint.ground, pie::patternOf), pie::colorOf)
        // Written once the pie is whole: a slice that is still opening has no room to write on.
        val sizes = scene.sizes
        if (shown >= 1f && sizes != null) {
            val share = scene.moving.shareOf(SLICES, pie.amounts)
            drawPieLabels(geometry, arcs, sizes, pie, scene.writing, scene.gliding, share, pointed)
        }
    }
}

/** A mouse over the pie points at the slice under it, and lets go of it as it leaves the slice. */
private suspend fun PointerInputScope.followPointer(hand: PieHand) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent()
            val change = event.changes.firstOrNull() ?: continue
            hand.mouse = change.type == PointerType.Mouse
            if (hand.mouse) {
                when (event.type) {
                    PointerEventType.Move, PointerEventType.Enter -> hand.hover(change.position)
                    PointerEventType.Exit -> hand.left()
                }
            }
        }
    }
}

/**
 * The boxes a screen reader finds a pie's slices by: one on each slice that has a part of the pie, which says the
 * slice's name, its value and its share. They are drawn as nothing and take no press of a pointer, which goes
 * through them to the pie.
 */
@Composable
private fun PieSlices(
    pie: PieParts,
    state: ChartState,
    onSelect: ((ChartPoint) -> Unit)?,
    report: ChartReport
) {
    val tag = pie.look.tag
    pie.arcs.forEach { arc ->
        key(arc.index) {
            val point = remember(pie, arc.index) { pie.pointAt(arc.index) }
            val said = remember(pie, arc.index) { pie.said(arc.index).orEmpty() }
            Box(
                Modifier
                    .layoutId(arc.index)
                    .pantrixTestTag(tag?.let { "$it.Slice_${arc.index + 1}" })
                    .semantics {
                        contentDescription = said
                        if (onSelect != null && point != null) {
                            onClick {
                                state.selection = ChartSelection(point.x)
                                onSelect(point)
                                report.selected(point.series)
                                true
                            }
                        }
                    }
            )
        }
    }
}

/**
 * The tooltip of the slice that is pointed at, while one is and it has a part of the pie: of the slice that gathers
 * the smallest, with each of those under it.
 */
@Composable
private fun PieTooltip(
    pie: PieParts,
    state: ChartState,
    tooltip: ChartTooltip
) {
    val selection = state.selection ?: return
    val index = pie.model.indexOf(selection.x)
    val point = remember(pie, selection) { pie.pointAt(index) } ?: return
    val members = remember(pie, index) { pie.membersOf(index) }
    ChartTooltipCard(
        heading = null,
        points = listOf(point) + members,
        swatches = listOf(Swatch(patch = true, pattern = pie.patternOf(index))) + members.map { Swatch.None },
        content = tooltip.content,
        look = pie.look,
        modifier = Modifier.layoutId(PieSlot.Tooltip),
        onClose = { state.selection = null }.takeIf { state.holds(tooltip.pin) }
    )
}

/** The key the values of a pie's slices are kept under while they are on their way. */
private const val SLICES = "slices"

/** The most of a pie's radius that its hole takes: a ring thinner than a tenth of it is no chart. */
private const val MOST_HOLE = 0.9f

/** No slice: what is pointed at where nothing is. */
private const val NONE = -1
