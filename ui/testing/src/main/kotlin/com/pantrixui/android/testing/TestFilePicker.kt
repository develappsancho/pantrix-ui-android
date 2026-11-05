package com.pantrixui.android.testing

import com.pantrixui.android.foundation.files.FilePickRequest
import com.pantrixui.android.foundation.files.FilePicker
import com.pantrixui.android.foundation.files.PantrixFile

/**
 * A file picker of the test's own: it answers a pick with the [files] the test gives it, as a user who chooses them,
 * and keeps what each pick asked for. It answers with the files of the kinds the pick shows and no others, and with
 * the first of them alone where the pick takes one, as the system's picker lets a user choose; with none of those it
 * does not answer, as a user who closes the picker. [PantrixTestTheme] gives it to the screen in the place of the
 * system's, so that no window of the system opens.
 *
 * ```
 * val picker = TestFilePicker(listOf(PantrixFile("offer.pdf", bytes)))
 * setContent { PantrixTestTheme(filePicker = picker) { OfferScreen() } }
 * onPantrixNode("FileDrop", "offer").performClick()
 * assertEquals(listOf(PantrixFileType.Pdf), picker.requests.single().accept)
 * ```
 *
 * @property files what a user chooses at a pick, until the test gives others.
 */
public class TestFilePicker(
    public var files: List<PantrixFile> = emptyList()
) : FilePicker {
    private val asked = mutableListOf<FilePickRequest>()

    /** Every pick asked for since the picker was made, in order: the kinds of file it showed and how many it took. */
    public val requests: List<FilePickRequest>
        get() = asked.toList()

    override fun pick(
        request: FilePickRequest,
        onPicked: (List<PantrixFile>) -> Unit
    ) {
        asked += request
        val shown = files.filter(request::accepts)
        val chosen = if (request.multiple) shown else shown.take(1)
        if (chosen.isNotEmpty()) onPicked(chosen)
    }
}
