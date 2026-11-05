package com.pantrixui.android.foundation.files

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A kind of file is a MIME type and extensions: a file fits it by either, in any case, and a wildcard stands for every
 * type or subtype. A file whose provider said nothing of it is known by its name.
 */
class PantrixFileTypeTest {
    /** A MIME type fits as it is, in any case, without the parameters it may carry, and under a wildcard. */
    @Test
    fun a_file_fits_a_kind_by_its_mime_type() {
        assertTrue(PantrixFileType.Pdf.accepts("a", "application/pdf"))
        assertTrue(PantrixFileType.Pdf.accepts("a", "Application/PDF"))
        assertTrue(PantrixFileType.Text.accepts("a", "text/plain; charset=utf-8"))
        assertTrue(PantrixFileType.Images.accepts("a", "image/png"))
        assertTrue(PantrixFileType("*/png").accepts("a", "image/png"))
        assertFalse(PantrixFileType.Images.accepts("a", "video/png"))
        assertFalse(PantrixFileType.Pdf.accepts("a", "application/pdfx"))
        assertFalse(PantrixFileType("image/png").accepts("a", "image/jpeg"))
    }

    /** A file whose type says nothing fits by its extension, in any case; one with neither fits only every file. */
    @Test
    fun a_file_fits_a_kind_by_its_extension() {
        assertTrue(PantrixFileType.Pdf.accepts("report.PDF", OCTET_STREAM))
        assertTrue(PantrixFileType.Images.accepts("photo.HEIC", ""))
        assertTrue(PantrixFileType("text/csv", listOf("CSV")).accepts("sheet.csv", OCTET_STREAM))
        assertFalse(PantrixFileType.Pdf.accepts("report.pdf.zip", OCTET_STREAM))
        assertFalse(PantrixFileType.Pdf.accepts("pdf", OCTET_STREAM))
        assertTrue(PantrixFileType.Any.accepts("notes", ""))
        assertTrue(PantrixFileType.Any.accepts("notes", "nonsense"))
        assertFalse(PantrixFileType.Images.accepts("notes", "nonsense"))
    }

    /** The public question asks the file's own name and type. */
    @Test
    fun a_file_is_asked_by_its_name_and_its_type() {
        assertTrue(PantrixFileType.Pdf.accepts(PantrixFile("report.pdf", ByteArray(0))))
        assertTrue(PantrixFileType.Pdf.accepts(PantrixFile("report", ByteArray(0), mimeType = "application/pdf")))
        assertFalse(PantrixFileType.Pdf.accepts(PantrixFile("photo.png", ByteArray(0))))
    }

    /** A MIME type is a type and a subtype, and an extension is named without its dot. */
    @Test
    fun a_kind_is_refused_a_type_that_is_no_mime_type_or_an_extension_with_a_dot() {
        listOf("pdf", "application/", "/pdf", "a/b/c", " /x").forEach { type ->
            assertFailsWith<IllegalArgumentException>(type) { PantrixFileType(type) }
        }
        assertFailsWith<IllegalArgumentException> { PantrixFileType("application/pdf", listOf(".pdf")) }
        assertFailsWith<IllegalArgumentException> { PantrixFileType("application/pdf", listOf(" ")) }
    }

    /** Two kinds of one MIME type and the same extensions are one kind, and say what they are. */
    @Test
    fun kinds_of_the_same_type_and_extensions_are_equal_and_name_them() {
        assertEquals(PantrixFileType("application/pdf", listOf("pdf")), PantrixFileType.Pdf)
        assertEquals(PantrixFileType("application/pdf", listOf("pdf")).hashCode(), PantrixFileType.Pdf.hashCode())
        assertNotEquals(PantrixFileType("application/pdf"), PantrixFileType.Pdf)
        assertNotEquals(PantrixFileType("application/x-pdf", listOf("pdf")), PantrixFileType.Pdf)
        assertEquals("PantrixFileType(mimeType=application/pdf, extensions=[pdf])", PantrixFileType.Pdf.toString())
    }

    /** Each kind of the ones given takes its own files and no others. */
    @Test
    fun the_kinds_given_take_their_own_files() {
        val kinds = mapOf(
            PantrixFileType.Images to "image/webp",
            PantrixFileType.Videos to "video/mp4",
            PantrixFileType.Audio to "audio/mpeg",
            PantrixFileType.Pdf to "application/pdf",
            PantrixFileType.Text to "text/csv"
        )
        kinds.forEach { (kind, type) ->
            kinds.forEach { (other, otherType) ->
                assertEquals(kind == other, kind.accepts("file", otherType), "$kind and $type, $otherType")
            }
            kind.extensions.forEach { assertTrue(kind.accepts("file.$it", OCTET_STREAM), "$kind and .$it") }
        }
    }

    /** A name's extension follows its last dot, in lower case; a name that starts with its only dot has none. */
    @Test
    fun a_name_s_extension_follows_its_last_dot() {
        assertEquals("pdf", extensionOf("Report.2026.PDF"))
        assertNull(extensionOf(".bashrc"))
        assertNull(extensionOf("notes"))
        assertNull(extensionOf("notes."))
        assertEquals("gz", extensionOf("archive.tar.gz"))
    }

    /** A name's extension stands for the MIME type of its files, or for nothing known. */
    @Test
    fun a_name_s_extension_stands_for_a_mime_type() {
        assertEquals("application/pdf", mimeTypeOf("Report.PDF"))
        assertEquals("image/jpeg", mimeTypeOf("photo.jpg"))
        assertEquals("image/jpeg", mimeTypeOf("photo.jpeg"))
        assertEquals("text/csv", mimeTypeOf("sheet.csv"))
        assertEquals("application/octet-stream", mimeTypeOf("archive.unknown"))
        val office = mapOf(
            "html" to "text/html",
            "json" to "application/json",
            "xml" to "application/xml",
            "zip" to "application/zip",
            "doc" to "application/msword",
            "docx" to "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "xls" to "application/vnd.ms-excel",
            "xlsx" to "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "ppt" to "application/vnd.ms-powerpoint",
            "pptx" to "application/vnd.openxmlformats-officedocument.presentationml.presentation"
        )
        office.forEach { (extension, type) -> assertEquals(type, mimeTypeOf("a.$extension"), extension) }
        assertEquals(OCTET_STREAM, mimeTypeOf("notes"))
        // Every extension a kind given names stands for a type of that kind.
        listOf(
            PantrixFileType.Images,
            PantrixFileType.Videos,
            PantrixFileType.Audio,
            PantrixFileType.Pdf,
            PantrixFileType.Text
        ).forEach { kind ->
            kind.extensions.forEach { assertTrue(kind.accepts("x", mimeTypeOf("x.$it")), "$kind and .$it") }
        }
    }
}
