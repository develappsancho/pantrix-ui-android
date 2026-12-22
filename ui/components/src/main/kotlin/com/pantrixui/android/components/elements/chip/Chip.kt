package com.pantrixui.android.components.elements.chip

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.util.fastFirst
import androidx.compose.ui.util.fastFirstOrNull
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixComponentPart
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.common.edge
import com.pantrixui.android.components.common.underAPointer
import com.pantrixui.android.components.elements.focus.focusRingWhereItStands
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.a11y.minTouchTarget
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.diagnostics.checkName
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.platform.HapticType
import com.pantrixui.android.foundation.primitives.pantrixPressIndicationWithColor
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor
import com.pantrixui.android.foundation.token.iconsize.toDp
import com.pantrixui.android.foundation.token.style.toShape
import com.pantrixui.android.foundation.token.typography.ProvidePantrixTextStyle

/**
 * A chip: a compact action, or an item the user put in and can take out again, such as a recipient, a tag or an
 * applied filter.
 *
 * It is as tall as its style says and as wide as its icon, its label and its remove button need, with the theme's
 * touch target reserved around it. A label too long for the room the chip is given ends in an ellipsis, and the
 * remove button stays whole beside it. A label set larger than the chip, at a large font scale, makes the chip
 * taller. In a chip made wider than it needs, the icon and the label are in the middle, as a button's are, and the
 * remove button is at the end.
 *
 * With [onClick] the chip is a button, named by its label. Without, it only shows a value: one item for a screen
 * reader, which takes no press and no focus, and keeps its remove button when [onRemove] is given.
 *
 * [onRemove] puts a remove button at the chip's end: a target of its own, as tall as the chip, that a screen reader
 * hears with the label, "Remove Kotlin", so that the buttons of a row can be told apart. The chip does not take
 * itself out: the callback does.
 *
 * A chip can show what is its own before and after its label: [leading] in the icon's place, as a quieter word
 * before an applied filter, `where device_brand = Samsung`, and [trailing] after the label, before the remove
 * button. Both are given the icon's colour, the quieter one, and text in them a count's type. A screen reader hears
 * what they write with the label.
 *
 * @param label the chip's text, and its name for a screen reader.
 * @param onClick called when the chip is pressed. Null makes a chip that only shows a value.
 * @param modifier the chip's modifier, outside the touch target it reserves.
 * @param leadingIcon an icon before the label, in the style's icon size.
 * @param onRemove called when the remove button is pressed. Null leaves the button out.
 * @param enabled whether the chip and its remove button can be pressed. A chip that cannot is drawn in the disabled
 *   colours and says so.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets change.
 * @param colors this chip's own colours: the ones it sets, with the theme's for the rest. A disabled chip keeps the
 *   theme's.
 * @param interactionSource the chip's interactions, hoisted. It keeps a source of its own when this is null, and the
 *   remove button always has its own.
 * @param leading what stands before the label in place of [leadingIcon], with the icon's room on both of its sides,
 *   in the icon's colour: a mark, or a word as wide as it is. Null leaves the icon as it is.
 * @param trailing what follows the label at the icon's distance, before the remove button, in the icon's colour and
 *   a count's type. It takes its room before the label, which gives way where the chip is narrow.
 * @param tagKey the chip's automation key: the chip is `Chip_<tagKey>` and its remove button `ChipRemove_<tagKey>`.
 *   A press is reported as a `Chip` event, `click` or `remove`, which never carries the label.
 */
