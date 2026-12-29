package com.pantrixui.android.components.date.datepicker

import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.common.Said
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.date.PantrixDate
import com.pantrixui.android.foundation.date.PantrixDateRange
import com.pantrixui.android.foundation.date.rememberToday
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.platform.HapticType
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlin.math.roundToInt

/**
 * A calendar to choose a day from, a month at a time: the month's title between the arrows that turn it, the days of
 * the week over its columns, and its days.
 *
 * The calendar is the choice itself, and stands where it is put: in the page, or in a `PantrixPopover`, a
 * `PantrixDialog` or a `PantrixSheet` that a button or a field opens. It paints no ground of its own and holds nothing
 * of the choice: [selected] is the caller's, and a press on a day hands it to [onSelect]. What it keeps is the month on
 * show, which starts at the chosen day's, or today's, and goes to the chosen day's month when the caller chooses one
 * that is not on show.
 *
 * The days a calendar cannot take are drawn faint and cannot be chosen: those before [minDate] and after [maxDate],
 * which the arrows do not turn to either, and those between that [isDateEnabled] leaves out, a weekend, a day that is
 * full. Pressing the title shows the years in place of the days, and choosing one turns the calendar to the same
 * month of that year.
 *
 * The calendar is one stop for Tab, on the chosen day, today or the month's first, and its keys walk the days as a
 * calendar's do: the arrows a day or a week, Page Up and Page Down a month, with Shift a year, Home and End the week's
 * first and last day; Enter and Space choose. A screen reader hears each day in full, with the day of the week, and is
 * told politely when the month changes.
 *
 * Days are [PantrixDate]s, with no library of dates: docs/guide/date-time/DATE_TIME_GUIDE.md turns them into an app's
 * own.
 *
 * ```
 * var due by remember { mutableStateOf<PantrixDate?>(null) }
 * PantrixDatePicker(
 *     selected = due,
 *     onSelect = { due = it },
 *     minDate = PantrixDate.today(),
 *     tagKey = "due"
 * )
 * ```
 *
 * @param selected the chosen day, or null while none is.
 * @param onSelect handed the day a press chose: one that can be chosen.
 * @param modifier the calendar's modifier. The calendar is seven days wide, and narrower where it is given less room.
 *   Given a width, as `Modifier.fillMaxWidth()` gives it the width of a sheet, it fills it: its columns grow as far as
 *   `DatePickerStyle.maxCellWidth`, and past that it stands in the middle.
 * @param minDate the first day that can be chosen, or null for none so early.
 * @param maxDate the last day that can be chosen, or null for none so late.
 * @param isDateEnabled whether a day between them can be chosen, or null where every one can.
 * @param firstDayOfWeek the day the weeks start on, as ISO 8601 numbers the days: 1 is Monday and 7 is Sunday. Null
 *   is the language's, `PantrixLocale.firstDayOfWeek`: Sunday in English, Monday in Turkish, Saturday in Arabic.
 * @param enabled whether a day can be chosen at all. A calendar that takes no choice is drawn faint.
 * @param today the day marked as today: by default the one the screen's clock shows ([rememberToday]), which turns at
 *   midnight. A test gives a day of its own.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets
 *   change.
 * @param colors this calendar's own colours: the ones it sets, with the theme's for the rest.
 * @param tagKey the calendar's automation key: it is `DatePicker_<tagKey>`, and its days are
 *   `DatePicker_<tagKey>.Day_2026_10_17`.
 * @throws IllegalArgumentException where [maxDate] is before [minDate], or [firstDayOfWeek] is not a day of the week.
 */
