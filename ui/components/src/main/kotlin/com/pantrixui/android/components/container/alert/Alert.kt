package com.pantrixui.android.components.container.alert

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.dismiss
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.common.edge
import com.pantrixui.android.components.elements.button.ButtonColors
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.icon.IconStyle
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.iconbutton.IconButtonStyle
import com.pantrixui.android.components.elements.iconbutton.IconOnlyButton
import com.pantrixui.android.components.elements.iconbutton.forSize
import com.pantrixui.android.components.elements.iconbutton.laidOutAsItsIcon
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.pantrixTextLinkStyles
import com.pantrixui.android.foundation.a11y.LocalPantrixPlatform
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor
import com.pantrixui.android.foundation.token.iconsize.takeOrElse
import com.pantrixui.android.foundation.token.iconsize.toDp
import com.pantrixui.android.foundation.token.style.toShape

/**
 * What an alert is telling the user: one of the theme's colour roles, which also decides its icon and how it is
 * announced.
 *
 * The semantic tones, [Info], [Success], [Warning] and [Danger], say how something went, and reach the user as a
 * colour and as an icon, because a colour alone fails whoever cannot see it. [Primary] and [Neutral] say nothing of
 * that, and have no icon of their own: an alert in one of them is a note set apart from the text around it.
 */
public enum class AlertTone {
    /** Something worth knowing that is neither good nor bad. */
    Info,

    /** Something that worked. */
    Success,

    /** Something to look at before it becomes a problem. */
    Warning,

    /** Something that failed. The one tone announced assertively: it interrupts what a screen reader is saying. */
    Danger,

    /** Something the app wants noticed, in the brand's colour, without an icon: a feature to try, an offer. */
    Primary,

    /** A note with no hue of its own, in the theme's grey, without an icon: what does not ask for the eye. */
    Neutral
}

/** How an alert is drawn, so that it can be seen on whatever it stands on. */
public enum class AlertVariant {
    /** The tone's pale fill. The default, and what a page wants. */
    Soft,

    /**
     * An edge in the tone's colour and no fill: for a card or a dialog, whose own fill a pale one would be lost on.
     */
    Outline,

    /** The pale fill with a bar down its leading edge: for alerts one under another, told apart at a glance. */
    Accent
}

/** Where an alert's action stands: under its message, or beside it at the alert's end. */
public enum class AlertActionPlacement {
    /** Under the message, at the end of the text's room. The default, and what a narrow window wants. */
    Under,

    /**
     * At the alert's end, beside the text and in the middle of the alert's height, before the close button: for an
     * alert of a line or two in a wide window, which a row of its own under the message would make twice as tall.
     * The text takes the room the action leaves, and breaks its lines in it; it and its icon stand in the middle of
     * the alert's height too, as the close button does, so that a line lower than the action is level with it.
     */
    End
}

/**
 * A message about what the user is doing, shown beside the thing it is about: the form that was just sent, the row
 * about to be deleted, the one field that needs a second look.
 *
 * It stands in the content, next to that thing, and is as wide as what holds it. It stays until the screen takes it
 * away: what the app has just done, said for a few seconds over the whole screen, is a snackbar.
 *
 * A semantic tone reaches the user three ways, as a colour, as an icon and as the way a screen reader is told,
 * because a colour alone fails whoever cannot see it. A screen reader hears the title and the message as one, and
 * the action and the close button after them.
 *
 * The icon and the close button stand on the text's first line, as a bullet does, however large the type is set.
 * That line is as tall as an icon with one beside it or without, so alerts one under another are as tall as each
 * other.
 * The close button is as large as its cross where it is laid out, so the alert is no taller for it, and its touch
 * target reaches past it into the room around.
 *
 * @param message what happened, or what to know: a sentence or two.
 * @param modifier the alert's modifier. The alert fills the width it is given.
 * @param tone what the alert is telling: its colours, its icon and the way it is announced.
 * @param variant how it is drawn: a pale fill, an edge alone, or the fill with a bar.
 * @param title a line above the message, in a heavier type: what it is about, in a few words.
 * @param icon the mark before the text: the tone's own unless another is given, and none when null. A primary and
 *   a neutral alert have none of their own. It is never read out: the message says what it stands for.
 * @param action what the user can do about it, under the message at the end unless [actionPlacement] puts it beside
 *   the text: one or two small buttons. A text button's own colour is the brand's:
 *   `PantrixTheme.colors.warning.buttonColors(ButtonVariant.Text)` draws it in the tone's, which reads on the tone's
 *   fill. A button there takes the room it is drawn in: the room a finger needs around it reaches into the alert's
 *   padding, and the alert is no taller for it.
 * @param onDismiss called when the close button is pressed, or a screen reader's dismiss action is used. Null leaves
 *   the button out. The alert stays until the caller stops showing it.
 * @param announce whether a screen reader is told when the alert appears or changes: assertively for
 *   [AlertTone.Danger], politely for the rest. Turn it off for an alert that was there before the user came, as a
 *   note that a record cannot be changed: a screen reader gets to it in its own time.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets
 *   change.
 * @param colors this alert's own colours, where they are not its tone's: the ones set here, with the tone's for the
 *   rest.
 * @param textStyle the type the message is set in, and the title in its bold: the theme's `body` unless given. A
 *   colour in it is not the text's, which is the alert's.
 * @param actionPlacement where [action] stands: under the message, or beside the text at the alert's end, where a
 *   wide window keeps the alert to the height of its text. A screen chooses it by the window: under, in a narrow one.
 * @param tagKey the alert's automation key: the alert is `Alert_<tagKey>` and its close button
 *   `AlertClose_<tagKey>`. A dismissal is reported as an `Alert` event, `dismiss`, with the tone and the variant and
 *   never the message.
 */
