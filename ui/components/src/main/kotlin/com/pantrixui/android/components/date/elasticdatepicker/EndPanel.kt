package com.pantrixui.android.components.date.elasticdatepicker

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.tab.PantrixTabs
import com.pantrixui.android.components.container.tab.TabItem
import com.pantrixui.android.components.date.datepicker.DatePickerStyle
import com.pantrixui.android.components.date.datepicker.PantrixDatePicker
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.divider.PantrixDivider
import com.pantrixui.android.components.elements.selection.rememberPartTestTag
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.components.overlay.select.PantrixSelect
import com.pantrixui.android.components.overlay.select.SelectOption
import com.pantrixui.android.foundation.date.PantrixDate
import com.pantrixui.android.foundation.date.PantrixTime
import com.pantrixui.android.foundation.date.PantrixTimePoint
import com.pantrixui.android.foundation.date.PantrixTimePoint.Absolute
import com.pantrixui.android.foundation.date.PantrixTimePoint.Now
import com.pantrixui.android.foundation.date.PantrixTimePoint.Relative
import com.pantrixui.android.foundation.date.PantrixTimeUnit
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.l10n.PantrixStrings
import com.pantrixui.android.foundation.platform.numberKeyboardOptions
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlin.math.abs
import kotlin.math.sign
import kotlin.time.Duration
import kotlin.time.Instant

/** The tabs of an end: a moment on the calendar, an amount of time from now, and now. */
internal enum class EndTab { Absolute, Relative, Now }

/**
 * An end's panel: its three tabs, the one of the end's own kind open first, that tab's controls, and Apply at the end
 * of the moment's field on the calendar's and the relative tab. Moving to a tab makes the end what the tab shows, as
 * Elastic UI's does: the moment it falls on now for the calendar's tab, and that moment's distance from now, in the
 * unit that reads best, for the relative tab. An edit waits: see [ElasticActs.edit]. Apply takes it and closes the
 * panel in one press, which Elastic UI's panels have no button for: there a choice is followed by a press outside the
 * panel, and then by Update. Now's tab has a button of its own that does it all: it makes the end now, and takes it.
 */
@Composable
internal fun EndPanel(
    model: ElasticModel,
    acts: ElasticActs,
    part: ElasticEnd
) {
    val strings = PantrixTheme.strings
    val point = model.pointOf(part)
    var tab by remember(part) { mutableStateOf(tabOf(point)) }
    val takes = model.options.enabled && (!model.waits || model.valid)
    val key = model.derived("${part.key}_apply")
    val apply = Apply(panelButtonWidth(strings.apply)) { inWords ->
        if (inWords) {
            PanelButton(text = strings.apply, onClick = acts.take, enabled = takes, tagKey = key)
        } else {
            PanelIconButton(
                icon = PantrixIcons.Check,
                name = strings.apply,
                onClick = acts.take,
                enabled = takes,
                tagKey = key
            )
        }
    }
    PantrixTabs(
        tabs = listOf(
            TabItem(strings.absoluteTime, tagKey = "${part.key}_absolute"),
            TabItem(strings.relativeTime, tagKey = "${part.key}_relative"),
            TabItem(strings.nowTime, tagKey = "${part.key}_now")
        ),
        selectedIndex = tab.ordinal,
        onSelect = { index ->
            tab = EndTab.entries[index]
            converted(model, part, tab)?.let { acts.edit(part, it) }
        },
        modifier = Modifier,
        scrollable = false,
        style = null,
        colors = null,
        tagKey = model.derived("${part.key}_tab"),
        touchTarget = 0.dp
    )
    when (tab) {
        EndTab.Absolute -> AbsoluteTab(model, acts, part, apply)
        EndTab.Relative -> RelativeTab(model, acts, part, apply)
        EndTab.Now -> NowTab(model, acts, part)
    }
    model.options.timeZoneName?.let { name -> TimeZoneLine(model, part, name) }
}

/**
 * How wide an end's panel is in a popover: its calendar at the calendar's own width, seven days' rooms and the room
 * either side, and the times beside it, as Elastic UI sizes its panel by what it holds. A window narrower than that
 * makes the days narrower.
 */
@Composable
@ReadOnlyComposable
internal fun endPanelWidth(): Dp {
    val calendar = PantrixTheme.style(DatePickerStyle)
    return calendar.cellSize * DAYS_IN_A_WEEK + calendar.padding * 2 + PantrixTheme.spacing.sm + SLOT_WIDTH
}

/**
 * How tall an end's panel is on its tallest tab, the calendar's: the tabs, the title, the days' names and six weeks,
 * and the moment written under them. It says on which side of the field the panel has room, and need be no nearer than
 * that.
 */
