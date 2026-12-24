package com.pantrixui.android.components.elements.buttongroup

import android.annotation.SuppressLint
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.zIndex
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.elements.button.ButtonColors
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonStyle
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.LabelledButton
import com.pantrixui.android.components.elements.button.colors
import com.pantrixui.android.components.elements.button.forSize
import com.pantrixui.android.components.elements.divider.asLineOnAFill
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.iconbutton.IconOnlyButton
import com.pantrixui.android.components.elements.iconbutton.asIconButtonStyle
import com.pantrixui.android.components.elements.selection.fairWidths
import com.pantrixui.android.components.elements.selection.rememberPartTestTag
import com.pantrixui.android.foundation.a11y.minTouchTarget
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.iconsize.toDp
import com.pantrixui.android.foundation.token.style.toShape

/**
 * One button of [PantrixButtonGroup]: what it says, what it does, and a key for automation.
 *
 * It is a label, with or without an icon before it, or it is an icon alone, which then has to be told what it does:
 * each has its own constructor.
 *
 * @property text The label, or null for a button that is an icon alone.
 * @property icon Before the label, in the label's colour, or the whole of a button without a label. Null for none.
 * @property contentDescription What a screen reader says for the button: the name of an icon alone, "More" and not
 *   what the icon looks like, and for a button with a label, what is read in place of the label where the label does
 *   not say what the button does, as a "+" does not. Null for a button named by its label.
 * @property onClick Called when the button is pressed.
 * @property enabled Whether the button can be pressed.
 * @property loading Whether the button shows a spinner in place of its icon and takes no press, while what it began is
 *   under way. A button that is an icon alone has none.
 * @property variant The button's own variant, in place of the group's: the one action of a group that deletes.
 * @property colors The button's own colours, in place of the group's and of its own variant's.
 * @property tagKey The button's automation key, the same in every language: the button is `Button_<tagKey>` or
 *   `IconButton_<tagKey>`, or `Button_<index>` and `IconButton_<index>` without one, inside the tag of a
 *   group that has a key: `ButtonGroup_clipboard.Button_copy`.
 */
@Immutable
public class GroupButton {
    public val text: String?
    public val icon: ImageVector?
    public val contentDescription: String?
    public val onClick: () -> Unit
    public val enabled: Boolean
    public val loading: Boolean
    public val variant: ButtonVariant?
    public val colors: ButtonColors?
    public val tagKey: String?

    /**
     * A button with a label, and an icon before it where [icon] is given.
     *
     * @param text the label.
     * @param onClick called when the button is pressed.
     * @param icon the icon before the label, in the label's colour; null for none.
     * @param enabled whether the button can be pressed.
     * @param loading whether the button shows a spinner in place of its icon and takes no press, while what it began is
     *   under way.
     * @param variant the button's own variant, in place of the group's: the one action of a group that deletes.
     * @param colors the button's own colours, in place of the group's and of its own variant's.
     * @param contentDescription what a screen reader says in place of the label, where the label does not say what the
     *   button does, as a "+" does not. Null for a button named by its label.
     * @param tagKey the button's automation key, the same in every language: the button is `Button_<tagKey>` or
     *   `IconButton_<tagKey>`, or `Button_<index>` and `IconButton_<index>` without one, inside the tag of a
     *   group that has a key: `ButtonGroup_clipboard.Button_copy`.
     */
    @Suppress("LongParameterList") // One button's parts, as PantrixButton takes them: all but two are options.
    public constructor(
        text: String,
        onClick: () -> Unit,
        icon: ImageVector? = null,
        enabled: Boolean = true,
        loading: Boolean = false,
        variant: ButtonVariant? = null,
        colors: ButtonColors? = null,
        contentDescription: String? = null,
        tagKey: String? = null
    ) {
        this.text = text
        this.icon = icon
        this.contentDescription = contentDescription
        this.onClick = onClick
        this.enabled = enabled
        this.loading = loading
        this.variant = variant
        this.colors = colors
        this.tagKey = tagKey
    }

