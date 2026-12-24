package com.pantrixui.android.components.elements.iconbutton

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.unit.Dp
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.common.ControlFill
import com.pantrixui.android.components.common.disabledOnAFill
import com.pantrixui.android.components.common.writtenOnAFill
import com.pantrixui.android.components.elements.button.ButtonColors
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.colors
import com.pantrixui.android.components.elements.button.disabledContainer
import com.pantrixui.android.components.elements.focus.focusRingWhereItStands
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.a11y.minTouchTarget
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.diagnostics.checkName
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import com.pantrixui.android.foundation.token.iconsize.toDp

/**
 * A button that shows only an icon: square, as tall as a [size] button, round by default, with the theme's minimum
 * touch target around it. [variant] picks its colours; [ButtonVariant.Text], the default, has no container, disabled
 * or not. [contentDescription] names the action for screen readers, "Close" rather than "X". A pointer over the
 * button lays a light cover of its icon's colour on it, and a press a stronger one.
 *
 * Pass null only for a button that repeats what something a screen reader and the keyboard already reach does: an
 * arrow at the end of a row that is pressed as a whole. Such a button is hidden from screen readers, and is no stop
 * for the keyboard either, since focus would land on something that is never announced; a finger still presses it.
 * A button that is the only way to its action always has a description.
 *
 * @param imageVector the icon the button shows.
 * @param contentDescription what a screen reader calls the action, or null for a button that repeats another's.
 * @param onClick what a press does.
 * @param modifier the button's modifier.
 * @param variant the button's colours: [ButtonVariant.Text], with no container, unless told.
 * @param size the button's size: as tall, and as wide, as a [size] button is tall.
 * @param enabled whether the button can be pressed: one that cannot is drawn in the disabled colours and does nothing.
 * @param shape the button's corners: fully round unless told.
 * @param colors this call's own colours, in place of [variant]'s.
 * @param interactionSource the button's interactions, hoisted: its focus, its hover and its presses. It keeps a source
 *   of its own when this is null.
 * @param style this call's own [IconButtonStyle], how large the button and its icon are at each size: over every
 *   enclosing one and under the density. Only the fields it sets change.
 * @param tagKey the button's automation key: the button is `IconButton_<tagKey>`, and without one a key of where it is
 *   called. Visible text is never the key.
 */
@PantrixComponent(
    name = "IconButton",
    category = "elements",
    description = "A button that is only an icon, in the button's variants and sizes; its content description names " +
        "the action for a screen reader.",
    keywords = ["icon action", "toolbar button", "close button", "image button", "glyph button"]
)
@PantrixExample(
    title = "Close",
    code = """
PantrixIconButton(
    imageVector = PantrixIcons.Close,
    contentDescription = PantrixTheme.strings.close,
    onClick = onClose,
    tagKey = "close"
)
"""
)
@PantrixExample(
    title = "Soft, in a toolbar",
    code = """
PantrixIconButton(
    imageVector = PantrixIcons.Check,
    contentDescription = stringResource(R.string.confirm),
    onClick = onConfirm,
    variant = ButtonVariant.Soft,
    size = ButtonSize.Small,
    tagKey = "confirm"
)
"""
)
@Composable
public fun PantrixIconButton(
    imageVector: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Text,
    size: ButtonSize = ButtonSize.Medium,
    enabled: Boolean = true,
    shape: Shape = PantrixTheme.shapes.full,
    colors: ButtonColors = variant.colors(),
    interactionSource: MutableInteractionSource? = null,
    style: IconButtonStyle? = null,
    tagKey: String? = null
) {
    IconOnlyButton(
        imageVector = imageVector,
        contentDescription = contentDescription,
        onClick = onClick,
        modifier = modifier,
        variant = variant,
        size = size,
        enabled = enabled,
        shape = shape,
        colors = colors,
        tag = rememberPantrixTestTag("IconButton", tagKey = tagKey),
        touchTarget = PantrixTheme.platform.minTouchTarget,
        interactionSource = interactionSource,
        insetRing = false,
        style = PantrixTheme.style(IconButtonStyle, style)
    )
}