@Composable
@ReadOnlyComposable
internal fun endPanelHeight(): Dp {
    val calendar = PantrixTheme.style(DatePickerStyle)
    return calendar.cellSize * ROWS_OF_THE_CALENDAR + calendar.padding * 2 + ROUND_THE_CALENDAR
}

/** The tab an end opens on: its own kind's. */
internal fun tabOf(point: PantrixTimePoint): EndTab = when (point) {
    is Absolute -> EndTab.Absolute
    is Relative -> EndTab.Relative
    Now -> EndTab.Now
}

/**
 * What the end [part] becomes on moving to [tab], or null where it stays as it is: the moment it falls on now, to the
 * second, for the calendar's tab; for the relative tab, a moment's distance from now in the unit that reads best,
 * where the moment is not now. Now's tab changes nothing until its button is pressed.
 */
internal fun converted(
    model: ElasticModel,
    part: ElasticEnd,
    tab: EndTab
): PantrixTimePoint? {
    val point = model.pointOf(part)
    val moment = point.resolve(model.now, part == ElasticEnd.End, model.firstDayOfWeek, model.offsetAt)
    return when {
        tab == EndTab.Absolute && point !is Absolute -> {
            Absolute(Instant.fromEpochSeconds(moment.epochSeconds))
        }

        tab == EndTab.Relative && point is Absolute -> {
            val seconds = (moment - model.now).inWholeSeconds
            val (count, unit) = humanized(abs(seconds))
            Relative(count * seconds.sign, unit).takeIf { count > 0 }
        }

        else -> {
            null
        }
    }
}

/**
 * The moment the end falls on now: a day on a calendar and a time of the day by the half hour beside it, and under them
 * the moment written out, which can be typed, with [apply] at its end. Choosing a day keeps the time, a time keeps the
 * day.
 */
@Composable
private fun AbsoluteTab(
    model: ElasticModel,
    acts: ElasticActs,
    part: ElasticEnd,
    apply: Apply
) {
    val moment = model.pointOf(part).resolve(model.now, part == ElasticEnd.End, model.firstDayOfWeek, model.offsetAt)
    val offset = model.offsetAt(moment)
    val day = PantrixDate.of(moment, offset)
    val time = PantrixTime.of(moment, offset)
    val calendar = @Composable { modifier: Modifier ->
        PantrixDatePicker(
            selected = day,
            onSelect = { acts.edit(part, Absolute(it.at(time, model.offsetAt))) },
            modifier = modifier,
            minDate = model.options.minDate,
            maxDate = model.options.maxDate,
            firstDayOfWeek = model.firstDayOfWeek,
            enabled = model.options.enabled,
            today = PantrixDate.of(model.now, model.offsetAt(model.now)),
            tagKey = model.derived("${part.key}_calendar")
        )
    }
    BesideTheCalendar(
        calendar = { calendar(Modifier.fillMaxWidth()) },
        times = { TimeSlots(model, part, time, onSelect = { acts.edit(part, Absolute(day.at(it, model.offsetAt))) }) }
    )
    FieldWithApply(field = { MomentField(model, acts, part, moment) }, apply = apply)
}

/**
 * The calendar and the times beside it, always, as Elastic UI has them: the times as wide as they are and as tall as
 * the calendar, the calendar the rest of the width. Where that is narrow, as a phone's panel is, the calendar makes its
 * days narrower to leave the times their room.
 */
@Composable
private fun BesideTheCalendar(
    calendar: @Composable () -> Unit,
    times: @Composable () -> Unit
) {
    val gap = PantrixTheme.spacing.sm
    Layout(contents = listOf(calendar, times)) { (month, day), constraints ->
        val space = gap.roundToPx()
        // A lazy list tells no width of its own before it is measured: the times' column is as wide as it is made.
        val list = SLOT_WIDTH.roundToPx()
        val shown = month.first().measure(
            constraints.copy(minWidth = 0, maxWidth = (constraints.maxWidth - list - space).coerceAtLeast(0))
        )
        val beside = day.first().measure(Constraints.fixed(list, shown.height))
        layout(shown.width + space + beside.width, shown.height) {
            shown.placeRelative(0, 0)
            beside.placeRelative(shown.width + space, 0)
        }
    }
}

/**
 * An end's Apply: [content] lays it out in its word where it is given true, and as its tick alone where it is given
 * false; [inWords] is how wide its word makes it, in pixels.
 */
@Immutable
internal class Apply(
    val inWords: Int,
    val content: @Composable (inWords: Boolean) -> Unit
)

