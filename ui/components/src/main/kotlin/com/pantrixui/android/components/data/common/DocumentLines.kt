package com.pantrixui.android.components.data.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.LayoutModifier
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * This type as a document's lines are set in it: the lines of a JSON view, of a code block. Every line of text is as
 * tall as the type's line height, the first and the last too, which a text otherwise trims: what stands beside a
 * line is half way up its first line, and a line that goes on under itself is twice as tall as one that does not. It
 * is laid out from left to right whatever letters it holds, so that a name stays before its value.
 */
internal fun TextStyle.forLines(): TextStyle = copy(
    lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
    textDirection = TextDirection.Ltr
)

/**
 * Gives the list a height where it is told none. A lazy list cannot be measured without one, and in a page that
 * scrolls the view is told none: there it is measured in [room], and is as tall as its lines where they fit in it.
 *
 * It also answers what the view asks for by itself, which a list that is composed as it is measured cannot be asked:
 * no width, since it takes the width it is given, and the height of its lines where the view knows it before they are
 * built, [asksFor], or none. A parent that sizes its children by what they ask for, a row as tall as its tallest
 * child, then makes room for the lines it was told of, and is sized by the others where it was told none.
 *
 * @property room The tallest the list may be where it is told no height: [TALLEST] for a document whose lines can
 *   all be built at once, and the window's height for a longer one, which then scrolls in it.
 * @property asksFor How tall the list's lines are, in pixels, where the view can tell it before they are built: a
 *   short document whose every line is one line tall. Zero where it cannot.
 */
internal data class AsTallAsItsLines(
    private val room: Int,
    private val asksFor: Int = 0
) : LayoutModifier {
    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints
    ): MeasureResult {
        val told = if (constraints.hasBoundedHeight) {
            constraints
        } else {
            Constraints.fitPrioritizingWidth(
                minWidth = constraints.minWidth,
                maxWidth = constraints.maxWidth,
                minHeight = constraints.minHeight,
                maxHeight = room
            )
        }
        val placeable = measurable.measure(told)
        return layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    }

    override fun IntrinsicMeasureScope.minIntrinsicWidth(
        measurable: IntrinsicMeasurable,
        height: Int
    ): Int = 0

    override fun IntrinsicMeasureScope.maxIntrinsicWidth(
        measurable: IntrinsicMeasurable,
        height: Int
    ): Int = 0

    override fun IntrinsicMeasureScope.minIntrinsicHeight(
        measurable: IntrinsicMeasurable,
        width: Int
    ): Int = asksFor

    override fun IntrinsicMeasureScope.maxIntrinsicHeight(
        measurable: IntrinsicMeasurable,
        width: Int
    ): Int = asksFor
}

/**
 * The tallest a view's lines may be where the view is told no height and holds too many lines to build at once: what
 * the window has left when the view's [edge] is taken off, so that the view itself is as tall as the window.
 */
@Composable
internal fun windowRoom(edge: Dp): Int {
    val window = LocalWindowInfo.current.containerSize.height
    return (window - with(LocalDensity.current) { edge.roundToPx() } * 2).coerceAtLeast(0)
}

/**
 * How wide the widest line number of a document whose last line is numbered [count] is in [type], or nothing where
 * the lines carry no numbers: every line leaves that room, so that the lines start under one another.
 */
@Composable
internal fun digitsWidth(
    count: Int,
    type: TextStyle,
    numbered: Boolean
): Dp {
    if (!numbered) return 0.dp
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val digits = count.toString().length
    return remember(measurer, type, digits, density) {
        with(density) { measurer.measure(WIDEST_DIGIT.repeat(digits), type).size.width.toDp() }
    }
}

/**
 * How wide the widest of [signs], the signs marks put before their lines' numbers, is in [type], or nothing where no
 * line has one: every line leaves that room, so that the numbers and the code start under one another.
 */
@Composable
internal fun signsWidth(
    signs: Set<String>,
    type: TextStyle
): Dp {
    if (signs.isEmpty()) return 0.dp
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    return remember(measurer, type, signs, density) {
        with(density) { signs.maxOf { measurer.measure(it, type).size.width }.toDp() }
    }
}

/** The tallest room a list can be measured in: `Constraints` cuts it to what it can hold beside the width. */
internal const val TALLEST: Int = Int.MAX_VALUE - 1

/**
 * How many lines a view builds at once where it is told no height. A document that has more than this when all of
 * it is open is no taller than the window there, and scrolls in it, so that it builds the lines on the screen and no
 * other. The document's own lines are counted and not the ones shown: a view that changed its height as its reader
 * unfolded the three hundred and first line would move the page under them.
 */
internal const val MANY_LINES: Int = 300

/** A digit as wide as any: a line number's room is measured in it. */
private const val WIDEST_DIGIT = "0"
