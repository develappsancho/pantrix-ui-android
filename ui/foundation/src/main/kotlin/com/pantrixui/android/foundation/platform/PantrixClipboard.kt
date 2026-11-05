package com.pantrixui.android.foundation.platform

import android.content.ClipData
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.platform.LocalClipboard
import kotlin.coroutines.cancellation.CancellationException

/**
 * What the clipboard is like, for whoever copies to it or reads from it: a copy button asks before it says anything,
 * and a paste button before it is shown.
 *
 * @property writable Whether there is a clipboard to write to. A test gives a clipboard that has none here.
 * @property announcedBySystem Whether the system itself shows what was put on the clipboard. Android does from
 *   version 13 on, and asks an app not to say it a second time.
 * @property readable Whether there is a clipboard to read from. A test gives a clipboard that has none here.
 */
@Immutable
public data class ClipboardTraits(
    val writable: Boolean = true,
    val announcedBySystem: Boolean = false,
    val readable: Boolean = true
)

/**
 * The device's clipboard as it is when asked: written to and read from, and, from Android 13 on, shown by the system
 * in a preview of its own when something is put on it.
 */
public fun currentClipboardTraits(): ClipboardTraits =
    ClipboardTraits(announcedBySystem = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)

/**
 * The traits a [PantrixClipboard] goes by. The device's own unless others are given: a test gives others here, as it
 * gives a clipboard of its own through `LocalClipboard`.
 */
public val LocalClipboardTraits: ProvidableCompositionLocal<ClipboardTraits> =
    staticCompositionLocalOf { currentClipboardTraits() }

/**
 * The clipboard, for plain text.
 *
 * Compose's own clipboard, `LocalClipboard`, takes what is put on it as Android's `ClipData`, and gives back what is
 * on it the same way. This builds the `ClipData` of a plain text, puts it there, and says whether it got there, and
 * it reads the text out of what the clipboard gives.
 *
 * ```
 * val clipboard = rememberPantrixClipboard()
 * val snackbars = LocalPantrixSnackbars.current
 * val scope = rememberCoroutineScope()
 * PantrixButton(
 *     text = stringResource(R.string.copy_link),
 *     onClick = {
 *         scope.launch {
 *             val copied = clipboard.copyText(link, label = linkLabel)
 *             // A system that shows the copy itself is not echoed.
 *             if (!copied || !clipboard.traits.announcedBySystem) snackbars?.show(if (copied) done else failed)
 *         }
 *     }
 * )
 * ```
 *
 * @property traits What the clipboard is like: whether it can be written to and read from, and whether the system
 *   shows a copy itself.
 */
@Stable
public class PantrixClipboard internal constructor(
    private val clipboard: Clipboard,
    public val traits: ClipboardTraits
) {
    /**
     * Puts [text] on the clipboard as plain text, in place of what was there.
     *
     * @param text what is copied.
     * @param label what the text is, in the app's language: `"Link"`, `"Code"`. The system may show it in its own
     *   preview of the copy.
     * @return whether the text was put on the clipboard. False where there is no clipboard to write to, and where
     *   the system refused the write.
     */
    @Suppress("TooGenericExceptionCaught") // Whatever the system throws for a copy it refuses, it was not copied.
    public suspend fun copyText(
        text: String,
        label: String = ""
    ): Boolean = traits.writable &&
        try {
            clipboard.setClipEntry(ClipEntry(ClipData.newPlainText(label, text)))
            true
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Throwable) {
            false
        }

    /**
     * The plain text on the clipboard, for a button that pastes it: the text of the clip's first item, as Android
     * pastes it.
     *
     * From version 12 on, Android tells its reader with a message of its own when an app reads what another app
     * copied. The reader's own paste, Ctrl+V on a keyboard, is heard with its text by [onPaste].
     *
     * @return the text, or null where the clipboard holds no text, where there is no clipboard to read from, and where
     *   the system refused the read.
     */
    @Suppress("TooGenericExceptionCaught") // Whatever the system throws for a read it refuses, nothing was read.
    public suspend fun readText(): String? = if (traits.readable) {
        try {
            clipboard.getClipEntry()?.clipData?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.text?.toString()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Throwable) {
            null
        }
    } else {
        null
    }
}

/**
 * The clipboard for plain text, on the device's own: what `LocalClipboard` gives, with the traits of
 * [LocalClipboardTraits].
 */
@Composable
public fun rememberPantrixClipboard(): PantrixClipboard {
    val clipboard = LocalClipboard.current
    val traits = LocalClipboardTraits.current
    return remember(clipboard, traits) { PantrixClipboard(clipboard, traits) }
}