    /**
     * A button that is an icon alone. [contentDescription] says what it does: a button is never decoration.
     *
     * @param icon the icon the button is.
     * @param contentDescription what a screen reader says for the button: what it does, not what the icon looks like.
     * @param onClick called when the button is pressed.
     * @param enabled whether the button can be pressed.
     * @param variant the button's own variant, in place of the group's: the one action of a group that deletes.
     * @param colors the button's own colours, in place of the group's and of its own variant's.
     * @param tagKey the button's automation key, the same in every language: the button is `Button_<tagKey>` or
     *   `IconButton_<tagKey>`, or `Button_<index>` and `IconButton_<index>` without one, inside the tag of a
     *   group that has a key: `ButtonGroup_clipboard.Button_copy`.
     */
    public constructor(
        icon: ImageVector,
        contentDescription: String,
        onClick: () -> Unit,
        enabled: Boolean = true,
        variant: ButtonVariant? = null,
        colors: ButtonColors? = null,
        tagKey: String? = null
    ) {
        this.text = null
        this.icon = icon
        this.contentDescription = contentDescription
        this.onClick = onClick
        this.enabled = enabled
        this.loading = false
        this.variant = variant
        this.colors = colors
        this.tagKey = tagKey
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is GroupButton &&
            text == other.text && icon == other.icon && contentDescription == other.contentDescription &&
            onClick == other.onClick && enabled == other.enabled && loading == other.loading &&
            variant == other.variant && colors == other.colors && tagKey == other.tagKey
    }

    override fun hashCode(): Int =
        arrayOf(text, icon, contentDescription, onClick, enabled, loading, variant, colors, tagKey).contentHashCode()

    override fun toString(): String = "GroupButton(text=$text, icon=$icon, contentDescription=$contentDescription, " +
        "enabled=$enabled, loading=$loading, variant=$variant, colors=$colors, tagKey=$tagKey)"
}

/**
 * A group of buttons: a few actions of the same rank, drawn as one control or set apart at one distance.
 *
 * Attached, which it is unless told otherwise, the buttons touch: the group has one shape, of which each button keeps
 * the corners at its own end, one edge around it where its colours have one, and a line between each two buttons.
 * Apart, they are the same buttons a gap from each other, each with its own shape and edge, as the actions under a
 * dialog are.
 *
 * Each button is a button like any other: it is one stop for Tab, says its own name and role to a screen reader,
 * shows its own focus ring, and reports its own press, as a `Button` or an `IconButton` event. The group reports
 * nothing and chooses nothing: no button stays selected. For a choice of one among several, where one stays chosen,
 * use a segment button, which says which one is.
 *
 * In a row the buttons are as wide as what they say. In a room too narrow for that the short ones stay whole and the
 * long ones share what is left; with [equalWidth] they all share the width the group is given. In a column they are
 * all as wide as the widest of them.
 *
 * An attached group keeps the theme's touch target around itself, and each of its buttons is at least as long as
 * that along the group: beside its neighbours, a button has no room of its own to be reached in.
 *
 * @param buttons the buttons, in order. An empty list draws nothing.
 * @param modifier the group's modifier, outside the touch target an attached group reserves.
 * @param variant the variant of every button that has none of its own.
 * @param size the size of every button, so that they line up.
 * @param orientation [Orientation.Horizontal] for a row, [Orientation.Vertical] for a column of actions.
 * @param attached true draws the buttons as one control. False sets them the style's gap apart.
 * @param equalWidth true gives every button of a row the same share of the width the group is given; in a room without
 *   an end, the width of the widest. A column's buttons are as wide as each other whatever this says.
 * @param enabled false disables every button.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets change.
 *   The buttons keep the button's own style for their sizes.
 * @param shape the group's shape: attached, the shape of the whole group; apart, of each button.
 * @param colors what the buttons are painted with, each one that has neither colours nor a variant of its own.
 *   Attached, the border's colour is the group's one edge, and the colour of the lines between the buttons.
 * @param tagKey the group's automation key: the group is `ButtonGroup_<tagKey>`, and its buttons are named inside it,
 *   `ButtonGroup_<tagKey>.Button_<key>`, so that two groups with the same actions are told apart.
 */
