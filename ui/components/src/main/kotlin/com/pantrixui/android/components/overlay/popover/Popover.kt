package com.pantrixui.android.components.overlay.popover

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.common.WrittenOn
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.components.overlay.anchored.PantrixAnchoredOverlay
import com.pantrixui.android.components.overlay.common.OverlayPresentation
import com.pantrixui.android.components.overlay.common.bodyScroll
import com.pantrixui.android.components.overlay.common.shownAs
import com.pantrixui.android.components.overlay.sheet.PantrixSheet
import com.pantrixui.android.components.overlay.sheet.SheetColors
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.diagnostics.checkName
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.shadow.ShadowSpec
import com.pantrixui.android.foundation.token.shadow.toShadow
import com.pantrixui.android.foundation.token.style.toShape
import com.pantrixui.android.foundation.token.typography.ProvidePantrixTextStyle

/**
 * A layer beside an element, holding more about it than the element itself can show: what a status means, what a
 * field expects, a few controls for one row.
 *
 * It is anchored, not modal: nothing is dimmed, the app stays in view around it, and the popover follows its anchor
 * as the content moves. It sits on [side] of the anchor while the window has room for it there and on the opposite
 * side otherwise, lined up as [alignment] says, and never closer than the style's margin to the edges of the window,
 * its system bars or the keyboard. It is no larger than that room either: what it holds wraps, and scrolls under the
 * title.
 *
 * The popover never hides itself. A press outside it, Escape and back call [onDismissRequest] unless [dismissible] is
 * false, and the caller sets [visible] to false. The first press outside only asks to close: what is under it is not
 * pressed, so a press on the anchor closes the popover and does not open it again. Once it is told to close it is in
 * no one's way: a press while it fades is the app's.
 *
 * Opened by the keyboard it takes the focus: its first control does, or the popover itself where it holds none, and
 * then the arrows, Page Up and Page Down, the space bar, Home and End scroll what it holds. Opened by a touch or a
 * click it leaves the focus where it was, and takes it once the keyboard comes into use. Tab stays inside it, and
 * once it has closed the focus is on the anchor: on the control that opened it. While it is shown the app under it
 * shows no focus, as under a dialog.
 *
 * **Close it to see it leave.** A popover that has closed composes nothing but its anchor, so leaving it in the
 * tree with `visible = false` is free, and it leaves with the theme's motion. An open one that is taken out of the
 * composition is gone without it, and that is all it costs: its layer is a window of its own, and closes with it.
 *
 * Its corners, its widths and its shadow are its style's ([PopoverStyle]).
 *
 * @param visible whether the popover is shown. It enters and leaves with the theme's motion.
 * @param onDismissRequest called for a press outside, Escape, back and an anchor that is scrolled out of view, while
 *   [dismissible]. The popover stays until [visible] is false.
 * @param anchor what the popover is placed beside: the control that opens it, laid out where this is called and as
 *   that place asks. The popover is placed against its layout box, the room of its touch target included.
 * @param modifier applied to the popover itself, inside its layer. Not to the anchor.
 * @param side the side of the anchor the popover prefers. [PopoverSide.Start] and [PopoverSide.End] follow the
 *   layout direction.
 * @param alignment how the popover lines up with the anchor along that side.
 * @param title a heading at the top of the popover, which stays in view while what is under it scrolls, and what a
 *   screen reader announces as the popover appears. Give one to a popover of more than a line.
 * @param dismissible whether a press outside, Escape, back, a screen reader's dismiss action and an anchor scrolled out
 *   of view ask to close. Turn it off only for a popover that something in [content] closes.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets change.
 * @param colors this call's own colours. Only the ones it sets change; the rest stay the theme's.
 * @param presentation how the popover is shown: beside its anchor, by default; as a sheet from the bottom of the
 *   window, the [title] its heading and [content] under it with the popover's own padding at its sides; or the one in
 *   a narrow window and the other in a wider one. Chosen as it opens, it stays until it has closed.
 * @param passesPresses whether a press outside the popover goes on to what it lands on as well as asking to close, as
 *   it does outside a layer of a web page: with several popovers side by side, a filter bar's, one press goes from one
 *   to the next. False keeps the press: the first one outside only closes. Shown as a sheet, a popover passes none: a
 *   sheet is modal.
 * @param tagKey a locale-independent key for automation: the popover's tag is `Popover_<tagKey>`, on the popover as
 *   it is drawn, and on the sheet where it is shown as one.
 * @param content what the popover holds, in a column under the title. A text in it that is given no style is set in the
 *   theme's `body`.
 */
