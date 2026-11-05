package com.pantrixui.android.foundation.files

import android.app.Activity
import android.content.ClipData
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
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
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * The pickers are the system's, opened through the activity's results and answered by it: its documents, or its
 * photo picker for pictures alone. Robolectric keeps what an activity starts, and hands it the answer the system
 * would. A screen can be given a picker in the place of the system's.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class FilePickerTest {
    /** Where a picker is given, the screen's picker is that one, and what it picks reaches the screen. */
    @Test
    fun the_picker_a_screen_is_given_is_the_one_it_opens() = runComposeUiTest {
        val report = PantrixFile("report.pdf", byteArrayOf(1, 2, 3))
        val given = FilePicker { _, onPicked -> onPicked(listOf(report)) }
        var opened: FilePicker? = null
        setContent {
            CompositionLocalProvider(LocalFilePicker provides given) { opened = rememberFilePicker() }
        }
        waitForIdle()
        assertSame(given, opened)
        val picked = mutableListOf<PantrixFile>()
        opened?.pick(FilePickRequest()) { picked += it }
        assertEquals(listOf("report.pdf"), picked.map { it.name })
    }

    /** A screen given no picker has the system's. */
    @Test
    fun a_screen_given_no_picker_has_the_system_s() = runComposeUiTest {
        var given: FilePicker? = FilePicker { _, _ -> }
        var opened: FilePicker? = null
        setContent {
            given = LocalFilePicker.current
            opened = rememberFilePicker()
        }
        waitForIdle()
        assertEquals(null, given)
        assertEquals(true, opened != null)
    }

    /** Documents of the kinds asked for, several of them: the system's documents, told the MIME types. */
    @Test
    fun the_picker_opens_the_system_s_documents_for_the_kinds_asked_for() = runComposeUiTest {
        lateinit var picker: FilePicker
        lateinit var activity: ComponentActivity
        setContent {
            picker = rememberFilePicker()
            activity = LocalView.current.context.activity() as ComponentActivity
        }
        val picked = mutableListOf<PantrixFile>()
        val request = FilePickRequest(listOf(PantrixFileType.Pdf, PantrixFileType.Images), multiple = true)
        runOnIdle { picker.pick(request) { picked += it } }
        val started = checkNotNull(shadowOf(activity).nextStartedActivityForResult)
        assertEquals(Intent.ACTION_OPEN_DOCUMENT, started.intent.action)
        val types = started.intent.getStringArrayExtra(Intent.EXTRA_MIME_TYPES)
        assertContentEquals(arrayOf("application/pdf", "image/*"), types)
        assertTrue(started.intent.getBooleanExtra(Intent.EXTRA_ALLOW_MULTIPLE, false))

        val first = fileOf("first.pdf", byteArrayOf(1))
        val second = fileOf("second.png", byteArrayOf(2, 2))
        val answer = Intent().apply {
            clipData = ClipData.newRawUri("", Uri.fromFile(first))
            clipData?.addItem(ClipData.Item(Uri.fromFile(second)))
        }
        runOnIdle { shadowOf(activity).receiveResult(started.intent, Activity.RESULT_OK, answer) }
        runOnIdle {
            assertEquals(listOf("first.pdf", "second.png"), picked.map { it.name })
            assertEquals(listOf("application/pdf", "image/png"), picked.map { it.mimeType })
        }
    }

    /** A picker given to the screen is the one it opens: the system's documents are not asked for. */
    @Test
    fun a_picker_given_to_the_screen_stands_in_for_the_system_s() = runComposeUiTest {
        val given = FilePicker { _, onPicked -> onPicked(listOf(PantrixFile("report.pdf", byteArrayOf(1)))) }
        lateinit var picker: FilePicker
        lateinit var activity: ComponentActivity
        setContent {
            CompositionLocalProvider(LocalFilePicker provides given) { picker = rememberFilePicker() }
            activity = LocalView.current.context.activity() as ComponentActivity
        }
        val picked = mutableListOf<PantrixFile>()
        runOnIdle { picker.pick(FilePickRequest()) { picked += it } }
        assertSame(given, picker)
        assertNull(shadowOf(activity).nextStartedActivityForResult)
        assertEquals(listOf("report.pdf"), picked.map { it.name })
    }

    /** One document: the system's documents, one at a time; and nothing chosen hands nothing over. */
    @Test
    fun one_document_is_asked_for_and_a_picker_closed_hands_nothing() = runComposeUiTest {
        lateinit var picker: FilePicker
        lateinit var activity: ComponentActivity
        setContent {
            picker = rememberFilePicker()
            activity = LocalView.current.context.activity() as ComponentActivity
        }
        var calls = 0
        runOnIdle { picker.pick(FilePickRequest()) { calls++ } }
        val started = checkNotNull(shadowOf(activity).nextStartedActivityForResult)
        assertEquals(Intent.ACTION_OPEN_DOCUMENT, started.intent.action)
        assertContentEquals(arrayOf("*/*"), started.intent.getStringArrayExtra(Intent.EXTRA_MIME_TYPES))
        assertFalse(started.intent.getBooleanExtra(Intent.EXTRA_ALLOW_MULTIPLE, false))
        runOnIdle { shadowOf(activity).receiveResult(started.intent, Activity.RESULT_CANCELED, null) }
        runOnIdle { assertEquals(0, calls) }
    }

    /** Pictures alone open the photo picker: every picture, or the one kind asked for. */
    @Test
    fun pictures_alone_open_the_photo_picker() = runComposeUiTest {
        lateinit var picker: FilePicker
        lateinit var activity: ComponentActivity
        setContent {
            picker = rememberFilePicker()
            activity = LocalView.current.context.activity() as ComponentActivity
        }
        var picked: List<PantrixFile> = emptyList()
        runOnIdle { picker.pick(FilePickRequest(listOf(PantrixFileType.Images))) { picked = it } }
        val one = checkNotNull(shadowOf(activity).nextStartedActivityForResult)
        assertEquals(MediaStore.ACTION_PICK_IMAGES, one.intent.action)
        assertEquals("image/*", one.intent.type)
        val photo = fileOf("photo.jpg", byteArrayOf(7))
        val chosen = Intent().setData(Uri.fromFile(photo))
        runOnIdle { shadowOf(activity).receiveResult(one.intent, Activity.RESULT_OK, chosen) }
        runOnIdle { assertEquals(listOf("photo.jpg"), picked.map { it.name }) }

        runOnIdle { picker.pick(FilePickRequest(listOf(PantrixFileType("image/png")), multiple = true)) {} }
        val several = checkNotNull(shadowOf(activity).nextStartedActivityForResult)
        assertEquals(MediaStore.ACTION_PICK_IMAGES, several.intent.action)
        assertEquals("image/png", several.intent.type)
        assertTrue(several.intent.hasExtra(MediaStore.EXTRA_PICK_IMAGES_MAX))
    }

    private val folder: File = Files.createTempDirectory("pantrix-files").toFile()

    @After
    fun takeTheFolderAway() {
        folder.deleteRecursively()
    }

    private fun fileOf(
        name: String,
        bytes: ByteArray
    ): File = File(folder, name).apply { writeBytes(bytes) }
}
