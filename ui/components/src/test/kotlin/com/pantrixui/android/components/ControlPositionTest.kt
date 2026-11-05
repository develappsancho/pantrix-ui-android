package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.checkbox.PantrixCheckbox
import com.pantrixui.android.components.elements.checkbox.PantrixTriStateCheckbox
import com.pantrixui.android.components.elements.form.field
import com.pantrixui.android.components.elements.form.rememberFormState
import com.pantrixui.android.components.elements.radiobutton.PantrixRadioButton
import com.pantrixui.android.components.elements.radiobutton.PantrixRadioGroup
import com.pantrixui.android.components.elements.radiobutton.RadioOption
import com.pantrixui.android.components.elements.selection.ControlPosition
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.foundation.theme.PantrixTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * A checkbox, a radio button and a switch put their control after the label when asked: at the end of the width the
 * row is given, right after the label where it is given none, at the left where the layout is read from the right.
 * The label wraps in what the control leaves, and a group of options one under another lines its rings up.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ControlPositionTest {
    @Test
    fun at_the_end_of_a_row_given_a_width_the_control_ends_it_and_the_label_starts_it() = runComposeUiTest {
        setContent {
            OnASurface {
                val form = rememberFormState()
                val wide = Modifier.fillMaxWidth()
                PantrixSwitchButton(true, {}, wide, label = "Switch", tagKey = "switch", controlPosition = END)
                PantrixSwitchButton(form.field("bound", initial = true), wide, label = "Bound", controlPosition = END)
                PantrixCheckbox(form.field("box", initial = true), wide, label = "Box", controlPosition = END)
                PantrixTriStateCheckbox(
                    ToggleableState.Indeterminate,
                    {},
                    wide,
                    label = "Some",
                    tagKey = "some",
                    controlPosition = END
                )
                PantrixRadioButton(true, {}, wide, label = "Radio", tagKey = "radio", controlPosition = END)
            }
        }
        listOf(
            "SwitchButton_switch" to "Switch",
            "SwitchButton_bound" to "Bound",
            "Checkbox_box" to "Box",
            "Checkbox_some" to "Some",
            "RadioButton_radio" to "Radio"
        ).forEach { (tag, label) ->
            val row = bounds(tag)
            val text = textBounds(label)
            assertEquals(row.left + dp(EDGE), text.left, HALF_A_PIXEL, "the label at the start of $tag")
            val control = controlAfter(tag, text)
            assertEquals(row.width - dp(EDGE), control.right.toFloat(), ONE_PIXEL, "the control at the end of $tag")
        }
    }

    @Test
    fun without_a_width_the_control_follows_its_label() = runComposeUiTest {
        setContent {
            OnASurface {
                PantrixSwitchButton(true, {}, label = "Switch", tagKey = "switch", controlPosition = END)
                PantrixCheckbox(true, {}, label = "Box", tagKey = "box", controlPosition = END)
            }
        }
        listOf("SwitchButton_switch" to "Switch", "Checkbox_box" to "Box").forEach { (tag, label) ->
            val text = textBounds(label)
            val control = controlAfter(tag, text)
            val after = control.left - (text.right - bounds(tag).left)
            assertEquals(dp(GAP), after, ONE_PIXEL, "between the label and the control of $tag")
        }
    }

    @Test
    fun right_to_left_the_control_at_the_end_stands_at_the_left() = runComposeUiTest {
        setContent {
            OnASurface(direction = LayoutDirection.Rtl) {
                PantrixSwitchButton(
                    true,
                    {},
                    Modifier.fillMaxWidth(),
                    label = "Switch",
                    tagKey = "switch",
                    controlPosition = END
                )
            }
        }
        val row = bounds("SwitchButton_switch")
        val text = textBounds("Switch")
        assertEquals(row.right - dp(EDGE), text.right, HALF_A_PIXEL, "the label at the right")
        val pixels = onNodeWithTag("SwitchButton_switch").captureToImage().toPixelMap()
        val before = IntRect(0, 0, (text.left - row.left).toInt(), pixels.height)
        val control = assertNotNull(pixels.boundsOfAnythingBut(surface, within = before), "no control at the left")
        assertEquals(dp(EDGE), control.left.toFloat(), ONE_PIXEL, "the control at the left edge")
    }

    @Test
    fun a_long_label_wraps_in_what_the_control_leaves_and_never_pushes_it_on() = runComposeUiTest {
        setContent {
            OnASurface(width = NARROW) {
                PantrixSwitchButton(
                    true,
                    {},
                    Modifier.fillMaxWidth(),
                    label = LONG,
                    tagKey = "long",
                    controlPosition = END
                )
            }
        }
        assertTrue(onNodeWithText(LONG, useUnmergedTree = true).textLayout().lineCount > 1, "the label wraps")
        val row = bounds("SwitchButton_long")
        val control = controlAfter("SwitchButton_long", textBounds(LONG))
        assertEquals(row.width - dp(EDGE), control.right.toFloat(), ONE_PIXEL, "the control inside the row")
    }

    @Test
    fun one_under_another_a_group_s_rings_at_the_end_line_up_at_its_end() = runComposeUiTest {
        setContent {
            OnASurface {
                PantrixRadioGroup(
                    options = listOf(
                        RadioOption("s", "S", tagKey = "s"),
                        RadioOption("m", "Medium size", tagKey = "m")
                    ),
                    selected = "s",
                    onSelect = {},
                    tagKey = "size",
                    controlPosition = END
                )
                val form = rememberFormState()
                PantrixRadioGroup(
                    field = form.field<String?>("bound", initial = null),
                    options = listOf(RadioOption("a", "A", tagKey = "a")),
                    controlPosition = END
                )
            }
        }
        val group = bounds("RadioGroup_size")
        listOf("s" to "S", "m" to "Medium size").forEach { (key, label) ->
            val tag = "RadioGroup_size.RadioButton_$key"
            assertEquals(group.width, bounds(tag).width, HALF_A_PIXEL, "option $key spans the group")
            val ring = controlAfter(tag, textBounds(label))
            assertEquals(group.width - dp(EDGE), ring.right.toFloat(), ONE_PIXEL, "the ring of $key")
        }
        assertEquals(group.width, bounds("RadioGroup_bound.RadioButton_a").width, HALF_A_PIXEL, "a form's group")
    }

    /** Where the control of the row tagged [tag] is drawn, after its label [text]: in the row's own pixels. */
    private fun ComposeUiTest.controlAfter(
        tag: String,
        text: Rect
    ): IntRect {
        val row = bounds(tag)
        val pixels = onNodeWithTag(tag).captureToImage().toPixelMap()
        val after = IntRect((text.right - row.left).toInt() + 1, 0, pixels.width, pixels.height)
        return assertNotNull(pixels.boundsOfAnythingBut(surface, within = after), "no control after the label of $tag")
    }

    private fun ComposeUiTest.bounds(tag: String): Rect = onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot

    private fun ComposeUiTest.textBounds(text: String): Rect =
        onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    /** A length in pixels, at the test's density. */
    private fun ComposeUiTest.dp(value: Dp): Float = with(density) { value.toPx() }

    private val surface: Color = LIGHT_THEME.surface
}

/**
 * The rows on the surface colour, in a column [width] wide and read in [direction], so that what is not the surface
 * is a control.
 */
@Composable
private fun OnASurface(
    width: Dp = WIDE,
    direction: LayoutDirection = LayoutDirection.Ltr,
    content: @Composable () -> Unit
) {
    TestTheme {
        CompositionLocalProvider(LocalLayoutDirection provides direction) {
            Column(Modifier.width(width).background(PantrixTheme.colors.surface)) { content() }
        }
    }
}

private val END = ControlPosition.End

/** The room a selection row keeps round itself, the theme's extra small step, and the gap beside its control. */
private val EDGE = 4.dp
private val GAP = 8.dp

private val WIDE = 320.dp
private val NARROW = 160.dp
private const val LONG = "Send me a message whenever someone replies to a thread I follow"
private const val ONE_PIXEL = 1f
private const val HALF_A_PIXEL = 0.5f
