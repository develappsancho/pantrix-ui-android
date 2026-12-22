package com.pantrixui.android.components.overlay.select

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.semantics
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.inputs.textfield.FieldFrame
import com.pantrixui.android.components.inputs.textfield.FieldLook
import com.pantrixui.android.components.inputs.textfield.FieldParts
import com.pantrixui.android.components.inputs.textfield.TextFieldColors
import com.pantrixui.android.components.inputs.textfield.TextFieldDecoration
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.components.inputs.textfield.fieldSemantics
import com.pantrixui.android.components.inputs.textfield.fieldTextStyle
import com.pantrixui.android.components.inputs.textfield.orTheme
import com.pantrixui.android.components.inputs.textfield.typed
import com.pantrixui.android.components.overlay.anchored.AnchorPlace
import com.pantrixui.android.components.overlay.anchored.PantrixAnchoredOverlay
import com.pantrixui.android.components.overlay.anchored.tellingItsPlaceTo
import com.pantrixui.android.components.overlay.common.OverlayPresentation
import com.pantrixui.android.components.overlay.common.shownAs
import com.pantrixui.android.components.overlay.popover.PopoverAlignment
import com.pantrixui.android.components.overlay.popover.PopoverSide
import com.pantrixui.android.components.overlay.sheet.PantrixSheet
import com.pantrixui.android.components.overlay.sheet.SheetColors
import com.pantrixui.android.foundation.a11y.minTouchTarget
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.diagnostics.checkName
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.platform.HapticType
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor
import com.pantrixui.android.foundation.token.iconsize.toDp
import com.pantrixui.android.foundation.token.typography.ProvidePantrixTextStyle

/**
 * Which control a select's engine is the engine of.
 *
 * @property component The control's name: its tags and its events carry it.
 * @property several Whether it takes several choices: its rows are check boxes then, and its list stays open as
 *   they are ticked.
 * @property searchable Whether its list has a field to search it by.
 * @property searchPlaceholder What that field shows while it is empty, or null for the theme's word.
 */
@Immutable
internal class SelectKind(
    val component: String,
    val several: Boolean,
    val searchable: Boolean,
    val searchPlaceholder: String?
)

/**
 * The words around a select's box, what a screen reader calls it where it has no label, and the title of its list in a
 * sheet where that is not the label.
 */
@Immutable
internal class SelectWords(
    val label: String?,
    val placeholder: String?,
    val supportingText: String?,
    val contentDescription: String?,
    val sheetTitle: String? = null
)

/**
 * What a call puts in its select beside the options: a note at the box's end after the choice, what the list says
 * where it has no rows, whether its options are still being read, and what stands under them.
 */
@Immutable
internal class SelectSlots(
    val trailing: (@Composable () -> Unit)? = null,
    val empty: (@Composable (query: String) -> Unit)? = null,
    val loading: Boolean = false,
    val footer: (@Composable () -> Unit)? = null
)

/** What a call draws its select with where that is not the theme's: its list's style and colours, and its box's. */
@Immutable
internal class SelectLooks(
    val style: SelectStyle?,
    val fieldStyle: TextFieldStyle?,
    val colors: SelectColors?,
    val fieldColors: TextFieldColors?
)

/**
 * A select, whichever of the two it is: a text field's box that shows what is chosen, and the list it opens under
 * itself, as wide as the box.
 *
 * It holds nothing of the choice but whether its list is open. A row that is pressed is felt and reported, and its
 * place is given to [onPick]; a list of one choice then closes, and one of several stays for the next.
 *
 * @param chosen the places of the chosen options among [options].
 * @param valueText what the box shows for the choice, or null while nothing is chosen: the placeholder shows then.
 * @param onPick asked for the option at a place: to choose it, or in a list of several to turn it over.
 * @param presentation how the list is shown: under the box, or as a sheet from the bottom of the window with the
 *   label as its title, or by the window's width. The box stands where it is either way.
 * @param slots what the call puts in the box and the list beside the options.
 */
