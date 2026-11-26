package com.pantrixui.android.components.data.codeeditor

import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.utf16CodePoint
import androidx.compose.ui.text.TextRange

/**
 * The keys an editor answers itself, before its text field handles any: undo and redo, select all, the start and the
 * end of the text, the arrows at the window's ends, Tab and Shift+Tab, copying, cutting and taking out a selection
 * wider than the window, the keys that work on whole lines, and the find bar's. The field handles every other key as
 * a text field does.
 *
 * Alt+Up and Alt+Down move the selection's lines, and with Shift copy them; Ctrl+Shift+K takes them out, Ctrl+/
 * comments them out or in, and Ctrl+Shift+\ goes to the bracket that pairs with the caret's. Ctrl+/ is the key that
 * types "/" on the keyboard's layout as well as the one that does on a US keyboard: Ctrl+Shift+7 on a Turkish or a
 * German one. Ctrl and Alt together run none of these: a keyboard may type a letter or a sign with them.
 *
 * Escape and then Tab moves the focus on, and Escape and then Shift+Tab back, so that the keyboard can always leave
 * an editor where Tab indents. Ctrl+. takes the focus to the first action of the message shown, where its mark offers
 * actions.
 *
 * @property editable Whether the text can be changed: a read-only editor's Tab moves the focus.
 * @property copy Puts a text on the clipboard.
 */
internal class CodeEditorKeys(
    private val engine: CodeEditorEngine,
    private val focus: FocusManager,
    private val editable: Boolean,
    private val copy: (String) -> Unit
) {
    /** Whether Escape was the last key: a Tab after it moves the focus on instead of indenting. */
    private var escaped = false

    private val state: CodeEditorState get() = engine.state

    /** Runs [event] where it is one of the editor's keys, and returns whether it was. */
    fun key(event: KeyEvent): Boolean {
        if (event.type != KeyEventType.KeyDown || event.key in MODIFIERS) return false
        val command = event.isCommand()
        val leaves = escaped
        escaped = event.key == Key.Escape
        return when {
            event.key == Key.Escape -> state.find.escape()

            event.key == Key.Tab && !command && !event.isAltPressed -> tab(leaves, back = event.isShiftPressed)

            command -> engine.toTheNotesActions(event.key) || history(event) || ends(event) || clipboard(event.key) ||
                lines(event)

            event.isAltPressed -> moves(event)

            else -> plain(event)
        }
    }

    /** The arrows at the window's ends, and taking out a selection wider than the window. */
    private fun plain(event: KeyEvent): Boolean = when (event.key) {
        Key.DirectionUp, Key.DirectionDown -> overTheEdge(event)
        Key.Backspace, Key.Delete -> takeOutWide()
        Key.F3 -> state.findKey(event, editable)
        else -> false
    }

    private fun tab(
        leaves: Boolean,
        back: Boolean
    ): Boolean {
        if (leaves || !editable) {
            focus.moveFocus(if (back) FocusDirection.Previous else FocusDirection.Next)
        } else if (back) {
            state.outdent(engine.aids.indent)
        } else {
            state.indent(engine.aids.indent)
        }
        return true
    }

    /** Undo, and redo: Shift with the undo key, and Ctrl+Y. */
    private fun history(event: KeyEvent): Boolean {
        val redo = (event.key == Key.Z && event.isShiftPressed) || event.key == Key.Y
        val undo = event.key == Key.Z && !event.isShiftPressed
        if (!editable || !(redo || undo)) return false
        if (redo) state.redo() else state.undo()
        return true
    }

    /** Select all, and the text's start and end: Ctrl+Home and Ctrl+End, with Shift to take the selection there. */
    private fun ends(event: KeyEvent): Boolean {
        val selection = state.selection
        val range = when (event.key) {
            Key.A -> TextRange(0, state.length)
            Key.MoveHome -> TextRange(if (event.isShiftPressed) selection.start else 0, 0)
            Key.MoveEnd -> TextRange(if (event.isShiftPressed) selection.start else state.length, state.length)
            else -> null
        }
        range?.let { state.selection = it }
        return range != null
    }

    /** Copying and cutting a selection wider than the window: the field would copy only the part it holds. */
    private fun clipboard(key: Key): Boolean {
        val selection = state.selection
        val wide = !engine.window.covers(selection)
        val runs = wide && (key == Key.C || (key == Key.X && editable))
        if (runs) {
            copy(state.document.substring(selection.min, selection.max))
            if (key == Key.X) state.replace(selection.min, selection.max, "")
        }
        return runs
    }

    /**
     * Alt with Up or Down: the selection's lines moved a line, or copied there with Shift. Alt with any other key, or
     * in a read-only editor, is a plain key.
     */
    private fun moves(event: KeyEvent): Boolean {
        val down = event.key == Key.DirectionDown
        if (!editable || (!down && event.key != Key.DirectionUp)) return plain(event)
        if (event.isShiftPressed) state.duplicateLines(down) else state.moveLines(down)
        return true
    }

    /**
     * The find bar's keys; taking the selection's lines out, commenting them out or in, and going to the bracket the
     * caret's pairs with.
     */
    private fun lines(event: KeyEvent): Boolean {
        if (state.findKey(event, editable)) return true
        val syntax = engine.aids.syntax
        val action: (() -> Unit)? = when {
            event.key == Key.K && event.isShiftPressed && editable -> {
                state::deleteLines
            }

            event.typesSlash() && editable && syntax.comments -> {
                { state.toggleComment(syntax) }
            }

            event.key == Key.Backslash && event.isShiftPressed -> {
                engine::goToBracket
            }

            else -> {
                null
            }
        }
        action?.invoke()
        return action != null
    }

    /**
     * Moves the caret a line up or down where the field cannot: from the first line the window holds to the line
     * before it, and from the last to the line after. The caret keeps its column where the line is long enough.
     */
    private fun overTheEdge(event: KeyEvent): Boolean {
        val window = engine.window
        val selection = state.selection
        val line = state.lineOf(selection.end)
        val up = event.key == Key.DirectionUp
        val past = if (up) line == window.first && line > 0 else line == window.last - 1 && line < state.lineCount - 1
        // Where lines wrap, the field moves the caret between the rows of its line, and the editor past them.
        val wrapped = if (past) engine.wrappedStep(line, up) else WITHIN
        if (wrapped == WITHIN) return false
        val column = selection.end - state.lineStart(line)
        val to = if (up) line - 1 else line + 1
        val caret = wrapped ?: (state.lineStart(to) + column.coerceAtMost(state.line(to).length))
        state.selection = TextRange(if (event.isShiftPressed) selection.start else caret, caret)
        return true
    }

    /** Takes out a selection wider than the window, which the field holds only a part of. */
    private fun takeOutWide(): Boolean {
        val selection = state.selection
        if (!editable || engine.window.covers(selection) || selection.collapsed) return false
        state.replace(selection.min, selection.max, "")
        return true
    }
}

