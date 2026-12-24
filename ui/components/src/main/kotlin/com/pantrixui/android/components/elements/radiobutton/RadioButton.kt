package com.pantrixui.android.components.elements.radiobutton

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.LayoutDirection
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.common.underAPointer
import com.pantrixui.android.components.elements.focus.focusRingWhereItStands
import com.pantrixui.android.components.elements.form.FormField
import com.pantrixui.android.components.elements.form.boundTo
import com.pantrixui.android.components.elements.selection.ControlPosition
import com.pantrixui.android.components.elements.selection.FocusGoesWithTheStop
import com.pantrixui.android.components.elements.selection.NO_PART
import com.pantrixui.android.components.elements.selection.SelectionRow
import com.pantrixui.android.components.elements.selection.arrowTarget
import com.pantrixui.android.components.elements.selection.rememberPartTestTag
import com.pantrixui.android.components.elements.selection.stopFor
import com.pantrixui.android.components.elements.selection.walkingShowsTheFocus
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.a11y.minTouchTarget
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.diagnostics.checkName
import com.pantrixui.android.foundation.l10n.PantrixStrings
import com.pantrixui.android.foundation.platform.HapticType
import com.pantrixui.android.foundation.primitives.pantrixPressIndicationWithColor
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColors

/**
 * A radio button: a ring that is selected or not, and the label it is the ring of. One of several, of which one is
 * chosen.
 *
 * It is almost always used through [PantrixRadioGroup], which lays the options out, moves the selection with the
 * arrow keys and binds it to a form's field. On its own it is for options in a layout a group cannot make, such as a
 * card for each: wrap them in `Modifier.selectableGroup()`, so that a screen reader hears them as one choice.
 *
 * The ring, the label and the supporting text are one target. A press anywhere on them asks for the option, since on
 * a phone the words are most of what a finger can hit, and a screen reader hears one radio button, named by its label,
 * that says whether it is selected. The ring stands on the label's first line, however many lines the label and the
 * supporting text run to. The row takes the theme's touch target, small as the ring is.
 *
 * Without [onClick] the radio button is read-only: it takes no press and no focus, and still says its name and
 * whether it is selected. [error] turns the ring and the supporting text to the danger role and is announced.
 * Selecting grows the dot and turns the ring to the primary role's colour together, and unselecting takes both back:
 * at once under reduced motion.
 *
 * @param selected whether this is the option chosen.
 * @param onClick called when the user presses the radio button, selected already or not. The radio button changes
 *   nothing by itself: it is selected when [selected] says so. Null makes it read-only.
 * @param modifier the row's modifier.
 * @param enabled whether the radio button can be selected. One that cannot is drawn in the disabled colours and says
 *   so.
 * @param label the text beside the ring: part of the target, and the radio button's name for a screen reader.
 * @param supportingText help under the label, in a smaller type: the message, while [error] is true.
 * @param error whether the choice is wrong or missing: the ring and the supporting text turn to the danger role, and a
 *   screen reader is told the input is invalid.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets change.
 * @param colors this radio button's own colours: the ones it sets, with the theme's for the rest. A disabled ring and
 *   one in error keep the theme's.
 * @param contentDescription what a screen reader says for the radio button: its name where it has no [label], as in
 *   a card that is the option, or in place of the label.
 * @param interactionSource the radio button's interactions, hoisted. It keeps a source of its own when this is null.
 * @param controlPosition where the ring stands: before the label, as a list of choices has it, or after it. After it,
 *   the ring is at the end of the width the row is given, `Modifier.fillMaxWidth()` lining it up with the others, or
 *   right after the label where the row is given none; the label wraps in what the ring leaves.
 * @param labelStyle the type the label is set in: the theme's `label` unless given, as a name in the code's type for an
 *   option that is code. The ring stands on its first line at any size. A colour in it is the label's while the radio
 *   button is enabled; a disabled one writes it in the disabled colour.
 * @param supportingTextStyle the type [supportingText] is set in: the theme's `footnote` unless given. A colour in it
 *   is the help's while the radio button is enabled and not in error, as a warning's colour for an option that needs
 *   something more; a disabled one writes it in the disabled colour, and one in error in the danger role's.
 * @param tagKey the radio button's automation key: the row is `RadioButton_<tagKey>`. A press is reported as a
 *   `RadioButton` event, and never by its label.
 */
