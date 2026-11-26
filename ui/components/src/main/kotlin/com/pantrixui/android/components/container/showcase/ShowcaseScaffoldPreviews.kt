package com.pantrixui.android.components.container.showcase

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.common.PREVIEW_WIDTH
import com.pantrixui.android.components.common.PreviewColumn
import com.pantrixui.android.components.common.PreviewTheme
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.foundation.adaptive.PantrixBreakpoints
import com.pantrixui.android.foundation.adaptive.PantrixWindow
import com.pantrixui.android.foundation.adaptive.PantrixWindowFrame
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun ShowcaseScaffoldPreview() {
    ShowcaseScaffoldSample(dark = false)
}

@Preview
@Composable
private fun ShowcaseScaffoldDarkPreview() {
    ShowcaseScaffoldSample(dark = true)
}

/** A sign-in screen in a room its own bounds class as Expanded: the showcase on the brand's fill beside the form. */
@Composable
private fun ShowcaseScaffoldSample(dark: Boolean) {
    PreviewTheme(dark) {
        PantrixWindowFrame(WIDE_ROOM, Modifier.size(PREVIEW_WIDTH, ROOM_HEIGHT)) {
            PantrixShowcaseScaffold(
                showcase = {
                    PreviewColumn {
                        PantrixText("Pantrix", style = PantrixTheme.typography.title)
                        PantrixText("10M+ events tracked", style = PantrixTheme.typography.callout)
                    }
                },
                windowInsets = WindowInsets(0),
                style = ShowcaseScaffoldStyle(formPadding = 12.dp, showcasePadding = 16.dp, sectionGap = 12.dp)
            ) {
                PantrixText(text = "Welcome back", style = PantrixTheme.typography.title)
                PantrixTextField(state = rememberTextFieldState("ada@example.com"), label = "Email")
                PantrixButton(text = "Sign in", onClick = {}, fullWidth = true)
            }
        }
    }
}

/** How tall the room is: enough for the form. */
private val ROOM_HEIGHT = 280.dp

/** A room as wide as a preview that its own bounds class as Expanded, and not yet as Large. */
private val WIDE_ROOM = PantrixWindow(
    size = DpSize(PREVIEW_WIDTH, ROOM_HEIGHT),
    breakpoints = PantrixBreakpoints(medium = 160.dp, expanded = 240.dp, large = 900.dp, extraLarge = 1200.dp)
)
