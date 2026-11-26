package com.pantrixui.android.components.date.common

import androidx.compose.runtime.Composable
import com.pantrixui.android.components.inputs.filledtextfield.FilledFieldDecoration
import com.pantrixui.android.components.inputs.filledtextfield.FilledLook
import com.pantrixui.android.components.inputs.filledtextfield.FilledTextFieldColors
import com.pantrixui.android.components.inputs.filledtextfield.FilledTextFieldStyle
import com.pantrixui.android.components.inputs.filledtextfield.filledBodyStyle
import com.pantrixui.android.components.inputs.filledtextfield.filledTextStyle
import com.pantrixui.android.components.inputs.textfield.FieldFrame
import com.pantrixui.android.components.inputs.textfield.FieldLook
import com.pantrixui.android.components.inputs.textfield.StateFieldEngine
import com.pantrixui.android.components.inputs.textfield.TextFieldColors
import com.pantrixui.android.components.inputs.textfield.TextFieldDecoration
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.components.inputs.textfield.fieldTextStyle
import com.pantrixui.android.components.inputs.textfield.typed
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.components.inputs.filledtextfield.orTheme as filledOrTheme
import com.pantrixui.android.components.inputs.textfield.orTheme as outlinedOrTheme

/**
 * A field's text field, drawn as a text field with a label above its box is, with the picker's button at the box's
 * end: the box of the field [component].
 */
@Composable
internal fun OutlinedPickerBox(
    component: String,
    draw: PickerFieldDraw,
    style: TextFieldStyle?,
    colors: TextFieldColors?
) {
    val look = FieldLook(
        style = PantrixTheme.style(TextFieldStyle, style),
        colors = colors.outlinedOrTheme(),
        enabled = draw.enabled,
        editable = draw.enabled && !draw.readOnly,
        error = draw.error,
        singleLine = true
    )
    StateFieldEngine(
        component = component,
        state = draw.state,
        modifier = draw.modifier,
        enabled = draw.enabled,
        readOnly = draw.readOnly,
        error = draw.error,
        parts = draw.parts,
        input = draw.input,
        textStyle = fieldTextStyle(draw.enabled, look.colors.text, look.style.typed()),
        cursorColor = look.colors.cursor,
        errorColor = look.colors.error,
        tagKey = draw.tagKey,
        interactionSource = draw.interactionSource
    ) { frame, innerTextField ->
        TextFieldDecoration(
            component = component,
            look = look,
            parts = draw.parts,
            frame = FieldFrame(frame.length, frame.interactionSource, frame.scrollState, frame.onClear, draw.button),
            tagKey = draw.tagKey,
            boxModifier = draw.boxModifier,
            innerTextField = innerTextField
        )
    }
}

/**
 * A field's text field, drawn as a filled text field is, its label in the box, with the picker's button at the box's
 * end: the box of the field [component].
 */
@Composable
internal fun FilledPickerBox(
    component: String,
    draw: PickerFieldDraw,
    style: FilledTextFieldStyle?,
    colors: FilledTextFieldColors?
) {
    val look = FilledLook(
        style = PantrixTheme.style(FilledTextFieldStyle, style),
        colors = colors.filledOrTheme(),
        enabled = draw.enabled,
        editable = draw.enabled && !draw.readOnly,
        error = draw.error,
        singleLine = true
    )
    StateFieldEngine(
        component = component,
        state = draw.state,
        modifier = draw.modifier,
        enabled = draw.enabled,
        readOnly = draw.readOnly,
        error = draw.error,
        parts = draw.parts,
        input = draw.input,
        textStyle = filledTextStyle(draw.enabled, look.colors.text, filledBodyStyle(look.style)),
        cursorColor = look.colors.cursor,
        errorColor = look.colors.error,
        tagKey = draw.tagKey,
        interactionSource = draw.interactionSource
    ) { frame, innerTextField ->
        FilledFieldDecoration(
            component = component,
            look = look,
            parts = draw.parts,
            frame = FieldFrame(frame.length, frame.interactionSource, frame.scrollState, frame.onClear, draw.button),
            tagKey = draw.tagKey,
            boxModifier = draw.boxModifier,
            innerTextField = innerTextField
        )
    }
}
