package com.pantrixui.android.testing

import com.pantrixui.android.foundation.files.FileSaveResult
import com.pantrixui.android.foundation.files.FileSaver
import com.pantrixui.android.foundation.files.PantrixFile

/**
 * A file saver of the test's own: it keeps every file it is given, as a user who chooses a place for each, and
 * answers with [result]. [PantrixTestTheme] gives one of its own to the screen in the place of the system's, so that
 * no window for a new document opens and nothing is written to the device; a test that reads what was saved gives its
 * own, inside the theme.
 *
 * ```
 * val saver = TestFileSaver()
 * setContent {
 *     PantrixTestTheme { CompositionLocalProvider(LocalFileSaver provides saver) { ThemeBuilderScreen() } }
 * }
 * onPantrixNode("Button", "download").performClick()
 * assertEquals(listOf("Theme.kt"), saver.files.map { it.name })
 * ```
 *
 * @property result what each save answers: saved, unless the test makes the user cancel or the place fail.
 */
public class TestFileSaver(
    public var result: FileSaveResult = FileSaveResult.Saved
) : FileSaver {
    private val kept = mutableListOf<PantrixFile>()

    /** Every file given to be saved since the saver was made, in order. */
    public val files: List<PantrixFile>
        get() = kept.toList()

    override fun save(
        file: PantrixFile,
        onResult: (FileSaveResult) -> Unit
    ) {
        kept += file
        onResult(result)
    }
}
