package com.pantrixui.android.components.overlay.select

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.min
import com.pantrixui.android.components.common.folded
import com.pantrixui.android.components.common.underAPointer
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.checkbox.CheckboxMark
import com.pantrixui.android.components.elements.divider.PantrixDivider
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.selection.rememberPartTestTag
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.inputs.textfield.FieldInput
import com.pantrixui.android.components.inputs.textfield.FieldLook
import com.pantrixui.android.components.inputs.textfield.FieldParts
import com.pantrixui.android.components.inputs.textfield.StateFieldEngine
import com.pantrixui.android.components.inputs.textfield.TextFieldColors
import com.pantrixui.android.components.inputs.textfield.TextFieldDecoration
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.components.inputs.textfield.fieldTextStyle
import com.pantrixui.android.components.inputs.textfield.typed
import com.pantrixui.android.components.overlay.anchored.LocalOverlayIsAbove
import com.pantrixui.android.components.overlay.menu.Hairline
import com.pantrixui.android.components.overlay.menu.walkedByTheKeyboard
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.primitives.pantrixPressIndicationWithColor
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.iconsize.toDp
import com.pantrixui.android.foundation.token.style.toShape
import kotlinx.coroutines.flow.drop
import kotlin.math.roundToInt

/**
 * What an open list is told: the options and which of them are chosen, how a row shows that it is, what the list is
 * drawn with, and whose list it is.
 *
 * @property kind The control the list belongs to: its name, which the rows' tags and the search field's carry, and
 *   whether it takes several choices. Its rows are check boxes then, and a choice is marked by its box and not by the
 *   row's fill.
 * @property chosen The places of the chosen options among [options].
 * @property tag The control's tag, which names the rows inside it where the control has a [tagKey] of its own.
 * @property search The field the list is searched by, or null for a list that is not searched.
 * @property inASheet Whether the list is shown in a sheet, with no panel of its own: its rows reach the sheet's edges
 *   and what they say stands as far in as a sheet's content does.
 * @property footer What stands under the options, or null for nothing.
 * @property empty What the list says where it has no rows, given what is searched, or null for the theme's words.
 * @property loading Whether the options are still being read: rows of placeholders stand after those there are.
 */
@Immutable
@Suppress("LongParameterList") // What the list holds, what it is drawn with, whose it is, and where it stands.
internal class SelectListSpec<T>(
    val kind: SelectKind,
    val options: List<SelectOption<T>>,
    val chosen: Set<Int>,
    val style: SelectStyle,
    val paint: SelectPaint,
    val tag: String?,
    val tagKey: String?,
    val search: SelectSearch? = null,
    val inASheet: Boolean = false,
    val footer: (@Composable () -> Unit)? = null,
    val empty: (@Composable (query: String) -> Unit)? = null,
    val loading: Boolean = false
) {
    val component: String get() = kind.component
    val several: Boolean get() = kind.several
}

/**
 * The field a list is searched by.
 *
 * @property placeholder What the field shows while it is empty, and what it is called. Null for the theme's word.
 * @property style The style of the control's own box, which the field is as tall as and takes its icon from.
 * @property colors The colours of the control's own box: the field has its caret's.
 */
@Immutable
internal data class SelectSearch(
    val placeholder: String?,
    val style: TextFieldStyle,
    val colors: TextFieldColors
)

/**
 * The list a select opens, without the layer it is shown in: the panel, and in it one row for each option, with the
 * chosen ones marked. It is as wide as it is given room, which the layer makes its box's width, and more rows than fit
 * its tallest height scroll by [scroll].
 *
 * A list of one choice marks it by the row's fill and a tick, and a list of several by a check box in every row. A
 * list that opens shows its first choice: it starts scrolled to where that row is.
 *
 * The keyboard walks the rows as it walks a menu's, from the chosen row on. A list that is searched keeps the focus
 * in its search field instead, so that typing never stops: the arrows there move a mark among the rows that match,
 * and the keyboard's action chooses the marked one.
 *
 * In a sheet ([SelectListSpec.inASheet]) there is no panel: the field and the rows stand on the sheet, as tall as the
 * room it leaves them.
 */
