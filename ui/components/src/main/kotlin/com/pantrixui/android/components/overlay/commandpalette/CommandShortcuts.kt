package com.pantrixui.android.components.overlay.commandpalette

import androidx.compose.ui.Modifier
import com.pantrixui.android.foundation.keyboard.onShortcut

/**
 * Runs each command of [commands] that has a shortcut by that shortcut, by [onRun], while the focus is on this node or
 * inside it: the one list of commands is what the palette shows and what the keyboard runs.
 *
 * A command that is not `enabled` lets its keys through. Of two commands with one shortcut, the first one runs. Put
 * it on a window's root with `shortcutRoot`, which holds the focus while nothing else does, so that the shortcuts
 * are heard then too:
 * ```
 * Box(Modifier.shortcutRoot().commandShortcuts(commands, onRun = { run(it.key) })) { … }
 * ```
 * While a palette or another modal of Pantrix's is open, the keys are its own, and these shortcuts are not heard.
 *
 * @param commands the commands, as the palette is given them.
 * @param onRun called with the command whose shortcut was pressed.
 */
public fun Modifier.commandShortcuts(
    commands: List<PantrixCommand>,
    onRun: (PantrixCommand) -> Unit
): Modifier = commands.fold(this) { modifier, command ->
    val shortcut = command.shortcut
    if (shortcut == null) modifier else modifier.onShortcut(shortcut, enabled = command.enabled) { onRun(command) }
}