/**
 * The icon button as a control that is made of buttons lays one out: with a [tag] of the control's making, since a
 * control names its buttons inside its own tag, and a press is reported under that name; and with [touchTarget]
 * reserved around it, which is none where the control reserves the room itself. [insetRing] draws the focus ring
 * inside the button, where the control leaves no room around it for a ring. [style] is the resolved one.
 *
 * [disabledContent] is what the icon is drawn in where the button cannot be pressed, for a control that stands on a
 * fill: the theme's disabled colour is one for the theme's own grounds, and is the one unless another is given.
 * [inner] goes on the button inside its tag, before what the button does of its own: a dense bar's way of telling the
 * diagnostics how far a press on the button reaches.
 */
@Composable
internal fun IconOnlyButton(
    imageVector: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier,
    variant: ButtonVariant,
    size: ButtonSize,
    enabled: Boolean,
    shape: Shape,
    colors: ButtonColors,
    tag: String?,
    touchTarget: Dp,
    interactionSource: MutableInteractionSource?,
    insetRing: Boolean,
    style: IconButtonStyle,
    disabledContent: Color = Color.Unspecified,
    inner: Modifier = Modifier
) {
    PantrixIconButtonLayout(
        contentDescription = contentDescription,
        onClick = onClick,
        modifier = modifier,
        variant = variant,
        size = size,
        enabled = enabled,
        shape = shape,
        colors = colors,
        tag = tag,
        touchTarget = touchTarget,
        interactionSource = interactionSource,
        insetRing = insetRing,
        style = style,
        disabledContent = disabledContent,
        inner = inner,
        content = {
            PantrixIcon(
                imageVector = imageVector,
                contentDescription = null,
                size = style.forSize(size).iconSize.toDp()
            )
        }
    )
}

/**
 * [PantrixIconButton] with any [content] in place of an [ImageVector]: an animated icon, or one with a badge.
 *
 * The content is a picture of what [contentDescription] says, and a screen reader hears the description alone: a
 * badge's count belongs in it, "Inbox, 3 unread", and not in the badge.
 *
 * @param onClick what a press does.
 * @param modifier the button's modifier.
 * @param variant the button's colours: [ButtonVariant.Text], with no container, unless told.
 * @param size the button's size: as tall, and as wide, as a [size] button is tall.
 * @param enabled whether the button can be pressed: one that cannot is drawn in the disabled colours and does nothing.
 * @param shape the button's corners: fully round unless told.
 * @param colors this call's own colours, in place of [variant]'s.
 * @param interactionSource the button's interactions, hoisted: its focus, its hover and its presses. It keeps a source
 *   of its own when this is null.
 * @param style this call's own [IconButtonStyle], how large the button and its icon are at each size: over every
 *   enclosing one and under the density. Only the fields it sets change.
 * @param tagKey the button's automation key: the button is `IconButton_<tagKey>`, and without one a key of where it is
 *   called. Visible text is never the key.
 */
@Composable
public fun PantrixIconButton(
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Text,
    size: ButtonSize = ButtonSize.Medium,
    enabled: Boolean = true,
    shape: Shape = PantrixTheme.shapes.full,
    colors: ButtonColors = variant.colors(),
    interactionSource: MutableInteractionSource? = null,
    style: IconButtonStyle? = null,
    tagKey: String? = null,
    content: @Composable () -> Unit
) {
    PantrixIconButtonLayout(
        contentDescription = contentDescription,
        onClick = onClick,
        modifier = modifier,
        variant = variant,
        size = size,
        enabled = enabled,
        shape = shape,
        colors = colors,
        tag = rememberPantrixTestTag("IconButton", tagKey = tagKey),
        touchTarget = PantrixTheme.platform.minTouchTarget,
        interactionSource = interactionSource,
        insetRing = false,
        style = PantrixTheme.style(IconButtonStyle, style),
        disabledContent = Color.Unspecified,
        content = content
    )
}