@PantrixComponent(
    name = "Chip",
    category = "elements",
    description = "A compact action, a filter that is on or off, or an item with a remove button, in Material 3's " +
        "geometry.",
    keywords = ["pill", "filter chip", "input chip", "token", "removable tag", "choice chip"]
)
@PantrixExample(
    title = "A filter",
    code = """
var inStock by rememberSaveable { mutableStateOf(false) }
PantrixChip(
    label = stringResource(R.string.in_stock),
    selected = inStock,
    onSelectedChange = { inStock = it },
    tagKey = "in_stock"
)
"""
)
@PantrixExample(
    title = "Removable recipients",
    code = """
FlowRow(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
    recipients.forEach { recipient ->
        PantrixChip(
            label = recipient.name,
            onClick = null,
            onRemove = { onRemoveRecipient(recipient) },
            tagKey = "recipient_" + recipient.id
        )
    }
}
"""
)
@PantrixExample(
    title = "An action with an icon",
    code = """
PantrixChip(
    label = stringResource(R.string.add_to_calendar),
    onClick = onAddToCalendar,
    leadingIcon = PantrixIcons.Calendar,
    tagKey = "add_to_calendar"
)
"""
)
@PantrixExample(
    title = "Filters of kinds that each have a colour, with a mark and a count",
    code = """
FlowRow(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
    types.forEach { type ->
        PantrixChip(
            label = type.name,
            selected = type.key in shown,
            onSelectedChange = { on -> onShownChange(if (on) shown + type.key else shown - type.key) },
            leading = { Box(Modifier.size(6.dp).background(type.color, CircleShape)) },
            trailing = { PantrixText(type.count) },
            tagKey = "type_" + type.key
        )
    }
}
"""
)
@PantrixExample(
    title = "A filter that is on in colours of its own",
    code = """
val success = PantrixTheme.colors.success
PantrixChip(
    label = stringResource(R.string.in_stock),
    selected = inStock,
    onSelectedChange = { inStock = it },
    colors = ChipColors(selectedContainer = success.container, selectedContent = success.onContainer),
    tagKey = "in_stock"
)
"""
)
@Composable
public fun PantrixChip(
    label: String,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    onRemove: (() -> Unit)? = null,
    enabled: Boolean = true,
    style: ChipStyle? = null,
    colors: ChipColors? = null,
    interactionSource: MutableInteractionSource? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    tagKey: String? = null
) {
    val resolved = PantrixTheme.style(ChipStyle, style)
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val theme = PantrixTheme.colors
    val own = colors.orTheme()
    val paint = remember(theme, own, enabled) { ChipPaint.of(theme, own, selected = false, enabled = enabled) }
    val tag = rememberPantrixTestTag("Chip", tagKey = tagKey)
    val removeTag = rememberPantrixTestTag("ChipRemove", tagKey = tagKey)
    val report = rememberChipReport(tag)
    val pressed = if (onClick == null) {
        // A value with nothing to press is still one item, and not a label with a button astray beside it.
        Modifier.semantics(mergeDescendants = true) { if (!enabled) disabled() }
    } else {
        Modifier.underAPointer(source, paint.content).clickable(
            source,
            pantrixPressIndicationWithColor(paint.content),
            enabled,
            role = Role.Button
        ) {
            report("click", emptyMap())
            onClick()
        }
    }

    // The cross's ring is drawn inside the chip: on the chip's fill, or on what the chip stands on where it has none.
    val ring = if (paint.container == Color.Transparent) focusRingWhereItStands() else paint.icon
    val remove: (@Composable () -> Unit)? = onRemove?.let {
        {
            RemoveButton(label, resolved, enabled, paint.icon, ring, removeTag) {
                report("remove", emptyMap())
                onRemove()
            }
        }
    }
    val slots = if (leading == null && trailing == null) null else ChipSlots(leading, trailing, boundLeading = false)
    ChipFrame(label, resolved, paint, tag, leadingIcon, source, pressed, modifier, remove, slots)
}

/**
 * A filter: a chip that is on or off.
 *
 * Selected, it is filled in the primary role's container and shows a tick in place of [leadingIcon]. The tick, and
 * not the fill alone, says it is on, for whoever cannot tell the two colours apart. A screen reader hears a checkbox
 * that is selected or not. A change is felt, as a switch's is.
 *
 * A filter can show what is its own before and after its label. [leading] stands where the icon would, in place of
 * the tick, on and off alike: a mark of the kind the filter keeps, such as a dot in an event type's colour, while the
 * fill and the edge say that it is on. [trailing] follows the label, as how many there are of that kind. Both are
 * given the icon's colour, and text in them a count's type. The chip stays one target: a screen reader hears what
 * the slots write with the label, and nothing of a mark that says nothing.
 *
 * Without [onSelectedChange] the filter is read-only: it takes no press and no focus, and still says its name and
 * whether it is on.
 *
 * @param label the chip's text, and its name for a screen reader.
 * @param selected whether the filter is on.
 * @param onSelectedChange called with the value the user asks for, the opposite of [selected]. The chip changes
 *   nothing by itself: it is on when [selected] says so. Null makes it read-only.
 * @param modifier the chip's modifier, outside the touch target it reserves.
 * @param leadingIcon an icon before the label, in the style's icon size. A selected chip shows a tick in its place.
 *   [leading] stands in its place where both are given.
 * @param enabled whether the chip can be pressed. A chip that cannot is drawn in the disabled colours and says so.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets change.
 * @param colors this chip's own colours: the ones it sets, with the theme's for the rest. A disabled chip keeps the
 *   theme's.
 * @param interactionSource the chip's interactions, hoisted. It keeps a source of its own when this is null.
 * @param leading what stands before the label in place of [leadingIcon] and of the tick, on and off alike: no larger
 *   than the style's icon size, with the icon's room on both of its sides, in the icon's colour. Null leaves the icon
 *   and the tick as they are.
 * @param trailing what follows the label at the icon's distance, as large as it is, in the icon's colour and a count's
 *   type: how many there are of what the filter keeps. It takes its room before the label, which gives way where the
 *   chip is narrow.
 * @param tagKey the chip's automation key: the chip is `Chip_<tagKey>`. A change is reported as a `Chip` event,
 *   `toggle`, which carries the value asked for and never the label.
 */
