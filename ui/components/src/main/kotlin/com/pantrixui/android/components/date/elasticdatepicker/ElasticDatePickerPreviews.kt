package com.pantrixui.android.components.date.elasticdatepicker

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewFrame
import com.pantrixui.android.components.date.common.DatePickerPresentation
import com.pantrixui.android.foundation.date.PantrixTimePoint
import com.pantrixui.android.foundation.date.PantrixTimeRange
import com.pantrixui.android.foundation.date.PantrixTimeUnit
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

@Preview
@Composable
private fun ElasticDatePickerPreview() {
    ElasticDatePickerSample(dark = false)
}

@Preview
@Composable
private fun ElasticDatePickerDarkPreview() {
    ElasticDatePickerSample(dark = true)
}

/**
 * An elastic date picker set to the last 15 minutes, by its name, with Refresh in words, on a clock that stands at
 * 14:25 on the 17th of October 2026, three hours ahead of UTC. A picker opens its panels in windows of their own,
 * which a preview does not draw; the picker itself is called through what it is made of, so that it is given a clock.
 */
@Composable
private fun ElasticDatePickerSample(dark: Boolean) {
    PreviewFrame(dark) {
        ElasticDatePicker(
            range = PantrixTimeRange(
                PantrixTimePoint.Relative(amount = -15, unit = PantrixTimeUnit.Minutes),
                PantrixTimePoint.Now
            ),
            onRangeChange = {},
            modifier = Modifier,
            options = ElasticOptions(
                commonlyUsed = PantrixQuickRange.commonlyUsed(PantrixTheme.strings),
                recentlyUsed = null,
                updateButton = ElasticDatePickerUpdateButton.Text,
                presentation = DatePickerPresentation.Popover,
                loading = false,
                enabled = true,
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
            clock = CLOCK,
            offsetAt = { 3.hours }
        )
    }
}

private val CLOCK = object : Clock {
    override fun now(): Instant = Instant.parse("2026-10-17T11:25:30Z")
}
