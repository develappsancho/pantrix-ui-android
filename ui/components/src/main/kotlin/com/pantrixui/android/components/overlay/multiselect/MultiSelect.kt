package com.pantrixui.android.components.overlay.multiselect

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.elements.form.FormField
import com.pantrixui.android.components.elements.form.boundTo
import com.pantrixui.android.components.inputs.textfield.TextFieldColors
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.components.overlay.common.OverlayPresentation
import com.pantrixui.android.components.overlay.select.SelectColors
import com.pantrixui.android.components.overlay.select.SelectField
import com.pantrixui.android.components.overlay.select.SelectKind
import com.pantrixui.android.components.overlay.select.SelectLooks
import com.pantrixui.android.components.overlay.select.SelectOption
import com.pantrixui.android.components.overlay.select.SelectSlots
import com.pantrixui.android.components.overlay.select.SelectStyle
import com.pantrixui.android.components.overlay.select.SelectWords
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Several choices out of a list the control opens: the projects a page is narrowed to, the days a shop is open.
 *
 * It is a `PantrixSelect` whose list takes several choices. The box is a text field's, with a chevron at its end and
 * a field's label, placeholder, error and supporting text, and the list opens under it, as wide as the box. Every
 * option is a check box: a press ticks it or clears it, and the list stays open for the next. A press outside the
 * list, Escape and back close it. What is chosen is its caller's and not the control's: it is given [selected] and
 * asks for another set with [onSelectionChange].
 *
 * The box shows the labels of what is chosen, in the options' order with a comma between them and cut at one line,
 * or [valueText] where a caller would rather say it another way: a count, or one word for all of them. With nothing
 * chosen it shows its placeholder. Asked how wide it would be, as `Modifier.width(IntrinsicSize.Max)` asks, it
 * answers as a `PantrixSelect` does, with what the longest of its options needs, whatever is chosen.
 *
 * The keyboard is a select's. Opened by the keyboard the list takes the focus on the first chosen option, or on its
 * first; the arrows walk the options and go round, Home and End go to the first and the last, and Enter and the space
 * bar tick or clear. With [searchable] the list has a field that narrows the options, at its edge nearest the box: at
 * its top under the box, at its foot where the list opens above it. The focus stays in that field, and the keyboard's
 * action ticks or clears the marked option.
 *
 * It shares a select's style and colours, `SelectStyle` and `SelectColors`, and a text field's for its box: a product
 * that restyles its selects restyles these with them.
 *
 * @param options the choices, in the order they are shown. With none, the list says so.
 * @param selected the values that are chosen now: every option whose value is among them is ticked.
 * @param onSelectionChange asked for another set, with the whole of it: the one before with the pressed option's
 *   value put in or taken out.
 * @param modifier the modifier of the whole field: its label, its box and what is under it.
 * @param enabled whether the list can be opened. One that cannot be takes no focus, is drawn in the disabled colours
 *   and says so.
 * @param label what the choice is, written above the box: the field's name for a screen reader, and what its list is
 *   announced as.
 * @param placeholder shown in the box while nothing is chosen.
 * @param supportingText help under the box. With [error] it is the message that says what to put right, which a
 *   screen reader announces as the error.
 * @param error whether the choice is wrong: the border, the label and the supporting text turn to the danger role,
 *   and a screen reader is told.
 * @param valueText what the box shows while something is chosen, in place of the chosen labels.
 * @param searchable whether the list has a field to search its options by.
 * @param searchPlaceholder what the search field shows while it is empty, and what it is called. The theme's word
 *   for a search where it is null.
 * @param style this call's own `SelectStyle`, the one its list is drawn with: over every enclosing one and under the
 *   density. Only the fields it sets change.
 * @param fieldStyle this call's own `TextFieldStyle`, the one its box is drawn with: over every enclosing one and
 *   under the density. Only the fields it sets change.
 * @param colors its list's own colours, in place of the theme's roles: the ones it sets are used, and the rest stay
 *   the theme's. The check boxes are the theme's.
 * @param fieldColors its box's own colours, as a text field takes them. A disabled one is drawn in the theme's
 *   disabled colours whatever is given.
 * @param contentDescription what a screen reader says for the field: its name where it has no [label].
 * @param interactionSource the field's interactions, hoisted: its focus, its hover and its presses. It keeps a source
 *   of its own when this is null.
 * @param presentation how the list is shown: under the field, by default; as a sheet from the bottom of the window,
 *   its title the field's label; or the one in a narrow window and the other in a wider one. Chosen as the list
 *   opens, it stays until the list has closed.
 * @param footer what stands under the list's options, whatever is searched: a note on what the list holds. It is
 *   given the list's quieter colour and the footnote type. Null for nothing there.
 * @param empty what the list says where it has no rows to show, given what is searched (empty where nothing is): a
 *   line of the app's own, or a control, as a Try again for options that could not be read. The theme's words where
 *   it is null.
 * @param loading whether the options are still being read: rows of placeholders stand after those there are.
 * @param sheetTitle the title of the list shown as a sheet, where it is to be other than [label].
 * @param tagKey the field's automation key: the field is `MultiSelect_<tagKey>`, its list
 *   `MultiSelectList_<tagKey>`, the list's search field `MultiSelectSearch_<tagKey>`, and its options are named
 *   inside it, `MultiSelect_<tagKey>.MultiSelectOption_<option's key>`. It reports that its list opened and that an
 *   option was ticked or cleared, by the option's key and never by its label.
 */
