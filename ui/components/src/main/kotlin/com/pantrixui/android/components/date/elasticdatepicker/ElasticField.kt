package com.pantrixui.android.components.date.elasticdatepicker

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.common.Said
import com.pantrixui.android.components.common.underAPointer
import com.pantrixui.android.components.elements.button.ButtonColors
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.button.colors
import com.pantrixui.android.components.elements.focus.focusRingWhereItStands
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.components.elements.selection.rememberPartTestTag
import com.pantrixui.android.components.elements.spinner.PantrixSpinner
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.primitives.pantrixPressIndicationWithColor
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.testing.derivedTagKey
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.style.toShape

/**
 * The picker as it stands in a screen: the field, the button beside it and the time window buttons where it has them,
 * as wide as it is given up to the style's `maxWidth`, or as wide as it needs where the style says it does not fill
 * its width. Where that is narrower than [NARROW], a button in words is its icon alone. Where the time window buttons
 * would leave the field and the button beside it less than [LEAST], they go under them. A field of the quick menu's
 * button alone, or of the refresh by itself alone, is as wide as it needs. A screen reader is told politely when an
 * edit begins to wait. A press on any of it while a panel is open does what it presses, and the panel closes after it
 * ([FieldPresses]).
 */
@Composable
internal fun ElasticField(
    model: ElasticModel,
    acts: ElasticActs,
    modifier: Modifier
) {
    val layout = model.options.layout
    BoxWithConstraints(
        modifier
            .widthIn(max = model.style.maxWidth)
            .thenIf(condition = layout == ElasticDatePickerLayout.Full && model.fills) { fillMaxWidth() }
            .pantrixTestTag(model.tag)
            .checkContrast("ElasticDatePicker") {
                if (!model.options.enabled) return@checkContrast emptyList()
                val paint = model.paint
                listOf(
                    ContrastPair("content on container", paint.content, paint.container, ContrastNeed.Text),
                    ContrastPair("icon on container", paint.icon, paint.container, ContrastNeed.Mark),
                    ContrastPair("active on container", paint.active, paint.container, ContrastNeed.Text),
                    ContrastPair(
                        "pendingContent on pendingContainer",
                        paint.pendingContent,
                        paint.pendingContainer,
                        ContrastNeed.Text
                    ),
                    ContrastPair(
                        "invalidContent on invalidContainer",
                        paint.invalidContent,
                        paint.invalidContainer,
                        ContrastNeed.Text
                    ),
                    ContrastPair(
                        "onPendingButton on pendingButton",
                        paint.onPendingButton,
                        paint.pendingButton,
                        ContrastNeed.Text
                    )
                )
            }
            .tellingPresses(acts.presses)
    ) {
        FieldAndButtons(model, acts, room = maxWidth)
        if (model.waits) Said(PantrixTheme.strings.needsUpdating)
    }
}

/**
 * The field and the buttons beside it, in a [room] this wide: the time window buttons go under them where it is too
 * narrow for all.
 */
@Composable
private fun FieldAndButtons(
    model: ElasticModel,
    acts: ElasticActs,
    room: Dp
) {
    val layout = model.options.layout
    val gap = model.style.gap
    val window = model.timeWindowWidth
    val under = layout == ElasticDatePickerLayout.Full && window > 0.dp && room - gap - window < LEAST
    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            when (layout) {
                ElasticDatePickerLayout.Full -> FieldBox(model, acts, Modifier.thenIf(model.fills) { weight(1f) })
                ElasticDatePickerLayout.QuickSelectOnly -> FieldBox(model, acts, Modifier, rangeShown = false)
                ElasticDatePickerLayout.AutoRefreshOnly -> AutoRefreshField(model, acts)
            }
            if (layout != ElasticDatePickerLayout.AutoRefreshOnly) {
                UpdateButton(model, acts, iconOnly = room < NARROW)
                if (!under) TimeWindowButtons(model, acts)
            }
        }
        if (under) TimeWindowButtons(model, acts)
    }
}

/**
 * The field: the quick menu's button, a line, then the range's name where it has one, or its two ends with an arrow
 * between them and a mark at the end while an edit waits or the ends are out of order, or the words of a picker that
 * takes no choice where it was given them; and the refresh by itself at its end while it runs. Its ground says which.
 * Where the range is not [rangeShown], it is the quick menu's button and the refresh alone.
 */
