package com.pantrixui.android.components.date.datepicker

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
 * [PantrixDatePicker]'s geometry: the room of a day, the round mark a chosen day is drawn in, and the room around the
 * month.
 *
 * A day's room is as wide as a column of the week and as tall as a row of it, and the days touch: a press anywhere in
 * the room is the day's. It is Android's least touch target, 48dp, so that a month is seven targets wide, 360dp
 * across as a Material calendar is. A place too narrow for the month makes every day's room narrower, and its mark with
 * it, by the same share. A calendar given more width than that, as a sheet gives it with `Modifier.fillMaxWidth()`,
 * widens its columns to fill it, up to [maxCellWidth], and stands in the middle of what is left; its rows and its marks
 * keep their size.
 *
 * The room around the month and the gap under its title follow the density; a day's room, its widest and its mark do
 * not, as a touch target does not.
 *
 * @property cellSize The width and the height of a day's room: the column and the row. The title and the year's rooms
 *   are as tall.
 * @property daySize The width and the height of the round mark a chosen day, today and the day under a pointer are
 *   drawn in, in the middle of its room. A stretch of days is a band as tall.
 * @property padding The room between the calendar's edge and what it holds.
 * @property gap Between the title and the days of the week over the month.
 * @property maxCellWidth The widest a column grows to where the calendar is given more width than seven days' rooms:
 *   half as wide again as [cellSize].
 */
@Immutable
public class DatePickerStyle(
    public val cellSize: Dp = Dp.Unspecified,
    public val daySize: Dp = Dp.Unspecified,
    public val padding: Dp = Dp.Unspecified,
    public val gap: Dp = Dp.Unspecified,
    public val maxCellWidth: Dp = Dp.Unspecified
) : PantrixStyle<DatePickerStyle> {
    override fun merge(other: DatePickerStyle?): DatePickerStyle = if (other == null) {
        this
    } else {
        DatePickerStyle(
            cellSize = other.cellSize.takeOrElse { cellSize },
            daySize = other.daySize.takeOrElse { daySize },
            padding = other.padding.takeOrElse { padding },
            gap = other.gap.takeOrElse { gap },
            maxCellWidth = other.maxCellWidth.takeOrElse { maxCellWidth }
        )
    }

    override fun scaled(scale: Float): DatePickerStyle = if (scale == 1f) {
        this
    } else {
        DatePickerStyle(
            cellSize = cellSize,
            daySize = daySize,
            padding = padding.scaledForDensity(scale),
            gap = gap.scaledForDensity(scale),
            maxCellWidth = maxCellWidth
        )
    }

    override fun equals(other: Any?): Boolean = other is DatePickerStyle && cellSize == other.cellSize &&
        daySize == other.daySize && padding == other.padding && gap == other.gap &&
        maxCellWidth == other.maxCellWidth

    override fun hashCode(): Int = arrayOf(cellSize, daySize, padding, gap, maxCellWidth).contentHashCode()

    override fun toString(): String = "DatePickerStyle(cellSize=$cellSize, daySize=$daySize, padding=$padding, " +
        "gap=$gap, maxCellWidth=$maxCellWidth)"

    /** The date picker's style key: `PantrixTheme.style(DatePickerStyle)`. */
    public companion object : PantrixStyleKey<DatePickerStyle>("datePicker") {
        override val preset: DatePickerStyle =
            DatePickerStyle(48.dp, daySize = 40.dp, padding = 12.dp, gap = 4.dp, maxCellWidth = 72.dp)

        override fun brandOverride(overrides: ComponentTokenOverrides): DatePickerStyle? {
            return if (overrides.hasOverridesFor(name)) {
                DatePickerStyle(
                    cellSize = overrides.dimension("datePicker.cellSize"),
                    daySize = overrides.dimension("datePicker.daySize"),
                    padding = overrides.dimension("datePicker.padding"),
                    gap = overrides.dimension("datePicker.gap"),
                    maxCellWidth = overrides.dimension("datePicker.maxCellWidth")
                )
            } else {
                null
            }
        }
    }
}

