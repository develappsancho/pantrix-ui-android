package com.pantrixui.android.components.date.timepicker

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.contentOn
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey
import com.pantrixui.android.foundation.token.style.scaledForDensity

/**
 * [PantrixTimePicker]'s geometry: the room of a value in a column, the pill a chosen value is drawn in, how wide a
 * column is, and the room around the columns.
 *
 * A value's room is as wide as its column and as tall as a row, and the rows touch: a press anywhere in the room is the
 * value's. A row is Android's least touch target, 48dp, as a calendar's day is. A column shows five rows and scrolls
 * through the rest.
 *
 * The room around the columns and the gap under their names follow the density; a row, its pill and a column's width
 * do not, as a touch target does not.
 *
 * @property cellSize The height of a value's room: a row.
 * @property markHeight The height of the pill a chosen value and the value under a pointer are drawn in, in the middle
 *   of its room. It is most of the column wide.
 * @property columnWidth The width of a column of values.
 * @property padding The room between the picker's edge and its columns.
 * @property gap Between the columns' names and their values.
 */
@Immutable
public class TimePickerStyle(
    public val cellSize: Dp = Dp.Unspecified,
    public val markHeight: Dp = Dp.Unspecified,
    public val columnWidth: Dp = Dp.Unspecified,
    public val padding: Dp = Dp.Unspecified,
    public val gap: Dp = Dp.Unspecified
) : PantrixStyle<TimePickerStyle> {
    override fun merge(other: TimePickerStyle?): TimePickerStyle = if (other == null) {
        this
    } else {
        TimePickerStyle(
            cellSize = other.cellSize.takeOrElse { cellSize },
            markHeight = other.markHeight.takeOrElse { markHeight },
            columnWidth = other.columnWidth.takeOrElse { columnWidth },
            padding = other.padding.takeOrElse { padding },
            gap = other.gap.takeOrElse { gap }
        )
    }

    override fun scaled(scale: Float): TimePickerStyle = if (scale == 1f) {
        this
    } else {
        TimePickerStyle(
            cellSize = cellSize,
            markHeight = markHeight,
            columnWidth = columnWidth,
            padding = padding.scaledForDensity(scale),
            gap = gap.scaledForDensity(scale)
        )
    }

    override fun equals(other: Any?): Boolean = other is TimePickerStyle && cellSize == other.cellSize &&
        markHeight == other.markHeight && columnWidth == other.columnWidth && padding == other.padding &&
        gap == other.gap

    override fun hashCode(): Int = arrayOf(cellSize, markHeight, columnWidth, padding, gap).contentHashCode()

    override fun toString(): String = "TimePickerStyle(cellSize=$cellSize, markHeight=$markHeight, " +
        "columnWidth=$columnWidth, padding=$padding, gap=$gap)"

    /** The time picker's style key: `PantrixTheme.style(TimePickerStyle)`. */
    public companion object : PantrixStyleKey<TimePickerStyle>("timePicker") {
        override val preset: TimePickerStyle =
            TimePickerStyle(48.dp, markHeight = 40.dp, columnWidth = 72.dp, padding = 12.dp, gap = 4.dp)

        override fun brandOverride(overrides: ComponentTokenOverrides): TimePickerStyle? {
            return if (overrides.hasOverridesFor(name)) {
                TimePickerStyle(
                    cellSize = overrides.dimension("timePicker.cellSize"),
                    markHeight = overrides.dimension("timePicker.markHeight"),
                    columnWidth = overrides.dimension("timePicker.columnWidth"),
                    padding = overrides.dimension("timePicker.padding"),
                    gap = overrides.dimension("timePicker.gap")
                )
            } else {
                null
            }
        }
    }
}

/**
 * What a [PantrixTimePicker] is painted with, in place of the theme's colours: a colour that is set is used, and one
 * that is left out stays the theme's.
 *
 * A [selectedContainer] given here that is one of the theme's role colours brings the colour the theme pairs with it
 * for the chosen value's number, unless [selectedContent] is given too. A fill no role has does not: what reads on it
 * is the caller's to give.
 *
 * The picker paints no ground of its own: it stands on what is under it, a popover's, a dialog's, a sheet's or a
 * page's.
 *
 * @property content The values' numbers and the mark between the hours and the minutes. The theme's `textPrimary`.
 * @property heading The columns' names over them. The theme's `textSecondary`.
 * @property selectedContainer The pill of a chosen value. The primary role's `color`.
 * @property selectedContent The number on it. The primary role's `onColor`, or the colour a role's fill given as
 *   [selectedContainer] gives what stands on it.
 * @property hover The pill under a pointer: which value a press would choose. A share of [content].
 * @property disabled The values that cannot be chosen, and everything of a picker that takes no choice. The theme's
 *   `textDisabled`.
 */
@Immutable
public data class TimePickerColors(
    public val content: Color = Color.Unspecified,
    public val heading: Color = Color.Unspecified,
    public val selectedContainer: Color = Color.Unspecified,
    public val selectedContent: Color = Color.Unspecified,
    public val hover: Color = Color.Unspecified,
    public val disabled: Color = Color.Unspecified
)

/** What a time picker is drawn in: the caller's colours, and the theme's where one is not set. */
@Immutable
internal data class TimePickerPaint(
    val content: Color,
    val heading: Color,
    val selectedContainer: Color,
    val selectedContent: Color,
    val hover: Color,
    val disabled: Color
)

/** These colours with the theme's where one is not set. */
@Composable
@ReadOnlyComposable
internal fun TimePickerColors?.orTheme(): TimePickerPaint {
    val theme = PantrixTheme.colors
    val own = this ?: TimePickerColors()
    val primary = theme.primary
    val content = own.content.takeOrElse { theme.textPrimary }
    return TimePickerPaint(
        content = content,
        heading = own.heading.takeOrElse { theme.textSecondary },
        selectedContainer = own.selectedContainer.takeOrElse { primary.color },
        selectedContent = own.selectedContent.takeOrElse {
            theme.contentOn(own.selectedContainer, usual = primary.color, otherwise = primary.onColor)
        },
        hover = own.hover.takeOrElse { content.copy(alpha = content.alpha * HOVER_ALPHA) },
        disabled = own.disabled.takeOrElse { theme.textDisabled }
    )
}

/** How much of the content's colour is laid under a value while a pointer is over it, as a calendar's day is. */
private const val HOVER_ALPHA = 0.08f
