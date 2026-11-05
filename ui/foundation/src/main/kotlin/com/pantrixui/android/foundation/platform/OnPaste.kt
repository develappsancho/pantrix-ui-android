package com.pantrixui.android.foundation.platform

import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyInputModifierNode
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalClipboard
import com.pantrixui.android.foundation.keyboard.PantrixShortcut
import kotlinx.coroutines.launch

/**
 * Runs [onPaste] with the text the reader pastes, by Ctrl+V on a keyboard, while the focus is on this node or inside
 * it, unless a text field there pastes it into itself.
 *
 * A screen that opens what is pasted, a document or a link, hears the paste this way: it reads the clipboard as the
 * key goes down, as a field does. A shortcut of Ctrl+V ([com.pantrixui.android.foundation.keyboard.onShortcut]) would
 * do as much, but this one hands over the text.
 *
 * Of two nodes around the focus that hear a paste, the inner one has it. For a paste anywhere in a window, put it on
 * the window's root with [com.pantrixui.android.foundation.keyboard.shortcutRoot], which holds the focus while nothing
 * else does:
 *
 * ```
 * Box(Modifier.shortcutRoot().onPaste { text -> open(text) }) { … }
 * ```
 *
 * @param enabled whether it hears a paste: one that does not leaves the key to whatever else hears it.
 * @param onPaste called with the pasted text. It is not called where the clipboard holds no text.
 */
public fun Modifier.onPaste(
    enabled: Boolean = true,
    onPaste: (String) -> Unit
): Modifier = this then PasteElement(enabled, onPaste)

private data class PasteElement(
    val enabled: Boolean,
    val onPaste: (String) -> Unit
) : ModifierNodeElement<PasteNode>() {
    override fun create(): PasteNode = PasteNode(enabled, onPaste)

    override fun update(node: PasteNode) {
        node.enabled = enabled
        node.onPaste = onPaste
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "onPaste"
        properties["enabled"] = enabled
    }
}

/**
 * Hears a paste while the focus is on this node or inside it, which is where the paste key comes to it.
 *
 * It goes by the key, not by the focus, so that it hears the paste wherever it stands by the focus's node: before the
 * node that takes the focus, around it, or after it in the same chain, as on a window's root after
 * [com.pantrixui.android.foundation.keyboard.shortcutRoot]. A key comes to the nodes after the focused one in its
 * chain as well as to those around it; a change of the focus comes only to those before it.
 */
private class PasteNode(
    var enabled: Boolean,
    var onPaste: (String) -> Unit
) : Modifier.Node(),
    KeyInputModifierNode,
    CompositionLocalConsumerModifierNode {
    override fun onPreKeyEvent(event: KeyEvent): Boolean = false

    // After the focused control: a field pastes Ctrl+V into itself and keeps the key, and an inner node that heard it
    // keeps it too.
    override fun onKeyEvent(event: KeyEvent): Boolean {
        val pastes = enabled && PASTE.isPressedBy(event)
        if (pastes) {
            val clipboard = PantrixClipboard(currentValueOf(LocalClipboard), currentValueOf(LocalClipboardTraits))
            coroutineScope.launch { clipboard.readText()?.takeIf { it.isNotEmpty() }?.let { onPaste(it) } }
        }
        return pastes
    }
}

/** The paste: Ctrl+V. */
private val PASTE = PantrixShortcut(Key.V, ctrl = true)