@Composable
internal fun <T> SelectField(
    kind: SelectKind,
    options: List<SelectOption<T>>,
    chosen: Set<Int>,
    valueText: String?,
    onPick: (index: Int) -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    error: Boolean,
    words: SelectWords,
    looks: SelectLooks,
    tagKey: String?,
    interactionSource: MutableInteractionSource?,
    presentation: OverlayPresentation,
    slots: SelectSlots = SelectSlots()
) {
    val boxStyle = PantrixTheme.style(TextFieldStyle, looks.fieldStyle)
    val boxColors = looks.fieldColors.orTheme()
    val tag = rememberPantrixTestTag(kind.component, tagKey = tagKey)
    val listTag = rememberPantrixTestTag("${kind.component}List", tagKey = tagKey)
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val boxPlace = remember { AnchorPlace() }
    // Forgotten whenever the select is disabled or enabled again: one that is disabled while its list is open has
    // closed it, and does not open it again by itself. Disabled, it cannot be opened at all.
    var open by remember(enabled) { mutableStateOf(false) }
    val pick = rememberPick(kind, options, chosen, tag) { index ->
        onPick(index)
        if (!kind.several) open = false
    }
    val inASheet = presentation.shownAs(open) == OverlayPresentation.Sheet
    val list = SelectListSpec(
        kind = kind,
        options = options,
        chosen = chosen,
        style = PantrixTheme.style(SelectStyle, looks.style),
        paint = looks.colors.orTheme(),
        tag = tag,
        tagKey = tagKey,
        search = if (kind.searchable) SelectSearch(kind.searchPlaceholder, boxStyle, boxColors) else null,
        inASheet = inASheet,
        footer = slots.footer,
        empty = slots.empty,
        loading = slots.loading
    )
    // Drawn as a field with the focus while its list is open: the focus is in the list, and the box is where the
    // user still is.
    val look = FieldLook(boxStyle, boxColors, enabled, editable = false, error, singleLine = true, active = open)

    OpeningIsReported(kind.component, open, tag)
    // What the select answers when it is asked how wide it would be: what its options need, and not what its box
    // happens to hold now.
    val asked = AsksForItsOptions(widthOfOptions(kind, options, words, boxStyle, list.style))
    // The caller's modifier is on the box its parent measures, so that a weight or an alignment reaches the row or
    // the column the select stands in. The box hands its constraints on, through the shell's own, to the field.
    Box(modifier = modifier.then(asked), propagateMinConstraints = true) {
        PantrixAnchoredOverlay(
            visible = open && !inASheet,
            onDismissRequest = { open = false },
            side = PopoverSide.Bottom,
            // As wide as its box, the list lines up with it whichever way it is asked to.
            alignment = PopoverAlignment.Start,
            gap = list.style.gap,
            margin = list.style.margin,
            dismissible = true,
            // The list is announced by the name of the field it belongs to.
            paneTitle = words.label ?: words.contentDescription,
            matchAnchorWidth = true,
            leastWidth = list.style.minListWidth,
            // Under the box, and not under the help that is written under the box.
            anchorPlace = boxPlace,
            // The list opens under its box where the room there holds three of its rows, or all of them where it
            // has fewer, and is as tall as that room at the most: with less it opens above the box. Once open it
            // stays on its side while one row has room there: the keyboard comes as the search field is pressed,
            // and the list gets shorter under the finger rather than going elsewhere.
            leastHeight = list.leastHeight(list.style.rowHeight(), rows = options.size.coerceIn(1, LEAST_ROWS)),
            leastHeightToStay = list.leastHeight(list.style.rowHeight(), rows = LEAST_ROWS_TO_STAY),
            modifier = Modifier.pantrixTestTag(listTag),
            anchor = {
                // The chosen option's mark stands in the box with it, where one option is chosen.
                val lead = chosen.singleOrNull()?.takeUnless { kind.several }?.let { options[it].leadOf(look) }
                val note = slots.trailing.takeIf { valueText != null }
                val box = SelectBoxFrame(tag, tagKey, source, boxPlace, lead, note)
                SelectBox(kind.component, look, words, valueText, open = open, box = box) { open = it }
            }
        ) { scroll ->
            SelectList(spec = list, scroll = scroll, onPick = pick)
        }
    }
    SelectSheet(open && inASheet, words, list, onDismissRequest = { open = false }, onPick = pick)
}

