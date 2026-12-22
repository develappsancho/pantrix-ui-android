package com.pantrixui.android.components.inputs.textfield

import androidx.compose.ui.graphics.Color
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair

/**
 * What a field drawn as [PantrixTextField] is read by while it can be used: its text, its placeholder and its icons
 * on its fill, and its label, its supporting text and its error's message on what it stands on.
 */
internal fun outlinedFieldPairs(
    look: FieldLook,
    parts: FieldParts
): List<ContrastPair> {
    if (!look.enabled) return emptyList()
    val colors = look.colors
    val hasIcons = parts.leadingIcon != null || parts.trailingIcon != null || parts.showClearButton
    return listOfNotNull(
        ContrastPair("text on container", colors.text, colors.container, ContrastNeed.Text),
        ContrastPair("placeholder on container", colors.placeholder, colors.container, ContrastNeed.Text)
            .takeIf { parts.placeholder != null },
        ContrastPair("prefix and suffix on container", colors.placeholder, colors.container, ContrastNeed.Text)
            .takeIf { parts.prefix != null || parts.suffix != null },
        ContrastPair("icon on container", colors.icon, colors.container, ContrastNeed.Mark).takeIf { hasIcons },
        ContrastPair("label on its ground", colors.label, Color.Transparent, ContrastNeed.Text)
            .takeIf { parts.label != null },
        ContrastPair("supportingText on its ground", colors.supportingText, Color.Transparent, ContrastNeed.Text)
            .takeIf { parts.supportingText != null && !look.error },
        ContrastPair("error on its ground", colors.error, Color.Transparent, ContrastNeed.Text).takeIf { look.error }
    )
}