@PantrixComponent(
    name = "RadioButton",
    category = "elements",
    description = "One option of a choice of one, with a label, supporting text and an error state; " +
        "PantrixRadioGroup lays several out and moves the selection with the arrow keys.",
    keywords = ["option", "single choice", "choice", "exclusive option"]
)
@PantrixExample(
    title = "Options in a layout of the app's own",
    code = """
Row(Modifier.selectableGroup()) {
    PantrixRadioButton(
        selected = sort == Sort.Newest,
        onClick = { sort = Sort.Newest },
        label = stringResource(R.string.newest_first),
        tagKey = "newest"
    )
    PantrixRadioButton(
        selected = sort == Sort.Oldest,
        onClick = { sort = Sort.Oldest },
        label = stringResource(R.string.oldest_first),
        tagKey = "oldest"
    )
}
"""
)
@PantrixExample(
    title = "Read-only, to show what was chosen",
    code = """PantrixRadioButton(selected = true, onClick = null, label = plan.name, supportingText = plan.price)"""
)
@PantrixExample(
    title = "Without a label, in a card that is the option",
    code = """
PantrixRadioButton(
    selected = address.id == chosen,
    onClick = { onChoose(address.id) },
    contentDescription = stringResource(R.string.deliver_to, address.name),
    tagKey = "address_" + address.id
)
"""
)
@Composable
public fun PantrixRadioButton(
    selected: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: String? = null,
    supportingText: String? = null,
    error: Boolean = false,
    style: RadioStyle? = null,
    colors: RadioColors? = null,
    contentDescription: String? = null,
    interactionSource: MutableInteractionSource? = null,
    controlPosition: ControlPosition = ControlPosition.Start,
    labelStyle: TextStyle = PantrixTheme.typography.label,
    supportingTextStyle: TextStyle = PantrixTheme.typography.footnote,
    tagKey: String? = null
) {
    val tag = rememberPantrixTestTag("RadioButton", tagKey = tagKey)
    Radio(
        selected = selected,
        onClick = if (onClick == null) null else rememberSelect(onClick, tag),
        modifier = modifier,
        enabled = enabled,
        label = label,
        supportingText = supportingText,
        ringError = error,
        messageError = error,
        style = PantrixTheme.style(RadioStyle, style),
        colors = colors.orTheme(),
        contentDescription = contentDescription,
        tag = tag,
        interactionSource = interactionSource,
        labelStyle = labelStyle,
        controlPosition = controlPosition,
        supportingStyle = supportingTextStyle
    )
}

/**
 * One option of [PantrixRadioGroup]: the value it stands for, its label, and a key for automation.
 *
 * @property value What the group gives to its `onSelect` when the option is chosen, and compares with its `selected`
 *   by `==`.
 * @property label The visible text, and the option's name for a screen reader.
 * @property supportingText Written under the label in a smaller type, to say what the option is: a price, how long a
 *   delivery takes. It is part of the option's target and of what a screen reader says for it, and keeps its colour
 *   when the group is in error.
 * @property enabled Whether the option can be selected. A press does nothing on one that cannot, and the arrow keys
 *   skip it.
 * @property tagKey The option's automation key, the same in every language: the option is `RadioButton_<tagKey>`, or
 *   `RadioButton_<index>` without one, inside the tag of a group that has a key: `RadioGroup_plan.RadioButton_pro`.
 */
@Immutable
public class RadioOption<out T>(
    public val value: T,
    public val label: String,
    public val supportingText: String? = null,
    public val enabled: Boolean = true,
    public val tagKey: String? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is RadioOption<*> &&
            value == other.value &&
            label == other.label &&
            supportingText == other.supportingText &&
            enabled == other.enabled &&
            tagKey == other.tagKey
    }

    override fun hashCode(): Int = arrayOf(value, label, supportingText, enabled, tagKey).contentHashCode()

    override fun toString(): String =
        "RadioOption(value=$value, label=$label, supportingText=$supportingText, enabled=$enabled, tagKey=$tagKey)"
}

