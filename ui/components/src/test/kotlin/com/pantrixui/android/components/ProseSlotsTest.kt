package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pantrixui.android.components.container.card.PantrixCard
import com.pantrixui.android.components.data.codeblock.PantrixCodeBlock
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.overlay.common.OverlayPresentation
import com.pantrixui.android.components.overlay.dialog.PantrixDialog
import com.pantrixui.android.components.overlay.popover.PantrixPopover
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.testing.untilShown
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * What a card, a dialog and a popover hold is prose more often than not: a text put in them with no style is set in
 * the theme's `body` and not in its `label`, which is what it is set in on the page around them.
 */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class ProseSlotsTest {
    @Test
    fun a_text_with_no_style_is_set_in_the_body_in_a_card_and_in_the_label_beside_it() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixText("Beside")
                PantrixCard(header = { PantrixText("Header") }) {
                    PantrixText("Inside")
                    PantrixText("Styled", style = PantrixTheme.typography.caption)
                    // What the library writes keeps the type it has anywhere else.
                    PantrixCodeBlock(code = "val a = 1", title = "a.kt")
                }
            }
        }
        val sizes = listOf("Beside", "Header", "Inside", "Styled", "a.kt").associateWith { said ->
            onNodeWithText(said, useUnmergedTree = true).textLayout().layoutInput.style.fontSize
        }
        assertEquals(
            mapOf("Beside" to 14.sp, "Header" to 14.sp, "Inside" to 16.sp, "Styled" to 11.sp, "a.kt" to 14.sp),
            sizes
        )
    }

    @Test
    fun a_text_with_no_style_is_set_in_the_body_in_a_dialog() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixDialog(
                    visible = true,
                    onDismissRequest = {},
                    title = "Title",
                    actions = {},
                    content = { PantrixText("Inside") }
                )
            }
        }
        untilShown()
        assertEquals(16.sp, onNodeWithText("Inside").textLayout().layoutInput.style.fontSize)
    }

    /** A popover sets it so in both of the ways it is shown: beside its anchor, and as a sheet in a narrow window. */
    @Test
    fun a_text_with_no_style_is_set_in_the_body_in_a_popover_and_in_its_sheet() = runComposeUiTest {
        var shownAs by mutableStateOf(OverlayPresentation.Popover)
        setContent {
            TestTheme {
                PantrixPopover(
                    visible = true,
                    onDismissRequest = {},
                    presentation = shownAs,
                    anchor = { Box(Modifier.size(40.dp)) }
                ) {
                    PantrixText("Inside")
                }
            }
        }
        listOf(OverlayPresentation.Popover, OverlayPresentation.Sheet).forEach { next ->
            shownAs = next
            untilShown()
            assertEquals(16.sp, onNodeWithText("Inside").textLayout().layoutInput.style.fontSize, "shown as $next")
        }
    }
}
