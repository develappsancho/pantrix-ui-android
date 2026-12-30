package com.pantrixui.android.testing

import com.pantrixui.android.foundation.files.PantrixFile
import com.pantrixui.android.foundation.platform.ShareResult
import com.pantrixui.android.foundation.platform.ShareSheet

/**
 * A sheet of the test's own for sending a text or files to another app: it keeps everything it is given, as a reader
 * who chooses an app for each, and answers with [result]. [PantrixTestTheme] gives one of its own to the screen in the
 * place of Android's chooser, so that no system sheet opens; a test that reads what was sent gives its own, inside
 * the theme, and one that shows a screen as if it had no sheet gives none.
 *
 * ```
 * val sheet = TestShareSheet()
 * setContent {
 *     PantrixTestTheme { CompositionLocalProvider(LocalShareSheet provides sheet) { ShareScreen(link) } }
 * }
 * onPantrixNode("Button", "send").performClick()
 * assertEquals(listOf(SharedText(link, title = "Orders")), sheet.shared)
 * // The screen with no sheet, which copies the link instead:
 * setContent { PantrixTestTheme { CompositionLocalProvider(LocalShareSheet provides null) { ShareScreen(link) } } }
 * ```
 *
 * @property result what each text, or each share of files, answers: shared, unless the test makes the reader close the
 *   sheet or the system refuse it.
 * @property takesFiles whether the sheet takes files: one that does not, as a sheet made of a function, answers
 *   [ShareResult.Failed] for them, whatever [result] is.
 */
public class TestShareSheet(
    public var result: ShareResult = ShareResult.Shared,
    override val takesFiles: Boolean = true
) : ShareSheet {
    private val kept = mutableListOf<SharedText>()
    private val keptFiles = mutableListOf<SharedFiles>()

    /** Every text given to the sheet since it was made, with its title, in order. */
    public val shared: List<SharedText>
        get() = kept.toList()

    /** The files given to the sheet since it was made, those of a share together with its text and title, in order. */
    public val sharedFiles: List<SharedFiles>
        get() = keptFiles.toList()

    override fun share(
        text: String,
        title: String?,
        onResult: (ShareResult) -> Unit
    ) {
        kept += SharedText(text, title)
        onResult(result)
    }

    override fun share(
        files: List<PantrixFile>,
        text: String?,
        title: String?,
        onResult: (ShareResult) -> Unit
    ) {
        require(files.isNotEmpty()) { "A share sheet is shown for one file at the least" }
        if (takesFiles) keptFiles += SharedFiles(files, text, title)
        onResult(if (takesFiles) result else ShareResult.Failed)
    }
}

/**
 * The files a [TestShareSheet] was given at once.
 *
 * @property files What was to be sent. A file is told by its name and its size, and not by being equal to another.
 * @property text What was to be sent beside them, where the screen gave one.
 * @property title What they were called, where the screen gave a title: a mail's subject.
 */
public class SharedFiles(
    public val files: List<PantrixFile>,
    public val text: String? = null,
    public val title: String? = null
) {
    override fun toString(): String = "SharedFiles(files=$files, text=$text, title=$title)"
}

/**
 * One text a [TestShareSheet] was given.
 *
 * @property text What was to be sent.
 * @property title What it was called, where the screen gave a title: a mail's subject.
 */
public data class SharedText(
    val text: String,
    val title: String? = null
)
