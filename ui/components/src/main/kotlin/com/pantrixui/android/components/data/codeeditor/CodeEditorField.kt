@file:Suppress("NoFoundationPrimitive") // The window is Foundation's field itself: Pantrix's fields frame theirs.

package com.pantrixui.android.components.data.codeeditor

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import com.pantrixui.android.components.data.codeblock.CodeTokenKind
import com.pantrixui.android.components.data.codeblock.of
import com.pantrixui.android.components.data.common.CodeWidth
import com.pantrixui.android.components.data.common.CopiesTabs
import com.pantrixui.android.components.data.common.TabRoom
import com.pantrixui.android.components.data.common.layTabsOut
import com.pantrixui.android.foundation.platform.rememberPantrixClipboard
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColors
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Foundation's text field over the window's lines, as tall as they are and as wide as the widest, placed as far
 * back as the code is scrolled; it answers the keys the editor runs itself before it handles any.
 */
@Composable
internal fun WindowField(
    engine: CodeEditorEngine,
    highlights: CodeHighlights<Any>?,
    marks: EditorMarks,
    look: EditorLook,
    width: CodeWidth,
    field: FieldSettings,
    laid: LaidOut,
    modifier: Modifier
) {
    val keys = rememberKeys(engine, editable = field.enabled && !field.readOnly)
    val paint = look.paint
    val output = rememberWindowColouring(engine, highlights, marks, look)
    // What the marks say of the caret's place, to a screen reader, with the field: it changes as the caret comes to a
    // mark, and the field's state is said again.
    val described by remember(engine, marks) {
        derivedStateOf { marks.describedAt(engine.state.document, engine.state.selection.end) }
    }
    val selection = remember(paint) {
        TextSelectionColors(handleColor = paint.cursor, backgroundColor = paint.selection)
    }
    LaunchedEffect(engine.focusWanted) {
        if (engine.focusWanted) {
            field.focusRequester.requestFocus()
            engine.focusWanted = false
        }
    }
    LaunchedEffect(engine) {
        snapshotFlow { engine.field.selection }.collect { moved ->
            // Foundation collapses the selection of a field that loses the focus (TextFieldDecoratorModifier).
            if (engine.fieldFocused) engine.fieldMoved(moved) else engine.follow()
            laid.layout?.let { layout -> engine.keepCaretInView(layout, moved.end) }
        }
    }
    CompositionLocalProvider(LocalTextSelectionColors provides selection) {
        // The editor's window is Foundation's field itself: Pantrix's fields draw a box, a label and a supporting
        // text around theirs, and an editor's lines have none of them.
        WithoutSuggestions {
            CopiesTabs {
                BasicTextField(
                    state = engine.field,
                    modifier = modifier
                        .clipToBounds()
                        // Where long lines wrap, the field is as wide as the room the editor gives it: nothing slides.
                        .thenIf(!look.softWrap) {
                            sliding(engine.sideways, width, fieldWidth = { laid.layout?.widestLine() ?: 0 })
                        }
                        .pantrixTestTag(look.tag)
                        .bringIntoViewRequester(engine.caretRequester)
                        .focusRequester(field.focusRequester)
                        .onFocusChanged { engine.fieldFocused = it.isFocused }
                        .onPreviewKeyEvent(keys::key),
                    enabled = field.enabled,
                    readOnly = field.readOnly,
                    inputTransformation = engine.input,
                    textStyle = look.type.copy(color = paint.code.text),
                    keyboardOptions = CODE_KEYBOARD,
                    lineLimits = TextFieldLineLimits.MultiLine(),
                    onTextLayout = { result -> laid.layout = result() },
                    interactionSource = field.interactionSource,
                    cursorBrush = SolidColor(paint.cursor),
                    outputTransformation = output,
                    decorator = { text ->
                        Box {
                            text()
                            FieldName(field.spoken, described)
                        }
                    }
                )
            }
        }
    }
}

/**
 * The editor's name, inside the field as the label of Pantrix's text fields is, and merged into it, with what the
 * marks say of the caret's place, [described]. On the field itself it would cost a screen reader its steps by the line
 * and by the page (AndroidComposeViewAccessibilityDelegateCompat, "We only traverse the text when contentDescription
 * is not set").
 */
@Composable
private fun BoxScope.FieldName(
    spoken: String,
    described: String?
) {
    Box(
        Modifier.matchParentSize().semantics {
            contentDescription = spoken
            described?.let { stateDescription = it }
        }
    )
}

