package com.pantrixui.android.components.navigation.navigationbar

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.elements.selection.rememberPartTestTag
import com.pantrixui.android.components.navigation.common.DestinationGeometry
import com.pantrixui.android.components.navigation.common.DestinationLook
import com.pantrixui.android.components.navigation.common.NavigationColors
import com.pantrixui.android.components.navigation.common.NavigationDestination
import com.pantrixui.android.components.navigation.common.NavigationIndicator
import com.pantrixui.android.components.navigation.common.NavigationItem
import com.pantrixui.android.components.navigation.common.NavigationLabels
import com.pantrixui.android.components.navigation.common.orTheme
import com.pantrixui.android.components.navigation.common.reportedSelect
import com.pantrixui.android.components.navigation.common.requireOneKeyEach
import com.pantrixui.android.components.navigation.common.walkedByArrows
import com.pantrixui.android.components.overlay.menu.Hairline
import com.pantrixui.android.components.overlay.popover.PopoverSide
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.iconsize.toDp

/**
 * The app's top-level destinations along the bottom of the screen, three to five of them, with the one the app is at
 * marked.
 *
 * Which destination the app is at is the screen's state: the bar is given its key in [selected], and reports a press
 * in [onSelect]. A press on the current destination is reported too: an app commonly takes that destination back to
 * its top.
 *
 * The destinations share the bar's width. What marks the current one is the style's
 * [NavigationBarStyle.indicator]: a pill behind its icon, or its colour alone where the style says so. A destination
 * is a tab to TalkBack, which says its label, then what its badge says, and whether it is the one selected.
 *
 * A `PantrixNavigationRail` takes the same destinations and the same colours: a screen that shows the bar in a narrow
 * window and the rail in a wide one gives both the one list.
 *
 * In a `PantrixScaffold`'s bottom bar the bar is given the scaffold's [insets]: its fill runs behind the system's
 * navigation bar, and its destinations stay clear of it.
 *
 * **Labels.** [labels] say which destinations write their label under their icon: every one unless told otherwise.
 * With [NavigationLabels.Selected] only the destination the app is at does. One that writes none is named by its label
 * for TalkBack, and a tooltip shows it above the bar while a mouse rests on the icon, while the keyboard's focus is on
 * it and after a long press.
 *
 * **Keyboard.** Each destination is a stop of Tab's, and the arrow keys take the focus from one to the next, along the
 * bar, without choosing it: Enter or Space does.
 *
 * @param items the destinations, in order: three to five of them is what a bar is made for, though nothing counts
 *   them.
 * @param selected the key of the destination the app is at, or null where it is at none of them.
 * @param onSelect told the key of a destination that is pressed, the current one's too.
 * @param modifier applied to the bar.
 * @param labels which destinations write their label under their icon: every one unless told otherwise.
 * @param labelStyle the type the labels are set in: the theme's `footnote` unless given. Their colour is the bar's.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets
 *   change.
 * @param colors this call's own colours. Only the ones it sets change; the rest stay the theme's.
 * @param insets the room the bar keeps clear along the bottom edge and at its sides, with its fill behind it: what a
 *   scaffold gives its bottom bar.
 * @param tagKey a locale-independent key for automation: the bar's tag is `NavigationBar_<tagKey>`, and its
 *   destinations are named inside it, `NavigationBar_<tagKey>.Item_<destination's key>`.
 */
