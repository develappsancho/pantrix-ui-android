package com.pantrixui.android.foundation.keyboard

import androidx.compose.runtime.Immutable
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type

/**
 * A key and the modifiers held with it: what runs a command from a keyboard plugged into the device, `Ctrl+K`.
 *
 * A shortcut is pressed when its key goes down with its modifiers held and no others: `Ctrl+K` is not pressed by
 * `Ctrl+Shift+K`, nor by `Meta+K`, which Android keeps for the system's own shortcuts.
 *
 * ```
 * val search = PantrixShortcut(Key.K, ctrl = true)
 * search.written() // "Ctrl+K"
 * ```
 *
 * The letters, the digits, the arrows, the function keys, Enter, Escape, Tab, Space, Backspace, Delete, Home, End,
 * the page keys and the common marks have names of their own. Another key is written by its number.
 *
 * @property key the key that is pressed.
 * @property ctrl whether Ctrl is held.
 * @property shift whether Shift is held.
 * @property alt whether Alt is held.
 */
@Immutable
public class PantrixShortcut(
    public val key: Key,
    public val ctrl: Boolean = false,
    public val shift: Boolean = false,
    public val alt: Boolean = false
) {
    /** Whether [event] presses this shortcut: its key going down, with its modifiers held and no others. */
    public fun isPressedBy(event: KeyEvent): Boolean =
        event.type == KeyEventType.KeyDown && event.key == key && event.isCtrlPressed == ctrl &&
            !event.isMetaPressed && event.isShiftPressed == shift && event.isAltPressed == alt

    /** The keys of this shortcut, one to a keycap, in the order they are held: Ctrl, Alt, Shift and the key. */
    public fun keys(): List<String> =
        listOfNotNull(CONTROL.takeIf { ctrl }, ALT.takeIf { alt }, SHIFT.takeIf { shift }) + key.name()

    /** This shortcut written out: `Ctrl+Alt+Shift+K`. */
    public fun written(): String = keys().joinToString(separator = "+")

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is PantrixShortcut &&
            key == other.key && ctrl == other.ctrl && shift == other.shift && alt == other.alt
    }

    override fun hashCode(): Int = listOf(key, ctrl, shift, alt).hashCode()

    override fun toString(): String = "PantrixShortcut(key=$key, ctrl=$ctrl, shift=$shift, alt=$alt)"
}

/** What this key is called on a keycap. */
private fun Key.name(): String = LETTERS[this]?.toString()
    ?: DIGITS[this]?.toString()
    ?: MARKS[this]
    ?: FUNCTIONS[this]?.let { "F$it" }
    ?: NAMED[this]
    ?: "#$keyCode"

private val LETTERS: Map<Key, Char> = listOf(
    Key.A,
    Key.B,
    Key.C,
    Key.D,
    Key.E,
    Key.F,
    Key.G,
    Key.H,
    Key.I,
    Key.J,
    Key.K,
    Key.L,
    Key.M,
    Key.N,
    Key.O,
    Key.P,
    Key.Q,
    Key.R,
    Key.S,
    Key.T,
    Key.U,
    Key.V,
    Key.W,
    Key.X,
    Key.Y,
    Key.Z
).withIndex().associate { (index, key) -> key to 'A' + index }

private val DIGITS: Map<Key, Char> = listOf(
    Key.Zero,
    Key.One,
    Key.Two,
    Key.Three,
    Key.Four,
    Key.Five,
    Key.Six,
    Key.Seven,
    Key.Eight,
    Key.Nine
).withIndex().associate { (index, key) -> key to '0' + index }

private val FUNCTIONS: Map<Key, Int> = listOf(
    Key.F1,
    Key.F2,
    Key.F3,
    Key.F4,
    Key.F5,
    Key.F6,
    Key.F7,
    Key.F8,
    Key.F9,
    Key.F10,
    Key.F11,
    Key.F12
).withIndex().associate { (index, key) -> key to index + 1 }

/** The marks, written as they are. */
private val MARKS: Map<Key, String> = mapOf(
    Key.Comma to ",",
    Key.Period to ".",
    Key.Slash to "/",
    Key.Backslash to "\\",
    Key.Semicolon to ";",
    Key.Apostrophe to "'",
    Key.Grave to "`",
    Key.Minus to "-",
    Key.Equals to "=",
    Key.Plus to "+",
    Key.LeftBracket to "[",
    Key.RightBracket to "]",
    Key.DirectionUp to "↑",
    Key.DirectionDown to "↓",
    Key.DirectionLeft to "←",
    Key.DirectionRight to "→"
)

/** The keys with names: the word their keycaps carry. */
private val NAMED: Map<Key, String> = mapOf(
    Key.Enter to "Enter",
    Key.Escape to "Esc",
    Key.Tab to "Tab",
    Key.Spacebar to "Space",
    Key.Backspace to "Backspace",
    Key.Delete to "Delete",
    Key.MoveHome to "Home",
    Key.MoveEnd to "End",
    Key.PageUp to "PgUp",
    Key.PageDown to "PgDn"
)

private const val CONTROL = "Ctrl"
private const val SHIFT = "Shift"
private const val ALT = "Alt"