@PantrixComponent(
    name = "Alert",
    category = "container",
    description = "A message about what the user is doing, beside the thing it is about: six tones, three ways of " +
        "drawing it, an action and a close button.",
    keywords = ["callout", "inline message", "notice", "message bar", "inline notification", "warning"]
)
@PantrixExample(
    title = "What went wrong with the form",
    code = """
if (error != null) {
    PantrixAlert(message = error, tone = AlertTone.Danger, tagKey = "form_error")
}
"""
)
@PantrixExample(
    title = "A standing note inside a card",
    code = """
PantrixAlert(
    message = stringResource(R.string.archived_records_cannot_be_edited),
    variant = AlertVariant.Outline,
    title = stringResource(R.string.read_only),
    announce = false,
    tagKey = "read_only"
)
"""
)
@PantrixExample(
    title = "A warning with an action, which the user can close",
    code = """
if (showStorageWarning) {
    PantrixAlert(
        message = stringResource(R.string.storage_almost_full),
        tone = AlertTone.Warning,
        variant = AlertVariant.Accent,
        action = {
            PantrixButton(
                text = stringResource(R.string.manage_storage),
                onClick = onManageStorage,
                variant = ButtonVariant.Text,
                size = ButtonSize.Small,
                colors = PantrixTheme.colors.warning.buttonColors(ButtonVariant.Text)
            )
        },
        onDismiss = { showStorageWarning = false },
        tagKey = "storage"
    )
}
"""
)
@Composable
public fun PantrixAlert(
    message: String,
    modifier: Modifier = Modifier,
    tone: AlertTone = AlertTone.Info,
    variant: AlertVariant = AlertVariant.Soft,
    title: String? = null,
    icon: ImageVector? = tone.icon(),
    action: (@Composable RowScope.() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    announce: Boolean = true,
    style: AlertStyle? = null,
    colors: AlertColors? = null,
    textStyle: TextStyle = PantrixTheme.typography.body,
    actionPlacement: AlertActionPlacement = AlertActionPlacement.Under,
    tagKey: String? = null
) {
    PantrixAlert(
        message = AnnotatedString(message),
        modifier = modifier,
        tone = tone,
        variant = variant,
        title = title,
        icon = icon,
        action = action,
        onDismiss = onDismiss,
        announce = announce,
        style = style,
        colors = colors,
        tagKey = tagKey,
        textStyle = textStyle,
        actionPlacement = actionPlacement
    )
}

/**
 * [PantrixAlert] for a message with more in it than words: a value set as code, a word set in bold, a link to the page
 * that says more. It is drawn, announced and reported as the other form is; a screen reader hears the message's
 * words with the title, and reaches each link on its own, as it reaches the action.
 *
 * A link that carries no styles of its own is drawn as a link in the alert: underlined, in what the alert writes in,
 * so that it reads on the tone's fill. One that carries its own keeps them.
 *
 * ```
 * PantrixAlert(
 *     message = buildAnnotatedString {
 *         append("Put the token in ")
 *         withStyle(SpanStyle(fontFamily = FontFamily.Monospace)) { append("gradle.properties") }
 *         append(", never in the project. ")
 *         withLink(LinkAnnotation.Url(tokensHelpUrl)) { append("How to make one") }
 *     },
 *     tone = AlertTone.Warning,
 *     tagKey = "token"
 * )
 * ```
 *
 * @param message what happened, or what to know, with its spans and links.
 * @param modifier the alert's modifier. The alert fills the width it is given.
 * @param tone what the alert is telling: its colours, its icon and the way it is announced.
 * @param variant how it is drawn: a pale fill, an edge alone, or the fill with a bar.
 * @param title a line above the message, in a heavier type: what it is about, in a few words.
 * @param icon the mark before the text: the tone's own unless another is given, and none when null.
 * @param action what the user can do about it, under the message at the end unless [actionPlacement] puts it beside
 *   the text: one or two small buttons.
 * @param onDismiss called when the close button is pressed, or a screen reader's dismiss action is used. Null leaves
 *   the button out.
 * @param announce whether a screen reader is told when the alert appears or changes.
 * @param style this call's own style: over every enclosing one and under the density.
 * @param colors this alert's own colours, where they are not its tone's.
 * @param textStyle the type the message is set in, and the title in its bold: the theme's `body` unless given. A
 *   colour in it is not the text's, which is the alert's.
 * @param actionPlacement where [action] stands: under the message, or beside the text at the alert's end.
 * @param tagKey the alert's automation key: the alert is `Alert_<tagKey>` and its close button `AlertClose_<tagKey>`.
 */
@Composable
public fun PantrixAlert(
    message: AnnotatedString,
    modifier: Modifier = Modifier,
    tone: AlertTone = AlertTone.Info,
    variant: AlertVariant = AlertVariant.Soft,
    title: String? = null,
    icon: ImageVector? = tone.icon(),
    action: (@Composable RowScope.() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    announce: Boolean = true,
    style: AlertStyle? = null,
    colors: AlertColors? = null,
    textStyle: TextStyle = PantrixTheme.typography.body,
    actionPlacement: AlertActionPlacement = AlertActionPlacement.Under,
    tagKey: String? = null
) {
    val resolved = PantrixTheme.style(AlertStyle, style)
    val own = colors.orToneOf(tone, variant)
    val shape = resolved.shape.toShape()
    val tag = rememberPantrixTestTag("Alert", tagKey = tagKey)
    val closeTag = rememberPantrixTestTag("AlertClose", tagKey = tagKey)
    val dismiss = onDismiss?.let { rememberAlertDismiss(it, tone, variant, tag) }
    // The bar is drawn over the alert's start, so what the alert holds starts after it.
    val bar = if (variant == AlertVariant.Accent) resolved.accentWidth else 0.dp
    // The text's colour is the alert's, read against its fill; the type given brings its shape alone.
    val type = textStyle.copy(color = Color.Unspecified)
    val iconSize = resolved.iconSize.takeOrElse { PantrixTheme.style(IconStyle).size }.toDp()
    val beside = action.takeIf { actionPlacement == AlertActionPlacement.End }
    Row(
        modifier = modifier
            .pantrixTestTag(tag)
            .checkContrast("Alert") {
                listOf(
                    ContrastPair("content on container", own.content, own.container, ContrastNeed.Text),
                    ContrastPair("accent on container", own.accent, own.container, ContrastNeed.Mark)
                )
            }
            .background(own.container, shape)
            .alertLine(variant, own, resolved, shape)
            .alertSemantics(announce, assertive = tone == AlertTone.Danger, dismiss)
            .padding(
                horizontal = resolved.horizontalPadding.takeOrElse { resolved.padding },
                vertical = resolved.verticalPadding.takeOrElse { resolved.padding }
            )
            .padding(start = bar),
        horizontalArrangement = Arrangement.spacedBy(resolved.contentGap),
        verticalAlignment = if (beside != null) Alignment.CenterVertically else Alignment.Top
    ) {
        val mark: @Composable RowScope.() -> Unit = {
            if (icon != null) {
                OnTheFirstLine(type) {
                    PantrixIcon(imageVector = icon, contentDescription = null, size = iconSize, tint = own.accent)
                }
            }
        }
        // What stands on no fill is drawn as it is anywhere on what the alert stands on.
        ProvidePantrixContentColor(own.content.takeOrElse { LocalPantrixContentColor.current }) {
            if (beside == null) {
                mark()
                // The text takes the room the marks leave: with it the alert is as wide as what holds it.
                AlertText(message, title, own.title, action, type, iconSize, Modifier.weight(1f).alignByBaseline())
                if (dismiss != null) OnTheFirstLine(type) { CloseButton(tag = closeTag, onClick = dismiss) }
            } else {
                // The text and its icon stand in the middle of the alert's height, as the action and the cross do.
                Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(resolved.contentGap)) {
                    mark()
                    AlertText(message, title, own.title, null, type, iconSize, Modifier.weight(1f).alignByBaseline())
                }
                Actions(Modifier, beside)
                if (dismiss != null) CloseButton(tag = closeTag, onClick = dismiss)
            }
        }
    }
}

/**
 * The title, the message and the actions, one under another, in the room the icon and the close button leave. They
 * are written in the colour the alert gives what it holds, as anything in the action is, the title in [titleColor]
 * where it has one, and in [type]: the title in its bold.
 */
@Composable
private fun AlertText(
    message: AnnotatedString,
    title: String?,
    titleColor: Color,
    action: (@Composable RowScope.() -> Unit)?,
    type: TextStyle,
    iconSize: Dp,
    modifier: Modifier
) {
    val spacing = PantrixTheme.spacing
    // What the text is written in: an outlined alert on the page gives no colour, and its text takes the theme's.
    val writing = LocalPantrixContentColor.current.takeOrElse { PantrixTheme.colors.textPrimary }
    val linkStyles = pantrixTextLinkStyles(color = writing)
    val text = remember(message, linkStyles) { message.withLinkStyles(linkStyles) }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
        AsTallAsAnIcon(iconSize) {
            if (title != null) {
                PantrixText(text = title, style = type.copy(fontWeight = FontWeight.Bold), color = titleColor)
            } else {
                PantrixText(text = text, style = type)
            }
        }
        if (title != null) PantrixText(text = text, style = type)
        if (action != null) Actions(Modifier.align(Alignment.End).padding(top = spacing.xs), action)
    }
}

