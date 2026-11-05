package com.pantrixui.android.components.elements.buttongroup

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewFrame
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.foundation.icons.PantrixIcons

@Preview
@Composable
private fun ButtonGroupPreview() {
    ButtonGroupSample(dark = false)
}

@Preview
@Composable
private fun ButtonGroupDarkPreview() {
    ButtonGroupSample(dark = true)
}

/**
 * Attached groups in the outline and solid variants, with an icon before a label and a button that is an icon alone;
 * a row of text buttons of which one cannot be pressed and one deletes; and a disabled group.
 */
@Composable
private fun ButtonGroupSample(dark: Boolean) {
    PreviewFrame(dark) {
        PantrixButtonGroup(buttons = CLIPBOARD)
        PantrixButtonGroup(buttons = CLIPBOARD, variant = ButtonVariant.Solid)
        PantrixButtonGroup(
            buttons = listOf(
                GroupButton(text = "Rename", onClick = {}),
                GroupButton(text = "Archive", onClick = {}, enabled = false),
                GroupButton(text = "Delete", onClick = {}, variant = ButtonVariant.Destructive)
            ),
            variant = ButtonVariant.Text
        )
        PantrixButtonGroup(buttons = CLIPBOARD, enabled = false)
    }
}

/** Two labels, the first with an icon before it, and an icon alone. */
private val CLIPBOARD = listOf(
    GroupButton(text = "Copy", onClick = {}, icon = PantrixIcons.Folder),
    GroupButton(text = "Paste", onClick = {}),
    GroupButton(icon = PantrixIcons.MoreHorizontal, contentDescription = "More", onClick = {})
)
