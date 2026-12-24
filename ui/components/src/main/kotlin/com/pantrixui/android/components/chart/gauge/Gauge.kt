package com.pantrixui.android.components.chart.gauge

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPattern
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartWithTools
import com.pantrixui.android.components.chart.common.ChartWriting
import com.pantrixui.android.components.chart.common.DrawnSize
import com.pantrixui.android.components.chart.common.chartHeightIn
import com.pantrixui.android.components.chart.common.chartWidthIn
import com.pantrixui.android.components.chart.common.checkChartContrast
import com.pantrixui.android.components.chart.common.drawsPatterns
import com.pantrixui.android.components.chart.common.exportTools
import com.pantrixui.android.components.chart.common.orTheme
import com.pantrixui.android.components.chart.common.rememberChartReport
import com.pantrixui.android.components.chart.common.rememberChartWriting
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.components.chart.export.drawWords
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.l10n.PantrixStrings
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * A stretch of a [PantrixGauge]'s scale that has a colour and a name of its own: the range in which a reading is
 * fine, the one in which it is high.
 *
 * ```
 * GaugeSegment(upTo = 60, name = "Normal")
 * ```
 *
 * The segments of a gauge are given in the order they lie along its scale: the first begins where the scale does,
 * and each of the others where the one before it ends.
 *
 * Two are the same segment where everything they were built from is the same; a whole number and the same number
 * with a fraction of nought are one value.
 *
 * @property upTo Where the segment ends: a reading up to this value, the value itself with it, is the segment's.
 * @property color The colour the segment is drawn in. Left out, it is the theme's chart colour for its place among
 *   the gauge's segments.
 * @property name What a reading in the segment is called, which a screen reader says after the reading: "Normal",
 *   "High". Left out, the reading is said by itself.
 * @property pattern The texture the segment is drawn with besides its colour, and the filled arc while it reaches
 *   into the segment. Left out, none, and where the gauge's patterns are on (`ChartStyle.patterns`), its turn by its
 *   place among the segments: none for the first.
 */
@Immutable
public class GaugeSegment(
    public val upTo: Number,
    public val color: Color = Color.Unspecified,
    public val name: String? = null,
    public val pattern: ChartPattern? = null
) {
    /** Everything a segment is: two that agree in all of it are one segment. */
    private val all: List<Any?> get() = listOf(upTo.toDouble(), color, name, pattern)

    override fun equals(other: Any?): Boolean = this === other || (other is GaugeSegment && all == other.all)

    override fun hashCode(): Int = all.hashCode()

    override fun toString(): String = "GaugeSegment(upTo=$upTo, name=$name)"
}

/**
 * A gauge: one reading on a scale, as how far round an arc it reaches. A speed, a load, a share of a quota: a value
 * that is read against the least and the most it can be.
 *
 * The scale runs clockwise round three quarters of a turn, from [min] at the lower left to [max] at the lower
 * right, with both written under its ends. The [value] fills the arc from where the scale begins up to itself, and
 * is written in the middle of the gauge; a value past an end of the scale stands at that end, and is written as it
 * is.
 *
 * **Segments.** [segments] give stretches of the scale a colour and a name: the range that is fine, the range that
 * is too much. The arc is then drawn in the colour of the segment the value has reached, over the segments
 * themselves in a faint shade of their own colours.
 *
 * **A needle.** With [needle] a hand points at the value from the middle of the gauge, as on a dial, and the value
 * is written under it, between the arc's two ends. A gauge with a needle and segments shows the segments in their
 * full colours and no filled arc: the hand is read against them.
 *
 * **To a screen reader** the gauge is one thing: its [description], then the value as it is written, and the name
 * of the segment it is in where the segment has one.
 *
 * **Its size.** The gauge is as wide as it is given room, and as tall as the chart's style says unless its modifier
 * gives it a height; the arc is the largest that has room in that, in the middle of it. A change of the value
 * moves the arc and the hand to it, unless the system asks for reduced motion.
 *
 * The scale runs the same way in a language read from the right: a dial is no line of text.
 *
 * ```
 * PantrixGauge(
 *     value = 72,
 *     segments = listOf(
 *         GaugeSegment(upTo = 60, name = "Normal"),
 *         GaugeSegment(upTo = 85, name = "High"),
 *         GaugeSegment(upTo = 100, name = "Critical")
 *     ),
 *     format = { "${it.toInt()}%" },
 *     description = "Processor load",
 *     tagKey = "load"
 * )
 * ```
 *
 * @param value the reading. `null`, and what is no number, is no reading: the gauge shows its scale and nothing on
 *   it.
 * @param modifier the gauge's modifier. A height here is the gauge's.
 * @param min where the scale begins.
 * @param max where the scale ends: more than [min].
 * @param segments the stretches of the scale that have a colour and a name, in the order they lie along it; each
 *   ends past where the one before it does. None, and the arc is drawn in the first of the chart's colours.
 * @param needle whether a hand points at the value.
 * @param format how a value is written: the reading, and the two ends of the scale. Left out, they are written as
 *   numbers in the theme's language.
 * @param center what stands in the gauge in place of the reading as it is written: the reading with a unit under
 *   it, an icon. It has the room the arc leaves in its middle, or the room between the arc's two ends where the
 *   gauge has a needle.
 * @param export what lets the reader take the chart out of the app as a PNG, an SVG or a PDF: a button over the
 *   chart makes the file of it as it is and hands it over (see `ChartExport`). `null`, the chart has no such
 *   button. What stands in the middle, [center], is not in the file; the reading the gauge writes there of itself is.
 * @param description what the gauge measures, in a few words, for a screen reader: the first thing it says of the
 *   gauge.
 * @param style this gauge's own geometry: the fields set here, with the theme's for the rest.
 * @param colors this gauge's own colours, where they are not the theme's.
 * @param tagKey the gauge's automation key: the gauge is `Gauge_<tagKey>`.
 */
