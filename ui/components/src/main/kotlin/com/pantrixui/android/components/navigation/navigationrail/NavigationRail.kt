package com.pantrixui.android.components.navigation.navigationrail

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.LayoutDirection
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
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor
import com.pantrixui.android.foundation.token.iconsize.toDp
import com.pantrixui.android.foundation.token.style.toShape

/**
 * The app's top-level destinations down the start edge of a wide window, with the one the app is at marked: the
 * navigation bar's place on a tablet, an open foldable or a wide window of its own.
 *
 * It takes a bar's destinations and is told where the app is as a bar is: the key of the current destination in
 * [selected], and a press reported in [onSelect], the current destination's too. A screen that shows a bar in a
 * narrow window and a rail in a wide one gives both the one list, and the one set of colours.
 *
 * The destinations stand one under another from the top, under an optional [header]: a button that opens a menu, or
 * the screen's main action. A [footer] stands at the rail's bottom, for what is not a destination of the app's: its
 * settings, or the person who is signed in. Where the destinations are taller than the room between the two they
 * scroll, and the two stay; where they are not, [alignment] says where in it they stand. A destination is a tab to
 * TalkBack, which says its label, then what its badge says, and whether it is the one selected.
 *
 * Each destination is a stop of Tab's, and the up and the down arrow take the focus from one to the next without
 * choosing it: Enter or Space does.
 *
 * The rail is as tall as the room it is given, which has to have an end: a scaffold's side bar has. There it is
 * given the scaffold's [insets]: its fill runs behind the system's bars, and what it holds stays clear of them.
 *
 * @param items the destinations, in order: three to seven of them is what a rail is made for, though nothing counts
 *   them.
 * @param selected the key of the destination the app is at, or null where it is at none of them.
 * @param onSelect told the key of a destination that is pressed, the current one's too.
 * @param modifier applied to the rail.
 * @param labelStyle the type the labels are set in: the theme's `footnote` unless given. Their colour is the rail's.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets
 *   change.
 * @param colors this call's own colours. Only the ones it sets change; the rest stay the theme's.
 * @param header over the destinations, in the middle of the rail's width. A text or an icon in it that names no
 *   colour of its own has its own default on the theme's fill, and what is written on the rail on a fill of the
 *   caller's.
 * @param insets the room the rail keeps clear at its top, its bottom and its start, with its fill behind it: what a
 *   scaffold gives its side bar.
 * @param footer under the destinations, at the bottom of the rail and in the middle of its width. What is in it takes
 *   its colour as the [header]'s does.
 * @param alignment where the destinations stand in the room the header and the footer leave: at its top, or in its
 *   middle or at its bottom, nearer the hand that holds a tablet.
 * @param labels which destinations write their label under their icon: every one unless told otherwise. One that
 *   writes none is named by it for TalkBack, and shows it in a tooltip at the rail's end.
 * @param tagKey a locale-independent key for automation: the rail's tag is `NavigationRail_<tagKey>`, and its
 *   destinations are named inside it, `NavigationRail_<tagKey>.Item_<destination's key>`.
 */
