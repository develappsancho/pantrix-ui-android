package com.pantrixui.android.components.data.codeeditor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.referentialEqualityPolicy
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.TextRange

/**
 * What a code editor holds: its text, its selection, and the steps the text went through, to be undone and made
 * again.
 *
 * The text is kept a line at a time, in chunks of lines, so that a keystroke in a text of many megabytes costs the
 * lines of one chunk and not the whole text. [text] is the whole of it, made when it is asked for and kept until the
 * next change: a screen that reads it on every change of a long text listens to [revision] instead, and reads [text]
 * once the typing has paused.
 *
 * A place in the text counts its characters from nought. A line ends at a line feed, and every line feed starts a
 * line: a text that ends with one has an empty line after it. A carriage return, alone or before a line feed, is
 * kept as a line feed, in the text the state starts with and in every text put in later.
 *
 * Every change of the text is a step of its history, undone by [undo] and made again by [redo]. Typing is undone a
 * word at a time, and so are characters taken out a key at a time; [edit] makes one step of any number of changes.
 *
 * Create it with [rememberCodeEditorState].
 *
 * @param initialText the text the editor starts with.
 * @param initialSelection where the selection starts: the caret at the text's start by default.
 */
@Stable
@Suppress("TooManyFunctions") // The calls an app makes on its text: reading it, changing it, undoing and showing it.
public class CodeEditorState(
    initialText: String = "",
    initialSelection: TextRange = TextRange.Zero
) {
    /** The text as it is now: a state, read by whatever draws it. */
    internal var document: CodeDocument by mutableStateOf(CodeDocument.of(initialText), referentialEqualityPolicy())
        private set

    private var held: TextRange by mutableStateOf(initialSelection.within(document.length))

    /** The steps the text went through. */
    internal val history: CodeHistory = CodeHistory()

    /** The document [built] was made from, so that the whole text is made once for each change. */
    private var builtFrom: CodeDocument? = null
    private var built: String = ""

    /**
     * How many times the text has changed since the state was made: by typing, by [edit] and the calls made with it,
     * by [undo] and [redo]. A selection that moves does not count. It is what a screen listens to where it does
     * something after each change, and reads [text] only then.
     */
    public var revision: Int by mutableIntStateOf(0)
        private set

    /** How many lines the text has: one at least, for a text of nothing. */
    public val lineCount: Int get() = document.lineCount

    /** How many characters the text has, its line feeds among them. */
    public val length: Int get() = document.length

    /** The whole text, its lines joined by line feeds. */
    public val text: String
        get() {
            val now = document
            if (builtFrom !== now) {
                built = now.text()
                builtFrom = now
            }
            return built
        }

    /**
     * The selection: from [TextRange.start], where it was started, to [TextRange.end], where the caret is. The two are
     * one place where nothing is selected, and the start is after the end in a selection made backwards. A place
     * outside the text is set as the text's nearest end.
     */
    public var selection: TextRange
        get() = held
        set(value) {
            held = value.within(document.length)
            // What is typed after the caret was moved is a step of its own.
            history.seal()
        }

    /** Whether there is a step of the text to undo. */
    public val canUndo: Boolean get() = history.undoCount > 0

    /** Whether there is an undone step to make again. */
    public val canRedo: Boolean get() = history.redoCount > 0

    /** The editor's find bar: whether it is open, what it looks for, and what it puts in place of a match. */
    public val find: CodeFind = CodeFind()

    /**
     * The lines the editor is asked to bring onto its screen, until it has: a state, which the editor answers. Every
     * ask is one of its own, so that the same lines asked for again are brought on again.
     */
    internal var revealAsked: LinesToReveal? by mutableStateOf(null, referentialEqualityPolicy())

    /**
     * Scrolls the editor that shows this state so that [lines], counted from nought, are on its screen, as little as
     * that takes, and the first of them at the top where they are more than the screen holds. An empty range shows
     * the line at its first: where a difference of a comparison has no lines on one side, the line it would come
     * before. Lines past the text's end are its last.
     *
     * The caret and the selection stay where they are: a comparison that goes from one difference to the next shows
     * each, marked on its lines, and moves nothing of the reader's.
     *
     * ```
     * LaunchedEffect(state, shown) { state.revealLines(difference.lines) }
     * ```
     *
     * An editor that is not laid out yet brings the lines on once it is.
     */
    public fun revealLines(lines: IntRange) {
        revealAsked = LinesToReveal(lines)
    }

    /**
     * The line at [index], counted from nought, without the line feed that ends it.
     *
     * @throws IllegalArgumentException when the text has no such line.
     */
    public fun line(index: Int): String = document.line(index)

    /**
     * The place of the first character of the line at [index], counted from nought: with [lineOf], how a line and
     * a column that a check reports become a place in the text, and back.
     *
     * @throws IllegalArgumentException when the text has no such line.
     */
    public fun lineStart(index: Int): Int = document.lineStart(index)

    /**
     * The place, counted from nought, of the line that [offset] is on. The place at a line's end, before its line
     * feed, is on that line; the one after the line feed is on the next.
     *
     * @throws IllegalArgumentException when [offset] is outside the text.
     */
    public fun lineOf(offset: Int): Int = document.lineOf(offset)

    /**
     * Takes out the characters from [start] up to [end] and puts [text] in their place, as one step of the history.
     * The selection moves with the text around it, as [CodeEditorBuffer.replace] moves it.
     *
     * @throws IllegalArgumentException when the range is outside the text.
     */
    public fun replace(
        start: Int,
        end: Int,
        text: String
    ) {
        edit { replace(start, end, text) }
    }

    /**
     * Puts [text] in place of the whole text, as one step of the history: a text that was made from this one, as a
     * formatter makes one, is undone as the user's own changes are. The caret stays at the place it was at, or at the
     * new text's end where that is shorter.
     */
    public fun setText(text: String) {
        val caret = held.end
        edit {
            replace(0, length, text)
            selection = TextRange(caret.coerceAtMost(length))
        }
    }

    /**
     * Makes the changes [block] makes, as one step of the history: a fix of several places is undone at once.
     *
     * ```
     * state.edit {
     *     replace(at, at + 4, "true")
     *     replace(end, end, ",")
     * }
     * ```
     *
     * A block that changes nothing makes no step, and the selection it sets is the state's all the same.
     */
    public fun edit(block: CodeEditorBuffer.() -> Unit) {
        val buffer = CodeEditorBuffer(document, held)
        buffer.block()
        commit(buffer, StepKind.Other)
    }

    /** Takes back the last step of the text, and puts the selection back where it was before it. */
    public fun undo() {
        val step = history.undo() ?: return
        var now = document
        for (change in step.changes.asReversed()) now = now.apply(change.inverse())
        changed(now, step.before)
    }

    /** Makes the last step that was undone again, and puts the selection where it was after it. */
    public fun redo() {
        val step = history.redo() ?: return
        var now = document
        for (change in step.changes) now = now.apply(change)
        changed(now, step.after)
    }

    /**
     * Keeps what [buffer] did as one step of [kind]: its text, its selection and its changes. A buffer that changed
     * nothing leaves the history as it was, and sets its selection alone.
     */
    internal fun commit(
        buffer: CodeEditorBuffer,
        kind: StepKind
    ) {
        if (buffer.changes.isEmpty()) {
            if (buffer.selection != held) selection = buffer.selection
            return
        }
        history.record(CodeStep(buffer.changes.toList(), before = held, after = buffer.selection, kind = kind))
        changed(buffer.document, buffer.selection)
    }

    private fun changed(
        now: CodeDocument,
        selection: TextRange
    ) {
        document = now
        held = selection.within(now.length)
        revision++
    }
}

