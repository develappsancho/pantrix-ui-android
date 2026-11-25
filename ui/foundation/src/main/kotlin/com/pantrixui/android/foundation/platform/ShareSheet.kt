package com.pantrixui.android.foundation.platform

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalWithComputedDefaultOf
import androidx.compose.ui.platform.LocalContext

/** What became of a text given to [ShareSheet.share]. */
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

    /** The sheet could not be shown: no app on the device takes a text, or the system refused what it was given. */
    Failed
}

/**
 * The system's own sheet for sending a text to another app: a message, a mail, a note, a chat. A link is sent as its
 * text, and every app the sheet lists takes it so.
 *
 * [rememberShareSheet] gives Android's chooser over `Intent.ACTION_SEND` of plain text, which answers
 * [ShareResult.Started] once it is shown.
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
}

/**
 * The sheet [rememberShareSheet] gives: Android's chooser, started from the context the composition is in, by
 * default. A test or a preview gives another in its place, or null for a screen shown as if it had none.
 */
public val LocalShareSheet: ProvidableCompositionLocal<ShareSheet?> =
    compositionLocalWithComputedDefaultOf { AndroidShareSheet(LocalContext.currentValue) }

/**
 * The system's own sheet for sending a text to another app: see [ShareSheet]. Where [LocalShareSheet] gives another
 * sheet, or none, it is that one.
 */
@Composable
@ReadOnlyComposable
public fun rememberShareSheet(): ShareSheet? = LocalShareSheet.current

/**
 * Android's chooser over `Intent.ACTION_SEND` of plain text: [ShareResult.Started] once it is shown, since the
 * chooser does not tell the app what its reader chose. Outside an activity it starts a task of its own.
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
        val chooser = Intent.createChooser(send, title)
        if (context !is Activity) chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val shown = try {
            context.startActivity(chooser)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
        onResult(if (shown) ShareResult.Started else ShareResult.Failed)
    }
}
