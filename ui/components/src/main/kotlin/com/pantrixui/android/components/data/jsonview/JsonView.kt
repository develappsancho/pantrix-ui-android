package com.pantrixui.android.components.data.jsonview

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.IntState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.data.common.COPY_INSET
import com.pantrixui.android.components.data.common.COPY_ROOM
import com.pantrixui.android.components.data.common.CopyButton
import com.pantrixui.android.components.data.common.digitsWidth
import com.pantrixui.android.components.data.common.forLines
import com.pantrixui.android.components.elements.scrollbar.ScrollBar
import com.pantrixui.android.components.elements.scrollbar.scrollBar
import com.pantrixui.android.components.elements.scrollbar.scrollBars
import com.pantrixui.android.components.elements.scrollbar.span
import com.pantrixui.android.components.elements.text.SelectableIf
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.iconsize.toDp
import com.pantrixui.android.foundation.token.style.toShape

/**
 * A JSON text set out to be read: one value to a line, each level set in from the one that holds it, each kind of
 * value in a colour of its own, and every object and array folding away behind its first line.
 *
 * What an open document shows is the document: the names and the strings in their quotes, the brackets and the
 * commas, as a pretty-printer writes them. A number is shown as the text wrote it, to its last digit. An object or an
 * array that is folded is one line, its brackets around an ellipsis and, after them, how many things it holds. A thin
 * line runs down from an open one, under its chevron, past everything it holds.
 *
 * This view keeps what is open by itself: everything down to [expandedDepth] at first, and from then on what its
 * reader folds and unfolds, which stays as the reader left it while the text changes under it and while a search
 * comes and goes. A screen that opens the document from a button of its own, or keeps what was open somewhere, holds
 * that state itself, with the overload that takes `expanded`.
 *
 * The document is one stop for Tab, as a tree is: the focus comes to the line it was on last, or to the first line on
 * the screen where that one was scrolled away, and the keys walk from there, over the lines a value starts on: the
 * bracket that closes a value says nothing of its own, and is passed.
 * Down and up go to the line after and the line before, Home and End to the first and the last, however far in the
 * document that is. The right arrow unfolds a folded line and, on an open one, goes in to the first thing it
 * holds; the left arrow folds an open line and, on any other, goes out to the line that opened what holds it. A line
 * that folds is a button: a press, Enter and Space fold and unfold it. A screen reader is offered what a press does,
 * is told whether the line is open, and hears its name, how many things a folded one holds and how deep it is, in
 * the theme's words.
 *
 * Given [onSelect], a line where a value starts can be selected, as a tree's row is chosen: a press on the line
 * selects it, and a press on the chevron before a line that folds, or a little past it, folds and unfolds. Enter
 * selects the line the focus is on and Space folds it; the arrows walk and fold as they do without. The line of
 * [selectedPath] is filled from side to side and written in the one colour that reads on that fill, a screen reader
 * is told it is selected, and Tab comes to it before the focus has been in the document. That is how a view walks
 * with a text beside it: the value the text's caret stands in is the view's selected line, the line the reader
 * selects is where the caret goes, and [state] brings the line of a value into view, `state.scrollToPath(path)`,
 * opening the way to it.
 *
 * The view is a JSON text's. A tree of another format, or of nodes an app builds itself, is a
 * [com.pantrixui.android.components.data.lazytreeview.PantrixLazyTreeView]'s, which takes its nodes from outside.
 *
 * [search] marks what it looks for wherever a name or a value has it, opens the values that hold some of it, and
 * brings the first of it on the screen where the view scrolls. [lineNumbers] counts the lines as the open document
 * has them: a folded value keeps the number it opens with, and the line after it goes on from where the folded lines
 * would have ended.
 *
 * The text can be taken away. A button in the view's corner copies the whole document as an open view writes it,
 * and what is on the screen can be selected and copied a part at a time.
 *
 * The view fills the width it is given, and a line too long for it goes on under itself; with [softWrap] off no line
 * does, and the document scrolls sideways. Given a height, it scrolls inside it, and only the lines on the screen are
 * built: that is how a document of thousands of lines is shown. With no height, in a page that scrolls, it is as tall
 * as the lines it shows where the document, all open, has no more than three hundred; a longer document is no taller
 * there than the window, and scrolls in it. Where it scrolls, a bar at its edge shows how far, and a mouse can drag
 * it.
 *
 * A document is written from left to right in every language, as code is. A text that is not JSON is shown as it is,
 * under a line that says where the reading stopped.
 *
 * ```
 * PantrixJsonView(json = response.body, tagKey = "response")
 * ```
 *
 * @param json the JSON text, as RFC 8259 writes it. It is read again only when it changes: a megabyte takes a
 *   phone some tenths of a second.
 * @param modifier the view's modifier. A height given here is the room the document scrolls in.
 * @param expandedDepth how many levels are open at first: `1` shows the text's own value with everything in it
 *   folded, `2` opens those too, and every level is open by default. Giving another depth starts again from it.
 * @param search what is looked for in the names and the values, in capitals or in small letters. Nothing by
 *   default, which marks nothing. It is looked for as it is given, in the lines as they are written: a name and a
 *   string in their quotes, and no space taken off its ends. The whole document is looked through each time it
 *   changes: for a text of megabytes, give it when the reader stops typing.
 * @param softWrap whether a line too long for the view goes on under itself. False keeps every value on one line
 *   and lets the document scroll sideways.
 * @param lineNumbers whether each line carries its number in the open document, before everything else of it.
 * @param selectable whether what the lines say can be selected, by a pointer drawn over it or a finger held on it,
 *   and copied by the system's own means. What is copied so is what the lines show, a line to a line: without the
 *   room they are set in by, and with a folded value as it is folded. A view that scrolls in its own height has
 *   built the lines on its screen and no others, and "select all" there selects those. The button copies the
 *   document itself.
 * @param copyable whether the view has the button that copies the document.
 * @param onCopy called after that button was pressed, with whether the document got to the clipboard: a screen that
 *   says so in its own way listens here. The button itself shows a tick for a moment and tells a screen reader,
 *   unless the system shows every copy itself (`PantrixClipboard.traits`): there nothing more is needed.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets
 *   change.
 * @param colors this view's own colours, where they are not the theme's: the ones set here, with the theme's for the
 *   rest.
 * @param selectedPath the path of the line that is selected, as [jsonViewPaths] writes one: the empty string for the
 *   text's own value. None by default. A path that leads to nothing, or to a value that is folded away, shows nothing
 *   selected. The line is shown selected whether or not lines can be selected: a view that follows a text's caret
 *   and is not pressed is given this alone.
 * @param onSelect called with the path of the line the reader selected, by a press or by Enter. The view changes
 *   nothing by itself: the line is shown selected once [selectedPath] is its path. Null by default, which selects
 *   nothing: a press on a line that folds folds it, and a line that does not fold is not pressed.
 * @param state where the lines are scrolled to, and the way to bring the line of a value into view.
 * @param tagKey the view's automation key: the view is `JsonView_<tagKey>`, a line in it
 *   `JsonView_<tagKey>.Row_<path>` with the path as it is written (`Row_/user/tags/0`, and `Row_root` for the text's
 *   own value), the line that closes an open one `JsonView_<tagKey>.End_<path>`, the line over a text that is not
 *   JSON `JsonView_<tagKey>.Note_fault`, and the button that copies `JsonView_<tagKey>.Button_copy`. Only two
 *   members of one name share a path, and so a tag. A press is reported as a `JsonView` event: `expand` and
 *   `collapse` with the line's level, `select` with the level of the line selected, and `copy` with whether it got
 *   there. Nothing of the document is reported.
 */
