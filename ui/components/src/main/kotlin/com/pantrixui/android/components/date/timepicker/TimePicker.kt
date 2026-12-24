package com.pantrixui.android.components.date.timepicker

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.common.Said
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.date.PantrixTime
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.platform.HapticType
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * A time of day to choose from columns: the hours, the minutes, and by a clock of twelve hours the half of the day,
 * each a column of five rows that scrolls through the rest, the chosen value filled in the middle of it.
 *
 * [is24Hour] gives it its shape: by twenty-four hours, two columns, the hours 00 to 23 and the minutes, that choose
 * `22:00`; by twelve, the hours 12 to 11, the minutes and a third column of the half of the day, that choose
 * `10:00 PM`. It is twenty-four hours in every language unless the call asks for twelve.
 *
 * The picker is the choice itself, and stands where it is put: in the page, or in a `PantrixPopover`, a
 * `PantrixDialog` or a `PantrixSheet` that a button or a field opens. It paints no ground of its own and holds nothing
 * of the choice: [selected] is the caller's, and a press on a value hands [onSelect] the whole time it makes, the other
 * columns kept as they are. With nothing chosen, an hour comes with its first minute, and a minute with the first hour
 * the picker takes. A time it shows that is to be taken only on a press of OK is the caller's draft.
 *
 * The values a picker cannot take are drawn faint and cannot be pressed: the minutes before [minTime] and after
 * [maxTime], and the hours none of whose minutes are between them. With nothing chosen, each column is shown from the
 * first value it takes. The minutes are [minuteStep] apart.
 *
 * Each column is one stop for Tab, on its chosen value, and its keys choose as they walk: the arrows the value below
 * and above, Home and End the first and the last, Page Down and Page Up six hours or fifteen minutes on, and typed
 * digits the value they write, `1` then `4` the fourteenth hour; the arrows across go to the column beside. A screen
 * reader hears each column by its name and each value as a button, and is told politely the time a press or a key
 * chose.
 *
 * Times are [PantrixTime]s, with no library of dates: docs/guide/date-time/DATE_TIME_GUIDE.md turns them into an app's
 * own, and a day and a time into a moment.
 *
 * ```
 * var at by remember { mutableStateOf<PantrixTime?>(null) }
 * PantrixTimePicker(
 *     selected = at,
 *     onSelect = { at = it },
 *     minuteStep = 15,
 *     tagKey = "at"
 * )
 * ```
 *
 * @param selected the chosen time, or null while none is. Its seconds are kept in every time a press makes of it.
 * @param onSelect handed the time a press or a key chose: one the picker takes.
 * @param modifier the picker's modifier. The picker is as wide as its columns; given more room, it stands in the middle
 *   of it.
 * @param minTime the first time that can be chosen, or null for none so early: its hour and minute.
 * @param maxTime the last time that can be chosen, or null for none so late. Where it comes before [minTime], the times
 *   that can be chosen run past midnight, from [minTime] to [maxTime] of the next day: a night's. By a clock of 24
 *   hours the column of the hours then starts at [minTime]'s, so that the night's hours stand together: 22, 23, 00.
 * @param minuteStep how far apart the minutes in their column are, 1 to 60: 15 offers the hour's first, a quarter past,
 *   half past and a quarter to. A chosen minute between them is shown all the same.
 * @param is24Hour whether the hours are counted by twenty-four, and so the picker's shape: two columns that choose
 *   `22:00`; or by twelve, with a third column of the half of the day, `10:00 PM`. Twenty-four by default, in every
 *   language. Either way the time chosen is a [PantrixTime] of twenty-four hours; a screen writes it by the same clock
 *   with `PantrixStrings.time(hour, minute, is24Hour = …)`.
 * @param enabled whether a time can be chosen at all. A picker that takes no choice is drawn faint.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets change.
 * @param colors this picker's own colours: the ones it sets, with the theme's for the rest.
 * @param tagKey the picker's automation key: it is `TimePicker_<tagKey>`, and its values are
 *   `TimePicker_<tagKey>.Hour_14`, `.Minute_30` and `.Period_pm`.
 * @throws IllegalArgumentException where [minuteStep] is not one of 1 to 60.
 */
