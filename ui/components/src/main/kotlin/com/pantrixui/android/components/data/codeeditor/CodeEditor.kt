package com.pantrixui.android.components.data.codeeditor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.common.keysLead
import com.pantrixui.android.components.data.codeblock.CodeMark
import com.pantrixui.android.components.data.common.AsTallAsItsLines
import com.pantrixui.android.components.data.common.digitsWidth
import com.pantrixui.android.components.data.common.forLines
import com.pantrixui.android.components.data.common.rememberTabRoom
import com.pantrixui.android.components.data.common.signsWidth
import com.pantrixui.android.components.data.common.windowRoom
import com.pantrixui.android.foundation.a11y.scrollPadding
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.style.toShape
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlin.math.roundToInt

/**
 * Code to be written and changed: a text of any length, a line to a line, each run of it in the colour of what it is,
 * its lines numbered, and the line the caret is on marked where it has no mark of the app's.
 *
 * The editor does not know the language it shows. What colours the code is the [highlighter] its caller gives,
 * which reads a line at a time from the state the line before ended in; the editor reads the lines away from the
 * main thread, and after an edit only as far as the edit changed what the next line is read from.
 *
 * The text is the [state]'s, kept a line at a time: a text of many megabytes opens at once and is typed in as a short
 * one is. Only the lines on the screen are built, and the text field that takes the keyboard holds a window of lines
 * round the caret, which moves with it; the lines outside it are drawn by the editor. A press on one of them puts the
 * caret there, a press with Shift held selects as far as there, and a drag selects as far as the pointer goes.
 *
 * The keys are an editor's: Tab indents by one step of [indent] and Shift+Tab takes it out, the lines of a selection
 * all at once; a line feed carries the line's indent on; undo and redo take a word of typing at a time; Ctrl+Home and
 * Ctrl+End go to the text's two ends. Alt+Up and Alt+Down move the selection's lines, and with Shift copy them;
 * Ctrl+Shift+K takes them out. After Escape, Tab moves the focus on and Shift+Tab back, so that the keyboard can
 * always leave.
 *
 * What the editor knows of the language is its [syntax]: the brackets and quotes it closes as they are typed and
 * pairs, and the comments Ctrl+/ puts in and takes out.
 *
 * Ctrl+F opens the find bar over the lines, with what is selected as its search, and Ctrl+H with its replace row; the
 * state's [CodeEditorState.find] opens it from an app's own button. While it is open, every match is marked in the
 * text and on the scroll bar; F3 and Ctrl+G go to the next match and with Shift to the one before, from the bar or
 * from the code. The state finds and replaces the same way without the bar: [findNext], [replaceNext], [replaceAll]
 * and [findAll].
 *
 * A row of keys stands at the editor's foot while it has the focus, or on the keyboard's top edge where the keyboard
 * covers the foot: the [keyRow], what code is written with and a phone's keyboard keeps a page or two away. Its keys
 * type as the keyboard does, with the editor's help, and never take the focus from the code. In a page that scrolls,
 * the caret is shown with the row's room under it.
 *
 * A screen reader reads the lines round the caret as the text field's, and a line outside them, on the screen after a
 * scroll, as one it can press, which puts the caret at its start. It says the message of a mark as the caret comes into
 * the mark, and which match of how many the find bar has selected as it steps; the line numbers it does not read.
 *
 * A line too long for the editor is not broken: the code scrolls sideways, under line numbers that stay where they
 * are. With [softWrap] it goes on under itself instead, a row at a time from where the code starts, with its number
 * by its first row: Up and Down then move the caret a row at a time, and Home and End to the ends of its row. A line
 * of more than ten thousand characters is shown that far, and kept whole.
 *
 * The editor fills the width it is given, and scrolls inside the height it is given. With no height, in a page that
 * scrolls, it is no taller than the window.
 *
 * Code is written from left to right in every language, and so are its lines here.
 *
 * An app brings lines onto the screen without moving the caret with [CodeEditorState.revealLines]: a comparison that
 * goes from one difference to the next, marked on its lines, shows it there and leaves the selection as it was.
 *
 * ```
 * val state = rememberCodeEditorState(initialText = settings)
 * PantrixCodeEditor(state = state, modifier = Modifier.height(320.dp), tagKey = "settings")
 * ```
 *
 * @param state the text, the selection and the history. Create it with [rememberCodeEditorState].
 * @param modifier the editor's modifier. A height given here is the room the code scrolls in.
 * @param highlighter what colours the code: the runs of each line and what each is. None by default, and the code is
 *   written in one colour.
 * @param syntax the language's brackets, quotes and comments: round, square and curly brackets and the two quotes by
 *   default, and no comments.
 * @param lineMarks what is said about whole lines, by the line's place counted from nought: a band behind the line in
 *   the soft fill of the mark's tone, a bar down its left edge, the mark's sign before the line's number, and the line
 *   written in the one colour the theme pairs with that fill. The mark's message shows while the caret is on the line.
 *   A marked line stays on its band with the caret on it: the band of the caret's line is drawn on a line without a
 *   mark of its own, and only while the editor has the focus, when the caret is drawn.
 * @param rangeMarks what is said about stretches of the text: a wavy line under each in the colour of its tone and a
 *   dot before its line, or a fill behind it, as its [CodeRangeMark.style] says, over the band of the caret's line, and
 *   its message while the caret is in it or a mouse is over it. The marks are drawn where they are told: an app that
 *   checks the text after each change gives the marks of the new text.
 * @param indent one step of indent: two spaces by default, or as many as the code is indented by, or a tab. A tab is
 *   drawn as wide as the type draws one.
 * @param closesPairs whether a bracket or a quote that is typed is closed at once, and a closing one the editor put
 *   in typed over.
 * @param keyRow the keys of the row at the editor's foot while it has the focus: Tab, the brackets and signs code is
 *   written with, undo and redo, and the arrows, by default. An empty list shows no row, and neither does an editor
 *   whose text cannot be changed.
 * @param lineNumbers whether each line carries its number before the code.
 * @param readOnly whether the text can be selected and copied but not changed.
 * @param enabled whether the editor takes the focus at all. A disabled editor is written in the theme's colour for
 *   what cannot be used.
 * @param textStyle what the code is set in: the theme's `code` where it is not given.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets
 *   change.
 * @param colors this editor's own colours, where they are not the theme's: the ones set here, with the theme's for the
 *   rest.
 * @param contentDescription what a screen reader calls the editor: "Code editor" in the theme's language where it is
 *   not given.
 * @param softWrap whether a line too long for the editor goes on under itself, a row at a time, rather than the code
 *   scrolling sideways: for a narrow screen, or a text of long lines that is read more than its columns are. A line
 *   broken where the room ends loses what its indent says, and its rows start where the code does. Off by default.
 * @param tagKey the editor's automation key: its text field, which takes the keyboard, is `CodeEditor_<tagKey>`, and a
 *   line outside the window `CodeEditor_<tagKey>.Line_<number>`. The row's own keys are
 *   `CodeEditor_<tagKey>.IconButton_<name>`: `tab`, `undo`, `redo`, `left`, `up`, `down` and `right`; a key of text is
 *   `CodeEditor_<tagKey>.Button_text<place>`, by its place in the row counted from nought.
 */