@PantrixComponent(
    name = "MultiSelect",
    category = "overlay",
    description = "Several choices out of a list the control opens under itself, each option a check box, in a text " +
        "field's own box; the list can be searched, options can have icons and can be disabled one by one, and it " +
        "binds to a form's field.",
    keywords = ["multiple choice", "multi dropdown", "checkbox dropdown", "tags input", "filter list", "combobox"]
)
@PantrixExample(
    title = "The projects a list is narrowed to, all of them while none is ticked",
    code = """
var chosen by rememberSaveable { mutableStateOf(emptySet<String>()) }
PantrixMultiSelect(
    options = projects.map {
        SelectOption(value = it.id, label = it.name, icon = PantrixIcons.Folder, tagKey = it.id)
    },
    selected = chosen,
    onSelectionChange = { chosen = it },
    placeholder = stringResource(R.string.all_projects, projects.size),
    contentDescription = stringResource(R.string.projects),
    tagKey = "projects"
)
"""
)
@PantrixExample(
    title = "A count in the box, and a list that is searched",
    code = """
PantrixMultiSelect(
    options = languages.map { SelectOption(value = it.id, label = it.name, tagKey = it.id) },
    selected = spoken,
    onSelectionChange = { spoken = it },
    label = stringResource(R.string.languages),
    valueText = pluralStringResource(R.plurals.languages_chosen, spoken.size, spoken.size),
    searchable = true,
    tagKey = "languages"
)
"""
)
@PantrixExample(
    title = "Bound to a form's field, where one at the least has to be chosen",
    code = """
val form = rememberFormState()
val days = form.field(
    "days",
    initial = emptySet<DayOfWeek>(),
    Rules.satisfies(stringResource(R.string.choose_a_day)) { it.isNotEmpty() }
)
PantrixMultiSelect(
    field = days,
    options = DayOfWeek.entries.map { SelectOption(value = it, label = names.getValue(it), tagKey = it.name) },
    label = stringResource(R.string.open_days)
)
"""
)
@Composable
public fun <T> PantrixMultiSelect(
    options: List<SelectOption<T>>,
    selected: Set<T>,
    onSelectionChange: (Set<T>) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: String? = null,
    placeholder: String? = null,
    supportingText: String? = null,
    error: Boolean = false,
    valueText: String? = null,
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
    empty: (@Composable (query: String) -> Unit)? = null,
    loading: Boolean = false,
    sheetTitle: String? = null,
    tagKey: String? = null
) {
    val chosen = options.indices.filter { options[it].value in selected }
    val between = PantrixTheme.strings.listSeparator
    SelectField(
        kind = SelectKind(COMPONENT, several = true, searchable, searchPlaceholder),
        options = options,
        chosen = chosen.toSet(),
        // The chosen labels in the options' own order, whichever was ticked first.
        valueText = if (chosen.isEmpty()) null else valueText ?: chosen.joinToString(between) { options[it].label },
        onPick = { index ->
            val value = options[index].value
            onSelectionChange(if (value in selected) selected - value else selected + value)
        },
        modifier = modifier,
        enabled = enabled,
        error = error,
        words = SelectWords(label, placeholder, supportingText, contentDescription, sheetTitle),
        looks = SelectLooks(style, fieldStyle, colors, fieldColors),
        tagKey = tagKey,
        interactionSource = interactionSource,
        presentation = presentation,
        slots = SelectSlots(empty = empty, loading = loading, footer = footer)
    )
}

