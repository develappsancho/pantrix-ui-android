package com.pantrixui.android.components.navigation.common

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import com.pantrixui.android.components.common.underAPointer
import com.pantrixui.android.components.elements.badge.PantrixBadge
import com.pantrixui.android.components.elements.badge.PantrixBadgedBox
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.components.overlay.popover.PopoverSide
import com.pantrixui.android.components.overlay.tooltip.PantrixTooltip
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.diagnostics.checkName
import com.pantrixui.android.foundation.primitives.pantrixPressIndicationWithColor
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlin.math.roundToInt

/**
 * The sizes a destination is drawn in. A bar's style and a rail's hold them each in its own way, and hand them here.
 *
 * @property indicatorWidth How wide the pill behind the icon is, and the room a press is drawn in.
 * @property indicatorHeight How tall that pill is.
 * @property labelGap Between the pill's room and the label under it.
 * @property minHeight The least the destination is tall, where Android's touch target is not taller still.
 * @property underline The line under the current destination's label, its width and its thickness, or null for none.
 *   Every destination keeps its room, so that the labels stand in one line.
 * @property indicatorShape The pill's shape, or null for a fully round one.
 * @property indicatorHoldsLabel Whether the pill goes round the icon and the label under it, and not behind the icon
 *   alone. It is then as large as they need, and no smaller than its width and its height here.
 */
@Immutable
internal data class DestinationGeometry(
    val indicatorWidth: Dp,
    val indicatorHeight: Dp,
    val iconSize: Dp,
    val labelGap: Dp,
    val minHeight: Dp,
    val underline: DpSize? = null,
    val indicatorShape: Shape? = null,
    val indicatorHoldsLabel: Boolean = false
)

/** What a destination is drawn with: its sizes, the colours of what it stands in and the type of its label. */
@Immutable
internal data class DestinationLook(
    val geometry: DestinationGeometry,
    val paint: NavigationPaint,
    val labelStyle: TextStyle
)

/**
 * One destination of a bar or a rail: an area no lower than its least height and Android's touch target, with
 * the icon over the label in its middle. How wide it is, is the [modifier]'s to say: a share of a bar, all of a rail.
 *
 * The press and the focus ring are drawn on the pill's room and not across the destination: where a pill marks the
 * current destination, and where none does. The room is the icon's, or the icon's and the label's together.
 *
 * Where [labels] leave its label out the destination is its icon alone: TalkBack says the label as its name, and a
 * tooltip shows it while a mouse rests on the icon, while the keyboard's focus is on it and after a long press. The
 * tooltip stands on the [tooltipSide] of the icon. The destination fills the width the [modifier] gives it.
 */