@PantrixComponent(
    name = "JsonView",
    category = "data",
    description = "A JSON text set out to be read: a value to a line, coloured by its kind, with objects and arrays " +
        "that fold, a search, line numbers and a button that copies.",
    keywords = ["json tree", "pretty print", "api response", "object viewer", "inspector", "collapsible json"]
)
@PantrixExample(
    title = "A response, as it came",
    code = """
PantrixJsonView(json = response.body, tagKey = "response")
"""
)
@PantrixExample(
    title = "A long document in a room of its own, searched from a field of the screen's",
    code = """
var query by remember { mutableStateOf("") }
PantrixTextField(value = query, onValueChange = { query = it }, label = stringResource(R.string.search))
PantrixJsonView(
    json = export,
    modifier = Modifier.height(320.dp),
    expandedDepth = 2,
    search = query,
    lineNumbers = true,
    tagKey = "export"
)
"""
)
@PantrixExample(
    title = "Opened and folded from the screen's own buttons",
    code = """
var open by remember(json) { mutableStateOf(jsonViewPaths(json, depth = 1)) }
PantrixButton(text = stringResource(R.string.expand_all), onClick = { open = jsonViewPaths(json) })
PantrixJsonView(json = json, expanded = open, onExpandedChange = { open = it }, tagKey = "settings")
"""
)
@PantrixExample(
    title = "A line selected with the caret of a text beside it, brought into view",
    code = """
var path by remember { mutableStateOf<String?>(null) }
val view = rememberJsonViewState()
LaunchedEffect(path) { path?.let { view.scrollToPath(it) } }
PantrixJsonView(
    json = document,
    modifier = Modifier.height(320.dp),
    selectedPath = path,
    onSelect = { path = it },
    state = view,
    tagKey = "outline"
)
"""
)
@Composable
public fun PantrixJsonView(
    json: String,
    modifier: Modifier = Modifier,
    expandedDepth: Int = Int.MAX_VALUE,
    search: String = "",
    softWrap: Boolean = true,
    lineNumbers: Boolean = false,
    selectable: Boolean = true,
    copyable: Boolean = true,
    onCopy: ((copied: Boolean) -> Unit)? = null,
    style: JsonViewStyle? = null,
    colors: JsonViewColors? = null,
    selectedPath: String? = null,
    onSelect: ((path: String) -> Unit)? = null,
    state: JsonViewState = rememberJsonViewState(),
    tagKey: String? = null
) {
    val document = remember(json) { parseJson(json) }
    val language = PantrixTheme.locale.language
    val holding = remember(document, search, language) { document.root?.pathsHolding(search, language).orEmpty() }
    // What the reader chose, and not what is open: a few paths however large the document is, which hold for the
    // text that comes next as they did for this one. A line the reader never pressed goes by the depth and the search.
    var chosen by rememberSaveable(expandedDepth, stateSaver = ChoicesSaver) {
        mutableStateOf(emptyMap<String, Boolean>())
    }
    val lines = remember(document, json, expandedDepth, chosen, holding) {
        document.lines(json, holding) { path, level -> chosen[path] ?: (level < expandedDepth || path in holding) }
    }
    JsonViewBody(
        document = document,
        json = json,
        lines = lines,
        onToggle = { line -> chosen = chosen + (line.path to (line.kind == JsonLineKind.Folded)) },
        onOpen = { way -> chosen = chosen + way.associateWith { true } },
        options = JsonViewOptions(search, softWrap, lineNumbers, selectable, copyable, onCopy, selectedPath, onSelect),
        state = state,
        modifier = modifier,
        style = style,
        colors = colors,
        tagKey = tagKey
    )
}

