package com.pantrixui.android.components.overlay.dialog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.common.WrittenOn
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.components.overlay.common.bodyScroll
import com.pantrixui.android.components.overlay.modal.ModalHost
import com.pantrixui.android.components.overlay.modal.ModalPlacement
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
import com.pantrixui.android.foundation.token.iconsize.toDp
import com.pantrixui.android.foundation.token.shadow.ShadowSpec
import com.pantrixui.android.foundation.token.shadow.toShadow
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.shape.takeOrElse
import com.pantrixui.android.foundation.token.style.toShape
import com.pantrixui.android.foundation.token.typography.ProvidePantrixTextStyle

/**
 * A decision or a message that stops the app until the user deals with it.
 *
 * The dialog sits in the middle of the window, above a scrim, and is modal: nothing behind it takes a click, Tab never
 * leaves it, and TalkBack stays inside it. It is shown while [visible] is true and enters and leaves with the theme's
 * motion; it never hides itself. Back, Escape and a click on the scrim call [onDismissRequest] unless [dismissible] is
 * false. The actions the caller puts in [actions] call only their own `onClick`: an action that ends the dialog sets
 * [visible] to false there.
 *
 * A keyboard user starts on the first control, usually the first action, so put the safe choice first: "Cancel" before
 * "Delete". The title is announced when the dialog appears and is its heading. A dialog without one, a [title] that is
 * null or blank, has nothing in its place: what it holds starts at the top.
 *
 * **Close it to see it leave.** A dialog that has closed composes nothing, so leaving it in the tree with
 * `visible = false` is free, and it leaves with the theme's motion. An open one that is taken out of the composition
 * is gone without it, and that is all it costs: its window closes with it.
 *
 * Its corners, its widths and its shadow are its style's ([DialogStyle]). A dialog of a title, a message and actions is
 * as wide as its widest part, between the style's two widths: a short question is narrow, and a long message wraps at
 * the widest. A dialog that holds [content] is as wide as it may be, so that a field or a list in it has room.
 *
 * @param visible whether the dialog is shown. It enters and leaves with the theme's motion.
 * @param onDismissRequest called for back, Escape and a click on the scrim while [dismissible]. The dialog stays until
 *   [visible] is false.
 * @param actions end-aligned buttons, which wrap onto another line when they do not fit. They keep their own test
 *   tags.
 * @param modifier applied to the dialog itself. The margin it keeps to the window is no part of it.
 * @param title what the dialog is about, as a short question or statement: "Delete this file?". Null or blank for
 *   none: no line is kept for it, and a screen reader announces no name when the dialog appears.
 * @param message the explanation under the title. It scrolls with [content] when the window is short.
 * @param icon a decorative icon above the title, which then centres.
 * @param dismissible whether back, Escape and a click on the scrim ask to close. Turn it off only when the user must
 *   choose one of [actions].
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets change.
 * @param colors this call's own colours. Only the ones it sets change; the rest stay the theme's.
 * @param tagKey a locale-independent key for automation: the dialog's tag is `Dialog_<tagKey>`, on the dialog as it
 *   is drawn.
 * @param content anything else the dialog holds, under the message: a form field, a list of choices. A text in it
 *   that is given no style is set in the theme's `body`, as the message is.
 */