@PantrixComponent(
    name = "CodeEditor",
    category = "data",
    description = "Code to be written and changed: a text of any length kept a line at a time, coloured by the app's " +
        "own highlighter, its lines numbered, with an editor's keys and an undo a word at a time.",
    keywords = ["code editor", "source code", "syntax highlighting", "text editor", "json editor", "monospace"]
)
@PantrixExample(
    title = "A file of settings, coloured by the app's own highlighter",
    code = """
val state = rememberCodeEditorState(initialText = settings)
PantrixCodeEditor(
    state = state,
    modifier = Modifier.height(320.dp),
    highlighter = IniHighlighter,
    tagKey = "settings"
)
"""
)
@PantrixExample(
    title = "A query, run once the typing has paused",
    code = """
val query = rememberCodeEditorState("$.store.book[*].author")
LaunchedEffect(query) {
    snapshotFlow { query.revision }.collectLatest {
        delay(300)
        onQuery(query.text)
    }
}
PantrixCodeEditor(state = query, modifier = Modifier.height(96.dp), lineNumbers = false, tagKey = "query")
"""
)
@PantrixExample(
    title = "A file to be read and copied, not changed",
    code = """
PantrixCodeEditor(
    state = rememberCodeEditorState(initialText = file.text),
    modifier = Modifier.height(480.dp),
    readOnly = true,
    tagKey = "file"
)
"""
)
@Composable
public fun PantrixCodeEditor(
    state: CodeEditorState,
    modifier: Modifier = Modifier,
    highlighter: CodeHighlighter<*>? = null,
    syntax: CodeSyntax = CodeSyntax(),
    lineMarks: Map<Int, CodeMark> = emptyMap(),
    rangeMarks: List<CodeRangeMark> = emptyList(),
    indent: String = "  ",
    closesPairs: Boolean = true,
    keyRow: List<CodeKey> = CodeKey.DefaultRow,
    lineNumbers: Boolean = true,
    readOnly: Boolean = false,
    enabled: Boolean = true,
    textStyle: TextStyle? = null,
    style: CodeEditorStyle? = null,
    colors: CodeEditorColors? = null,
    contentDescription: String? = null,
    softWrap: Boolean = false,
    tagKey: String? = null
) {
    require(indent == TAB || (indent.isNotEmpty() && indent.all { it == ' ' })) {
        "A step of indent is spaces or a tab, not \"$indent\"."
    }
    val resolved = PantrixTheme.style(CodeEditorStyle, style)
    val paint = colors.orTheme(enabled)
    val engine = remember(state) { CodeEditorEngine(state) }

    @Suppress("UNCHECKED_CAST") // A highlighter reads and hands on only the states it made itself.
    val highlights = rememberHighlights(state, highlighter as CodeHighlighter<Any>?)
    val tag = rememberPantrixTestTag(COMPONENT, tagKey = tagKey)
    val document = state.document
    val marks = remember(lineMarks, rangeMarks, document) { EditorMarks.of(lineMarks, rangeMarks, document) }
    val signs = remember(marks) { marks.lines.values.mapNotNullTo(mutableSetOf()) { it.gutter } }
    val look = rememberLook(resolved, paint, textStyle, lineNumbers, state.lineCount, tag, tagKey, signs, softWrap)
    engine.rowPx = look.rowPx
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val aids = remember(syntax, indent, closesPairs, highlights) { CodeAids(syntax, indent, closesPairs, highlights) }
    SideEffect {
        engine.aids = aids
        engine.focused = focused
    }
    val focusRequester = remember { FocusRequester() }
    val editable = enabled && !readOnly
    val spoken = spokenName(contentDescription, editable = enabled && !readOnly)
    val field = remember(enabled, readOnly, focusRequester, source, spoken) {
        FieldSettings(enabled, readOnly, focusRequester, source, spoken)
    }
    FollowsTheState(engine)
    FollowsTheReveals(engine)
    val rowWanted = keyRow.isNotEmpty()
    val edge = resolved.shape.toShape()
    val edgeWidth = if (focused) resolved.focusedBorderWidth else resolved.borderWidth
    val edgeColor = if (focused) paint.focusedBorder else paint.border
    // The editor is no taller than the window where it is told no height, and scrolls in it.
    val room = windowRoom(resolved.borderWidth)
    Box(
        modifier = modifier
            .then(AsTallAsItsLines(room))
            .clip(edge)
            .background(paint.code.container)
            // A border of no width is drawn a hairline wide.
            .thenIf(edgeWidth > 0.dp) { border(edgeWidth, edgeColor, edge) }
            .padding(resolved.borderWidth)
            .scrollPadding(rowRoom(engine, LocalDensity.current))
    ) {
        Column {
            if (state.find.isOpen) {
                FindBar(engine, look, editable)
                Box(Modifier.fillMaxWidth().height(resolved.borderWidth).background(paint.border))
            }
            // Code is written from left to right in every language, and so is the row of keys for it; the find bar in
            // the reader's direction.
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                CodeEditorLines(engine, highlights, marks, look, field, focused, Modifier.weight(1f, fill = false))
                if (focused && editable && rowWanted) KeyRow(engine, keyRow, look)
            }
        }
    }
    FollowsTheSearch(engine)
}

