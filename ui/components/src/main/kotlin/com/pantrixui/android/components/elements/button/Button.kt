package com.pantrixui.android.components.elements.button

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.common.edge
import com.pantrixui.android.components.common.underAPointer
import com.pantrixui.android.components.elements.focus.focusRingWhereItStands
import com.pantrixui.android.components.elements.form.FormState
import com.pantrixui.android.components.elements.form.RegisterSubmit
import com.pantrixui.android.components.elements.spinner.PantrixSpinner
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.a11y.minTouchTarget
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.diagnostics.checkName
import com.pantrixui.android.foundation.platform.HapticType
import com.pantrixui.android.foundation.primitives.pantrixPressIndicationWithColor
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import com.pantrixui.android.foundation.token.iconsize.toDp
import com.pantrixui.android.foundation.token.shadow.PantrixShadow
import com.pantrixui.android.foundation.token.shadow.pantrixShadow
import com.pantrixui.android.foundation.token.shadow.toShadow
import com.pantrixui.android.foundation.token.style.toShape

/**
 * A button with a text label, the form most buttons take.
 *
 * [variant] picks the colours and [size] the height, padding and label type. [style] overrides the theme's
 * [ButtonStyle] for this button alone: its shape, pressed scale and per-size geometry. The height is the least the
 * button is tall: where a reader's larger type makes the label taller than that, the button grows with it. A pointer
 * over the button lays a light cover of its content colour on it, and a press a stronger one, so that a mouse shows
 * what a click would press.
 *
 * [loading] shows a spinner in place of [leadingIcon] and stops clicks, as a submitting [form] does. Given a [form],
 * a click validates it first: while a field is invalid, [onClick] is not called, and that field takes focus with an
 * error haptic.
 *
 * [contentDescription] is read in place of [text], and not after it: give one only where the label alone does not say
 * what the button does, as a "+" does not.
 *
 * @param text the button's label.
 * @param onClick what a press does. Given a [form], it is called once the form is valid.
 * @param modifier the button's modifier.
 * @param variant the button's prominence, and the colours that come with it.
 * @param size the button's height, its padding and the type its label is set in.
 * @param enabled whether the button can be pressed: one that cannot is drawn in the disabled colours and does nothing.
 * @param loading whether the button shows a spinner and takes no press while what it began is under way.
 * @param fullWidth true stretches the button across the width it is given, its content in the middle.
 * @param leadingIcon what stands before the label: an icon, which a spinner takes the place of while loading.
 * @param trailingIcon what stands after the label: an arrow, or a count.
 * @param style this button's own geometry, merged over the theme's [ButtonStyle].
 * @param shape the button's corners: by default the resolved style's. Given here, it wins over [style]'s.
 * @param colors this call's own colours, in place of [variant]'s.
 * @param contentDescription what a screen reader hears in place of [text]; null for the label itself.
 * @param form the form the button submits: a press validates it first, and the button takes no press while it is
 *   submitting.
 * @param interactionSource the button's interactions, hoisted: its focus, its hover and its presses. It keeps a source
 *   of its own when this is null.
 * @param inline whether the button is words in a line, as a "Resend" under a code field or a "← Back" over a card is:
 *   as low as its label and its icons and with no room at its sides, so that its words stand where the text beside it
 *   does. It reserves no touch target in the layout: a finger reaches it from the room around, as the platform matches
 *   a touch to a target smaller than it needs. Its [variant] is a text button's, and its [size] gives its label's type.
 * @param tagKey the button's automation key: the button is `Button_<tagKey>`, and without one a key of where it is
 *   called. Visible text is never the key.
 */
