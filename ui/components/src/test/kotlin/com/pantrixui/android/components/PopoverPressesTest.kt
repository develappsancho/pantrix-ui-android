package com.pantrixui.android.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.overlay.popover.PantrixPopover
import com.pantrixui.android.testing.pressBesideThePopup
import com.pantrixui.android.testing.pressOutsideThePopup
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * What a press outside a popover does: it asks the popover to close, and goes on to what it lands on only where the
 * popover says so. The two popovers here stand side by side, as a filter bar's do.
 */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class PopoverPressesTest {
    @Test
    fun one_press_goes_from_one_popover_to_the_next_where_presses_pass() = runComposeUiTest {
        setContent { TestTheme { Filters(passesPresses = true) } }
        onNodeWithTag("Button_date").performClick()
        assertEquals(listOf(true, false), shown())
        pressBesideThePopup("Button_status")
        assertEquals(listOf(false, true), shown())
    }

    @Test
    fun the_first_press_outside_only_closes_unless_told_otherwise() = runComposeUiTest {
        setContent { TestTheme { Filters(passesPresses = false) } }
        onNodeWithTag("Button_date").performClick()
        // The popover's window takes every press beside it: the button under it hears of none.
        pressOutsideThePopup()
        assertEquals(listOf(false, false), shown())
        onNodeWithTag("Button_status").performClick()
        assertEquals(listOf(false, true), shown())
    }

    private fun ComposeUiTest.shown(): List<Boolean> {
        waitForIdle()
        return KEYS.map { key ->
            onNodeWithTag("Popover_$key").runCatching { fetchSemanticsNode() }.isSuccess
        }
    }
}

@Composable
private fun Filters(passesPresses: Boolean) {
    Row(horizontalArrangement = Arrangement.spacedBy(160.dp)) {
        KEYS.forEach { key ->
            var open by remember { mutableStateOf(false) }
            PantrixPopover(
                visible = open,
                onDismissRequest = { open = false },
                anchor = { PantrixButton(text = key, onClick = { open = true }, tagKey = key) },
                passesPresses = passesPresses,
                tagKey = key
            ) {
                PantrixText(text = "What $key to show")
            }
        }
    }
}

private val KEYS = listOf("date", "status")
