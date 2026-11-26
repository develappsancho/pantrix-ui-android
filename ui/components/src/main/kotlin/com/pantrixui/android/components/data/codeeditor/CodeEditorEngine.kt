package com.pantrixui.android.components.data.codeeditor

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.referentialEqualityPolicy
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.key.key
import androidx.compose.ui.text.TextRange
import com.pantrixui.android.components.data.common.SidewaysScroll

/**
 * What runs an editor: the text field over the window of lines round the caret, and what keeps the field and the
 * editor's state one.
 *
 * The state is the truth. What is typed in the field becomes a change of the state's text, made in the input
 * transformation before the field takes it, so the two never part; a change of the state made anywhere else, by an
 * undo, by the app, by a key the editor runs itself, is written into the field after it. The field's selection is
 * the state's, where the window holds it, and the part of it the window holds where it does not.
 *
 * The window moves when the caret comes near one of its ends, and the list is scrolled so that what was on the
 * screen stays where it was. It does not move while a pointer is down, which would move the text under it.
 *
 * @property state The editor's state.
 */
@Stable
@Suppress("TooManyFunctions") // Each is one of the ways the field, the window and the list are kept one.
internal class CodeEditorEngine(val state: CodeEditorState) {
    /** The window of lines the field holds: a state, for the list whose items it decides. */
    var window: CodeWindow by mutableStateOf(
        CodeWindow.around(state.document, state.lineOf(state.selection.end)),
        referentialEqualityPolicy()
    )
        private set

    /** The text field over the window. */
    val field: TextFieldState = TextFieldState(window.text, window.toField(state.selection))

    /** The list of the lines. */
    val list: LazyListState = LazyListState()

    /** How far the lines are scrolled sideways. */
    val sideways: SidewaysScroll = SidewaysScroll()

    /** How tall a line is, in pixels, once the editor has been measured: a row of it, where long lines wrap. */
    var rowPx: Int = 0

    /** How wide the room the lines' words wrap in is, in pixels, once the lines have been measured: a state. */
    var wrapRoom: Int by mutableIntStateOf(0)

    /** How many rows the lines are laid out in, where long lines wrap; nothing where they do not. */
    var lineRows: LineRows? = null

    /** How tall the row of keys at the editor's foot is, in pixels, while it stands there, and nothing while not. */
    var rowHeight: Int by mutableIntStateOf(0)

    /** Whether a pointer is down on the editor: the window does not move under it. */
    var pointerDown: Boolean = false

    /**
     * Whether the field is to take the focus once it is on the screen: a press on a drawn line asks for it before the
     * window has come round the caret, while the field is not built.
     */
    var focusWanted: Boolean by mutableStateOf(false)

    /** The place in the text a mouse is over, or nothing: a stretch with a mark shows its message there. */
    var hover: Int? by mutableStateOf(null)

    /**
     * The note a mouse over it or the focus in it keeps on the screen, whatever the caret and the mouse say of the
     * text: its actions are pressed there.
     */
    var heldNote: ShownNote? by mutableStateOf(null)

    /** The note the lines last showed: Ctrl+. takes the focus to its first action. */
    var shownNote: ShownNote? = null

    /** The first action of the note shown, which Ctrl+. takes the focus to. */
    val noteAction: FocusRequester = FocusRequester()

    /** The text layouts of the drawn lines on the screen, by line: what a pointer over them is placed by. */
    val rows: MutableMap<Int, LaidOut> = mutableMapOf()

    /** The text layout of the field, once it is laid out. */
    var windowLaid: LaidOut? = null

    /** Asks the lines, and a page around the editor, to show a place of the field: the caret's, [showCaret]. */
    val caretRequester: BringIntoViewRequester = BringIntoViewRequester()

    /**
     * Whether the field has the focus. A field that loses it collapses its selection to its end, which is no move of
     * the user's: the state's selection is written back into it, and drawn there, as a match the find bar selects is.
     */
    var fieldFocused: Boolean = false

    /** The help the editor gives with what is typed, as its call asks for it: a state, which [match] is read from. */
    var aids: CodeAids by mutableStateOf(CodeAids(CodeSyntax(), indent = "  ", closesPairs = true, highlights = null))

    /** Whether the editor has the focus: the bracket by the caret is marked only then. */
    var focused: Boolean by mutableStateOf(false)

    /** The bracket by the caret and the one it pairs with, while the editor has the focus. */
    val match: BracketMatch? by derivedStateOf {
        if (focused) aids.matchAt(state.document, state.selection.end) else null
    }

    /** The find bar's matches found away from the main thread, in a long text. */
    var matchesFound: CodeMatches? by mutableStateOf(null, referentialEqualityPolicy())