@Composable
internal fun <T> SelectList(
    spec: SelectListSpec<T>,
    scroll: ScrollState = rememberScrollState(),
    onPick: (index: Int) -> Unit
) {
    val style = spec.style
    val rowHeight = style.rowHeight()
    val query = rememberTextFieldState()
    val typed = if (spec.search == null) "" else query.text.toString().trim()
    val language = PantrixTheme.locale.language
    val listed = remember(spec.options, typed, language) { spec.options.matching(typed, language) }
    // Where the list first looks, and where its keyboard starts: the first chosen row that is listed and can be
    // chosen.
    val first = spec.chosen.filter { it in listed && spec.options[it].enabled }.minOrNull()
    val marked = rememberMarkedRow(spec, query, scroll, first)
    // What the search field is told, kept: every keystroke composes the list again, and a field told something new
    // each time would be composed again with it at every letter that is typed in it.
    val currentListed by rememberUpdatedState(listed)
    val currentOnPick by rememberUpdatedState(onPick)
    val move = remember(marked) { { forward: Boolean -> marked.move(currentListed, forward) } }
    val choose = remember(marked) { { marked.choose { index -> currentOnPick(index) } } }

    StartsWithItsChoiceInView(
        scroll = scroll,
        // As the list opens nothing is searched, so a choice's place among the options is its place among the
        // rows. With nothing chosen the list looks at its first row, which is where it is.
        row = first ?: 0,
        rowHeight = rowHeight,
        room = style.maxHeight - spec.aroundItsRows()
    )
    val panel: @Composable (@Composable () -> Unit) -> Unit = { inside ->
        if (spec.inASheet) {
            Box(Modifier.fillMaxWidth()) { inside() }
        } else {
            PantrixSurface(
                modifier = Modifier.fillMaxWidth().heightIn(max = style.maxHeight),
                color = spec.paint.container,
                shape = style.shape.toShape(),
                border = spec.paint.border,
                elevation = style.elevation
            ) {
                inside()
            }
        }
    }
    panel {
        // The field is next to the list's box: over the rows of a list that hangs under its box, and under them in a
        // list that stands above it. A search makes the list as short as the rows it leaves, at the edge that is far
        // from the box, and the field that is typed in stays where it is. In a sheet it is over the rows.
        val fieldLast = LocalOverlayIsAbove.current
        FieldAndRows(fieldLast = fieldLast) {
            spec.search?.let { search ->
                SearchRow(
                    field = SearchField("${spec.component}Search", spec.tagKey, search, spec.paint),
                    query = query,
                    last = fieldLast,
                    onMove = move,
                    onChoose = choose
                )
            }
            Rows(
                spec = spec,
                rows = ListedRows(listed, first, marked.row, rowHeight, typed),
                modifier = Modifier.layoutId(ROWS_SLOT),
                scroll = scroll,
                onPick = onPick
            )
            spec.footer?.let { footer -> ListFooter(spec, footer) }
        }
    }
}

/**
 * A list's search field, its rows and what stands under them, one over another: the field first, or last where
 * [fieldLast], and the footer right under the rows. The rows have what the field and the footer leave of the height,
 * and are no taller than they need to be, so that all of them together are as tall as a search leaves them.
 */
@Composable
private fun FieldAndRows(
    fieldLast: Boolean,
    content: @Composable () -> Unit
) {
    Layout(content = content) { measurables, constraints ->
        val loose = constraints.copy(minHeight = 0)
        val field = measurables.firstOrNull { it.layoutId == FIELD_SLOT }?.measure(loose)
        val footer = measurables.firstOrNull { it.layoutId == FOOTER_SLOT }?.measure(loose)
        val fieldHeight = field?.height ?: 0
        val footerHeight = footer?.height ?: 0
        val bounded = loose.hasBoundedHeight
        val forRows = if (bounded) {
            (loose.maxHeight - fieldHeight - footerHeight).coerceAtLeast(0)
        } else {
            Constraints.Infinity
        }
        val rows = measurables.first { it.layoutId == ROWS_SLOT }.measure(loose.copy(maxHeight = forRows))
        val width = constraints.constrainWidth(maxOf(field?.width ?: 0, rows.width, footer?.width ?: 0))
        val height = constraints.constrainHeight(fieldHeight + rows.height + footerHeight)
        layout(width, height) {
            val rowsTop = if (fieldLast) 0 else fieldHeight
            rows.place(x = 0, y = rowsTop)
            footer?.place(x = 0, y = rowsTop + rows.height)
            field?.place(x = 0, y = if (fieldLast) rows.height + footerHeight else 0)
        }
    }
}