@PantrixComponent(
    name = "ButtonGroup",
    category = "elements",
    description = "A few actions of the same rank as one control: attached, with one shape and one edge, or set " +
        "apart, in a row or a column.",
    keywords = ["toolbar", "button bar", "split button", "stepper", "attached buttons", "action group"]
)
@PantrixExample(
    title = "Attached actions in a toolbar",
    code = """
PantrixButtonGroup(
    buttons = listOf(
        GroupButton(text = stringResource(R.string.copy), onClick = onCopy, tagKey = "copy"),
        GroupButton(text = stringResource(R.string.paste), onClick = onPaste, tagKey = "paste"),
        GroupButton(
            icon = PantrixIcons.MoreHorizontal,
            contentDescription = stringResource(R.string.more),
            onClick = onMore,
            tagKey = "more"
        )
    ),
    tagKey = "clipboard"
)
"""
)
@PantrixExample(
    title = "The actions under a dialog, sharing its width",
    code = """
PantrixButtonGroup(
    buttons = listOf(
        GroupButton(text = stringResource(R.string.cancel), onClick = onDismiss, tagKey = "cancel"),
        GroupButton(
            text = stringResource(R.string.delete),
            onClick = onDelete,
            loading = deleting,
            variant = ButtonVariant.Destructive,
            tagKey = "delete"
        )
    ),
    attached = false,
    equalWidth = true,
    tagKey = "footer"
)
"""
)
@PantrixExample(
    title = "A column of actions, in a role's colours",
    code = """
PantrixButtonGroup(
    buttons = listOf(
        GroupButton(text = stringResource(R.string.approve), onClick = onApprove, tagKey = "approve"),
        GroupButton(text = stringResource(R.string.approve_all), onClick = onApproveAll, tagKey = "approve_all")
    ),
    orientation = Orientation.Vertical,
    colors = PantrixTheme.colors.success.buttonColors(ButtonVariant.Outline),
    tagKey = "review"
)
"""
)
@Composable
public fun PantrixButtonGroup(
    buttons: List<GroupButton>,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Outline,
    size: ButtonSize = ButtonSize.Medium,
    orientation: Orientation = Orientation.Horizontal,
    attached: Boolean = true,
    equalWidth: Boolean = false,
    enabled: Boolean = true,
    style: ButtonGroupStyle? = null,
    shape: Shape = PantrixTheme.style(ButtonGroupStyle, style).shape.toShape(),
    colors: ButtonColors = variant.colors(),
    tagKey: String? = null
) {
    if (buttons.isEmpty()) return
    val resolved = PantrixTheme.style(ButtonGroupStyle, style)
    val platform = PantrixTheme.platform
    val theme = PantrixTheme.colors
    val horizontal = orientation == Orientation.Horizontal
    // Where the variant has no edge the line stands on the buttons' fill, and is told by what is written there. The
    // border colour is for the theme's own grounds.
    val line = if (enabled && colors.container.alpha > 0f) colors.content.asLineOnAFill() else theme.border
    val tag = rememberPantrixTestTag("ButtonGroup", tagKey = tagKey)
    val buttonStyle = buttonStyleIn(attached)
    val end = remember { EndButton() }
    val outline = remember(shape, end) { if (shape is CornerBasedShape) GroupOutline(shape, end) else shape }
    // Attached, the group has the one edge there is, in the colour its buttons would have drawn theirs.
    val edge = colors.edgeOfTheGroup(attached, enabled, theme.disabledContent)

    Layout(
        content = {
            buttons.forEachIndexed { index, button ->
                val part = if (button.text == null) "IconButton" else "Button"
                GroupedButton(
                    button = button,
                    tag = rememberPartTestTag(tag, tagKey, part, button.tagKey ?: index.toString()),
                    variant = variant,
                    size = size,
                    enabled = enabled,
                    attached = attached,
                    style = buttonStyle,
                    shape = if (attached) shape.partOf(index == 0, index == buttons.lastIndex, horizontal) else shape,
                    colors = colors,
                    // The line before a button that touches the one before it, in the edge's colour where there is one.
                    divider = Modifier.thenIf(attached && index > 0) {
                        dividedFromThePrevious(edge.takeOrElse { line }, resolved.dividerWidth, horizontal)
                    }
                )
            }
        },
        modifier = modifier
            .pantrixTestTag(tag)
            // Attached, the buttons reserve no room of their own: the group reserves it once, around all of them.
            // Apart, each button has its own, which is as much as this already.
            .minTouchTarget(platform.minTouchTarget)
            .semantics { isTraversalGroup = true }
            // A shape without corners of its own cannot be cut into the buttons' ends: the group is cut to it whole.
            .thenIf(attached && shape !is CornerBasedShape) { clip(shape) }
            .thenIf(edge.isSpecified) { border(HAIRLINE, edge, outline) },
        measurePolicy = remember(horizontal, equalWidth, attached, resolved, platform, end) {
            ButtonGroupMeasurePolicy(
                horizontal = horizontal,
                equalWidth = equalWidth,
                attached = attached,
                gap = resolved.gap,
                touchTarget = platform.minTouchTarget,
                end = end
            )
        }
    )
}

