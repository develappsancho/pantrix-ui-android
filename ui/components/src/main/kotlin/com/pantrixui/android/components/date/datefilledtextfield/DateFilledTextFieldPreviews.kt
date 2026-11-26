package com.pantrixui.android.components.date.datefilledtextfield

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewPage
import com.pantrixui.android.components.date.common.DateFieldFormat
import com.pantrixui.android.foundation.date.PantrixDate

@Preview
@Composable
private fun DateFilledTextFieldPreview() {
    DateFilledTextFieldSample(dark = false)
}

@Preview
@Composable
private fun DateFilledTextFieldDarkPreview() {
    DateFilledTextFieldSample(dark = true)
}

/**
 * Filled date fields: an empty one, its label resting in the text's place; one with a day; and one with a day after
 * its last, in the error it writes itself. Each is told its today and its order, so that the preview does not move
 * with the day or the region it is drawn in.
 */
@Composable
private fun DateFilledTextFieldSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixDateFilledTextField(
            value = null,
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            label = "Birthday",
            today = TODAY,
            format = DateFieldFormat.MonthDayYearSlashes
        )
        PantrixDateFilledTextField(
            value = PantrixDate(year = 2026, month = 10, day = 16),
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            label = "Delivery day",
            supportingText = "Delivered on weekdays only",
            today = TODAY,
            format = DateFieldFormat.MonthDayYearSlashes
        )
        PantrixDateFilledTextField(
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