/**
 * The rows a list shows now.
 *
 * @property listed The places of the options that are listed, in order: all of them, or those a search has left.
 * @property first The place of the row the list first looks at and its keyboard starts from, or null.
 * @property marked The place of the row the keyboard is on while the focus is in the search field, or null.
 * @property height The least a row is tall.
 * @property query What is searched, or nothing where the list is not.
 */
@Immutable
private class ListedRows(
    val listed: List<Int>,
    val first: Int?,
    val marked: Int?,
    val height: Dp,
    val query: String
)

/**
 * The rows, which scroll by [scroll] inside the panel's padding, or a line that says there are none. In a list that
 * is not searched the keyboard walks them, from the first chosen one on.
 */
@Composable
private fun <T> Rows(
    spec: SelectListSpec<T>,
    rows: ListedRows,
    modifier: Modifier,
    scroll: ScrollState,
    onPick: (index: Int) -> Unit
) {
    val strings = PantrixTheme.strings
    val start = remember { FocusRequester() }
    // In a list that is searched the focus stays in the field, and the rows are no stops.
    val walked = if (spec.search == null) {
        // With nothing chosen no row carries the start, and the walk is told of none: asked for the focus, a
        // requester that is on nothing does nothing but print Compose's warning.
        Modifier.walkedByTheKeyboard(start.takeIf { rows.first != null })
    } else {
        Modifier
    }
    Column(
        modifier = modifier
            .then(walked)
            // The rows stand inside the hairline around the panel and not under it, as a menu's do: in a sheet, which
            // has none, they reach its edges.
            .padding(horizontal = if (spec.inASheet) 0.dp else Hairline, vertical = spec.style.verticalPadding)
            .verticalScroll(scroll)
            .then(if (spec.several) Modifier else Modifier.selectableGroup())
    ) {
        val empty = spec.empty
        when {
            rows.listed.isNotEmpty() || spec.loading -> Unit

            empty != null -> EmptyPlace(spec, rows.height) { empty(rows.query) }

            else -> QuietRow(
                text = if (spec.options.isEmpty()) strings.noOptions else strings.noMatches,
                spec = spec,
                height = rows.height
            )
        }
        rows.listed.forEachIndexed { at, index ->
            val group = spec.options[index].group
            if (group != null && (at == 0 || spec.options[rows.listed[at - 1]].group != group)) {
                GroupHeader(name = group, count = rows.listed.countRunFrom(at, spec.options), spec = spec)
            }
            SelectRow(
                spec = spec,
                index = index,
                height = rows.height,
                place = RowPlace(
                    start = start.takeIf { index == rows.first },
                    marked = rows.marked == index,
                    shown = index == rows.first || rows.marked == index,
                    scroll = scroll
                ),
                onPick = onPick
            )
        }
        if (spec.loading) LoadingRows(spec, rows.height)
    }
}

/**
 * Where a row stands in what the keyboard does with the list.
 *
 * @property start The requester of the row the keyboard's walk starts from, on that row, and null on every other.
 * @property marked Whether the keyboard is on this row while the focus is in the search field.
 * @property shown Whether the list scrolls to have this row in view.
 * @property scroll What the rows scroll by.
 */
@Immutable
private class RowPlace(
    val start: FocusRequester?,
    val marked: Boolean,
    val shown: Boolean,
    val scroll: ScrollState
)

/**
 * One option: its icon, its label, and how it shows that it is chosen. In a list of one choice it is one of a group of
 * which one is selected, and in a list of several it is a check box.
 */
