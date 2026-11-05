package com.pantrixui.android.foundation.files

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import com.pantrixui.android.foundation.platform.activity
import org.junit.After
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame

/**
 * A file is saved through the system's window for a new document, opened through the activity's results: told the
 * file's type and offered its name, it answers with the place the user chose, and the file is written there.
 * Robolectric keeps what an activity starts, and hands it the answer the system would. A screen can be given a saver
 * in the place of the system's.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class FileSaverTest {
    private val folder: File = Files.createTempDirectory("saved").toFile()

    /** Where a saver is given, the screen's saver is that one, and what it answers reaches the screen. */
    @Test
    fun the_saver_a_screen_is_given_is_the_one_it_uses() = runComposeUiTest {
        val kept = mutableListOf<PantrixFile>()
        val given = FileSaver { file, onResult ->
            kept += file
            onResult(FileSaveResult.Saved)
        }
        var used: FileSaver? = null
        setContent {
            CompositionLocalProvider(LocalFileSaver provides given) { used = rememberFileSaver() }
        }
        waitForIdle()
        assertSame(given, used)
        val results = mutableListOf<FileSaveResult>()
        used?.save(PantrixFile("Theme.kt", byteArrayOf(1))) { results += it }
        assertEquals(listOf("Theme.kt"), kept.map { it.name })
        assertEquals(listOf(FileSaveResult.Saved), results)
    }

    /** A screen given no saver has the system's. */
    @Test
    fun a_screen_given_no_saver_has_the_system_s() = runComposeUiTest {
        var given: FileSaver? = FileSaver { _, _ -> }
        var used: FileSaver? = null
        setContent {
            given = LocalFileSaver.current
            used = rememberFileSaver()
        }
        waitForIdle()
        assertNull(given)
        assertNotNull(used)
    }

    /** The window is asked for a document of the file's type under its name, and the file is written where it says. */
    @Test
    fun the_file_is_written_to_the_place_the_window_gives() = runComposeUiTest {
        lateinit var saver: FileSaver
        lateinit var activity: ComponentActivity
        setContent {
            saver = rememberFileSaver()
            activity = LocalView.current.context.activity() as ComponentActivity
        }
        val results = mutableListOf<FileSaveResult>()
        val theme = PantrixFile("Theme.kt", "object Theme".encodeToByteArray(), "text/plain")
        runOnIdle { saver.save(theme) { results += it } }
        val started = checkNotNull(shadowOf(activity).nextStartedActivityForResult)
        assertEquals(Intent.ACTION_CREATE_DOCUMENT, started.intent.action)
        assertEquals("text/plain", started.intent.type)
        assertEquals("Theme.kt", started.intent.getStringExtra(Intent.EXTRA_TITLE))
        assertEquals(setOf(Intent.CATEGORY_OPENABLE), started.intent.categories)
        val place = File(folder, "Chosen.kt")
        val answer = Intent().setData(Uri.fromFile(place))
        runOnIdle { shadowOf(activity).receiveResult(started.intent, Activity.RESULT_OK, answer) }
        waitUntil { results.isNotEmpty() }
        assertEquals(listOf(FileSaveResult.Saved), results)
        assertContentEquals("object Theme".encodeToByteArray(), place.readBytes())
    }

    /** A window closed without a place writes nothing and says so. */
    @Test
    fun a_window_closed_without_a_place_is_cancelled() = runComposeUiTest {
        lateinit var saver: FileSaver
        lateinit var activity: ComponentActivity
        setContent {
            saver = rememberFileSaver()
            activity = LocalView.current.context.activity() as ComponentActivity
        }
        val results = mutableListOf<FileSaveResult>()
        runOnIdle { saver.save(PantrixFile("a.txt", byteArrayOf(1))) { results += it } }
        val started = checkNotNull(shadowOf(activity).nextStartedActivityForResult)
        runOnIdle { shadowOf(activity).receiveResult(started.intent, Activity.RESULT_CANCELED, null) }
        runOnIdle { assertEquals(listOf(FileSaveResult.Cancelled), results) }
    }

    /** A place the provider cannot write to fails, and says so. */
    @Test
    fun a_place_that_cannot_be_written_fails() = runComposeUiTest {
        lateinit var saver: FileSaver
        lateinit var activity: ComponentActivity
        setContent {
            saver = rememberFileSaver()
            activity = LocalView.current.context.activity() as ComponentActivity
        }
        val results = mutableListOf<FileSaveResult>()
        runOnIdle { saver.save(PantrixFile("a.txt", byteArrayOf(1))) { results += it } }
        val started = checkNotNull(shadowOf(activity).nextStartedActivityForResult)
        val nowhere = Intent().setData(Uri.fromFile(File(folder, "no such folder/a.txt")))
        runOnIdle { shadowOf(activity).receiveResult(started.intent, Activity.RESULT_OK, nowhere) }
        waitUntil { results.isNotEmpty() }
        assertEquals(listOf(FileSaveResult.Failed), results)
    }

    /** A saver given to the screen is the one it uses: the system's window is not asked for. */
    @Test
    fun a_saver_given_to_the_screen_stands_in_for_the_system_s() = runComposeUiTest {
        val kept = mutableListOf<PantrixFile>()
        val given = FileSaver { file, onResult ->
            kept += file
            onResult(FileSaveResult.Saved)
        }
        lateinit var saver: FileSaver
        lateinit var activity: ComponentActivity
        setContent {
            CompositionLocalProvider(LocalFileSaver provides given) { saver = rememberFileSaver() }
            activity = LocalView.current.context.activity() as ComponentActivity
        }
        runOnIdle { saver.save(PantrixFile("a.txt", byteArrayOf(1))) {} }
        assertSame(given, saver)
        assertNull(shadowOf(activity).nextStartedActivityForResult)
        assertEquals(listOf("a.txt"), kept.map { it.name })
    }

    @After
    fun takeTheFolderAway() {
        folder.deleteRecursively()
    }
}
