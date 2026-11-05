package com.pantrixui.android.foundation.files

import android.net.Uri
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/** A file made in memory: its name, its size, its type by its name, and its bytes, which nothing outside changes. */
@RunWith(RobolectricTestRunner::class)
class PantrixFileTest {
    @Test
    fun a_file_made_in_memory_has_its_name_size_and_type() {
        val file = PantrixFile("Report.pdf", ByteArray(3))
        assertEquals("Report.pdf", file.name)
        assertEquals(3L, file.size)
        assertEquals("application/pdf", file.mimeType)
        assertEquals(OCTET_STREAM, PantrixFile("notes", ByteArray(0)).mimeType)
        assertEquals("text/x-own", PantrixFile("notes", ByteArray(0), mimeType = "text/x-own").mimeType)
        assertEquals(0L, PantrixFile("empty.txt", ByteArray(0)).size)
    }

    /** What is read is what was given, and neither the array given nor one read changes the file. */
    @Test
    fun a_file_made_in_memory_reads_what_it_was_given_and_nothing_changes_it() = runTest {
        val given = byteArrayOf(1, 2, 3)
        val file = PantrixFile("a.bin", given)
        given[0] = 9
        val read = file.readBytes()
        assertContentEquals(byteArrayOf(1, 2, 3), read)
        read[1] = 9
        assertContentEquals(byteArrayOf(1, 2, 3), file.readBytes())
    }

    /** A file is not a value: two of one name and one size are two files. It says what it is, never what it holds. */
    @Test
    fun a_file_is_itself_and_says_its_name_size_and_type() {
        val one = PantrixFile("a.txt", byteArrayOf(1))
        assertNotEquals(one, PantrixFile("a.txt", byteArrayOf(1)))
        assertEquals(one, one)
        assertEquals("PantrixFile(name=a.txt, size=1, mimeType=text/plain)", one.toString())
        assertFalse(one.toString().contains("[1]"))
        assertTrue(PantrixFileType.Text.accepts(one))
    }

    /** A file read through its address: its name, its type by its extension where the provider says none, its bytes. */
    @Test
    fun a_file_is_read_through_its_content_address() {
        val disk = fileOf("Report.pdf", byteArrayOf(1, 2, 3))
        val uri = Uri.fromFile(disk)
        val file = pantrixFileOf(RuntimeEnvironment.getApplication().contentResolver, uri)
        assertEquals("Report.pdf", file.name)
        assertEquals("application/pdf", file.mimeType)
        assertContentEquals(byteArrayOf(1, 2, 3), runBlocking { file.readBytes() })
        assertSame(uri, file.uri)
        assertNull(PantrixFile("a.txt", ByteArray(0)).uri)
    }

    private val folder: File = Files.createTempDirectory("pantrix-file").toFile()

    @After
    fun takeTheFolderAway() {
        folder.deleteRecursively()
    }

    private fun fileOf(
        name: String,
        bytes: ByteArray
    ): File = File(folder, name).apply { writeBytes(bytes) }
}