/**
 * [PantrixJsonView] with what is open held by the caller, as an accordion's sections are: give [expanded] and act on
 * [onExpandedChange]. That is what lets a screen open everything from a button of its own, unfold the way to a value
 * a search found, or keep what was open across a visit to another screen.
 *
 * What a [search] finds is marked here too, and a folded value that holds some of it is marked whole; opening it is
 * the caller's to do, with the paths [jsonViewSearchPaths] gives. [state]'s `scrollToPath` asks [onExpandedChange]
 * for the way to a value that is folded away, as a press asks.
 *
 * ```
 * var open by remember(json) { mutableStateOf(jsonViewPaths(json, depth = 1)) }
 * PantrixJsonView(json = json, expanded = open, onExpandedChange = { open = it }, tagKey = "settings")
 * ```
 *
 * @param json the JSON text, as RFC 8259 writes it. It is read again only when it changes.
 * @param expanded the paths of the objects and arrays that are open, as [jsonViewPaths] writes them: the empty
 *   string for the text's own value, `/user` for its member `user`, `/user/tags/0` for the first of that one's
 *   `tags`. A path that leads to nothing that folds changes nothing.
 * @param onExpandedChange called with the paths that are to be open after a line was pressed: [expanded] with the
 *   line's path added or taken out. The view changes nothing by itself.
 * @param modifier the view's modifier. A height given here is the room the document scrolls in.
 * @param search what is looked for in the names and the values, in capitals or in small letters.
 * @param softWrap whether a line too long for the view goes on under itself.
 * @param lineNumbers whether each line carries its number in the open document.
 * @param selectable whether what the lines say can be selected and copied by the system's own means.
 * @param copyable whether the view has the button that copies the document.
 * @param onCopy called after that button was pressed, with whether the document got to the clipboard.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets
 *   change.
 * @param colors this view's own colours, where they are not the theme's: the ones set here, with the theme's for the
 *   rest.
 * @param selectedPath the path of the line that is selected, as [jsonViewPaths] writes one, or null for none.
 * @param onSelect called with the path of the line the reader selected, by a press or by Enter; null selects nothing.
 * @param state where the lines are scrolled to, and the way to bring the line of a value into view.
 * @param tagKey the view's automation key, as the other overload has it.
 */