/**
 * What a [PantrixDatePicker] is painted with, in place of the theme's colours: a colour that is set is used, and one
 * that is left out stays the theme's.
 *
 * A [selectedContainer] given here that is one of the theme's role colours brings the colour the theme pairs with it
 * for the chosen day's number, unless [selectedContent] is given too, and a [rangeContainer] brings its pair for the
 * days of a stretch, unless [rangeContent] is given. A fill no role has does not: what reads on it is the caller's to
 * give.
 *
 * The calendar paints no ground of its own: it stands on what is under it, a popover's, a dialog's, a sheet's or a
 * page's, and its words are the theme's for its grounds.
 *
 * @property content The days' numbers, the title and the arrows. The theme's `textPrimary`.
 * @property weekday The days of the week over the columns. The theme's `textSecondary`.
 * @property selectedContainer The round mark of a chosen day, and of a stretch's first and last. The primary role's
 *   `color`.
 * @property selectedContent The number on it. The primary role's `onColor`, or the colour a role's fill given as
 *   [selectedContainer] gives what stands on it.
 * @property rangeContainer The band under the days between a stretch's first and last. The primary role's
 *   `container`. While the last is being chosen under a pointer, the band to the day under it is drawn in half of it.
 * @property rangeContent The numbers on the band. The primary role's `onContainer`.
 * @property today The ring around today, and its number. The primary role's `color`.
 * @property hover The round mark under a pointer: which day a press would choose. A share of [content].
 * @property disabled The numbers of the days that cannot be chosen, and everything of a calendar that takes no
 *   choice. The theme's `textDisabled`.
 */
@Immutable
public data class DatePickerColors(
    public val content: Color = Color.Unspecified,
    public val weekday: Color = Color.Unspecified,
    public val selectedContainer: Color = Color.Unspecified,
    public val selectedContent: Color = Color.Unspecified,
    public val rangeContainer: Color = Color.Unspecified,
    public val rangeContent: Color = Color.Unspecified,
    public val today: Color = Color.Unspecified,
    public val hover: Color = Color.Unspecified,
    public val disabled: Color = Color.Unspecified
)

/** What a calendar is drawn in: the caller's colours, the theme's where one is not set, and what follows from them. */
@Immutable
internal data class DatePickerPaint(
    val content: Color,
    val weekday: Color,
    val selectedContainer: Color,
    val selectedContent: Color,
    val rangeContainer: Color,
    val rangeContent: Color,
    val today: Color,
    val hover: Color,
    val disabled: Color
) {
    /** The band to the day under a pointer while a stretch's last day is being chosen: lighter than a chosen one. */
    val previewContainer: Color get() = rangeContainer.copy(alpha = rangeContainer.alpha * PREVIEW_ALPHA)
}

/** These colours with the theme's where one is not set. */
@Composable
@ReadOnlyComposable
internal fun DatePickerColors?.orTheme(): DatePickerPaint {
    val theme = PantrixTheme.colors
    val own = this ?: DatePickerColors()
    val primary = theme.primary
    val content = own.content.takeOrElse { theme.textPrimary }
    return DatePickerPaint(
        content = content,
        weekday = own.weekday.takeOrElse { theme.textSecondary },
        selectedContainer = own.selectedContainer.takeOrElse { primary.color },
        selectedContent = own.selectedContent.takeOrElse {
            theme.contentOn(own.selectedContainer, usual = primary.color, otherwise = primary.onColor)
        },
        rangeContainer = own.rangeContainer.takeOrElse { primary.container },
        rangeContent = own.rangeContent.takeOrElse {
            theme.contentOn(own.rangeContainer, usual = primary.container, otherwise = primary.onContainer)
        },
        today = own.today.takeOrElse { primary.color },
        hover = own.hover.takeOrElse { content.copy(alpha = content.alpha * HOVER_ALPHA) },
        disabled = own.disabled.takeOrElse { theme.textDisabled }
    )
}

/** How much of the content's colour is laid under a day while a pointer is over it, as a menu's row is. */
private const val HOVER_ALPHA = 0.08f

/** How much of the band's colour the band to the day under a pointer has. */
private const val PREVIEW_ALPHA = 0.5f
