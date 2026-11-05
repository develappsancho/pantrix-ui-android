package com.pantrixui.android.foundation.platform

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.os.Build
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.nativeClipboardManager
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNotSame
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * The clipboard for plain text: what a copy answers, which clipboard and which traits a remembered one goes by, and
 * what reaches the system.
 *
 * The clipboard is mostly a test's own ([RecordingClipboard]), given the way a test of an app gives one: through
 * `LocalClipboard`. What reaches the system is read from Compose's own clipboard, over the system's: Robolectric keeps
 * that one in the test's memory, and nothing of this machine's is written over. A copied text is read back there the
 * way Android reads one: the first item of the system's primary clip, under its description.
 *
 * From Android 13 on the system shows a copy in a preview of its own. No test here sees that preview; what is held is
 * that the traits say so from that version on, each asked on a runtime of its own.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class PantrixClipboardTest {
    @Test
    fun a_copy_puts_one_entry_on_the_clipboard_and_answers_true() = runComposeUiTest {
        val clipboard = RecordingClipboard()
        val copied = pantrixClipboardOn(clipboard).copyText(CLIP_TEXT, label = CLIP_LABEL)
        assertTrue(copied)
        assertEquals(1, clipboard.entries.size)
        assertNotNull(clipboard.entries.single(), "the clipboard was emptied, not written")
    }

    /** A copy takes the place of the one before it: each is a write of its own, and the last is what is there. */
    @Test
    fun each_copy_is_a_write_of_its_own() = runComposeUiTest {
        val clipboard = RecordingClipboard()
        val pantrix = pantrixClipboardOn(clipboard)
        assertTrue(pantrix.copyText(CLIP_TEXT))
        assertTrue(pantrix.copyText(CLIP_TEXT_HARD_TO_CARRY))
        assertEquals(2, clipboard.entries.size)
        assertNotSame(clipboard.entries.first(), clipboard.entries.last())
    }

    /** Traits that say there is no clipboard to write to are answered "not copied", and the clipboard is left alone. */
    @Test
    fun with_no_clipboard_to_write_to_the_answer_is_false_and_the_clipboard_is_never_touched() = runComposeUiTest {
        val clipboard = RecordingClipboard()
        val copied = pantrixClipboardOn(clipboard, ClipboardTraits(writable = false)).copyText(CLIP_TEXT)
        assertFalse(copied)
        assertEquals(0, clipboard.calls)
    }

    /** Whatever a clipboard throws for a write it refuses, an `Error` as well, is "not copied" to the caller. */
    @Test
    fun a_clipboard_that_throws_is_answered_false_whatever_it_throws() = runComposeUiTest {
        var thrown: Throwable = IllegalStateException("The clipboard is held by another application")
        val clipboard = RecordingClipboard(write = { throw thrown })
        val pantrix = pantrixClipboardOn(clipboard)
        assertFalse(pantrix.copyText(CLIP_TEXT))

        thrown = Error("Permission Denial: writing the clipboard")
        assertFalse(pantrix.copyText(CLIP_TEXT))
        assertEquals(2, clipboard.calls, "each copy was to reach the clipboard")
        assertEquals(emptyList(), clipboard.entries)
    }

    /**
     * A copy waits for the system, and whoever asked may be gone before it answers: a screen that was left, with
     * its scope. The copy is cancelled with the scope then. Answered "not copied" instead, it would go on in a
     * coroutine that is over, to a snackbar nobody is there for.
     */
    @Test
    fun a_copy_whose_coroutine_is_cancelled_is_cancelled_and_answers_nothing() = runComposeUiTest {
        val clipboard = RecordingClipboard(write = { awaitCancellation() })
        val pantrix = pantrixClipboardOn(clipboard)
        var answer: Boolean? = null
        coroutineScope {
            val copy = launch(start = CoroutineStart.UNDISPATCHED) { answer = pantrix.copyText(CLIP_TEXT) }
            assertEquals(1, clipboard.calls, "the copy was to be waiting on the clipboard")
            copy.cancelAndJoin()
            assertTrue(copy.isCancelled)
        }
        assertNull(answer, "a cancelled copy was answered")
        assertEquals(emptyList(), clipboard.entries)
    }

    @Test
    fun a_remembered_clipboard_is_the_same_one_when_it_is_composed_again() = runComposeUiTest {
        val clipboard = RecordingClipboard()
        var turn by mutableStateOf(0)
        val composed = mutableListOf<Pair<Int, PantrixClipboard>>()
        setContent {
            CompositionLocalProvider(LocalClipboard provides clipboard) {
                composed += turn to rememberPantrixClipboard()
            }
        }
        waitForIdle()
        turn = 1
        waitForIdle()
        assertEquals(listOf(0, 1), composed.map { it.first }, "it was to be composed a second time")
        assertSame(composed.first().second, composed.last().second)
    }

    /** With no traits given, a remembered clipboard has the device's own, as they are when asked. */
    @Test
    fun a_remembered_clipboard_given_no_traits_has_the_device_s() = runComposeUiTest {
        val clipboard = RecordingClipboard()
        var traits: ClipboardTraits? = null
        setContent {
            CompositionLocalProvider(LocalClipboard provides clipboard) {
                traits = rememberPantrixClipboard().traits
            }
        }
        waitForIdle()
        assertEquals(currentClipboardTraits(), traits)
    }

    /**
     * The traits given are the ones it has and goes by. The ones given second are no device's own, so they can only
     * have come from `LocalClipboardTraits`; and the clipboard remembered under the first is not kept for them.
     */
    @Test
    fun other_traits_make_another_clipboard_which_goes_by_them() = runComposeUiTest {
        val clipboard = RecordingClipboard()
        val unlikeAnyDevice = ClipboardTraits(writable = false, announcedBySystem = true)
        var traits by mutableStateOf(ClipboardTraits())
        val remembered = mutableListOf<PantrixClipboard>()
        setContent {
            CompositionLocalProvider(
                LocalClipboard provides clipboard,
                LocalClipboardTraits provides traits
            ) {
                remembered += rememberPantrixClipboard()
            }
        }
        waitForIdle()
        traits = unlikeAnyDevice
        waitForIdle()

        assertNotSame(remembered.first(), remembered.last())
        assertEquals(ClipboardTraits(), remembered.first().traits)
        assertEquals(unlikeAnyDevice, remembered.last().traits)
        assertFalse(remembered.last().copyText(CLIP_TEXT), "a clipboard that cannot be written to was written to")
        assertEquals(0, clipboard.calls)
    }

    /** A clipboard remembered for one of Compose's must not go on writing to it when another is given. */
    @Test
    fun another_clipboard_of_compose_s_makes_another_one_which_writes_to_it() = runComposeUiTest {
        val first = RecordingClipboard()
        val second = RecordingClipboard()
        var given by mutableStateOf<Clipboard>(first)
        val remembered = mutableListOf<PantrixClipboard>()
        setContent {
            CompositionLocalProvider(LocalClipboard provides given) {
                remembered += rememberPantrixClipboard()
            }
        }
        waitForIdle()
        given = second
        waitForIdle()

        assertNotSame(remembered.first(), remembered.last())
        assertTrue(remembered.last().copyText(CLIP_TEXT))
        assertEquals(0, first.calls, "the copy went to the clipboard that was given before")
        assertEquals(1, second.entries.size)
    }

    @Test
    fun a_copied_text_is_the_first_item_of_the_system_s_clip_under_the_label_given() = runComposeUiTest {
        val clip = systemClipAfter { it.copyText(CLIP_TEXT, label = CLIP_LABEL) }
        assertEquals(1, clip.itemCount)
        assertEquals(CLIP_TEXT, clip.getItemAt(0).text.toString())
        assertEquals(CLIP_LABEL, clip.description.label.toString())
        assertEquals(1, clip.description.mimeTypeCount)
        assertEquals(ClipDescription.MIMETYPE_TEXT_PLAIN, clip.description.getMimeType(0))
    }

    @Test
    fun line_breaks_letters_beyond_ascii_and_emoji_arrive_whole() = runComposeUiTest {
        val clip = systemClipAfter { it.copyText(CLIP_TEXT_HARD_TO_CARRY, label = CLIP_LABEL) }
        assertEquals(CLIP_TEXT_HARD_TO_CARRY, clip.getItemAt(0).text.toString())
    }

    @Test
    fun a_copy_given_no_label_is_a_clip_with_an_empty_one() = runComposeUiTest {
        val clip = systemClipAfter { it.copyText(CLIP_TEXT) }
        assertEquals("", clip.description.label.toString())
        assertEquals(CLIP_TEXT, clip.getItemAt(0).text.toString())
    }

    /**
     * Android 13 is the first that shows what was copied: an app that says it too says it twice. The clipboard an
     * app remembers with nothing given has the traits of the version it runs on.
     */
    @Test
    fun on_android_14_a_remembered_clipboard_knows_the_system_shows_a_copy_itself() = runComposeUiTest {
        lateinit var clipboard: PantrixClipboard
        setContent { clipboard = rememberPantrixClipboard() }
        assertEquals(ClipboardTraits(writable = true, announcedBySystem = true), clipboard.traits)
    }

    @Test
    @Config(sdk = [Build.VERSION_CODES.TIRAMISU])
    fun from_android_13_on_the_system_shows_a_copy_itself() {
        assertEquals(Build.VERSION_CODES.TIRAMISU, Build.VERSION.SDK_INT)
        assertEquals(ClipboardTraits(writable = true, announcedBySystem = true), currentClipboardTraits())
    }

    /**
     * Before Android 13 the system says nothing, and it is the app's to say a text was copied. Android 7.0 is the
     * oldest the library runs on.
     */
    @Test
    @Config(sdk = [Build.VERSION_CODES.N])
    fun before_android_13_the_system_says_nothing_of_a_copy() {
        assertEquals(Build.VERSION_CODES.N, Build.VERSION.SDK_INT)
        assertEquals(ClipboardTraits(writable = true, announcedBySystem = false), currentClipboardTraits())
    }

    /**
     * Android 12L is the last level before 13, and the two tests around this one would not see the line drawn a
     * level too low. A runtime of 12L would be one more for Robolectric to fetch and start, and the answer is made
     * of the level's number alone: the number is written where Robolectric keeps it, a field it leaves writable, for
     * as long as the question is asked.
     */
    @Test
    @Config(sdk = [Build.VERSION_CODES.TIRAMISU])
    fun the_level_before_android_13_says_nothing_of_a_copy() {
        val runtime = Build.VERSION.SDK_INT
        ReflectionHelpers.setStaticField(Build.VERSION::class.java, "SDK_INT", Build.VERSION_CODES.S_V2)
        try {
            assertEquals(ClipboardTraits(writable = true, announcedBySystem = false), currentClipboardTraits())
        } finally {
            ReflectionHelpers.setStaticField(Build.VERSION::class.java, "SDK_INT", runtime)
        }
        assertEquals(Build.VERSION_CODES.TIRAMISU, Build.VERSION.SDK_INT, "the runtime's own level was to be put back")
    }

    /** What the system's clipboard holds after [copy], made through the clipboard an app remembers. */
    private suspend fun ComposeUiTest.systemClipAfter(copy: suspend (PantrixClipboard) -> Boolean): ClipData {
        lateinit var clipboard: PantrixClipboard
        lateinit var system: ClipboardManager
        setContent {
            system = LocalClipboard.current.nativeClipboardManager
            clipboard = rememberPantrixClipboard()
        }
        assertTrue(copy(clipboard), "the copy was answered false")
        return checkNotNull(system.primaryClip) { "the system's clipboard is empty" }
    }
}