/**
 * The text of a [CodeEditorState] while [CodeEditorState.edit] changes it: what it holds now, with the changes made
 * so far, and the calls that change it.
 *
 * Each place a call is given counts the characters of the text as the changes before it left it.
 */
public class CodeEditorBuffer internal constructor(
    document: CodeDocument,
    selection: TextRange
) {
    /** The text as the changes so far left it. */
    internal var document: CodeDocument = document
        private set

    /** The changes made so far, in their order. */
    internal val changes: MutableList<CodeChange> = mutableListOf()

    /**
     * The selection the state will have after the block: as it was, moved along by each change. Setting it says where
     * it is to be; a place outside the text is set as the text's nearest end.
     */
    public var selection: TextRange = selection
        set(value) {
            field = value.within(document.length)
        }

    /** How many lines the text has now. */
    public val lineCount: Int get() = document.lineCount

    /** How many characters the text has now, its line feeds among them. */
    public val length: Int get() = document.length

    /** The line at [index] as the text is now, without its line feed. */
    public fun line(index: Int): String = document.line(index)

    /** The place of the first character of the line at [index], as the text is now. */
    public fun lineStart(index: Int): Int = document.lineStart(index)

    /** The place of the line that [offset] is on, as the text is now. */
    public fun lineOf(offset: Int): Int = document.lineOf(offset)

    /**
     * Takes out the characters from [start] up to [end] and puts [text] in their place. A carriage return in [text],
     * alone or before a line feed, goes in as a line feed.
     *
     * The selection moves with the text around it: an end of it before [start] stays, one at or after [end] moves by
     * as many characters as the text grew or shrank, and one inside the characters taken out goes to the end of what
     * was put in. A caret at [start] where nothing is taken out ends up after what was put in, as it does when the
     * same text is typed there.
     *
     * @throws IllegalArgumentException when the range is outside the text.
     */
    public fun replace(
        start: Int,
        end: Int,
        text: String
    ) {
        require(start in 0..end && end <= length) { "The range $start to $end is outside a text of $length." }
        val put = normalized(text)
        if (start == end && put.isEmpty()) return
        val change = CodeChange(start, removed = document.substring(start, end), inserted = put)
        document = document.apply(change)
        changes += change
        selection = selection.movedBy(change)
    }
}

/**
 * A [CodeEditorState] that lasts as long as the screen that made it.
 *
 * It is not kept across a process that is brought back: a text of many megabytes does not fit where Android keeps
 * a screen's state. A screen whose text must outlive its process keeps the text itself, as it keeps a file.
 *
 * @param initialText the text the editor starts with. It is read once, when the state is made.
 */
@Composable
public fun rememberCodeEditorState(initialText: String = ""): CodeEditorState =
    remember { CodeEditorState(initialText) }

/** One ask of [CodeEditorState.revealLines]: [lines], to be brought onto an editor's screen. */
internal class LinesToReveal(val lines: IntRange)

/** This document with [change] made in it. */
internal fun CodeDocument.apply(change: CodeChange): CodeDocument =
    replace(change.start, change.start + change.removed.length, change.inserted)

/** This range with both its ends inside a text of [length]. */
internal fun TextRange.within(length: Int): TextRange =
    if (start in 0..length && end in 0..length) this else TextRange(start.coerceIn(0, length), end.coerceIn(0, length))

/** This range as [change] moves the text around it. */
internal fun TextRange.movedBy(change: CodeChange): TextRange {
    val start = change.start
    val end = start + change.removed.length
    val grown = change.inserted.length - change.removed.length

    fun moved(place: Int): Int = when {
        place < start -> place
        place >= end -> place + grown
        else -> start + change.inserted.length
    }
    return TextRange(moved(this.start), moved(this.end))
}
