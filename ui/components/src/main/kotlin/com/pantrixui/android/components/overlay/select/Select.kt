package com.pantrixui.android.components.overlay.select

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.elements.form.FormField
import com.pantrixui.android.components.elements.form.boundTo
import com.pantrixui.android.components.inputs.textfield.TextFieldColors
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.components.overlay.common.OverlayPresentation

/**
 * One option of a [PantrixSelect], and of a `PantrixMultiSelect`: the value it stands for, its label, the group it is
 * listed in, and a key for automation.
 *
 * @property value What the select gives to its caller when the option is chosen, and compares with what is chosen by
 *   `==`.
 * @property label The visible text, the option's name for a screen reader, and what a search looks in.
 * @property icon Drawn before the label, in the label's colour, or null for none. A screen reader passes over it.
 * @property enabled Whether the option can be chosen. One that cannot is drawn in the disabled colour, takes no press,
 *   and is passed over by the keyboard. It stays in the list: what cannot be chosen is still there to be read.
 * @property group The name of the group the option is listed in, as custom events apart from screens, or null for
 *   none. The options of one group stand one after another under its name, with how many of them the list shows at
 *   the name's end: a run of options of one group has one header, so options are given in their groups' order. The
 *   header is read as a heading, is no stop for the keyboard, and counts what a search has left. A search does not
 *   look in it.
 * @property supportingText A line under the label, smaller and in the list's quieter colour, or null for none: what
 *   the option gives, as what a role may do under its name. A screen reader hears it after the label. It is cut at two
 *   lines, and a search does not look in it.
 * @property leading What stands before the label in place of [icon]: a mark of the app's own, as a role's dot in its
 *   colour or a workspace's initials. It is given the label's colour as its content colour, and stands in the box too
 *   while the option is chosen. A screen reader passes over it unless it says something of its own.
 * @property tagKey The option's automation key, the same in every language: the option is `SelectOption_<tagKey>`, or
 *   `SelectOption_<index>` without one, inside the tag of a select that has a key: `Select_country.SelectOption_tr`.
 *   In a multi select it is `MultiSelectOption_<tagKey>`, inside `MultiSelect_<the control's key>`.
 */
@Immutable
public class SelectOption<out T>(
    public val value: T,
    public val label: String,
    public val icon: ImageVector? = null,
    public val enabled: Boolean = true,
    public val group: String? = null,
    public val supportingText: String? = null,
    public val leading: (@Composable () -> Unit)? = null,
    public val tagKey: String? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is SelectOption<*> &&
            value == other.value && label == other.label && icon == other.icon &&
            enabled == other.enabled && group == other.group && supportingText == other.supportingText &&
            leading == other.leading && tagKey == other.tagKey
    }

    override fun hashCode(): Int =
        arrayOf(value, label, icon, enabled, group, supportingText, leading, tagKey).contentHashCode()

    override fun toString(): String =
        "SelectOption(value=$value, label=$label, icon=$icon, enabled=$enabled, group=$group, " +
            "supportingText=$supportingText, own=${leading != null}, tagKey=$tagKey)"
}