@Composable
private fun <T> SelectRow(
    spec: SelectListSpec<T>,
    index: Int,
    height: Dp,
    place: RowPlace,
    onPick: (index: Int) -> Unit
) {
    val option = spec.options[index]
    val style = spec.style
    val iconSize = style.iconSize.toDp()
    val paint = spec.paint
    val platform = PantrixTheme.platform
    val chosen = index in spec.chosen
    val filled = chosen && !spec.several
    val ink = when {
        !option.enabled -> paint.disabled
        filled -> paint.selectedContent
        else -> paint.content
    }
    val ring = paint.ringOn(filled, ink)
    val tag = rememberPartTestTag(
        control = spec.tag,
        controlKey = spec.tagKey,
        part = "${spec.component}Option",
        key = option.tagKey ?: index.toString()
    )
    val source = remember { MutableInteractionSource() }
    val press = pantrixPressIndicationWithColor(ink)
    // A requester on every row, the walk's own on the row it starts at: a row that becomes that row, as a row that is
    // ticked first does, keeps its modifiers as they were, and with them the focus it has.
    val own = remember { FocusRequester() }

    Row(
        modifier = Modifier
            .pantrixTestTag(tag)
            .checkedAsAnOption(option.label, option.enabled, ink, paint, filled)
            .focusRequester(place.start ?: own)
            .inViewWhile(place.shown, place.scroll)
            .heightIn(min = height)
            // Inside the row: the rows meet the panel's edges, and a ring around one would be cut by the panel.
            .focusRing(source, RectangleShape, ring, platform.focusRingWidth, inset = true)
            .ringedWhile(place.marked, ring, platform.focusRingWidth)
            .background(if (filled) paint.selectedContainer else Color.Transparent)
            .underAPointer(source, ink)
            .focusProperties { if (spec.search != null) canFocus = false }
            .then(
                if (spec.several) {
                    Modifier.toggleable(chosen, source, press, option.enabled, Role.Checkbox) { onPick(index) }
                } else {
                    Modifier.selectable(chosen, source, press, option.enabled, Role.RadioButton) { onPick(index) }
                }
            )
            // The label starts the style's padding from the panel's edge, the hairline counted in; a label with a note
            // under it keeps a little room above and below, so that two lines taller than a row do not meet the next.
            .padding(
                horizontal = spec.rowInset(),
                vertical = if (option.supportingText != null) PantrixTheme.spacing.xs else 0.dp
            ),
        horizontalArrangement = Arrangement.spacedBy(style.iconGap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (spec.several) CheckboxMark(state = ToggleableState(chosen), enabled = option.enabled)
        val quiet = if (option.enabled) paint.quiet else paint.disabled
        OptionWords(option, ink, iconSize, quiet, gap = style.iconGap)
        if (filled) {
            PantrixIcon(imageVector = PantrixIcons.Check, contentDescription = null, size = iconSize, tint = ink)
        }
    }
}

/**
 * Scrolls the rows by [scroll] until this row is in view, while it is [shown], and moves nothing else. A request to
 * be brought into view would be handed on from the list to everything it stands in, the window among them, which
 * Android may answer by moving what the keyboard is typed into.
 */
private fun Modifier.inViewWhile(
    shown: Boolean,
    scroll: ScrollState
): Modifier = composed {
    // Where the row stands among the rows, from its top to its bottom, in pixels: told when it is placed.
    var span by remember { mutableStateOf<IntRange?>(null) }
    LaunchedEffect(shown, span) {
        val row = span
        if (shown && row != null) scroll.show(row)
    }
    onPlaced { coordinates ->
        val top = coordinates.positionInParent().y.roundToInt()
        span = top..top + coordinates.size.height
    }
}

/** Scrolls as little as shows all of [row], which is given from its top to its bottom among what is scrolled. */
private suspend fun ScrollState.show(row: IntRange) {
    when {
        row.first < value -> scrollTo(row.first)
        row.last > value + viewportSize -> scrollTo(row.last - viewportSize)
    }
}

/** What a list says in place of its rows while it has none to show: a line as tall as a row, in the quiet colour. */
@Composable
private fun <T> QuietRow(
    text: String,
    spec: SelectListSpec<T>,
    height: Dp
) {
    Box(
        modifier = Modifier
            .heightIn(min = height)
            .padding(horizontal = spec.rowInset()),
        contentAlignment = Alignment.CenterStart
    ) {
        PantrixText(text = text, style = PantrixTheme.typography.label, color = spec.paint.quiet)
    }
}

/**
 * What the search field of a list is: the name its tag and its events carry, the key of the control it belongs to,
 * and what it is drawn with. It is compared by what it holds: a field told the same again is not composed again.
 */
@Immutable
private data class SearchField(
    val component: String,
    val tagKey: String?,
    val search: SelectSearch,
    val paint: SelectPaint
)

/**
 * The field a list is searched by, over a line that parts it from the rows: a text field with no box of its own, in
 * the list's colours, with a lens before it and a button that empties it.
 *
 * The focus stays here while the list is open, so the keys that would walk the rows are heard here: an arrow moves the
 * mark by [onMove], and the keyboard's action chooses the marked row by [onChoose].
 *
 * It takes the focus at a tap, and not as the list opens, so that the keyboard does not cover a list nobody asked to
 * search.
 *
 * What it is told is the same from one letter to the next, so that typing composes the rows again and not the field
 * that is typed in.
 *
 * @param last whether the field is under the rows, at the panel's bottom edge, and the line over it: where the list
 *   stands above its box. Otherwise it is over the rows, at the top edge, and the line under it.
 * @param onChoose chooses the marked row and says whether there was one.
 */
@Composable
private fun SearchRow(
    field: SearchField,
    query: TextFieldState,
    last: Boolean,
    onMove: (forward: Boolean) -> Unit,
    onChoose: () -> Boolean
) {
    val search = field.search
    val words = search.placeholder ?: PantrixTheme.strings.search
    val look = search.lookOn(field.paint)
    val parts = searchParts(words, look.style.iconSize.toDp())
    val input = FieldInput(
        lineLimits = TextFieldLineLimits.SingleLine,
        // What is typed is looked for as it is typed: a keyboard that puts a word of its own in its place, as
        // Android's keyboards do when their action is pressed, would search for something else.
        keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, imeAction = ImeAction.Done),
        onKeyboardAction = actionThatChooses(onChoose),
        inputTransformation = null,
        outputTransformation = null,
        contentType = null
    )

    // Inside the hairline at the panel's edge the field is at, and at its sides.
    val insideTheEdge = PaddingValues(
        start = Hairline,
        top = if (last) 0.dp else Hairline,
        end = Hairline,
        bottom = if (last) Hairline else 0.dp
    )
    Column(modifier = Modifier.layoutId(FIELD_SLOT)) {
        if (last) PantrixDivider(color = field.paint.border)
        Box(modifier = Modifier.padding(insideTheEdge)) {
            val heard = Modifier.fillMaxWidth().arrowsMoveTheMark(onMove)
            SearchInput(field, query, SearchDrawing(look, parts, input), heard)
        }
        if (!last) PantrixDivider(color = field.paint.border)
    }
}

