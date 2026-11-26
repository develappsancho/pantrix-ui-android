package com.pantrixui.android.components.data.codeeditor

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * The find bar of the editor that shows a [CodeEditorState]: whether it is open, what it looks for, and what it puts
 * in place of a match.
 *
 * Ctrl+F opens it and Ctrl+H opens it with its replace row; Escape closes it. An app opens it from a button of its
 * own, as it must on a phone, whose keyboard has no Ctrl:
 *
 * ```
 * PantrixIconButton(PantrixIcons.Search, contentDescription = strings.search, onClick = { state.find.open() })
 * ```
 *
 * While it is open, the editor marks every match in the text and on its scroll bar, and selects the first match from
 * the selection on as the search is typed.
 */
@Stable
public class CodeFind internal constructor() {
    /** What the bar's search field holds. */
    internal val query: TextFieldState = TextFieldState()

    /** What the bar's replace field holds. */
    internal val replacementField: TextFieldState = TextFieldState()

    /** The bar's three switches, in a search whose text is not read. */
    private var switches: CodeSearch by mutableStateOf(CodeSearch())

    /** Whether the bar is open. */
    public var isOpen: Boolean by mutableStateOf(false)
        private set

    /** Whether the bar shows its replace row: never in an editor whose text cannot be changed. */
    public var replacing: Boolean by mutableStateOf(false)
        internal set

    /** How many times the bar has been asked for the focus: its search field takes it each time. */
    internal var focusAsked: Int by mutableIntStateOf(0)
        private set

    /** What the bar looks for: the text of its search field and its three switches. Setting it writes them. */
    public var search: CodeSearch
        get() = switches.copy(text = query.text.toString())
        set(value) {
            switches = value.copy(text = "")
            if (!query.text.contentEquals(value.text)) query.setTextAndPlaceCursorAtEnd(value.text)
        }

    /** What the bar puts in place of a match: the text of its replace field. */
    public var replacement: String
        get() = replacementField.text.toString()
        set(value) {
            if (!replacementField.text.contentEquals(value)) replacementField.setTextAndPlaceCursorAtEnd(value)
        }

    /** Opens the bar, with its replace row where [replacing] is, and gives its search field the focus. */
    public fun open(replacing: Boolean = false) {
        isOpen = true
        this.replacing = replacing
        focusAsked++
    }

    /** Closes the bar. The editor stops marking the matches. */
    public fun close() {
        isOpen = false
    }

    /** Closes the bar where it is open, as Escape in the editor does, and returns whether it was. */
    internal fun escape(): Boolean {
        val was = isOpen
        close()
        return was
    }
}
