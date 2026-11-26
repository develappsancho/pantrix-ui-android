package com.pantrixui.android.components.date.datepicker

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewFrame
import com.pantrixui.android.foundation.date.PantrixDate
import com.pantrixui.android.foundation.date.PantrixDateRange

@Preview
@Composable
private fun DatePickerPreview() {
    DatePickerSample(dark = false)
}

@Preview
@Composable
private fun DatePickerDarkPreview() {
    DatePickerSample(dark = true)
}

/**
 * A calendar of October 2026 with a stretch chosen from the 12th to the 21st, over a weekend it does not take: the two
 * ends marked, the band under the days between, round where a row ends, the weekend's numbers faint on it, and today,
 * the 14th, written in the role's colour on the band.
 */
@Composable
private fun DatePickerSample(dark: Boolean) {
    PreviewFrame(dark) {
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