/** This text with [styles] on each of its links that carries none of its own. */
private fun AnnotatedString.withLinkStyles(styles: TextLinkStyles): AnnotatedString {
    if (getLinkAnnotations(0, length).none { it.item.styles == null }) return this
    return mapAnnotations { range ->
        val styled = when (val link = range.item) {
            is LinkAnnotation.Url -> link.takeIf { it.styles != null } ?: link.copy(styles = styles)
            is LinkAnnotation.Clickable -> link.takeIf { it.styles != null } ?: link.copy(styles = styles)
            else -> null
        }
        if (styled == null) range else AnnotatedString.Range(styled, range.start, range.end, range.tag)
    }
}

/**
 * The actions, in a row where [modifier] places it: under the text at its end, or beside the text at the alert's end.
 *
 * What is in the row takes the room it is drawn in and no more. A small button is lower than the room a finger
 * needs, and keeping that room in the layout left more under the actions than the alert has anywhere else. The
 * room is still there for a finger: a press is matched by the theme's touch target, which reaches from the button
 * into the alert's padding, where nothing else takes a press.
 */
@Composable
private fun Actions(modifier: Modifier, action: @Composable RowScope.() -> Unit) {
    val spacing = PantrixTheme.spacing
    val platform = PantrixTheme.platform
    val asDrawn = remember(platform) { platform.copy(minTouchTarget = 0.dp) }
    CompositionLocalProvider(LocalPantrixPlatform provides asDrawn) {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            content = action
        )
    }
}

