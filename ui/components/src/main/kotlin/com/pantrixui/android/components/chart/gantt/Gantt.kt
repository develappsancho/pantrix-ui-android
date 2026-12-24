package com.pantrixui.android.components.chart.gantt

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.chart.cartesian.ChartTime
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPattern
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.common.ChartZoom
import com.pantrixui.android.components.chart.common.ZOOM_BUTTON
import com.pantrixui.android.components.chart.common.chartOf
import com.pantrixui.android.components.chart.common.drawsPatterns
import com.pantrixui.android.components.chart.common.orTheme
import com.pantrixui.android.components.chart.common.rememberChartState
import com.pantrixui.android.components.chart.common.rememberChartWriting
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.components.chart.tile.TileBox
import com.pantrixui.android.components.chart.tile.TileFrame
import com.pantrixui.android.components.chart.time.ChartClock
import com.pantrixui.android.components.chart.time.TimeWords
import com.pantrixui.android.foundation.date.LocalPantrixClock
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlin.time.Instant

/**
 * One task of a [PantrixGanttChart]: something that takes from a moment to another, and how much of it is done.
 *
 * ```
 * GanttTask("design", "Design", start = kickoff, end = kickoff + 14.days, progress = 0.6f)
 * ```
 *
 * @property key What tells the task from the others of its chart, and stays the same while its moments change:
 *   what a selection names, and what an event reports. Written as a test tag's key is, in small letters and digits.
 * @property name What the task is called: beside its row, in the tooltip and to a screen reader.
 * @property start The moment the task starts.
 * @property end The moment it ends: for a task that takes the whole of its last day, the midnight after it. A
 *   task that ends when it starts is a moment, a milestone, and is drawn as a diamond. One that ends before it
 *   starts is taken the other way about.
 * @property progress How much of the task is done, from nought to one: that much of its bar, from where it
 *   starts, is drawn in full colour and the rest fainter. Left out, the whole bar is in full colour and nothing is
 *   said of how far the task is.
 * @property color The colour the task is drawn in. Left out, it is the first of the chart's colours: the tasks of
 *   a chart are one series, and a colour of its own is what sets a task or a group of them apart.
 * @property pattern The texture the task is drawn with besides its colour. Left out, none, and where the chart's
 *   patterns are on (`ChartStyle.patterns`), the turn of its colour among the colours of the chart's tasks, in the
 *   order they first come: a group set apart by a colour is set apart by a texture too, and the first colour has
 *   none.
 * @property after The keys of the tasks this one follows: each is drawn with an arrow from where it ends to where
 *   this one starts. A key the chart has no task for, or the task's own, is refused, and so are tasks that follow
 *   one another round: a task that follows one that follows it.
 * @property group The name of the group the task lies in. The tasks that name the same group stand together under
 *   a row of the group's own, in the place of the first of them, with a bar from the start of the earliest of them
 *   to the end of the latest. Null, the task is in no group.
 * @property row The name of the row the task stands in. The tasks that name the same row share it, side by side
 *   along its time, and the row is called by it: a person's tasks in a row of their own. Those whose times overlap
 *   stand one under another in it, and the row is as tall as a row for each. Null, the task has a row of its own,
 *   called by the task's name.
 */
@Immutable
@Suppress("LongParameterList") // A task in one call: all but its key, its name and its time are options.
public class GanttTask(
    public val key: String,
    public val name: String,
    public val start: Instant,
    public val end: Instant,
    public val progress: Float? = null,
    public val color: Color = Color.Unspecified,
    public val pattern: ChartPattern? = null,
    public val after: List<String> = emptyList(),
    public val group: String? = null,
    public val row: String? = null
) {
    /** Everything a task is: two that agree in all of it are one task. */
    private val all: List<Any?> get() = listOf(key, name, start, end, progress, color, pattern, after, group, row)

    override fun equals(other: Any?): Boolean = this === other || (other is GanttTask && all == other.all)

    override fun hashCode(): Int = all.hashCode()

    override fun toString(): String = "GanttTask(key=$key, name=$name, start=$start, end=$end)"
}

