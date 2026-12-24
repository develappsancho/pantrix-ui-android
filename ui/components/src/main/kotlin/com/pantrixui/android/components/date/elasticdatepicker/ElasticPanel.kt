package com.pantrixui.android.components.date.elasticdatepicker

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import com.pantrixui.android.components.date.common.DatePickerPresentation
import com.pantrixui.android.components.date.common.shownAs
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonStyle
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.LabelledButton
import com.pantrixui.android.components.elements.button.colors
import com.pantrixui.android.components.elements.button.forSize
import com.pantrixui.android.components.elements.button.labelStyle
import com.pantrixui.android.components.elements.iconbutton.IconOnlyButton
import com.pantrixui.android.components.elements.iconbutton.asIconButtonStyle
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.components.overlay.dialog.PantrixDialog
import com.pantrixui.android.components.overlay.popover.PantrixPopover
import com.pantrixui.android.components.overlay.popover.PopoverAlignment
import com.pantrixui.android.components.overlay.popover.PopoverSide
import com.pantrixui.android.components.overlay.popover.PopoverStyle
import com.pantrixui.android.components.overlay.sheet.PantrixSheet
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.style.ProvidePantrixStyles
import com.pantrixui.android.foundation.token.style.toShape

/**
 * A part of the picker, [anchor], and the panel [panel] it opens: in a popover beside it, a sheet or a dialog, as the
 * picker's `presentation` asks, with no title over it. A screen reader still announces the name of a sheet and a
 * dialog as it appears ([panelName]). A press outside it, Escape and back close it; an edit made in it still waits. A
 * press outside a popover goes on to what it lands on, as a press outside Elastic UI's does: on the field it does what
 * it presses first ([FieldPresses]). A sheet and a dialog have a scrim, and a press on it closes them alone. An
 * adaptive picker's panel is a sheet in a narrow window and a popover in a wider one, chosen as it opens. The part
 * stands in the popover's place whatever its panel opens in, and keeps its state from one opening to the next.
 *
 * A panel is set close, as Elastic UI's are: its controls a step lower than a form's ([PanelControls]), the theme's
 * `sm` between its parts and, in a popover and a dialog, inside its edge. A popover and a dialog are [width] wide where
 * that is specified; otherwise a popover is as wide as what it holds asks and a dialog as wide as its [style] at the
 * widest. A sheet's content spans the sheet. A panel whose tabs are of several heights says how tall the [tallest] is:
 * its popover opens where that one has its room, and stays on that side from tab to tab.
 */
@Composable
internal fun ElasticPanel(
    model: ElasticModel,
    acts: ElasticActs,
    panel: ElasticOpen,
    style: PopoverStyle,
    anchor: @Composable () -> Unit,
    width: Dp = Dp.Unspecified,
    tallest: Dp = Dp.Unspecified,
    content: @Composable ColumnScope.() -> Unit
) {
    val visible = model.open == panel
    val key = model.derived(panel.key)
    val gap = PantrixTheme.spacing.sm
    val shown = model.options.presentation.shownAs(visible)
    PantrixPopover(
        visible = visible && shown == DatePickerPresentation.Popover,
        onDismissRequest = { acts.presses.dismiss(panel) },
        anchor = anchor,
        modifier = Modifier,
        side = PopoverSide.Bottom,
        alignment = PopoverAlignment.Start,
        title = null,
        dismissible = true,
        style = style,
        colors = null,
        tagKey = key,
        passesPresses = true,
        padding = gap,
        tallest = tallest
    ) {
        PanelControls {
            Column(
                modifier = Modifier.thenIf(condition = width.isSpecified) { width(width) },
                verticalArrangement = Arrangement.spacedBy(gap),
                content = content
            )
        }
    }
    when (shown) {
        DatePickerPresentation.Popover, DatePickerPresentation.Adaptive -> {
            // The popover is above, around the part; an adaptive picker has been told which of the others it is.
        }

        DatePickerPresentation.Sheet -> {
            PantrixSheet(
                visible = visible,
                onDismissRequest = { acts.open(null) },
                title = null,
                tagKey = key,
                paneTitle = panelName(model, panel)
            ) {
                // The content spans the sheet's width: a form's padding is its own, as a sheet's title would have.
                PanelControls {
                    Column(
                        modifier = Modifier.padding(horizontal = PantrixTheme.spacing.lg),
                        verticalArrangement = Arrangement.spacedBy(gap),
                        content = content
                    )
                }
            }
        }

        DatePickerPresentation.Dialog -> {
            // As wide as the popover would be: the panel and the room inside its edge, or the popover's widest. A
            // window narrower than that makes it narrower.
            val across = if (width.isSpecified) width + gap * 2 else style.maxWidth
            PanelDialog(visible, key, panelName(model, panel), across, onDismissRequest = { acts.open(null) }, content)
        }
    }
}

/** A panel in a dialog [width] wide, with nothing over what it holds, and named [name] to a screen reader. */
@Composable
private fun PanelDialog(
    visible: Boolean,
    key: String?,
    name: String,
    width: Dp,
    onDismissRequest: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val gap = PantrixTheme.spacing.sm
    PantrixDialog(
        visible = visible,
        onDismissRequest = onDismissRequest,
        title = null,
        actions = null,
        modifier = Modifier.width(width),
        message = null,
        icon = null,
        dismissible = true,
        style = null,
        colors = null,
        tagKey = key,
        padding = gap,
        paneTitle = name
    ) {
        PanelControls { Column(verticalArrangement = Arrangement.spacedBy(gap), content = content) }
    }
}

