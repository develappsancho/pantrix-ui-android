package com.pantrixui.android.components.chart.export

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.text.drawText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartWriting
import com.pantrixui.android.components.chart.common.LegendEntry
import com.pantrixui.android.components.chart.common.SWATCH_HEIGHT
import com.pantrixui.android.components.chart.common.drawSwatch
import com.pantrixui.android.components.chart.common.sampleIn
import kotlin.math.ceil
import kotlin.math.roundToInt

/**
 * A chart as it is taken out of the app: what draws it, in a box of [size] pixels at the [density] it was laid out
 * at on the screen. The same drawing makes each kind of file, so that a PNG, an SVG and a PDF of a chart are one
 * picture.
 */
internal class ChartPicture(
    val size: Size,
    val density: Density,
    val direction: LayoutDirection,
    val draw: DrawScope.() -> Unit
) {
    /** The picture as pixels, [scale] of them to a dp, in a PNG file. */
    fun toPng(scale: Float): ByteArray {
        val by = scale / density.density
        val wide = (size.width * by).roundToInt().coerceAtLeast(1)
        val tall = (size.height * by).roundToInt().coerceAtLeast(1)
        val image = ImageBitmap(wide, tall)
        // Drawn at the screen's density, where it was laid out, and made larger or smaller as a whole.
        val canvas = Canvas(image).apply { scale(by, by) }
        CanvasDrawScope().draw(density, direction, canvas, size, draw)
        return image.toPng()
    }

    /** The picture as its lines, shapes and words. */
    fun kept(): VectorPicture {
        val canvas = VectorCanvas()
        CanvasDrawScope().draw(density, direction, canvas, size, draw)
        return VectorPicture(size.width, size.height, density.density, canvas.steps)
    }

    fun toSvg(): ByteArray = kept().toSvg().encodeToByteArray()

    fun toPdf(): ByteArray = kept().toPdf { words -> pictureOf(words) }

    /** The file of the kind [format], named [name] and its ending. */
    fun file(
        format: ChartExportFormat,
        name: String,
        scale: Float
    ): ChartExportFile {
        val bytes = when (format) {
            ChartExportFormat.Png -> toPng(scale)
            ChartExportFormat.Svg -> toSvg()
            ChartExportFormat.Pdf -> toPdf()
        }
        return ChartExportFile("$name.${format.ending}", format.mimeType, format, bytes)
    }

    /**
     * A line of writing as a picture of itself, [SHARPER] times as sharp as the screen it was laid out for: how
     * much of its colour each pixel has. For a file that has no letters for the line.
     */
    private fun pictureOf(words: Words): PdfPicture? {
        val laid = words.laid?.takeIf { it.size.width > 0 && it.size.height > 0 } ?: return null
        val wide = ceil(laid.size.width * SHARPER).toInt()
        val tall = ceil(laid.size.height * SHARPER).toInt()
        val image = ImageBitmap(wide, tall)
        val canvas = Canvas(image).apply { scale(SHARPER, SHARPER) }
        val box = Size(laid.size.width.toFloat(), laid.size.height.toFloat())
        CanvasDrawScope().draw(density, LayoutDirection.Ltr, canvas, box) { drawText(laid, Color.Black) }
        val pixels = IntArray(wide * tall)
        image.readPixels(pixels)
        return PdfPicture(wide, tall, ByteArray(pixels.size) { (pixels[it] ushr ALPHA_SHIFT).toByte() })
    }
}

/**
 * The rows a legend's entries stand in under a picture [wide] wide, each entry as wide as [widths] says and [gap]
 * from the next: as many to a row as have room, in their order, and an entry wider than the picture in a row of
 * its own. Each row is the places of its entries among them all.
 */
internal fun legendRows(
    widths: List<Float>,
    wide: Float,
    gap: Float
): List<List<Int>> {
    val rows = ArrayList<MutableList<Int>>()
    var taken = 0f
    widths.forEachIndexed { index, width ->
        val more = if (rows.isEmpty() || rows.last().isEmpty()) width else taken + gap + width
        if (rows.isEmpty() || (rows.last().isNotEmpty() && more > wide)) {
            rows += mutableListOf(index)
            taken = width
        } else {
            rows.last() += index
            taken = more
        }
    }
    return rows
}

/**
 * The picture of a chart whose plot [plot] draws in a box [box] large, as it was laid out on the screen at
 * [density]: on [ground], or on nothing where that has nothing of itself, with [padding] round it on every side, and
 * [under] the plot what stands there.
 */