@PantrixComponent(
    name = "Button",
    category = "elements",
    description = "The primary action trigger: six variants, five sizes, a loading state and form submission.",
    keywords = ["action", "submit", "call to action", "cta", "loading", "destructive"]
)
@PantrixExample(
    title = "Primary action",
    code = """
PantrixButton(
    text = stringResource(R.string.save),
    onClick = onSave,
    tagKey = "save"
)
"""
)
@PantrixExample(
    title = "Submitting a form",
    code = """
val form = rememberFormState()
val scope = rememberCoroutineScope()
PantrixButton(
    text = stringResource(R.string.save),
    onClick = { scope.launch { form.submit { repository.save() } } },
    form = form,
    tagKey = "save"
)
"""
)
@PantrixExample(
    title = "A destructive action beside its cancel",
    code = """
PantrixButton(
    text = stringResource(R.string.cancel),
    onClick = onDismiss,
    variant = ButtonVariant.Text,
    tagKey = "cancel"
)
PantrixButton(
    text = stringResource(R.string.delete),
    onClick = onDelete,
    variant = ButtonVariant.Destructive,
    tagKey = "delete"
)
"""
)
@PantrixExample(
    title = "With an icon before the label",
    code = """
PantrixButton(
    text = stringResource(R.string.new_folder),
    onClick = onNewFolder,
    variant = ButtonVariant.Outline,
    leadingIcon = { PantrixIcon(imageVector = PantrixIcons.Folder, contentDescription = null) },
    tagKey = "new_folder"
)
"""
)
@Composable
public fun PantrixButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Solid,
    size: ButtonSize = ButtonSize.Medium,
    enabled: Boolean = true,
    loading: Boolean = false,
    fullWidth: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    style: ButtonStyle? = null,
    shape: Shape = PantrixTheme.style(key = ButtonStyle, override = style).shape.toShape(),
    colors: ButtonColors = variant.colors(),
    contentDescription: String? = null,
    form: FormState? = null,
    interactionSource: MutableInteractionSource? = null,
    inline: Boolean = false,
    tagKey: String? = null
) {
    LabelledButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        variant = variant,
        size = size,
        enabled = enabled,
        loading = loading,
        fullWidth = fullWidth,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        style = PantrixTheme.style(ButtonStyle, style),
        shape = shape,
        colors = colors,
        contentDescription = contentDescription,
        form = form,
        tag = rememberPantrixTestTag("Button", tagKey = tagKey),
        touchTarget = if (inline) 0.dp else PantrixTheme.platform.minTouchTarget,
        interactionSource = interactionSource,
        inline = inline
    )
}

/**
 * The text form as a control that is made of buttons lays one out: with a [tag] of the control's making, since a
 * control names its buttons inside its own tag, and with [touchTarget] reserved around it, which is none where the
 * control reserves the room itself. [style] is the resolved one. [inner] goes on the button inside its tag, before
 * what the button does of its own: a dense bar's way of telling the diagnostics how far a press on the button reaches.
 */
@Composable
internal fun LabelledButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier,
    variant: ButtonVariant,
    size: ButtonSize,
    enabled: Boolean,
    loading: Boolean,
    fullWidth: Boolean,
    leadingIcon: (@Composable () -> Unit)?,
    trailingIcon: (@Composable () -> Unit)?,
    style: ButtonStyle,
    shape: Shape,
    colors: ButtonColors,
    contentDescription: String?,
    form: FormState?,
    tag: String?,
    touchTarget: Dp,
    interactionSource: MutableInteractionSource?,
    inner: Modifier = Modifier,
    inline: Boolean = false
) {
    val isLoading = loading || form?.isSubmitting == true

    PantrixButtonLayout(
        onClick = onClick,
        modifier = modifier,
        size = size,
        style = style,
        enabled = enabled,
        loading = isLoading,
        fullWidth = fullWidth,
        shape = shape,
        colors = colors,
        contentDescription = contentDescription,
        form = form,
        variant = variant,
        tag = tag,
        touchTarget = touchTarget,
        interactionSource = interactionSource,
        inner = inner,
        inline = inline
    ) {
        if (isLoading) {
            PantrixSpinner(size = style.forSize(size).iconSize.toDp(), contentDescription = null)
        } else {
            leadingIcon?.invoke()
        }
        PantrixText(
            text = text,
            style = style.labelOf(size),
            maxLines = 1,
            role = TextRole.Label
        )
        trailingIcon?.invoke()
    }
}