@PantrixComponent(
    name = "NavigationRail",
    category = "navigation",
    description = "The app's top-level destinations down the start edge of a wide window, one of them marked as " +
        "where the app is, under an optional header: a navigation bar's destinations, stood on their side.",
    keywords = ["side navigation", "rail", "vertical navigation", "tablet navigation", "nav rail"]
)
@PantrixExample(
    title = "A rail in a wide window and a bar in a narrow one, from one list",
    code = """
PantrixScaffold(
    navigation = { placement, insets ->
        when (placement) {
            ScaffoldNavigationPlacement.Start ->
                PantrixNavigationRail(items = destinations, selected = where, onSelect = onNavigate, insets = insets)
            ScaffoldNavigationPlacement.Bottom ->
                PantrixNavigationBar(items = destinations, selected = where, onSelect = onNavigate, insets = insets)
        }
    }
) { padding ->
    Destination(where, Modifier.padding(padding))
}
"""
)
@PantrixExample(
    title = "A menu button over the destinations",
    code = """
PantrixNavigationRail(
    items = destinations,
    selected = where,
    onSelect = onNavigate,
    header = {
        PantrixIconButton(
            imageVector = PantrixIcons.Menu,
            contentDescription = stringResource(R.string.open_menu),
            onClick = onOpenMenu,
            tagKey = "menu"
        )
    },
    tagKey = "main"
)
"""
)
@PantrixExample(
    title = "Destinations in the middle of the rail, over the person who is signed in",
    code = """
PantrixNavigationRail(
    items = destinations,
    selected = where,
    onSelect = onNavigate,
    footer = { PantrixAvatar(contentDescription = person.name, initials = person.name) },
    alignment = Alignment.CenterVertically,
    labels = NavigationLabels.Selected,
    tagKey = "main"
)
"""
)
@Composable
public fun PantrixNavigationRail(
    items: List<NavigationItem>,
    selected: String?,
    onSelect: (key: String) -> Unit,
    modifier: Modifier = Modifier,
    labelStyle: TextStyle = PantrixTheme.typography.footnote,
    style: NavigationRailStyle? = null,
    colors: NavigationColors? = null,
    header: (@Composable ColumnScope.() -> Unit)? = null,
    insets: PaddingValues = PaddingValues(),
    footer: (@Composable ColumnScope.() -> Unit)? = null,
    alignment: Alignment.Vertical = Alignment.Top,
    labels: NavigationLabels = NavigationLabels.Always,
    tagKey: String? = null
) {
    requireOneKeyEach(items)
    val resolved = PantrixTheme.style(NavigationRailStyle, style)
    val paint = colors.orTheme(
        pill = resolved.indicator == NavigationIndicator.Pill,
        holdsLabel = resolved.indicatorHoldsLabel == true
    )
    val tag = rememberPantrixTestTag("NavigationRail", tagKey = tagKey)
    val look = DestinationLook(resolved.destination(), paint, labelStyle)
    val select = reportedSelect(component = "NavigationRail", onSelect = onSelect, tag = tag)
    Column(
        modifier = modifier
            .pantrixTestTag(tag)
            .fillMaxHeight()
            .background(paint.container)
            .lineAlongTheEnd(color = if (resolved.divider == true) paint.divider else Color.Transparent)
            .padding(insets)
            .width(resolved.width)
            .padding(vertical = resolved.verticalPadding)
            // The rail is read as one, in its own order, whatever stands around it.
            .semantics { isTraversalGroup = true },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (header != null) {
            ProvidePantrixContentColor(paint.slots) { header() }
            Spacer(Modifier.height(resolved.headerGap))
        }
        Column(
            modifier = Modifier
                // What the header and the footer leave is all the room the destinations are given: they stand where
                // the alignment says while they fit in it, and scroll in it where they do not.
                .weight(1f)
                .wrapContentHeight(alignment)
                .verticalScroll(rememberScrollState())
                .walkedByArrows(Orientation.Vertical)
                .selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(resolved.itemSpacing)
        ) {
            items.forEach { item ->
                val current = item.key == selected
                NavigationDestination(
                    item = item,
                    current = current,
                    look = look,
                    tag = rememberPartTestTag(tag, tagKey, part = "Item", key = item.tagKey ?: item.key),
                    onSelect = { select(item.key, current) },
                    // A destination is as wide as the rail: a press beside its icon is a press on it.
                    modifier = Modifier.fillMaxWidth(),
                    labels = labels,
                    // Beside the rail and over the page: over the icon it would cover the destination before.
                    tooltipSide = PopoverSide.End
                )
            }
        }
        if (footer != null) {
            Spacer(Modifier.height(resolved.headerGap))
            ProvidePantrixContentColor(paint.slots) { footer() }
        }
    }
}

/** The sizes a destination of a rail of this style is drawn in. */
@Composable
@ReadOnlyComposable
private fun NavigationRailStyle.destination(): DestinationGeometry = DestinationGeometry(
    indicatorWidth = indicatorWidth,
    indicatorHeight = indicatorHeight,
    iconSize = iconSize.toDp(),
    labelGap = labelGap,
    minHeight = itemMinHeight,
    indicatorShape = indicatorShape.toShape(),
    indicatorHoldsLabel = indicatorHoldsLabel == true
)

/**
 * A hairline along the end edge, over what is drawn here and inside its width: what is beside the rail does not move
 * for it. The end is the left edge where lines are written from the right.
 */
private fun Modifier.lineAlongTheEnd(color: Color): Modifier = drawWithContent {
    drawContent()
    val stroke = Hairline.toPx()
    val left = if (layoutDirection == LayoutDirection.Ltr) size.width - stroke else 0f
    drawRect(color = color, topLeft = Offset(x = left, y = 0f), size = Size(stroke, size.height))
}