@PantrixComponent(
    name = "DatePicker",
    category = "date",
    description = "A calendar to choose a day or a stretch of days from, a month at a time, with the days that " +
        "cannot be chosen drawn faint and a grid of years to turn it far.",
    keywords = ["calendar", "date selector", "date range", "month view", "day picker"]
)
@PantrixExample(
    title = "A delivery day within the next month, on weekdays",
    code = """
var delivery by remember { mutableStateOf<PantrixDate?>(null) }
val today = rememberToday()
PantrixDatePicker(
    selected = delivery,
    onSelect = { delivery = it },
    minDate = today.plusDays(1),
    maxDate = today.plusMonths(1),
    isDateEnabled = { it.dayOfWeek <= 5 },
    tagKey = "delivery"
)
"""
)
@PantrixExample(
    title = "The nights of a stay, from a week that starts on Monday",
    code = """
var stay by remember { mutableStateOf<PantrixDateRange?>(null) }
PantrixDatePicker(
    selectedRange = stay,
    onRangeSelect = { stay = it },
    minDate = rememberToday(),
    firstDayOfWeek = 1,
    tagKey = "stay"
)
"""
)
@Composable
public fun PantrixDatePicker(
    selected: PantrixDate?,
    onSelect: (PantrixDate) -> Unit,
    modifier: Modifier = Modifier,
    minDate: PantrixDate? = null,
    maxDate: PantrixDate? = null,
    isDateEnabled: ((PantrixDate) -> Boolean)? = null,
    firstDayOfWeek: Int? = null,
    enabled: Boolean = true,
    today: PantrixDate = rememberToday(),
    style: DatePickerStyle? = null,
    colors: DatePickerColors? = null,
    tagKey: String? = null
) {
    val current by rememberUpdatedState(onSelect)
    Calendar(
        choosing = remember(selected) { Choosing.OneDay(selected) { current(it) } },
        modifier = modifier,
        bounds = DayBounds(minDate, maxDate, isDateEnabled),
        firstDayOfWeek = firstDayOfWeek,
        enabled = enabled,
        today = today,
        style = style,
        colors = colors,
        tagKey = tagKey
    )
}

/**
 * A calendar to choose a stretch of days from: a stay, a leave, the days a report is of. It is the calendar that
 * chooses a day, pressed twice: its first press chooses the first day of the stretch and its second the last.
 *
 * The second press ends the stretch on its day, or on the first day again for a stretch of one day, and [onRangeSelect]
 * is handed the stretch; one before the first day starts the stretch again from there. Between the two presses the
 * first day is the calendar's own, and under a pointer the stretch it would make is drawn lighter. A stretch may run
 * over days that cannot be chosen; its first and its last day are ones that can.
 *
 * [selectedRange] is the caller's: the calendar draws it with its first and last day marked and a band under the days
 * between, and goes to its first day's month when the caller chooses one of which no day is on show.
 *
 * @param selectedRange the chosen stretch, or null while none is.
 * @param onRangeSelect handed the stretch two presses chose.
 * @param modifier the calendar's modifier. The calendar is seven days wide, and narrower where it is given less room;
 *   given a width, it fills it as far as `DatePickerStyle.maxCellWidth` lets its columns grow.
 * @param minDate the first day that can be chosen, or null for none so early.
 * @param maxDate the last day that can be chosen, or null for none so late.
 * @param isDateEnabled whether a day between them can be the first or the last day of a stretch, or null where every
 *   one can.
 * @param firstDayOfWeek the day the weeks start on, as ISO 8601 numbers the days: 1 is Monday and 7 is Sunday. Null
 *   is the language's, `PantrixLocale.firstDayOfWeek`.
 * @param enabled whether a stretch can be chosen at all. A calendar that takes no choice is drawn faint.
 * @param today the day marked as today: by default the one the screen's clock shows ([rememberToday]), which turns at
 *   midnight. A test gives a day of its own.
 * @param style this call's own style: over every enclosing one and under the density.
 * @param colors this calendar's own colours: the ones it sets, with the theme's for the rest.
 * @param tagKey the calendar's automation key: it is `DatePicker_<tagKey>`, and its days are
 *   `DatePicker_<tagKey>.Day_2026_10_17`.
 * @throws IllegalArgumentException where [maxDate] is before [minDate], or [firstDayOfWeek] is not a day of the week.
 */
@Composable
public fun PantrixDatePicker(
    selectedRange: PantrixDateRange?,
    onRangeSelect: (PantrixDateRange) -> Unit,
    modifier: Modifier = Modifier,
    minDate: PantrixDate? = null,
    maxDate: PantrixDate? = null,
    isDateEnabled: ((PantrixDate) -> Boolean)? = null,
    firstDayOfWeek: Int? = null,
    enabled: Boolean = true,
    today: PantrixDate = rememberToday(),
    style: DatePickerStyle? = null,
    colors: DatePickerColors? = null,
    tagKey: String? = null
) {
    val current by rememberUpdatedState(onRangeSelect)
    Calendar(
        choosing = remember(selectedRange) { Choosing.Stretch(selectedRange) { current(it) } },
        modifier = modifier,
        bounds = DayBounds(minDate, maxDate, isDateEnabled),
        firstDayOfWeek = firstDayOfWeek,
        enabled = enabled,
        today = today,
        style = style,
        colors = colors,
        tagKey = tagKey
    )
}