/**
 * Slot form, for content a string cannot express.
 *
 * [contentDescription] is required here rather than optional, because without the text parameter
 * there is nothing left for a screen reader to fall back on. It is all a screen reader hears of the button: what is
 * in [content] is drawn, and not read after it. [style] is the text form's.
 *
 * @param onClick what a press does. Given a [form], it is called once the form is valid.
 * @param modifier the button's modifier.
 * @param variant the button's prominence, and the colours that come with it.
 * @param size the button's height, its padding and the type its label is set in.
 * @param enabled whether the button can be pressed: one that cannot is drawn in the disabled colours and does nothing.
 * @param loading whether the button takes no press while what it began is under way, and tells a screen reader it is
 *   loading. What [content] shows meanwhile is the caller's.
 * @param fullWidth true stretches the button across the width it is given, its content in the middle.
 * @param shape the button's corners: by default the resolved style's. Given here, it wins over [style]'s.
 * @param colors this call's own colours, in place of [variant]'s.
 * @param form the form the button submits: a press validates it first, and the button takes no press while it is
 *   submitting.
 * @param interactionSource the button's interactions, hoisted: its focus, its hover and its presses. It keeps a source
 *   of its own when this is null.
 * @param tagKey the button's automation key: the button is `Button_<tagKey>`, and without one a key of where it is
 *   called. Visible text is never the key.
 */
@Composable
public fun PantrixButton(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Solid,
    size: ButtonSize = ButtonSize.Medium,
    enabled: Boolean = true,
    loading: Boolean = false,
    fullWidth: Boolean = false,
    style: ButtonStyle? = null,
    shape: Shape = PantrixTheme.style(ButtonStyle, style).shape.toShape(),
    colors: ButtonColors = variant.colors(),
    form: FormState? = null,
    interactionSource: MutableInteractionSource? = null,
    tagKey: String? = null,
    content: @Composable RowScope.() -> Unit
) {
    PantrixButtonLayout(
        onClick = onClick,
        modifier = modifier,
        size = size,
        style = PantrixTheme.style(ButtonStyle, style),
        enabled = enabled,
        loading = loading || form?.isSubmitting == true,
        fullWidth = fullWidth,
        shape = shape,
        colors = colors,
        contentDescription = contentDescription,
        form = form,
        variant = variant,
        tag = rememberPantrixTestTag("Button", tagKey = tagKey),
        touchTarget = PantrixTheme.platform.minTouchTarget,
        interactionSource = interactionSource,
        content = content
    )
}

/**
 * The shadow under a button of [variant] that can be pressed: a solid one's in its own [container] at each layer's
 * alpha, an outlined one's in its layers' colours, and none for the others or one that cannot be pressed.
 */
@Composable
@ReadOnlyComposable
private fun buttonShadow(
    style: ButtonStyle,
    variant: ButtonVariant,
    container: Color,
    pressable: Boolean
): PantrixShadow {
    return when {
        !pressable -> {
            PantrixShadow.None
        }

        variant == ButtonVariant.Solid -> {
            val given = style.solidShadow.toShadow()
            PantrixShadow(
                given.layers.map { it.copy(color = container.copy(alpha = it.color.alpha * container.alpha)) }
            )
        }

        variant == ButtonVariant.Outline -> {
            style.outlineShadow.toShadow()
        }

        else -> {
            PantrixShadow.None
        }
    }
}