/**
 * One choice out of a list the control opens: a country, a currency, a plan.
 *
 * It is a text field's box with a chevron at its end, with a field's label, placeholder, error and supporting text,
 * and a list that opens under the box, as wide as the box. What is chosen is its caller's and not the control's: it
 * is given [selected] and asks for another with [onSelect]. A press on the field opens the list, and so do Enter and
 * the space bar while the field has the focus. Choosing an option closes it, and so do a press outside it, Escape,
 * back and a page that scrolls the box out of view, which choose nothing. While the list is open the box is drawn as a
 * field with the focus.
 *
 * By itself the field is as wide as a text field, and its box grows with a choice longer than that. Asked how wide it
 * would be, it answers with what the longest of its options needs, in the box and in a row of the list, with its
 * placeholder and its label: `Modifier.width(IntrinsicSize.Max)` makes a select that is no wider than its options
 * and as wide whichever of them is chosen, as one in a toolbar or in a table's foot is. An option's own mark
 * ([SelectOption.leading]) counts as an icon there, and [trailing] is not counted: a select with a wider mark, or with
 * a note at its box's end, is given a width.
 *
 * The list hangs under the box, over the field's help where it has any, never closer than the style's margin to the
 * edges of the window, its system bars or the keyboard. It opens there where the room holds three of its rows, or
 * all of them where it has fewer, and is as tall as that room at the most, its rows scrolling. With less room than
 * that it opens above the box, and with too little on both sides it lies over the box. Once open it stays on its side
 * while one of its rows has room there: the keyboard, which comes as the list is used, makes it shorter where it is.
 * More options than fit its tallest height scroll, and it opens with the chosen one in view. That option is marked by
 * its row's fill and a tick, and not by a colour alone.
 *
 * Opened by the keyboard the list takes the focus on the chosen option, or on its first. The arrows walk the options
 * and go round from the last to the first, Home and End go to the first and the last, and Enter and the space bar
 * choose. Opened by a touch or a click no option shows the focus, and the first arrow moves on from the chosen one.
 * Once the list has closed the focus is on the field again.
 *
 * With [searchable] the list has a field that narrows the options to those whose label holds what is typed, and the
 * list is as short as the options that are left. The field is at the list's edge next to the box, its top, or its
 * bottom where the list is above the box, so that it stays where it is while the list gets shorter. The focus stays
 * in that field: the arrows move a mark among the options that match, and the keyboard's action chooses the marked
 * one, which is the first match as soon as something is typed.
 *
 * Use it for a list short enough to read, or one worth searching. Two or three choices that should all be in view are
 * a radio group or a segment button, actions are a menu, and several values at once are a `PantrixMultiSelect`.
 *
 * @param options the choices, in the order they are shown. With none, the list says so.
 * @param selected what is chosen now: the first option whose value it equals. A value no option has is nothing
 *   chosen, and so is null, unless an option stands for it.
 * @param onSelect asked for another choice, with the option's value. It is asked for the chosen one again too.
 * @param modifier the modifier of the whole field: its label, its box and what is under it. `fillMaxWidth()` fills
 *   a form's column, and `width(IntrinsicSize.Max)` is as wide as the options need.
 * @param enabled whether the list can be opened. A select that cannot be takes no focus, is drawn in the disabled
 *   colours and says so.
 * @param label what the choice is, written above the box: the field's name for a screen reader, and what its list is
 *   announced as.
 * @param placeholder shown in the box while nothing is chosen.
 * @param supportingText help under the box. With [error] it is the message that says what to put right, which a
 *   screen reader announces as the error.
 * @param error whether the choice is wrong: the border, the label and the supporting text turn to the danger role,
 *   and a screen reader is told.
 * @param searchable whether the list has a field to search its options by.
 * @param searchPlaceholder what the search field shows while it is empty, and what it is called. The theme's word
 *   for a search where it is null.
 * @param style this call's own style, the one its list is drawn with: over every enclosing one and under the density.
 *   Only the fields it sets change.
 * @param fieldStyle this call's own `TextFieldStyle`, the one its box is drawn with: over every enclosing one and
 *   under the density. Only the fields it sets change.
 * @param colors its list's own colours, in place of the theme's roles: the ones it sets are used, and the rest stay
 *   the theme's.
 * @param fieldColors its box's own colours, as a text field takes them. A disabled select is drawn in the theme's
 *   disabled colours whatever is given.
 * @param contentDescription what a screen reader says for the field: its name where it has no [label], as a select in
 *   a toolbar has none.
 * @param interactionSource the field's interactions, hoisted: its focus, its hover and its presses. It keeps a source
 *   of its own when this is null.
 * @param presentation how the list is shown: under the field, by default; as a sheet from the bottom of the window,
 *   its title the field's label or [sheetTitle]; or the one in a narrow window and the other in a wider one. Chosen as
 *   the list opens, it stays until the list has closed.
 * @param footer what stands under the list's options, whatever is searched: a note on what the list holds. It is
 *   given the list's quieter colour and the footnote type, and takes nothing of the keyboard's walk unless it holds a
 *   control. Null for nothing there.
 * @param trailing a note at the box's end, after the choice, in the help's quieter colour and the footnote type: what
 *   kind of thing the choice is, as an event's kind after its name. Shown while something is chosen.
 * @param empty what the list says where it has no rows to show, given what is searched (empty where nothing is): a
 *   line of the app's own, or a control, as a Try again for options that could not be read. In the list's quieter
 *   colour and the label's type. The theme's `noOptions` and `noMatches` where it is null.
 * @param loading whether the options are still being read: rows of placeholders stand after those there are, and a
 *   screen reader hears that the list is loading. The list says nothing of being empty meanwhile.
 * @param sheetTitle the title of the list shown as a sheet, where it is to be other than [label]: what the choice is
 *   for, where the field has no label over it.
 * @param tagKey the field's automation key: the field is `Select_<tagKey>`, its list `SelectList_<tagKey>`, the
 *   list's search field `SelectSearch_<tagKey>`, and its options are named inside it,
 *   `Select_<tagKey>.SelectOption_<option's key>`. It reports that its list opened and that an option was chosen, by
 *   the option's key and never by its label.
 */