/** What a calendar chooses: one day, or a stretch of days. */
internal sealed interface Choosing {
    /** The days the caller chose: the calendar turns to show one of them when it shows none. */
    val days: List<PantrixDate>

    /** One day, [selected], which a press hands to [onSelect]. */
    class OneDay(
        val selected: PantrixDate?,
        val onSelect: (PantrixDate) -> Unit
    ) : Choosing {
        override val days: List<PantrixDate> = listOfNotNull(selected)
    }

    /** A stretch, [selected], which two presses hand to [onSelect]. */
    class Stretch(
        val selected: PantrixDateRange?,
        val onSelect: (PantrixDateRange) -> Unit
    ) : Choosing {
        override val days: List<PantrixDate> = listOfNotNull(selected?.start, selected?.end)
    }
}

/**
 * What a calendar's parts are drawn with: its geometry and its colours, its tag and key, whether it takes a choice,
 * the day its weeks start on, today, and which way its words run.
 *
 * @property stopFocus the focus of the day that is the month's stop for Tab, where the focus that comes into the
 *   calendar goes to that day first: in a field's calendar, opened from the field. Null in a calendar of its own.
 */
@Immutable
@Suppress("LongParameterList") // What every part of a calendar is drawn with, read in one place.
internal class CalendarLook(
    val style: DatePickerStyle,
    val paint: DatePickerPaint,
    val tag: String?,
    val tagKey: String?,
    val enabled: Boolean,
    val firstDayOfWeek: Int,
    val today: PantrixDate,
    val rtl: Boolean,
    val stopFocus: FocusRequester? = null
)

/**
 * The calendar, whichever it chooses: its title and arrows, and its days or its years.
 *
 * @param focusesItsDayFirst whether the focus that comes into the calendar goes to its day first, the chosen one or
 *   today, and not to its first arrow: as a date field's calendar takes it, opened by the keyboard. The arrows and the
 *   title are then a Shift+Tab away. The years have no such day, and the focus goes in as it would.
 */
@Composable
internal fun Calendar(
    choosing: Choosing,
    modifier: Modifier,
    bounds: DayBounds,
    firstDayOfWeek: Int?,
    enabled: Boolean,
    today: PantrixDate,
    style: DatePickerStyle?,
    colors: DatePickerColors?,
    tagKey: String?,
    focusesItsDayFirst: Boolean = false
) {
    require(firstDayOfWeek == null || firstDayOfWeek in 1..DAYS_IN_A_WEEK) {
        "A week starts on one of its days, 1 for Monday to 7 for Sunday: $firstDayOfWeek"
    }
    val tag = rememberPantrixTestTag(component = COMPONENT, tagKey = tagKey)
    val dayFocus = remember { FocusRequester() }
    val look = CalendarLook(
        style = PantrixTheme.style(DatePickerStyle, style),
        paint = colors.orTheme(),
        tag = tag,
        tagKey = tagKey,
        enabled = enabled,
        firstDayOfWeek = firstDayOfWeek ?: PantrixTheme.locale.firstDayOfWeek,
        today = today,
        rtl = LocalLayoutDirection.current == LayoutDirection.Rtl,
        stopFocus = dayFocus.takeIf { focusesItsDayFirst }
    )
    val walk = rememberCalendarWalk(choosing, bounds, today)
    val month = bounds.clampMonth(walk.shown)
    // A day the caller chose that is not on show: the calendar turns to it.
    LaunchedEffect(choosing.days) {
        val days = choosing.days
        if (days.isNotEmpty() && days.none { monthOf(it) == walk.shown }) {
            walk.shown = bounds.clampMonth(monthOf(days[0]))
        }
    }
    val acts = rememberCalendarActs(choosing, walk, tag)
    val title = remember { FocusRequester() }
    val stop = if (enabled) stopIn(month, bounds, listOf(walk.focused, walk.first) + choosing.days + today) else null
    val toItsDay = Modifier.focusProperties {
        onEnter = { if (stop != null && !walk.years) dayFocus.requestFocus() }
    }.focusGroup()
    val entered = if (focusesItsDayFirst) toItsDay else Modifier
    val checked = modifier.pantrixTestTag(tag).checkContrast("DatePicker") { look.paint.readablePairs() }
    CalendarLayout(look.style, checked.then(entered).semantics { isTraversalGroup = true }) {
        Column(Modifier.padding(look.style.padding)) {
            CalendarTitle(look, walk, month, bounds, title, acts)
            Spacer(Modifier.height(look.style.gap))
            if (walk.years) {
                CalendarYears(look, walk, month, bounds, title)
            } else {
                Weekdays(look)
                CalendarDays(look, walk, month, bounds, choosing, stop, acts)
            }
        }
        // A new piece of news is a new node, said even where its words are the last one's. It is the calendar's own,
        // and takes no place in what the calendar stands in: a column spaced by a gap.
        walk.news?.let { key(it) { Said(it.words) } }
    }
}