/**
 * One button of the group: the button it would be on its own, with the group's [variant] and [colors] where it has
 * none of its own, in the [shape] of its place in the group, and with [divider] before it where it touches the button
 * before.
 */
@SuppressLint("ModifierParameter") // The line between attached buttons: the button's own modifier is made here.
@Composable
private fun GroupedButton(
    button: GroupButton,
    tag: String?,
    variant: ButtonVariant,
    size: ButtonSize,
    enabled: Boolean,
    attached: Boolean,
    style: ButtonStyle,
    shape: Shape,
    colors: ButtonColors,
    divider: Modifier
) {
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val own = button.colors ?: button.variant?.colors() ?: colors
    // The focus ring is drawn around the button, over its neighbours: the button that has the focus is drawn last.
    val modifier = Modifier.zIndex(if (focused) 1f else 0f).then(divider)
    // Attached, the group reserves the touch target and the button none, and the group draws the one edge there is.
    val touchTarget = if (attached) 0.dp else PantrixTheme.platform.minTouchTarget
    val painted = if (attached && colors.border.isSpecified) own.copy(border = Color.Unspecified) else own
    val text = button.text
    val icon = button.icon
    if (text != null) {
        val iconSize = style.forSize(size).iconSize
        LabelledButton(
            text = text,
            onClick = button.onClick,
            modifier = modifier,
            variant = button.variant ?: variant,
            size = size,
            enabled = enabled && button.enabled,
            loading = button.loading,
            fullWidth = false,
            leadingIcon = icon?.let {
                {
                    PantrixIcon(
                        imageVector = it,
                        contentDescription = null,
                        size = iconSize.toDp()
                    )
                }
            },
            trailingIcon = null,
            style = style,
            shape = shape,
            colors = painted,
            contentDescription = button.contentDescription,
            form = null,
            tag = tag,
            touchTarget = touchTarget,
            interactionSource = source
        )
    } else if (icon != null) {
        IconOnlyButton(
            imageVector = icon,
            contentDescription = button.contentDescription,
            onClick = button.onClick,
            modifier = modifier,
            variant = button.variant ?: variant,
            size = size,
            enabled = enabled && button.enabled,
            shape = shape,
            colors = painted,
            tag = tag,
            touchTarget = touchTarget,
            interactionSource = source,
            insetRing = false,
            style = style.asIconButtonStyle()
        )
    }
}

/**
 * The button's style in a group. Attached, a button does not shrink while it is held: it would come away from the
 * buttons beside it, and from the group's edge.
 */
@Composable
private fun buttonStyleIn(attached: Boolean): ButtonStyle {
    val style = PantrixTheme.style(ButtonStyle)
    return remember(style, attached) { if (attached) style.merge(ButtonStyle(pressedScale = 1f)) else style }
}

/**
 * The colour of the one edge an attached group has, or unspecified for a group that has none: the border of its
 * colours, or [disabled] while the whole group is, as a button's own edge would be.
 */