@Composable
public fun PantrixJsonView(
    json: String,
    expanded: Set<String>,
    onExpandedChange: (Set<String>) -> Unit,
    modifier: Modifier = Modifier,
    search: String = "",
    softWrap: Boolean = true,
    lineNumbers: Boolean = false,
    selectable: Boolean = true,
    copyable: Boolean = true,
    onCopy: ((copied: Boolean) -> Unit)? = null,
    style: JsonViewStyle? = null,
    colors: JsonViewColors? = null,
    selectedPath: String? = null,
    onSelect: ((path: String) -> Unit)? = null,
    state: JsonViewState = rememberJsonViewState(),
    tagKey: String? = null
) {
    val document = remember(json) { parseJson(json) }
    val language = PantrixTheme.locale.language
    val holding = remember(document, search, language) { document.root?.pathsHolding(search, language).orEmpty() }
    val lines = remember(document, json, expanded, holding) {
        document.lines(json, holding) { path, _ -> path in expanded }
    }
    JsonViewBody(
        document = document,
        json = json,
        lines = lines,
        onToggle = { line ->
            onExpandedChange(if (line.kind == JsonLineKind.Open) expanded - line.path else expanded + line.path)
        },
        onOpen = { way -> if (!expanded.containsAll(way)) onExpandedChange(expanded + way) },
        options = JsonViewOptions(search, softWrap, lineNumbers, selectable, copyable, onCopy, selectedPath, onSelect),
        state = state,
        modifier = modifier,
        style = style,
        colors = colors,
        tagKey = tagKey
    )
}

