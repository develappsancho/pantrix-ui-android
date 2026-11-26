package com.pantrixui.android.components.overlay.commandpalette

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
    public val tagKey: String? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is PantrixCommand &&
            key == other.key && label == other.label && group == other.group && icon == other.icon &&
            shortcut == other.shortcut && keywords == other.keywords && enabled == other.enabled &&
            supportingText == other.supportingText && tagKey == other.tagKey
    }

    override fun hashCode(): Int =
        listOf(key, label, group, icon, shortcut, keywords, enabled, supportingText, tagKey).hashCode()

    override fun toString(): String = "PantrixCommand(key=$key, label=$label, group=$group, shortcut=$shortcut, " +
        "keywords=$keywords, enabled=$enabled, supportingText=$supportingText, tagKey=$tagKey)"
}

/** Refuses [commands] where two have one key: a row, an event and a test could not tell them apart. */
internal fun requireOneKeyEach(commands: List<PantrixCommand>) {
    val twice = commands.groupingBy { it.key }.eachCount().filterValues { it > 1 }.keys
    require(twice.isEmpty()) { "No two commands of a palette have one key: $twice" }
}
