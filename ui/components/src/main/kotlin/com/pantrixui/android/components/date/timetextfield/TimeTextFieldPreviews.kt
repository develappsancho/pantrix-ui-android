package com.pantrixui.android.components.date.timetextfield

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewPage
import com.pantrixui.android.foundation.date.PantrixTime

@Preview
@Composable
private fun TimeTextFieldPreview() {
    TimeTextFieldSample(dark = false)
}

@Preview
@Composable
private fun TimeTextFieldDarkPreview() {
    TimeTextFieldSample(dark = true)
}

/**
 * Time fields: an empty one with its pattern, one with a time, help and its clear button, and one with a time after
 * its last and the error it writes itself.
 */
@Composable
private fun TimeTextFieldSample(dark: Boolean) {
    PreviewPage(dark) {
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
    }
}