@Composable
private fun PantrixButtonLayout(
    onClick: () -> Unit,
    modifier: Modifier,
    size: ButtonSize,
    style: ButtonStyle,
    enabled: Boolean,
    loading: Boolean,
    fullWidth: Boolean,
    shape: Shape,
    colors: ButtonColors,
    contentDescription: String?,
    form: FormState?,
    variant: ButtonVariant,
    tag: String?,
    touchTarget: Dp,
    interactionSource: MutableInteractionSource?,
    inner: Modifier = Modifier,
    inline: Boolean = false,
    content: @Composable RowScope.() -> Unit
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val theme = PantrixTheme.colors
    val platform = PantrixTheme.platform
    val geometry = style.forSize(size)

    val active = enabled && !loading
    val loadingDescription = PantrixTheme.strings.loading
    val container = colors.disabledContainer(enabled, theme)
    // A disabled button draws its label and its icons in the pair of the disabled fill. One with no fill, a text or
    // an outlined button, has no such fill either: its label is a disabled text on whatever the button stands on.
    val contentColor = when {
        enabled -> colors.content
        container.alpha == 0f -> theme.textDisabled
        else -> theme.disabledContent
    }
    val borderColor = if (enabled) colors.border else theme.disabledContent
    val shadow = buttonShadow(style, variant, container, pressable = enabled && !loading)

    val scale by animatePressScale(source, active, style.pressedScale)
    val handleClick = rememberButtonClick(onClick, form, tag, variant)

    form?.RegisterSubmit(handleClick)

    Row(
        modifier = modifier
            .pantrixTestTag(tag)
            // What the caller wants inside the button's tag: a check named after the button.
            .then(inner)
            .checkName("Button", contentDescription)
            .checkContrast("Button") {
                if (!enabled) return@checkContrast emptyList()
                listOf(ContrastPair("content on container", colors.content, container, ContrastNeed.Text))
            }
            .thenIf(condition = fullWidth) { fillMaxWidth() }
            // Outermost so the reserved hit area is not scaled or clipped by anything below.
            .minTouchTarget(touchTarget)
            // The least it is tall: a label set in a reader's larger type makes it taller, and is not cut. Words in a
            // line are as low as they are.
            .heightIn(min = if (inline) 0.dp else geometry.height)
            // Before the pressed scale's layer and the clip, so neither cuts off the ring drawn outside the button.
            .focusRing(source, shape, focusRingWhereItStands(), platform.focusRingWidth)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .pantrixShadow(shadow, shape)
            .clip(shape)
            .background(container, shape)
            .thenIf(colors.border != Color.Unspecified) { edge(HAIRLINE, borderColor, shape, style.borderDash) }
            .underAPointer(source, contentColor)
            .clickable(
                interactionSource = source,
                indication = pantrixPressIndicationWithColor(contentColor),
                enabled = active,
                role = Role.Button,
                onClick = handleClick
            )
            .buttonSemantics(loading, loadingDescription, contentDescription)
            .padding(horizontal = if (inline) 0.dp else geometry.horizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CompositionLocalProvider(LocalPantrixContentColor provides contentColor) {
            content()
        }
    }
}

/**
 * What a screen reader hears of the button besides its press: that it is loading, and its [description] when it has
 * one. A description stands for what is in the button, which is then not read after it: the label and the description
 * would be two names, one after the other. After the press, so that the button is still a button that can be pressed.
 */
private fun Modifier.buttonSemantics(
    loading: Boolean,
    loadingDescription: String,
    description: String?
): Modifier = if (description == null) {
    semantics { if (loading) stateDescription = loadingDescription }
} else {
    clearAndSetSemantics {
        contentDescription = description
        if (loading) stateDescription = loadingDescription
    }
}

/** The button's scale: [pressedScale] while it is held and [active], animated back to full size on release. */
@Composable
private fun animatePressScale(
    source: MutableInteractionSource,
    active: Boolean,
    pressedScale: Float
): State<Float> {
    val motion = PantrixTheme.motion
    val pressed by source.collectIsPressedAsState()
    return animateFloatAsState(
        targetValue = if (pressed && active) pressedScale else 1f,
        animationSpec = tween(motion.duration(motion.fast), easing = motion.standardEasing.curve),
        label = "PantrixButtonPressScale"
    )
}

/**
 * What a click does: it is tracked, then runs [onClick], or, while [form] has an invalid field, focuses that field with
 * an error haptic instead.
 */
@Composable
private fun rememberButtonClick(
    onClick: () -> Unit,
    form: FormState?,
    tag: String?,
    variant: ButtonVariant
): () -> Unit {
    val analytics = PantrixTheme.analytics
    val haptics = PantrixTheme.haptics
    val screen = LocalTestScope.current
    // rememberUpdatedState keeps the handler's identity stable across recompositions while still
    // calling the latest onClick — without it, RegisterSubmit would re-register every frame.
    val currentOnClick by rememberUpdatedState(onClick)
    return remember(form, tag, screen, variant, analytics, haptics) {
        {
            analytics.track(
                PantrixUiEvent(
                    component = "Button",
                    action = "click",
                    testTag = tag,
                    screen = screen,
                    props = mapOf("variant" to variant.name)
                )
            )
            if (form == null || form.validateAll()) {
                currentOnClick()
            } else {
                // Focus the problem rather than leaving a button that appears to do nothing, and
                // make the refusal felt: until focus lands, nothing on screen has changed.
                haptics.perform(HapticType.Error)
                form.focusFirstError()
            }
        }
    }
}

/**
 * The fill of a button that is [enabled], or else the theme's disabled fill. A button without a fill of its own has
 * none when it is disabled either: a text or an outlined button does not turn into a grey shape.
 */
internal fun ButtonColors.disabledContainer(
    enabled: Boolean,
    theme: PantrixColors
): Color = if (enabled || container.alpha == 0f) container else theme.disabledContainer

private val HAIRLINE = Dp(1f)