@PantrixComponent(
    name = "Dialog",
    category = "overlay",
    description = "A modal decision or message over the app: a title, a message or content, and actions; focus " +
        "stays inside until it closes.",
    keywords = ["modal", "alert dialog", "confirmation", "popup", "prompt", "confirm"]
)
@PantrixExample(
    title = "Confirm a destructive action",
    code = """
PantrixDialog(
    visible = confirmDelete,
    onDismissRequest = { confirmDelete = false },
    title = stringResource(R.string.delete_file_title),
    message = stringResource(R.string.delete_file_message),
    actions = {
        PantrixButton(
            text = stringResource(R.string.cancel),
            onClick = { confirmDelete = false },
            variant = ButtonVariant.Text,
            tagKey = "cancel"
        )
        PantrixButton(
            text = stringResource(R.string.delete),
            onClick = onDelete,
            variant = ButtonVariant.Destructive,
            tagKey = "delete"
        )
    },
    tagKey = "delete_file"
)
"""
)
@PantrixExample(
    title = "A form in a dialog",
    code = """
PantrixDialog(
    visible = renaming,
    onDismissRequest = { renaming = false },
    title = stringResource(R.string.rename_file),
    actions = {
        PantrixButton(
            text = stringResource(R.string.cancel),
            onClick = { renaming = false },
            variant = ButtonVariant.Text,
            tagKey = "cancel"
        )
        PantrixButton(text = stringResource(R.string.rename), onClick = onRename, tagKey = "rename")
    },
    tagKey = "rename_file"
) {
    PantrixTextField(state = name, label = stringResource(R.string.file_name), tagKey = "file_name")
}
"""
)
@Composable
public fun PantrixDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    actions: @Composable RowScope.() -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    message: String? = null,
    icon: ImageVector? = null,
    dismissible: Boolean = true,
    style: DialogStyle? = null,
    colors: DialogColors? = null,
    tagKey: String? = null,
    content: (@Composable ColumnScope.() -> Unit)? = null
) {
    PantrixDialog(
        visible = visible,
        onDismissRequest = onDismissRequest,
        title = title,
        actions = actions,
        modifier = modifier,
        message = message,
        icon = icon,
        dismissible = dismissible,
        style = style,
        colors = colors,
        tagKey = tagKey,
        padding = PantrixTheme.spacing.xl,
        paneTitle = title,
        content = content
    )
}

/**
 * [PantrixDialog], with no line of [actions] where they are null, [padding] inside its edge, and [paneTitle] the name a
 * screen reader announces when it appears, which needs no [title] on show: what a control lays out in a dialog of its
 * own, its own buttons in what it holds, as a date picker's panel does.
 */
@Composable
internal fun PantrixDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String?,
    actions: (@Composable RowScope.() -> Unit)?,
    modifier: Modifier,
    message: String?,
    icon: ImageVector?,
    dismissible: Boolean,
    style: DialogStyle?,
    colors: DialogColors?,
    tagKey: String?,
    padding: Dp,
    paneTitle: String?,
    content: (@Composable ColumnScope.() -> Unit)?
) {
    val resolved = PantrixTheme.style(DialogStyle, style)
    val paint = colors.orTheme()
    val analytics = PantrixTheme.analytics
    val tag = rememberPantrixTestTag("Dialog", tagKey = tagKey)
    val screen = LocalTestScope.current

    LaunchedEffect(visible) {
        if (visible) {
            analytics.track(PantrixUiEvent(component = "Dialog", action = "open", testTag = tag, screen = screen))
        }
    }
    ModalHost(
        visible = visible,
        onDismissRequest = { dismissal ->
            analytics.track(
                PantrixUiEvent(
                    component = "Dialog",
                    action = "dismiss",
                    testTag = tag,
                    screen = screen,
                    props = mapOf("via" to dismissal.name.lowercase())
                )
            )
            onDismissRequest()
        },
        scrimColor = paint.scrim,
        placement = ModalPlacement.Center,
        margin = PaddingValues(resolved.margin),
        dismissOnScrimClick = dismissible,
        dismissOnBack = dismissible,
        paneTitle = paneTitle?.takeIf { it.isNotBlank() },
        modifier = modifier
            .pantrixTestTag(tag)
            .checkName("Dialog", paneTitle ?: title)
            .checkContrast("Dialog") {
                listOfNotNull(
                    ContrastPair("title on container", paint.title, paint.container, ContrastNeed.Text)
                        .takeIf { title != null },
                    ContrastPair("message on container", paint.message, paint.container, ContrastNeed.Text)
                        .takeIf { message != null },
                    ContrastPair("icon on container", paint.icon, paint.container, ContrastNeed.Mark)
                        .takeIf { icon != null && !resolved.iconContainerSize.isSpecified },
                    ContrastPair("icon on its tile", paint.icon, paint.iconContainer, ContrastNeed.Mark)
                        .takeIf { icon != null && resolved.iconContainerSize.isSpecified }
                )
            }
    ) {
        DialogCard(
            title = title,
            message = message,
            icon = icon,
            style = resolved,
            colors = paint,
            actions = actions,
            padding = padding,
            content = content
        )
    }
}

/**
 * The dialog itself, without the window it is shown in: the surface, and on it, [padding] inside its edge, the icon,
 * the title, the body and the actions, where each is given: a [title] that is null or blank, and [actions] that are
 * null, leave no room of theirs. Only the body scrolls, so the title and the actions stay in view in a short window.
 *
 * The card is as wide as its widest part: the title, the message or the line of actions, each laid out as wide as it
 * is by itself, between the style's two widths. Nothing is asked how wide it would be before it is measured, so an
 * action may be any composable. A card that holds [content] is as wide as it may be, and the content has that room.
 */