/**
 * What colours the field's window, while there is anything to colour: one transformation, which reads the
 * [highlights], the [marks], the [look] and the theme as they are when it runs, and nothing where there is nothing.
 *
 * A transformation made anew at a key would be a new field to Foundation, which starts the keyboard's session again
 * (`BasicTextField` remembers the field's state by its transformation, and `TextFieldDecoratorModifierNode` starts a
 * new session for a new state): a key that comes while it does is lost.
 */
@Composable
private fun rememberWindowColouring(
    engine: CodeEditorEngine,
    highlights: CodeHighlights<Any>?,
    marks: EditorMarks,
    look: EditorLook
): OutputTransformation? {
    val highlighted by rememberUpdatedState(highlights)
    val marked by rememberUpdatedState(marks)
    val looked by rememberUpdatedState(look)
    val theme by rememberUpdatedState(PantrixTheme.colors)
    val colours = highlights != null || marks.lines.isNotEmpty() || look.tabs != TabRoom.Own
    return remember(engine, colours) {
        if (colours) OutputTransformation { colourWindow(engine.window, highlighted, marked, looked, theme) } else null
    }
}

/** The keys the editor answers itself, for an editor whose text can be changed where it is [editable]. */
@Composable
private fun rememberKeys(
    engine: CodeEditorEngine,
    editable: Boolean
): CodeEditorKeys {
    val focus = LocalFocusManager.current
    val clipboard = rememberPantrixClipboard()
    val scope = rememberCoroutineScope()
    return remember(engine, focus, editable, clipboard) {
        CodeEditorKeys(engine, focus, editable) { text ->
            scope.launch { clipboard.copyText(text, label = CLIP_LABEL) }
        }
    }
}

/**
 * Colours the window's text by what [highlights] found in each of its lines: each line read whole, from the state
 * before it, and its runs cut where the window stops showing it.
 */
private fun TextFieldBuffer.colourWindow(
    window: CodeWindow,
    highlights: CodeHighlights<Any>?,
    marks: EditorMarks,
    look: EditorLook,
    theme: PantrixColors
) {
    val paint = look.paint
    // The field shows the window's text, and nothing else is coloured: for a moment after a change it can hold
    // another.
    if (length != window.text.length) return
    // Foundation keeps each style as a change of the text, and walks the changes it has for each one it is given,
    // joining those that touch. The window's own colour, over all of it first, is one change every run joins: the
    // thousands of runs of a window cost one walk each, and not one over all the runs before them
    // (ChangeTracker.trackChange).
    addStyle(SpanStyle(color = paint.code.text), 0, length)
    val comments = ArrayList<IntRange>()
    for (line in window.first until window.last) {
        val start = window.fieldStartOf(line)
        val shown = window.shownOf(line)
        val text = window.document.line(line).take(LONG_LINE)
        layTabsOut(look.tabs, start, text, shown)
        comments.clear()
        for (token in highlights?.tokensOf(line, text).orEmpty()) {
            val from = token.start.coerceIn(0, shown)
            val to = token.end.coerceIn(from, shown)
            if (from == to) continue
            val comment = token.kind == CodeTokenKind.Comment
            val style = SpanStyle(color = paint.code.of(token.kind), fontStyle = slantOf(comment, from, to, comments))
            addStyle(style, start + from, start + to)
            if (comment) comments += from until to
        }
        // A line with a mark of its own is written in the one colour the theme pairs with the band behind it; a
        // comment on it stays slanted.
        val band = marks.lines[line]?.tone?.of(theme)
        if (band != null && shown > 0) addStyle(SpanStyle(color = band.onContainer), start, start + shown)
    }
}

/**
 * The style of the type a run of the window asks for: slanted for a comment, upright for a run over a part of a
 * comment before it on its line, and none for the rest, which leave the type as it is. A run that asks for a style,
 * even the plain one, has its font found again where it is laid out, and a window holds thousands of runs.
 */
private fun slantOf(
    comment: Boolean,
    from: Int,
    to: Int,
    comments: List<IntRange>
): FontStyle? = when {
    comment -> FontStyle.Italic
    comments.any { from <= it.last && to > it.first } -> FontStyle.Normal
    else -> null
}

/** How wide the widest line of this layout is, in pixels. */
private fun TextLayoutResult.widestLine(): Int =
    (0 until lineCount).maxOfOrNull { getLineRight(it) }?.roundToInt() ?: 0

/** What copied code is called on a clipboard that names what it holds. */
private const val CLIP_LABEL = "Code"

/** What the keyboard is asked for: code is typed as it is, in the letters of a US keyboard, with nothing corrected. */
private val CODE_KEYBOARD = KeyboardOptions(
    capitalization = KeyboardCapitalization.None,
    autoCorrectEnabled = false,
    keyboardType = KeyboardType.Ascii
)
