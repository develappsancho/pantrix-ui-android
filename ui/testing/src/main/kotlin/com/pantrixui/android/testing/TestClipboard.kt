package com.pantrixui.android.testing

import android.content.ClipData
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.platform.NativeClipboard
import com.pantrixui.android.foundation.platform.ClipboardTraits

/**
 * A clipboard of the test's own, in the place of the device's: it keeps what the screen copies, and touches nothing
 * the device has copied. [PantrixTestTheme] gives it to the screen as Compose's clipboard and [traits] as the
 * device's, so that a test sees a screen on Android 13, whose system shows a copy itself, by
 * `ClipboardTraits(announcedBySystem = true)`, and one with no clipboard to write to by
 * `ClipboardTraits(writable = false)`.
 *
 * ```
 * val clipboard = TestClipboard()
 * setContent { PantrixTestTheme(clipboard = clipboard) { InviteScreen() } }
 * onPantrixNode("Button", "copy_link").performClick()
 * assertEquals("https://example.com/invite/42", clipboard.text())
 * ```
 *
 * @property traits what the clipboard is like, as the screen is told.
 */
public class TestClipboard(
    public val traits: ClipboardTraits = ClipboardTraits()
) : Clipboard {
    private val kept = mutableListOf<ClipEntry?>()

    /** What was put on the clipboard, in order and as Android holds it: null where it was cleared. */
    public val entries: List<ClipEntry?>
        get() = kept.toList()

    /** The plain texts put on the clipboard, in order: what the screen copied. An entry that holds none is left out. */
    public suspend fun texts(): List<String> = kept.mapNotNull { it?.plainText() }

    /** The plain text on the clipboard now, or null while it holds none. */
    public suspend fun text(): String? = kept.lastOrNull()?.plainText()

    /**
     * Puts [text] on the clipboard as plain text, as another app's copy would: what the screen reads next, by a paste
     * button ([com.pantrixui.android.foundation.platform.PantrixClipboard.readText]) or by Ctrl+V away from a field
     * ([com.pantrixui.android.foundation.platform.onPaste]).
     */
    public fun putText(text: String) {
        kept += ClipEntry(ClipData.newPlainText("", text))
    }

    /** Forgets what was put on the clipboard. */
    public fun clear() {
        kept.clear()
    }

    override suspend fun getClipEntry(): ClipEntry? = kept.lastOrNull()

    override suspend fun setClipEntry(clipEntry: ClipEntry?) {
        kept += clipEntry
    }

    /**
     * None: Android's `ClipboardManager` is the system's, and a test's clipboard stands for no object of it. Asking for
     * it throws, so that nothing reads the device's clipboard through this one.
     */
    @Deprecated("Use platform-specific extension to get platform reference")
    override val nativeClipboard: NativeClipboard
        get() = throw NotImplementedError("A test's clipboard stands for no ClipboardManager of Android's")
}

/** The text of the first item of the entry's `ClipData`, as Android pastes it. */
private fun ClipEntry.plainText(): String? = clipData.takeIf { it.itemCount > 0 }?.getItemAt(0)?.text?.toString()
