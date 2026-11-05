package com.pantrixui.android.foundation.platform

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi

/**
 * A clipboard of a test's own, given through `LocalClipboard`: it keeps what is put on it, and a test reads what was
 * copied without the system's. The one Compose gives a test is the system's, which Robolectric keeps in the test's
 * memory: the tests of what reaches the system read that one.
 *
 * @param write what a write does before its entry is kept. A clipboard that refuses throws here, and one that never
 *   answers suspends.
 */
internal class RecordingClipboard(private val write: suspend (ClipEntry?) -> Unit = {}) : Clipboard {
    /** What was put on it, in order. An entry that [write] did not let through is not among them. */
    val entries: MutableList<ClipEntry?> = mutableListOf()

    /** How many times it was asked for anything: a write it refused counts, and so does a read. */
    var calls: Int = 0
        private set

    override suspend fun getClipEntry(): ClipEntry? {
        calls++
        return entries.lastOrNull()
    }

    override suspend fun setClipEntry(clipEntry: ClipEntry?) {
        calls++
        write(clipEntry)
        entries += clipEntry
    }
}

/**
 * The [PantrixClipboard] an app has where Compose's clipboard is [clipboard] and the device's traits are [traits]:
 * both given the way a test of an app gives them, and the clipboard remembered as an app remembers it.
 */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.pantrixClipboardOn(
    clipboard: Clipboard,
    traits: ClipboardTraits = ClipboardTraits()
): PantrixClipboard {
    lateinit var remembered: PantrixClipboard
    setContent {
        CompositionLocalProvider(
            LocalClipboard provides clipboard,
            LocalClipboardTraits provides traits
        ) {
            remembered = rememberPantrixClipboard()
        }
    }
    waitForIdle()
    return remembered
}

/** What a copy is said to be: the label of its `ClipData`. Nothing like the text: the two are told apart. */
internal const val CLIP_LABEL = "Code"

/** A text as a copy button has it: a line of code, with quotes in it. */
internal const val CLIP_TEXT = "PantrixBadge(count = 3, label = \"new\")"

/**
 * A text that is easy to lose a part of on the way: line breaks of both kinds and a tab, letters beyond ASCII, an
 * emoji that is two code units long, and one made of two joined by a joiner nobody sees. The joiner and the emoji
 * are written by their numbers, so that an editor cannot drop them.
 */
internal const val CLIP_TEXT_HARD_TO_CARRY =
    "first line\nsecond line\r\n\tZürich, São Paulo, İzmir, Αθήνα \uD83D\uDE00 \uD83D\uDC69\u200D\uD83D\uDCBB"
