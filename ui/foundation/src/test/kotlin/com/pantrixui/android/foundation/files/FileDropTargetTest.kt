package com.pantrixui.android.foundation.files

import android.content.ClipData
import android.content.ClipDescription
import android.net.Uri
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** What a drag from another app is to a drop target: whether it may hold files, and the addresses of those it drops. */
@RunWith(RobolectricTestRunner::class)
class FileDropTargetTest {
    /** A drag of files has a kind that is not a text's; one of text alone, or of nothing, is no drag of files. */
    @Test
    fun a_drag_of_files_has_a_kind_that_is_not_a_text_s() {
        assertTrue(mayHoldFiles(ClipDescription("files", arrayOf("image/png"))))
        val both = ClipDescription("both", arrayOf(ClipDescription.MIMETYPE_TEXT_PLAIN, "application/pdf"))
        assertTrue(mayHoldFiles(both))
        assertFalse(mayHoldFiles(ClipDescription("text", arrayOf(ClipDescription.MIMETYPE_TEXT_PLAIN))))
        val kinds = arrayOf(ClipDescription.MIMETYPE_TEXT_HTML, ClipDescription.MIMETYPE_TEXT_INTENT)
        val page = ClipDescription("page", kinds)
        assertFalse(mayHoldFiles(page))
        assertFalse(mayHoldFiles(null))
    }

    /** A drop's files are the addresses its items hold, in their order; an item of text holds none. */
    @Test
    fun a_drop_s_files_are_the_addresses_its_items_hold() {
        val clip = ClipData(ClipDescription("files", arrayOf("image/png")), ClipData.Item(Uri.parse("content://a/1")))
        clip.addItem(ClipData.Item("a word"))
        clip.addItem(ClipData.Item(Uri.parse("content://a/2")))
        assertEquals(listOf("content://a/1", "content://a/2"), urisOf(clip).map { it.toString() })
        assertEquals(emptyList<Uri>(), urisOf(null))
    }
}