@PantrixComponent(
    name = "Select",
    category = "overlay",
    description = "One choice out of a list the control opens under itself, in a text field's own box; the list can " +
        "be searched, options can have icons and can be disabled one by one, and it binds to a form's field.",
    keywords = ["dropdown", "picker", "combobox", "options", "single select", "searchable dropdown"]
)
@PantrixExample(
    title = "A country, with nothing chosen at first",
    code = """
var country by rememberSaveable { mutableStateOf<String?>(null) }
PantrixSelect(
    options = countries.map { SelectOption(value = it.code, label = it.name, tagKey = it.code) },
    selected = country,
    onSelect = { country = it },
    label = stringResource(R.string.country),
    placeholder = stringResource(R.string.choose_a_country),
    tagKey = "country"
)
"""
)
@PantrixExample(
    title = "Bound to a form's field, where a choice has to be made",
    code = """
val form = rememberFormState()
val plan = form.field<String?>("plan", initial = null, Rules.required(stringResource(R.string.plan_required)))
PantrixSelect(
    field = plan,
    options = plans.map { SelectOption(value = it.id, label = it.name, tagKey = it.id) },
    label = stringResource(R.string.plan)
)
"""
)
@PantrixExample(
    title = "A list that is searched, with options that cannot be chosen",
    code = """
PantrixSelect(
    options = languages.map {
        SelectOption(value = it.id, label = it.name, enabled = it.supported, tagKey = it.id)
    },
    selected = language,
    onSelect = { language = it },
    label = stringResource(R.string.language),
    searchable = true,
    searchPlaceholder = stringResource(R.string.search_languages),
    tagKey = "language"
)
"""
)
@PantrixExample(
    title = "As wide as its options need, in a toolbar",
    code = """
PantrixSelect(
    options = zooms.map { SelectOption(value = it.percent, label = it.label, tagKey = it.key) },
    selected = zoom,
    onSelect = { zoom = it },
    modifier = Modifier.width(IntrinsicSize.Max),
    contentDescription = stringResource(R.string.zoom),
    tagKey = "zoom"
)
"""
)
@PantrixExample(
    title = "Icons before the options, in colours of its own, with no label",
    code = """
val success = PantrixTheme.colors.success
PantrixSelect(
    options = folders.map {
        SelectOption(value = it.id, label = it.name, icon = PantrixIcons.Folder, tagKey = it.id)
    },
    selected = folder,
    onSelect = { folder = it },
    colors = SelectColors(selectedContainer = success.container),
    fieldColors = TextFieldColors(focusedBorder = success.color),
    contentDescription = stringResource(R.string.folder),
    tagKey = "folder"
)
"""
)
@Composable
public fun <T> PantrixSelect(
    options: List<SelectOption<T>>,
    selected: T?,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: String? = null,
    placeholder: String? = null,
    supportingText: String? = null,
    error: Boolean = false,
    searchable: Boolean = false,
    searchPlaceholder: String? = null,
    style: SelectStyle? = null,
    fieldStyle: TextFieldStyle? = null,
    colors: SelectColors? = null,
    fieldColors: TextFieldColors? = null,
    contentDescription: String? = null,
    interactionSource: MutableInteractionSource? = null,
    presentation: OverlayPresentation = OverlayPresentation.Popover,
    footer: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    empty: (@Composable (query: String) -> Unit)? = null,
    loading: Boolean = false,
    sheetTitle: String? = null,
    tagKey: String? = null
) {
    // The first option of the chosen value: two options of one value are one choice, shown on the first.
    val chosen = options.indexOfFirst { it.value == selected }
    SelectField(
        kind = SelectKind(COMPONENT, several = false, searchable, searchPlaceholder),
        options = options,
        chosen = if (chosen == NOTHING) emptySet() else setOf(chosen),
        valueText = options.getOrNull(chosen)?.label,
        onPick = { index -> onSelect(options[index].value) },
        modifier = modifier,
        enabled = enabled,
        error = error,
        words = SelectWords(label, placeholder, supportingText, contentDescription, sheetTitle),
        looks = SelectLooks(style, fieldStyle, colors, fieldColors),
        tagKey = tagKey,
        interactionSource = interactionSource,
        presentation = presentation,
        slots = SelectSlots(trailing, empty, loading, footer)
    )
}