/** What a calendar does when a day is pressed, and what it reports of it and of its years. */
internal class CalendarActs(
    val press: (PantrixDate) -> Unit,
    val openedYears: () -> Unit
)

/**
 * What a press on a day does: hands the day to the caller, or chooses a stretch's first or last day; and what is felt
 * and reported of it. No event carries a day.
 */
@Composable
private fun rememberCalendarActs(
    choosing: Choosing,
    walk: CalendarWalk,
    tag: String?
): CalendarActs {
    val analytics = PantrixTheme.analytics
    val haptics = PantrixTheme.haptics
    val screen = LocalTestScope.current
    val currentChoosing by rememberUpdatedState(choosing)
    return remember(walk, tag, analytics, haptics, screen) {
        fun track(
            action: String,
            part: String? = null
        ) = analytics.track(
            PantrixUiEvent(
                component = COMPONENT,
                action = action,
                testTag = tag,
                screen = screen,
                props = part?.let { mapOf(PART to it) } ?: emptyMap()
            )
        )
        CalendarActs(
            press = { day ->
                haptics.perform(HapticType.Selection)
                when (val now = currentChoosing) {
                    is Choosing.OneDay -> {
                        track(SELECT, DAY)
                        now.onSelect(day)
                    }

                    is Choosing.Stretch -> {
                        val press = pressedInStretch(walk.first, day)
                        walk.first = press.first
                        track(SELECT, if (press.chosen == null) START else END)
                        press.chosen?.let(now.onSelect)
                    }
                }
            },
            openedYears = { track(YEARS) }
        )
    }
}

/**
 * Lays the calendar out at its own width, seven days' rooms and the room around them, and narrower where it is given
 * less, its days' rooms narrower by the same share: everything in it is laid out by the width it is given. Where it is
 * asked to be wider, by a width its caller gives it, it is as wide, its columns growing to the style's widest and its
 * rows keeping their height; past that it stands in the middle of the width. It answers the questions of its size
 * itself, so that a dialog that asks how wide it would be is answered without asking the grid of years, which cannot
 * tell.
 */
@Composable
private fun CalendarLayout(
    style: DatePickerStyle,
    modifier: Modifier,
    content: @Composable () -> Unit
) {
    val policy = remember(style) { CalendarMeasure(style) }
    Layout(content = content, modifier = modifier, measurePolicy = policy)
}

