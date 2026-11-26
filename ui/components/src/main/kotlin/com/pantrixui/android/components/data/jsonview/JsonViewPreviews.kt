package com.pantrixui.android.components.data.jsonview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewPage

@Preview
@Composable
private fun JsonViewPreview() {
    JsonViewSample(dark = false)
}

@Preview
@Composable
private fun JsonViewDarkPreview() {
    JsonViewSample(dark = true)
}

/**
 * A document open to its first level, with a value of every kind, and an array and an object folded behind how many
 * things they hold; a guide runs down from every open value, and the button that copies stands in the corner.
 */
@Composable
private fun JsonViewSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixJsonView(json = PERSON, expanded = setOf(""), onExpandedChange = {}, lineNumbers = true)
    }
}

/** A document with a value of every kind: a string, a number, a word that is no number, and what folds. */
private const val PERSON =
    """{"id":42,"name":"Ada Lovelace","active":true,"manager":null,""" +
        """"tags":["math","engine","notes"],"address":{"city":"London","zip":"W1"}}"""