/**
 * The text's first line, in the room an icon of [iconSize] takes whether or not one stands beside it: an alert without
 * an icon is as tall as one with, so that alerts one under another are as tall as each other.
 */
@Composable
private fun AsTallAsAnIcon(iconSize: Dp, content: @Composable () -> Unit) {
    Box(contentAlignment = Alignment.CenterStart) {
        Spacer(Modifier.height(iconSize))
        content()
    }
}

/**
 * A mark beside the text, on the text's first line, as a bullet is. A blank line of the text's [type] stands in the
 * mark's place and carries the baseline, with the mark in its middle, so the type itself says where the line is, in
 * any font and at any text size.
 */
@Composable
private fun RowScope.OnTheFirstLine(type: TextStyle, content: @Composable () -> Unit) {
    Box(modifier = Modifier.alignByBaseline(), contentAlignment = Alignment.Center) {
        // Nothing to read, and nothing to add to what the alert says.
        PantrixText(text = " ", modifier = Modifier.clearAndSetSemantics { }, style = type)
        content()
    }
}

/**
 * The button that closes the alert, in the colour of what the alert holds. It is laid out as its cross alone, so that
 * the cross lines up with the alert's padding as a text would, and the alert is no taller for the button.
 */
@Composable
private fun CloseButton(
    tag: String?,
    onClick: () -> Unit
) {
    val tint = LocalPantrixContentColor.current.takeOrElse { PantrixTheme.colors.onSurface }
    IconOnlyButton(
        imageVector = PantrixIcons.Close,
        contentDescription = PantrixTheme.strings.close,
        onClick = onClick,
        modifier = Modifier.laidOutAsItsIcon(
            PantrixTheme.style(IconButtonStyle).forSize(CloseButtonSize).iconSize.toDp()
        ),
        variant = ButtonVariant.Text,
        size = CloseButtonSize,
        enabled = true,
        shape = PantrixTheme.shapes.full,
        colors = ButtonColors(container = Color.Transparent, content = tint),
        // The alert's own name for it: a press is reported under it, as automation finds the button by it.
        tag = tag,
        touchTarget = PantrixTheme.platform.minTouchTarget,
        interactionSource = null,
        insetRing = false,
        style = PantrixTheme.style(IconButtonStyle)
    )
}

