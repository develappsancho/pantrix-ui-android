package com.pantrixui.android.components.overlay.commandpalette

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector
import com.pantrixui.android.foundation.keyboard.PantrixShortcut

/**
 * One command of a [PantrixCommandPalette]: what the user reads, where it is listed, and what else finds it.
 *
 * ```
 * PantrixCommand(
 *     key = "rename",
 *     label = stringResource(R.string.rename),
 *     group = stringResource(R.string.file),
 *     shortcut = PantrixShortcut(Key.R, ctrl = true)
 * )
 * ```
 *
 * @property key the command's own key, the same in every language: what [PantrixCommandPalette]'s `onRun` and its
 *   `run` event are given, and its row's automation key unless [tagKey] is given. No two commands of a palette have
 *   one key.
 * @property label what the command does, as the user reads it.
 * @property group the heading the command is listed under, or null for one listed under none.
 * @property icon drawn before the label.
 * @property shortcut the keys that run the same thing, written at the row's end, a keycap for each. Binding them is
 *   `Modifier.commandShortcuts`'s.
 * @property keywords other words that find the command: what another app calls it, a word a user types for it.
 * @property enabled whether the command can be run now. One that cannot is listed, faint, and the arrows pass it by.
 * @property supportingText a second line under the label, smaller and quieter: what the command opens or where it
 *   leads. A screen reader hears it after the label, and a search finds the command by it, as by a keyword.
 * @property alwaysListed whether the command is listed whatever is typed: one the app found itself for what is typed,
 *   such as a search of its server's, by what the palette cannot read. It comes first in its group, in the order it was
 *   given, and the letters of its label that were typed are marked.
 * @property leading what stands before the label in place of [icon]: a mark of the app's own, as a request's method on
 *   a tag. It is given the label's colour as its content colour, and is a picture to a screen reader unless it says
 *   something of its own.
 * @property trailing what stands after the label and before the shortcut: a tag of what the command opens, or a short
 *   value, as the language a setting is in. It is given the quieter colour and the footnote type, and a screen reader
 *   hears it with the row.
 * @property monospace whether the label is set in the code's type, as an id or a path is, and not the body's.
 * @property tagKey the row's automation key, where it is not [key].
 */
@Immutable
@Suppress("LongParameterList") // A command's fields, each but two with a default: a command names the ones it has.
public class PantrixCommand(
    public val key: String,
    public val label: String,
    public val group: String? = null,
    public val icon: ImageVector? = null,
    public val shortcut: PantrixShortcut? = null,
    public val keywords: List<String> = emptyList(),
    public val enabled: Boolean = true,
    public val supportingText: String? = null,
    public val alwaysListed: Boolean = false,
    public val leading: (@Composable () -> Unit)? = null,
    public val trailing: (@Composable () -> Unit)? = null,
    public val monospace: Boolean = false,
    public val tagKey: String? = null
) {
    /** Everything a command is: two that agree in all of it are one command. */
    private val all: List<Any?>
        get() = listOf(
            key,
            label,
            group,
            icon,
            shortcut,
            keywords,
            enabled,
            supportingText,
            alwaysListed,
            leading,
            trailing,
            monospace,
            tagKey
        )

    override fun equals(other: Any?): Boolean = this === other || (other is PantrixCommand && all == other.all)

    override fun hashCode(): Int = all.hashCode()

    override fun toString(): String = "PantrixCommand(key=$key, label=$label, group=$group, shortcut=$shortcut, " +
        "keywords=$keywords, enabled=$enabled, supportingText=$supportingText, alwaysListed=$alwaysListed, " +
        "ends=${leading != null}/${trailing != null}, monospace=$monospace, tagKey=$tagKey)"
}

/** Refuses [commands] where two have one key: a row, an event and a test could not tell them apart. */
internal fun requireOneKeyEach(commands: List<PantrixCommand>) {
    val twice = commands.groupingBy { it.key }.eachCount().filterValues { it > 1 }.keys
    require(twice.isEmpty()) { "No two commands of a palette have one key: $twice" }
}