@Composable
internal fun DialogCard(
    title: String?,
    message: String?,
    icon: ImageVector?,
    style: DialogStyle,
    colors: DialogColors,
    actions: (@Composable RowScope.() -> Unit)?,
    padding: Dp = PantrixTheme.spacing.xl,
    content: (@Composable ColumnScope.() -> Unit)?
) {
    val spacing = PantrixTheme.spacing
    val typography = PantrixTheme.typography
    val wide = content != null
    val named = title?.takeIf { it.isNotBlank() }
    PantrixSurface(
        color = colors.container,
        shape = style.shape.toShape(),
        elevation = if (style.shadow == ShadowSpec.Unspecified) style.elevation else 0.dp,
        shadow = style.shadow.toShadow()
    ) {
        Column(Modifier.widthIn(min = style.minWidth, max = style.maxWidth).padding(padding)) {
            // In the middle under an icon unless the style sets the head at the start.
            val middle = icon != null && style.headerAlignment != Alignment.Start
            if (icon != null) {
                DialogIcon(
                    icon = icon,
                    style = style,
                    colors = colors,
                    modifier = Modifier
                        .align(if (middle) Alignment.CenterHorizontally else Alignment.Start)
                        .padding(bottom = spacing.lg)
                )
            }
            if (named != null) DialogTitle(named, middle, colors)
            if (message != null || content != null) {
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        // Under the icon or the title; at the top where there is neither.
                        .thenIf(condition = named != null || icon != null) { padding(top = spacing.lg) }
                        // As wide as the card, so that a drag beside a short line of the content scrolls it too.
                        .thenIf(condition = wide) { fillMaxWidth() }
                        .bodyScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(spacing.lg)
                ) {
                    if (message != null) PantrixText(text = message, style = typography.body, color = colors.message)
                    DialogContent(colors, content)
                }
            }
            if (actions != null) {
                val above = named != null || icon != null || message != null || content != null
                FlowRow(
                    modifier = Modifier.align(Alignment.End).thenIf(condition = above) { padding(top = spacing.xl) },
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm, Alignment.End),
                    verticalArrangement = Arrangement.spacedBy(spacing.sm)
                ) {
                    actions()
                }
            }
        }
    }
}

/** What a dialog holds under its message, where it holds anything, a text of no style in the theme's body. */
@Composable
private fun ColumnScope.DialogContent(
    colors: DialogColors,
    content: (@Composable ColumnScope.() -> Unit)?
) {
    if (content == null) return
    WrittenOn(colors.container, colors.content) {
        ProvidePantrixTextStyle(PantrixTheme.typography.body) { content() }
    }
}

/**
 * The dialog's title, in the [middle] where it stands there: a line of it as the column places it, and the lines of a
 * title that wraps as the text aligns them.
 */
@Composable
private fun ColumnScope.DialogTitle(
    title: String,
    middle: Boolean,
    colors: DialogColors
) {
    PantrixText(
        text = title,
        modifier = if (middle) Modifier.align(Alignment.CenterHorizontally) else Modifier,
        style = PantrixTheme.typography.title,
        color = colors.title,
        textAlign = if (middle) TextAlign.Center else null,
        role = TextRole.Heading(level = TITLE_HEADING_LEVEL)
    )
}

/** The dialog's icon: bare, or in the middle of a tile of its own where the style gives one. */
@Composable
private fun DialogIcon(
    icon: ImageVector,
    style: DialogStyle,
    colors: DialogColors,
    modifier: Modifier
) {
    val drawn = @Composable {
        PantrixIcon(imageVector = icon, contentDescription = null, size = style.iconSize.toDp(), tint = colors.icon)
    }
    if (style.iconContainerSize.isSpecified) {
        Box(
            modifier = modifier
                .size(style.iconContainerSize)
                .background(colors.iconContainer, style.iconShape.takeOrElse { ShapeRole.Medium }.toShape()),
            contentAlignment = Alignment.Center
        ) { drawn() }
    } else {
        Box(modifier = modifier) { drawn() }
    }
}

/** A dialog's title is the heading of what it holds, one level under a page's own. */
private const val TITLE_HEADING_LEVEL = 2
