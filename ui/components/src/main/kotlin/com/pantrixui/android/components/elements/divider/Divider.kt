package com.pantrixui.android.components.elements.divider

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixComponentPart
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor

/** Which way a [PantrixDivider] runs: across its container, or down it. */
public enum class DividerOrientation {
    /** Across its container: a [PantrixHorizontalDivider]. */
    Horizontal,

    /** Down its container: a [PantrixVerticalDivider]. */
    Vertical
}

/**
 * Where a horizontal divider's label sits along the line. At the start or the end, a short stretch of line stays on the
 * label's side.
 */
public enum class DividerAlign {
    /** Near the start of the line: the left, and the right in a language read from the right. */
    Start,

    /** In the middle of the line: where a label sits unless told. */
    Center,

    /** Near the end of the line. */
    End
}

/**
 * A line that separates content: a [PantrixHorizontalDivider] or a [PantrixVerticalDivider], by [orientation].
 *
 * [label] and [align] apply to a horizontal divider only.
 *
 * Given no [color], the line is the theme's `divider` on the theme's own grounds. On a fill, where that line would
 * not read, it is a share of the colour that is written there: a divider on a role's surface, in a filled card or
 * between the rows of a menu in a colour of the caller's is told by what is around it, as a text is. A label is the
 * theme's `textSecondary` on the theme's grounds, and the colour that is written there on a fill.
 *
 * @param modifier the divider's modifier: a horizontal one is as wide as it lets it be, and a vertical one as tall.
 * @param orientation which way the line runs: across its container unless told.
 * @param color the line's colour, or else the theme's `divider`, and on a fill a share of what is written there.
 * @param label what a horizontal line says on itself, which a screen reader reads; null for a line alone.
 * @param align where a horizontal line's [label] sits along it: in its middle unless told.
 * @param thickness how thick the line is: 1dp unless told.
 * @param startIndent the gap before a horizontal line without a label, or above a vertical one: none unless told.
 * @param dash how the line is broken into dashes, as a dashed rule sets a form's actions apart, or null for a solid
 *   line.
 */
@PantrixComponent(
    name = "Divider",
    category = "elements",
    description = "A line that separates content, across its container or down it; decorative, unless a horizontal " +
        "one carries a label for a screen reader to read.",
    keywords = ["separator", "line", "rule", "horizontal rule", "hr", "vertical divider"]
)
@PantrixExample(
    title = "Between rows",
    code = """
Column {
    PantrixText(stringResource(R.string.profile))
    PantrixDivider()
    PantrixText(stringResource(R.string.security))
}
"""
)
@PantrixExample(
    title = "A label between two ways in",
    code = """PantrixDivider(label = stringResource(R.string.or))"""
)
@PantrixExample(
    title = "Vertical, between toolbar groups",
    code = """PantrixVerticalDivider(modifier = Modifier.height(PantrixTheme.spacing.xl))"""
)
@PantrixExample(
    title = "A dashed rule over a form's actions",
    code = """PantrixHorizontalDivider(dash = DividerDash(dash = 3.dp))"""
)
@Composable
public fun PantrixDivider(
    modifier: Modifier = Modifier,
    orientation: DividerOrientation = DividerOrientation.Horizontal,
    color: Color = Color.Unspecified,
    label: String? = null,
    align: DividerAlign = DividerAlign.Center,
    thickness: Dp = DefaultThickness,
    startIndent: Dp = DefaultStartIndent,
    dash: DividerDash? = null
) {
    if (orientation == DividerOrientation.Horizontal) {
        PantrixHorizontalDivider(
            modifier = modifier,
            color = color,
            label = label,
            align = align,
            thickness = thickness,
            startIndent = startIndent,
            dash = dash
        )
    } else {
        PantrixVerticalDivider(
            modifier = modifier,
            color = color,
            thickness = thickness,
            startIndent = startIndent,
            dash = dash
        )
    }
}

/**
 * A horizontal line as wide as its container and [thickness] tall.
 *
 * Without a [label], the line is decorative, hidden from screen readers, and [startIndent] leaves a gap before it.
 * With one, the label sits on the line where [align] puts it and a screen reader reads it; [startIndent] is not used.
 *
 * Given no [color], it is drawn as a [PantrixDivider] is: in the theme's `divider`, or on a fill in a share of what
 * is written there. Given a [dash], it is broken into dashes from its start, on both sides of a label.
 *
 * @param modifier the line's modifier.
 * @param color the line's colour, or else the one it takes where it stands.
 * @param label what the line says on itself; null for a line alone.
 * @param align where the [label] sits along the line.
 * @param thickness how thick the line is.
 * @param startIndent the gap before a line without a label.
 */
