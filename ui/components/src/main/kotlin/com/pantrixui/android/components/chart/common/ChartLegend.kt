package com.pantrixui.android.components.chart.common

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.common.ChartDash
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPattern
import com.pantrixui.android.components.chart.common.drawPattern
import com.pantrixui.android.components.chart.export.dashed
import com.pantrixui.android.components.common.underAPointer
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.primitives.pantrixPressIndicationWithColor
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * A chart's legend: where the names of its series stand, each beside a sample of how the series is drawn.
 *
 * A chart of one series has no legend: what the one line is belongs in the words around the chart. [always] gives
 * it one all the same.
 *
 * An entry is a switch for its series. Pressed, it takes the series out of the chart, and the chart is drawn for
 * the series that are left; pressed again, it brings the series back. The entry stays, drawn faint, so that what
 * was taken out can be brought back. A screen reader hears each entry as a switch, with the series' name and
 * whether it is on.
 *
 * @property position Which side of the chart the legend stands on. Above and under it the entries stand in a row,
 *   on as many lines as they need; beside it they stand under each other.
 * @property alignment Where in the room it has the legend stands: along the chart's width above and under it, and
 *   from the chart's top beside it.
 * @property toggles Whether pressing an entry takes its series out of the chart and brings it back.
 * @property always Whether a chart of one series has a legend too.
 */
@Immutable
public data class ChartLegend(
    public val position: ChartLegendPosition = ChartLegendPosition.Bottom,
    public val alignment: ChartLegendAlignment = ChartLegendAlignment.Center,
    public val toggles: Boolean = true,
    public val always: Boolean = false
)

/** Which side of a chart its legend stands on. */
public enum class ChartLegendPosition {
    /** Over the chart. */
    Top,

    /** Under the chart: where a legend stands unless told. */
    Bottom,

    /** Where lines start: the left of the chart, and the right in a language read from the right. */
    Start,

    /** Where lines end. */
    End
}

/** Where a legend stands in the room it has along its side of the chart. */
public enum class ChartLegendAlignment {
    /** At the start of its side: the left, and the right in a language read from the right. */
    Start,

    /** In the middle of its side: where it stands unless told. */
    Center,

    /** At the end of its side. */
    End
}

/**
 * A series as its legend shows it.
 *
 * @property key The series' key.
 * @property name Its name.
 * @property color The colour it is drawn in.
 * @property swatch The sample of how it is drawn.
 * @property shown Whether it is in the chart, or has been taken out of it.
 */
@Immutable
internal data class LegendEntry(
    val key: String,
    val name: String,
    val color: Color,
    val swatch: Swatch,
    val shown: Boolean
)

/**
 * A sample of how a series is drawn, for a legend and a tooltip: a short run of its line with its dashes and its
 * mark, or a patch of its fill. A series of points alone has its mark with no [line] through it, and a sample with
 * neither is an empty place: what keeps the rows of a tooltip in step where only the first has a sample. A patch
 * with a [split] colour is of two halves, the sample's colour first and that one after it: a series of candles,
 * rising and falling.
 */
@Immutable
internal data class Swatch(
    val patch: Boolean,
    val dash: ChartDash = ChartDash.Solid,
    val marker: ChartMarker = ChartMarker.None,
    val line: Boolean = true,
    val split: Color = Color.Unspecified,
    val pattern: ChartPattern = ChartPattern.None
) {
    companion object {
        /** An empty place: a row of a tooltip that is of no series, or one whose series' sample is above it. */
        val None: Swatch = Swatch(patch = false, line = false)
    }
}

/**
 * What a chart's parts are drawn with: its style, its colours and its tag, how a line with more points than its plot
 * has room for is thinned, where it is, and whether its fills have textures and its lines dashes in turn.
 */
@Immutable
internal data class ChartLook(
    val style: ChartStyle,
    val paint: ChartPaint,
    val tag: String?,
    val decimation: ChartDecimation? = ChartDecimation(),
    val patterns: Boolean = false
)

/**
 * The legend's entries: in a row that takes as many lines as it needs where the legend stands above or under the
 * chart, and under each other where it stands beside it.
 */
@Composable
internal fun ChartLegendEntries(
    entries: List<LegendEntry>,
    legend: ChartLegend,
    look: ChartLook,
    onToggle: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val beside = legend.position == ChartLegendPosition.Start || legend.position == ChartLegendPosition.End
    val gap = look.style.legendItemGap
    if (beside) {
        Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(gap / 2)) {
            entries.forEach { entry -> Entry(entry, legend.toggles, look, onToggle) }
        }
    } else {
        val along = when (legend.alignment) {
            ChartLegendAlignment.Start -> Alignment.Start
            ChartLegendAlignment.Center -> Alignment.CenterHorizontally
            ChartLegendAlignment.End -> Alignment.End
        }
        FlowRow(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(gap, along),
            verticalArrangement = Arrangement.spacedBy(gap / 2)
        ) {
            entries.forEach { entry -> Entry(entry, legend.toggles, look, onToggle) }
        }
    }
}