@Composable
public fun PantrixChip(
    label: String,
    selected: Boolean,
    onSelectedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
    style: ChipStyle? = null,
    colors: ChipColors? = null,
    interactionSource: MutableInteractionSource? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    tagKey: String? = null
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val theme = PantrixTheme.colors
    val haptics = PantrixTheme.haptics
    val own = colors.orTheme()
    val paint = remember(theme, own, selected, enabled) { ChipPaint.of(theme, own, selected, enabled) }
    val tag = rememberPantrixTestTag("Chip", tagKey = tagKey)
    val report = rememberChipReport(tag)
    val toggled = if (onSelectedChange == null) {
        // Set here and not left to the toggle, so that a filter that cannot be pressed says as much as one that can.
        Modifier.semantics(mergeDescendants = true) {
            this.selected = selected
            role = Role.Checkbox
            if (!enabled) disabled()
        }
    } else {
        Modifier.underAPointer(source, paint.content).selectable(
            selected,
            source,
            pantrixPressIndicationWithColor(paint.content),
            enabled,
            Role.Checkbox
        ) {
            val asked = !selected
            haptics.perform(if (asked) HapticType.ToggleOn else HapticType.ToggleOff)
            report("toggle", mapOf("selected" to asked.toString()))
            onSelectedChange(asked)
        }
    }

    ChipFrame(
        label = label,
        style = PantrixTheme.style(ChipStyle, style),
        colors = paint,
        tag = tag,
        // What the caller puts before the label says what the chip is, on and off alike: the fill says that it is on.
        leadingIcon = if (selected && leading == null) PantrixIcons.Check else leadingIcon,
        source = source,
        interaction = toggled,
        modifier = modifier,
        trailing = null,
        slots = ChipSlots(leading, trailing)
    )
}

/**
 * A choice: one chip of a row in which one is chosen, as a list's filters offer a status or a platform, or a page its
 * range of days.
 *
 * Chosen, it is filled in the primary role's container, inside the edge [ChipColors.selectedBorder] gives where one is
 * given, and shows no tick: it is no filter that is on, and a row of ticks would say that several are. A screen reader
 * hears a radio button, chosen or not, one of the row's when the row is a `selectableGroup`. A press on the chosen chip
 * does nothing; one on another chooses it, and is felt as a radio button's is.
 *
 * Before its label the chip shows [leadingIcon], or what the caller puts in [leading]: a mark of a colour of its own,
 * a platform's, a state's. After its label, [trailing] says what the caller puts there, as how many there are of what
 * the choice keeps. Both are given the icon's quieter colour, and text in them a count's type. The chip stays one
 * target: a screen reader hears what the slots write with the label, and nothing of a mark that says nothing.
 *
 * The chips of a row are laid out by the caller, in a `Row` that scrolls or a `FlowRow` that wraps, which takes
 * `Modifier.selectableGroup()` so that a screen reader hears them as one group.
 *
 * @param label the chip's text, and its name for a screen reader.
 * @param selected whether the chip is the one chosen.
 * @param onSelect called when the chip is pressed while it is not chosen. The chip changes nothing by itself: it is
 *   chosen when [selected] says so. Null makes it read-only: it takes no press and no focus, and still says its name
 *   and whether it is chosen.
 * @param modifier the chip's modifier, outside the touch target it reserves.
 * @param leadingIcon an icon before the label, in the style's icon size. [leading] stands in its place where both are
 *   given.
 * @param enabled whether the chip can be pressed. A chip that cannot is drawn in the disabled colours and says so.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets change.
 * @param colors this chip's own colours: the ones it sets, with the theme's for the rest. A disabled chip keeps the
 *   theme's.
 * @param interactionSource the chip's interactions, hoisted. It keeps a source of its own when this is null.
 * @param leading what stands before the label in place of [leadingIcon]: no larger than the style's icon size, with
 *   the icon's room on both of its sides, in the icon's colour. Null leaves the icon as it is.
 * @param trailing what follows the label at the icon's distance, as large as it is, in the icon's colour and a count's
 *   type: how many there are of what the choice keeps. It takes its room before the label, which gives way where the
 *   chip is narrow.
 * @param tagKey the chip's automation key: the chip is `Chip_<tagKey>`. A choice is reported as a `Chip` event,
 *   `select`, which never carries the label.
 */