/** What the search field is drawn with and how it is typed in. */
private class SearchDrawing(
    val look: FieldLook,
    val parts: FieldParts,
    val input: FieldInput
)

/** The search field itself: a text field's engine and its decoration, with no box of its own. */
@Composable
private fun SearchInput(
    field: SearchField,
    query: TextFieldState,
    drawing: SearchDrawing,
    modifier: Modifier
) {
    val component = field.component
    val look = drawing.look
    val parts = drawing.parts
    val input = drawing.input
    StateFieldEngine(
        component = component,
        state = query,
        modifier = modifier,
        enabled = true,
        readOnly = false,
        error = false,
        parts = parts,
        input = input,
        textStyle = fieldTextStyle(enabled = true, color = look.colors.text, base = look.style.typed()),
        cursorColor = look.colors.cursor,
        errorColor = look.colors.error,
        tagKey = field.tagKey,
        interactionSource = null
    ) { frame, innerTextField ->
        TextFieldDecoration(component, look, parts, frame, field.tagKey, innerTextField = innerTextField)
    }
}

/**
 * How the search field is drawn on a list painted with [paint]: the box's own style, with no fill and no border of its
 * own, its words in the list's colours and its caret in the box's. In a list narrower than a field is by itself it is
 * as narrow as the list: a field's least width is no more than the room it is given.
 */