    /** The find bar's matches as the editor marks them, while the bar is open. */
    val matches: CodeMatches? by derivedStateOf { matchesNow() }

    /** The closing brackets and quotes the editor put in, which a closing one typed there types over. */
    val closers: Closers = Closers()

    /**
     * The selection the engine last gave the field itself: the field tells of it as of any other, and it is no move
     * of the user's. Where the state's selection is outside the window, it is the window's nearest end.
     */
    private var written: TextRange? = null

    /** Every edit typed in the field, which the engine makes a change of the state before the field takes it. */
    val input: InputTransformation = InputTransformation { typed(this) }

    /**
     * Makes what was typed in the field a change of the state's text, before the field takes it.
     *
     * A field that is behind the state, as it is for the moment between a change of the state and the next time the
     * engine follows it, takes nothing: the change is turned down and the field is written anew. What is typed over
     * a selection wider than the window replaces all of it, and the field is written anew after.
     */
    fun typed(buffer: TextFieldBuffer) {
        val window = window
        val span = buffer.changedSpan() ?: return
        val edit = span.trimmed()?.atTheCaret(buffer.originalSelection)
        when {
            edit == null -> {
                return
            }

            window.document !== state.document -> {
                buffer.revertAllChanges()
            }

            !window.covers(state.selection) && span.replaces(buffer.originalSelection) -> {
                buffer.revertAllChanges()
                val wide = state.selection
                state.edit { replace(wide.min, wide.max, span.inserted) }
            }

            else -> {
                takeEdit(buffer, window, edit)
            }
        }
    }

    private fun takeEdit(
        buffer: TextFieldBuffer,
        window: CodeWindow,
        edit: FieldEdit
    ) {
        val document = window.document
        val start = window.toDocument(edit.start, pastTheHiddenPart = edit.removedLength > 0)
        val end = window.toDocument(edit.start + edit.removedLength)
        val revision = state.revision
        val typing = Typing(start, end, edit.inserted, state.selection)
        val aid = aids.aid(document, typing) { place -> closers.has(place, revision) }
        val change = CodeEditorBuffer(document, state.selection)
        if (aid == null) change.replace(start, end, edit.inserted) else change.replace(aid.start, aid.end, aid.text)
        val grown = change.changes.sumOf { step ->
            step.inserted.count { it == '\n' } - step.removed.count { it == '\n' }
        }
        val next = window.over(change.document, grown)
        if (aid != null) {
            // What the editor put in is not what the field took: the field takes it in place of its own.
            buffer.revertAllChanges()
            if (window.covers(TextRange(aid.start, aid.end))) {
                buffer.replace(window.toField(aid.start), window.toField(aid.end), aid.text)
            }
        }
        // The field writes a long line as the window shows it: where the edit made one longer than that, the field
        // takes the window's text in place of its own.
        if (!next.text.contentEquals(buffer.asCharSequence())) {
            val caret = next.toField(next.toDocument(buffer.selection.end))
            buffer.replace(0, buffer.length, next.text)
            buffer.selection = TextRange(caret)
        }
        change.selection = if (aid != null) {
            buffer.selection = next.toField(aid.selection)
            aid.selection
        } else {
            TextRange(next.toDocument(buffer.selection.start), next.toDocument(buffer.selection.end))
        }
        this.window = next
        val kind = if (aid == null) edit.kind() else FieldEdit(aid.start, aid.end - aid.start, aid.text).kind()
        commit(change, kind, revision, aid?.closed)
    }

    /**
     * Makes [change], a [kind] of step, a change of the state's text, and moves the closing brackets and quotes the
     * editor put in, in the text of [revision], along with it: [closed] is the place of the one it put in now.
     */
    fun commit(
        change: CodeEditorBuffer,
        kind: StepKind,
        revision: Int,
        closed: Int?
    ) {
        state.commit(change, kind)
        val caretLine = change.document.lineOf(change.selection.end)
        closers.follow(change.changes, revision, state.revision, closed, change.document::lineOf, caretLine)
    }

    /**
     * Takes the field's selection, which the user moved, as the state's. The end of a selection wider than the window
     * that the field holds at the window's edge stays where it is in the text.
     */
    fun fieldMoved(selection: TextRange) {
        val window = window
        if (selection == written || window.document !== state.document) return
        written = null
        val held = state.selection
        val anchor = if (!window.covers(held) && selection.start == window.toField(held.start)) {
            held.start
        } else {
            window.toDocument(selection.start)
        }
        val moved = TextRange(anchor, window.toDocument(selection.end))
        if (moved != held) state.selection = moved
    }