@PantrixComponent(
    name = "Popover",
    category = "overlay",
    description = "A layer beside an element with more about it, closed by a press outside, Escape or back; anchored " +
        "to the element rather than modal.",
    keywords = ["popup", "floating panel", "flyout", "dropdown panel", "overlay", "info panel"]
)
@PantrixExample(
    title = "More about a row, beside the button that asks for it",
    code = """
var open by rememberSaveable { mutableStateOf(false) }
PantrixPopover(
    visible = open,
    onDismissRequest = { open = false },
    anchor = {
        PantrixIconButton(
            imageVector = PantrixIcons.Info,
            contentDescription = stringResource(R.string.details),
            onClick = { open = true },
            tagKey = "details"
        )
    },
    title = stringResource(R.string.delivery),
    tagKey = "delivery"
) {
    PantrixText(text = stringResource(R.string.delivery_window, window))
    PantrixLink(text = stringResource(R.string.track), onClick = onTrack, tagKey = "track")
}
"""
)
@PantrixExample(
    title = "Beside a field, on the end side in a wide window",
    code = """
PantrixPopover(
    visible = help,
    onDismissRequest = { help = false },
    anchor = { PantrixTextField(state = iban, label = stringResource(R.string.iban), tagKey = "iban") },
    side = PopoverSide.End,
    alignment = PopoverAlignment.Start,
    tagKey = "iban_help"
) {
    PantrixText(text = stringResource(R.string.iban_help))
}
"""
)
@Composable
public fun PantrixPopover(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    anchor: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    side: PopoverSide = PopoverSide.Bottom,
    alignment: PopoverAlignment = PopoverAlignment.Center,
    title: String? = null,
    dismissible: Boolean = true,
    style: PopoverStyle? = null,
    colors: PopoverColors? = null,
    presentation: OverlayPresentation = OverlayPresentation.Popover,
    passesPresses: Boolean = false,
    tagKey: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    PantrixPopover(
        visible = visible,
        onDismissRequest = onDismissRequest,
        anchor = anchor,
        modifier = modifier,
        side = side,
        alignment = alignment,
        title = title,
        dismissible = dismissible,
        style = style,
        colors = colors,
        tagKey = tagKey,
        passesPresses = passesPresses,
        padding = Dp.Unspecified,
        presentation = presentation,
        content = content
    )
}

/**
 * [PantrixPopover], with a press outside it that goes on to what it lands on where it [passesPresses]: the popover is
 * asked to close and what is under the press is pressed as well, as a press outside a layer of a web page is. A control
 * that opens several popovers side by side, as a date picker's ends do, takes one press to go from one to the next. The
 * popover still has the keyboard while it is shown. [padding] is the room inside its edge, or the style's where it is
 * unspecified. Shown as a sheet ([presentation]), it passes no press: a sheet is modal. A popover that grows while it
 * is open says how tall it gets, [tallest], and opens on the side that has the room for it.
 */
