package com.pantrixui.android.components.chart.funnel

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.text.font.FontWeight
import com.pantrixui.android.components.chart.cartesian.PlacedWords
import com.pantrixui.android.components.chart.tile.TileMark
import com.pantrixui.android.components.chart.tile.TileRoom
import com.pantrixui.android.components.elements.divider.DividerDash
import com.pantrixui.android.foundation.token.color.PantrixColors

/**
 * A [FunnelLoss] in the colours it is drawn in, the theme's roles taken for those it leaves out.
 *
 * @property fill What the box is filled with.
 * @property border Its edge's colour.
 * @property dash How its edge is broken, or null for solid.
 * @property writesCount Whether how many were lost is written in it.
 * @property format How the count is written, or null for as the stages write their values.
 * @property countColor The count's colour, or unspecified for the chart's label colour.
 * @property countWeight The count's weight, or null for the chart's type's own.
 */
internal class LossPaint(
    val fill: Color,
    val border: Color,
    val dash: DividerDash?,
    val writesCount: Boolean,
    val format: ((Double) -> String)? = null,
    val countColor: Color = Color.Unspecified,
    val countWeight: FontWeight? = null
)

/** This loss in the colours it is drawn in: the danger role's soft fill and its colour where it gives none. */
internal fun FunnelLoss.paintedBy(theme: PantrixColors): LossPaint = LossPaint(
    fill = color.takeOrElse { theme.danger.container },
    border = border.takeOrElse { theme.danger.color },
    dash = dash,
    writesCount = writesCount,
    format = format,
    countColor = countColor,
    countWeight = countWeight
)

/**
 * What the stage [index] lost against the one before it, which reached [before] across, where the funnel shows it:
 * the box of that stage behind this one's bar, and how many were lost in what the bar leaves of it, where that has
 * room and the stage is [quiet], with nothing of its own written beside it. Null where it lost nothing or the funnel
 * shows no loss.
 */
internal fun FunnelParts.lossOf(
    index: Int,
    stage: Stage,
    before: Float?,
    quiet: Boolean,
    room: TileRoom
): Pair<TileMark, List<PlacedWords>>? {
    val loss = drawn.loss
    if (loss == null || before == null || before <= stage.start) return null
    val mark = TileMark(stage.boxOf(before).corners(), loss.fill, loss.border, loss.dash, foot = stage.foot)
    val lost = model.amounts[index - 1] - model.amounts[index]
    val text = loss.format?.invoke(lost) ?: words.labels?.format?.invoke(lost) ?: words.strings.decimal(lost)
    val count = stage.lossPart(before)?.wordsIn(text, room, atTop = stage.turned && stage.standing)
        ?.copy(color = loss.countColor, weight = loss.countWeight)
        .takeIf { loss.writesCount && quiet }
    return mark to listOfNotNull(count)
}

/** The four corners of this rectangle, around it from its top left. */
private fun Rect.corners(): List<Offset> = listOf(topLeft, topRight, bottomRight, bottomLeft)

/**
 * The part of the box of the stage before this one, [before] across, that this stage's bar leaves uncovered: over a
 * standing bar, past its end down the box, and on the side before the bar where it stands in the middle. Null where
 * the bar leaves none of it.
 */
private fun Stage.lossPart(before: Float): Rect? {
    val box = boxOf(before)
    val own = boxOf(start)
    val part = when {
        // Over the bar, standing or in the middle of its column.
        turned -> Rect(box.left, box.top, box.right, own.top)

        // Past a standing bar's end, down the box.
        standing && rtl -> Rect(box.left, box.top, own.left, box.bottom)

        standing -> Rect(own.right, box.top, box.right, box.bottom)

        // Before a bar in the middle of its row, where lines start.
        rtl -> Rect(own.right, box.top, box.right, box.bottom)

        else -> Rect(box.left, box.top, own.left, box.bottom)
    }
    return part.takeIf { it.width > 0f && it.height > 0f }
}

/**
 * [text] on one line in the middle of this rectangle across, a pad in from its sides: in its middle, or a pad under
 * its top where [atTop]. Null where it has no room for it.
 */
private fun Rect.wordsIn(
    text: String,
    room: TileRoom,
    atTop: Boolean
): PlacedWords? {
    val wide = room.wide(text)
    val tall = if (atTop) room.line + room.pad else room.line
    if (wide + room.pad * 2f > width || tall > height) return null
    return PlacedWords(text, center.x - wide / 2f, if (atTop) top + room.pad else center.y - room.line / 2f)
}
