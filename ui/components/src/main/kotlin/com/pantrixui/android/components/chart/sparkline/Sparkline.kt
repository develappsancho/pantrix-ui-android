package com.pantrixui.android.components.chart.sparkline

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartCurve
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartWithTools
import com.pantrixui.android.components.chart.common.DrawnSize
import com.pantrixui.android.components.chart.common.exportTools
import com.pantrixui.android.components.chart.common.orTheme
import com.pantrixui.android.components.chart.common.rememberChartReport
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.foundation.diagnostics.checkName
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme

/** How a [PantrixSparkline] draws its values. */
public enum class SparklineKind {
    /** A line through the values. */
    Line,

    /** A line through the values, with what is under it filled in a faint share of its colour. */
    Area,

    /** A bar for each value, up from nought or down from it. */
    Bar
}

/**
 * A sparkline: the run of a number in the room of a word, beside the number it belongs to. It has no axes, no
 * legend and nothing to point at: it shows which way the number has gone, and a chart shows the rest.
 *
 * The [values] are set out at even steps from where lines start to where they end. Its height goes from [min] up to
 * [max]; where they are not given, a line and an area go from the least of the values to the most, so that the run
 * fills the height it has, and bars from nought, or from the least of them where it is under nought. A [reference]
 * line is taken in too. A value past an end that is given is cut off at the box's edge. A value that is `null`, or
 * no number, is a gap in a line and a place with no bar.
 *
 * It is 96dp wide and 32dp tall unless its modifier says otherwise, and is drawn in [color] or in the first of the
 * theme's chart colours, as thick as the [style]'s `lineWidth`. In a language read from the right its first value
 * stands at the right.
 *
 * **To a screen reader** it is a picture with [contentDescription] for its name; with none it is not there at all,
 * which suits a sparkline beside a number that says the same.
 *
 * ```
 * PantrixSparkline(values = visits, contentDescription = "Visits, last thirty days")
 * PantrixSparkline(values = temperature, curve = ChartCurve.Smooth, markLast = true, reference = 20)
 * ```
 *
 * @param values the values, in the order they are read.
 * @param modifier the sparkline's modifier. A size here is the sparkline's.
 * @param kind whether the values are a line, an area or bars.
 * @param color the colour it is drawn in.
 * @param contentDescription what the run is of, in a few words, for a screen reader. `null` leaves it out of what
 *   a screen reader reads.
 * @param export what lets the reader take the chart out of the app as a PNG, an SVG or a PDF: a button over the
 *   chart makes the file of it as it is and hands it over (see `ChartExport`). `null`, the chart has no such
 *   button.
 * @param style the sizes it is drawn in over the theme's: the line's width (`lineWidth`), the gap between two bars
 *   (`barGap`), the mark of the last value (`markerSize`) and the reference line's width (`markLineWidth`).
 * @param curve how a line or an area goes from one value to the next. Bars have none.
 * @param markLast whether the last value is marked: a dot on a line or an area, as large as the style's
 *   `markerSize`, and on bars the last one in [color] and the rest in a quieter share of it. The last value is the
 *   last that is a number.
 * @param reference a value a dashed line is drawn across the sparkline at, behind its values, in the colour charts
 *   write in: a target, or where the run began. `null` draws none.
 * @param min the value at the sparkline's foot, or `null` for the least of its values. A number, and less than [max].
 * @param max the value at its top, or `null` for the most of them.
 * @param tagKey the sparkline's automation key: the sparkline is `Sparkline_<tagKey>`.
 */