@Composable
private fun FieldBox(
    model: ElasticModel,
    acts: ElasticActs,
    modifier: Modifier,
    rangeShown: Boolean = true
) {
    val shape = model.style.shape.toShape()
    val enabled = model.options.enabled
    Row(
        modifier = modifier
            .height(model.style.height)
            .clip(shape)
            .background(model.ground())
            .border(BORDER, if (enabled) model.paint.border else model.paint.disabled, shape),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ElasticPanel(model, acts, ElasticOpen.QuickMenu, QUICK_MENU, anchor = {
            QuickMenuButton(model) { acts.open(ElasticOpen.QuickMenu) }
        }) {
            QuickMenu(model, acts)
        }
        if (rangeShown) {
            val line = if (enabled) model.paint.border else model.paint.disabled
            Box(Modifier.width(BORDER).fillMaxHeight().background(line))
            val name = model.name
            val disabledText = model.options.disabledText.takeIf { !enabled }
            val rest = Modifier.thenIf(model.fills) { weight(1f) }
            when {
                disabledText != null -> DisabledWords(model, disabledText, rest)
                name != null -> NameButton(model, name, rest) { acts.open(ElasticOpen.Start) }
                else -> Ends(model, acts, rest)
            }
        }
        AutoRefreshBadge(model, acts)
    }
}