@PantrixComponentPart(of = "Chip")
@Composable
public fun PantrixChoiceChip(
    label: String,
    selected: Boolean,
    onSelect: (() -> Unit)?,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
    style: ChipStyle? = null,
    colors: ChipColors? = null,
    interactionSource: MutableInteractionSource? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    tagKey: String? = null
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val theme = PantrixTheme.colors
    val haptics = PantrixTheme.haptics
    val own = colors.orTheme()
    val paint = remember(theme, own, selected, enabled) { ChipPaint.of(theme, own, selected, enabled) }
    val tag = rememberPantrixTestTag("Chip", tagKey = tagKey)
    val report = rememberChipReport(tag)
    val chosen = if (onSelect == null) {
        // Set here and not left to the selection, so that a choice that cannot be pressed says as much as one that can.
        Modifier.semantics(mergeDescendants = true) {
            this.selected = selected
            role = Role.RadioButton
            if (!enabled) disabled()
        }
    } else {
        Modifier.underAPointer(source, paint.content).selectable(
            selected,
            source,
            pantrixPressIndicationWithColor(paint.content),
            enabled,
            Role.RadioButton
        ) {
            if (!selected) {
                haptics.perform(HapticType.Selection)
                report("select", emptyMap())
                onSelect()
            }
        }
    }

    ChipFrame(
        label = label,
        style = PantrixTheme.style(ChipStyle, style),
        colors = paint,
        tag = tag,
        leadingIcon = leadingIcon,
        source = source,
        interaction = chosen,
        modifier = modifier,
        trailing = null,
        slots = ChipSlots(leading, trailing)
    )
}

/**
 * The chip itself: its shape, its fill and its edge, and in it the icon, the label and what [trailing] puts at the
 * end, if anything. [interaction] is what a press on it does, and what a screen reader hears it as.
 */
@SuppressLint("ModifierParameter") // What a press on the chip does: the caller's own is the one named modifier.
@Composable
private fun ChipFrame(
    label: String,
    style: ChipStyle,
    colors: ChipPaint,
    tag: String?,
    leadingIcon: ImageVector?,
    source: MutableInteractionSource,
    interaction: Modifier,
    modifier: Modifier,
    trailing: (@Composable () -> Unit)?,
    slots: ChipSlots? = null
) {
    val shape = style.shape.toShape()
    val platform = PantrixTheme.platform
    Layout(
        content = {
            if (slots?.leading != null) {
                OwnSlot(ChipSlot.Icon, style, colors, bound = slots.boundLeading, slots.leading)
            } else if (leadingIcon != null) {
                PantrixIcon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    modifier = Modifier.layoutId(ChipSlot.Icon),
                    size = style.iconSize.toDp(),
                    tint = colors.icon
                )
            }
            PantrixText(
                text = label,
                modifier = Modifier.layoutId(ChipSlot.Label),
                style = style.labelText(),
                color = colors.content,
                maxLines = 1,
                role = TextRole.Label
            )
            slots?.trailing?.let { OwnSlot(ChipSlot.Trailing, style, colors, bound = false, it) }
            trailing?.invoke()
        },
        modifier = modifier
            .pantrixTestTag(tag)
            .checkName("Chip", label)
            .checkContrast("Chip") {
                if (!colors.enabled) return@checkContrast emptyList()
                listOfNotNull(
                    ContrastPair("content on container", colors.content, colors.container, ContrastNeed.Text),
                    ContrastPair("icon on container", colors.icon, colors.container, ContrastNeed.Mark)
                        .takeIf { leadingIcon != null },
                    ContrastPair("count on container", colors.icon, colors.container, ContrastNeed.Text)
                        .takeIf { slots?.trailing != null || (slots?.leading != null && !slots.boundLeading) }
                )
            }
            // Outermost, so that the room it reserves is not cut by the shape below. A chip that reserves none is
            // still reached by a press in the target around it, as the theme's view configuration has it.
            .thenIf(style.reservesTouchTarget != false) { minTouchTarget(platform.minTouchTarget) }
            // Before the clip, which would cut off the ring drawn outside the chip.
            .focusRing(source, shape, focusRingWhereItStands(), platform.focusRingWidth)
            // The clip shapes the fill, the press drawn over it, and the remove button at the chip's end.
            .clip(shape)
            .background(colors.container)
            .thenIf(colors.border != Color.Transparent) {
                edge(style.borderWidth, colors.border, shape, style.borderDash)
            }
            .then(interaction),
        measurePolicy = run {
            val removeIcon = style.iconSize.toDp()
            remember(style, removeIcon) { ChipMeasurePolicy(style, removeIcon) }
        }
    )
}

