package com.pantrixui.android.components

import com.pantrixui.android.components.elements.filedrop.FileRejection
import com.pantrixui.android.components.elements.filedrop.RejectedFile
import com.pantrixui.android.components.elements.filedrop.screened
import com.pantrixui.android.foundation.files.FilePickRequest
import com.pantrixui.android.foundation.files.PantrixFile
import com.pantrixui.android.foundation.files.PantrixFileType
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

/** How a drop zone screens files, and what it says of one it did not take. */
@RunWith(RobolectricTestRunner::class)
class FileScreeningTest {
    /** Each file is screened in its order, for its kind first, then its size, then its number. */
    @Test
    fun a_file_is_screened_for_its_kind_then_its_size_then_its_number() {
        val big = PantrixFile("big.txt", ByteArray(SIZE + 1))
        val fitting = PantrixFile("a.pdf", ByteArray(SIZE))
        val second = PantrixFile("b.pdf", ByteArray(SIZE + 1))
        val third = PantrixFile("c.pdf", ByteArray(1))
        val pdfs = FilePickRequest(listOf(PantrixFileType.Pdf))
        val result = screened(listOf(big, fitting, second, third), pdfs, SIZE.toLong())
        assertEquals(listOf(fitting), result.accepted)
        assertEquals(
            listOf(
                RejectedFile(big, FileRejection.Type),
                RejectedFile(second, FileRejection.Size),
                RejectedFile(third, FileRejection.Count)
            ),
            result.rejected
        )
    }

    /** With no most size, a file of any size is taken; with several taken, every one that fits. */
    @Test
    fun with_no_most_size_any_size_is_taken_and_several_are() {
        val files = listOf(PantrixFile("a.txt", ByteArray(SIZE * 10)), PantrixFile("b.txt", ByteArray(0)))
        val result = screened(files, FilePickRequest(multiple = true), maxSize = null)
        assertEquals(files, result.accepted)
        assertEquals(emptyList<RejectedFile>(), result.rejected)
    }

    /** A refused file is its file and its reason, and says both. */
    @Test
    fun a_refused_file_is_its_file_and_its_reason() {
        val file = PantrixFile("a.txt", ByteArray(1))
        assertEquals(RejectedFile(file, FileRejection.Size), RejectedFile(file, FileRejection.Size))
        val size = RejectedFile(file, FileRejection.Size)
        assertEquals(size.hashCode(), RejectedFile(file, FileRejection.Size).hashCode())
        assertNotEquals(size, RejectedFile(file, FileRejection.Type))
        assertNotEquals(size, RejectedFile(PantrixFile("a.txt", ByteArray(1)), FileRejection.Size), "another file")
        assertEquals("RejectedFile(file=$file, reason=Size)", RejectedFile(file, FileRejection.Size).toString())
    }
}

private const val SIZE = 100