@PantrixComponent(
    name = "TimePicker",
    category = "date",
    description = "A time of day to choose from scrolling columns of hours and minutes, and of the half of the day " +
        "by a clock of twelve hours, with the times that cannot be chosen drawn faint.",
    keywords = ["clock", "time selector", "hour minute", "time wheel", "am pm"]
)
@PantrixExample(
    title = "An appointment on the quarter hour, in working hours",
    code = """
var at by remember { mutableStateOf<PantrixTime?>(null) }
PantrixTimePicker(
    selected = at,
    onSelect = { at = it },
    minTime = PantrixTime(9, 0),
    maxTime = PantrixTime(17, 45),
    minuteStep = 15,
    tagKey = "at"
)
"""
)
@PantrixExample(
    title = "A reminder by a clock of twelve hours",
    code = """
var reminder by remember { mutableStateOf<PantrixTime?>(PantrixTime(8, 30)) }
PantrixTimePicker(
    selected = reminder,
    onSelect = { reminder = it },
    is24Hour = false,
    tagKey = "reminder"
)
"""
)
@Composable
public fun PantrixTimePicker(
    selected: PantrixTime?,
    onSelect: (PantrixTime) -> Unit,
    modifier: Modifier = Modifier,
    minTime: PantrixTime? = null,
    maxTime: PantrixTime? = null,
    minuteStep: Int = 1,
    is24Hour: Boolean = true,
    enabled: Boolean = true,
    style: TimePickerStyle? = null,
    colors: TimePickerColors? = null,
    tagKey: String? = null
) {
    TimePickerAround(
        selected = selected,
        onSelect = onSelect,
        modifier = modifier,
        minTime = minTime,
        maxTime = maxTime,
        minuteStep = minuteStep,
        is24Hour = is24Hour,
        enabled = enabled,
        style = style,
        colors = colors,
        tagKey = tagKey
    )
}

/**
 * [PantrixTimePicker], whose columns stand at [around] while nothing is chosen, and whose focus comes in on it: the
 * time a time field's picker opens at, its now. In an hour the picker does not take, it opens at its first times.
 */
@Composable
@Suppress("LongParameterList") // The picker's parameters, and the time it stands at.
internal fun TimePickerAround(
    selected: PantrixTime?,
    onSelect: (PantrixTime) -> Unit,
    modifier: Modifier,
    minTime: PantrixTime?,
    maxTime: PantrixTime?,
    minuteStep: Int,
    is24Hour: Boolean,
    enabled: Boolean,
    style: TimePickerStyle?,
    colors: TimePickerColors?,
    tagKey: String?,
    around: PantrixTime? = null
) {
    require(minuteStep in 1..MINUTES_IN_AN_HOUR) { "Minutes are 1 to 60 apart: $minuteStep" }
    val tag = rememberPantrixTestTag(component = COMPONENT, tagKey = tagKey)
    val look = ClockLook(
        style = PantrixTheme.style(TimePickerStyle, style),
        paint = colors.orTheme(),
        tag = tag,
        tagKey = tagKey,
        enabled = enabled,
        is24Hour = is24Hour
    )
    val columns = remember(selected, is24Hour, minuteStep, minTime, maxTime, around) {
        TimeColumns(selected, is24Hour, minuteStep, TimeBounds(minTime, maxTime), around)
    }
    val walk = remember { TimeWalk() }
    val acts = rememberTimeActs(onSelect, walk, tag, is24Hour)
    val checked = modifier.pantrixTestTag(tag).checkContrast("TimePicker") {
        val paint = look.paint
        listOf(
            ContrastPair("content on its ground", paint.content, Color.Transparent, ContrastNeed.Text),
            ContrastPair("heading on its ground", paint.heading, Color.Transparent, ContrastNeed.Text),
            ContrastPair(
                "selectedContent on selectedContainer",
                paint.selectedContent,
                paint.selectedContainer,
                ContrastNeed.Text
            )
        )
    }
    Box(checked.semantics { isTraversalGroup = true }, contentAlignment = Alignment.Center) {
        Row(Modifier.padding(look.style.padding)) {
            // The hours stand before the minutes as a time is written, left to right in every language; the half of
            // the day comes after them in the language's own direction, as it is written after the time.
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row {
                    TimeColumn(TimePart.Hour, columns, look, walk, acts)
                    HourMark(look)
                    TimeColumn(TimePart.Minute, columns, look, walk, acts)
                }
            }
            if (!is24Hour) {
                Spacer(Modifier.width(PantrixTheme.spacing.sm))
                TimeColumn(TimePart.Period, columns, look, walk, acts)
            }
        }
        // A new piece of news is a new node, said even where its words are the last one's. It is the picker's own,
        // and takes no place in what the picker stands in: a column spaced by a gap.
        walk.news?.let { key(it) { Said(it.words) } }
    }
}