    /**
     * Brings the field to the state: writes a change of the text that the field did not make into it, moves the
     * window when the caret has come near one of its ends, and gives the field the state's selection.
     *
     * What is on the screen stays where it was when the window moves, unless the caret has gone off the screen: an
     * undo, a key that goes to the text's end, the app's own selection. The list then scrolls as little as brings the
     * caret's line on, so that the field, which the keyboard types into, is on the screen with it.
     */
    fun follow() {
        val document = state.document
        val selection = state.selection
        val caretLine = document.lineOf(selection.end)
        val current = window
        // Where the list is, read before the window changes the items it counts.
        val top = visibleTop()
        val next = when {
            current.document !== document -> current.after(document).takeIf { it.holds(caretLine) }
                ?: CodeWindow.around(document, caretLine)

            !pointerDown && current.wantsToMoveFor(caretLine) -> CodeWindow.around(document, caretLine)

            else -> current
        }
        val wanted = next.toField(selection)
        if (next !== current || field.selection != wanted) {
            window = next
            written = wanted
            field.edit {
                if (!asCharSequence().contentEquals(next.text)) replace(0, length, next.text)
                this.selection = wanted
            }
        }
        if (top != null) keepOnScreen(top, caretLine, moved = next !== current)
    }

    /**
     * Scrolls the list so that the caret's line is on the screen, as little as that takes, where it is not; and back
     * to [top], the line that was at the top, where the window [moved] and the caret's line is on the screen.
     */
    private fun keepOnScreen(
        top: Pair<Int, Int>,
        caretLine: Int,
        moved: Boolean
    ) {
        if (lineRows != null) return keepRowOnScreen(top, caretLine, moved)
        val (line, offset) = top
        val viewport = list.layoutInfo.viewportSize.height
        val shown = (viewport / rowPx).coerceAtLeast(1)
        val first = if (offset > 0) line + 1 else line
        val last = line + shown - 1
        when {
            caretLine < first -> scrollTo(caretLine, 0)
            caretLine > last -> scrollTo((caretLine - shown + 1).coerceAtLeast(0), 0)
            moved -> scrollTo(line, offset)
        }
    }

    /**
     * Scrolls the list so that [lines] are on the screen, as little as that takes, and the first of them at the top
     * where they are more than the screen holds: what [CodeEditorState.revealLines] asks for. The caret and the window
     * stay where they are.
     *
     * A line scrolled to the top stands under the room over the lines, as the first line does: the screen holds as
     * many lines as fit under that room.
     */
    fun reveal(lines: IntRange) {
        val (line, offset) = visibleTop() ?: return
        val last = state.lineCount - 1
        val first = lines.first.coerceIn(0, last)
        val end = if (lines.isEmpty()) first else lines.last.coerceIn(first, last)
        if (lineRows != null) return revealRows(first, end, line, offset)
        val info = list.layoutInfo
        val shown = ((info.viewportSize.height - info.beforeContentPadding) / rowPx).coerceAtLeast(1)
        val top = if (offset > 0) line + 1 else line
        val bottom = line + shown - 1
        when {
            first < top || end - first >= shown -> scrollTo(first, 0)
            end > bottom -> scrollTo(end - shown + 1, 0)
        }
    }

    /** The line at the top of the screen and how far into it the list is scrolled, once it has been measured. */
    private fun visibleTop(): Pair<Int, Int>? {
        if (rowPx <= 0) return null
        val index = list.firstVisibleItemIndex
        val offset = list.firstVisibleItemScrollOffset
        val window = window
        return when {
            index < window.first -> index to offset
            index == window.first -> windowLineAt(offset)
            else -> window.last + index - window.first - 1 to offset
        }
    }

    /** Scrolls the list so that the line at [line] stands [offset] pixels above the top of the screen. */
    fun scrollTo(
        line: Int,
        offset: Int
    ) {
        val window = window
        val target = line.coerceIn(0, state.lineCount - 1)
        when {
            target < window.first -> list.requestScrollToItem(target, offset)
            target < window.last -> list.requestScrollToItem(window.first, windowTopOf(target) + offset)
            else -> list.requestScrollToItem(window.first + 1 + target - window.last, offset)
        }
    }

    /**
     * This window over [now], a document made from this one's by changes the field did not make: the same lines where
     * the changes were before or after them, and the same first line with as many lines more as the changes added
     * where they were among them.
     */
    private fun CodeWindow.after(now: CodeDocument): CodeWindow {
        val change = now.changedSince(document)
        return when {
            change == null || change.first >= last -> {
                CodeWindow.of(now, first, last)
            }

            change.before <= first && change.first < first -> {
                CodeWindow.of(now, first + change.grown, last + change.grown)
            }

            else -> {
                over(now, change.grown)
            }
        }
    }

