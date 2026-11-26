package com.pantrixui.android.components.container.accordion

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewPage
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.icons.PantrixIcons

@Preview
@Composable
private fun AccordionPreview() {
    AccordionSample(dark = false)
}

@Preview
@Composable
private fun AccordionDarkPreview() {
    AccordionSample(dark = true)
}

/**
 * Sections told apart by lines: the first open under a header that holds all a header can, the last one that cannot
 * be pressed.
 */
@Composable
private fun AccordionSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixAccordion(sections = SECTIONS, expanded = setOf("delivery"), onExpandedChange = {})
    }
}

/** One section with all a header can hold, a plain one, and one that is not open yet. */
private val SECTIONS = listOf(
    AccordionSection(
        key = "delivery",
        title = "When will it arrive?",
        subtitle = "Two working days",
        icon = PantrixIcons.Calendar
    ) { PantrixText(text = "Within two working days.") },
    AccordionSection(key = "returns", title = "How do I return it?") {
        PantrixText(text = "Within thirty days, in its box.")
    },
    AccordionSection(key = "invoices", title = "Invoices", enabled = false) { PantrixText(text = "Not open yet.") }
)