@PantrixComponent(
    name = "Gauge",
    category = "chart",
    description = "One reading on a scale, as an arc filled up to it or a needle that points at it, with ranges " +
        "of the scale in colours of their own and the reading said to a screen reader with the range it is in.",
    keywords = ["dial", "meter", "speedometer", "kpi", "needle", "arc"]
)
@PantrixExample(
    title = "A reading on a scale",
    code = """
PantrixGauge(
    value = usedGigabytes,
    max = 50,
    format = { "${'$'}{it.toInt()} GB" },
    description = stringResource(R.string.storage_used),
    tagKey = "storage"
)
"""
)
@PantrixExample(
    title = "A needle read against ranges",
    code = """
PantrixGauge(
    value = load,
    segments = listOf(
        GaugeSegment(upTo = 60, name = normal),
        GaugeSegment(upTo = 85, name = high),
        GaugeSegment(upTo = 100, name = critical)
    ),
    needle = true,
    description = stringResource(R.string.processor_load),
    tagKey = "load"
)
"""
)
@Composable
public fun PantrixGauge(
    value: Number?,
    modifier: Modifier = Modifier,
    min: Number = 0,
    max: Number = 100,
    segments: List<GaugeSegment> = emptyList(),
    needle: Boolean = false,
    format: ((Double) -> String)? = null,
    center: (@Composable () -> Unit)? = null,
    export: ChartExport? = null,
    description: String? = null,
    style: ChartStyle? = null,
    colors: ChartColors? = null,
    tagKey: String? = null
) {
    val tag = rememberPantrixTestTag("Gauge", tagKey = tagKey)
    val resolved = PantrixTheme.style(ChartStyle, style)
    val paint = colors.orTheme()
    val strings = PantrixTheme.strings
    val patterns = resolved.drawsPatterns()
    val look = remember(resolved, paint, tag, patterns) { ChartLook(resolved, paint, tag, patterns = patterns) }
    val dial = remember(min, max, segments) { GaugeDial(min.toDouble(), max.toDouble(), segments) }
    val reading = remember(dial, value, format, strings) {
        GaugeReading(dial, value?.toDouble()?.takeIf { it.isFinite() }) { format?.invoke(it) ?: strings.decimal(it) }
    }
    val shown = rememberShownShare(reading.share)
    val writing = rememberChartWriting()
    val gap = with(LocalDensity.current) { (resolved.labelGap / 2).roundToPx() }
    val under = remember(writing, reading, gap) { writing.size(reading.ends.first).height + gap }
    val policy = remember(resolved, needle, under) { GaugeMeasurePolicy(resolved, needle, under) }
    val scene = GaugeScene(reading, look, writing, needle, gap.toFloat())
    val drawn = remember { DrawnSize() }
    // Laid out only for a gauge that can be taken out of the app, which writes its reading in the file.
    val words = if (export != null && center == null) rememberReadingWords(reading.text) else null
    val tools = exportTools(export, look, rememberChartReport(tag, component = "Gauge")) { of ->
        of.picture(drawn.size, null) { drawGaugePicture(scene, under, words) }
    }
    val whole = modifier
        .pantrixTestTag(tag).checkChartContrast(look.paint)
        .semantics {
            contentDescription = reading.said(description, strings).ifEmpty { strings.chart }
            role = Role.Image
        }
    ChartWithTools(tools, resolved.labelGap, whole) { laid ->
        Layout(
            content = {
                Box(
                    Modifier.layoutId(GaugeSlot.Arc).onSizeChanged { drawn.size = it }.drawBehind {
                        val geometry = gaugeGeometry(
                            IntSize(size.width.roundToInt(), size.height.roundToInt()),
                            resolved.gaugeWidth.toPx(),
                            under.toFloat()
                        )
                        drawGauge(geometry, scene, shown.value)
                    }
                )
                Box(Modifier.layoutId(GaugeSlot.Center)) {
                    if (center != null) {
                        center()
                    } else if (reading.text != null) {
                        // What the gauge says of itself says the reading: these words are for the eye.
                        PantrixText(
                            text = reading.text,
                            modifier = Modifier.clearAndSetSemantics { },
                            style = PantrixTheme.typography.title,
                            maxLines = 1
                        )
                    }
                }
            },
            modifier = laid,
            measurePolicy = policy
        )
    }
}