/**
 * One entry: the sample and the name, and where the legend's entries are switches, a switch for the series.
 *
 * An entry is as tall as it looks, and takes no more of the chart's room than that. A finger is given more to hit:
 * Compose takes a touch that lands near a switch, within Android's touch target around it, for a touch on it,
 * and on the nearest of two (`PantrixTheme` sets the target, `PantrixViewConfiguration`).
 *
 * An entry is never narrower than its name, which stands on one line, and says so when it is asked how narrow it
 * can be. A row of entries asked how tall it is before it is laid out sets each entry as narrow as it can be
 * (Compose's `FlowRow`), and breaks its lines where it breaks them as it is laid out only so.
 */
@Composable
private fun Entry(
    entry: LegendEntry,
    toggles: Boolean,
    look: ChartLook,
    onToggle: (String) -> Unit
) {
    val platform = PantrixTheme.platform
    val shape = PantrixTheme.shapes.sm
    val ink = if (entry.shown) look.paint.label else look.paint.disabled
    val source = remember { MutableInteractionSource() }
    val switch = if (toggles) {
        Modifier
            .focusRing(source, shape, look.paint.ring, platform.focusRingWidth)
            .clip(shape)
            .underAPointer(source, ink)
            .toggleable(
                value = entry.shown,
                interactionSource = source,
                indication = pantrixPressIndicationWithColor(ink),
                role = Role.Switch,
                onValueChange = { onToggle(entry.key) }
            )
    } else {
        Modifier
    }
    Row(
        modifier = Modifier
            .width(IntrinsicSize.Max)
            .pantrixTestTag(look.tag?.let { "$it.Legend_${entry.key}" })
            .then(switch)
            .padding(ENTRY_INSET),
        horizontalArrangement = Arrangement.spacedBy(look.style.swatchGap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val (swatch, color) = entry.sampleIn(look.paint)
        SwatchBox(swatch, color, look.style, look.paint.ground)
        PantrixText(
            text = entry.name,
            style = PantrixTheme.typography.footnote,
            color = ink,
            maxLines = 1,
            role = TextRole.Label
        )
    }
}

/** The entry's sample and its colour: faint, and of one colour, where its series is taken out of the chart. */
internal fun LegendEntry.sampleIn(paint: ChartPaint): Pair<Swatch, Color> =
    if (shown) swatch to color else swatch.copy(split = Color.Unspecified) to paint.disabled

/** The sample of a series, [ChartStyle.swatchSize] wide, on [ground]: what its texture is cut in, where it has one. */
@Composable
internal fun SwatchBox(
    swatch: Swatch,
    color: Color,
    style: ChartStyle,
    ground: Color
) {
    Box(
        Modifier.size(width = style.swatchSize, height = SWATCH_HEIGHT).drawBehind {
            drawSwatch(swatch, color, style.lineWidth.toPx(), style.markerSize.toPx(), ground)
        }
    )
}

/**
 * The sample of a series in a box of this scope's size: a short run of its line with its mark, or a patch, with its
 * texture cut in in [ground], the colour of what it stands on, where it has one.
 */
internal fun DrawScope.drawSwatch(
    swatch: Swatch,
    color: Color,
    line: Float,
    mark: Float,
    ground: Color
) {
    if (swatch.patch) {
        val side = size.minDimension
        val start = Offset((size.width - side) / 2f, (size.height - side) / 2f)
        val corner = CornerRadius(PATCH_CORNER.toPx())
        val square = Size(side, side)
        val patch = Path().apply { addRoundRect(RoundRect(Rect(start, square), corner)) }
        if (swatch.split.isSpecified) {
            // In a language read from the right the first half is at the right. The texture is the second half's.
            val middle = start.x + side / 2f
            val rtl = layoutDirection == LayoutDirection.Rtl
            val (left, right) = if (rtl) swatch.split to color else color to swatch.split
            clipRect(right = middle) {
                drawRoundRect(left, start, square, corner)
                if (rtl) drawPattern(swatch.pattern, patch, ground)
            }
            clipRect(left = middle) {
                drawRoundRect(right, start, square, corner)
                if (!rtl) drawPattern(swatch.pattern, patch, ground)
            }
        } else {
            drawRoundRect(color, start, square, corner)
            drawPattern(swatch.pattern, patch, ground)
        }
    } else {
        if (swatch.line) drawSwatchLine(swatch.dash, color, line)
        if (swatch.marker != ChartMarker.None) drawMarker(swatch.marker, center, mark, color)
        // A bubble's texture, on the circle it is sampled by.
        if (swatch.marker == ChartMarker.Circle && swatch.pattern != ChartPattern.None) {
            drawPattern(swatch.pattern, Path().apply { addOval(Rect(center, mark / 2f)) }, ground)
        }
    }
}

/** A short run of a series' line across the sample's box, [line] wide. */
private fun DrawScope.drawSwatchLine(
    dash: ChartDash,
    color: Color,
    line: Float
) {
    val middle = size.height / 2f
    // Inside the box by half the line, whose round ends would stand out of it.
    drawLine(
        color = color,
        start = Offset(line / 2f, middle),
        end = Offset(size.width - line / 2f, middle),
        strokeWidth = line,
        cap = StrokeCap.Round,
        pathEffect = dashed(dash, line)
    )
}

/** The room at the sides of an entry, between its edge and what it holds: where its press is drawn. */
private val ENTRY_INSET = 4.dp

/** How tall the sample of a series is: a patch is as wide as it is tall, in the middle of the sample's width. */
internal val SWATCH_HEIGHT = 12.dp
private val PATCH_CORNER = 2.dp