/**
 * A group of radio buttons: a choice of one among [options], under a label, with help or an error's message below.
 *
 * The options stand one under another, or side by side with [Orientation.Horizontal]: as many on a line as the width
 * takes, and the rest on the next. Each is a [PantrixRadioButton], with the ring on the first line of its label.
 *
 * The group is one stop for Tab, on the selected option, as the radio group pattern of WAI-ARIA has it: the first
 * option that can be selected, while none is. The arrow keys choose the next and the previous option, left and right
 * the other way round in a right-to-left layout, wrapping around and skipping an option that is disabled. They choose
 * and do not only move: while an option has the focus, the focus goes with the selection, whoever makes it, so that
 * the option a screen reader is on is the one chosen. A press on an option takes the focus to it, where a press can.
 *
 * For a screen reader each option is a radio button that says whether it is selected, in one group named by [label].
 * [error] is announced by the group, once, and turns every ring and the group's message to the danger role.
 *
 * @param options the options, in order.
 * @param selected the value of the selected option. Null, or a value no option has, selects none.
 * @param onSelect called with the value of the option the user chose, by a press or by the keys. The group selects
 *   nothing by itself: an option is selected when [selected] says so. A press on the option that is selected asks
 *   again, and an arrow key only ever asks for another option.
 * @param modifier the group's modifier.
 * @param orientation [Orientation.Vertical] for one option under another, [Orientation.Horizontal] for side by side.
 * @param enabled false disables every option, and writes the label and the supporting text in the disabled text
 *   colour.
 * @param label what the choice is, written over the options: the group's name for a screen reader.
 * @param supportingText help under the options, in a smaller type: the message, while [error] is true.
 * @param error whether the choice is wrong or missing: the rings and the supporting text turn to the danger role, and
 *   a screen reader is told the input is invalid.
 * @param style this call's own style, the one every option is drawn with: over every enclosing one and under the
 *   density. Only the fields it sets change.
 * @param colors the colours every option is drawn in, where they are not the theme's: the ones set here, with the
 *   theme's for the rest. A disabled option and a group in error keep the theme's.
 * @param controlPosition where each option's ring stands: before its label, or after it. After it, one under another,
 *   every option spans the group and the rings line up at its end; side by side, each ring follows its label.
 * @param tagKey the group's automation key: the group is `RadioGroup_<tagKey>`, and its options are named inside it,
 *   `RadioGroup_<tagKey>.RadioButton_<key>`, so that two groups with the same options are told apart. A choice is
 *   reported once, as a `RadioGroup` event that carries the option's index, and never its value or its label.
 */
