package com.pantrixui.android.foundation.platform

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalWithComputedDefaultOf
import androidx.compose.ui.platform.LocalContext
import com.pantrixui.android.foundation.files.PantrixFile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** What became of a text, or of the files, given to [ShareSheet.share]. */
public enum class ShareResult {
    /** The reader chose where to send it, and that app took it: what a sheet of the app's own may say. */
    Shared,

    /** The reader closed the sheet without choosing anything: nothing was sent. */
    Cancelled,

    /**
     * The sheet was shown, and Android says no more: the system's chooser does not tell the app what its reader
     * chose.
     */
    Started,

    /**
     * The sheet could not be shown: no app on the device takes what was given, the system refused it, or a file could
     * not be read.
     */
    Failed
}

/**
 * The system's own sheet for sending a text to another app: a message, a mail, a note, a chat. A link is sent as its
 * text, and every app the sheet lists takes it so. A picture, or a file of any kind, is sent beside a text, or alone.
 *
 * [rememberShareSheet] gives Android's chooser over `Intent.ACTION_SEND`, which answers [ShareResult.Started] once it
 * is shown.
 *
 * ```
 * val sheet = rememberShareSheet()
 * if (sheet != null) {
 *     PantrixButton(
 *         text = stringResource(R.string.send_with_another_app),
 *         onClick = { sheet.share(link, title = documentName) { result -> show(result) } }
 *     )
 * }
 * ```
 *
 * A sheet that [takesFiles] is given them as [PantrixFile]s, one the app made itself among them:
 *
 * ```
 * val card = PantrixFile(name = "result.png", bytes = png)
 * sheet.share(files = listOf(card), text = "I solved it in three: $link") { result -> show(result) }
 * ```
 *
 * The files are lent to the app the reader chooses through a provider of the library's own, which its manifest adds to
 * the app: `<the app's id>.com.pantrixui.android.shared`. No other app can read them.
 *
 * A test, or a preview, gives one of its own through [LocalShareSheet]:
 *
 * ```
 * val sheet = ShareSheet { text, _, onResult -> sent += text; onResult(ShareResult.Shared) }
 * ```
 */
public fun interface ShareSheet {
    /**
     * Shows the sheet with [text], and [title] where it has a place for one: the subject of a mail and the heading of
     * the chooser. [onResult] is called once, on the main thread, with what became of it.
     */
    public fun share(
        text: String,
        title: String?,
        onResult: (ShareResult) -> Unit
    )

    /**
     * Whether the sheet sends files: Android's does. A sheet made of a function sends texts alone, and a screen offers
     * to save the file instead there, with `rememberFileSaver`.
     */
    public val takesFiles: Boolean get() = false

    /**
     * Shows the sheet with [files], at least one, and with [text] and [title] where they are given: an app takes the
     * files, the text or both, as it is made to. [onResult] is called once, on the main thread, with what became of
     * them: [ShareResult.Failed] too where the sheet does not take files ([takesFiles]), or one of these cannot be
     * read.
     *
     * @throws IllegalArgumentException where [files] is empty.
     */
    public fun share(
        files: List<PantrixFile>,
        text: String? = null,
        title: String? = null,
        onResult: (ShareResult) -> Unit
    ) {
        requireFiles(files)
        onResult(ShareResult.Failed)
    }
}

/** A sheet of no files would be a sheet of nothing. */
internal fun requireFiles(files: List<PantrixFile>) {
    require(files.isNotEmpty()) { "A share sheet is shown for one file at the least" }
}

/**
 * The sheet [rememberShareSheet] gives: Android's chooser, started from the context the composition is in, by
 * default. A test or a preview gives another in its place, or null for a screen shown as if it had none.
 */
public val LocalShareSheet: ProvidableCompositionLocal<ShareSheet?> =
    compositionLocalWithComputedDefaultOf { AndroidShareSheet(LocalContext.currentValue) }

/**
 * The system's own sheet for sending a text or files to another app: see [ShareSheet]. Where [LocalShareSheet] gives
 * another sheet, or none, it is that one.
 */
@Composable
@ReadOnlyComposable
public fun rememberShareSheet(): ShareSheet? = LocalShareSheet.current

/**
 * Android's chooser over `Intent.ACTION_SEND` of plain text, or of files lent by [SharedFilesProvider]:
 * [ShareResult.Started] once it is shown, since the chooser does not tell the app what its reader chose. Outside an
 * activity it starts a task of its own.
 */
internal data class AndroidShareSheet(
    private val context: Context
) : ShareSheet {
    override fun share(
        text: String,
        title: String?,
        onResult: (ShareResult) -> Unit
    ) {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            title?.let { putExtra(Intent.EXTRA_SUBJECT, it) }
        }
        onResult(choose(send, title))
    }

    override val takesFiles: Boolean get() = true

    override fun share(
        files: List<PantrixFile>,
        text: String?,
        title: String?,
        onResult: (ShareResult) -> Unit
    ) {
        requireFiles(files)
        // Not the composition's scope: a screen that closes as its button is pressed has the chooser come up all the
        // same.
        CoroutineScope(Dispatchers.Main.immediate).launch {
            val lent = runCatching { SharedFiles(context).lend(files) }.getOrNull()
            onResult(lent?.let { choose(send(files, it, text, title), title) } ?: ShareResult.Failed)
        }
    }

    /** Shows the chooser for [send], and says whether it came up. */
    private fun choose(
        send: Intent,
        title: String?
    ): ShareResult {
        val chooser = Intent.createChooser(send, title)
        if (context !is Activity) chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            context.startActivity(chooser)
            ShareResult.Started
        } catch (_: ActivityNotFoundException) {
            ShareResult.Failed
        }
    }

    /**
     * What sends [files], each lent at its address in [lent], with the text beside them. The clip lets the chooser,
     * which shows a picture's preview, and the app that is chosen read them, and them alone.
     */
    private fun send(
        files: List<PantrixFile>,
        lent: List<Uri>,
        text: String?,
        title: String?
    ): Intent {
        val one = lent.singleOrNull()
        return Intent(if (one != null) Intent.ACTION_SEND else Intent.ACTION_SEND_MULTIPLE).apply {
            type = typeOfAll(files.map { it.mimeType })
            if (one != null) {
                putExtra(Intent.EXTRA_STREAM, one)
            } else {
                putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(lent))
            }
            text?.let { putExtra(Intent.EXTRA_TEXT, it) }
            title?.let { putExtra(Intent.EXTRA_SUBJECT, it) }
            clipData = ClipData.newUri(context.contentResolver, title, lent.first()).apply {
                lent.drop(1).forEach { addItem(ClipData.Item(it)) }
            }
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
}

/** One MIME type for files of [types]: theirs where they are one, any of their kind where that is one, or any. */
internal fun typeOfAll(types: List<String>): String {
    val type = types.distinct().singleOrNull()
    val kind = types.map { it.substringBefore('/') }.distinct().singleOrNull()
    return type ?: kind?.let { "$it/*" } ?: "*/*"
}