/** Has the field and the window follow the state's text and selection, whoever changes them. */
@Composable
private fun FollowsTheState(engine: CodeEditorEngine) {
    LaunchedEffect(engine) {
        snapshotFlow { engine.state.document to engine.state.selection }.collect { engine.follow() }
    }
}

/**
 * What the editor is called: [contentDescription], or by default a code editor. While a keyboard leads, a screen
 * reader is told its keys after the name where it is [editable]: Tab indents, and does not leave.
 */
@Composable
private fun spokenName(
    contentDescription: String?,
    editable: Boolean
): String {
    val strings = PantrixTheme.strings
    val name = contentDescription ?: strings.codeEditor
    return if (editable && keysLead()) strings.codeEditorKeys(name) else name
}

/**
 * Brings the lines the state is asked to reveal onto the screen, once the lines have been measured: an ask made
 * before the editor was laid out is answered after.
 */
@Composable
private fun FollowsTheReveals(engine: CodeEditorEngine) {
    LaunchedEffect(engine) {
        snapshotFlow { engine.state.revealAsked }.filterNotNull().collectLatest { asked ->
            snapshotFlow { engine.list.layoutInfo.viewportSize.height }.first { it > 0 }
            engine.reveal(asked.lines)
            if (engine.state.revealAsked === asked) engine.state.revealAsked = null
        }
    }
}

