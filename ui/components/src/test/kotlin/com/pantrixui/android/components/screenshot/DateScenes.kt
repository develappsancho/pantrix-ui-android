package com.pantrixui.android.components.screenshot

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.date.common.DateFieldFormat
import com.pantrixui.android.components.date.common.DatePickerPresentation
import com.pantrixui.android.components.date.datefilledtextfield.PantrixDateFilledTextField
import com.pantrixui.android.components.date.datepicker.PantrixDatePicker
import com.pantrixui.android.components.date.datetextfield.PantrixDateTextField
import com.pantrixui.android.components.date.elasticdatepicker.ElasticDatePicker
import com.pantrixui.android.components.date.elasticdatepicker.ElasticDatePickerUpdateButton
import com.pantrixui.android.components.date.elasticdatepicker.ElasticOptions
import com.pantrixui.android.components.date.elasticdatepicker.PantrixQuickRange
import com.pantrixui.android.components.date.timefilledtextfield.PantrixTimeFilledTextField
import com.pantrixui.android.components.date.timepicker.PantrixTimePicker
import com.pantrixui.android.components.date.timetextfield.PantrixTimeTextField
import com.pantrixui.android.foundation.date.PantrixDate
import com.pantrixui.android.foundation.date.PantrixDateRange
import com.pantrixui.android.foundation.date.PantrixTime
import com.pantrixui.android.foundation.date.PantrixTimePoint
import com.pantrixui.android.foundation.date.PantrixTimeRange
import com.pantrixui.android.foundation.date.PantrixTimeUnit
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

/**
 * A calendar of October 2026 with a stretch chosen from the 12th to the 21st, over a weekend it does not take: the two
 * ends marked, the band under the days between, round where a row ends, the weekend's numbers faint on it, and today,
 * the 14th, written in the role's colour on the band.
 */
@Composable
internal fun DatePickerScene() {
    ScreenshotFrame {
        PantrixDatePicker(
            selectedRange = PantrixDateRange(
                start = PantrixDate(year = 2026, month = 10, day = 12),
                end = PantrixDate(year = 2026, month = 10, day = 21)
            ),
            onRangeSelect = {},
            isDateEnabled = { it.dayOfWeek <= 5 },
            firstDayOfWeek = 1,
            today = PantrixDate(year = 2026, month = 10, day = 14)
        )
    }
}

/**
 * Date fields, on the day the scene is drawn on: an empty one with its pattern, one with a day, help and its clear
 * button, one with a day after its last and the error it writes itself, a disabled one, a read-only one, and an
 * empty one in ISO 8601's order.
 */
@Composable
internal fun DateTextFieldScene() {
    PageFrame {
        PantrixDateTextField(
            value = null,
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            label = "Birthday",
            today = SCENE_TODAY,
            format = SCENE_FORMAT
        )
        PantrixDateTextField(
            value = PantrixDate(year = 2026, month = 10, day = 16),
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            label = "Delivery day",
            supportingText = "Delivered on weekdays only",
            showClearButton = true,
            today = SCENE_TODAY,
            format = SCENE_FORMAT
        )
        PantrixDateTextField(
            value = PantrixDate(year = 2026, month = 11, day = 2),
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            label = "Check-out",
            maxDate = PantrixDate(year = 2026, month = 10, day = 31),
            today = SCENE_TODAY,
            format = SCENE_FORMAT
        )
        PantrixDateTextField(
            value = PantrixDate(year = 2026, month = 10, day = 1),
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            enabled = false,
            label = "Contract start",
            today = SCENE_TODAY,
            format = SCENE_FORMAT
        )
        PantrixDateTextField(
            value = PantrixDate(year = 2026, month = 10, day = 20),
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            readOnly = true,
            label = "Check-in",
            today = SCENE_TODAY,
            format = SCENE_FORMAT
        )
        PantrixDateTextField(
            value = null,
            onValueChange = {},
            label = "Report day",
            today = SCENE_TODAY,
            format = DateFieldFormat.Iso
        )
    }
}

/**
 * Filled date fields: an empty one, its label resting in the text's place; one with a day; one with a day after its
 * last, in the error it writes itself; and a disabled one.
 */
@Composable
internal fun DateFilledTextFieldScene() {
    PageFrame {
        PantrixDateFilledTextField(
            value = null,
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            label = "Birthday",
            today = SCENE_TODAY,
            format = SCENE_FORMAT
        )
        PantrixDateFilledTextField(
            value = PantrixDate(year = 2026, month = 10, day = 16),
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            label = "Delivery day",
            supportingText = "Delivered on weekdays only",
            today = SCENE_TODAY,
            format = SCENE_FORMAT
        )
        PantrixDateFilledTextField(
            value = PantrixDate(year = 2026, month = 11, day = 2),
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            label = "Check-out",
            maxDate = PantrixDate(year = 2026, month = 10, day = 31),
            today = SCENE_TODAY,
            format = SCENE_FORMAT
        )
        PantrixDateFilledTextField(
            value = PantrixDate(year = 2026, month = 10, day = 1),
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            enabled = false,
            label = "Contract start",
            today = SCENE_TODAY,
            format = SCENE_FORMAT
        )
    }
}

/**
 * Time fields: an empty one with its pattern, one with a time, help and its clear button, one with a time after its
 * last and the error it writes itself, a disabled one, a read-only one, and one by a clock of twelve hours with its
 * half of the day in the box.
 */