    /** Whether this window is to move for a caret on the line at [caretLine]: near one of its ends, or outside it. */
    private fun CodeWindow.wantsToMoveFor(caretLine: Int): Boolean {
        val margin = maxOf(1, lineCount / MARGIN_SHARE)
        val nearTop = first > 0 && caretLine < first + margin
        val nearFoot = last < document.lineCount && caretLine >= last - margin
        return !holds(caretLine) || nearTop || nearFoot
    }
}

/**
 * What one edit typed in the field did: from [start], [removedLength] characters of the field's text were taken out
 * and [inserted] put in.
 *
 * @property before The field's text before the edit, which [trimmed] reads.
 */
internal class FieldEdit(
    val start: Int,
    val removedLength: Int,
    val inserted: String,
    private val before: CharSequence = ""
) {
    /**
     * This edit with what the old and the new text share at either end of it left out, so that a keyboard that
     * writes the word being typed again with each letter types that letter; nothing where they share all of it.
     */
    fun trimmed(): FieldEdit? {
        var from = 0
        var removedEnd = removedLength
        var insertedEnd = inserted.length
        while (from < removedEnd && from < insertedEnd && before[start + from] == inserted[from]) from++
        while (removedEnd > from && insertedEnd > from && before[start + removedEnd - 1] == inserted[insertedEnd - 1]) {
            removedEnd--
            insertedEnd--
        }
        if (removedEnd == from && insertedEnd == from) return null
        return FieldEdit(start + from, removedEnd - from, inserted.substring(from, insertedEnd), before)
    }

    /**
     * This edit where a caret at [selection] makes it, where it makes the same text there: an edit trimmed of what the
     * old and the new text share can stand anywhere in a run of characters like its own, as a closing bracket typed
     * before another does, and the editor's help goes by where the caret was. A character put in or taken out with
     * Delete stands at the caret, one taken out with Backspace before it.
     */
    fun atTheCaret(selection: TextRange): FieldEdit {
        val caret = selection.start
        val backspace = inserted.isEmpty() && removedLength > 0 && caret > start
        val wanted = if (backspace) caret - removedLength else caret
        val moves = selection.collapsed && wanted != start && makesTheSameAt(wanted)
        return if (moves) FieldEdit(wanted, removedLength, inserted, before) else this
    }

    /** Whether this edit, made at [place] in place of [start], makes the same text. */
    private fun makesTheSameAt(place: Int): Boolean {
        val from = minOf(place, start)
        val to = maxOf(place, start)
        val inside = from >= 0 && to + removedLength <= before.length
        val between = if (inside) before.subSequence(from, to).toString() else ""
        return when {
            !inside -> false
            removedLength == 0 -> between + inserted == inserted + between
            inserted.isEmpty() -> between == before.subSequence(from + removedLength, to + removedLength).toString()
            else -> false
        }
    }

    /** Whether this edit put something in place of [selection], a selection of the field's text, and of no more. */
    fun replaces(selection: TextRange): Boolean =
        !selection.collapsed && start == selection.min && removedLength == selection.length

    /** What step of the history this edit makes. */
    fun kind(): StepKind = when {
        removedLength == 0 && inserted.isNotEmpty() && (inserted.length == 1 || '\n' !in inserted) -> StepKind.Typing
        removedLength > 0 && inserted.isEmpty() -> StepKind.Deleting
        else -> StepKind.Other
    }
}

/**
 * What the edits made in this buffer did, as one edit of the text it started with: from the first change to the
 * last, as Foundation lists them. Nothing where no change was made.
 */
@OptIn(ExperimentalFoundationApi::class)
internal fun TextFieldBuffer.changedSpan(): FieldEdit? {
    // Foundation's list of changes is experimental; the library already reads it for a paste
    // (date/common/FieldDigits.kt).
    val list = changes
    if (list.changeCount == 0) return null
    var start = Int.MAX_VALUE
    var oldEnd = 0
    for (index in 0 until list.changeCount) {
        start = minOf(start, list.getRange(index).min, list.getOriginalRange(index).min)
        oldEnd = maxOf(oldEnd, list.getOriginalRange(index).max)
    }
    return spanBetween(originalText, asCharSequence(), start, oldEnd)
}

/** The edit that made [now] from [before], where the two differ only in the characters from [start] up to [oldEnd]. */
internal fun spanBetween(
    before: CharSequence,
    now: CharSequence,
    start: Int,
    oldEnd: Int
): FieldEdit {
    val from = start.coerceIn(0, minOf(before.length, now.length))
    val removedEnd = oldEnd.coerceIn(from, before.length)
    val insertedEnd = (now.length - (before.length - removedEnd)).coerceIn(from, now.length)
    return FieldEdit(from, removedEnd - from, now.subSequence(from, insertedEnd).toString(), before)
}

/** The share of the window's lines at each of its ends that moves it when the caret comes into them. */
private const val MARGIN_SHARE = 4
