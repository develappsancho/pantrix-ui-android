package com.pantrixui.android.components.elements.selection

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.foundation.a11y.minTouchTarget
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * A control and what is written beside it, in a row: the layout a checkbox, a radio button and a switch share.
 *
 * The control stands on the first line of the text, as a bullet does: in the middle of a label and its supporting
 * text, or of a label that runs to a second line, it would be the control of neither. The two are aligned by that
 * line's baseline. A blank line of the same type stands in the control's place and carries the baseline, with the
 * control in its middle, so the type itself says where the line is, in any font and at any text size.
 *
 * The row draws nothing of its own and takes no press: the component gives it its target and its semantics through
 * [modifier].
 *
 * @param modifier the row's modifier.
 * @param label the text beside the control, or null for none.
 * @param supportingText help under the label, in a smaller type: an error's message while [error] is true.
 * @param enabled false writes the label and the supporting text in the disabled text colour: they stand beside the
 *   control, on whatever it is put on.
 * @param error true writes the supporting text in the danger role's colour.
 * @param supportingStyle the type the supporting text is set in. A colour in it writes the help of a control that is
 *   enabled and not in error; the theme's secondary text colour does otherwise.
 * @param labelStyle the type the label is set in, and with it the blank line that sets the control on its baseline.
 * @param controlPosition where the control stands: before the text, or after it, at the end of the width the row is
 *   given or right after the text where it is given none. The text then wraps in what the control leaves.
 * @param control the control itself: a box, a ring.
 */
@Composable
internal fun SelectionRow(
    modifier: Modifier,
    label: String?,
    supportingText: String?,
    enabled: Boolean,
    error: Boolean,
    labelStyle: TextStyle = PantrixTheme.typography.label,
    supportingStyle: TextStyle = PantrixTheme.typography.footnote,
    controlPosition: ControlPosition = ControlPosition.Start,
    control: @Composable () -> Unit
) {
    val gap = PantrixTheme.spacing.sm
    val end = controlPosition == ControlPosition.End
    Row(
        modifier = modifier,
        // At the end, the room the row is given and the text does not take goes between the two.
        horizontalArrangement = if (end) Arrangement.SpaceBetween else Arrangement.spacedBy(gap)
    ) {
        if (label == null && supportingText == null) {
            control()
        } else {
            val mark = @Composable {
                OnTheFirstLine(if (label != null) labelStyle else supportingStyle, control)
            }
            if (controlPosition == ControlPosition.Start) mark()
            SelectionText(
                label = label,
                supportingText = supportingText,
                enabled = enabled,
                error = error,
                labelStyle = labelStyle,
                supportingStyle = supportingStyle,
                // Measured after the control, in what it leaves: a long text wraps there and never pushes it on.
                modifier = if (end) Modifier.weight(1f, fill = false).padding(end = gap) else Modifier
            )
            if (end) mark()
        }
    }
}

/**
 * The room a finger needs around a control far smaller than it, where [press] does something: a press beside the
 * control still reaches it. A control that is only read, with no press at all, stands in its own size.
 */
@Composable
@ReadOnlyComposable
internal fun Modifier.touchTargetOf(press: Any?): Modifier =
    if (press == null) this else minTouchTarget(PantrixTheme.platform.minTouchTarget)

/**
 * The control on the first line of the text beside it: a blank line in [style], the type of that line, carries the
 * baseline, with the control in its middle.
 */
@Composable
private fun RowScope.OnTheFirstLine(
    style: TextStyle,
    control: @Composable () -> Unit
) {
    Box(modifier = Modifier.alignByBaseline(), contentAlignment = Alignment.Center) {
        PantrixText(
            text = " ",
            // Nothing to read, and nothing to add to the control's name.
            modifier = Modifier.clearAndSetSemantics { },
            // A blank line in the type of the first line beside it: a label's is a text's own.
            style = style
        )
        control()
    }
}

/** The label and the help under it, in the colours of the control's state. */
@Composable
private fun RowScope.SelectionText(
    label: String?,
    supportingText: String?,
    enabled: Boolean,
    error: Boolean,
    labelStyle: TextStyle,
    supportingStyle: TextStyle,
    modifier: Modifier
) {
    val colors = PantrixTheme.colors
    Column(
        modifier = modifier.alignByBaseline(),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)
    ) {
        label?.let { text ->
            PantrixText(
                text = text,
                style = labelStyle,
                color = if (enabled) Color.Unspecified else colors.textDisabled,
                role = TextRole.Label
            )
        }
        supportingText?.let { text ->
            // The colour is the only thing that tells a message from help, so it comes from the state.
            val color = when {
                !enabled -> colors.textDisabled
                error -> colors.danger.color
                else -> supportingStyle.color.takeOrElse { colors.textSecondary }
            }
            PantrixText(text = text, style = supportingStyle, color = color)
        }
    }
}

/**
 * Where a checkbox's box, a radio button's ring or a switch's track stands against its label: before it, as a list
 * of choices has it, or after it, at the end of the row, as a settings screen has a switch.
 */
public enum class ControlPosition {
    /** Before the label, at the row's start: at the left, or at the right where the layout is read from the right. */
    Start,

    /**
     * After the label: at the end of the width the row is given, or right after the label where it is given none.
     * The label and its help wrap in what the control leaves, and never push it on.
     */
    End
}
