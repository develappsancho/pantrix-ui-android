package com.pantrixui.android.foundation.files

import android.app.Activity
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

/** What became of a file given to [FileSaver.save]. */
public enum class FileSaveResult {
    /** The user chose a place, and the file was written there. */
    Saved,

    /** The user closed the system's window without choosing a place: nothing was written. */
    Cancelled,

    /** The file could not be read, or the place the user chose could not be written. */
    Failed
}

/**
 * Hands the user a file the app made, to keep where they choose: the system's own window for a new document
 * (`ACTION_CREATE_DOCUMENT`), the other half of [FilePicker]. The user chooses a provider, a folder and a name, and
 * the file is written to the place the provider gives. No permission is asked for: the user's choice of a place is
 * the leave to write there.
 *
 * ```
 * val saver = rememberFileSaver()
 * PantrixButton(
 *     text = stringResource(R.string.download_theme),
 *     onClick = { saver.save(PantrixFile("Theme.kt", source.encodeToByteArray())) { result -> show(result) } }
 * )
 * ```
 *
 * A test, or a screen shown before a saver exists, gives one of its own:
 *
 * ```
 * val saver = FileSaver { file, onResult -> kept += file; onResult(FileSaveResult.Saved) }
 * ```
 */
public fun interface FileSaver {
    /**
     * Asks the user where to keep [file], under its name and as its type, and writes it there. [onResult] is called
     * once, on the main thread, with what became of it.
     */
    public fun save(
        file: PantrixFile,
        onResult: (FileSaveResult) -> Unit
    )
}

/**
 * The saver [rememberFileSaver] gives inside it: what a test or a preview puts in the place of the system's. Null,
 * the default, leaves the system's.
 */
public val LocalFileSaver: ProvidableCompositionLocal<FileSaver?> = staticCompositionLocalOf { null }

/**
 * The system's own window for saving a file: see [FileSaver]. It needs an activity that keeps results, a
 * `ComponentActivity`, as every Compose activity is. Where [LocalFileSaver] gives a saver, it is that one.
 *
 * The window is registered under a key of its own while the saver is in the composition, as the picker's are, and
 * taken away when it leaves. The file is written off the main thread, and its answer given on the main one.
 */
@Composable
public fun rememberFileSaver(): FileSaver = LocalFileSaver.current ?: rememberAndroidSaver()

/** The system's own window for a new document, which an activity that keeps results opens. */
@Composable
private fun rememberAndroidSaver(): FileSaver {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val key = rememberSaveable { "com.pantrixui.android.foundation.files.save.${UUID.randomUUID()}" }
    val saver = remember(context, key, scope) {
        AndroidFileSaver(context.resultOwner(), context.contentResolver, key, scope)
    }
    DisposableEffect(saver) {
        saver.register()
        onDispose { saver.unregister() }
    }
    return saver
}

private class AndroidFileSaver(
    private val owner: ActivityResultRegistryOwner?,
    private val resolver: ContentResolver,
    private val key: String,
    private val scope: CoroutineScope
) : FileSaver {
    /** The file the window open now is choosing a place for, and what its answer is given to. */
    private var waiting: Pair<PantrixFile, (FileSaveResult) -> Unit>? = null
    private var create: ActivityResultLauncher<PantrixFile>? = null

    fun register() {
        create = owner?.activityResultRegistry?.register("$key.create", CreateDocument()) { chosen(it) }
    }

    fun unregister() {
        create?.unregister()
        create = null
    }

    override fun save(
        file: PantrixFile,
        onResult: (FileSaveResult) -> Unit
    ) {
        val window = checkNotNull(create) {
            "A file saver opens Android's window through its activity's results: it needs a ComponentActivity"
        }
        waiting = file to onResult
        window.launch(file)
    }

    private fun chosen(place: Uri?) {
        val (file, answer) = waiting ?: return
        waiting = null
        if (place == null) {
            answer(FileSaveResult.Cancelled)
            return
        }
        scope.launch {
            val written = runCatching { writeTo(resolver, place, file.readBytes()) }
            answer(if (written.isSuccess) FileSaveResult.Saved else FileSaveResult.Failed)
        }
    }
}

/** Writes [bytes] to [place] off the main thread, on [writing], in place of whatever the provider holds there. */
internal suspend fun writeTo(
    resolver: ContentResolver,
    place: Uri,
    bytes: ByteArray,
    writing: CoroutineDispatcher = Dispatchers.IO
) = withContext(writing) {
    checkNotNull(resolver.openOutputStream(place, "wt")) { "The provider of $place gave nothing to write to" }
        .use { it.write(bytes) }
}

/** The window for a new document of a file's type, its name offered: the place the user chose, or null. */
internal class CreateDocument : ActivityResultContract<PantrixFile, Uri?>() {
    override fun createIntent(
        context: Context,
        input: PantrixFile
    ): Intent = Intent(Intent.ACTION_CREATE_DOCUMENT)
        .addCategory(Intent.CATEGORY_OPENABLE)
        .setType(input.mimeType)
        .putExtra(Intent.EXTRA_TITLE, input.name)

    override fun parseResult(
        resultCode: Int,
        intent: Intent?
    ): Uri? = intent?.data.takeIf { resultCode == Activity.RESULT_OK }
}
