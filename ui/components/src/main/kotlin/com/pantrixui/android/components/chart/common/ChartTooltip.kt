package com.pantrixui.android.components.chart.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainHeight
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.button.ButtonColors
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.style.toShape

/**
 * A chart's tooltip: the values at the place that is pointed at, on a small card beside it.
 *
 * It comes up under a pointer, where a finger touches the chart or is drawn along it, and at the place the arrow
 * keys have gone to. It goes when the pointer leaves, at a second touch on the place, and at Escape. It stands
 * inside the chart, beside the place and on the side that has room for it. In a chart too narrow to have room on
 * either side it stands over the place, at the end of the plot that the place's values are not at. It takes no
 * press: what is under it is pressed as if it were not there.
 *
 * A tooltip that [pin]s stays where a place is pressed: a mouse that moves on or leaves takes it nowhere, a press on
 * another place moves it there, and a close at its head, Escape and a second touch on the place close it. A place the
 * screen sets as the chart state's `selection`, or the keys go to, is held the same way, so that a screen can open a
 * place's figures as it opens. Its close is the one press it takes.
 *
 * `null` in its place shows none. The place pointed at is still marked, and still told to the chart's state.
 *
 * @property shared Whether the tooltip is of the place, with the value every series has there, or of the one series
 *   nearest the pointer. Together is how a chart is read at a place, and under a finger it asks for no aim; apart
 *   suits a chart whose series are read each on its own.
 * @property crosshair Whether the place is marked across the chart: by a line through it, and in a chart with bars
 *   by a shade over its band.
 * @property format How a value is written in the tooltip and to a screen reader, where that is not how the axis
 *   writes it: a chart with no axis of values says here what its numbers are. Left out, the axis' `format` writes
 *   them, and the theme's language where the axis has none.
 * @property pin Whether a press holds the tooltip open, with a close at its head, until the reader closes it or
 *   presses another place: a place whose figures are read at leisure, as a day of a trend opened beside it.
 * @property content The card's own content, in the place of the heading and the rows: given the values at the place,
 *   the one pointed at where the series are told apart. The card around it stays the chart's.
 */
@Immutable
public class ChartTooltip(
    public val shared: Boolean = true,
    public val crosshair: Boolean = true,
    public val format: ((Double) -> String)? = null,
    public val pin: Boolean = false,
    public val content: (@Composable (points: List<ChartPoint>) -> Unit)? = null
) {
    /** Everything a tooltip is: two that agree in all of it are one tooltip. */
    private val all: List<Any?> get() = listOf(shared, crosshair, format, pin, content)

    override fun equals(other: Any?): Boolean = this === other || (other is ChartTooltip && all == other.all)

    override fun hashCode(): Int = all.hashCode()

    override fun toString(): String =
        "ChartTooltip(shared=$shared, crosshair=$crosshair, pin=$pin, own=${content != null})"
}

/**
 * The card: the place as its heading, where it has one, and under it a row for each value, with the sample of its
 * series, the series' name and the value. One thing to a screen reader, which hears the place and its values
 * together. A card held open by a press has a close at its head, which [onClose] closes it by.
 *
 * The card is no taller than the chart gives it room for. Where its rows do not all fit, it shows as many as do and
 * says under them how many it leaves out ("+3 more"). The caller's own [content] is given the room as it is.
 */
