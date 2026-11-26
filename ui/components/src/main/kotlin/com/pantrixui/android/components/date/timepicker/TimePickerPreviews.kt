package com.pantrixui.android.components.date.timepicker

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewFrame
import com.pantrixui.android.foundation.date.PantrixTime

@Preview
@Composable
private fun TimePickerPreview() {
    TimePickerSample(dark = false)
}

@Preview
@Composable
private fun TimePickerDarkPreview() {
    TimePickerSample(dark = true)
}

/**
 * A time picker by twenty-four hours, working hours from 09:10 on the quarter hour with 09:15 chosen: the hours before
 * nine and the minute nine has before ten past faint.
 */
@Composable
private fun TimePickerSample(dark: Boolean) {
    PreviewFrame(dark) {
        PantrixTimePicker(
            selected = PantrixTime(hour = 9, minute = 15),
            onSelect = {},
            minTime = PantrixTime(hour = 9, minute = 10),
            maxTime = PantrixTime(hour = 17, minute = 45),
            minuteStep = 15,
            is24Hour = true
        )
    }
}