/** The event a press of an icon button reports: its [tag], the [screen] it is on and its [variant]. */
private fun iconButtonClick(
    tag: String?,
    screen: String?,
    variant: ButtonVariant
): PantrixUiEvent = PantrixUiEvent(
    component = "IconButton",
    action = "click",
    testTag = tag,
    screen = screen,
    props = mapOf("variant" to variant.name)
)

@Composable
private fun PantrixIconButtonLayout(
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier,
    variant: ButtonVariant,
    size: ButtonSize,
    enabled: Boolean,
    shape: Shape,
    colors: ButtonColors,
    tag: String?,
    touchTarget: Dp,
    interactionSource: MutableInteractionSource?,
    insetRing: Boolean,
    style: IconButtonStyle,
    disabledContent: Color,
    inner: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val theme = PantrixTheme.colors
    val analytics = PantrixTheme.analytics
    val geometry = style.forSize(size)

    val container = colors.disabledContainer(enabled, theme)
    val faded = colors.fadedOnAFill()
    val contentColor = if (enabled) colors.content else disabledContent.takeOrElse { faded ?: theme.disabledContent }
    val borderColor = if (enabled) colors.border else faded ?: theme.disabledContent
    val screen = LocalTestScope.current

    Box(
        modifier = modifier
            .pantrixTestTag(tag)
            .then(inner)
            .checkName("IconButton", contentDescription)
            .checkContrast("IconButton") {
                if (!enabled) return@checkContrast emptyList()
                listOf(ContrastPair("content on container", colors.content, container, ContrastNeed.Mark))
            }
            .minTouchTarget(touchTarget)
            .size(geometry.size)
            .focusRing(source, shape, focusRingWhereItStands(), PantrixTheme.platform.focusRingWidth, inset = insetRing)
            // A button hidden from screen readers takes no focus: a stop that nothing announces is worse than none.
            .thenIf(contentDescription == null) { focusProperties { canFocus = false } }
            .clickable(
                interactionSource = source,
                // Drawn by the fill, which is cut to the button's shape. What the button holds is not: a badge on its
                // icon reaches past a round button's edge.
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = {
                    analytics.track(iconButtonClick(tag, screen, variant))
                    onClick()
                }
            )
            // On the clickable node, so the description belongs to the thing being pressed rather than to a child the
            // user cannot target. What is in the button is a picture of what it says, and no node of its own: Android
            // gives a described button with a node under it a second node for its description.
            .clearAndSetSemantics {
                if (contentDescription != null) {
                    this.contentDescription = contentDescription
                } else {
                    hideFromAccessibility()
                }
            },
        contentAlignment = Alignment.Center,
        content = {
            ControlFill(
                source = source,
                shape = shape,
                ink = contentColor,
                fill = Modifier
                    .background(container, shape)
                    .thenIf(colors.border != Color.Unspecified) { border(HAIRLINE, borderColor, shape) }
            )
            CompositionLocalProvider(LocalPantrixContentColor provides contentColor) {
                content()
            }
        }
    )
}

/**
 * What an icon button that cannot be pressed draws in where it has no fill of its own and stands on a fill that says
 * what is written on it: a share of that, as the theme's grey is for the theme's grounds. Null elsewhere.
 */
@Composable
@ReadOnlyComposable
private fun ButtonColors.fadedOnAFill(): Color? = writtenOnAFill()
    ?.takeIf { container.alpha == 0f }
    ?.let { it.disabledOnAFill() }

private val HAIRLINE = Dp(1f)

/**
 * Lays a button out as its icon alone: [iconSize] each way, with the button in the middle of that. What is around the
 * icon inside the button, its container and its touch target, hangs over what is around the button and takes no room
 * there. The icon then lines up with the padding beside it as a text does, whatever the theme's touch target is.
 *
 * For a button that closes what it stands in, a sheet or an alert, at that thing's corner.
 */
internal fun Modifier.laidOutAsItsIcon(iconSize: Dp): Modifier = layout { measurable, constraints ->
    val button = measurable.measure(constraints)
    val icon = iconSize.roundToPx()
    layout(icon, icon) { button.place((icon - button.width) / 2, (icon - button.height) / 2) }
}