private fun ButtonColors.edgeOfTheGroup(
    attached: Boolean,
    enabled: Boolean,
    disabled: Color
): Color = when {
    !attached || !border.isSpecified -> Color.Unspecified
    enabled -> border
    else -> disabled
}

/**
 * The line between this button and the one before it, drawn over the button's own edge and not laid out between the
 * two: at its start in a row, which is its right edge right to left, and at its top in a column.
 */
private fun Modifier.dividedFromThePrevious(
    color: Color,
    width: Dp,
    horizontal: Boolean
): Modifier = drawWithContent {
    drawContent()
    val thickness = width.toPx()
    // A divider of no width is none: Compose would draw it a hairline wide.
    if (thickness <= 0f) return@drawWithContent
    if (horizontal) {
        val x = if (layoutDirection == LayoutDirection.Rtl) size.width - thickness / 2 else thickness / 2
        drawLine(color, Offset(x, 0f), Offset(x, size.height), thickness)
    } else {
        drawLine(color, Offset(0f, thickness / 2), Offset(size.width, thickness / 2), thickness)
    }
}

/**
 * The part of this shape a button of an attached group has: the corners at the group's start for the [first] button
 * and at its end for the [last], and square corners where it touches another. A shape without corners of its own
 * gives a rectangle: the group is cut to the shape as a whole.
 */
private fun Shape.partOf(
    first: Boolean,
    last: Boolean,
    horizontal: Boolean
): Shape {
    if (this !is CornerBasedShape) return RectangleShape
    val square = CornerSize(0.dp)
    return if (horizontal) {
        copy(
            topStart = if (first) topStart else square,
            bottomStart = if (first) bottomStart else square,
            topEnd = if (last) topEnd else square,
            bottomEnd = if (last) bottomEnd else square
        )
    } else {
        copy(
            topStart = if (first) topStart else square,
            topEnd = if (first) topEnd else square,
            bottomStart = if (last) bottomStart else square,
            bottomEnd = if (last) bottomEnd else square
        )
    }
}

/**
 * The size of the button at the group's end, as the last layout made it: what the group's corners go by. The buttons
 * of a group are all as long across it, so one of them stands for both ends.
 */
@Stable
private class EndButton {
    var size by mutableStateOf(IntSize.Zero)
}

/**
 * [shape] around the whole group, with each corner as large as it is on the button at that end.
 *
 * A corner that is a share of the size, as a pill's is, is a share of one button's size on the button, and would be a
 * share of the whole group's around the group: a column of buttons would have corners far rounder than its first and
 * its last button.
 */
@Immutable
private class GroupOutline(
    private val shape: CornerBasedShape,
    private val end: EndButton
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val button = end.size.toSize()

        fun CornerSize.onTheButton(): CornerSize = CornerSize(toPx(button, density))
        return shape.copy(
            topStart = shape.topStart.onTheButton(),
            topEnd = shape.topEnd.onTheButton(),
            bottomEnd = shape.bottomEnd.onTheButton(),
            bottomStart = shape.bottomStart.onTheButton()
        ).createOutline(size, layoutDirection, density)
    }
}

/**
 * Lays the buttons out along the group, touching or [gap] apart, and tells [end] how large the first one came out.
 *
 * Their lengths are worked out from what they say before any is measured. In a row each is as wide as its label, as
 * long as they fit; in a room too narrow, the short ones keep their width and the long ones share what is left, the
 * way a segment button's segments do. With [equalWidth] they share the room. In a column they are as wide as the
 * widest. Each is at least [touchTarget] long along the group: attached, where it keeps no room of its own, and
 * apart, where the room it keeps is that long already. Attached, what a group is given beyond its buttons is shared
 * between them, so that its edge is around buttons and not around room.
 */
