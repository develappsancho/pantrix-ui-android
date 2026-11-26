package com.pantrixui.android.components.data.codeeditor

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.TextRange

/**
 * One change of a text: at [start], [removed] was taken out and [inserted] put in its place.
 *
 * @property start The place where the change starts, in the text as it was before the change.
 */
internal class CodeChange(
    val start: Int,
    val removed: String,
    val inserted: String
) {
    /** The change that takes this one back, for the text as this change left it. */
    fun inverse(): CodeChange = CodeChange(start, removed = inserted, inserted = removed)

    /** How many characters the history keeps for this change. */
    val weight: Int get() = removed.length + inserted.length
}

/** What a step of the history was made by, which says whether the next change can be added to it. */
internal enum class StepKind {
    /** Characters typed at the caret, with nothing taken out. */
    Typing,

    /** Characters taken out at the caret, one key at a time, with nothing put in. */
    Deleting,

    /** Anything else: a paste, a replacement, a line moved. It is a step of its own. */
    Other
}

/**
 * What one undo takes back: the changes in the order they were made, the selection before the first, and the one
 * after the last.
 */
internal class CodeStep(
    val changes: List<CodeChange>,
    val before: TextRange,
    val after: TextRange,
    val kind: StepKind
) {
    /** How many characters the history keeps for this step. */
    val weight: Int = changes.sumOf { it.weight }
}

/**
 * The steps an editor's text went through, to be taken back and made again.
 *
 * Typing goes into one step a word at a time, and so does taking characters out a key at a time: a step that a
 * word is typed into takes the next character typed after it, and a space after a word starts a step. Anything
 * else is a step of its own, and so is the first change after the caret was moved.
 *
 * The history keeps [limit] steps, and no more characters than [weight]: the oldest go first. A text of many
 * megabytes replaced as a whole is one step that weighs as much as the two texts.
 */
internal class CodeHistory(
    private val limit: Int = HISTORY_STEPS,
    private val weight: Int = HISTORY_CHARACTERS
) {
    private val done = ArrayDeque<CodeStep>()
    private val undone = ArrayDeque<CodeStep>()
    private var kept = 0

    /** Whether the last step can take the next change, or the next starts a step of its own. */
    private var open = false

    /** How many steps can be taken back: a state, for what shows whether undo can be pressed. */
    var undoCount: Int by mutableIntStateOf(0)
        private set

    /** How many steps can be made again. */
    var redoCount: Int by mutableIntStateOf(0)
        private set

    /** Keeps [step], or adds it to the last step where the two are of one run of typing or of taking out. */
    fun record(step: CodeStep) {
        undone.clear()
        val last = done.lastOrNull()
        val joined = if (open) last?.joinedWith(step) else null
        if (last != null && joined != null) {
            done.removeLast()
            kept -= last.weight
            keep(joined)
        } else {
            keep(step)
        }
        open = step.kind != StepKind.Other
        counted()
    }

    /** Ends the step being typed into: the next change starts one of its own. */
    fun seal() {
        open = false
    }

    /** The step to take back, which goes to the ones that can be made again; nothing when there is none. */
    fun undo(): CodeStep? {
        val step = done.removeLastOrNull() ?: return null
        kept -= step.weight
        undone.addLast(step)
        open = false
        counted()
        return step
    }

    /** The step to make again, which goes back to the ones that can be taken back; nothing when there is none. */
    fun redo(): CodeStep? {
        val step = undone.removeLastOrNull() ?: return null
        keep(step)
        open = false
        counted()
        return step
    }

    /** Forgets every step. */
    fun clear() {
        done.clear()
        undone.clear()
        kept = 0
        open = false
        counted()
    }

    private fun keep(step: CodeStep) {
        done.addLast(step)
        kept += step.weight
        // The step just kept stays, however much it weighs: the one change the user made last can always be undone.
        while (done.size > 1 && (done.size > limit || kept > weight)) kept -= done.removeFirst().weight
    }

    private fun counted() {
        undoCount = done.size
        redoCount = undone.size
    }
}

/**
 * This step and [next] as one, where [next] goes on the run this one is: characters typed right after the ones
 * this step typed, and not a space after a word, or characters taken out right before or right at the ones this
 * step took out. Nothing where they are not.
 */
private fun CodeStep.joinedWith(next: CodeStep): CodeStep? {
    val mine = changes.singleOrNull()
    val theirs = next.changes.singleOrNull()
    val joined = if (kind != next.kind || mine == null || theirs == null) {
        null
    } else {
        when (kind) {
            StepKind.Typing -> mine.typedOnBy(theirs)
            StepKind.Deleting -> mine.takenOnBy(theirs)
            StepKind.Other -> null
        }
    }
    return joined?.let { CodeStep(listOf(it), before, next.after, kind) }
}

/** This typing and [next] as one, where [next] types on from where this one ended and starts no new word. */
private fun CodeChange.typedOnBy(next: CodeChange): CodeChange? {
    val follows = next.start == start + inserted.length
    val newWord = next.inserted.first().isWhitespace() && !inserted.last().isWhitespace()
    return if (follows && !newWord) CodeChange(start, removed, inserted + next.inserted) else null
}

/**
 * This taking out and [next] as one, where [next] takes out the characters just before these, as a backspace
 * does, or the ones just after, as a delete does.
 */
private fun CodeChange.takenOnBy(next: CodeChange): CodeChange? = when {
    next.start + next.removed.length == start -> CodeChange(next.start, next.removed + removed, inserted)
    next.start == start -> CodeChange(start, removed + next.removed, inserted)
    else -> null
}

/** How many steps an editor's history keeps. */
internal const val HISTORY_STEPS = 1000

/**
 * How many characters an editor's history keeps, taken out and put in, before its oldest steps go: some 64 MB of a
 * text's characters.
 */
internal const val HISTORY_CHARACTERS = 32 * 1024 * 1024