/**
 * What a screen reader announces as a sheet or a dialog of [panel] appears, with no title on show: the part it sets,
 * "Start date" or "End date", or the quick menu's own, "Quick select", or "Auto refresh" where that is all it holds.
 */
@Composable
private fun panelName(
    model: ElasticModel,
    panel: ElasticOpen
): String {
    val strings = PantrixTheme.strings
    val refreshAlone = model.options.layout == ElasticDatePickerLayout.AutoRefreshOnly
    return when (panel) {
        ElasticOpen.Start -> strings.startDate
        ElasticOpen.End -> strings.endDate
        ElasticOpen.QuickMenu -> if (refreshAlone) strings.autoRefresh else strings.quickSelect
    }
}

/**
 * [content] with the controls of a panel a step lower than a form's, as Elastic UI's panels have its compressed ones: a
 * text field, a select's box and a tab 40dp tall, 8 under a form's, with the room inside a field and beside its icons
 * made as much smaller. A tab is laid out no taller, and Compose takes a touch beside it within Android's touch target.
 * The density scales them as it does the rest.
 */
@Composable
private fun PanelControls(content: @Composable () -> Unit) {
    ProvidePantrixStyles(PANEL_CONTROLS, content)
}

/**
 * A button of a panel, Apply and Now's button: as tall as the panel's text fields, the largest of the button sizes that
 * is no taller, and laid out with no touch target of its own around it, as the panel's tabs are.
 */
@Composable
internal fun PanelButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean,
    tagKey: String?,
    variant: ButtonVariant = ButtonVariant.Soft,
    fullWidth: Boolean = false
) {
    val style = PantrixTheme.style(ButtonStyle)
    LabelledButton(
        text = text,
        onClick = onClick,
        modifier = Modifier,
        variant = variant,
        size = panelButtonSize(),
        enabled = enabled,
        loading = false,
        fullWidth = fullWidth,
        leadingIcon = null,
        trailingIcon = null,
        style = style,
        shape = style.shape.toShape(),
        colors = variant.colors(),
        contentDescription = null,
        form = null,
        tag = rememberPantrixTestTag("Button", tagKey = tagKey),
        touchTarget = 0.dp,
        interactionSource = null
    )
}

/**
 * A panel's button of an icon alone, named [name] for a screen reader: a square as tall as the panel's text fields, in
 * the place of a [PanelButton] that has no room for its words. It keeps that button's test tag.
 */
@Composable
internal fun PanelIconButton(
    icon: ImageVector,
    name: String,
    onClick: () -> Unit,
    enabled: Boolean,
    tagKey: String?,
    variant: ButtonVariant = ButtonVariant.Soft
) {
    val style = PantrixTheme.style(ButtonStyle)
    IconOnlyButton(
        imageVector = icon,
        contentDescription = name,
        onClick = onClick,
        modifier = Modifier,
        variant = variant,
        size = panelButtonSize(),
        enabled = enabled,
        shape = style.shape.toShape(),
        colors = variant.colors(),
        tag = rememberPantrixTestTag("Button", tagKey = tagKey),
        touchTarget = 0.dp,
        interactionSource = null,
        insetRing = false,
        style = style.asIconButtonStyle()
    )
}

/** The size of a panel's buttons: the largest of the button sizes that is no taller than the panel's text fields. */
@Composable
@ReadOnlyComposable
private fun panelButtonSize(): ButtonSize {
    val style = PantrixTheme.style(ButtonStyle)
    val field = PantrixTheme.style(TextFieldStyle).height
    return ButtonSize.entries.lastOrNull { style.forSize(it).height <= field } ?: ButtonSize.ExtraSmall
}

/** How wide a [PanelButton] of [text] is, in pixels: its words in its size's type, and its room at either end. */
@Composable
internal fun panelButtonWidth(text: String): Int {
    val size = panelButtonSize()
    val padding = PantrixTheme.style(ButtonStyle).forSize(size).horizontalPadding
    val type = size.labelStyle()
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    return remember(text, padding, type, measurer, density) {
        val words = measurer.measure(text, type, maxLines = 1, density = density).size.width
        words + with(density) { padding.roundToPx() } * 2
    }
}

/** A row of a panel's list, a time of the day: 8 under Android's touch target, as the panel's controls are. */
@Composable
@ReadOnlyComposable
internal fun panelRow(): Dp = PantrixTheme.platform.minTouchTarget - PANEL_STEP

/** How much lower a panel's controls are than a form's. */
private val PANEL_STEP = 8.dp

/** A panel's key among the picker's parts: `quick_menu`, `start`, `end`. */
private val ElasticOpen.key: String
    get() = when (this) {
        ElasticOpen.QuickMenu -> "quick_menu"
        ElasticOpen.Start -> ElasticEnd.Start.key
        ElasticOpen.End -> ElasticEnd.End.key
    }