@Composable
internal fun PantrixPopover(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    anchor: @Composable () -> Unit,
    modifier: Modifier,
    side: PopoverSide,
    alignment: PopoverAlignment,
    title: String?,
    dismissible: Boolean,
    style: PopoverStyle?,
    colors: PopoverColors?,
    tagKey: String?,
    passesPresses: Boolean,
    padding: Dp,
    presentation: OverlayPresentation = OverlayPresentation.Popover,
    tallest: Dp = Dp.Unspecified,
    content: @Composable ColumnScope.() -> Unit
) {
    val resolved = PantrixTheme.style(PopoverStyle, style)
    val paint = colors.orTheme()
    val analytics = PantrixTheme.analytics
    val tag = rememberPantrixTestTag("Popover", tagKey = tagKey)
    val screen = LocalTestScope.current
    val inASheet = presentation.shownAs(visible) == OverlayPresentation.Sheet
    val inside = padding.takeOrElse { resolved.padding.takeOrElse { PantrixTheme.spacing.lg } }
    val dismiss = {
        analytics.track(PantrixUiEvent(component = "Popover", action = "dismiss", testTag = tag, screen = screen))
        onDismissRequest()
    }

    LaunchedEffect(visible) {
        if (visible) {
            analytics.track(PantrixUiEvent(component = "Popover", action = "open", testTag = tag, screen = screen))
        }
    }
    // The anchor stands in the overlay's place whichever way the popover is shown: it keeps its state from one to the
    // other.
    PantrixAnchoredOverlay(
        visible = visible && !inASheet,
        onDismissRequest = dismiss,
        side = side,
        alignment = alignment,
        gap = resolved.gap,
        margin = resolved.margin,
        dismissible = dismissible,
        paneTitle = title,
        passesPresses = passesPresses,
        tallest = tallest,
        modifier = modifier
            .pantrixTestTag(tag)
            .checkedAsAPopover(paint, title),
        anchor = anchor
    ) { scroll ->
        PopoverSurface(
            title = title,
            style = resolved,
            colors = paint,
            scroll = scroll,
            padding = inside,
            content = content
        )
    }
    PantrixSheet(
        visible = visible && inASheet,
        onDismissRequest = dismiss,
        title = title,
        modifier = modifier,
        dismissible = dismissible,
        colors = SheetColors(container = paint.container, title = paint.title, content = paint.content),
        tagKey = tagKey,
        paneTitle = title,
        component = "Popover"
    ) {
        PopoverContent(Modifier.padding(horizontal = inside), content)
    }
}

/**
 * The popover itself, without the layer it is shown in: the surface, and on it, [padding] inside its edge, the title
 * and what the popover holds. Only what it holds scrolls, by [scroll], so the title stays in view in a popover as tall
 * as it may be.
 */
@Composable
internal fun PopoverSurface(
    title: String?,
    style: PopoverStyle,
    colors: PopoverColors,
    scroll: ScrollState = rememberScrollState(),
    padding: Dp = style.padding.takeOrElse { PantrixTheme.spacing.lg },
    content: @Composable ColumnScope.() -> Unit
) {
    val spacing = PantrixTheme.spacing
    PantrixSurface(
        modifier = Modifier.widthIn(min = style.minWidth, max = style.maxWidth).heightIn(max = style.maxHeight),
        color = colors.container,
        shape = style.shape.toShape(),
        border = colors.border,
        elevation = if (style.shadow == ShadowSpec.Unspecified) style.elevation else 0.dp,
        shadow = style.shadow.toShadow()
    ) {
        Column(Modifier.padding(padding)) {
            if (title != null) {
                PantrixText(
                    text = title,
                    modifier = Modifier.padding(bottom = spacing.sm),
                    // As large as what is under it, and told from it by its weight, as an alert's title is.
                    style = PantrixTheme.typography.body.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.title,
                    role = TextRole.Heading(level = TITLE_HEADING_LEVEL)
                )
            }
            // What is left under the title is all the room this column is given, so it scrolls in it.
            WrittenOn(colors.container, colors.content) { PopoverContent(Modifier.bodyScroll(scroll), content) }
        }
    }
}

/** What a popover holds, one thing under another, a text of no style in the theme's body. */
@Composable
private fun PopoverContent(
    modifier: Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        ProvidePantrixTextStyle(PantrixTheme.typography.body) { content() }
    }
}

/** A popover's title is the heading of what it holds, one level under a page's own. */
private const val TITLE_HEADING_LEVEL = 2

/** Tells the theme's diagnostics what a popover is called and read by: its name, and its title on its container. */
private fun Modifier.checkedAsAPopover(
    paint: PopoverColors,
    title: String?
): Modifier = checkName("Popover", title).checkContrast("Popover") {
    listOfNotNull(
        ContrastPair("title on container", paint.title, paint.container, ContrastNeed.Text).takeIf { title != null }
    )
}
