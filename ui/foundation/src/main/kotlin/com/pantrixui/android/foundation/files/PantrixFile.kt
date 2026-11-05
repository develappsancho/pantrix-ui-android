package com.pantrixui.android.foundation.files

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * A file the user gave the app: chosen in the system's picker ([rememberFilePicker]) or dropped on a drop target
 * ([fileDropTarget]).
 *
 * The system hands a chosen or a dropped file over as a content `Uri`, which this keeps as [uri], for the code that
 * needs it, and reads its name, size and kind from its provider.
 *
 * Nothing is read until [readBytes] is called. A file is not a value: two files of one name and one size are two
 * files, as two sheets of paper are.
 *
 * ```
 * picker.pick(FilePickRequest(accept = listOf(PantrixFileType.Pdf))) { files ->
 *     scope.launch { upload(files.first().name, files.first().readBytes()) }
 * }
 * ```
 *
 * @property name what the file is called, with its extension where it has one, and without the folders it is in.
 * @property size how many bytes the file has, or null where its provider does not say.
 * @property mimeType what the file holds, as a MIME type: what its provider says, or what its extension does, or
 *   `application/octet-stream`.
 */
public class PantrixFile internal constructor(
    public val name: String,
    public val size: Long?,
    public val mimeType: String,
    internal val content: FileContent
) {
    /**
     * A file held in memory: one the app made itself, or a test's, in the place of one the user chose.
     *
     * @param name what the file is called.
     * @param bytes what it holds. They are copied: changing the array afterwards does not change the file.
     * @param mimeType what it holds, as a MIME type: by default the one its name's extension stands for.
     */
    public constructor(
        name: String,
        bytes: ByteArray,
        mimeType: String = mimeTypeOf(name)
    ) : this(name, bytes.size.toLong(), mimeType, BytesContent(bytes.copyOf()))

    /**
     * Reads the whole file into memory, off the main thread for a file a provider holds. A file that is no longer
     * there, or that the app may no longer read, throws the provider's error.
     */
    public suspend fun readBytes(): ByteArray = content.read()

    override fun toString(): String = "PantrixFile(name=$name, size=$size, mimeType=$mimeType)"
}

/** The content address this file is read from, or null for one made in memory. */
public val PantrixFile.uri: Uri?
    get() = (content as? UriContent)?.uri

/** Where a file's bytes are: what [PantrixFile.readBytes] reads. */
internal interface FileContent {
    suspend fun read(): ByteArray
}

/** Bytes held in memory: each read is a copy of its own, so a reader that changes them changes nothing else. */
private class BytesContent(
    private val bytes: ByteArray
) : FileContent {
    override suspend fun read(): ByteArray = bytes.copyOf()
}

/**
 * [uri] as a [PantrixFile]: its name and size as its provider gives them, and its MIME type as the provider says or
 * as its name's extension does. A provider that gives no name leaves the address's last part.
 */
internal fun pantrixFileOf(
    resolver: ContentResolver,
    uri: Uri
): PantrixFile {
    val (given, size) = runCatching { nameAndSizeOf(resolver, uri) }.getOrNull() ?: (null to null)
    val name = given ?: uri.lastPathSegment?.substringAfterLast('/') ?: uri.toString()
    val type = runCatching { resolver.getType(uri) }.getOrNull() ?: mimeTypeOf(name)
    return PantrixFile(name = name, size = size, mimeType = type, content = UriContent(resolver, uri))
}

/** The name and the size [uri]'s provider gives, each null where it gives none. */
private fun nameAndSizeOf(
    resolver: ContentResolver,
    uri: Uri
): Pair<String?, Long?>? = resolver.query(uri, COLUMNS, null, null, null)?.use { row ->
    if (!row.moveToFirst()) return@use null
    val nameAt = row.getColumnIndex(OpenableColumns.DISPLAY_NAME)
    val sizeAt = row.getColumnIndex(OpenableColumns.SIZE)
    val name = if (nameAt >= 0 && !row.isNull(nameAt)) row.getString(nameAt) else null
    val size = if (sizeAt >= 0 && !row.isNull(sizeAt)) row.getLong(sizeAt) else null
    name to size
}

private val COLUMNS = arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE)

private class UriContent(
    val resolver: ContentResolver,
    val uri: Uri,
    private val reading: CoroutineDispatcher = Dispatchers.IO
) : FileContent {
    override suspend fun read(): ByteArray = withContext(reading) {
        checkNotNull(resolver.openInputStream(uri)) { "The provider of $uri gave nothing to read" }
            .use { it.readBytes() }
    }
}