@PantrixComponentPart(of = "Divider")
@Composable
public fun PantrixHorizontalDivider(
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    label: String? = null,
    align: DividerAlign = DividerAlign.Center,
    thickness: Dp = DefaultThickness,
    startIndent: Dp = DefaultStartIndent,
    dash: DividerDash? = null
) {
    val line = color.takeOrElse { lineWhereItStands() }
    if (label != null) {
        val (startWeight, endWeight) = align.lineWeights()
        Row(
            modifier = modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LabelLine(weight = startWeight, color = line, thickness = thickness, dash = dash)
            PantrixText(
                text = label,
                style = PantrixTheme.typography.label,
                // The theme writes a second text for its own grounds alone. On a fill the label is what is written
                // there.
                color = LocalPantrixContentColor.current.takeOrElse { PantrixTheme.colors.textSecondary },
                modifier = Modifier.padding(horizontal = PantrixTheme.spacing.lg)
            )
            LabelLine(weight = endWeight, color = line, thickness = thickness, dash = dash)
        }
    } else {
        Box(
            modifier = modifier
                .thenIf(condition = startIndent > DefaultStartIndent) { padding(start = startIndent) }
                .fillMaxWidth()
                .height(thickness)
                .lineOf(line, dash)
                .semantics { hideFromAccessibility() }
        )
    }
}

/**
 * A vertical line as tall as its container and [thickness] wide, hidden from screen readers. [startIndent] leaves a gap
 * above it.
 *
 * Given no [color], it is drawn as a [PantrixDivider] is: in the theme's `divider`, or on a fill in a share of what
 * is written there. Given a [dash], it is broken into dashes from its top.
 *
 * @param modifier the line's modifier.
 * @param color the line's colour, or else the one it takes where it stands.
 * @param thickness how thick the line is.
 * @param startIndent the gap above the line.
 */
@PantrixComponentPart(of = "Divider")
@Composable
public fun PantrixVerticalDivider(
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    thickness: Dp = DefaultThickness,
    startIndent: Dp = DefaultStartIndent,
    dash: DividerDash? = null
) {
    Box(
        modifier = modifier
            .thenIf(condition = startIndent > DefaultStartIndent) { padding(top = startIndent) }
            .fillMaxHeight()
            .width(thickness)
            .lineOf(color.takeOrElse { lineWhereItStands() }, dash, down = true)
            .semantics { hideFromAccessibility() }
    )
}

/** One of the two lines beside a label, taking [weight] of the width the label leaves. */
@Composable
private fun RowScope.LabelLine(
    weight: Float,
    color: Color,
    thickness: Dp,
    dash: DividerDash?
) {
    Box(
        modifier = Modifier
            .weight(weight)
            .height(thickness)
            .lineOf(color, dash)
    )
}

/** The weights of the lines before and after the label: equal when it is centred, short on its side otherwise. */
private fun DividerAlign.lineWeights(): Pair<Float, Float> = when (this) {
    DividerAlign.Start -> SHORT_LINE_WEIGHT to LONG_LINE_WEIGHT
    DividerAlign.Center -> 1f to 1f
    DividerAlign.End -> LONG_LINE_WEIGHT to SHORT_LINE_WEIGHT
}

/**
 * The line to draw on a fill that is written in this colour: a share of it, as the edge of a subtle button is. The
 * theme draws its `divider` for its own grounds, and nothing says that it shows on another fill.
 */
internal fun Color.asLineOnAFill(): Color = copy(alpha = alpha * LINE_ON_A_FILL)

/**
 * The colour of a line that is given none, where it stands: the theme's `divider` on the theme's own grounds, which
 * give what stands on them no colour, and a share of what is written there on a fill, which does.
 */
@Composable
@ReadOnlyComposable
internal fun lineWhereItStands(): Color {
    val written = LocalPantrixContentColor.current
    return if (written.isSpecified) written.asLineOnAFill() else PantrixTheme.colors.divider
}

/** The line on the side of a label at the start or the end takes a tenth of the width the label leaves. */
private const val SHORT_LINE_WEIGHT = 0.1f
private const val LONG_LINE_WEIGHT = 1f - SHORT_LINE_WEIGHT

/** How much of what is written on a fill a line there is. */
private const val LINE_ON_A_FILL = 0.3f

/** How thick a divider is unless it is told: 1dp. */
public val DefaultThickness: Dp = 1.dp

/** The gap before a divider unless it is told: none. */
public val DefaultStartIndent: Dp = 0.dp
