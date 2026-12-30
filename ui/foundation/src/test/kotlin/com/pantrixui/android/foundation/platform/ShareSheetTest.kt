package com.pantrixui.android.foundation.platform

import android.content.Intent
import android.net.Uri
import android.os.Looper
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import com.pantrixui.android.foundation.files.FileContent
import com.pantrixui.android.foundation.files.PantrixFile
import com.pantrixui.android.foundation.files.pantrixFileOf
import kotlinx.coroutines.runBlocking
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.io.FileNotFoundException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * A screen's sheet for sending a text is the one [LocalShareSheet] gives, or none where it gives none; by default
 * Android's chooser over `Intent.ACTION_SEND`, started from the activity the screen is in. Robolectric keeps what an
 * activity starts. The chooser tells the app nothing of what its reader chose, so the answer is that it was shown.
 *
 * A file goes with it by its address in the library's own provider, which the test reads as the app the reader chose
 * would.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ShareSheetTest {
    /** The sheet given is the one a screen remembers, and a sheet of none is none: a platform without one. */
    @Test
    fun the_sheet_given_is_the_one_a_screen_remembers() = runComposeUiTest {
        val sent = mutableListOf<String>()
        val given = ShareSheet { text, _, onResult ->
            sent += text
            onResult(ShareResult.Shared)
        }
        var remembered: ShareSheet? = null
        var none: ShareSheet? = given
        setContent {
            CompositionLocalProvider(LocalShareSheet provides given) { remembered = rememberShareSheet() }
            CompositionLocalProvider(LocalShareSheet provides null) { none = rememberShareSheet() }
        }
        waitForIdle()
        assertSame(given, remembered)
        assertNull(none)
        val results = mutableListOf<ShareResult>()
        remembered?.share("A link", title = null) { results += it }
        assertEquals(listOf("A link"), sent)
        assertEquals(listOf(ShareResult.Shared), results)
    }

    /** The chooser is started with the text as plain text, its title as the subject and as the chooser's heading. */
    @Test
    fun the_chooser_is_started_with_the_text_and_its_title() = runComposeUiTest {
        var sheet: ShareSheet? = null
        lateinit var activity: ComponentActivity
        setContent {
            sheet = rememberShareSheet()
            activity = LocalView.current.context.activity() as ComponentActivity
        }
        val results = mutableListOf<ShareResult>()
        runOnIdle { checkNotNull(sheet).share(LINK, "Orders") { results += it } }
        val chooser = checkNotNull(shadowOf(activity).nextStartedActivity)
        assertEquals(Intent.ACTION_CHOOSER, chooser.action)
        assertEquals("Orders", chooser.getCharSequenceExtra(Intent.EXTRA_TITLE)?.toString())
        val send = checkNotNull(chooser.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java))
        assertEquals(Intent.ACTION_SEND, send.action)
        assertEquals("text/plain", send.type)
        assertEquals(LINK, send.getStringExtra(Intent.EXTRA_TEXT))
        assertEquals("Orders", send.getStringExtra(Intent.EXTRA_SUBJECT))
        assertEquals(listOf(ShareResult.Started), results)
    }

    /** A text with no title is sent with no subject. */
    @Test
    fun a_text_with_no_title_has_no_subject() = runComposeUiTest {
        var sheet: ShareSheet? = null
        lateinit var activity: ComponentActivity
        setContent {
            sheet = rememberShareSheet()
            activity = LocalView.current.context.activity() as ComponentActivity
        }
        runOnIdle { checkNotNull(sheet).share(LINK, null) {} }
        val chooser = checkNotNull(shadowOf(activity).nextStartedActivity)
        val send = checkNotNull(chooser.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java))
        assertEquals(false, send.hasExtra(Intent.EXTRA_SUBJECT))
    }

    /** A sheet made of a function sends texts alone: it says so, and a file given to it all the same is not sent. */
    @Test
    fun a_sheet_made_of_a_function_takes_no_files() {
        val sheet = ShareSheet { _, _, onResult -> onResult(ShareResult.Shared) }
        assertFalse(sheet.takesFiles)
        val results = mutableListOf<ShareResult>()
        sheet.share(listOf(CARD)) { results += it }
        assertEquals(listOf(ShareResult.Failed), results)
        assertFailsWith<IllegalArgumentException> { sheet.share(emptyList()) {} }
    }

    /** One file is lent with the text beside it: its bytes, its name and its size are read at its address. */
    @Test
    fun a_picture_is_lent_with_the_text_beside_it() = runComposeUiTest {
        val (activity, send) = chosenFor { _, onResult ->
            share(listOf(CARD), text = LINK, title = "Today", onResult = onResult)
        }
        assertEquals(Intent.ACTION_SEND, send.action)
        assertEquals("image/png", send.type)
        assertEquals(LINK, send.getStringExtra(Intent.EXTRA_TEXT))
        assertEquals("Today", send.getStringExtra(Intent.EXTRA_SUBJECT))
        val lent = checkNotNull(send.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java))
        assertEquals("${activity.packageName}.com.pantrixui.android.shared", lent.authority)
        assertEquals("card.png", lent.lastPathSegment)
        assertEquals(listOf(lent), send.clip(), "what the clip lets the chosen app read")
        assertTrue(send.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0, "and read alone")
        assertEquals(0, send.flags and Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        assertEquals(BYTES.toList(), activity.read(lent))
        checkNotNull(activity.contentResolver.query(lent, null, null, null, null)).use { row ->
            row.moveToFirst()
            assertEquals("card.png", row.getString(row.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME)))
            assertEquals(BYTES.size.toLong(), row.getLong(row.getColumnIndexOrThrow(OpenableColumns.SIZE)))
        }
    }

    /**
     * Several files go as several, under a type that says all of them, each at an address of its own: two of one name
     * keep their own bytes. A name with folders in it leads nowhere else.
     */
    @Test
    fun several_files_are_lent_each_at_an_address_of_its_own() = runComposeUiTest {
        val files = listOf(CARD, PantrixFile("card.png", byteArrayOf(9)), PantrixFile("../../note.txt", byteArrayOf(7)))
        val (activity, send) = chosenFor { _, onResult -> share(files, onResult = onResult) }
        assertEquals(Intent.ACTION_SEND_MULTIPLE, send.action)
        assertEquals("*/*", send.type)
        assertFalse(send.hasExtra(Intent.EXTRA_TEXT) || send.hasExtra(Intent.EXTRA_SUBJECT))
        val lent = checkNotNull(send.getParcelableArrayListExtra(Intent.EXTRA_STREAM, Uri::class.java))
        assertEquals(listOf("card.png", "card.png", "note.txt"), lent.map { it.lastPathSegment })
        assertEquals(listOf(BYTES.toList(), listOf<Byte>(9), listOf<Byte>(7)), lent.map { activity.read(it) })
        assertEquals(lent.toList(), send.clip())
        val copies = File(activity.cacheDir, SharedFiles.FOLDER)
        assertEquals(3, copies.walk().count { it.isFile }, "every copy is in the folder the provider lends from")
    }

    /** A file the reader picked is copied from its provider, and lent under the name the provider gives it. */
    @Test
    fun a_file_of_another_provider_is_lent_as_a_copy() = runComposeUiTest {
        val picked = Uri.parse("content://photos/7")
        val (activity, send) = chosenFor { screen, onResult ->
            shadowOf(screen.contentResolver).registerInputStream(picked, BYTES.inputStream())
            share(listOf(pantrixFileOf(screen.contentResolver, picked)), onResult = onResult)
        }
        val lent = checkNotNull(send.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java))
        assertEquals(BYTES.toList(), activity.read(lent))
    }

    /** A file that cannot be read any more brings no chooser up, and the screen is told so. */
    @Test
    fun a_file_that_cannot_be_read_is_not_sent() = runComposeUiTest {
        lateinit var activity: ComponentActivity
        val results = mutableListOf<ShareResult>()
        shareFrom(results) { screen, onResult ->
            activity = screen
            val gone = object : FileContent {
                override suspend fun read(): ByteArray = throw FileNotFoundException("gone")
            }
            share(listOf(PantrixFile("gone.png", null, "image/png", gone)), onResult = onResult)
        }
        assertEquals(listOf(ShareResult.Failed), results)
        assertNull(shadowOf(activity).nextStartedActivity)
    }

    /** The type that is said of several files is theirs where they agree, their kind where that does, or any. */
    @Test
    fun the_type_of_several_files_is_what_they_have_in_common() {
        assertEquals("image/png", typeOfAll(listOf("image/png", "image/png")))
        assertEquals("image/*", typeOfAll(listOf("image/png", "image/jpeg")))
        assertEquals("*/*", typeOfAll(listOf("image/png", "text/plain")))
    }

    /** A copy more than a day old is taken away by the next share, and one of today is kept for the app that has it. */
    @Test
    fun a_copy_is_kept_for_a_day() = runComposeUiTest {
        val (activity) = chosenFor { _, onResult -> share(listOf(CARD), onResult = onResult) }
        val copies = File(activity.cacheDir, SharedFiles.FOLDER)
        val old = checkNotNull(copies.listFiles()).single()
        old.setLastModified(System.currentTimeMillis() - SharedFiles.KEPT.inWholeMilliseconds - 1000)
        val young = File(copies, "young").apply { mkdirs() }
        runBlocking { SharedFiles(activity).lend(listOf(CARD)) }
        assertFalse(old.exists(), "a day old")
        assertTrue(young.exists(), "of today")
        assertEquals(2, checkNotNull(copies.listFiles()).size)
    }

    /** What the chooser is to send after [share], and the activity it was started from. */
    private fun ComposeUiTest.chosenFor(
        share: ShareSheet.(screen: ComponentActivity, onResult: (ShareResult) -> Unit) -> Unit
    ): Pair<ComponentActivity, Intent> {
        val results = mutableListOf<ShareResult>()
        val activity = shareFrom(results, share)
        assertEquals(listOf(ShareResult.Started), results)
        val chooser = checkNotNull(shadowOf(activity).nextStartedActivity)
        assertEquals(Intent.ACTION_CHOOSER, chooser.action)
        return activity to checkNotNull(chooser.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java))
    }

    /** Has a screen's own sheet do [share], and waits for its answer, which goes to [results]. */
    private fun ComposeUiTest.shareFrom(
        results: MutableList<ShareResult>,
        share: ShareSheet.(screen: ComponentActivity, onResult: (ShareResult) -> Unit) -> Unit
    ): ComponentActivity {
        var sheet: ShareSheet? = null
        lateinit var activity: ComponentActivity
        setContent {
            sheet = rememberShareSheet()
            activity = LocalView.current.context.activity() as ComponentActivity
        }
        runOnIdle {
            // Android attaches a provider as the app starts, and Robolectric when it is first asked for.
            activity.contentResolver.acquireContentProviderClient(activity.packageName + SharedFiles.AUTHORITY)
            val own = checkNotNull(sheet)
            assertTrue(own.takesFiles)
            own.share(activity) { results += it }
        }
        // The files are copied off the main thread, and Robolectric's goes on with what follows only when it is told.
        waitUntil(timeoutMillis = 10_000) {
            shadowOf(Looper.getMainLooper()).idle()
            results.isNotEmpty()
        }
        return activity
    }
}

/** What another app reads at [address]. */
private fun ComponentActivity.read(address: Uri): List<Byte>? =
    contentResolver.openInputStream(address)?.use { it.readBytes().toList() }

/** The addresses this intent's clip lets the app that is chosen read. */
private fun Intent.clip(): List<Uri> = clipData?.let { clip ->
    (0 until clip.itemCount).map { clip.getItemAt(it).uri }
}.orEmpty()

private val BYTES = byteArrayOf(1, 2, 3, 4)

private val CARD = PantrixFile("card.png", BYTES)

private const val LINK = "https://formatico.pantrixui.com/s/2f9"