@PantrixComponent(
    name = "Sparkline",
    category = "chart",
    description = "The run of a number in the room of a word, as a line, an area or bars, with no axes and " +
        "nothing to point at.",
    keywords = ["mini chart", "inline chart", "trend line", "microchart", "word-sized chart"]
)
@PantrixExample(
    title = "Beside the number it belongs to",
    code = """
Row(verticalAlignment = Alignment.CenterVertically) {
    PantrixText(text = total, style = PantrixTheme.typography.title)
    PantrixSparkline(values = lastThirtyDays, contentDescription = null)
}
"""
)
@PantrixExample(
    title = "A rounded line with its last value and a target",
    code = """
PantrixSparkline(
    values = temperatures,
    curve = ChartCurve.Smooth,
    markLast = true,
    reference = 20,
    contentDescription = stringResource(R.string.temperature_today)
)
"""
)
@PantrixExample(
    title = "Bars, for amounts that are counted from nought",
    code = """
PantrixSparkline(
    values = ordersByDay,
    kind = SparklineKind.Bar,
    contentDescription = stringResource(R.string.orders_this_week),
    tagKey = "orders"
)
"""
)
@Composable
public fun PantrixSparkline(
    values: List<Number?>,
    modifier: Modifier = Modifier,
    kind: SparklineKind = SparklineKind.Line,
    color: Color = Color.Unspecified,
    contentDescription: String? = null,
    export: ChartExport? = null,
    style: ChartStyle? = null,
    curve: ChartCurve = ChartCurve.Linear,
    markLast: Boolean = false,
    reference: Number? = null,
    min: Number? = null,
    max: Number? = null,
    tagKey: String? = null
) {
    val low = min?.toDouble()
    val high = max?.toDouble()
    val level = reference?.toDouble()
    val tag = rememberPantrixTestTag("Sparkline", tagKey = tagKey)
    val resolved = PantrixTheme.style(ChartStyle, style)
    val paint = (null as ChartColors?).orTheme()
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val known = remember(values) { values.map { value -> value?.toDouble()?.takeIf { it.isFinite() } } }
    val bars = kind == SparklineKind.Bar
    val ends = remember(known, low, high, level, bars) { sparkEnds(known, low, high, level, fromNought = bars) }
    val pen = SparkPen(resolved, paint.of(0, color), paint.label, rtl)
    val spark = Spark(known, kind, curve, markLast, level, ends, cut = low != null || high != null, pen = pen)
    val drawn = remember { DrawnSize() }
    val look = ChartLook(resolved, paint, tag)
    val report = rememberChartReport(tag, component = "Sparkline")
    val tools = exportTools(export, look, report) { of -> of.picture(drawn.size, null) { drawSpark(spark) } }
    val whole = modifier.pantrixTestTag(tag).checkName("Sparkline", contentDescription).semantics {
        if (contentDescription != null) {
            this.contentDescription = contentDescription
            role = Role.Image
        }
    }
    ChartWithTools(tools, resolved.labelGap, whole) { laid ->
        Box(
            modifier = laid
                .defaultMinSize(minWidth = WIDTH, minHeight = HEIGHT)
                .onSizeChanged { drawn.size = it }
                .drawBehind { drawSpark(spark) }
        )
    }
}

/**
 * What a sparkline draws: its values, where each is known, as [kind] draws them, from point to point as [curve]
 * says, the last marked where [markLast], over a line at [reference] where there is one, between [ends], with [pen].
 *
 * @property cut Whether an end of the box is given: what lies past it is cut off at the box's edge.
 */
private class Spark(
    val known: List<Double?>,
    val kind: SparklineKind,
    val curve: ChartCurve,
    val markLast: Boolean,
    val reference: Double?,
    val ends: ClosedFloatingPointRange<Double>?,
    val cut: Boolean,
    val pen: SparkPen
)

/**
 * What a sparkline is drawn with: the sizes of [style], its values in [ink], its reference line in [line], and from
 * the right where [rtl].
 */
private class SparkPen(
    val style: ChartStyle,
    val ink: Color,
    val line: Color,
    val rtl: Boolean
)

/** A sparkline's line, area or bars, across the whole box it is drawn in: cut at its edges where an end is given. */
private fun DrawScope.drawSpark(spark: Spark) {
    val ends = spark.ends ?: return
    if (spark.cut) clipRect { drawSparkIn(spark, ends) } else drawSparkIn(spark, ends)
}

/** A sparkline's reference line, and its values between [ends] over it. */
private fun DrawScope.drawSparkIn(
    spark: Spark,
    ends: ClosedFloatingPointRange<Double>
) {
    val pen = spark.pen
    val width = pen.style.lineWidth.toPx()
    val mark = pen.style.markerSize.toPx()
    // A line keeps its width from the box's edges, and the mark of its last value half of its own.
    val inset = when {
        spark.kind == SparklineKind.Bar -> 0f
        spark.markLast -> maxOf(width, mark / 2f)
        else -> width
    }
    spark.reference?.let { at ->
        drawSparkReference(levelOf(at, ends, size, inset), pen.style.markLineWidth.toPx(), pen.line)
    }
    if (spark.kind == SparklineKind.Bar) {
        drawSparkBars(spark.known, ends, pen.style.barGap.toPx(), pen.ink, pen.rtl, spark.markLast)
    } else {
        val points = sparkPoints(spark.known, size, inset, pen.rtl, ends)
        drawSparkLine(points, width, pen.ink, filled = spark.kind == SparklineKind.Area, curve = spark.curve)
        if (spark.markLast) points.lastOrNull { it != null }?.let { drawCircle(pen.ink, mark / 2f, it) }
    }
}

/** How large a sparkline is where nothing says. */
private val WIDTH = 96.dp
private val HEIGHT = 32.dp