/**
 * A select's list shown as a sheet from the bottom of the window: its title is the field's label, and its tag the
 * list's, as under the box.
 */
@Composable
private fun <T> SelectSheet(
    visible: Boolean,
    words: SelectWords,
    list: SelectListSpec<T>,
    onDismissRequest: () -> Unit,
    onPick: (index: Int) -> Unit
) {
    PantrixSheet(
        visible = visible,
        onDismissRequest = onDismissRequest,
        title = words.sheetTitle ?: words.label,
        // The list scrolls itself, in the room the sheet leaves it under the title.
        scrollContent = false,
        colors = SheetColors(container = list.paint.container),
        tagKey = list.tagKey,
        paneTitle = words.label ?: words.contentDescription,
        component = "${list.component}List"
    ) {
        SelectList(spec = list, onPick = onPick)
    }
}

/** Reports that a select's list opened: that the user went there, and never what they chose there. */
@Composable
private fun OpeningIsReported(
    component: String,
    shown: Boolean,
    tag: String?
) {
    val analytics = PantrixTheme.analytics
    val screen = LocalTestScope.current
    LaunchedEffect(shown) {
        if (shown) {
            analytics.track(PantrixUiEvent(component = component, action = "open", testTag = tag, screen = screen))
        }
    }
}

/**
 * What the box is told of itself beyond its look: its tag, its interactions, where to tell that it stands, the chosen
 * option's mark before what it shows, and the call's note after it.
 */
@Immutable
private class SelectBoxFrame(
    val tag: String?,
    val tagKey: String?,
    val source: MutableInteractionSource,
    val place: AnchorPlace,
    val leading: (@Composable () -> Unit)? = null,
    val trailing: (@Composable () -> Unit)? = null
)

/** This option's mark as the box shows it: its own, or its icon at the box's icon size, or null for neither. */
private fun SelectOption<*>.leadOf(look: FieldLook): (@Composable () -> Unit)? = leading ?: icon?.let { icon ->
    { PantrixIcon(imageVector = icon, contentDescription = null, size = look.style.iconSize.toDp()) }
}

/**
 * The box: a text field's, with what is chosen where a field's text is and a chevron at its end, which turns over
 * while the list is open. The whole field is one control: a press anywhere on it opens the list, its label and its
 * help are part of what a screen reader says for it, and it is a drop-down list to one, collapsed or expanded.
 */
@Composable
private fun SelectBox(
    component: String,
    look: FieldLook,
    words: SelectWords,
    valueText: String?,
    open: Boolean,
    box: SelectBoxFrame,
    onOpenChange: (Boolean) -> Unit
) {
    val motion = PantrixTheme.motion
    // The message says what to put right, so it is what is announced. The general word stands in for an error with
    // no message.
    val announced = (words.supportingText ?: PantrixTheme.strings.invalidInput).takeIf { look.error }
    val turn by animateFloatAsState(
        targetValue = if (open) HALF_TURN else 0f,
        animationSpec = tween(motion.duration(motion.fast), easing = motion.standardEasing.curve),
        label = "SelectChevron"
    )
    Box(
        modifier = Modifier
            .pantrixTestTag(box.tag)
            .checkName(component, words.contentDescription ?: words.label.orEmpty())
            // The box is as tall as Android's touch target at the default density. This keeps the room when a
            // density makes the box shorter than it.
            .minTouchTarget(PantrixTheme.platform.minTouchTarget)
            // No press is drawn: a field shows none, and the list that opens is the answer to this one.
            .clickable(box.source, indication = null, enabled = look.enabled, role = Role.DropdownList) {
                onOpenChange(true)
            }
            .fieldSemantics(announced, contentType = null, words.contentDescription, maxLength = null)
            .semantics {
                if (open) {
                    collapse { true.also { onOpenChange(false) } }
                } else {
                    expand { look.enabled.also { if (it) onOpenChange(true) } }
                }
            },
        propagateMinConstraints = true
    ) {
        TextFieldDecoration(
            component = component,
            look = look,
            parts = FieldParts(
                label = words.label,
                placeholder = words.placeholder,
                supportingText = words.supportingText,
                leadingIcon = box.leading,
                trailingIcon = {
                    // The slot gives it the colour an icon has in the box.
                    PantrixIcon(
                        imageVector = PantrixIcons.ChevronDown,
                        contentDescription = null,
                        modifier = Modifier.rotate(turn),
                        size = look.style.iconSize.toDp()
                    )
                },
                showClearButton = false,
                counterLimit = null,
                contentDescription = words.contentDescription
            ),
            // The length is what tells the box that it is empty, which is when it shows its placeholder.
            frame = FieldFrame(valueText.orEmpty().length, box.source, scrollState = null, onClear = {}),
            tagKey = box.tagKey,
            boxModifier = Modifier.tellingItsPlaceTo(box.place)
        ) {
            BoxValue(valueText, box.trailing, look)
        }
    }
}