private class ButtonGroupMeasurePolicy(
    private val horizontal: Boolean,
    private val equalWidth: Boolean,
    private val attached: Boolean,
    private val gap: Dp,
    private val touchTarget: Dp,
    private val end: EndButton
) : MeasurePolicy {
    override fun MeasureScope.measure(
        measurables: List<Measurable>,
        constraints: Constraints
    ): MeasureResult {
        val between = if (attached) 0 else gap.roundToPx()
        val gaps = between * (measurables.size - 1)
        val placeables = if (horizontal) {
            row(measurables, constraints, gaps)
        } else {
            column(measurables, constraints)
        }
        val along = placeables.sumOf { if (horizontal) it.width else it.height } + gaps
        val across = placeables.maxOf { if (horizontal) it.height else it.width }
        val width = (if (horizontal) along else across).coerceIn(constraints.minWidth, constraints.maxWidth)
        val height = (if (horizontal) across else along).coerceIn(constraints.minHeight, constraints.maxHeight)
        return layout(width, height) {
            var at = 0
            placeables.forEach { placeable ->
                if (horizontal) placeable.placeRelative(at, 0) else placeable.placeRelative(0, at)
                at += between + if (horizontal) placeable.width else placeable.height
            }
            end.size = IntSize(placeables.first().width, placeables.first().height)
        }
    }

    /** The buttons of a row, measured: each as wide as worked out, and as tall as the group is given at least. */
    private fun MeasureScope.row(
        measurables: List<Measurable>,
        constraints: Constraints,
        gaps: Int
    ): List<Placeable> {
        val least = touchTarget.roundToPx()
        val natural = measurables.map { maxOf(it.maxIntrinsicWidth(Constraints.Infinity), least) }
        val room = if (constraints.hasBoundedWidth) (constraints.maxWidth - gaps).coerceAtLeast(0) else UNBOUNDED
        val fitted = when {
            !equalWidth -> fairWidths(natural, room, equal = false)
            room == UNBOUNDED -> List(natural.size) { natural.max() }
            else -> fairWidths(natural, room, equal = true)
        }
        val widths = if (attached) fitted.stretchedTo(constraints.minWidth) else fitted
        // Apart, a button's width has the room it keeps around itself in it: it is given that much, and not made to
        // fill it, unless the buttons share the group's width.
        val filled = attached || equalWidth
        // Attached, the buttons are all as tall as the tallest: a label in large type makes its button taller, and an
        // icon alone beside it would stand short of the group's edge.
        val tallest = if (attached) measurables.indices.maxOf { measurables[it].maxIntrinsicHeight(widths[it]) } else 0
        return measurables.mapIndexed { index, measurable ->
            measurable.measure(
                Constraints(
                    minWidth = if (filled) widths[index] else 0,
                    maxWidth = widths[index],
                    minHeight = maxOf(constraints.minHeight, tallest).coerceAtMost(constraints.maxHeight),
                    maxHeight = constraints.maxHeight
                )
            )
        }
    }

    /** The buttons of a column, measured: all as wide as the widest of them, or as the group is given. */
    private fun MeasureScope.column(
        measurables: List<Measurable>,
        constraints: Constraints
    ): List<Placeable> {
        val widest = measurables.maxOf { it.maxIntrinsicWidth(Constraints.Infinity) }
        val width = widest.coerceIn(constraints.minWidth, constraints.maxWidth)
        val natural = measurables.map { maxOf(it.maxIntrinsicHeight(width), touchTarget.roundToPx()) }
        val heights = natural.stretchedTo(constraints.minHeight)
        return measurables.mapIndexed { index, measurable ->
            // Apart, a button's height has the room it keeps around itself in it, which it is not made to fill: it
            // stays as tall as it is, whatever the group is given.
            val least = if (attached) heights[index] else 0
            measurable.measure(Constraints(width, width, least, heights[index]))
        }
    }
}

/** These lengths with what [least] has over their sum shared between them, the first ones a pixel longer. */
private fun List<Int>.stretchedTo(least: Int): List<Int> {
    val extra = least - sum()
    return if (extra <= 0) {
        this
    } else {
        mapIndexed { index, length -> length + extra / size + if (index < extra % size) 1 else 0 }
    }
}

/** A room without an end, as the width of one is given. */
private const val UNBOUNDED = Constraints.Infinity

private val HAIRLINE = Dp(1f)
