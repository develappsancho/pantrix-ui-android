package com.pantrixui.android.foundation.platform

import android.content.ClipData
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** What the clipboard reads: the plain text on it, out of the first item of its `ClipData`. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class PantrixClipboardReadTest {
    /** A text copied is read back as it went: line breaks of both kinds, a tab, letters beyond ASCII and emoji. */
    @Test
    fun a_text_copied_is_read_back_as_it_went() = runComposeUiTest {
        val pantrix = pantrixClipboardOn(RecordingClipboard())
        assertTrue(pantrix.copyText(CLIP_TEXT_HARD_TO_CARRY, label = CLIP_LABEL))
        assertEquals(CLIP_TEXT_HARD_TO_CARRY, pantrix.readText())
    }

    /** The last copy is what is read: each copy took the place of the one before it. */
    @Test
    fun the_last_copy_is_what_is_read() = runComposeUiTest {
        val pantrix = pantrixClipboardOn(RecordingClipboard())
        pantrix.copyText("first")
        pantrix.copyText(CLIP_TEXT)
        assertEquals(CLIP_TEXT, pantrix.readText())
    }

    @Test
    fun a_clipboard_that_holds_nothing_reads_as_no_text() = runComposeUiTest {
        assertNull(pantrixClipboardOn(RecordingClipboard()).readText())
    }

    /** Where there is no clipboard to read from, it is not asked. */
    @Test
    fun with_no_clipboard_to_read_from_no_text_is_read_and_the_clipboard_is_never_asked() = runComposeUiTest {
        val clipboard = RecordingClipboard()
        clipboard.entries += ClipEntry(ClipData.newPlainText(CLIP_LABEL, CLIP_TEXT))
        assertNull(pantrixClipboardOn(clipboard, ClipboardTraits(readable = false)).readText())
        assertEquals(0, clipboard.calls)
    }

    /** A read the system refused reads as no text. */
    @Test
    fun a_clipboard_that_refuses_the_read_reads_as_no_text() = runComposeUiTest {
        val refusing = object : Clipboard {
            override suspend fun getClipEntry(): ClipEntry? = throw IllegalStateException(REFUSED)

            override suspend fun setClipEntry(clipEntry: ClipEntry?) = Unit
        }
        assertNull(pantrixClipboardOn(refusing).readText())
    }

    @Test
    fun a_clipboard_is_read_from_unless_its_traits_say_otherwise() {
        assertTrue(ClipboardTraits().readable)
    }

    private companion object {
        const val REFUSED = "Permission Denial: reading the clipboard"
    }
}