/**
 * How far along its arc a gauge's reading is drawn: on its way to [share] from where it was, or from nought as the
 * gauge comes in, unless the theme's motion is reduced.
 */
@Composable
private fun rememberShownShare(share: Float): Animatable<Float, AnimationVector1D> {
    val motion = PantrixTheme.motion
    val shown = remember { Animatable(if (motion.reduceMotion) share else 0f) }
    LaunchedEffect(share, motion) {
        val millis = motion.duration(motion.slow)
        val curve = motion.emphasizedEasing.curve
        if (millis == 0) shown.snapTo(share) else shown.animateTo(share, tween(millis, easing = curve))
    }
    return shown
}

/**
 * The reading as a gauge writes it in its middle, [text], laid out as it is on the screen, in the theme's title
 * type and its colour; or null, where it writes nothing there.
 */
@Composable
private fun rememberReadingWords(text: String?): ReadingWords? {
    val type = PantrixTheme.typography.title
    val ink = type.color.takeOrElse { LocalPantrixContentColor.current }.takeOrElse { PantrixTheme.colors.textPrimary }
    val measurer = rememberTextMeasurer()
    return text?.let { ReadingWords(measurer.measure(it, type, maxLines = 1), ink) }
}

/** The reading written in a gauge's middle, and its colour. */
private class ReadingWords(
    val laid: TextLayoutResult,
    val ink: Color
)

/**
 * A gauge as its picture has it: its arc in the box it was drawn in, the reading where it has arrived, and in its
 * middle, at the place the screen has it, the reading as it writes it there, [words], where it writes it.
 */
private fun DrawScope.drawGaugePicture(
    scene: GaugeScene,
    under: Int,
    words: ReadingWords?
) {
    val box = IntSize(size.width.roundToInt(), size.height.roundToInt())
    val geometry = gaugeGeometry(box, scene.look.style.gaugeWidth.toPx(), under.toFloat())
    drawGauge(geometry, scene, scene.reading.share)
    if (words != null) {
        val level = if (scene.needle) geometry.foot else geometry.center.y
        val at = Offset(geometry.center.x - words.laid.size.width / 2f, level - words.laid.size.height / 2f)
        drawWords(words.laid, words.ink, Offset(at.x.roundToInt().toFloat(), at.y.roundToInt().toFloat()))
    }
}

/**
 * A gauge's scale with the segments that lie along it.
 *
 * @property scale The least and the most the gauge shows.
 * @property segments The segments, as they were given.
 */