@Composable
internal fun NavigationDestination(
    item: NavigationItem,
    current: Boolean,
    look: DestinationLook,
    tag: String?,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
    labels: NavigationLabels = NavigationLabels.Always,
    tooltipSide: PopoverSide = PopoverSide.Top
) {
    if (labels == NavigationLabels.Always) {
        DestinationArea(item, current, look, tag, onSelect, labels, modifier = modifier)
    } else {
        // Where the destination stands is the box's: a tooltip's modifier is its label's. The one that writes its
        // label is in the tooltip as well, which then has nothing to add: a destination keeps its focus and its motion
        // as the selection comes to it.
        Box(modifier = modifier) {
            PantrixTooltip(text = item.label, side = tooltipSide, enabled = !labels.writes(current)) {
                DestinationArea(item, current, look, tag, onSelect, labels, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

/** Whether a destination that is [current] or not writes its label. */
private fun NavigationLabels.writes(current: Boolean): Boolean = when (this) {
    NavigationLabels.Always -> true
    NavigationLabels.Selected -> current
    NavigationLabels.Never -> false
}

/** The destination's area: what takes the press and is read, with its icon and, where [labels] show it, its label. */
@Composable
private fun DestinationArea(
    item: NavigationItem,
    current: Boolean,
    look: DestinationLook,
    tag: String?,
    onSelect: () -> Unit,
    labels: NavigationLabels,
    modifier: Modifier
) {
    val source = remember { MutableInteractionSource() }
    val geometry = look.geometry
    val paint = look.paint.destination(current, item.enabled)
    // A badge that says something is on the icon, over the label, and TalkBack goes by where things are: left to
    // itself it would say the badge before the name. The destination says the two itself, the name first. With no
    // label drawn, or one that comes and goes, the label is its name.
    val between = PantrixTheme.strings.listSeparator
    val said = item.badge?.contentDescription?.let { badge -> item.label + between + badge }
        ?: item.label.takeUnless { labels == NavigationLabels.Always }
    val writes = labels.writes(current)
    val motion = PantrixTheme.motion
    val shown by animateFloatAsState(
        targetValue = if (writes) 1f else 0f,
        animationSpec = tween(motion.duration(motion.normal), easing = motion.standardEasing.curve),
        label = "NavigationLabel"
    )
    IconOverLabel(
        gap = geometry.labelGap,
        shown = { shown },
        modifier = modifier
            .pantrixTestTag(tag)
            .checkName("NavigationItem", item.label)
            .checkContrast("NavigationItem") {
                if (item.enabled) paint.readablePairs(look, writes) else emptyList()
            }
            .heightIn(min = maxOf(geometry.minHeight, PantrixTheme.platform.minTouchTarget))
            .selectable(
                selected = current,
                interactionSource = source,
                indication = null,
                enabled = item.enabled,
                role = Role.Tab,
                onClick = onSelect
            )
            .thenIf(said != null) { clearAndSetSemantics { contentDescription = said.orEmpty() } },
        label = if (labels == NavigationLabels.Never) {
            null
        } else {
            { DestinationLabel(item.label, current, look, paint.label, shown = { shown }) }
        },
        icon = {
            Box(contentAlignment = Alignment.Center) {
                if (!geometry.indicatorHoldsLabel) DestinationPill(geometry, paint, look.paint.ring, source)
                DestinationIcon(item, current, geometry, paint)
            }
        },
        pill = if (geometry.indicatorHoldsLabel) {
            { DestinationPill(geometry, paint, look.paint.ring, source) }
        } else {
            null
        }
    )
}

/**
 * What a destination in these colours is read by: its icon, on the pill where there is one, and its label where it
 * [writes] one, on the pill as well where that goes round it, and else on the bar or the rail.
 */
private fun DestinationPaint.readablePairs(
    look: DestinationLook,
    writes: Boolean
): List<ContrastPair> {
    val ground = look.paint.container
    val behindIcon = if (pill.alpha > 0f) pill.compositeOver(ground) else ground
    val behindLabel = if (look.geometry.indicatorHoldsLabel) behindIcon else ground
    return listOfNotNull(
        ContrastPair("icon on its fill", icon, behindIcon, ContrastNeed.Mark),
        ContrastPair("label on container", label, behindLabel, ContrastNeed.Text).takeIf { writes }
    )
}

/** The [text] under a destination's icon, as much of it as is [shown], over the line of the one that is [current]. */
@Composable
private fun DestinationLabel(
    text: String,
    current: Boolean,
    look: DestinationLook,
    color: Color,
    shown: () -> Float
) {
    Column(
        modifier = Modifier.graphicsLayer { alpha = shown() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)
    ) {
        PantrixText(
            text = text,
            modifier = Modifier.padding(horizontal = PantrixTheme.spacing.xs),
            style = look.labelStyle,
            color = color,
            maxLines = 1,
            role = TextRole.Label
        )
        look.geometry.underline?.let { line ->
            Box(Modifier.size(line).background(if (current) color else Color.Transparent, PantrixTheme.shapes.full))
        }
    }
}

/**
 * The pill, with the press and the focus ring drawn in it: as large as its style says, or as what it goes round where
 * that is larger. It has no colour of its own where it marks nothing.
 */
@Composable
private fun DestinationPill(
    geometry: DestinationGeometry,
    paint: DestinationPaint,
    ring: Color,
    source: MutableInteractionSource
) {
    val shape = geometry.indicatorShape ?: PantrixTheme.shapes.full
    Box(
        modifier = Modifier
            .sizeIn(minWidth = geometry.indicatorWidth, minHeight = geometry.indicatorHeight)
            // Before the clip, which would cut off the ring drawn around the pill.
            .focusRing(source, shape, ring, PantrixTheme.platform.focusRingWidth)
            .clip(shape)
            // A clip in a shape makes a node of the box, which holds nothing to read.
            .semantics { hideFromAccessibility() }
            .background(paint.pill)
            .underAPointer(source, paint.icon)
            .indication(source, pantrixPressIndicationWithColor(paint.icon))
    )
}

/**
 * A destination's icon with its badge on it. It lies over the pill, which is clipped to its shape, and is not clipped
 * itself: a badge that reaches past the pill's end is whole.
 */
@Composable
private fun DestinationIcon(
    item: NavigationItem,
    current: Boolean,
    geometry: DestinationGeometry,
    paint: DestinationPaint
) {
    PantrixBadgedBox(
        badge = {
            item.badge?.let { badge ->
                PantrixBadge(
                    modifier = Modifier.levelWithTheTop(),
                    count = badge.count,
                    maxCount = badge.maxCount,
                    tone = badge.tone,
                    colors = badge.colors,
                    contentDescription = badge.contentDescription,
                    compact = badge.compact
                )
            }
        }
    ) {
        PantrixIcon(
            imageVector = if (current) item.selectedIcon ?: item.icon else item.icon,
            contentDescription = null,
            size = geometry.iconSize,
            tint = paint.icon
        )
    }
}

/**
 * The [icon] over the [label], [gap] apart, both in the middle of the room they are given; the icon alone where there
 * is no label. As much of the label as is [shown], from none to all of it, moves the icon up from the middle; the room
 * is the whole label's all the while. The [pill] that goes round the two, where one does, lies under them and is at
 * least as large as their room.
 */
@Composable
private fun IconOverLabel(
    gap: Dp,
    shown: () -> Float,
    modifier: Modifier,
    label: (@Composable () -> Unit)?,
    icon: @Composable () -> Unit,
    pill: (@Composable () -> Unit)?
) {
    Layout(contents = listOf(icon, label ?: {}, pill ?: {}), modifier = modifier) { (icons, labels, pills), limits ->
        val loose = limits.copy(minWidth = 0, minHeight = 0)
        val mark = icons.first().measure(loose)
        val text = labels.firstOrNull()?.measure(loose)
        val between = if (text == null) 0 else gap.roundToPx()
        val under = between + (text?.height ?: 0)
        val held = IntSize(maxOf(mark.width, text?.width ?: 0), mark.height + under)
        val around = pills.firstOrNull()?.measure(loose.copy(minWidth = held.width, minHeight = held.height))
        val width = limits.constrainWidth(maxOf(held.width, around?.width ?: 0))
        val height = limits.constrainHeight(maxOf(held.height, around?.height ?: 0))
        layout(width, height) {
            around?.placeRelative(x = (width - around.width) / 2, y = (height - around.height) / 2)
            val top = (height - mark.height - (under * shown()).roundToInt()) / 2
            mark.placeRelative(x = (width - mark.width) / 2, y = top)
            text?.placeRelative(x = (width - text.width) / 2, y = top + mark.height + between)
        }
    }
}

/**
 * Puts a badge half its height lower than a badged box would: the box puts a badge's middle on the icon's corner,
 * and this its top level with the icon's, so that a badge on an icon near a bar's top edge stays inside the bar.
 */
private fun Modifier.levelWithTheTop(): Modifier = layout { measurable, constraints ->
    val badge = measurable.measure(constraints)
    layout(badge.width, badge.height) { badge.place(x = 0, y = badge.height / 2) }
}

/**
 * What pressing a destination of [component] does: the press is reported, with whether the app was there already,
 * and given to the app. It is made anew with what holds the destinations, so it reports to who listens now and calls
 * what the caller asks for now.
 */
@Composable
internal fun reportedSelect(
    component: String,
    onSelect: (String) -> Unit,
    tag: String?
): (key: String, current: Boolean) -> Unit {
    val analytics = PantrixTheme.analytics
    val screen = LocalTestScope.current
    return { key, current ->
        analytics.track(
            PantrixUiEvent(
                component = component,
                action = "select",
                testTag = tag,
                screen = screen,
                props = mapOf("destination" to key, "reselected" to current.toString())
            )
        )
        onSelect(key)
    }
}
