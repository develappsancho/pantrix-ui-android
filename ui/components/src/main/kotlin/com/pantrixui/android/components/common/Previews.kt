package com.pantrixui.android.components.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.adaptive.PantrixBreakpoints
import com.pantrixui.android.foundation.adaptive.PantrixWindow
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.motion.PantrixMotion

/**
 * The theme a component's preview is drawn in: Pantrix's own, in its light colours or, with [dark], its dark ones, and
 * with motion off, so that the preview shows each part where it rests. Each component has a preview in each, side by
 * side in Android Studio: a colour that reads in one and not in the other shows there.
 */
@Composable
internal fun PreviewTheme(
    dark: Boolean,
    content: @Composable () -> Unit
) {
    PantrixTheme(darkTheme = dark, motion = PantrixMotion(reduceMotion = true), content = content)
}

/**
 * What a preview shows a component in: a surface of [PREVIEW_WIDTH] in the [PreviewTheme] that [dark] picks, with the
 * theme's room around its [content].
 */
@Composable
internal fun PreviewFrame(
    dark: Boolean,
    content: @Composable ColumnScope.() -> Unit
) {
    PreviewTheme(dark) {
        PantrixSurface(modifier = Modifier.width(PREVIEW_WIDTH), shape = RectangleShape) {
            Column(
                modifier = Modifier.padding(PantrixTheme.spacing.lg),
                verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
                content = content
            )
        }
    }
}

/**
 * What a preview shows a component in that stands on the page rather than on a surface, as a card does: as wide as
 * [PreviewFrame], on the background of the [PreviewTheme] that [dark] picks.
 */
@Composable
internal fun PreviewPage(
    dark: Boolean,
    content: @Composable ColumnScope.() -> Unit
) {
    PreviewTheme(dark) {
        Column(
            modifier = Modifier
                .width(PREVIEW_WIDTH)
                .background(PantrixTheme.colors.background)
                .padding(PantrixTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
            content = content
        )
    }
}

/**
 * [Row], called rather than inlined. Compose's layouts are inline, and a preview drawn with them would carry a copy of
 * the layout's code for each one it draws: the previews ship in the library, and through these they weigh less. The
 * [modifier], [horizontalArrangement], [verticalAlignment] and [content] are [Row]'s own.
 */
@Composable
internal fun PreviewRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalAlignment: Alignment.Vertical = Alignment.Top,
    content: @Composable RowScope.() -> Unit
) {
    Row(modifier, horizontalArrangement, verticalAlignment, content)
}

/**
 * [Column], called rather than inlined, as [PreviewRow] is. The [modifier], [verticalArrangement],
 * [horizontalAlignment] and [content] are [Column]'s own.
 */
@Composable
internal fun PreviewColumn(
    modifier: Modifier = Modifier,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier, verticalArrangement, horizontalAlignment, content)
}

/**
 * [Box], called rather than inlined, as [PreviewRow] is. The [modifier], [contentAlignment] and [content] are [Box]'s
 * own.
 */
@Composable
internal fun PreviewBox(
    modifier: Modifier = Modifier,
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier, contentAlignment, content = content)
}

/**
 * [FlowRow], called rather than inlined, as [PreviewRow] is. The [modifier], [horizontalArrangement],
 * [verticalArrangement] and [content] are [FlowRow]'s own.
 */
@Composable
internal fun PreviewFlowRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable FlowRowScope.() -> Unit
) {
    FlowRow(modifier, horizontalArrangement, verticalArrangement, content = content)
}

/** A pane in the preview of a layout of panes: an outlined surface that fills it, with its [name] in the middle. */
@Composable
internal fun PreviewPane(name: String) {
    PantrixSurface(modifier = Modifier.fillMaxSize(), border = PantrixTheme.colors.border) {
        PantrixText(text = name, modifier = Modifier.align(Alignment.Center))
    }
}

/** How wide a preview is: a phone's, held upright. */
internal val PREVIEW_WIDTH = 360.dp

/** The room inside [PreviewFrame]: its width less the padding on each side. */
internal val PREVIEW_ROOM = 328.dp

/** How tall a room of panes is in a preview. */
internal val PREVIEW_ROOM_HEIGHT = 72.dp

/**
 * A window as wide as the room inside [PreviewFrame], classed as Expanded by bounds of its own: a layout that puts its
 * panes side by side where there is space puts two of them in it.
 */
internal val PREVIEW_TWO_PANE_WINDOW: PantrixWindow = PantrixWindow(
    size = DpSize(PREVIEW_ROOM, PREVIEW_ROOM_HEIGHT),
    breakpoints = PantrixBreakpoints(medium = 150.dp, expanded = 300.dp, large = 450.dp, extraLarge = 600.dp)
)