@PantrixComponent(
    name = "RadioGroup",
    category = "elements",
    description = "A choice of one among a few options, one under another or side by side, controlled or bound to " +
        "a form's field; the arrow keys move the selection.",
    keywords = ["single choice", "option group", "choice", "exclusive selection", "options list"]
)
@PantrixExample(
    title = "Controlled, with what each option means under its label",
    code = """
var delivery by rememberSaveable { mutableStateOf("standard") }
PantrixRadioGroup(
    options = listOf(
        RadioOption(
            value = "standard",
            label = stringResource(R.string.standard),
            supportingText = stringResource(R.string.standard_takes),
            tagKey = "standard"
        ),
        RadioOption(
            value = "express",
            label = stringResource(R.string.express),
            supportingText = stringResource(R.string.express_takes),
            tagKey = "express"
        )
    ),
    selected = delivery,
    onSelect = { delivery = it },
    label = stringResource(R.string.delivery),
    tagKey = "delivery"
)
"""
)
@PantrixExample(
    title = "A choice that has to be made, bound to a form's field and laid out side by side",
    code = """
val form = rememberFormState()
val size = form.field<String?>("size", initial = null, Rules.required(stringResource(R.string.size_required)))
PantrixRadioGroup(
    field = size,
    options = sizes.map { RadioOption(value = it.id, label = it.name, tagKey = it.id) },
    orientation = Orientation.Horizontal,
    label = stringResource(R.string.size)
)
"""
)
@PantrixExample(
    title = "In colours of its own",
    code = """
PantrixRadioGroup(
    options = plans.map { RadioOption(value = it.id, label = it.name, tagKey = it.id) },
    selected = plan,
    onSelect = { plan = it },
    colors = RadioColors(selected = PantrixTheme.colors.success.color),
    tagKey = "plan"
)
"""
)
@Composable
public fun <T> PantrixRadioGroup(
    options: List<RadioOption<T>>,
    selected: T?,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    orientation: Orientation = Orientation.Vertical,
    enabled: Boolean = true,
    label: String? = null,
    supportingText: String? = null,
    error: Boolean = false,
    style: RadioStyle? = null,
    colors: RadioColors? = null,
    controlPosition: ControlPosition = ControlPosition.Start,
    tagKey: String? = null
) {
    val theme = PantrixTheme.colors
    val typography = PantrixTheme.typography
    val strings = PantrixTheme.strings
    val tag = rememberPantrixTestTag("RadioGroup", tagKey = tagKey)
    val select = rememberGroupSelect(options, onSelect, tag)
    val focusRequesters = remember(options.size) { List(options.size) { FocusRequester() } }
    var focused by remember { mutableStateOf(false) }
    // The first option of the selected value that can be selected. An option that cannot be takes no focus, so a
    // disabled group is no stop whatever this says.
    val chosen = options.indexOfFirst { it.enabled && it.value == selected }
    val tabStop = options.stopFor(chosen) { it.enabled }

    FocusGoesWithTheStop(focusRequesters, tabStop, focused)

    Column(
        modifier = modifier
            .pantrixTestTag(tag)
            .onFocusChanged { focused = it.hasFocus }
            .selectableGroup()
            .focusGroup()
            .semantics {
                if (label != null) this.contentDescription = label
                // Said, and not only shown: a screen reader does not see the danger role's colour.
                if (error) this.error(strings.invalidInput)
            },
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)
    ) {
        label?.let { GroupLabel(it, enabled) }
        RadioOptions(
            options = options,
            selected = selected,
            orientation = orientation,
            enabled = enabled,
            error = error,
            style = PantrixTheme.style(RadioStyle, style),
            colors = colors.orTheme(),
            tabStop = tabStop,
            focusRequesters = focusRequesters,
            groupTag = tag,
            groupKey = tagKey,
            controlPosition = controlPosition,
            onPress = { index ->
                // A press takes the focus to the pressed option where an option can take it, as it can while a
                // keyboard is in use. An option that is not the stop cannot take it by itself, so the stop takes it
                // now and the focus goes on from there with the selection.
                if (focusRequesters.getOrNull(tabStop)?.requestFocus() == true) focused = true
                select(index)
            },
            onKey = select
        )
        supportingText?.let { text ->
            // The colour is the only thing that tells a message from help, so it comes from the state.
            val color = when {
                !enabled -> theme.textDisabled
                error -> theme.danger.color
                else -> theme.textSecondary
            }
            PantrixText(text = text, style = typography.footnote, color = color)
        }
    }
}

/** What a group's choice is, over its options: in the disabled text's colour while the group is disabled. */
@Composable
private fun GroupLabel(
    text: String,
    enabled: Boolean
) {
    PantrixText(
        text = text,
        style = PantrixTheme.typography.label,
        color = if (enabled) Color.Unspecified else PantrixTheme.colors.textDisabled,
        role = TextRole.Label
    )
}