private fun SelectSearch.lookOn(paint: SelectPaint): FieldLook = FieldLook(
    style = style,
    colors = colors.copy(
        container = Color.Transparent,
        border = Color.Transparent,
        hoveredBorder = Color.Transparent,
        focusedBorder = Color.Transparent,
        text = paint.content,
        placeholder = paint.quiet,
        icon = paint.quiet
    ),
    enabled = true,
    editable = true,
    error = false,
    singleLine = true
)

/**
 * What stands around the search field's text: a lens before it, [words] while it is empty, and a button that empties
 * it.
 */
private fun searchParts(
    words: String,
    iconSize: Dp
): FieldParts = FieldParts(
    label = null,
    placeholder = words,
    supportingText = null,
    leadingIcon = { PantrixIcon(imageVector = PantrixIcons.Search, contentDescription = null, size = iconSize) },
    trailingIcon = null,
    showClearButton = true,
    counterLimit = null,
    // The words are the field's name too: said once, by this, and left to the eye as a placeholder.
    contentDescription = words
)

/**
 * What the keyboard's action does in the search field: it chooses the marked row by [onChoose], which says whether
 * there was one. Where there was none the action is the keyboard's own, which puts the keyboard away.
 */
internal fun actionThatChooses(onChoose: () -> Boolean): KeyboardActionHandler =
    KeyboardActionHandler { performDefaultAction -> if (!onChoose()) performDefaultAction() }

/**
 * An arrow down and an arrow up move the mark, forward and back, and go no further: in a field of one line they would
 * move the caret to the text's ends.
 */
private fun Modifier.arrowsMoveTheMark(onMove: (forward: Boolean) -> Unit): Modifier = onPreviewKeyEvent { event ->
    val forward = when (event.key) {
        Key.DirectionDown -> true
        Key.DirectionUp -> false
        else -> return@onPreviewKeyEvent false
    }
    if (event.type == KeyEventType.KeyDown) onMove(forward)
    true
}

/**
 * The row the keyboard is on in a list that is searched, where the focus stays in the search field: the mark the
 * arrows move, which the keyboard's action chooses.
 */
@Stable
internal class MarkedRow<T>(
    private val options: () -> List<SelectOption<T>>,
    private val first: () -> Int?
) {
    /** The marked option's place among the options, or null while no row is marked. */
    var row: Int? by mutableStateOf(null)

    /**
     * Moves the mark to the next row that can be chosen among [listed], or the previous one, round from one end to
     * the other. With no mark yet it moves on from the chosen row, and starts at an end where nothing is chosen.
     */
    fun move(
        listed: List<Int>,
        forward: Boolean
    ) {
        val all = options()
        val stops = listed.filter { all[it].enabled }
        if (stops.isEmpty()) return
        val at = stops.indexOf(row ?: first())
        row = when {
            at < 0 -> if (forward) stops.first() else stops.last()
            forward -> stops[(at + 1) % stops.size]
            else -> stops[(at - 1 + stops.size) % stops.size]
        }
    }

    /** Chooses the marked row, and says whether there was one. */
    fun choose(onPick: (index: Int) -> Unit): Boolean {
        val marked = row ?: return false
        onPick(marked)
        return true
    }
}

/**
 * The mark of a list that is searched. A search that changes starts over: the mark goes to the first row that matches
 * and can be chosen, so that the keyboard's action takes what was typed for, and the rows are back at their top. An
 * emptied search has no mark.
 */
