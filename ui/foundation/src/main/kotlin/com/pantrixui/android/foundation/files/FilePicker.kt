package com.pantrixui.android.foundation.files

import android.content.ContentResolver
import android.content.Context
import android.content.ContextWrapper
import android.net.Uri
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.activity.result.contract.ActivityResultContracts.OpenMultipleDocuments
import androidx.activity.result.contract.ActivityResultContracts.PickMultipleVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import java.util.UUID

/**
 * What a picker is asked for: the kinds of file it shows, and whether the user may choose more than one.
 *
 * @property accept the kinds of file the picker shows. A file of none of them cannot be chosen.
 * @property multiple whether the user may choose more than one file.
 */
@Immutable
public class FilePickRequest(
    public val accept: List<PantrixFileType> = listOf(PantrixFileType.Any),
    public val multiple: Boolean = false
) {
    init {
        require(accept.isNotEmpty()) { "A picker shows some kind of file: give PantrixFileType.Any for every file" }
    }

    /** Whether [file] is of a kind the picker shows. */
    public fun accepts(file: PantrixFile): Boolean = accepts(file.name, file.mimeType)

    internal fun accepts(
        name: String,
        mimeType: String
    ): Boolean = accept.any { it.accepts(name, mimeType) }

    /**
     * Whether only pictures are asked for: every kind is an image's. The system's photo picker is then opened, where a
     * user's pictures are, in place of their files.
     */
    public val imagesOnly: Boolean
        get() = accept.all { it.mimeType.lowercase().startsWith(IMAGE) }

    override fun equals(other: Any?): Boolean =
        this === other || (other is FilePickRequest && accept == other.accept && multiple == other.multiple)

    override fun hashCode(): Int = 31 * accept.hashCode() + multiple.hashCode()

    override fun toString(): String = "FilePickRequest(accept=$accept, multiple=$multiple)"
}

/**
 * Opens the system's own picker for files, and hands the app what the user chose.
 *
 * [rememberFilePicker] gives the system's: the documents of every provider the device has (`ACTION_OPEN_DOCUMENT`),
 * or the photo picker where only pictures are asked for ([FilePickRequest.imagesOnly]). Neither asks for a permission.
 *
 * A test, or a screen shown before a picker exists, gives one of its own:
 *
 * ```
 * val picker = FilePicker { _, onPicked -> onPicked(listOf(PantrixFile("report.pdf", bytes))) }
 * ```
 */
public fun interface FilePicker {
    /**
     * Opens the picker for [request]. [onPicked] is called on the main thread with what the user chose, in the order
     * the system gives it, and is not called when the user chose nothing.
     */
    public fun pick(
        request: FilePickRequest,
        onPicked: (List<PantrixFile>) -> Unit
    )
}

/**
 * The picker [rememberFilePicker] gives inside it: what a test or a preview puts in the place of the system's, for
 * every file drop zone of a screen at once. Null, the default, leaves the system's.
 */
public val LocalFilePicker: ProvidableCompositionLocal<FilePicker?> = staticCompositionLocalOf { null }

/**
 * The system's own pickers, opened through the activity's results: see [FilePicker]. It needs an activity that keeps
 * results, a `ComponentActivity`, as every Compose activity is. Where [LocalFilePicker] gives a picker, it is that one.
 *
 * The app may read what the user chose for as long as it runs. Below Android 11 the photo picker is the documents'
 * picker with only pictures in it, as androidx's activity library opens it there. The pickers are registered under a
 * key of their own while the picker is in the composition, as Compose's `rememberLauncherForActivityResult` does, and
 * taken away when it leaves.
 */
@Composable
public fun rememberFilePicker(): FilePicker = LocalFilePicker.current ?: rememberAndroidPicker()

/** The system's own pickers, which an activity that keeps results opens. */
@Composable
private fun rememberAndroidPicker(): FilePicker {
    val context = LocalContext.current
    val key = rememberSaveable { "com.pantrixui.android.foundation.files.${UUID.randomUUID()}" }
    val picker = remember(context, key) {
        AndroidFilePicker(context.resultOwner(), context.contentResolver, key)
    }
    DisposableEffect(picker) {
        picker.register()
        onDispose { picker.unregister() }
    }
    return picker
}

private class AndroidFilePicker(
    private val owner: ActivityResultRegistryOwner?,
    private val resolver: ContentResolver,
    private val key: String
) : FilePicker {
    /** What the picker open now hands its result to. */
    private var waiting: ((List<PantrixFile>) -> Unit)? = null
    private var pickers: Pickers? = null

    fun register() {
        val registry = owner?.activityResultRegistry ?: return
        pickers = Pickers(
            document = registry.register("$key.document", OpenDocument()) { handed(listOfNotNull(it)) },
            documents = registry.register("$key.documents", OpenMultipleDocuments()) { handed(it) },
            photo = registry.register("$key.photo", PickVisualMedia()) { handed(listOfNotNull(it)) },
            photos = registry.register("$key.photos", PickMultipleVisualMedia()) { handed(it) }
        )
    }

    fun unregister() {
        pickers?.all?.forEach { it.unregister() }
        pickers = null
    }

    override fun pick(
        request: FilePickRequest,
        onPicked: (List<PantrixFile>) -> Unit
    ) {
        val open = checkNotNull(pickers) {
            "A file picker opens Android's pickers through its activity's results: it needs a ComponentActivity"
        }
        waiting = onPicked
        val types = request.accept.map { it.mimeType }.distinct()
        when {
            request.imagesOnly && request.multiple -> open.photos.launch(photosOf(types))
            request.imagesOnly -> open.photo.launch(photosOf(types))
            request.multiple -> open.documents.launch(types.toTypedArray())
            else -> open.document.launch(types.toTypedArray())
        }
    }

    private fun handed(uris: List<Uri>) {
        val deliver = waiting ?: return
        waiting = null
        if (uris.isNotEmpty()) deliver(uris.map { pantrixFileOf(resolver, it) })
    }
}

/** The four pickers a request may open: one document or several, one picture or several. */
private class Pickers(
    val document: ActivityResultLauncher<Array<String>>,
    val documents: ActivityResultLauncher<Array<String>>,
    val photo: ActivityResultLauncher<PickVisualMediaRequest>,
    val photos: ActivityResultLauncher<PickVisualMediaRequest>
) {
    val all: List<ActivityResultLauncher<*>> get() = listOf(document, documents, photo, photos)
}

/** What the photo picker is asked to show for [types], all an image's: the one kind asked for, or every picture. */
private fun photosOf(types: List<String>): PickVisualMediaRequest {
    val single = types.singleOrNull()?.takeUnless { it.endsWith("/*") }
    val kind = if (single != null) PickVisualMedia.SingleMimeType(single) else PickVisualMedia.ImageOnly
    return PickVisualMediaRequest(kind)
}

/** The activity this context is, or wraps, where it keeps results: every `ComponentActivity` does. */
internal fun Context.resultOwner(): ActivityResultRegistryOwner? = when (this) {
    is ActivityResultRegistryOwner -> this
    is ContextWrapper -> baseContext.resultOwner()
    else -> null
}

private const val IMAGE = "image/"