/**
 * A radio group bound to a form's field: its selection, its error and its name come from [field].
 *
 * A choice changes the field and marks it touched, so a rule's message shows after the first choice, or when the form
 * is submitted, and not on a form nobody has touched. While the field is in error the message takes the place of
 * [supportingText], rather than standing beside it. The field's id is the group's automation key, `RadioGroup_<id>`,
 * with its options inside it, and the form can send the focus here when it is submitted with this field in error: it
 * goes to the group's one stop.
 *
 * A choice that has to be made is a field of a nullable value that starts at null, with `Rules.required`. Its options
 * are options of the value itself: a `RadioOption<String>` is an option of a `FormField<String?>`.
 *
 * It is an overload of its own and not a parameter of the controlled form, so that a selection and a field cannot
 * both be given.
 *
 * @param field the field the group shows and changes.
 * @param options the options, in order.
 * @param modifier the group's modifier.
 * @param orientation [Orientation.Vertical] for one option under another, [Orientation.Horizontal] for side by side.
 * @param enabled false disables every option.
 * @param label what the choice is, written over the options: the group's name for a screen reader.
 * @param supportingText help under the options, while the field has no error to show there.
 * @param style this call's own style, the one every option is drawn with: over every enclosing one and under the
 *   density. Only the fields it sets change.
 * @param colors the colours every option is drawn in, where they are not the theme's: the ones set here, with the
 *   theme's for the rest. A disabled option and a group in error keep the theme's.
 * @param controlPosition where each option's ring stands: before its label, or after it. After it, one under another,
 *   every option spans the group and the rings line up at its end; side by side, each ring follows its label.
 */
@Composable
public fun <T> PantrixRadioGroup(
    field: FormField<T>,
    options: List<RadioOption<T>>,
    modifier: Modifier = Modifier,
    orientation: Orientation = Orientation.Vertical,
    enabled: Boolean = true,
    label: String? = null,
    supportingText: String? = null,
    style: RadioStyle? = null,
    colors: RadioColors? = null,
    controlPosition: ControlPosition = ControlPosition.Start
) {
    PantrixRadioGroup(
        options = options,
        selected = field.value,
        onSelect = { value ->
            field.onValueChange(value)
            field.onFocusLost()
        },
        modifier = modifier.boundTo(field),
        orientation = orientation,
        enabled = enabled,
        label = label,
        supportingText = field.error ?: supportingText,
        error = field.error != null,
        style = style,
        colors = colors,
        tagKey = field.id,
        controlPosition = controlPosition
    )
}

/**
 * The options of a group, each a radio button that gives its choice to the group and reports nothing of its own: a
 * press to [onPress], and the option an arrow key chose to [onKey].
 *
 * One layout holds them in both orientations: one option to a line, or as many as fit. A column for one and a row for
 * the other would be two places in the composition, and a group that turned, as a form does when its window is made
 * narrow, would build its options again and drop the focus one of them had.
 *
 * Side by side the options are aligned by the first line of their labels, so that the rings are on one line whether
 * or not something is written under a label.
 */
@Composable
private fun <T> RadioOptions(
    options: List<RadioOption<T>>,
    selected: T?,
    orientation: Orientation,
    enabled: Boolean,
    error: Boolean,
    style: RadioStyle,
    colors: RadioColors,
    tabStop: Int,
    focusRequesters: List<FocusRequester>,
    groupTag: String?,
    groupKey: String?,
    controlPosition: ControlPosition,
    onPress: (index: Int) -> Unit,
    onKey: (index: Int) -> Unit
) {
    val spacing = PantrixTheme.spacing
    val ltr = LocalLayoutDirection.current == LayoutDirection.Ltr
    // One under another, the rings at the end line up at the group's end; side by side, each follows its label.
    val span = orientation == Orientation.Vertical && controlPosition == ControlPosition.End
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(spacing.md),
        verticalArrangement = Arrangement.spacedBy(spacing.xs),
        maxItemsInEachRow = if (orientation == Orientation.Vertical) 1 else Int.MAX_VALUE
    ) {
        options.forEachIndexed { index, option ->
            Radio(
                selected = option.value == selected,
                onClick = { onPress(index) },
                modifier = Modifier
                    .alignByBaseline()
                    .then(if (span) Modifier.fillMaxWidth() else Modifier)
                    .focusRequester(focusRequesters[index])
                    // One stop for Tab: the arrow keys reach the others.
                    .focusProperties { canFocus = index == tabStop }
                    .walkingShowsTheFocus()
                    .onPreviewKeyEvent { event ->
                        val down = event.type == KeyEventType.KeyDown
                        val target = if (down) options.arrowTarget(event.key, index, ltr) { it.enabled } else NO_PART
                        if (target != NO_PART && target != index) onKey(target)
                        target != NO_PART
                    },
                enabled = enabled && option.enabled,
                label = option.label,
                supportingText = option.supportingText,
                ringError = error,
                // The group says what is wrong, once, under its options: what is under a label says what it is.
                messageError = false,
                style = style,
                colors = colors,
                contentDescription = null,
                tag = rememberPartTestTag(groupTag, groupKey, "RadioButton", option.tagKey ?: index.toString()),
                interactionSource = null,
                labelStyle = PantrixTheme.typography.label,
                controlPosition = controlPosition
            )
        }
    }
}

