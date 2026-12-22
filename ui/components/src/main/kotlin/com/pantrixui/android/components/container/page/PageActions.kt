package com.pantrixui.android.components.container.page

import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.pantrixui.android.components.container.common.FoldEntry
import com.pantrixui.android.components.container.common.FoldingRow
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonStyle
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.LabelledButton
import com.pantrixui.android.components.elements.button.colors
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.iconbutton.IconOnlyButton
import com.pantrixui.android.components.elements.iconbutton.asIconButtonStyle
import com.pantrixui.android.components.elements.selection.rememberPartTestTag
import com.pantrixui.android.components.overlay.menu.PantrixMenu
import com.pantrixui.android.components.overlay.menu.PantrixMenuItem
import com.pantrixui.android.components.overlay.popover.PopoverAlignment
import com.pantrixui.android.components.overlay.tooltip.PantrixTooltip
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.testing.derivedTagKey
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.style.toShape

/** How a page's actions are drawn: each as its icon, in a narrow bar, or as a button with its label. */
internal enum class ActionForm { Icon, Labelled }

/**
 * A page's actions in a row, as many of them as there is room for, and the rest in a menu behind a "…" button, with
 * [trailing] after them all the time. The row takes no more than [ACTIONS_SHARE] of the width it may have, so that a
 * title beside it keeps its room, and the first actions given are the last to fold away. In the [ActionForm.Icon]
 * form an action with no icon is in the menu whatever the room.
 *
 * @param actions what the page can do, in the order they are given.
 * @param onAction told the key of the action pressed, in the row or in the menu.
 * @param form whether each action is its icon or a button with its label.
 * @param heading whether the row stands in the page's heading: its buttons are of the medium size there, the other
 *   actions than the primary one outlined; in a bar they are small, and of text.
 * @param trailing what stands after the actions whatever the room: the app's own buttons.
 * @param gap the room between two buttons.
 * @param pageTag the page's automation tag, which the actions are tagged inside.
 * @param pageKey the page's own automation key, or null for a page that has none.
 */
@Composable
internal fun PageActionRow(
    actions: List<PageAction>,
    onAction: (String) -> Unit,
    form: ActionForm,
    heading: Boolean,
    trailing: (@Composable RowScope.() -> Unit)?,
    gap: Dp,
    pageTag: String?,
    pageKey: String?,
    modifier: Modifier = Modifier
) {
    val currentOnAction by rememberUpdatedState(onAction)
    val press: (String) -> Unit = { currentOnAction(it) }
    // The first actions given are the last to fold away: each is of a lower priority than the one before it.
    val entries = actions.mapIndexed { index, action ->
        FoldEntry(
            key = action.key,
            priority = -index,
            alwaysFolded = form == ActionForm.Icon && action.icon == null
        ) { _, probe ->
            if (probe) {
                ActionButton(action, form, heading, {}, null, null)
            } else {
                ActionButton(action, form, heading, press, pageTag, pageKey)
            }
        }
    }
    FoldingRow(
        start = entries,
        end = emptyList(),
        gap = gap,
        more = { folded, probe ->
            if (probe) {
                MoreButton(onClick = {}, tag = null)
            } else {
                ActionMenu(actions.filter { it.key in folded }, press, pageTag, pageKey)
            }
        },
        modifier = modifier,
        share = ACTIONS_SHARE,
        trailing = trailing
    )
}

/** One action as the row shows it: its icon with its label for a tooltip and TalkBack, or a button. */
@Composable
private fun ActionButton(
    action: PageAction,
    form: ActionForm,
    heading: Boolean,
    onAction: (String) -> Unit,
    pageTag: String?,
    pageKey: String?
) {
    val tag = rememberPartTestTag(pageTag, pageKey, part = "Action", key = action.tagKey ?: action.key)
    val style = PantrixTheme.style(ButtonStyle)
    val icon = action.icon
    if (form == ActionForm.Icon && icon != null) {
        PantrixTooltip(text = action.label) {
            IconOnlyButton(
                imageVector = icon,
                contentDescription = action.label,
                onClick = { onAction(action.key) },
                modifier = Modifier,
                variant = ButtonVariant.Text,
                size = ButtonSize.Medium,
                enabled = action.enabled,
                shape = PantrixTheme.shapes.full,
                colors = ButtonVariant.Text.colors(),
                tag = tag,
                touchTarget = PantrixTheme.platform.minTouchTarget,
                interactionSource = null,
                insetRing = false,
                style = style.asIconButtonStyle()
            )
        }
    } else {
        val variant = when {
            action.destructive -> ButtonVariant.Destructive
            action.primary -> ButtonVariant.Solid
            heading -> ButtonVariant.Outline
            else -> ButtonVariant.Text
        }
        LabelledButton(
            text = action.label,
            onClick = { onAction(action.key) },
            modifier = Modifier,
            variant = variant,
            size = if (heading) ButtonSize.Medium else ButtonSize.Small,
            enabled = action.enabled,
            loading = false,
            fullWidth = false,
            leadingIcon = icon?.let { { PantrixIcon(imageVector = it, contentDescription = null) } },
            trailingIcon = null,
            style = style,
            shape = style.shape.toShape(),
            colors = variant.colors(),
            contentDescription = null,
            form = null,
            tag = tag,
            touchTarget = PantrixTheme.platform.minTouchTarget,
            interactionSource = null
        )
    }
}

/** The actions there is no room for, in a menu behind a "…" button, in the order they were given. */
@Composable
private fun ActionMenu(
    folded: List<PageAction>,
    onAction: (String) -> Unit,
    pageTag: String?,
    pageKey: String?
) {
    var open by remember { mutableStateOf(false) }
    PantrixMenu(
        visible = open,
        onDismissRequest = { open = false },
        anchor = {
            MoreButton(
                onClick = { open = true },
                tag = rememberPartTestTag(pageTag, pageKey, part = "More", key = "actions")
            )
        },
        alignment = PopoverAlignment.End,
        tagKey = pageKey?.let { derivedTagKey(it, "actions") }
    ) {
        folded.forEach { action ->
            PantrixMenuItem(
                text = action.label,
                onClick = { onAction(action.key) },
                icon = action.icon,
                enabled = action.enabled,
                destructive = action.destructive,
                tagKey = action.tagKey ?: action.key
            )
        }
    }
}

/** The "…" button that opens the actions there is no room for. */
@Composable
private fun MoreButton(
    onClick: () -> Unit,
    tag: String?
) {
    val name = PantrixTheme.strings.moreActions
    PantrixTooltip(text = name) {
        IconOnlyButton(
            imageVector = PantrixIcons.MoreHorizontal,
            contentDescription = name,
            onClick = onClick,
            modifier = Modifier,
            variant = ButtonVariant.Text,
            size = ButtonSize.Medium,
            enabled = true,
            shape = PantrixTheme.shapes.full,
            colors = ButtonVariant.Text.colors(),
            tag = tag,
            touchTarget = PantrixTheme.platform.minTouchTarget,
            interactionSource = null,
            insetRing = false,
            style = PantrixTheme.style(ButtonStyle).asIconButtonStyle()
        )
    }
}

/** The most of its width the row takes, so that a title beside it keeps the rest. */
private const val ACTIONS_SHARE = 0.6f