/**
 * The paths of the objects and arrays of [json] that a [PantrixJsonView] can fold, down to [depth] levels: what its
 * `expanded` is given to open a document so far.
 *
 * A path is a JSON Pointer (RFC 6901): the names and the places that lead to a value from the text's own, each after
 * a slash. The text's own value is the empty string, its member `user` is `/user`, and the first of that one's `tags`
 * is `/user/tags/0`. A slash in a name is written `~1` and a tilde `~0`. An object or an array that holds nothing has
 * nothing to fold, and its path is not among them.
 *
 * ```
 * var open by remember(json) { mutableStateOf(jsonViewPaths(json, depth = 1)) }
 * PantrixJsonView(json = json, expanded = open, onExpandedChange = { open = it })
 * // Everything open, from a button of the screen's own:
 * open = jsonViewPaths(json)
 * ```
 *
 * The text is read each time this is called: keep what it gives while the text is the same, as the `remember` above
 * does.
 *
 * @param json the text. One that is not JSON has no paths.
 * @param depth how many levels are counted: `1` is the text's own value alone, `2` that one and what it holds, and
 *   every level by default. Zero and less count none.
 * @return the paths, in the order the text writes them.
 */
public fun jsonViewPaths(
    json: String,
    depth: Int = Int.MAX_VALUE
): Set<String> = parseJson(json).root?.foldingPaths(depth).orEmpty()

/**
 * The paths of the objects and arrays of [json] that hold something [search] looks for, in a name or in a value,
 * however deep inside them: what a [PantrixJsonView]'s `expanded` is given, or has added to it, to show everything
 * that was found.
 *
 * ```
 * val found = remember(json, query) { jsonViewSearchPaths(json, query) }
 * PantrixJsonView(
 *     json = json,
 *     expanded = open + found,
 *     onExpandedChange = { open = it },
 *     search = query
 * )
 * ```
 *
 * The text is read each time this is called: keep what it gives while the text and the search are the same.
 *
 * @param json the text. One that is not JSON has no paths.
 * @param search what is looked for, in capitals or in small letters. A search of nothing finds nothing.
 * @param language the language whose small letters the search compares, the theme's `locale.language` as the view
 *   does: in Turkish and Azerbaijani a dotless ı is I's small letter, so "i" finds "İstanbul" and not "Irmak".
 * @return the paths of the values that are to be open, as [jsonViewPaths] writes a path. A value is among them for
 *   what is inside it, not for its own name: the line that carries its name is in what holds it.
 */
public fun jsonViewSearchPaths(
    json: String,
    search: String,
    language: String = ""
): Set<String> = parseJson(json).root?.pathsHolding(search, language).orEmpty()

/**
 * What a view was asked for beside its text and what is open in it.
 *
 * @property onCopy Told whether the document got to the clipboard, after the button that copies was pressed.
 * @property selectedPath The path of the line that is selected, or null.
 * @property onSelect Told the path of the line the reader selected; null where lines are not selected.
 */
@Immutable
internal class JsonViewOptions(
    val search: String,
    val softWrap: Boolean,
    val lineNumbers: Boolean,
    val selectable: Boolean,
    val copyable: Boolean,
    val onCopy: ((Boolean) -> Unit)?,
    val selectedPath: String? = null,
    val onSelect: ((String) -> Unit)? = null
)

/** The lines a view of this document shows: its value's, or the text's own where it could not be read. */
private fun JsonDocument.lines(
    text: String,
    holds: Set<String>,
    isOpen: (path: String, level: Int) -> Boolean
): List<JsonLine> = root?.lines(holds, isOpen) ?: rawLines(text)

/**
 * The view itself: its fill and its edge, its lines, the bars that say how far it is scrolled and the button that
 * copies it.
 *
 * @param onOpen asks for these paths to be open, beside what is open already: the way to a line [state] brings.
 */