/**
 * What a chip's caller puts before its label and after it.
 *
 * @property leading What stands where the icon would.
 * @property trailing What follows the label.
 * @property boundLeading Whether [leading] is no larger than an icon: a filter's mark is, an action chip's word is not.
 */
@Immutable
private class ChipSlots(
    val leading: (@Composable () -> Unit)?,
    val trailing: (@Composable () -> Unit)?,
    val boundLeading: Boolean = true
)

/**
 * What the caller puts in the chip's [slot]: in the icon's colour, text in a count's type, and no larger than the
 * style's icon size where it is [bound], centred in that.
 */
@Composable
private fun OwnSlot(
    slot: ChipSlot,
    style: ChipStyle,
    colors: ChipPaint,
    bound: Boolean,
    content: @Composable () -> Unit
) {
    val most = style.iconSize.toDp()
    Box(
        modifier = Modifier.layoutId(slot).thenIf(bound) { sizeIn(maxWidth = most, maxHeight = most) },
        contentAlignment = Alignment.Center
    ) {
        ProvidePantrixContentColor(colors.icon) {
            ProvidePantrixTextStyle(style.countText(), content)
        }
    }
}

/**
 * The button that takes the chip out: the chip's end, as tall as the chip and as wide as the cross with the room on
 * both of its sides, so that there is more to hit than the cross. A finger has the theme's touch target around it, as
 * around any small target: a little way over the end of the label, and past the chip's edges.
 *
 * It is one leaf for a screen reader, which hears what it removes. The cross is a picture of that, and no node of its
 * own. The focus ring goes around the cross, inside the chip, which would cut off a ring around the button.
 */
@Composable
private fun RemoveButton(
    label: String,
    style: ChipStyle,
    enabled: Boolean,
    tint: Color,
    ring: Color,
    tag: String?,
    onRemove: () -> Unit
) {
    val source = remember { MutableInteractionSource() }
    val platform = PantrixTheme.platform
    val description = PantrixTheme.strings.remove(label)
    Box(
        modifier = Modifier
            .layoutId(ChipSlot.Remove)
            .pantrixTestTag(tag)
            .clip(CircleShape)
            .underAPointer(source, tint)
            .clickable(source, pantrixPressIndicationWithColor(tint), enabled, role = Role.Button, onClick = onRemove)
            .clearAndSetSemantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        PantrixIcon(
            imageVector = PantrixIcons.Close,
            contentDescription = null,
            modifier = Modifier.focusRing(source, CircleShape, ring, platform.focusRingWidth),
            size = style.iconSize.toDp(),
            tint = tint
        )
    }
}

/** Reports a press on the chip [tag] as a `Chip` event: its action and its values, and never the chip's label. */
@Composable
private fun rememberChipReport(tag: String?): (String, Map<String, String>) -> Unit {
    val analytics = PantrixTheme.analytics
    val screen = LocalTestScope.current
    return remember(analytics, screen, tag) {
        { action, props -> analytics.track(PantrixUiEvent("Chip", action, tag, screen, props)) }
    }
}

/** The parts of a chip, as its layout tells them apart. */
private enum class ChipSlot { Icon, Label, Trailing, Remove }