/**
 * What the box shows of the choice: [valueText], and after it the call's [trailing] note in the help's colour and the
 * footnote type, the choice cut first where the box has no room for both.
 */
@Composable
private fun BoxValue(
    valueText: String?,
    trailing: (@Composable () -> Unit)?,
    look: FieldLook
) {
    val shown: @Composable (Modifier) -> Unit = { modifier ->
        PantrixText(
            text = valueText.orEmpty(),
            modifier = modifier,
            style = fieldTextStyle(look.enabled, look.colors.text, look.style.typed()),
            maxLines = 1
        )
    }
    if (trailing == null) {
        shown(Modifier)
    } else {
        Row(
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            shown(Modifier.weight(1f, fill = false))
            ProvidePantrixContentColor(look.colors.supportingText) {
                ProvidePantrixTextStyle(PantrixTheme.typography.footnote, trailing)
            }
        }
    }
}

/**
 * What choosing a row does: the choice is felt and reported once, by the option's key and never by its label, and
 * its place is given to [onPick]. In a list of several the row is turned over: it is felt as a box that is ticked or
 * cleared, and what it becomes is reported.
 */
@Composable
private fun <T> rememberPick(
    kind: SelectKind,
    options: List<SelectOption<T>>,
    chosen: Set<Int>,
    tag: String?,
    onPick: (index: Int) -> Unit
): (index: Int) -> Unit {
    val analytics = PantrixTheme.analytics
    val haptics = PantrixTheme.haptics
    val screen = LocalTestScope.current
    val currentOptions by rememberUpdatedState(options)
    val currentChosen by rememberUpdatedState(chosen)
    val currentOnPick by rememberUpdatedState(onPick)
    return remember(kind.component, kind.several, tag, screen, analytics, haptics) {
        { index ->
            val key = currentOptions[index].tagKey ?: index.toString()
            if (kind.several) {
                val ticked = index !in currentChosen
                haptics.perform(if (ticked) HapticType.ToggleOn else HapticType.ToggleOff)
                analytics.track(
                    PantrixUiEvent(
                        component = kind.component,
                        action = "toggle",
                        testTag = tag,
                        screen = screen,
                        props = mapOf("option" to key, "selected" to ticked.toString())
                    )
                )
            } else {
                haptics.perform(HapticType.Selection)
                analytics.track(
                    PantrixUiEvent(
                        component = kind.component,
                        action = "select",
                        testTag = tag,
                        screen = screen,
                        props = mapOf("option" to key)
                    )
                )
            }
            currentOnPick(index)
        }
    }
}

/** The fewest rows a list shows on a side of its box: to open there, and to stay there once it is open. */
private const val LEAST_ROWS = 3
private const val LEAST_ROWS_TO_STAY = 1

/** The chevron turns over while the list is open, so the box says which way it goes. */
private const val HALF_TURN = 180f