/**
 * The radio button itself, as the button on its own and an option of a group both draw it: one target that says
 * what it is, with the ring on the first line of what is written beside it.
 *
 * @param onClick what a press does, with whatever reports it: the button's own, or the group's. Null for read-only.
 * @param ringError whether the ring is drawn in the danger role.
 * @param messageError whether the supporting text is an error's message: written in the danger role, and announced.
 */
@Composable
private fun Radio(
    selected: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier,
    enabled: Boolean,
    label: String?,
    supportingText: String?,
    ringError: Boolean,
    messageError: Boolean,
    style: RadioStyle,
    colors: RadioColors,
    contentDescription: String?,
    tag: String?,
    interactionSource: MutableInteractionSource?,
    labelStyle: TextStyle,
    controlPosition: ControlPosition,
    supportingStyle: TextStyle = PantrixTheme.typography.footnote
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val theme = PantrixTheme.colors
    val ringColors = remember(theme, colors, enabled, ringError) { RingColors.of(theme, colors, enabled, ringError) }
    val pressed = pantrixPressIndicationWithColor(theme.onSurface)
    val selectable = if (onClick == null) {
        Modifier
    } else {
        Modifier
            .underAPointer(source, theme.onSurface)
            .selectable(selected, source, pressed, enabled, Role.RadioButton, onClick)
    }

    SelectionRow(
        modifier = modifier
            .pantrixTestTag(tag)
            .checkName("RadioButton", contentDescription ?: label.orEmpty())
            .checkContrast("RadioButton") {
                if (!enabled) return@checkContrast emptyList()
                listOf(
                    ContrastPair(
                        "unselected on its ground",
                        ringColors.unselected,
                        Color.Transparent,
                        ContrastNeed.Mark
                    ),
                    ContrastPair("selected on its ground", ringColors.selected, Color.Transparent, ContrastNeed.Mark)
                )
            }
            // The room a finger needs, around a ring far smaller than it. A press beside the row still reaches it.
            .minTouchTarget(PantrixTheme.platform.minTouchTarget)
            .then(selectable)
            .radioSemantics(selected, PantrixTheme.strings, enabled, messageError, contentDescription)
            .padding(PantrixTheme.spacing.xs),
        label = label,
        supportingText = supportingText,
        enabled = enabled,
        error = messageError,
        labelStyle = labelStyle,
        supportingStyle = supportingStyle,
        controlPosition = controlPosition
    ) {
        RadioRing(selected = selected, colors = ringColors, style = style, interactionSource = source)
    }
}

/**
 * The ring and the dot in it.
 *
 * The dot grows and goes at the theme's fast duration, and the ring turns to the selected colour and back with it:
 * a ring that turned at once would shrink a dot of the unselected colour. The value is read while drawing, so a
 * change redraws the ring and recomposes nothing. The focus ring goes around the ring, not the row.
 */
