package com.pantrixui.android.testing

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.files.FilePickRequest
import com.pantrixui.android.foundation.files.FileSaveResult
import com.pantrixui.android.foundation.files.PantrixFile
import com.pantrixui.android.foundation.files.PantrixFileType
import com.pantrixui.android.foundation.platform.ClipboardTraits
import com.pantrixui.android.foundation.platform.HapticType
import com.pantrixui.android.foundation.platform.PantrixClipboard
import com.pantrixui.android.foundation.platform.ShareResult
import com.pantrixui.android.foundation.platform.rememberPantrixClipboard
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

/** The services a test gives a screen in the place of the device's: what each keeps and how each answers. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class TestDoublesTest {
    /** Analytics keep each event in order, by component as well, and a list read once is not changed by later ones. */
    @Test
    fun analytics_keep_each_event_in_order() {
        val analytics = RecordingAnalytics()
        val press = PantrixUiEvent("Button", "click", "Button_save", null)
        val open = PantrixUiEvent("Select", "open", "Select_size", null)
        analytics.track(press)
        val first = analytics.events
        analytics.track(open)
        assertEquals(listOf(press), first)
        assertEquals(listOf(press, open), analytics.events)
        assertEquals(listOf(open), analytics.eventsOf("Select"))
        analytics.clear()
        assertEquals(emptyList(), analytics.events)
    }

    /** Haptics keep each feedback in order, and play none. */
    @Test
    fun haptics_keep_each_feedback_in_order() {
        val haptics = RecordingHaptics()
        haptics.perform(HapticType.entries.first())
        haptics.perform(HapticType.entries.last())
        assertEquals(listOf(HapticType.entries.first(), HapticType.entries.last()), haptics.played)
        haptics.clear()
        assertEquals(emptyList(), haptics.played)
    }

    /**
     * A picker answers with the files of the kinds a pick shows, one where it takes one, and not at all where none of
     * them is of those kinds; it keeps what each pick asked for.
     */
    @Test
    fun a_picker_answers_as_a_user_would() {
        val offer = PantrixFile("offer.pdf", ByteArray(3))
        val terms = PantrixFile("terms.pdf", ByteArray(2))
        val photo = PantrixFile("photo.png", ByteArray(1))
        val picker = TestFilePicker(listOf(offer, photo, terms))
        val answers = mutableListOf<List<String>>()
        val pdfs = FilePickRequest(accept = listOf(PantrixFileType.Pdf), multiple = true)
        val onePdf = FilePickRequest(accept = listOf(PantrixFileType.Pdf))
        val text = FilePickRequest(accept = listOf(PantrixFileType.Text))
        picker.pick(pdfs) { files -> answers += files.map { it.name } }
        picker.pick(onePdf) { files -> answers += files.map { it.name } }
        picker.pick(text) { files -> answers += files.map { it.name } }
        assertEquals(listOf(listOf("offer.pdf", "terms.pdf"), listOf("offer.pdf")), answers)
        assertEquals(listOf(pdfs, onePdf, text), picker.requests)
        picker.files = emptyList()
        picker.pick(FilePickRequest()) { answers += listOf("anything") }
        assertEquals(2, answers.size, "a picker of no files does not answer")
    }

    /** A saver keeps every file it is given, in order, and answers what the test tells it to. */
    @Test
    fun a_saver_keeps_what_it_is_given_and_answers_what_it_is_told() {
        val saver = TestFileSaver()
        val answers = mutableListOf<FileSaveResult>()
        saver.save(PantrixFile("Theme.kt", byteArrayOf(1))) { answers += it }
        saver.result = FileSaveResult.Cancelled
        saver.save(PantrixFile("notes.txt", byteArrayOf(2))) { answers += it }
        assertEquals(listOf("Theme.kt", "notes.txt"), saver.files.map { it.name })
        assertEquals(listOf(FileSaveResult.Saved, FileSaveResult.Cancelled), answers)
    }

    /** A share sheet keeps every text it is given with its title, in order, and answers what the test tells it to. */
    @Test
    fun a_share_sheet_keeps_what_it_is_given_and_answers_what_it_is_told() {
        val sheet = TestShareSheet()
        val answers = mutableListOf<ShareResult>()
        sheet.share("A link", "Orders") { answers += it }
        sheet.result = ShareResult.Cancelled
        sheet.share("Another", null) { answers += it }
        assertEquals(listOf(SharedText("A link", "Orders"), SharedText("Another")), sheet.shared)
        assertEquals(listOf(ShareResult.Shared, ShareResult.Cancelled), answers)
    }

    /** A share sheet keeps the files of each share with their text and title, and one that takes none says so. */
    @Test
    fun a_share_sheet_keeps_the_files_it_is_given_or_takes_none() {
        val card = PantrixFile("card.png", byteArrayOf(1, 2, 3))
        val sheet = TestShareSheet(ShareResult.Cancelled)
        val answers = mutableListOf<ShareResult>()
        sheet.share(listOf(card), text = "I solved it", title = "Today") { answers += it }
        sheet.share(listOf(card)) { answers += it }
        assertEquals(listOf("I solved it" to "Today", null to null), sheet.sharedFiles.map { it.text to it.title })
        assertEquals(listOf(listOf(card), listOf(card)), sheet.sharedFiles.map { it.files })
        assertEquals("SharedFiles(files=[$card], text=I solved it, title=Today)", "${sheet.sharedFiles.first()}")
        assertEquals(emptyList(), sheet.shared, "files are kept apart from texts")
        val none = TestShareSheet(takesFiles = false)
        none.share(listOf(card)) { answers += it }
        assertEquals(emptyList(), none.sharedFiles)
        assertEquals(listOf(ShareResult.Cancelled, ShareResult.Cancelled, ShareResult.Failed), answers)
        assertFailsWith<IllegalArgumentException> { sheet.share(emptyList()) {} }
    }

    /** A clock shows what it is set to, moves only when it is moved, and keeps its offset. */
    @Test
    fun a_clock_moves_only_when_it_is_moved() {
        val clock = TestClock(Instant.parse("2026-10-17T21:59:00Z")) { 3.hours }
        assertEquals(Instant.parse("2026-10-17T21:59:00Z"), clock.now())
        clock.advanceBy(2.minutes)
        assertEquals(Instant.parse("2026-10-17T22:01:00Z"), clock.now())
        clock.advanceBy((-1).minutes)
        assertEquals(Instant.parse("2026-10-17T22:00:00Z"), clock.now)
        clock.now = Instant.parse("2026-01-01T00:00:00Z")
        assertEquals(Instant.parse("2026-01-01T00:00:00Z"), clock.now())
        assertEquals(3.hours, clock.utcOffset(clock.now()))
        assertEquals(0.hours, TestClock(clock.now()).utcOffset(clock.now()), "a clock of UTC by default")
    }

    /**
     * A clipboard keeps each copy in order and reads its plain text as Android does: line breaks, letters beyond
     * ASCII and emoji whole. Cleared, it holds nothing.
     */
    @Test
    fun a_clipboard_keeps_each_copy_and_reads_it_as_android_does() = runComposeUiTest {
        val clipboard = TestClipboard()
        lateinit var copier: PantrixClipboard
        setContent { PantrixTestTheme(clipboard = clipboard) { copier = rememberPantrixClipboard() } }
        waitForIdle()
        assertNull(clipboard.text())
        assertTrue(copier.copyText("first", label = "Code"))
        assertTrue(copier.copyText(HARD_TO_CARRY))
        assertEquals(listOf("first", HARD_TO_CARRY), clipboard.texts())
        assertEquals(HARD_TO_CARRY, clipboard.text())
        assertEquals(2, clipboard.entries.size)
        clipboard.clear()
        assertNull(clipboard.text())
        assertEquals(emptyList(), clipboard.entries)
    }

    /** A clipboard of a page with none to write to: the screen is told so, and its copy is answered "not copied". */
    @Test
    fun a_clipboard_that_cannot_be_written_to_takes_nothing() = runComposeUiTest {
        val clipboard = TestClipboard(ClipboardTraits(writable = false))
        lateinit var copier: PantrixClipboard
        setContent { PantrixTestTheme(clipboard = clipboard) { copier = rememberPantrixClipboard() } }
        waitForIdle()
        assertFalse(copier.copyText("lost"))
        assertEquals(emptyList(), clipboard.texts())
    }

    /** A text put on the clipboard, as another app would copy it, is what the screen reads; cleared, it reads none. */
    @Test
    fun a_text_put_on_the_clipboard_is_what_the_screen_reads() = runComposeUiTest {
        val clipboard = TestClipboard()
        lateinit var reader: PantrixClipboard
        setContent { PantrixTestTheme(clipboard = clipboard) { reader = rememberPantrixClipboard() } }
        waitForIdle()
        assertNull(reader.readText())
        clipboard.putText(HARD_TO_CARRY)
        assertEquals(HARD_TO_CARRY, reader.readText())
        assertEquals(HARD_TO_CARRY, clipboard.text())
        clipboard.clear()
        assertNull(reader.readText())
    }

    private companion object {
        /**
         * A text that is easy to lose a part of on the way: line breaks of both kinds and a tab, letters beyond ASCII,
         * an emoji that is two code units long, and one made of two joined by a joiner nobody sees.
         */
        const val HARD_TO_CARRY =
            "first line\nsecond line\r\n\tZürich, İzmir, Αθήνα 😀 👩‍💻"
    }

    /** A copy is Android's `ClipData`, with the label it was given, and its text is read as Android pastes it. */
    @Test
    fun a_copy_is_android_s_clip_with_its_label() = runComposeUiTest {
        val clipboard = TestClipboard(ClipboardTraits(announcedBySystem = true))
        lateinit var copier: PantrixClipboard
        setContent { PantrixTestTheme(clipboard = clipboard) { copier = rememberPantrixClipboard() } }
        waitForIdle()
        assertTrue(copier.traits.announcedBySystem)
        assertTrue(copier.copyText("https://example.com/invite/42", label = "Link"))
        val clip = checkNotNull(clipboard.entries.single()).clipData
        assertEquals("Link", clip.description.label)
        assertEquals("https://example.com/invite/42", clipboard.text())
    }
}
