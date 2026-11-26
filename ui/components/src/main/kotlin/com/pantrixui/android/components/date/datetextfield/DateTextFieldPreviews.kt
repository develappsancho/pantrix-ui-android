package com.pantrixui.android.components.date.datetextfield

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewPage
import com.pantrixui.android.components.date.common.DateFieldFormat
import com.pantrixui.android.foundation.date.PantrixDate

@Preview
@Composable
private fun DateTextFieldPreview() {
    DateTextFieldSample(dark = false)
}

@Preview
@Composable
private fun DateTextFieldDarkPreview() {
    DateTextFieldSample(dark = true)
}

/**
 * Date fields: an empty one with its pattern, one with a day, help and its clear button, and one with a day after its
 * last and the error it writes itself. Each is told its today and its order, so that the preview does not move with
 * the day or the region it is drawn in.
 */
@Composable
private fun DateTextFieldSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixDateTextField(
            value = null,
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            label = "Birthday",
            today = TODAY,
            format = DateFieldFormat.MonthDayYearSlashes
        )
        PantrixDateTextField(
            value = PantrixDate(year = 2026, month = 10, day = 16),
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            label = "Delivery day",
            supportingText = "Delivered on weekdays only",
            showClearButton = true,
            today = TODAY,
            format = DateFieldFormat.MonthDayYearSlashes
        )
        PantrixDateTextField(
            value = PantrixDate(year = 2026, month = 11, day = 2),
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            label = "Check-out",
            maxDate = PantrixDate(year = 2026, month = 10, day = 31),
            today = TODAY,
            format = DateFieldFormat.MonthDayYearSlashes
        )
    }
}

private val TODAY = PantrixDate(year = 2026, month = 10, day = 14)