/** [CalendarLayout]'s measuring, by [style]'s room for a day and the room around the month. */
private class CalendarMeasure(
    private val style: DatePickerStyle
) : MeasurePolicy {
    override fun MeasureScope.measure(
        measurables: List<Measurable>,
        constraints: Constraints
    ): MeasureResult {
        // A width the caller asks for, as fillMaxWidth asks, is filled as far as the widest columns go.
        val asked = constraints.minWidth.coerceIn(naturalWidth(), widestWidth())
        val width = if (constraints.hasBoundedWidth) asked.coerceAtMost(constraints.maxWidth) else asked
        // As tall as its weeks are: a day's room stays square where the height given is less, and the calendar runs
        // on past it rather than squeeze its rows.
        val inside = Constraints(minWidth = width, maxWidth = width)
        val placeables = measurables.map { it.measure(inside) }
        val height = placeables.maxOfOrNull { it.height } ?: 0
        val outerWidth = width.coerceAtLeast(constraints.minWidth)
        val outerHeight = height.coerceIn(constraints.minHeight, constraints.maxHeight)
        return layout(outerWidth, outerHeight) {
            placeables.forEach { it.place((outerWidth - width) / 2, 0) }
        }
    }

    override fun IntrinsicMeasureScope.minIntrinsicWidth(
        measurables: List<IntrinsicMeasurable>,
        height: Int
    ): Int = naturalWidth()

    override fun IntrinsicMeasureScope.maxIntrinsicWidth(
        measurables: List<IntrinsicMeasurable>,
        height: Int
    ): Int = naturalWidth()

    override fun IntrinsicMeasureScope.minIntrinsicHeight(
        measurables: List<IntrinsicMeasurable>,
        width: Int
    ): Int = heightFor(width)

    override fun IntrinsicMeasureScope.maxIntrinsicHeight(
        measurables: List<IntrinsicMeasurable>,
        width: Int
    ): Int = heightFor(width)

    /** Seven days' rooms and the room either side. */
    private fun IntrinsicMeasureScope.naturalWidth(): Int =
        style.cellSize.roundToPx() * DAYS_IN_A_WEEK + style.padding.roundToPx() * 2

    /** Seven of the widest columns and the room either side: as wide as the calendar grows. */
    private fun IntrinsicMeasureScope.widestWidth(): Int =
        maxOf(style.maxCellWidth, style.cellSize).roundToPx() * DAYS_IN_A_WEEK + style.padding.roundToPx() * 2

    /**
     * The height of a calendar [width] wide: the title, the gap, the days of the week and six weeks. A row is a day's
     * room tall, and shorter only where the calendar is narrower than seven of them; the title's never is.
     */
    private fun IntrinsicMeasureScope.heightFor(width: Int): Int {
        val padding = style.padding.roundToPx()
        val inside = (width.coerceAtMost(naturalWidth()) - padding * 2).coerceAtLeast(0)
        val weekdays = (inside * WEEKDAYS_SHARE / DAYS_IN_A_WEEK).roundToInt()
        // Seven columns share out the width, and where it does not divide by seven some are a pixel wider: a week is as
        // tall as those.
        val week = (inside + DAYS_IN_A_WEEK - 1) / DAYS_IN_A_WEEK
        return padding * 2 + style.cellSize.roundToPx() + style.gap.roundToPx() + weekdays + week * WEEKS
    }
}

/**
 * A row of the calendar across its width, [share] of a day's room tall: a day's room is a seventh of the width, and
 * no taller than [cellSize], so that a calendar wider than seven of them has wider columns and rows of the same height.
 */
internal fun Modifier.calendarRow(
    cellSize: Dp,
    share: Float = 1f
): Modifier = fillMaxWidth().layout { measurable, constraints ->
    val width = constraints.maxWidth
    val height = (minOf(width.toFloat() / DAYS_IN_A_WEEK, cellSize.toPx()) * share).roundToInt()
    val placeable = measurable.measure(Constraints.fixed(width, height))
    layout(width, height) { placeable.place(0, 0) }
}

/**
 * A room in a row of the calendar, [columns] of its columns wide: as tall as a column is wide, and no taller than
 * [cellSize]. A day's room is one column; a year's is seven thirds.
 */
internal fun Modifier.roomOf(
    cellSize: Dp,
    columns: Float = 1f
): Modifier = layout { measurable, constraints ->
    val width = constraints.maxWidth
    val height = minOf(width / columns, cellSize.toPx()).roundToInt()
    val placeable = measurable.measure(Constraints.fixed(width, height))
    layout(width, height) { placeable.place(0, 0) }
}

/** How tall the row of the days of the week is, as a share of a day's room. */
internal const val WEEKDAYS_SHARE = 0.75f

/** The weeks a month is laid out in. */
internal const val WEEKS = 6

private const val COMPONENT = "DatePicker"
private const val SELECT = "select"
private const val YEARS = "years"
private const val PART = "part"
private const val DAY = "day"
private const val START = "start"
private const val END = "end"

/** What a calendar in these colours is read by: its days and weekdays, the chosen day and range, and today's mark. */
private fun DatePickerPaint.readablePairs(): List<ContrastPair> {
    val ground = Color.Transparent
    return listOf(
        ContrastPair("content on its ground", content, ground, ContrastNeed.Text),
        ContrastPair("weekday on its ground", weekday, ground, ContrastNeed.Text),
        ContrastPair("selectedContent on selectedContainer", selectedContent, selectedContainer, ContrastNeed.Text),
        ContrastPair("rangeContent on rangeContainer", rangeContent, rangeContainer, ContrastNeed.Text),
        ContrastPair("today on its ground", today, ground, ContrastNeed.Mark)
    )
}
