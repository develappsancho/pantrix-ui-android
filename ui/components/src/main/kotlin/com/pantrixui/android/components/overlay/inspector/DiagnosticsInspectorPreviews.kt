package com.pantrixui.android.components.overlay.inspector

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.common.PreviewFrame
import com.pantrixui.android.components.container.card.CardVariant
import com.pantrixui.android.components.container.card.PantrixCard
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.diagnostics.PantrixCheck
import com.pantrixui.android.foundation.diagnostics.PantrixFinding
import com.pantrixui.android.foundation.diagnostics.PantrixFindings
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun DiagnosticsInspectorPreview() {
    DiagnosticsInspectorSample(dark = false)
}

@Preview
@Composable
private fun DiagnosticsInspectorDarkPreview() {
    DiagnosticsInspectorSample(dark = true)
}

/**
 * A diagnostics inspector over a screen with two findings: its button with their number, at the end of the screen's
 * bottom, where it is put unless told otherwise.
 */
@Composable
private fun DiagnosticsInspectorSample(dark: Boolean) {
    PreviewFrame(dark) {
        val findings = remember { PantrixFindings().apply { INSPECTOR_FINDINGS.forEach(::report) } }
        PantrixDiagnosticsInspector(findings, modifier = Modifier.fillMaxWidth().height(INSPECTOR_HEIGHT)) {
            PantrixCard(modifier = Modifier.fillMaxSize(), variant = CardVariant.Outlined) {
                PantrixText(text = "Orders", style = PantrixTheme.typography.headline)
                PantrixText(text = "Three orders wait to be sent.")
            }
        }
    }
}

/** How tall the screen the inspector stands over is. */
private val INSPECTOR_HEIGHT = 160.dp

/** The two findings the inspector shows: a contrast too low and a name left blank. */
private val INSPECTOR_FINDINGS = listOf(
    PantrixFinding(PantrixCheck.LowContrast, "Button", "Button_send", null, "The content of Button reads at 2.10:1."),
    PantrixFinding(PantrixCheck.MissingName, "IconButton", "IconButton_more", null, "IconButton has a blank name.")
)
