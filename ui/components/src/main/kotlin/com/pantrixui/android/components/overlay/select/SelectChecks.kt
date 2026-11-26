package com.pantrixui.android.components.overlay.select

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.diagnostics.checkName

/**
 * Tells the theme's diagnostics what an option of a select is called and read by: its [label], and while it can be
 * chosen, its [ink] on the list, or on the chosen option's fill where it is [filled].
 */
internal fun Modifier.checkedAsAnOption(
    label: String,
    enabled: Boolean,
    ink: Color,
    paint: SelectPaint,
    filled: Boolean
): Modifier = checkName("SelectOption", label).checkContrast("Select") {
    when {
        !enabled -> emptyList()

        filled -> listOf(
            ContrastPair("selectedContent on selectedContainer", ink, paint.selectedContainer, ContrastNeed.Text)
        )

        else -> listOf(ContrastPair("content on container", ink, paint.container, ContrastNeed.Text))
    }
}
