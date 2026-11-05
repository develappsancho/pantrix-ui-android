package com.pantrixui.android.foundation.files

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.InspectableValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * What a picker is asked for: a file fits any of its kinds; only pictures asked for opens a phone's photo picker; a
 * picker of no kind is refused. And what a drop target tells the layout inspector.
 */
class FilePickRequestTest {
    /** Every file is asked for by default, one at a time. */
    @Test
    fun a_request_asks_for_one_file_of_any_kind_by_default() {
        val request = FilePickRequest()
        assertEquals(listOf(PantrixFileType.Any), request.accept)
        assertFalse(request.multiple)
        assertTrue(request.accepts(PantrixFile("anything", ByteArray(0))))
    }

    /** A file fits a request when it fits any of its kinds. */
    @Test
    fun a_file_fits_a_request_by_any_of_its_kinds() {
        val request = FilePickRequest(accept = listOf(PantrixFileType.Pdf, PantrixFileType.Images))
        assertTrue(request.accepts(PantrixFile("a.pdf", ByteArray(0))))
        assertTrue(request.accepts(PantrixFile("a.png", ByteArray(0))))
        assertFalse(request.accepts(PantrixFile("a.txt", ByteArray(0))))
    }

    /** Only pictures asked for, by any of their types, is a request for the photo picker; anything more is not. */
    @Test
    fun a_request_of_pictures_alone_is_for_the_photo_picker() {
        assertTrue(FilePickRequest(listOf(PantrixFileType.Images)).imagesOnly)
        assertTrue(FilePickRequest(listOf(PantrixFileType("image/png"), PantrixFileType("IMAGE/JPEG"))).imagesOnly)
        assertFalse(FilePickRequest(listOf(PantrixFileType.Images, PantrixFileType.Pdf)).imagesOnly)
        assertFalse(FilePickRequest(listOf(PantrixFileType.Any)).imagesOnly)
        assertFalse(FilePickRequest(listOf(PantrixFileType("*/png"))).imagesOnly)
    }

    /** A picker shows some kind of file. */
    @Test
    fun a_request_of_no_kind_is_refused() {
        val refused = assertFailsWith<IllegalArgumentException> { FilePickRequest(accept = emptyList()) }
        assertTrue("PantrixFileType.Any" in refused.message.orEmpty(), "it says what to give: ${refused.message}")
    }

    @Test
    fun requests_of_the_same_kinds_and_number_are_equal_and_name_them() {
        val pdfs = FilePickRequest(listOf(PantrixFileType.Pdf), multiple = true)
        assertEquals(pdfs, FilePickRequest(listOf(PantrixFileType.Pdf), multiple = true))
        assertEquals(pdfs.hashCode(), FilePickRequest(listOf(PantrixFileType.Pdf), multiple = true).hashCode())
        assertNotEquals(pdfs, FilePickRequest(listOf(PantrixFileType.Pdf)))
        assertNotEquals(pdfs, FilePickRequest(listOf(PantrixFileType.Text), multiple = true))
        assertEquals("FilePickRequest(accept=[${PantrixFileType.Pdf}], multiple=true)", pdfs.toString())
    }

    /** The layout inspector names the drop target and whether it takes a drop. */
    @Test
    fun the_inspector_names_a_drop_target_and_whether_it_takes_a_drop() {
        val target = Modifier.fileDropTarget(enabled = false) {} as InspectableValue
        assertEquals("fileDropTarget", target.nameFallback)
        assertEquals(listOf("enabled" to false), target.inspectableElements.map { it.name to it.value }.toList())
        val given = Modifier.fileDropTarget {} as InspectableValue
        val byDefault = given.inspectableElements.map { it.name to it.value }.toList()
        assertEquals(listOf("enabled" to true), byDefault, "a target takes a drop by default")
    }
}