/**
 * A Gantt chart: the tasks of a plan, a row each, every one a bar from the moment it starts to the moment it ends
 * along one axis of time. It shows what runs when, what overlaps, and how far each task is.
 *
 * The chart is given its [tasks], in the order of their rows. Time runs from the start of the first task to the
 * end of the last, along the chart, and its axis is marked at round moments, days, weeks, months, as many as have
 * room, with a line up the rows at each. The tasks' names stand in a column where lines start, no wider than two
 * fifths of the chart; a name too long for it is cut short, and the tooltip and a screen reader have it whole.
 *
 * A task that says how much of it is done has that much of its bar in full colour and the rest fainter. A task
 * that ends when it starts is a milestone, a diamond at its moment. Where [today] is given and lies in the chart's
 * time, a line is drawn over the bars at it, what is to its left is past, and the word for today is written over
 * it, on a line of its own over the rows.
 *
 * **Groups, rows and what follows what.** Tasks that name a `group` stand together under a row of the group's own,
 * whose bar runs from the earliest of them to the latest, with a point down at each end; their names stand a gap in
 * from the group's. Tasks that name a `row` share it, side by side along its time, and the row is called by that
 * name: a person's tasks in a lane of their own; those whose times overlap stand one under another. A task that
 * names others in `after` follows them: an arrow leads from where each ends to where it starts, turning at a right
 * angle, and round below or above where it starts too soon. With [weekends] the Saturdays and Sundays are shaded
 * faint under all, where a day is wide enough to show.
 *
 * Moments are read by the screen's clock ([LocalPantrixClock]) and written in the theme's language, unless [time]
 * says otherwise: see
 * [ChartTime]. The chart takes no clock of its own: the moment it is read at is the caller's to give.
 *
 * **Pointing at a task.** A pointer over a task's row points at it, its name's part of the row too; a finger does
 * by a tap, and a tap on the task it points at lets go of it. With the keyboard the chart is one stop for Tab: the
 * arrows up and down go from task to task, Home and End to the first and the last, and Escape lets go. The task's
 * bar is ringed, the tooltip shown for it, and it is told to [state], as a selection whose `x` is the task's key.
 * A press, Enter or Space on it calls [onSelect].
 *
 * **To a screen reader** the chart is its [description], and where the line at [today] is drawn, the word for today and
 * its day; then each task with its group and its row where it has them, its name, when it starts and ends, and how much
 * of it is done, in the order of the tasks. What the keys go to is said as they go to it. Looked at closer, the chart
 * says which part of it is in view, and what is out of view is not read.
 *
 * **Its size.** The chart is as wide as it is given room, and as tall as its modifier says; given no height, it
 * is as tall as its rows need: thirty-two dp a lane, a group's header among them, under them a line of writing for
 * the marks of time, and over them one for the word for today where it is written.
 *
 * ```
 * PantrixGanttChart(
 *     tasks = listOf(
 *         GanttTask("design", "Design", start = monday, end = monday + 5.days, progress = 1f),
 *         GanttTask("build", "Build", start = monday + 5.days, end = monday + 19.days, progress = 0.4f),
 *         GanttTask("launch", "Launch", start = monday + 21.days, end = monday + 21.days)
 *     ),
 *     today = now,
 *     description = "The plan of the spring release",
 *     tagKey = "release"
 * )
 * ```
 *
 * @param tasks the tasks, in the order of their rows. Their keys tell them apart, and two with one key are refused.
 * @param modifier the chart's modifier. A height here is the chart's.
 * @param time how the chart's moments are written and by which clock. Left out, in the theme's language and by the
 *   screen's clock ([LocalPantrixClock]).
 * @param today the moment the chart is read at: a line is drawn at it where it lies between the start of the first
 *   task and the end of the last. `null` draws none.
 * @param weekends whether the Saturdays and Sundays of the chart's time, by its clock, are shaded. None are where a
 *   day is narrower than two pixels.
 * @param names whether the tasks' names are written beside their rows. Without them the bars have the whole width,
 *   and the names stay in the tooltip and for a screen reader.
 * @param tooltip what is shown for the task that is pointed at: its group and its row as the heading, where it
 *   has them, and under it its name, when it starts and ends, and how much of it is done. A task has no place to
 *   share and no line through it: `shared`, `crosshair` and `format` are not read. `null` shows none.
 * @param zoom what lets the reader look closer at a part of the chart's time, as a chart with axes is looked at
 *   closer along its places (see `ChartZoom`): a wheel with Ctrl, two fingers, plus and minus on the
 *   chart, and its buttons bring a part of the time into view, as wide as the chart; a drag of the mouse and the
 *   buttons move along it, and the arrows bring the task they go to into view. What lies past the part in view is
 *   cut off at the time's two ends; the names stay. The part is kept in [state], as its `window`. A Gantt chart has
 *   no navigator: its `navigator` is not read, nor is its `fitValues`. `null`, the chart shows all its time.
 * @param export what lets the reader take the chart out of the app as a PNG, an SVG or a PDF: a button over the
 *   chart makes the file of it as it is and hands it over (see `ChartExport`). `null`, the chart has no such
 *   button.
 * @param empty what the chart shows while it has no value to draw, in the place of the theme's words for it ("No
 *   data"), which a screen reader is then not told either. `null` writes the words.
 * @param state what the reader points at: the chart's own where none is given.
 * @param description what the chart shows, in a few words, for a screen reader: the first thing it says of the
 *   chart. Left out, the chart is announced by the names of its tasks.
 * @param onSelect called with the task that is pressed: its key is its `series` and its `x`, its name its `name`
 *   and its `label`, its `value` how many days it takes, and its `text` when it starts and ends as the chart
 *   writes it.
 * @param style this chart's own geometry: the fields set here, with the theme's for the rest. A bar's corners are
 *   as round as `barRadius` says, and the lines at the marks of time as wide as `gridWidth`.
 * @param colors this chart's own colours, where they are not the theme's.
 * @param tagKey the chart's automation key: the chart is `Gantt_<tagKey>`, its rows together `Gantt_<tagKey>.Plot`,
 *   a task `Gantt_<tagKey>.Task_<number>`, counted from one, and the tooltip `Gantt_<tagKey>.Tooltip`. A press on a
 *   task is reported as a `Gantt` `select` event with the task's key. Nothing of its moments is reported.
 */