@Immutable
internal class GaugeDial(
    min: Double,
    max: Double,
    val segments: List<GaugeSegment>
) {
    val scale: GaugeScale = GaugeScale(min, max)

    init {
        val ends = segments.map { it.upTo.toDouble() }
        require(ends.zipWithNext().all { (one, next) -> next > one }) {
            "Each segment of a gauge ends past where the one before it does: $ends"
        }
    }

    /** The segments as they lie along the scale. */
    val bands: List<GaugeBand> = bandsOf(segments, scale)
}

/**
 * What a gauge reads, and how it is written.
 *
 * @property dial The scale it is read on.
 * @property value The reading, or null where there is none.
 * @property write How a value of the scale is written.
 */
@Immutable
internal class GaugeReading(
    val dial: GaugeDial,
    val value: Double?,
    private val write: (Double) -> String
) {
    /** How far along the scale the reading is, nought to one: nought where there is none. */
    val share: Float = value?.let(dial.scale::shareOf) ?: 0f

    /** The reading as it is written, or null where there is none. */
    val text: String? = value?.let(write)

    /** The two ends of the scale, as they are written under the arc's ends. */
    val ends: Pair<String, String> = write(dial.scale.min) to write(dial.scale.max)

    /** The name of the segment the reading is in, where it is in one that has a name. */
    private val name: String? = value?.let { dial.bands.at(share) }?.let { dial.segments[it.index].name }

    /**
     * What a screen reader is told in the language of [strings]: what the gauge measures, then the reading with the
     * name of its segment. Empty where the gauge has neither a description nor a reading.
     */
    fun said(
        description: String?,
        strings: PantrixStrings
    ): String {
        val read = text?.let { written -> name?.let { written + strings.listSeparator + it } ?: written }
        val both = description != null && read != null
        return if (both) strings.named(description, read) else description ?: read.orEmpty()
    }
}

/**
 * What a gauge is drawn with.
 *
 * @property reading What it reads.
 * @property look Its style and its colours.
 * @property writing What it writes under its ends.
 * @property needle Whether a hand points at the reading.
 * @property gap How far under the arc's ends the ends of the scale are written.
 */
internal class GaugeScene(
    val reading: GaugeReading,
    val look: ChartLook,
    val writing: ChartWriting,
    val needle: Boolean,
    val gap: Float
)

/** The parts a gauge is laid out from: what draws its arc, and what stands in its middle. */
private enum class GaugeSlot {
    Arc,
    Center
}

/**
 * Lays a gauge out: as wide as it is let be and as tall as it is told or as its style says, with what stands in its
 * middle in the room the arc leaves there, or between the arc's two ends where the gauge has a needle.
 *
 * @property style The chart's style.
 * @property needle Whether the gauge has a needle.
 * @property under How much is kept free under the arc's ends, in pixels.
 */
private class GaugeMeasurePolicy(
    private val style: ChartStyle,
    private val needle: Boolean,
    private val under: Int
) : MeasurePolicy {
    override fun MeasureScope.measure(
        measurables: List<Measurable>,
        constraints: Constraints
    ): MeasureResult {
        val width = chartWidthIn(constraints)
        val height = chartHeightIn(constraints, style, over = 0)
        val geometry = gaugeGeometry(IntSize(width, height), style.gaugeWidth.toPx(), under.toFloat())
        val arc = measurables.first { it.layoutId == GaugeSlot.Arc }.measure(Constraints.fixed(width, height))
        // In the arc's middle the largest square its inner circle holds. Under a needle, about the level of the
        // arc's two ends and between them: the hand, which stops short of the arc, comes nowhere near.
        val wide = geometry.inner * (if (needle) BETWEEN_THE_ENDS else sqrt(2f))
        val tall = if (needle) under * 2f else geometry.inner * sqrt(2f)
        val middle = measurables.first { it.layoutId == GaugeSlot.Center }
            .measure(Constraints(maxWidth = wide.toInt(), maxHeight = tall.toInt()))
        val level = if (needle) geometry.foot else geometry.center.y
        return layout(width, height) {
            arc.place(0, 0)
            middle.place(
                (geometry.center.x - middle.width / 2f).roundToInt(),
                (level - middle.height / 2f).roundToInt()
            )
        }
    }
}

/**
 * How wide what stands between the two ends of a gauge with a needle may be, as a share of the arc's inner radius:
 * what the two ends, an eighth of a turn to each side of straight down, leave between what is written under them.
 */
private const val BETWEEN_THE_ENDS = 1.2f
