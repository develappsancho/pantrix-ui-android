package com.pantrixui.android.foundation.platform

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.pantrixui.android.foundation.files.PantrixFile
import com.pantrixui.android.foundation.files.uri
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import kotlin.time.Duration.Companion.days

/** Lends the copies [SharedFiles] makes to the app the reader chose in the chooser: the library's manifest has it. */
internal class SharedFilesProvider : FileProvider()

/**
 * The copies of the files a share sheet sends, in the app's cache, each in a folder of its own: two files of one name
 * keep it, and each has an address of its own.
 *
 * The app that took a file may read it long after the chooser has closed, as a mail kept as a draft does. A copy is
 * kept for a day, and the first share after that takes it away.
 */
internal class SharedFiles(
    private val context: Context,
    private val copying: CoroutineDispatcher = Dispatchers.IO
) {
    private val copies = File(context.cacheDir, FOLDER)

    /** Copies [files], and gives the address each copy is lent at, in their order. */
    suspend fun lend(files: List<PantrixFile>): List<Uri> = withContext(copying) {
        removeOld()
        files.map { file ->
            val folder = File(copies, UUID.randomUUID().toString())
            check(folder.mkdirs()) { "The app's cache takes no folder: $folder" }
            val copy = File(folder, file.safeName())
            write(file, copy)
            FileProvider.getUriForFile(context, context.packageName + AUTHORITY, copy)
        }
    }

    private suspend fun write(
        file: PantrixFile,
        copy: File
    ) {
        val address = file.uri
        if (address == null) {
            copy.writeBytes(file.readBytes())
        } else {
            // A piece at a time: a film the reader picked may be larger than the memory an app has.
            val source = checkNotNull(context.contentResolver.openInputStream(address)) {
                "The provider of $address gave nothing to read"
            }
            source.use { from -> copy.outputStream().use { to -> from.copyTo(to) } }
        }
    }

    private fun removeOld() {
        val oldest = System.currentTimeMillis() - KEPT.inWholeMilliseconds
        copies.listFiles().orEmpty().filter { it.lastModified() < oldest }.forEach { it.deleteRecursively() }
    }

    internal companion object {
        /** What the provider's authority adds to the app's id, as in the manifest. */
        const val AUTHORITY = ".com.pantrixui.android.shared"

        /** The folder of the copies in the app's cache, as in `pantrix_shared_files.xml`. */
        const val FOLDER = "com.pantrixui.android.shared"

        /** How long a copy is kept for the app that took it. */
        val KEPT = 1.days
    }
}

/** The file's name without the folders in it, which would lead out of the copy's own, or `file` where none is left. */
private fun PantrixFile.safeName(): String {
    val last = name.split('/', '\\').last()
    return if (last.isBlank() || last == "." || last == "..") "file" else last
}