/**
 * An end's moment field with [apply] at its end, always in one row: Apply in its word where the field has its own
 * width beside it, and its tick alone, as the quick select's, where it has not, the field having what Apply leaves. It
 * is the room that decides. Only the Apply that is shown is composed: a screen reader hears one. The row is a
 * `SubcomposeLayout`, which answers no questions of its intrinsic size.
 */
@Composable
private fun FieldWithApply(
    field: @Composable () -> Unit,
    apply: Apply
) {
    val gap = PantrixTheme.spacing.sm
    SubcomposeLayout(Modifier.fillMaxWidth()) { constraints ->
        val space = gap.roundToPx()
        val box = subcompose(EndRow.Field, field).first()
        val oneRow = box.maxIntrinsicWidth(Constraints.Infinity) + space + apply.inWords
        // Asked how wide it would be, the row is as wide as the field and Apply in its word want.
        val width = if (constraints.hasBoundedWidth) constraints.maxWidth else oneRow
        val inWords = oneRow <= width
        val applied = subcompose(if (inWords) EndRow.ApplyInWords else EndRow.ApplyTick) {
            apply.content(inWords)
        }.first().measure(Constraints())
        val shown = box.measure(Constraints.fixedWidth((width - space - applied.width).coerceAtLeast(0)))
        val line = maxOf(shown.height, applied.height)
        layout(width, line) {
            shown.placeRelative(0, (line - shown.height) / 2)
            applied.placeRelative(width - applied.width, (line - applied.height) / 2)
        }
    }
}

/** The parts of an end's row of its moment and Apply, as the row composes them. */
private enum class EndRow { Field, ApplyInWords, ApplyTick }

/**
 * The moment written out with the end's name before it: typing another moment, as it is written or as ISO 8601 writes
 * one, makes the end that moment. One that cannot be read draws the field as wrong and changes nothing.
 */
@Composable
private fun MomentField(
    model: ElasticModel,
    acts: ElasticActs,
    part: ElasticEnd,
    moment: Instant
) {
    val strings = PantrixTheme.strings
    val written = model.wording.moment(moment)
    var typed by remember(part, written) { mutableStateOf(written) }
    val name = if (part == ElasticEnd.Start) strings.startDate else strings.endDate
    PantrixTextField(
        value = typed,
        onValueChange = { text ->
            typed = text
            readMoment(text, strings, model.offsetAt)?.takeIf { it != moment }?.let { acts.edit(part, Absolute(it)) }
        },
        modifier = Modifier.fillMaxWidth(),
        enabled = model.options.enabled,
        error = readMoment(typed, strings, model.offsetAt) == null,
        leadingIcon = { EndName(name) },
        showCharacterCount = false,
        contentDescription = name,
        tagKey = model.derived("${part.key}_moment")
    )
}

/**
 * An amount and a unit before or after now; under them the moment the end falls on now, with [apply] at its end, and a
 * switch that rounds the end to its unit. An end of another kind starts at 15 minutes ago, and is not changed until one
 * of them is.
 */
@Composable
private fun RelativeTab(
    model: ElasticModel,
    acts: ElasticActs,
    part: ElasticEnd,
    apply: Apply
) {
    val strings = PantrixTheme.strings
    val words = strings.timeWords
    val point = model.pointOf(part)
    val name = if (part == ElasticEnd.Start) strings.startDate else strings.endDate
    val relative = point as? Relative ?: Relative(-DEFAULT_AMOUNT, PantrixTimeUnit.Minutes)
    var typed by remember(part, point, strings.digits) { mutableStateOf(strings.number(abs(relative.amount))) }
    val amount = typed.toIntOrNull()
    val ago = relative.amount <= 0
    val rounded = relative.roundTo != null

    fun edit(
        count: Int,
        unit: PantrixTimeUnit,
        before: Boolean,
        round: Boolean
    ) = acts.edit(part, Relative(if (before) -count else count, unit, unit.takeIf { round }))
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixTextField(
            value = typed,
            onValueChange = { text ->
                typed = strings.amountTyped(text)
                typed.toIntOrNull()?.let { edit(it, relative.unit, ago, rounded) }
            },
            modifier = Modifier.weight(1f),
            enabled = model.options.enabled,
            showCharacterCount = false,
            keyboardOptions = remember { numberKeyboardOptions(ImeAction.Done) },
            contentDescription = name + strings.listSeparator + strings.timeValue,
            tagKey = model.derived("${part.key}_amount")
        )
        PantrixSelect(
            options = PantrixTimeUnit.entries.flatMap { unit ->
                listOf(
                    SelectOption(unit to true, words.unitAgo(unit, amount ?: 0)),
                    SelectOption(unit to false, words.unitFromNow(unit, amount ?: 0))
                )
            },
            selected = relative.unit to ago,
            onSelect = { (unit, before) -> edit(amount ?: abs(relative.amount), unit, before, rounded) },
            modifier = Modifier.weight(UNIT_WEIGHT),
            enabled = model.options.enabled,
            contentDescription = name + strings.listSeparator + strings.timeUnit,
            tagKey = model.derived("${part.key}_unit")
        )
    }
    FieldWithApply(field = { FallsField(model, part, name, relative) }, apply = apply)
    PantrixDivider()
    PantrixSwitchButton(
        checked = rounded,
        onCheckedChange = { edit(amount ?: abs(relative.amount), relative.unit, ago, it) },
        enabled = model.options.enabled,
        label = words.roundTo(relative.unit),
        tagKey = model.derived("${part.key}_round")
    )
}

