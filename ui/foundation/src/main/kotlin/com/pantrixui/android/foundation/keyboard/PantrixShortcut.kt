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
import androidx.compose.ui.input.key.utf16CodePoint
import com.pantrixui.android.foundation.l10n.PantrixStrings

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
 * A mark that each keyboard has on another key is a shortcut by the [character] it types, whichever key and modifiers
 * type it: `?` is Shift and `/` on an English keyboard, and Shift and `*` on a Turkish one.
 *
 * ```
 * val help = PantrixShortcut('?')
 * help.written() // "?"
 * ```
 *
 * @property key the key that is pressed: `Key.Unknown` for a shortcut that is a [character].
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
    /** The character that is typed, or null for a shortcut that is a [key]. */
    public var character: Char? = null
        private set

    /**
     * The [character] typed, by whichever key of the reader's keyboard has it. It takes no modifiers: the ones it is
     * typed with are the keyboard's own. A letter is told from its capital.
     *
     * @throws IllegalArgumentException where nothing is written for it, a space or a line's end. Those are keys, as
     *   `Key.Spacebar`.
     */
    public constructor(character: Char) : this(Key.Unknown) {
        require(!character.isWhitespace() && !character.isISOControl() && !character.isSurrogate()) {
            "A shortcut's character is written on its cap: \\u${character.code.toString(HEX).padStart(HEX_DIGITS, '0')}"
        }
        this.character = character
    }

    /**
     * Whether [event] presses this shortcut: its key going down, with its modifiers held and no others, or its
     * [character] being typed, with neither Ctrl nor Meta held.
     */
    public fun isPressedBy(event: KeyEvent): Boolean {
        val typed = character
        val isItsKey = if (typed == null) {
            event.key == key && event.isShiftPressed == shift && event.isAltPressed == alt
        } else {
            // Shift and Alt may be what the keyboard types the character with: they are its own, and are not asked of.
            event.utf16CodePoint == typed.code
        }
        return isItsKey && event.type == KeyEventType.KeyDown && event.isCtrlPressed == ctrl && !event.isMetaPressed
    }

    /**
     * The keys of this shortcut, one to a keycap, in the order they are held: Ctrl, Alt, Shift and the key.
     *
     * @param strings the words of the reader's language, `PantrixTheme.strings`, for the one key a keyboard writes no
     *   name on: the space bar. The other names are those on the keys, in every language.
     */
    public fun keys(strings: PantrixStrings = PantrixStrings.English): List<String> =
        listOfNotNull(CONTROL.takeIf { ctrl }, ALT.takeIf { alt }, SHIFT.takeIf { shift }) +
            (character?.toString() ?: key.name(strings))

    /**
     * This shortcut written out: `Ctrl+Alt+Shift+K`.
     *
     * @param strings the words of the reader's language, for the space bar: see [keys].
     */
    public fun written(strings: PantrixStrings = PantrixStrings.English): String =
        keys(strings).joinToString(separator = "+")

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is PantrixShortcut &&
            key == other.key && ctrl == other.ctrl && shift == other.shift && alt == other.alt &&
            character == other.character
    }

    override fun hashCode(): Int = listOf(key, ctrl, shift, alt, character).hashCode()

    override fun toString(): String = if (character == null) {
        "PantrixShortcut(key=$key, ctrl=$ctrl, shift=$shift, alt=$alt)"
    } else {
        "PantrixShortcut(character=$character)"
    }
}

/** What this key is called on a keycap: the space bar as [strings] call it. */
private fun Key.name(strings: PantrixStrings): String = LETTERS[this]?.toString()
    ?: strings.spaceKey.takeIf { this == Key.Spacebar }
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
    Key.Backspace to "Backspace",
    Key.Delete to "Delete",
    Key.MoveHome to "Home",
    Key.MoveEnd to "End",
    Key.PageUp to "PgUp",
    Key.PageDown to "PgDn"
)

/** The base a character's number is written in, and how many digits it has. */
private const val HEX = 16
private const val HEX_DIGITS = 4

private const val CONTROL = "Ctrl"
private const val SHIFT = "Shift"
private const val ALT = "Alt"