/** What a picker's parts are drawn with: its geometry and its colours, its tag and key, and how it counts its hours. */
@Immutable
internal class ClockLook(
    val style: TimePickerStyle,
    val paint: TimePickerPaint,
    val tag: String?,
    val tagKey: String?,
    val enabled: Boolean,
    val is24Hour: Boolean
)

/**
 * What a picker keeps of its own, all of the moment: the value of each column the focus was last on and the one a key
 * sent it to, the digits typed into each, and what a screen reader is to be told.
 */
@Stable
internal class TimeWalk {
    /** The value of each column the focus was last on: Tab comes back to it where nothing is chosen. */
    val focused = mutableStateMapOf<TimePart, Int>()

    /** The value of each column a key sent the focus to: it takes the focus as soon as it can. */
    val wanted = mutableStateMapOf<TimePart, Int>()

    /** The digits typed into each column lately, which the next one is read after. */
    val typed = mutableStateMapOf<TimePart, String>()

    /** What a screen reader was last told: a new one each time, though its words be the last one's. */
    var news by mutableStateOf<TimeNews?>(null)
}

/** Something to tell a screen reader. */
internal class TimeNews(
    val words: String
)

/** What a picker does when a value is chosen by a press or a key, and what is felt and reported of it. */
internal class TimeActs(
    val choose: (TimePart, PantrixTime) -> Unit
)

/**
 * Hands [onSelect] the time chosen, tells a screen reader of it and reports which column chose it. No event carries
 * the time.
 */
@Composable
private fun rememberTimeActs(
    onSelect: (PantrixTime) -> Unit,
    walk: TimeWalk,
    tag: String?,
    is24Hour: Boolean
): TimeActs {
    val analytics = PantrixTheme.analytics
    val haptics = PantrixTheme.haptics
    val strings = PantrixTheme.strings
    val screen = LocalTestScope.current
    val current by rememberUpdatedState(onSelect)
    return remember(walk, tag, analytics, haptics, screen, strings, is24Hour) {
        TimeActs { part, time ->
            haptics.perform(HapticType.Selection)
            analytics.track(
                PantrixUiEvent(
                    component = COMPONENT,
                    action = SELECT,
                    testTag = tag,
                    screen = screen,
                    props = mapOf(PART to part.key)
                )
            )
            current(time)
            walk.news = TimeNews(strings.time(time.hour, time.minute, is24Hour = is24Hour))
        }
    }
}

private const val COMPONENT = "TimePicker"
private const val SELECT = "select"
private const val PART = "part"
private const val MINUTES_IN_AN_HOUR = 60
