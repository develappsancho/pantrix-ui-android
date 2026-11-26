package com.pantrixui.android.components.chart.export

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** A kind of file a chart is taken out of the app as. */
public enum class ChartExportFormat {
    /** A picture of pixels: what every app shows, and no sharper than it was made. */
    Png,

    /** A picture of lines and shapes, sharp at any size: what a browser and a drawing program open. */
    Svg,

    /** A page of lines and shapes, sharp at any size: what is printed and put into a report. */
    Pdf
}

/**
 * What lets a reader take a chart out of the app as a file: given to a chart as its `export`, it puts a button
 * among the chart's own, which makes the file and hands it to [onExport]. A chart that is given none has no such
 * button, and nothing of this is there.
 *
 * The chart makes the file and does nothing with it: where a file goes is the app's to say. An app shares it, saves
 * it where the reader chooses, or sends it on: what [onExport] is handed has the file's name, its type and its bytes,
 * which is what each of those ways takes.
 *
 * The file shows the chart as it is on the screen, with what the reader has done to it: the series they have taken
 * out are out, and of a chart that is looked at closer it shows the part in view. The place that is pointed at and
 * its tooltip are not in it, nor are the chart's buttons; the legend stands under the plot.
 *
 * ```
 * PantrixLineChart(
 *     data = months,
 *     x = { it.name },
 *     values = revenue,
 *     export = ChartExport(fileName = "revenue") { file -> share(file.name, file.mimeType, file.bytes) }
 * )
 * ```
 *
 * @property formats The kinds of file the reader chooses from, in the order they are offered. One kind alone is
 *   made at the press of the button, with no choice to make.
 * @property fileName What the file is called, without the ending its kind adds.
 * @property scale How many pixels a PNG has to each dp of the chart: two is twice as sharp as a screen that has
 *   one. An SVG and a PDF are as large as the chart is in dp, and sharp at any size.
 * @property background What the file's picture stands on. Unspecified, the theme's `background`: a chart has no
 *   fill of its own, and its words are written to be read on the theme's grounds. `Color.Transparent` leaves the
 *   picture with nothing under it.
 * @property padding The room the picture leaves around the chart on every side, in its [background]: a chart's
 *   own box ends where its words do, and a picture cut there has them at its very edge. 12dp unless given.
 * @property onExport Handed the file once it is made.
 */
@Immutable
public class ChartExport(
    public val formats: List<ChartExportFormat> = ChartExportFormat.entries,
    public val fileName: String = "chart",
    public val scale: Float = 2f,
    public val background: Color = Color.Unspecified,
    public val padding: Dp = EXPORT_PADDING,
    public val onExport: (ChartExportFile) -> Unit
) {
    init {
        require(formats.isNotEmpty()) { "A chart is exported as one kind of file at the least" }
        require(scale > 0f) { "A picture has some pixels to a dp: $scale" }
        require(padding >= 0.dp) { "The room around a picture is none at the least: $padding" }
    }

    override fun equals(other: Any?): Boolean = this === other ||
        (other is ChartExport && all == other.all && onExport == other.onExport)

    override fun hashCode(): Int = all.hashCode()

    override fun toString(): String =
        "ChartExport(formats=$formats, fileName=$fileName, scale=$scale, background=$background, padding=$padding)"

    private val all: List<Any> get() = listOf(formats, fileName, scale, background, padding)
}

/**
 * A chart as a file.
 *
 * @property name The file's name, with the ending of its kind: `revenue.svg`.
 * @property mimeType Its type as the web names types: `image/png`, `image/svg+xml` or `application/pdf`.
 * @property format Its kind.
 * @property bytes What is in it. An SVG is text, in UTF-8.
 */
public class ChartExportFile(
    public val name: String,
    public val mimeType: String,
    public val format: ChartExportFormat,
    public val bytes: ByteArray
) {
    override fun toString(): String = "ChartExportFile(name=$name, mimeType=$mimeType, ${bytes.size} bytes)"
}

/** The room a picture leaves around its chart unless it is given its own. */
private val EXPORT_PADDING: Dp = 12.dp

/** The ending a file of this kind has, and its type. */
internal val ChartExportFormat.ending: String
    get() = when (this) {
        ChartExportFormat.Png -> "png"
        ChartExportFormat.Svg -> "svg"
        ChartExportFormat.Pdf -> "pdf"
    }

internal val ChartExportFormat.mimeType: String
    get() = when (this) {
        ChartExportFormat.Png -> "image/png"
        ChartExportFormat.Svg -> "image/svg+xml"
        ChartExportFormat.Pdf -> "application/pdf"
    }