@Composable
private fun <T> rememberMarkedRow(
    spec: SelectListSpec<T>,
    query: TextFieldState,
    scroll: ScrollState,
    first: Int?
): MarkedRow<T> {
    val options by rememberUpdatedState(spec.options)
    val currentFirst by rememberUpdatedState(first)
    val language by rememberUpdatedState(PantrixTheme.locale.language)
    val marked = remember { MarkedRow({ options }, { currentFirst }) }
    if (spec.search != null) {
        LaunchedEffect(query, scroll) {
            // Not the search the list opened with, which is empty: the list starts at its choice.
            snapshotFlow { query.text.toString().trim() }.drop(1).collect { typed ->
                marked.row = if (typed.isEmpty()) {
                    null
                } else {
                    options.matching(typed, language).firstOrNull { options[it].enabled }
                }
                scroll.scrollTo(0)
            }
        }
    }
    return marked
}

/**
 * Starts the rows scrolled to where [row] is, about the middle of the [room] the rows have, before the list is first
 * drawn: a list that opened at its top and then moved would be seen moving.
 *
 * It goes by a row's least height, which is every row's height unless a reader's larger type makes them taller. The
 * row asks to be in view as well once it is laid out, which puts right what this guessed wrong.
 */
@Composable
private fun StartsWithItsChoiceInView(
    scroll: ScrollState,
    row: Int,
    rowHeight: Dp,
    room: Dp
) {
    val above = with(LocalDensity.current) { (rowHeight * row - (room - rowHeight) / 2).toPx() }
    val once = remember { Once() }
    SideEffect {
        // A choice near the top would have the list go back from its top, which a list does not do.
        if (once.take()) scroll.dispatchRawDelta(above)
    }
}

/** Something that is done once. */
private class Once {
    private var taken = false

    /** True the first time it is asked, and false ever after. */
    fun take(): Boolean = !taken.also { taken = true }
}

/**
 * How far in what a row says starts, from the row's edge: the style's padding from the panel's edge, the hairline
 * counted in, or a sheet's content padding in a sheet.
 */
@Composable
internal fun <T> SelectListSpec<T>.rowInset(): Dp =
    if (inASheet) PantrixTheme.spacing.lg else style.horizontalPadding - Hairline

/** The least a row is tall: the style's height, and Android's touch target where that is the taller. */
@Composable
internal fun SelectStyle.rowHeight(): Dp = max(itemHeight, PantrixTheme.platform.minTouchTarget)

/** What a list's panel holds around its rows: its padding, and its search field with the line under it. */
private fun <T> SelectListSpec<T>.aroundItsRows(): Dp {
    val search = search?.let { it.style.height + Hairline * 2 } ?: 0.dp
    return style.verticalPadding * 2 + search
}

/**
 * The least a list is tall beside its box: what it holds around its rows, and [rows] rows of [rowHeight]. Under its
 * box with room for that much, a list is there and as tall as the room; with less it opens above the box. It is no
 * more than the tallest the style lets a list be: one with room for all it will ever show needs no more.
 */
internal fun <T> SelectListSpec<T>.leastHeight(
    rowHeight: Dp,
    rows: Int
): Dp = min(aroundItsRows() + rowHeight * rows, style.maxHeight)

/** The two parts of a list's panel, as its layout tells them apart. */
private const val FIELD_SLOT = "field"
private const val ROWS_SLOT = "rows"
internal const val FOOTER_SLOT = "footer"

/**
 * The places of the options whose label holds [typed], whatever its capitals: all of them for an empty search, which
 * every label holds. Letters are compared as [language] writes them small, as a tree view's filter does: in Turkish
 * "i" finds "İzmir" and not "Iğdır", and "ı" finds "Iğdır".
 */
private fun <T> List<SelectOption<T>>.matching(
    typed: String,
    language: String
): List<Int> {
    val query = typed.folded(language)
    return indices.filter { this[it].label.folded(language).contains(query) }
}

/**
 * Draws the focus ring inside the row while it is [marked]: the row the keyboard is on while the focus stays in the
 * search field, which the row itself cannot show by a focus it does not have.
 */
private fun Modifier.ringedWhile(
    marked: Boolean,
    color: Color,
    width: Dp
): Modifier = if (!marked || width <= 0.dp) {
    this
} else {
    drawWithContent {
        drawContent()
        val stroke = width.toPx()
        drawRect(
            color = color,
            topLeft = Offset(stroke / 2, stroke / 2),
            size = Size(size.width - stroke, size.height - stroke),
            style = Stroke(stroke)
        )
    }
}