@Composable
private fun JsonViewBody(
    document: JsonDocument,
    json: String,
    lines: List<JsonLine>,
    onToggle: (JsonLine) -> Unit,
    onOpen: (Set<String>) -> Unit,
    options: JsonViewOptions,
    state: JsonViewState,
    modifier: Modifier,
    style: JsonViewStyle?,
    colors: JsonViewColors?,
    tagKey: String?
) {
    val resolved = PantrixTheme.style(JsonViewStyle, style)
    val paint = colors.orTheme()
    val tag = rememberPantrixTestTag("JsonView", tagKey = tagKey)
    val look = rememberLook(resolved, paint, tag, tagKey, options, count = document.root?.lineCount ?: lines.size)
    val edge = resolved.shape.toShape()
    val toggle = rememberToggle(onToggle, tag)
    val select = rememberSelect(options.onSelect, tag)
    val list = state.listState
    val sideways = rememberScrollState()
    val bars = rememberScrollBars(list, sideways.takeIf { !options.softWrap })
    val requester = remember { BringIntoViewRequester() }
    val width = remember { mutableIntStateOf(0) }
    val linesStart = resolved.borderWidth + resolved.verticalPadding
    ShownTo(state, document, lines, onOpen, requester, width, linesStart)
    // The direction the app is written in, for the note over a text that is not JSON: the app's own words.
    val around = LocalLayoutDirection.current
    Box(
        modifier = modifier
            .pantrixTestTag(tag)
            .bringIntoViewRequester(requester)
            .onSizeChanged { width.intValue = it.width }
            .checkContrast("JsonView") { paint.contrastPairs() }
            .clip(edge)
            .background(paint.container)
            // A border of no width is drawn a hairline wide.
            .thenIf(resolved.borderWidth > 0.dp) { border(resolved.borderWidth, paint.border, edge) }
            .padding(resolved.borderWidth)
            // The bars stand where the document's own direction has them, and not the app's.
            .scrollBars(
                down = bars.first,
                across = bars.second,
                color = paint.punctuation,
                topRoom = if (options.copyable) COPY_ROOM else 0.dp,
                direction = LayoutDirection.Ltr
            )
    ) {
        // A document is written from left to right in every language, as code is.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            SelectableIf(options.selectable) {
                JsonViewLines(document, lines, toggle, select, options, look, list, sideways, noteDirection = around)
            }
            if (options.copyable) {
                CopyButton(
                    text = { document.root?.asText() ?: json },
                    look = look.copy,
                    onCopy = options.onCopy,
                    modifier = Modifier.align(COPY_CORNER).padding(COPY_INSET)
                )
            }
        }
    }
}

/**
 * Tells [state] how the view was composed, each time it is: its document and its lines, how it opens the way to a
 * line, and how it asks what it stands in to bring a part of its list into view, by [requester] on the view.
 *
 * @param width how wide the view is, in pixels, as it was last measured.
 * @param linesStart where the list's lines start in the view: inside its edge, under the room over the first line.
 */
@Composable
private fun ShownTo(
    state: JsonViewState,
    document: JsonDocument,
    lines: List<JsonLine>,
    onOpen: (Set<String>) -> Unit,
    requester: BringIntoViewRequester,
    width: IntState,
    linesStart: Dp
) {
    val density = LocalDensity.current
    SideEffect {
        state.shows(
            JsonViewShown(
                root = document.root,
                lines = lines,
                before = if (document.fault == null) 0 else 1,
                open = onOpen,
                bring = { top, bottom ->
                    val start = with(density) { linesStart.toPx() }
                    requester.bringIntoView(Rect(0f, start + top, width.intValue.toFloat(), start + bottom))
                }
            )
        )
    }
}

/** What a view's diagnostics hold of its colours: each text on what it stands on. */
private fun JsonViewPaint.contrastPairs(): List<ContrastPair> {
    val inks = listOf(
        "key" to key,
        "string" to string,
        "number" to number,
        "literal" to literal,
        "punctuation" to punctuation,
        "fault" to fault
    )
    return inks.map { (name, ink) -> ContrastPair("$name on container", ink, container, ContrastNeed.Text) } +
        ContrastPair("onMatch on match", onMatch, match, ContrastNeed.Text) +
        ContrastPair("selectedContent on selectedContainer", selectedContent, selectedContainer, ContrastNeed.Text)
}