/** What a dismissal does: it tells the theme's analytics, with the tone and the variant, and then the caller. */
@Composable
private fun rememberAlertDismiss(
    onDismiss: () -> Unit,
    tone: AlertTone,
    variant: AlertVariant,
    tag: String?
): () -> Unit {
    val analytics = PantrixTheme.analytics
    val screen = LocalTestScope.current
    val current by rememberUpdatedState(onDismiss)
    return remember(analytics, screen, tone, variant, tag) {
        {
            analytics.track(
                PantrixUiEvent(
                    component = "Alert",
                    action = "dismiss",
                    testTag = tag,
                    screen = screen,
                    props = mapOf("tone" to tone.name, "variant" to variant.name)
                )
            )
            current()
        }
    }
}

/**
 * One node for a screen reader, which hears the title and the message together. It is told when the alert appears
 * where [announce] is set, and can dismiss an alert that has a close button without finding the button.
 */
private fun Modifier.alertSemantics(
    announce: Boolean,
    assertive: Boolean,
    onDismiss: (() -> Unit)?
): Modifier = semantics(mergeDescendants = true) {
    if (announce) liveRegion = if (assertive) LiveRegionMode.Assertive else LiveRegionMode.Polite
    if (onDismiss != null) {
        dismiss {
            onDismiss()
            true
        }
    }
}

/**
 * The lines an alert draws in [colors]: the bar of [AlertVariant.Accent] down its leading edge in the accent, and an
 * edge all the way round where it has a border colour, as an outlined alert always has.
 */
private fun Modifier.alertLine(
    variant: AlertVariant,
    colors: AlertColors,
    style: AlertStyle,
    shape: Shape
): Modifier {
    val bar = if (variant == AlertVariant.Accent) leadingBar(colors.accent, style.accentWidth, shape) else this
    return if (colors.border.isSpecified) bar.edge(style.borderWidth, colors.border, shape) else bar
}

/**
 * The bar down an alert's leading edge: the left in a left-to-right layout, the right the other way. It is drawn and
 * not laid out, so it is as tall as the alert however tall the text makes it, and inside the alert's [shape], so a
 * round corner cuts it as it cuts the fill.
 */
private fun Modifier.leadingBar(
    color: Color,
    width: Dp,
    shape: Shape
): Modifier = drawWithCache {
    val bar = width.toPx()
    val inside = Path().apply { addOutline(shape.createOutline(size, layoutDirection, this@drawWithCache)) }
    val left = if (layoutDirection == LayoutDirection.Ltr) 0f else size.width - bar
    onDrawBehind {
        clipPath(inside) { drawRect(color, topLeft = Offset(left, 0f), size = Size(bar, size.height)) }
    }
}

/** The tone's own icon; a primary and a neutral alert have none. */
private fun AlertTone.icon(): ImageVector? = when (this) {
    AlertTone.Info -> PantrixIcons.Info
    AlertTone.Success -> PantrixIcons.Success
    AlertTone.Warning -> PantrixIcons.Warning
    AlertTone.Danger -> PantrixIcons.Error
    AlertTone.Primary, AlertTone.Neutral -> null
}

/** The close button's size: the icon button's small one, a 16dp cross. */
private val CloseButtonSize = ButtonSize.Small
