package com.pantrixui.android.components

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.checkbox.CheckboxStyle
import com.pantrixui.android.components.elements.checkbox.PantrixCheckbox
import com.pantrixui.android.components.elements.radiobutton.PantrixRadioButton
import com.pantrixui.android.components.elements.radiobutton.RadioStyle
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.switchbutton.SwitchStyle
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * A checkbox, a radio button and a switch that are only read take no finger's room: a card that is the option holds its
 * ring where it puts it. One that is pressed keeps Android's touch target, and so does one that is disabled, which may
 * be pressed again.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ReadOnlyControlsTest {
    @Test
    fun a_control_that_is_only_read_reserves_no_touch_target() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixRadioButton(selected = true, onClick = null, contentDescription = "Pro", tagKey = "read")
                    PantrixCheckbox(checked = true, onCheckedChange = null, contentDescription = "Pro", tagKey = "read")
                    PantrixSwitchButton(true, onCheckedChange = null, contentDescription = "Pro", tagKey = "read")
                }
            }
        }
        // The control's own size, and four dp around it, where a focus ring would be drawn.
        val radio = RadioStyle.preset.size + 8.dp
        val checkbox = CheckboxStyle.preset.size + 8.dp
        val track = SwitchStyle.preset
        assertEquals(DpSize(radio, radio), sizeOf("RadioButton_read"))
        assertEquals(DpSize(checkbox, checkbox), sizeOf("Checkbox_read"))
        assertEquals(DpSize(track.trackWidth + 8.dp, track.trackHeight + 8.dp), sizeOf("SwitchButton_read"))
    }

    @Test
    fun a_control_that_is_pressed_keeps_the_touch_target_disabled_or_not() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    listOf(true, false).forEach { on ->
                        PantrixRadioButton(true, {}, enabled = on, contentDescription = "Pro", tagKey = "$on")
                        PantrixCheckbox(true, {}, enabled = on, contentDescription = "Pro", tagKey = "$on")
                        PantrixSwitchButton(true, {}, enabled = on, contentDescription = "Pro", tagKey = "$on")
                    }
                }
            }
        }
        listOf(true, false).forEach { on ->
            assertEquals(DpSize(48.dp, 48.dp), sizeOf("RadioButton_$on"), "enabled $on")
            assertEquals(DpSize(48.dp, 48.dp), sizeOf("Checkbox_$on"), "enabled $on")
            assertEquals(48.dp, sizeOf("SwitchButton_$on").height, "enabled $on")
        }
    }

    /** How large the control tagged [tag] is laid out, its touch target with it. */
    private fun ComposeUiTest.sizeOf(tag: String): DpSize {
        val laidOut = onNodeWithTag(tag).fetchSemanticsNode().layoutInfo
        return with(laidOut.density) { DpSize(laidOut.width.toDp(), laidOut.height.toDp()) }
    }
}