/** What a picker that takes no choice shows in the place of its range: its own words, faint. */
@Composable
private fun DisabledWords(
    model: ElasticModel,
    words: String,
    modifier: Modifier
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .pantrixTestTag(rememberPartTestTag(model.tag, model.tagKey, part = "Text", key = "disabled"))
            .padding(horizontal = model.style.padding),
        contentAlignment = Alignment.CenterStart
    ) {
        PantrixText(
            text = words,
            style = PantrixTheme.typography.label,
            color = model.paint.disabled,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * A field that sets the refresh by itself and nothing else, as Elastic UI's auto refresh only: the refresh's mark and
 * "Auto refresh", a line, and how often or off. A press opens the menu that sets it.
 */
@Composable
private fun AutoRefreshField(
    model: ElasticModel,
    acts: ElasticActs
) {
    val strings = PantrixTheme.strings
    val shape = model.style.shape.toShape()
    val enabled = model.options.enabled
    val refresh = model.options.autoRefresh
    val how = if (refresh == null || refresh.paused) strings.off else strings.inWords(refresh)
    val edge = if (enabled) model.paint.border else model.paint.disabled
    ElasticPanel(model, acts, ElasticOpen.QuickMenu, QUICK_MENU, anchor = {
        val source = remember { MutableInteractionSource() }
        val colour = if (enabled) model.paint.content else model.paint.disabled
        Row(
            modifier = Modifier
                .height(model.style.height)
                .clip(shape)
                .background(if (enabled) model.paint.container else model.paint.disabledContainer)
                .border(BORDER, edge, shape)
                .pantrixTestTag(rememberPartTestTag(model.tag, model.tagKey, part = "Button", key = "auto_refresh"))
                .focusRing(source, shape, focusRingWhereItStands(), PantrixTheme.platform.focusRingWidth, inset = true)
                .underAPointer(source, colour)
                .clickable(
                    interactionSource = source,
                    indication = pantrixPressIndicationWithColor(colour),
                    enabled = enabled,
                    role = Role.Button,
                    onClick = { acts.open(ElasticOpen.QuickMenu) }
                )
                .clearAndSetSemantics { contentDescription = strings.autoRefresh + strings.listSeparator + how },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.padding(horizontal = model.style.padding),
                horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PantrixIcon(
                    imageVector = PantrixIcons.Refresh,
                    contentDescription = null,
                    size = ICON,
                    tint = if (enabled) model.paint.icon else model.paint.disabled
                )
                PantrixText(text = strings.autoRefresh, style = PantrixTheme.typography.label, color = colour)
            }
            Box(Modifier.width(BORDER).fillMaxHeight().background(edge))
            PantrixText(
                text = how,
                modifier = Modifier.padding(horizontal = model.style.padding),
                style = PantrixTheme.typography.label,
                color = colour,
                maxLines = 1
            )
        }
    }) {
        QuickMenu(model, acts)
    }
}

/**
 * The two ends, each half of the room or as wide as its words where the field does not fill its width, the arrow
 * between them, and the field's mark after them.
 */
@Composable
private fun Ends(
    model: ElasticModel,
    acts: ElasticActs,
    modifier: Modifier
) {
    Row(
        modifier = modifier.fillMaxHeight().padding(horizontal = model.style.padding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(model.style.gap)
    ) {
        for (part in ElasticEnd.entries) {
            if (part == ElasticEnd.End) {
                PantrixIcon(
                    imageVector = PantrixIcons.ArrowForward,
                    contentDescription = null,
                    size = ARROW,
                    tint = model.wordsColor(model.paint.icon)
                )
            }
            val panel = if (part == ElasticEnd.Start) ElasticOpen.Start else ElasticOpen.End
            // A popover's anchor takes no weight of its own: the box takes the half and the button fills it.
            Box(Modifier.thenIf(model.fills) { weight(1f) }.fillMaxHeight(), contentAlignment = Alignment.Center) {
                ElasticPanel(
                    model = model,
                    acts = acts,
                    panel = panel,
                    style = END_PANEL,
                    width = endPanelWidth(),
                    tallest = endPanelHeight(),
                    anchor = { EndButton(model, part) { acts.open(panel) } }
                ) {
                    EndPanel(model, acts, part)
                }
            }
        }
        FieldMark(model)
    }
}

/** Whether the field fills the width it is given: unless its style says it does not. */
private val ElasticModel.fills: Boolean get() = style.fillsWidth != false

/** The mark at the field's end: a tick while an edit can be taken, a warning while the ends are out of order. */
@Composable
private fun FieldMark(model: ElasticModel) {
    when {
        !model.options.enabled -> Unit

        !model.valid -> PantrixIcon(
            imageVector = PantrixIcons.Warning,
            contentDescription = null,
            size = MARK,
            tint = model.paint.invalidContent
        )

        model.waits -> PantrixIcon(
            imageVector = PantrixIcons.Success,
            contentDescription = null,
            size = MARK,
            tint = model.paint.pendingContent
        )
    }
}

/** The quick menu's button: the calendar and a chevron, named for a screen reader. */
@Composable
private fun QuickMenuButton(
    model: ElasticModel,
    onClick: () -> Unit
) {
    val source = remember { MutableInteractionSource() }
    val enabled = model.options.enabled
    val tint = if (enabled) model.paint.icon else model.paint.disabled
    val shape = PantrixTheme.shapes.sm
    val name = PantrixTheme.strings.dateQuickSelect
    Row(
        modifier = Modifier
            .fillMaxHeight()
            .pantrixTestTag(rememberPartTestTag(model.tag, model.tagKey, part = "Button", key = "quick_menu"))
            .focusRing(source, shape, focusRingWhereItStands(), PantrixTheme.platform.focusRingWidth, inset = true)
            .underAPointer(source, tint)
            .clickable(
                interactionSource = source,
                indication = pantrixPressIndicationWithColor(tint),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .semantics { contentDescription = name }
            .padding(horizontal = model.style.padding),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixIcon(imageVector = PantrixIcons.Calendar, contentDescription = null, size = ICON, tint = tint)
        PantrixIcon(imageVector = PantrixIcons.ChevronDown, contentDescription = null, size = CHEVRON, tint = tint)
    }
}

/**
 * The range's name, the field's whole width after the quick menu's button, or as wide as its words where the field
 * does not fill its width: a press shows the two ends.
 */
@Composable
private fun NameButton(
    model: ElasticModel,
    name: String,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val strings = PantrixTheme.strings
    val source = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .fillMaxHeight()
            .pantrixTestTag(rememberPartTestTag(model.tag, model.tagKey, part = "Button", key = "name"))
            .focusRing(
                source,
                PantrixTheme.shapes.sm,
                focusRingWhereItStands(),
                PantrixTheme.platform.focusRingWidth,
                inset = true
            )
            .underAPointer(source, model.paint.content)
            .clickable(
                interactionSource = source,
                indication = pantrixPressIndicationWithColor(model.paint.content),
                enabled = model.options.enabled,
                onClickLabel = strings.showDates,
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = model.style.padding),
        contentAlignment = Alignment.CenterStart
    ) {
        PantrixText(
            text = name,
            style = PantrixTheme.typography.label,
            color = model.wordsColor(model.paint.content),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * An end in words, a button that opens its panel, its edge drawn while the panel is open. A screen reader hears its
 * name and its words, and what is the matter with it.
 */
@Composable
private fun EndButton(
    model: ElasticModel,
    part: ElasticEnd,
    onClick: () -> Unit
) {
    val strings = PantrixTheme.strings
    val source = remember { MutableInteractionSource() }
    val edited = model.draft.edits(part, model.range)
    val words = model.wording.end(model.pointOf(part), asEnd = part == ElasticEnd.End)
    val name = if (part == ElasticEnd.Start) strings.startDate else strings.endDate
    val shape = PantrixTheme.shapes.sm
    val open = model.open == if (part == ElasticEnd.Start) ElasticOpen.Start else ElasticOpen.End
    val colour = model.wordsColor(model.paint.content)
    Box(
        modifier = Modifier
            .thenIf(model.fills) { fillMaxWidth() }
            .fillMaxHeight()
            .padding(vertical = PantrixTheme.spacing.xs)
            .pantrixTestTag(rememberPartTestTag(model.tag, model.tagKey, part = "Button", key = part.key))
            .focusRing(source, shape, focusRingWhereItStands(), PantrixTheme.platform.focusRingWidth, inset = true)
            .clip(shape)
            .border(BORDER, if (open) model.paint.active else Color.Transparent, shape)
            .underAPointer(source, colour)
            .clickable(
                interactionSource = source,
                indication = pantrixPressIndicationWithColor(colour),
                enabled = model.options.enabled,
                role = Role.Button,
                onClick = onClick
            )
            // The words stand for what is in the button: its text is not read after them.
            .clearAndSetSemantics {
                contentDescription = name + strings.listSeparator + words
                when {
                    !model.valid -> stateDescription = strings.invalidDate
                    edited -> stateDescription = strings.needsUpdating
                }
            }
            .padding(horizontal = PantrixTheme.spacing.xs),
        contentAlignment = Alignment.Center
    ) {
        PantrixText(
            text = words,
            style = PantrixTheme.typography.label,
            color = colour,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * The button beside the field: Refresh where no edit waits, Update in the success colour where one does, in words with
 * an icon or by the icon alone; spinning while the range loads.
 */
@Composable
private fun UpdateButton(
    model: ElasticModel,
    acts: ElasticActs,
    iconOnly: Boolean
) {
    val strings = PantrixTheme.strings
    val waits = model.waits
    val words = if (waits) strings.update else strings.refresh
    val icon = if (waits) PantrixIcons.ArrowForward else PantrixIcons.Refresh
    val enabled = model.options.enabled && (!waits || model.valid)
    val colours = if (waits && model.valid) {
        ButtonColors(container = model.paint.pendingButton, content = model.paint.onPendingButton)
    } else {
        ButtonVariant.Solid.colors()
    }
    val tagKey = model.tagKey?.let { derivedTagKey(it, "update") }
    when {
        model.options.updateButton == ElasticDatePickerUpdateButton.None -> Unit

        model.options.updateButton == ElasticDatePickerUpdateButton.Text && !iconOnly -> PantrixButton(
            text = words,
            onClick = acts.update,
            enabled = enabled,
            loading = model.busy,
            colors = colours,
            leadingIcon = { PantrixIcon(imageVector = icon, contentDescription = null) },
            tagKey = tagKey
        )

        else -> PantrixIconButton(
            contentDescription = words,
            onClick = acts.update,
            variant = ButtonVariant.Solid,
            enabled = enabled && !model.busy,
            shape = model.style.shape.toShape(),
            colors = colours,
            tagKey = tagKey
        ) {
            if (model.busy) {
                PantrixSpinner(size = ICON, color = colours.content, contentDescription = strings.loading)
            } else {
                PantrixIcon(imageVector = icon, contentDescription = null)
            }
        }
    }
}

/** The field's ground: faint where it takes no choice, then the danger colour, the success colour, or its own. */
private fun ElasticModel.ground(): Color = when {
    !options.enabled -> paint.disabledContainer
    !valid -> paint.invalidContainer
    waits -> paint.pendingContainer
    else -> paint.container
}

/** The colour of words and the arrow in the field, [own] where nothing is the matter. */
internal fun ElasticModel.wordsColor(own: Color): Color = when {
    !options.enabled -> paint.disabled
    !valid -> paint.invalidContent
    waits -> paint.pendingContent
    else -> own
}

/** The key of a control inside the picker, from the picker's own: `dashboard_update`. */
internal fun ElasticModel.derived(part: String): String? = tagKey?.let { derivedTagKey(it, part) }

/** Narrower than this, the field's words and a button in words do not both fit: the button is its icon alone. */
private val NARROW = 400.dp

/** Left less than this beside the time window buttons, the field and its button have the row alone. */
private val LEAST = 320.dp
private val BORDER = 1.dp
private val ICON = 20.dp
private val CHEVRON = 16.dp
private val ARROW = 16.dp
private val MARK = 18.dp