@Composable
internal fun TimeTextFieldScene() {
    PageFrame {
        PantrixTimeTextField(
            value = null,
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            label = "Meeting start"
        )
        PantrixTimeTextField(
            value = PantrixTime(hour = 14, minute = 30),
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            label = "Pickup time",
            supportingText = "Picked up within the hour",
            showClearButton = true
        )
        PantrixTimeTextField(
            value = PantrixTime(hour = 19, minute = 0),
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            label = "Call time",
            minTime = PantrixTime(hour = 9, minute = 0),
            maxTime = PantrixTime(hour = 18, minute = 0)
        )
        PantrixTimeTextField(
            value = PantrixTime(hour = 9, minute = 0),
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            enabled = false,
            label = "Opening time"
        )
        PantrixTimeTextField(
            value = PantrixTime(hour = 7, minute = 45),
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            readOnly = true,
            label = "Departure"
        )
        PantrixTimeTextField(
            value = PantrixTime(hour = 19, minute = 30),
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            label = "Alarm",
            is24Hour = false
        )
    }
}

/**
 * Filled time fields: an empty one, its label resting in the text's place; one with a time; one with a time after
 * its last, in the error it writes itself; and one by a clock of twelve hours.
 */
@Composable
internal fun TimeFilledTextFieldScene() {
    PageFrame {
        PantrixTimeFilledTextField(
            value = null,
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            label = "Start"
        )
        PantrixTimeFilledTextField(
            value = PantrixTime(hour = 14, minute = 30),
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            label = "Pickup time",
            showClearButton = true
        )
        PantrixTimeFilledTextField(
            value = PantrixTime(hour = 19, minute = 0),
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            label = "Call time",
            maxTime = PantrixTime(hour = 18, minute = 0)
        )
        PantrixTimeFilledTextField(
            value = PantrixTime(hour = 7, minute = 30),
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            label = "Alarm",
            is24Hour = false
        )
    }
}

/** The day the date fields' scenes are drawn on, so that what a calendar marks as today never moves. */
private val SCENE_TODAY = PantrixDate(year = 2026, month = 10, day = 14)

/** The order the date fields' scenes are typed in, whatever the region of the machine that draws them. */
private val SCENE_FORMAT = DateFieldFormat.MonthDayYearSlashes

/**
 * Two time pickers. By twenty-four hours, working hours from 09:10 on the quarter hour with 09:15 chosen: the hours
 * before nine and the minute nine has before ten past faint. By twelve hours, 9:05 PM chosen: the hours from 12, and
 * the half of the day after noon.
 */
@Composable
internal fun TimePickerScene() {
    ScreenshotFrame {
        PantrixTimePicker(
            selected = PantrixTime(hour = 9, minute = 15),
            onSelect = {},
            minTime = PantrixTime(hour = 9, minute = 10),
            maxTime = PantrixTime(hour = 17, minute = 45),
            minuteStep = 15,
            is24Hour = true
        )
        PantrixTimePicker(
            selected = PantrixTime(hour = 21, minute = 5),
            onSelect = {},
            is24Hour = false
        )
    }
}

/**
 * Elastic date pickers on a clock that stands at 14:25 on the 17th of October 2026, three hours ahead of UTC: the last
 * 15 minutes by its name with Refresh in words; a moment to now by its two ends with the icon alone; today, a field
 * that takes no choice; and in a narrow place, Refresh as its icon.
 */
@Composable
internal fun ElasticDatePickerScene() {
    ScreenshotFrame {
        val lastQuarter = PantrixTimeRange(
            PantrixTimePoint.Relative(amount = -15, unit = PantrixTimeUnit.Minutes),
            PantrixTimePoint.Now
        )
        val sinceTheFifteenth = PantrixTimeRange(
            PantrixTimePoint.Absolute(Instant.parse("2026-10-15T06:30:00Z")),
            PantrixTimePoint.Now
        )
        SceneElasticDatePicker(lastQuarter)
        SceneElasticDatePicker(sinceTheFifteenth, button = ElasticDatePickerUpdateButton.Icon)
        SceneElasticDatePicker(PantrixQuickRange.commonlyUsed(PantrixTheme.strings).first().range, enabled = false)
        SceneElasticDatePicker(lastQuarter, modifier = Modifier.width(260.dp))
    }
}

/** An elastic date picker of the scene, on its clock. */
@Composable
@SuppressLint("ModifierParameter") // The helper's own modifier, given by name where a test needs it.
private fun SceneElasticDatePicker(
    range: PantrixTimeRange,
    button: ElasticDatePickerUpdateButton = ElasticDatePickerUpdateButton.Text,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    ElasticDatePicker(
        range = range,
        onRangeChange = {},
        modifier = modifier,
        options = ElasticOptions(
            commonlyUsed = PantrixQuickRange.commonlyUsed(PantrixTheme.strings),
            recentlyUsed = null,
            updateButton = button,
            presentation = DatePickerPresentation.Popover,
            loading = false,
            enabled = enabled,
            minDate = null,
            maxDate = null,
            roundRelativeUnits = true,
            firstDayOfWeek = null,
            is24Hour = true
        ),
        onRefresh = null,
        style = null,
        colors = null,
        tagKey = null,
        clock = SCENE_CLOCK,
        offsetAt = { 3.hours }
    )
}

private val SCENE_CLOCK = object : Clock {
    override fun now(): Instant = Instant.parse("2026-10-17T11:25:30Z")
}