@PantrixComponent(
    name = "GanttChart",
    category = "chart",
    description = "The tasks of a plan, a row each, every one a bar from the moment it starts to the moment it " +
        "ends along one axis of time, with how much of it is done, milestones, a line at today, a tooltip for the " +
        "task pointed at and every task reachable by keys and by a screen reader.",
    keywords = ["timeline", "schedule", "project plan", "roadmap", "tasks"]
)
@PantrixExample(
    title = "The plan of a release",
    code = """
PantrixGanttChart(
    tasks = plan.steps.map { step ->
        GanttTask(step.id, step.name, start = step.start, end = step.end, progress = step.done)
    },
    today = now,
    description = stringResource(R.string.release_plan),
    tagKey = "release"
)
"""
)
@PantrixExample(
    title = "Days of UTC, a milestone, and a task that is pressed",
    code = """
PantrixGanttChart(
    tasks = steps.map { GanttTask(it.id, it.name, it.start, it.end) } +
        GanttTask("launch", stringResource(R.string.launch), start = launch, end = launch, color = brand.accent),
    time = ChartTime(offset = { Duration.ZERO }),
    onSelect = { task -> openStep(task.series) },
    tagKey = "plan"
)
"""
)
@Composable
public fun PantrixGanttChart(
    tasks: List<GanttTask>,
    modifier: Modifier = Modifier,
    time: ChartTime? = null,
    today: Instant? = null,
    weekends: Boolean = false,
    names: Boolean = true,
    tooltip: ChartTooltip? = ChartTooltip(),
    zoom: ChartZoom? = null,
    export: ChartExport? = null,
    empty: (@Composable () -> Unit)? = null,
    state: ChartState = rememberChartState(),
    description: String? = null,
    onSelect: ((ChartPoint) -> Unit)? = null,
    style: ChartStyle? = null,
    colors: ChartColors? = null,
    tagKey: String? = null
) {
    val tag = rememberPantrixTestTag("Gantt", tagKey = tagKey)
    val resolved = PantrixTheme.style(ChartStyle, style)
    val paint = colors.orTheme()
    val patterns = resolved.drawsPatterns()
    val look = remember(resolved, paint, tag, patterns) { ChartLook(resolved, paint, tag, patterns = patterns) }
    val strings = PantrixTheme.strings
    val model = remember(tasks) { GanttModel(tasks) }
    val utcOffset = LocalPantrixClock.current.utcOffset
    val words = remember(model, strings, time, names, utcOffset) {
        val clock = ChartClock(time?.offset ?: utcOffset)
        val written = TimeWords(clock, strings, time?.format)
        GanttWords(strings, written, written.unitOf(model.starts + model.ends), names, clock)
    }
    val parts = remember(model, look, words, today, weekends, state) {
        GanttParts(model, look, words, today?.toEpochMilliseconds(), weekends) { state.window }
    }
    // The moment the chart is read at, where it lies in the chart's time: its line and its word are drawn.
    val now = parts.today?.takeIf { model.from != null && model.to != null && it in model.from..model.to }
    // What the marks of time take under the rows, and the word for today over them: a line of the chart's
    // writing, and its gap from the rows.
    val writing = rememberChartWriting()
    val line = with(LocalDensity.current) { writing.size(A_DIGIT).height.toDp() } + resolved.labelGap
    val said = now?.let { strings.named(strings.today, words.time.place(it, words.unit)) }
    val buttons = if (export != null || zoom?.buttons == true) ZOOM_BUTTON + resolved.labelGap else 0.dp
    TileBox(
        parts = parts,
        frame = TileFrame(
            legend = null,
            side = null,
            tooltip = tooltip,
            component = "Gantt",
            part = "Task",
            empty = empty,
            export = export,
            zoom = zoom
        ),
        state = state,
        description = listOfNotNull(description ?: strings.chartOf(tasks.map { it.name }), said)
            .joinToString(strings.sentenceSeparator),
        onSelect = onSelect,
        // As tall as it is told; told nothing, as tall as its rows need, and its own buttons over them.
        modifier = modifier.height(
            ROW_HEIGHT * model.laneStarts.last() + line + (if (now == null) 0.dp else line) + buttons
        )
    )
}

/** How tall a task's row is where the chart is not told its height. */
private val ROW_HEIGHT = 32.dp

/** What a line of the chart's writing is as tall as. */
private const val A_DIGIT = "0"