@Composable
internal fun ChartTooltipCard(
    heading: String?,
    points: List<ChartPoint>,
    swatches: List<Swatch>,
    content: (@Composable (points: List<ChartPoint>) -> Unit)?,
    look: ChartLook,
    modifier: Modifier = Modifier,
    onClose: (() -> Unit)? = null
) {
    val style = look.style
    val paint = look.paint
    PantrixSurface(
        modifier = modifier
            .pantrixTestTag(look.tag?.let { "$it.Tooltip" })
            .semantics(mergeDescendants = true) {},
        color = paint.tooltipContainer,
        shape = style.tooltipShape.toShape(),
        border = paint.tooltipBorder,
        elevation = style.tooltipElevation
    ) {
        val inside = Modifier.padding(
            horizontal = style.tooltipHorizontalPadding,
            vertical = style.tooltipVerticalPadding
        )
        val card: @Composable (Modifier) -> Unit = { around ->
            if (content != null) {
                Column(
                    // As wide as its widest line.
                    modifier = around.width(IntrinsicSize.Max),
                    verticalArrangement = Arrangement.spacedBy(style.tooltipVerticalPadding / 2)
                ) {
                    content(points)
                }
            } else {
                TooltipLines(heading, points, swatches, look, around)
            }
        }
        if (onClose == null) {
            card(inside)
        } else {
            // Held open: a close at the head, the one press the card takes.
            Row(verticalAlignment = Alignment.Top) {
                card(inside.weight(1f, fill = false))
                TooltipClose(look, onClose)
            }
        }
    }
}

/**
 * The heading and the rows, one under another and as wide as the widest of them, so that the values stand in a
 * column at the end: as many rows as there is room for, and where that is not all of them, a line that says how
 * many are left out. A row left out is not composed, not even to be measured: a screen reader would hear it, placed
 * or not. The strip of the place says every value. The rows of a card are one line each and as tall as one another,
 * so the first says how many fit.
 */
@Composable
private fun TooltipLines(
    heading: String?,
    points: List<ChartPoint>,
    swatches: List<Swatch>,
    look: ChartLook,
    modifier: Modifier
) {
    val style = look.style
    val paint = look.paint
    val type = PantrixTheme.typography.footnote
    val strings = PantrixTheme.strings
    SubcomposeLayout(modifier) { constraints ->
        val gap = (style.tooltipVerticalPadding / 2).roundToPx()
        val room = constraints.maxWidth
        val top = heading?.let {
            subcompose(TooltipLine.Heading) {
                PantrixText(
                    text = it,
                    style = type.copy(fontWeight = FontWeight.Medium),
                    color = paint.tooltipText,
                    maxLines = 1
                )
            }.first()
        }
        val row = { index: Int -> subcompose(index) { TooltipRow(points[index], swatches[index], look) }.first() }
        val first = points.indices.firstOrNull()?.let(row)
        val count = fitting(
            rows = points.size,
            tall = top?.minIntrinsicHeight(room) ?: -gap,
            row = (first?.minIntrinsicHeight(room) ?: 0) + gap,
            room = constraints.maxHeight
        )
        val shown = listOfNotNull(first) + (1 until count).map(row)
        val left = points.size - shown.size
        val more = if (left > 0) {
            subcompose(TooltipLine.More) {
                PantrixText(text = strings.more(left), style = type, color = paint.tooltipLabel, maxLines = 1)
            }.first()
        } else {
            null
        }
        val lines = listOfNotNull(top) + shown + listOfNotNull(more)
        val wide = lines.maxOf { it.maxIntrinsicWidth(Constraints.Infinity) }.coerceIn(constraints.minWidth, room)
        val placeables = lines.map { it.measure(Constraints(minWidth = 0, maxWidth = wide)) }
        val height = placeables.sumOf { it.height } + gap * (placeables.size - 1)
        layout(wide, constraints.constrainHeight(height)) {
            var y = 0
            placeables.forEach { line ->
                line.placeRelative(0, y)
                y += line.height + gap
            }
        }
    }
}

/**
 * How many of [rows] rows, each [row] tall with the gap over it, a card has [room] for under lines [tall] high (the
 * heading, or less than nothing where there is none, for the first row has no gap over it): all of them where they
 * fit, and otherwise as many as fit with one more line under them, which says how many are left out and is no
 * taller than a row. One at the least, where there is one.
 */
