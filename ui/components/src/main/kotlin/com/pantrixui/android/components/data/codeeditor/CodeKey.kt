package com.pantrixui.android.components.data.codeeditor

import androidx.compose.runtime.Immutable

/**
 * A key of the row a code editor shows at its foot on a phone, over the keyboard, while it has the focus: what code is
 * written with and a phone's keyboard keeps a page or two away, or has not at all.
 *
 * A [Text] key types its text as the keyboard types it, with the editor's help: an opening bracket or a quote is
 * closed, and a closing one the editor put in is typed over. The others are the editor's own: [Tab], [Undo], [Redo]
 * and the four arrows, which go on moving the caret while they are held. [DefaultRow] is the row of an editor whose
 * call gives none of its own.
 *
 * ```
 * val pathKeys = listOf(CodeKey.Text("$"), CodeKey.Text("."), CodeKey.Text("["), CodeKey.Text("]"), CodeKey.Left)
 * ```
 */
public sealed interface CodeKey {
    /**
     * A key that types [text] in place of the selection, as the keyboard would.
     *
     * @property text What the key types, and what is written on it.
     */
    @Immutable
    public data class Text(val text: String) : CodeKey {
        init {
            require(text.isNotEmpty()) { "A key of text types something." }
        }
    }

    /** Indents by one step, the lines of a selection all at once, as the keyboard's Tab does. */
    public data object Tab : CodeKey

    /** Takes the last change back. */
    public data object Undo : CodeKey

    /** Makes a change taken back again. */
    public data object Redo : CodeKey

    /** Moves the caret a character to the left, or to the start of the selection. */
    public data object Left : CodeKey

    /** Moves the caret a character to the right, or to the end of the selection. */
    public data object Right : CodeKey

    /**
     * Moves the caret a line up, in the column it was in before where the line is long enough: from the first line,
     * to the text's start.
     */
    public data object Up : CodeKey

    /**
     * Moves the caret a line down, in the column it was in before where the line is long enough: from the last line,
     * to the text's end.
     */
    public data object Down : CodeKey

    /** The row an editor shows unless its call gives its own. */
    public companion object {
        /**
         * The row of an editor whose call gives none of its own: Tab; the brackets, the quote and the signs JSON,
         * XML and most code are written with; undo and redo; and the arrows.
         */
        public val DefaultRow: List<CodeKey> = listOf(
            Tab,
            Text("{"),
            Text("}"),
            Text("["),
            Text("]"),
            Text("\""),
            Text(":"),
            Text(","),
            Text("<"),
            Text(">"),
            Text("/"),
            Undo,
            Redo,
            Left,
            Up,
            Down,
            Right
        )
    }
}