/**
 * What the lines of an editor whose last line is numbered [last] are drawn with, kept while nothing of it changes.
 *
 * @param signs the signs the marks of the lines put before their numbers.
 * @param softWrap whether a line too long for the editor goes on under itself.
 */
@Composable
private fun rememberLook(
    style: CodeEditorStyle,
    paint: CodeEditorPaint,
    textStyle: TextStyle?,
    lineNumbers: Boolean,
    last: Int,
    tag: String?,
    tagKey: String?,
    signs: Set<String>,
    softWrap: Boolean
): EditorLook {
    val code = textStyle ?: PantrixTheme.typography.code
    val density = LocalDensity.current
    // Every line is a whole number of pixels tall, so that a window of hundreds of them is as tall as the drawn
    // lines it stands among.
    val rowPx = with(density) {
        val words = if (code.lineHeight.isSp) code.lineHeight.toPx() else code.fontSize.toPx() * LINE_SHARE
        (words + style.linePadding.toPx() * 2).roundToInt().coerceAtLeast(1)
    }
    val type = remember(code, rowPx, density) { code.forLines().copy(lineHeight = with(density) { rowPx.toSp() }) }
    val digits = digitsWidth(last, type, lineNumbers)
    val signed = signsWidth(signs, type)
    val tabs = rememberTabRoom(type)
    return remember(style, paint, type, rowPx, digits, tag, tagKey, tabs, signed, softWrap) {
        EditorLook(style, paint, type, rowPx, digits, tag, tagKey, tabs, signed, softWrap)
    }
}

private const val COMPONENT = "CodeEditor"

/** How tall a line of a type that gives no line height is, for its size. */
private const val LINE_SHARE = 1.4f