internal fun pictureOf(
    box: IntSize,
    density: Density,
    direction: LayoutDirection,
    ground: Color,
    padding: Dp,
    under: PicturePart?,
    plot: DrawScope.() -> Unit
): ChartPicture {
    val wide = box.width.toFloat()
    val tall = box.height.toFloat()
    val edge = with(density) { padding.toPx() }
    val below = under?.height(wide, density) ?: 0f
    val whole = Size(wide + 2 * edge, tall + below + 2 * edge)
    return ChartPicture(whole, density, direction) {
        if (ground.alpha > 0f) drawRect(ground)
        // The plot is drawn in a box as large as its own on the screen, what stands under it in the rest.
        inset(left = edge, top = edge, right = edge, bottom = edge + below) { plot() }
        if (under != null) inset(edge) { with(under) { draw(top = tall) } }
    }
}

/**
 * What a chart's picture is made at and on: the [density] and the reading [direction] of the screen the chart was
 * laid out on, what the reader was given in [export], and the [ground] the picture stands on.
 */
internal class PictureOf(
    val density: Density,
    val direction: LayoutDirection,
    val export: ChartExport,
    val ground: Color
) {
    /** The picture of a plot [box] large that [plot] draws, with [under] it what stands there. */
    fun picture(
        box: IntSize,
        under: PicturePart?,
        plot: DrawScope.() -> Unit
    ): ChartPicture = pictureOf(box, density, direction, ground, export.padding, under, plot)
}

/** What stands under a chart in its picture: its legend, or the scale its colours are read by. */
internal interface PicturePart {
    /** How much taller it makes a picture [wide] wide, drawn at [density]. */
    fun height(
        wide: Float,
        density: Density
    ): Float

    /** Draws it under [top], across the picture's width. */
    fun DrawScope.draw(top: Float)
}

/**
 * A legend as a picture has it: the entries in rows under what is drawn above [top], each row in the middle of the
 * picture's width, each entry the sample of its series and its name. A series that was taken out of the chart is
 * drawn faint, as it is on the screen.
 */
internal class PictureLegend(
    private val entries: List<LegendEntry>,
    private val look: ChartLook,
    private val writing: ChartWriting
) : PicturePart {
    /** How much taller the legend makes a picture [wide] wide, drawn at [density]: nothing, with no entries. */
    override fun height(
        wide: Float,
        density: Density
    ): Float = with(density) {
        if (entries.isEmpty()) 0f else look.style.legendGap.toPx() + rows(wide).size * row() - ROW_GAP.toPx()
    }

    private fun Density.widths(): List<Float> = entries.map { entry ->
        look.style.swatchSize.toPx() + look.style.swatchGap.toPx() + writing.size(entry.name).width
    }

    private fun Density.rows(wide: Float): List<List<Int>> = legendRows(widths(), wide, look.style.legendItemGap.toPx())

    /**
     * How tall a row is: as tall as the tallest of the names, which a script with marks above and under its line
     * makes taller than another, and no less than a sample.
     */
    private fun Density.tall(): Float =
        maxOf(SWATCH_HEIGHT.toPx(), entries.maxOf { writing.size(it.name).height }.toFloat())

    /** A row with the room under it. */
    private fun Density.row(): Float = tall() + ROW_GAP.toPx()

    /** Draws the legend under [top]. */
    override fun DrawScope.draw(top: Float) {
        if (entries.isEmpty()) return
        val widths = widths()
        val gap = look.style.legendItemGap.toPx()
        val sample = Size(look.style.swatchSize.toPx(), SWATCH_HEIGHT.toPx())
        val tall = tall()
        rows(size.width).forEachIndexed { line, row ->
            val across = row.sumOf { widths[it].toDouble() }.toFloat() + gap * (row.size - 1)
            var x = ((size.width - across) / 2f).coerceAtLeast(0f)
            val y = top + look.style.legendGap.toPx() + line * row()
            row.forEach { index ->
                val entry = entries[index]
                val ink = if (entry.shown) look.paint.label else look.paint.disabled
                val (swatch, color) = entry.sampleIn(look.paint)
                val at = Offset(if (layoutDirection == LayoutDirection.Rtl) x + widths[index] - sample.width else x, y)
                inset(
                    left = at.x,
                    top = at.y + (tall - sample.height) / 2f,
                    right = size.width - at.x - sample.width,
                    bottom = size.height - at.y - (tall + sample.height) / 2f
                ) {
                    val style = look.style
                    drawSwatch(swatch, color, style.lineWidth.toPx(), style.markerSize.toPx(), look.paint.ground)
                }
                val name = writing.layout(entry.name)
                val after = sample.width + look.style.swatchGap.toPx()
                val left = if (layoutDirection == LayoutDirection.Rtl) x else x + after
                drawWords(name, ink, Offset(left.roundToInt().toFloat(), y + (tall - name.size.height) / 2f))
                x += widths[index] + gap
            }
        }
    }
}

/** How many times as sharp as the screen a line of writing is drawn for a file that has no letters for it. */
private const val SHARPER = 4f
private const val ALPHA_SHIFT = 24

/** Between two rows of a picture's legend. */
private val ROW_GAP = 4.dp