/**
 * A multi select bound to a form's field: its choices, its error and its name come from [field].
 *
 * A tick or a clearing changes the field and marks it touched, so a rule's message shows after the first of them, or
 * when the form is submitted, and not on a form nobody has touched. While the field is in error the message takes the
 * place of [supportingText], rather than standing beside it. The field's id is the automation key,
 * `MultiSelect_<id>`, with its options inside it, and the form can send the focus here when it is submitted with this
 * field in error.
 *
 * It is an overload of its own and not a parameter of the controlled form, so that a set and a field cannot both be
 * given.
 *
 * @param field the field the control shows and changes: a set of the options' values.
 * @param options the choices, in the order they are shown.
 * @param modifier the modifier of the whole field: its label, its box and what is under it.
 * @param enabled whether the list can be opened.
 * @param label what the choice is, written above the box: the field's name for a screen reader.
 * @param placeholder shown in the box while nothing is chosen.
 * @param supportingText help under the box, while the field has no error to show there.
 * @param valueText what the box shows while something is chosen, in place of the chosen labels.
 * @param searchable whether the list has a field to search its options by.
 * @param searchPlaceholder what the search field shows while it is empty, and what it is called.
 * @param style this call's own `SelectStyle`, the one its list is drawn with.
 * @param fieldStyle this call's own `TextFieldStyle`, the one its box is drawn with.
 * @param colors its list's own colours: the ones it sets, with the theme's for the rest.
 * @param fieldColors its box's own colours, as a text field takes them.
 * @param contentDescription what a screen reader says for the field where it has no [label].
 * @param interactionSource the field's interactions, hoisted. It keeps a source of its own when this is null.
 * @param presentation how the list is shown: under the field, as a sheet, or by the window's width.
 * @param footer what stands under the list's options: a note on what the list holds.
 * @param empty what the list says where it has no rows to show, given what is searched.
 * @param loading whether the options are still being read: rows of placeholders stand after those there are.
 * @param sheetTitle the title of the list shown as a sheet, where it is to be other than [label].
 */
@Composable
public fun <T> PantrixMultiSelect(
    field: FormField<Set<T>>,
    options: List<SelectOption<T>>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: String? = null,
    placeholder: String? = null,
    supportingText: String? = null,
    valueText: String? = null,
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
    empty: (@Composable (query: String) -> Unit)? = null,
    loading: Boolean = false,
    sheetTitle: String? = null
) {
    PantrixMultiSelect(
        options = options,
        selected = field.value,
        onSelectionChange = { values ->
            field.onValueChange(values)
            // Ticking is the whole of what is done here: the field is checked now, and not when the focus leaves.
            field.onFocusLost()
        },
        modifier = modifier.boundTo(field),
        enabled = enabled,
        label = label,
        placeholder = placeholder,
        supportingText = field.error ?: supportingText,
        error = field.error != null,
        valueText = valueText,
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
        empty = empty,
        loading = loading,
        sheetTitle = sheetTitle
    )
}

private const val COMPONENT = "MultiSelect"
