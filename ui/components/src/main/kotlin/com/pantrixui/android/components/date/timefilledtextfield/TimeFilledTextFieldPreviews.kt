package com.pantrixui.android.components.date.timefilledtextfield

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewPage
import com.pantrixui.android.foundation.date.PantrixTime

@Preview
@Composable
private fun TimeFilledTextFieldPreview() {
    TimeFilledTextFieldSample(dark = false)
}

@Preview
@Composable
private fun TimeFilledTextFieldDarkPreview() {
    TimeFilledTextFieldSample(dark = true)
}

/**
 * Filled time fields: an empty one, its label resting in the text's place; one with a time; and one with a time after
 * its last, in the error it writes itself.
 */
@Composable
private fun TimeFilledTextFieldSample(dark: Boolean) {
    PreviewPage(dark) {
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
    }
}
