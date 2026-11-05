package com.pantrixui.android.components.elements.filedrop

import androidx.compose.runtime.Immutable
import com.pantrixui.android.foundation.files.FilePickRequest
import com.pantrixui.android.foundation.files.PantrixFile

/** Why a drop zone did not take a file. */
public enum class FileRejection {
    /** The file is of no kind the zone takes. */
    Type,

    /** It is larger than the most the zone takes. */
    Size,

    /** The zone takes one file, and this one came after the one it took. */
    Count
}

/**
 * A file a [PantrixFileDrop] did not take, and why: what the app says to the user, in the zone's supporting text, is
 * its own to word.
 *
 * @property file the file the zone did not take.
 * @property reason why it did not.
 */
@Immutable
public class RejectedFile(
    public val file: PantrixFile,
    public val reason: FileRejection
) {
    override fun equals(other: Any?): Boolean =
        this === other || (other is RejectedFile && file == other.file && reason == other.reason)

    override fun hashCode(): Int = 31 * file.hashCode() + reason.hashCode()

    override fun toString(): String = "RejectedFile(file=$file, reason=$reason)"
}

/** What a zone takes of some files, and what it does not. */
internal class Screened(
    val accepted: List<PantrixFile>,
    val rejected: List<RejectedFile>
)

/**
 * [files] as a zone that takes [request]'s kinds and number, and files of at most [maxSize] bytes, takes them, in
 * their order. A file of no size known is taken: the app that gave it did not say, and the app reads it before it is
 * sent. One that fits after the first, where one is taken, is turned away for the [FileRejection.Count].
 */
internal fun screened(
    files: List<PantrixFile>,
    request: FilePickRequest,
    maxSize: Long?
): Screened {
    val accepted = mutableListOf<PantrixFile>()
    val rejected = mutableListOf<RejectedFile>()
    files.forEach { file ->
        val reason = when {
            !request.accepts(file) -> FileRejection.Type
            maxSize != null && (file.size ?: 0) > maxSize -> FileRejection.Size
            !request.multiple && accepted.isNotEmpty() -> FileRejection.Count
            else -> null
        }
        if (reason == null) accepted += file else rejected += RejectedFile(file, reason)
    }
    return Screened(accepted, rejected)
}