/** The moment [relative] falls on now, with the end's name before it: shown, not typed. */
@Composable
private fun FallsField(
    model: ElasticModel,
    part: ElasticEnd,
    name: String,
    relative: Relative
) {
    val falls = relative.resolve(model.now, part == ElasticEnd.End, model.firstDayOfWeek, model.offsetAt)
    PantrixTextField(
        value = model.wording.moment(falls),
        onValueChange = {},
        modifier = Modifier.fillMaxWidth(),
        enabled = model.options.enabled,
        readOnly = true,
        leadingIcon = { EndName(name) },
        showCharacterCount = false,
        contentDescription = name,
        tagKey = model.derived("${part.key}_falls")
    )
}

/**
 * What an end that is now is, and the button that makes the end now: it takes the edit and closes the panel as Apply
 * does in the other tabs. Where now is after the other end, the range cannot be taken: the panel stays, and the field
 * says so.
 */
@Composable
private fun NowTab(
    model: ElasticModel,
    acts: ElasticActs,
    part: ElasticEnd
) {
    val strings = PantrixTheme.strings
    PantrixText(text = strings.nowTimeExplained, style = PantrixTheme.typography.body)
    PanelButton(
        text = if (part == ElasticEnd.Start) strings.setStartToNow else strings.setEndToNow,
        onClick = { acts.setAndTake(part, Now) },
        enabled = model.options.enabled && model.pointOf(part) != Now,
        tagKey = model.derived("${part.key}_to_now"),
        variant = ButtonVariant.Solid,
        fullWidth = true
    )
}

/**
 * The time zone the moments are in, where the picker was given its [name], with its difference from UTC now: "Time
 * zone: Europe/Istanbul (UTC+03:00)". It names, and changes nothing.
 */
@Composable
private fun TimeZoneLine(
    model: ElasticModel,
    part: ElasticEnd,
    name: String
) {
    val strings = PantrixTheme.strings
    PantrixText(
        text = "${strings.timeZone}: $name (${strings.utcName(model.offsetAt(model.now))})",
        modifier = Modifier.pantrixTestTag(
            rememberPartTestTag(model.tag, model.tagKey, part = "Text", key = "${part.key}_time_zone")
        ),
        style = PantrixTheme.typography.footnote,
        color = PantrixTheme.colors.textSecondary
    )
}

/** A difference from UTC as it is written, in the language's digits: "UTC+03:00", "UTC-05:30", "UTC+00:00". */
internal fun PantrixStrings.utcName(offset: Duration): String {
    val minutes = offset.inWholeMinutes
    val sign = if (minutes < 0) "-" else "+"
    val whole = abs(minutes).toInt()
    return "UTC$sign${twoDigits(whole / MINUTES_AN_HOUR)}:${twoDigits(whole % MINUTES_AN_HOUR)}"
}

/** [value], under a hundred, in two of the language's digits. */
private fun PantrixStrings.twoDigits(value: Int): String = if (value < TEN) number(0) + number(value) else number(value)

/**
 * An end's name at the start of a field that shows or takes its moment. A field's slot centres an icon in a square of
 * its own, and words wider than that start at the field's edge: the name keeps the field's own room from it.
 */
@Composable
private fun EndName(name: String) {
    PantrixText(
        text = name,
        modifier = Modifier.padding(start = PantrixTheme.style(TextFieldStyle).horizontalPadding),
        style = PantrixTheme.typography.footnote,
        color = PantrixTheme.colors.textSecondary
    )
}

private const val UNIT_WEIGHT = 1.4f
private const val DAYS_IN_A_WEEK = 7
private const val MINUTES_AN_HOUR = 60
private const val TEN = 10
private const val DEFAULT_AMOUNT = 15

/** The calendar's title, its days' names and its six weeks, in rooms of a day. */
private const val ROWS_OF_THE_CALENDAR = 7.75f

/** What is over and under the calendar in an end's panel: its tabs, the moment's field and the room between them. */
private val ROUND_THE_CALENDAR = 104.dp