/**
 * A select bound to a form's field: its choice, its error and its name come from [field].
 *
 * A choice changes the field and marks it touched, so a rule's message shows after the first choice, or when the form
 * is submitted, and not on a form nobody has touched. While the field is in error the message takes the place of
 * [supportingText], rather than standing beside it. The field's id is the select's automation key, `Select_<id>`,
 * with its options inside it, and the form can send the focus here when it is submitted with this field in error.
 *
 * A choice that has to be made is a field of a nullable value that starts at null, with `Rules.required`. Its options
 * are options of the value itself: a `SelectOption<String>` is an option of a `FormField<String?>`.
 *
 * It is an overload of its own and not a parameter of the controlled form, so that a choice and a field cannot both
 * be given.
 *
 * @param field the field the select shows and changes.
 * @param options the choices, in the order they are shown.
 * @param modifier the modifier of the whole field: its label, its box and what is under it.
 * @param enabled whether the list can be opened.
 * @param label what the choice is, written above the box: the field's name for a screen reader.
 * @param placeholder shown in the box while nothing is chosen.
 * @param supportingText help under the box, while the field has no error to show there.
 * @param searchable whether the list has a field to search its options by.
 * @param searchPlaceholder what the search field shows while it is empty, and what it is called.
 * @param style this call's own style, the one its list is drawn with: over every enclosing one and under the density.
 * @param fieldStyle this call's own `TextFieldStyle`, the one its box is drawn with.
 * @param colors its list's own colours: the ones it sets, with the theme's for the rest.
 * @param fieldColors its box's own colours, as a text field takes them.
 * @param contentDescription what a screen reader says for the field where it has no [label].
 * @param interactionSource the field's interactions, hoisted. It keeps a source of its own when this is null.
 * @param presentation how the list is shown: under the field, as a sheet, or by the window's width.
 * @param footer what stands under the list's options: a note on what the list holds.
 * @param trailing a note at the box's end, after the choice, while something is chosen.
 * @param empty what the list says where it has no rows to show, given what is searched.
 * @param loading whether the options are still being read: rows of placeholders stand after those there are.
 * @param sheetTitle the title of the list shown as a sheet, where it is to be other than [label].
 */
@Composable
public fun <T> PantrixSelect(
    field: FormField<T>,
    options: List<SelectOption<T>>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: String? = null,
    placeholder: String? = null,
    supportingText: String? = null,
    searchable: Boolean = false,
    searchPlaceholder: String? = null,
    style: SelectStyle? = null,
    fieldStyle: TextFieldStyle? = null,
    colors: SelectColors? = null,
    fieldColors: TextFieldColors? = null,
    contentDescription: String? = null,
    interactionSource: MutableInteractionSource? = null,
    presentation: OverlayPresentation = OverlayPresentation.Popover,
    footer: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    empty: (@Composable (query: String) -> Unit)? = null,
    loading: Boolean = false,
    sheetTitle: String? = null
) {
    PantrixSelect(
        options = options,
        selected = field.value,
        onSelect = { value ->
            field.onValueChange(value)
            // Choosing is the whole of what is done here: the field is checked now, and not when the focus leaves.
            field.onFocusLost()
        },
        modifier = modifier.boundTo(field),
        enabled = enabled,
        label = label,
        placeholder = placeholder,
        supportingText = field.error ?: supportingText,
        error = field.error != null,
        searchable = searchable,
        searchPlaceholder = searchPlaceholder,
        style = style,
        fieldStyle = fieldStyle,
        colors = colors,
        fieldColors = fieldColors,
        contentDescription = contentDescription,
        tagKey = field.id,
        interactionSource = interactionSource,
        presentation = presentation,
        footer = footer,
        trailing = trailing,
        empty = empty,
        loading = loading,
        sheetTitle = sheetTitle
    )
}

private const val COMPONENT = "Select"

/** The place of nothing among the options: what a search for a value that no option has comes back with. */
private const val NOTHING = -1