private fun fitting(
    rows: Int,
    tall: Int,
    row: Int,
    room: Int
): Int = when {
    tall + rows * row <= room || rows == 0 -> rows
    else -> ((room - tall) / row - 1).coerceIn(1, rows)
}

/**
 * A row of the card: the sample of the value's series, the series' name and the value, at its end. A value too long
 * for the row is cut and leaves the name its share: a value with no name says nothing where there are several.
 */
@Composable
private fun TooltipRow(
    point: ChartPoint,
    swatch: Swatch,
    look: ChartLook
) {
    val style = look.style
    val type = PantrixTheme.typography.footnote
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(style.swatchGap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SwatchBox(swatch, point.color, style, look.paint.tooltipContainer)
        Layout(
            modifier = Modifier.weight(1f),
            content = {
                PantrixText(text = point.name, style = type, color = look.paint.tooltipLabel, maxLines = 1)
                PantrixText(
                    text = point.text,
                    style = type.copy(fontWeight = FontWeight.SemiBold),
                    color = look.paint.tooltipText,
                    maxLines = 1
                )
            },
            measurePolicy = remember(style) { NameAndValue(style.tooltipHorizontalPadding + style.swatchGap) }
        )
    }
}

/**
 * A name and a value on one line, [gap] apart at the least, the value at the end. Where the two do not fit, the name
 * has what the value leaves, and never less than [NAME_LEAST] of the line unless it is shorter than that itself: past
 * that it is the value that is cut.
 */
private class NameAndValue(private val gap: Dp) : MeasurePolicy {
    override fun MeasureScope.measure(
        measurables: List<Measurable>,
        constraints: Constraints
    ): MeasureResult {
        val (name, value) = measurables
        val between = gap.roundToPx()
        val nameWants = name.maxIntrinsicWidth(Constraints.Infinity)
        val wide = if (constraints.hasBoundedWidth) {
            constraints.maxWidth
        } else {
            nameWants + between + value.maxIntrinsicWidth(Constraints.Infinity)
        }
        val nameKeeps = minOf(nameWants, (wide * NAME_LEAST).toInt())
        val said = value.measure(Constraints(maxWidth = (wide - nameKeeps - between).coerceAtLeast(0)))
        val named = name.measure(Constraints(maxWidth = (wide - said.width - between).coerceAtLeast(0)))
        val tall = maxOf(named.height, said.height)
        return layout(wide, tall) {
            named.placeRelative(0, (tall - named.height) / 2)
            said.placeRelative(wide - said.width, (tall - said.height) / 2)
        }
    }

    override fun IntrinsicMeasureScope.maxIntrinsicWidth(
        measurables: List<IntrinsicMeasurable>,
        height: Int
    ): Int = measurables.sumOf { it.maxIntrinsicWidth(height) } + gap.roundToPx()

    override fun IntrinsicMeasureScope.minIntrinsicHeight(
        measurables: List<IntrinsicMeasurable>,
        width: Int
    ): Int = measurables.maxOf { it.minIntrinsicHeight(Constraints.Infinity) }
}

/** The least of a row's line that the name of a series has, however long the value is: two fifths. */
private const val NAME_LEAST = 0.4f

/**
 * The close at the head of a card held open, in the card's quieter colour: a small button with no fill, named by the
 * theme's word for closing, and tagged inside the chart's tooltip.
 */
@Composable
private fun TooltipClose(
    look: ChartLook,
    onClose: () -> Unit
) {
    PantrixIconButton(
        imageVector = PantrixIcons.Close,
        contentDescription = PantrixTheme.strings.close,
        onClick = onClose,
        modifier = Modifier.pantrixTestTag(look.tag?.let { "$it.Tooltip.Close" }),
        size = ButtonSize.ExtraSmall,
        colors = ButtonColors(container = Color.Transparent, content = look.paint.tooltipLabel)
    )
}

/** The lines of the card that are not rows, by which the card composes them. */
private enum class TooltipLine {
    Heading,
    More
}
