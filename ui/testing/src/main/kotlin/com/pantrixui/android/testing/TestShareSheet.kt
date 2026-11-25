package com.pantrixui.android.testing

import com.pantrixui.android.foundation.platform.ShareResult
import com.pantrixui.android.foundation.platform.ShareSheet

/**
 * A sheet of the test's own for sending a text to another app: it keeps every text it is given, as a reader who
 * chooses an app for each, and answers with [result]. [PantrixTestTheme] gives one of its own to the screen in the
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
 * @property result what each text given answers: shared, unless the test makes the reader close the sheet or the
 *   system refuse it.
 */
public class TestShareSheet(
    public var result: ShareResult = ShareResult.Shared
) : ShareSheet {
    private val kept = mutableListOf<SharedText>()

    /** Every text given to the sheet since it was made, with its title, in order. */
    public val shared: List<SharedText>
        get() = kept.toList()

    override fun share(
        text: String,
        title: String?,
        onResult: (ShareResult) -> Unit
    ) {
        kept += SharedText(text, title)
        onResult(result)
    }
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