/**
 * Takes the focus to the first action of the note shown where [key] is the period, Ctrl+., and says whether there was
 * one to take it to.
 */
private fun CodeEditorEngine.toTheNotesActions(key: Key): Boolean = key == Key.Period &&
    !shownNote?.mark?.actions.isNullOrEmpty() &&
    runCatching { noteAction.requestFocus() }.isSuccess

/**
 * Whether the command key is held: Ctrl without Alt. Ctrl and Alt together are how a keyboard may type a letter or a
 * sign, "ż" with Z in Polish and "@" with Q in Turkish: such a key is typed, and runs no shortcut.
 */
internal fun KeyEvent.isCommand(): Boolean = isCtrlPressed && !isAltPressed

/**
 * Whether this key types "/" with the command key held: the key that types it on a US keyboard, or any key that types
 * it on the keyboard's own layout, with Shift where the layout needs it, as Shift+7 on a Turkish or a German one.
 */
private fun KeyEvent.typesSlash(): Boolean = (key == Key.Slash && !isShiftPressed) || utf16CodePoint == '/'.code

/** The keys that are held with others and do nothing by themselves. */
private val MODIFIERS = setOf(
    Key.ShiftLeft,
    Key.ShiftRight,
    Key.CtrlLeft,
    Key.CtrlRight,
    Key.MetaLeft,
    Key.MetaRight,
    Key.AltLeft,
    Key.AltRight
)
