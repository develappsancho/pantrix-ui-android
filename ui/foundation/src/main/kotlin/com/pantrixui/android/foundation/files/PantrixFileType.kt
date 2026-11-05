package com.pantrixui.android.foundation.files

import androidx.compose.runtime.Immutable

/**
 * A kind of file an app takes: a MIME type, whose subtype may be a wildcard (`image` with any subtype is [Images]'s),
 * and the extensions files of that kind are named with.
 *
 * The system's picker is told the kind by its MIME type. A file fits the kind when its MIME type does or its extension
 * is one of [extensions], so a file whose provider could not say what it holds is still known by its name.
 *
 * ```
 * val spreadsheets = PantrixFileType("text/csv", listOf("csv"))
 * ```
 *
 * @property mimeType the kind's MIME type: `type/subtype`, either of which may be `*`.
 * @property extensions the extensions files of the kind are named with, without their dot, in any case.
 */
@Immutable
public class PantrixFileType(
    public val mimeType: String,
    public val extensions: List<String> = emptyList()
) {
    init {
        require(mimeType.split('/').let { it.size == 2 && it.all(String::isNotBlank) }) {
            "A MIME type is a type and a subtype, either of which may be *: \"$mimeType\""
        }
        require(extensions.none { it.isBlank() || it.startsWith('.') }) {
            "An extension is named without its dot: $extensions"
        }
    }

    /** Whether [file] is of this kind: its MIME type is, or its name ends in one of the extensions. */
    public fun accepts(file: PantrixFile): Boolean = accepts(file.name, file.mimeType)

    internal fun accepts(
        name: String,
        mimeType: String
    ): Boolean = matches(mimeType) || extensionOf(name)?.let { it in lowerExtensions } == true

    /** Whether [type], a file's MIME type with no parameters, is of this kind's. */
    private fun matches(type: String): Boolean {
        val (wanted, wantedSub) = mimeType.lowercase().split('/')
        val parts = type.substringBefore(';').trim().lowercase().split('/')
        if (parts.size != 2) return wanted == ANY && wantedSub == ANY
        return (wanted == ANY || wanted == parts[0]) && (wantedSub == ANY || wantedSub == parts[1])
    }

    private val lowerExtensions: Set<String> = extensions.map { it.lowercase() }.toSet()

    override fun equals(other: Any?): Boolean =
        this === other || (other is PantrixFileType && mimeType == other.mimeType && extensions == other.extensions)

    override fun hashCode(): Int = 31 * mimeType.hashCode() + extensions.hashCode()

    override fun toString(): String = "PantrixFileType(mimeType=$mimeType, extensions=$extensions)"

    /** The kinds of file apps take most. */
    public companion object {
        /** Every file. */
        public val Any: PantrixFileType = PantrixFileType("*/*")

        /** Pictures: photos, screenshots, drawings. Where only these are taken, the phone opens its photo picker. */
        public val Images: PantrixFileType = PantrixFileType(
            "image/*",
            listOf("png", "jpg", "jpeg", "gif", "webp", "heic", "heif", "bmp", "avif", "svg")
        )

        /** Films and recordings with pictures. */
        public val Videos: PantrixFileType =
            PantrixFileType("video/*", listOf("mp4", "mov", "m4v", "webm", "mkv", "avi"))

        /** Sound: music, voice notes. */
        public val Audio: PantrixFileType =
            PantrixFileType("audio/*", listOf("mp3", "m4a", "aac", "wav", "ogg", "flac"))

        /** PDF documents. */
        public val Pdf: PantrixFileType = PantrixFileType("application/pdf", listOf("pdf"))

        /** Plain text, of any kind: notes, logs, comma-separated values. */
        public val Text: PantrixFileType = PantrixFileType("text/*", listOf("txt", "csv", "md", "log"))
    }
}

/**
 * The MIME type a file named [name] holds by its extension, or `application/octet-stream`: for a file whose provider
 * did not say, and for one made in memory.
 */
internal fun mimeTypeOf(name: String): String = extensionOf(name)?.let { MIME_TYPES[it] } ?: OCTET_STREAM

/** [name]'s extension, in lower case, or null: a name with no dot, or with one only at its start, has none. */
internal fun extensionOf(name: String): String? {
    val dot = name.lastIndexOf('.')
    return if (dot <= 0 || dot == name.lastIndex) null else name.substring(dot + 1).lowercase()
}

/** What a file holds, where nothing says. */
internal const val OCTET_STREAM = "application/octet-stream"

private const val ANY = "*"

/** The MIME types of the extensions an app's users name their files with most. */
private val MIME_TYPES = mapOf(
    "png" to "image/png",
    "jpg" to "image/jpeg",
    "jpeg" to "image/jpeg",
    "gif" to "image/gif",
    "webp" to "image/webp",
    "heic" to "image/heic",
    "heif" to "image/heif",
    "bmp" to "image/bmp",
    "avif" to "image/avif",
    "svg" to "image/svg+xml",
    "mp4" to "video/mp4",
    "mov" to "video/quicktime",
    "m4v" to "video/x-m4v",
    "webm" to "video/webm",
    "mkv" to "video/x-matroska",
    "avi" to "video/x-msvideo",
    "mp3" to "audio/mpeg",
    "m4a" to "audio/mp4",
    "aac" to "audio/aac",
    "wav" to "audio/wav",
    "ogg" to "audio/ogg",
    "flac" to "audio/flac",
    "pdf" to "application/pdf",
    "txt" to "text/plain",
    "csv" to "text/csv",
    "md" to "text/markdown",
    "log" to "text/plain",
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