@Composable
private fun RadioRing(
    selected: Boolean,
    colors: RingColors,
    style: RadioStyle,
    interactionSource: InteractionSource
) {
    val motion = PantrixTheme.motion
    val platform = PantrixTheme.platform
    val chosen by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = tween(motion.duration(motion.fast), easing = motion.standardEasing.curve),
        label = "RadioDot"
    )
    Box(
        modifier = Modifier
            .size(style.size)
            .focusRing(interactionSource, CircleShape, focusRingWhereItStands(), platform.focusRingWidth)
            .drawBehind {
                val stroke = style.strokeWidth.toPx()
                val color = colors.at(chosen)
                // The line is drawn inside the ring, so that the ring is as large as its style says with its line.
                // A line of no width is none: Compose would draw it a hairline wide.
                if (stroke > 0f) drawCircle(color, radius = (size.minDimension - stroke) / 2, style = Stroke(stroke))
                if (chosen > 0f) drawCircle(color, radius = style.dotSize.toPx() / 2 * chosen)
            }
    )
}

/** What a press on a radio button of its own does: it is felt and reported, and then asks [onClick]. */
@Composable
private fun rememberSelect(
    onClick: () -> Unit,
    tag: String?
): () -> Unit {
    val analytics = PantrixTheme.analytics
    val haptics = PantrixTheme.haptics
    val screen = LocalTestScope.current
    val currentOnClick by rememberUpdatedState(onClick)
    return remember(tag, screen, analytics, haptics) {
        {
            haptics.perform(HapticType.Selection)
            analytics.track(
                PantrixUiEvent(component = "RadioButton", action = "select", testTag = tag, screen = screen)
            )
            currentOnClick()
        }
    }
}

/**
 * What choosing an option of a group does: the choice is felt and reported once, by the option's place, and its
 * value is given to the app.
 */
@Composable
private fun <T> rememberGroupSelect(
    options: List<RadioOption<T>>,
    onSelect: (T) -> Unit,
    tag: String?
): (index: Int) -> Unit {
    val analytics = PantrixTheme.analytics
    val haptics = PantrixTheme.haptics
    val screen = LocalTestScope.current
    val currentOptions by rememberUpdatedState(options)
    val currentOnSelect by rememberUpdatedState(onSelect)
    return remember(tag, screen, analytics, haptics) {
        { index ->
            haptics.perform(HapticType.Selection)
            analytics.track(
                PantrixUiEvent(
                    component = "RadioGroup",
                    action = "select",
                    testTag = tag,
                    screen = screen,
                    props = mapOf("index" to index.toString())
                )
            )
            currentOnSelect(currentOptions[index].value)
        }
    }
}

/**
 * What a screen reader hears: one radio button, named by what is written beside it or by [contentDescription], that
 * says whether it is selected. It is set here and not left to the press, so that a radio button that cannot be
 * pressed says as much as one that can.
 */
private fun Modifier.radioSemantics(
    selected: Boolean,
    strings: PantrixStrings,
    enabled: Boolean,
    error: Boolean,
    contentDescription: String?
): Modifier = semantics(mergeDescendants = true) {
    role = Role.RadioButton
    this.selected = selected
    if (!enabled) disabled()
    if (error) this.error(strings.invalidInput)
    if (contentDescription != null) this.contentDescription = contentDescription
}

/**
 * What a ring is drawn in.
 *
 * @property unselected The ring's colour when it is not selected.
 * @property selected The ring's and the dot's colour when it is.
 */
private class RingColors(
    val unselected: Color,
    val selected: Color
) {
    /** The colour of a ring [chosen] this far: the dot is drawn in it too, so the two turn together. */
    fun at(chosen: Float): Color = lerp(unselected, selected, chosen)

    companion object {
        /**
         * The colours of a ring in the state it is in: one colour, selected or not, when it is disabled or wrong, and
         * the radio button's [own] when it can be selected and is not in error.
         */
        fun of(
            theme: PantrixColors,
            own: RadioColors,
            enabled: Boolean,
            error: Boolean
        ): RingColors = when {
            !enabled -> RingColors(theme.disabledContent, theme.disabledContent)
            error -> RingColors(theme.danger.color, theme.danger.color)
            else -> RingColors(own.unselected, own.selected)
        }
    }
}