/** What the lines of a view of [count] lines are drawn with, kept while nothing of it changes. */
@Composable
private fun rememberLook(
    style: JsonViewStyle,
    paint: JsonViewPaint,
    tag: String?,
    tagKey: String?,
    options: JsonViewOptions,
    count: Int
): JsonViewLook {
    val code = PantrixTheme.typography.code
    val type = remember(code) { code.forLines() }
    val digits = digitsWidth(count, type, options.lineNumbers)
    val language = PantrixTheme.locale.language
    val chevron = style.chevronSize.toDp()
    return remember(style, paint, type, tag, tagKey, options.search, options.softWrap, digits, language, chevron) {
        JsonViewLook(style, paint, type, tag, tagKey, options.search, options.softWrap, digits, language, chevron)
    }
}

/**
 * The two bars of a view: the one down its side, which follows the list, and the one along its foot where the
 * document scrolls [sideways].
 */
@Composable
private fun rememberScrollBars(
    state: LazyListState,
    sideways: ScrollState?
): Pair<ScrollBar, ScrollBar?> {
    val down = remember(state) {
        state.scrollBar()
    }
    val across = remember(sideways) {
        sideways?.let { scroller ->
            ScrollBar({ scroller.span() }, { scroller.dispatchRawDelta(it) }, { scroller.isScrollInProgress })
        }
    }
    return down to across
}

/**
 * What a press on a line that folds asks for, after telling the theme's analytics. The report carries the line's
 * level and nothing else of it: a path is made of the document's own words, and no report carries what a user reads.
 */
@Composable
private fun rememberToggle(
    onToggle: (JsonLine) -> Unit,
    tag: String?
): (JsonLine) -> Unit {
    val analytics = PantrixTheme.analytics
    val screen = LocalTestScope.current
    val asked by rememberUpdatedState(onToggle)
    return remember(analytics, screen, tag) {
        { line ->
            val action = if (line.kind == JsonLineKind.Open) "collapse" else "expand"
            analytics.track(PantrixUiEvent("JsonView", action, tag, screen, mapOf("level" to line.level.toString())))
            asked(line)
        }
    }
}

/**
 * What a press or Enter on a line that is selected asks for, after telling the theme's analytics, or null where the
 * lines are not selected. The report carries the line's level, as a fold's does.
 */
@Composable
private fun rememberSelect(
    onSelect: ((String) -> Unit)?,
    tag: String?
): ((JsonLine) -> Unit)? {
    val analytics = PantrixTheme.analytics
    val screen = LocalTestScope.current
    val asked by rememberUpdatedState(onSelect)
    val selects = onSelect != null
    return remember(analytics, screen, tag, selects) {
        if (!selects) {
            null
        } else {
            { line ->
                val level = mapOf("level" to line.level.toString())
                analytics.track(PantrixUiEvent("JsonView", "select", tag, screen, level))
                asked?.invoke(line.path)
            }
        }
    }
}

/**
 * Where the copy button stands: at the right in every language. The view itself is laid out as the app is, and its
 * corner would be at the left where the app is written from the right, over the start of the document's first line.
 */
@Suppress("FixedSideLayout") // A JSON document is laid out from the left in every language, and so is its corner.
private val COPY_CORNER: Alignment = AbsoluteAlignment.TopRight

/**
 * What the reader chose, kept as a list: each path the reader pressed, after a mark that says whether it was left
 * open or folded. They are few.
 */
private val ChoicesSaver = listSaver<Map<String, Boolean>, String>(
    save = { choices -> choices.map { (path, open) -> (if (open) OPEN_MARK else FOLDED_MARK) + path } },
    restore = { saved -> saved.associate { it.drop(1) to it.startsWith(OPEN_MARK) } }
)

private const val OPEN_MARK = "+"
private const val FOLDED_MARK = "-"