@PantrixComponent(
    name = "NavigationBar",
    category = "navigation",
    description = "The app's top-level destinations along the bottom of the screen, one of them marked as where the " +
        "app is: by a pill behind its icon, or by its colour alone where the style says so.",
    keywords = ["bottom navigation", "tab bar", "bottom bar", "bottom tabs", "destinations"]
)
@PantrixExample(
    title = "Three destinations, with a count on one",
    code = """
var where by rememberSaveable { mutableStateOf("starred") }
PantrixNavigationBar(
    items = listOf(
        NavigationItem(key = "starred", label = stringResource(R.string.starred), icon = PantrixIcons.Star),
        NavigationItem(
            key = "inbox",
            label = stringResource(R.string.inbox),
            icon = PantrixIcons.Inbox,
            badge = ItemBadge(contentDescription = stringResource(R.string.unread, unread), count = unread)
        ),
        NavigationItem(key = "profile", label = stringResource(R.string.profile), icon = PantrixIcons.Person)
    ),
    selected = where,
    onSelect = { where = it },
    tagKey = "main"
)
"""
)
@PantrixExample(
    title = "In a scaffold's bottom bar, behind the system's navigation bar",
    code = """
PantrixScaffold(
    bottomBar = { insets ->
        PantrixNavigationBar(items = destinations, selected = where, onSelect = onNavigate, insets = insets)
    }
) { padding ->
    Destination(where, Modifier.padding(padding))
}
"""
)
@PantrixExample(
    title = "The current destination in a role's colours",
    code = """
val success = PantrixTheme.colors.success
PantrixNavigationBar(
    items = destinations,
    selected = where,
    onSelect = onNavigate,
    // The pill where the style draws one, and the colour that marks alone where it does not.
    colors = NavigationColors(selectedContainer = success.container, selectedTint = success.color)
)
"""
)
@Composable
public fun PantrixNavigationBar(
    items: List<NavigationItem>,
    selected: String?,
    onSelect: (key: String) -> Unit,
    modifier: Modifier = Modifier,
    labels: NavigationLabels = NavigationLabels.Always,
    labelStyle: TextStyle = PantrixTheme.typography.footnote,
    style: NavigationBarStyle? = null,
    colors: NavigationColors? = null,
    insets: PaddingValues = PaddingValues(),
    tagKey: String? = null
) {
    requireOneKeyEach(items)
    val resolved = PantrixTheme.style(NavigationBarStyle, style)
    val paint = colors.orTheme(pill = resolved.indicator == NavigationIndicator.Pill)
    val tag = rememberPantrixTestTag("NavigationBar", tagKey = tagKey)
    val select = reportedSelect(component = "NavigationBar", onSelect = onSelect, tag = tag)
    val look = DestinationLook(resolved.destination(), paint, labelStyle)
    Row(
        modifier = modifier
            .pantrixTestTag(tag)
            .background(paint.container)
            .lineAlongTheTop(color = if (resolved.divider == true) paint.divider else Color.Transparent)
            .padding(insets)
            .walkedByArrows(Orientation.Horizontal)
            .selectableGroup()
            // The bar is read as one, in its own order, whatever stands around it.
            .semantics { isTraversalGroup = true }
    ) {
        items.forEach { item ->
            val current = item.key == selected
            NavigationDestination(
                item = item,
                current = current,
                look = look,
                tag = rememberPartTestTag(tag, tagKey, part = "Item", key = item.tagKey ?: item.key),
                onSelect = { select(item.key, current) },
                // The destinations share the bar's width.
                modifier = Modifier.weight(1f),
                labels = labels,
                tooltipSide = PopoverSide.Top
            )
        }
    }
}

/** The sizes a destination of a bar of this style is drawn in: as tall as the bar. */
@Composable
@ReadOnlyComposable
private fun NavigationBarStyle.destination(): DestinationGeometry = DestinationGeometry(
    indicatorWidth = indicatorWidth,
    indicatorHeight = indicatorHeight,
    iconSize = iconSize.toDp(),
    labelGap = labelGap,
    minHeight = height,
    underline = if (indicator == NavigationIndicator.Underline) {
        DpSize(underlineWidth.takeOrElse { UNDERLINE_WIDTH }, underlineThickness.takeOrElse { UNDERLINE_THICKNESS })
    } else {
        null
    }
)

/** The line under the current destination's label where the style sets none: 24dp wide and 3dp thick. */
private val UNDERLINE_WIDTH = 24.dp
private val UNDERLINE_THICKNESS = 3.dp

/**
 * A hairline along the top edge, over what is drawn here and inside its height: what is over the bar does not move
 * for it.
 */
private fun Modifier.lineAlongTheTop(color: Color): Modifier = drawWithContent {
    drawContent()
    drawRect(color = color, size = Size(size.width, Hairline.toPx()))
}