/**
 * Lays a chip out: the icon or what the caller puts there, the label, what the caller puts after it, and the remove
 * button in a row, with the room [style] puts around them.
 *
 * The icon, what follows the label and the remove button take their room first and the label is given what is left,
 * so a long label gives way and they stay whole. In a row that scrolls, where the chip may be as wide as it likes, the
 * label is as wide as its text. The chip is as tall as the style says, or as its label where that is taller.
 */
private class ChipMeasurePolicy(private val style: ChipStyle, private val removeIcon: Dp) : MeasurePolicy {
    override fun MeasureScope.measure(
        measurables: List<Measurable>,
        constraints: Constraints
    ): MeasureResult {
        val icon = measurables.fastFirstOrNull { it.layoutId == ChipSlot.Icon }?.measure(Constraints())
        val after = measurables.fastFirstOrNull { it.layoutId == ChipSlot.Trailing }?.measure(Constraints())
        val remove = measurables.fastFirstOrNull { it.layoutId == ChipSlot.Remove }
        val edge = style.horizontalPadding.roundToPx()
        val beside = style.iconPadding.roundToPx()
        // What each end takes: the room to the edge, or an icon with the room on both of its sides.
        val start = if (icon == null) edge else beside + icon.width + beside
        val end = if (remove == null) edge else beside + removeIcon.roundToPx() + beside
        // What follows the label stands at the icon's distance, and takes its room before the label.
        val counted = if (after == null) 0 else beside + after.width
        val room = if (constraints.hasBoundedWidth) {
            constraints.maxWidth - start - end - counted
        } else {
            Constraints.Infinity
        }
        // Of any height: a label taller than a chip made low is cut evenly at its top and its bottom.
        val label = measurables.fastFirst { it.layoutId == ChipSlot.Label }
            .measure(Constraints(maxWidth = room.coerceAtLeast(0)))
        val width = (start + label.width + counted + end).coerceIn(constraints.minWidth, constraints.maxWidth)
        val height = maxOf(style.height.roundToPx(), label.height)
            .coerceIn(constraints.minHeight, constraints.maxHeight)
        val button = remove?.measure(Constraints.fixed(end.coerceAtMost(width), height))
        // In a chip wider than it needs, the icon and the label are in the middle of the room before the button.
        val spare = ((width - start - label.width - counted - end) / 2).coerceAtLeast(0)
        return layout(width, height) {
            icon?.placeRelative(spare + beside, (height - icon.height) / 2)
            label.placeRelative(spare + start, (height - label.height) / 2)
            after?.placeRelative(spare + start + label.width + beside, (height - after.height) / 2)
            button?.placeRelative(width - button.width, 0)
        }
    }
}

/**
 * What a chip is drawn in.
 *
 * @property container The fill: none, for a chip that is not selected.
 * @property content The label's colour, and the tick's.
 * @property icon The leading icon's colour, and the remove button's cross.
 * @property border The edge's colour: none, for a chip that is filled.
 * @property enabled Whether the chip can be pressed, and is read; a disabled one is drawn in the theme's colours.
 */
@Immutable
private class ChipPaint(
    val container: Color,
    val content: Color,
    val icon: Color,
    val border: Color,
    val enabled: Boolean
) {
    companion object {
        /**
         * The colours of a chip in the state it is in. One that can be pressed is drawn in its [own]: by default its
         * edge is the theme's border, the colour of a control's boundary, and not the fainter divider's. One that
         * cannot is drawn in the theme's colours, whatever its own are: a selected one in the disabled fill and its
         * pair, and one that is not, which has no fill, in the disabled text colour inside the theme's soft edge. Its
         * label says that it cannot be pressed: an edge in the disabled content colour would stand out more than the
         * edge of a chip that can.
         */
        fun of(
            theme: PantrixColors,
            own: ChipColors,
            selected: Boolean,
            enabled: Boolean
        ): ChipPaint {
            val disabled = theme.disabledContent
            val disabledText = theme.textDisabled
            val on = own.selectedContent
            return when {
                !enabled && selected -> ChipPaint(theme.disabledContainer, disabled, disabled, Color.Transparent, false)
                !enabled -> ChipPaint(Color.Transparent, disabledText, disabledText, theme.border, false)
                selected -> ChipPaint(own.selectedContainer, on, on, own.selectedBorder, true)
                else -> ChipPaint(own.container, own.content, own.icon, own.border, true)
            }
        }
    }
}
