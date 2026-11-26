package com.pantrixui.android.components.chart.export

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import kotlin.math.roundToInt

/**
 * This picture as a PDF file of one page: its lines and shapes as paths, its words as text. The page is as large as
 * the picture is in the units its [VectorPicture.scale] gives, each a point of the page, and everything on it is
 * written where it stands on the page ([PageUnits]).
 *
 * - **Words** are written in Helvetica, which every reader of PDF has and no file carries. It is not the typeface
 *   they were measured in where the picture was drawn: each line stands in the middle of the room it had there, as
 *   wide as Helvetica makes it, or a tenth more or less where that brings it nearer the room. Helvetica writes the
 *   letters of western Europe and of Turkish; a line with a letter it has none for is handed to [picture] and laid
 *   on the page as a picture of itself, which is not sharp at any size as the rest is. With no [picture] such a
 *   line is left out.
 * - **A run of colours** that fades to nothing is two runs: one of its colours, and one of greys that says how
 *   much of the colours there is at each point, which the page lays over them as a mask. What is under the fading
 *   shows through it, as it does on the screen.
 *
 * @param picture a line of writing as the shares of its colour in each pixel of a picture [PdfPicture.width] wide.
 */
internal fun VectorPicture.toPdf(picture: ((Words) -> PdfPicture?)? = null): ByteArray {
    val page = PdfPage(PageUnits(shrink = 1f / scale, tall = height / scale), width / scale, picture)
    var saved = 0
    steps.forEach { step ->
        when (step) {
            Save -> {
                saved++
                page.say("q")
            }

            Restore -> {
                if (saved > 0) {
                    saved--
                    page.say("Q")
                }
            }

            is Turn -> {
                page.turn(step)
            }

            is Cut -> {
                page.cut(step)
            }

            is Filled -> {
                page.fill(step)
            }

            is Stroked -> {
                page.stroke(step)
            }

            is Words -> {
                page.write(step)
            }
        }
    }
    repeat(saved) { page.say("Q") }
    return page.file()
}

/**
 * A line of writing as a picture: how much of the line's colour each pixel has, row by row from the top, a byte
 * each, in a picture [width] pixels wide and [height] tall.
 */
internal class PdfPicture(
    val width: Int,
    val height: Int,
    val shares: ByteArray
)

/**
 * Where what a picture drew stands on a page. A picture's lines go down from its top in its own pixels, and a
 * page's up from its foot in points: every number is turned into the page's as it is written, and nothing is left
 * for the page to turn. A reader of PDF that sizes a mask by what the page was turned by, as some do, has nothing
 * to size it by.
 *
 * @property shrink How many points of the page a pixel of the picture is.
 * @property tall How tall the page is, in points.
 */
internal class PageUnits(
    val shrink: Float,
    val tall: Float
) {
    fun x(of: Float): String = num(of * shrink)

    fun y(of: Float): String = num(tall - of * shrink)

    fun length(of: Float): String = num(of * shrink)

    /** A path as a page draws one: the points before the letter that says what to do with them. */
    fun traced(path: VectorPath): String = path.steps.joinToString(" ") { step ->
        when (step) {
            is MoveTo -> "${x(step.x)} ${y(step.y)} m"
            is LineTo -> "${x(step.x)} ${y(step.y)} l"
            is CurveTo -> "${x(step.x1)} ${y(step.y1)} ${x(step.x2)} ${y(step.y2)} ${x(step.x)} ${y(step.y)} c"
            ClosePath -> "h"
        }
    }

    /**
     * What the picture turned, as the page turns it: the same turn about the same point, said of points that
     * stand where the page has them and not where the picture had.
     */
    fun turned(turn: Turn): String = listOf(
        turn.a,
        -turn.b,
        -turn.c,
        turn.d,
        turn.c * tall + turn.e * shrink,
        tall * (1f - turn.d) - turn.f * shrink
    ).joinToString(" ") { num(it, SCALE_PLACES) }
}

/** What a page is made of as it is written: what is drawn on it, and what that refers to by a name. */
private class PdfPage(
    private val units: PageUnits,
    private val wide: Float,
    private val picture: ((Words) -> PdfPicture?)?
) {
    private val drawn = StringBuilder()
    private val faint = ArrayList<Float>()
    private val runs = ArrayList<Fade>()
    private val pictures = ArrayList<Pair<Color, PdfPicture>>()

    fun say(line: String) {
        drawn.append(line).append('\n')
    }

    fun turn(step: Turn) = say(units.turned(step) + " cm")

    fun cut(step: Cut) = say(units.traced(step.path) + " W n")

    /** The name of how faint what is drawn next is: a share of itself, kept once for each share. */
    private fun share(of: Float): String {
        val known = faint.indexOf(of)
        if (known >= 0) return "/G${known + 1} gs"
        faint += of
        return "/G${faint.size} gs"
    }

    private fun Color.shared(): String = if (alpha < 1f) share(alpha) + " " else ""

    private fun Color.parts(): String = listOf(red, green, blue).joinToString(" ") { num(it, COLOR_PLACES) }

    fun fill(step: Filled) {
        val rule = if (step.evenOdd) "f*" else "f"
        val path = units.traced(step.path)
        when (val ink = step.ink) {
            is Flat -> {
                say("q ${ink.color.shared()}${ink.color.parts()} rg $path $rule Q")
            }

            is Fade -> {
                runs += ink
                val cut = if (step.evenOdd) "W*" else "W"
                // The mask of how much of each colour there is, and under it the colours, inside the shape.
                say("q /M${runs.size} gs $path $cut n /S${runs.size} sh Q")
            }
        }
    }

    fun stroke(step: Stroked) {
        val ends = when (step.cap) {
            StrokeCap.Round -> 1
            StrokeCap.Square -> 2
            else -> 0
        }
        val corners = when (step.join) {
            StrokeJoin.Round -> 1
            StrokeJoin.Bevel -> 2
            else -> 0
        }
        val broken = step.dash?.joinToString(" ") { units.length(it) }.orEmpty()
        val line = "${units.length(step.width)} w $ends J $corners j [$broken] 0 d"
        say("q ${step.color.shared()}${step.color.parts()} RG $line ${units.traced(step.path)} S Q")
    }

    /**
     * A line of writing: in Helvetica where it has every letter of the line, in the middle of the room the line
     * had, and else as a picture of the line where one is to be had.
     */
    fun write(words: Words) {
        val codes = words.text.mapNotNull(::helveticaCode)
        if (codes.size == words.text.length) {
            val natural = helveticaWide(words.text, words.size, words.bold)
            val stretch = if (natural > 0f) (words.width / natural).coerceIn(NARROWEST, WIDEST) else 1f
            val left = words.x + (words.width - natural * stretch) / 2f
            val font = if (words.bold) "/F2" else "/F1"
            val hex = codes.joinToString("") { it.toString(HEX).padStart(2, '0') }
            val where = "1 0 0 1 ${units.x(left)} ${units.y(words.baseline)} Tm"
            say(
                "q ${words.color.shared()}${words.color.parts()} rg BT $font ${units.length(words.size)} Tf " +
                    "${num(stretch * PERCENT)} Tz $where <$hex> Tj ET Q"
            )
        } else {
            // A line that is no taller than nothing has no picture to lay.
            val made = picture?.takeIf { words.height > 0f }?.invoke(words) ?: return
            pictures += words.color to made
            // A picture fills the square from nought to one: as wide and as tall as the line's box, its foot at
            // the box's.
            val box = "${units.length(words.width)} 0 0 ${units.length(words.height)}"
            val at = "${units.x(words.x)} ${units.y(words.top + words.height)}"
            say("q ${words.color.shared()}$box $at cm /I${pictures.size} Do Q")
        }
    }

    /** The file: the page, what it refers to, and where each of its parts begins. */
    fun file(): ByteArray {
        val out = PdfFile()
        val content = drawn.toString().encodeToByteArray()
        val box = "[0 0 ${num(wide)} ${num(units.tall)}]"
        // The parts, numbered from one: the first seven are always there; after them three for each run of
        // colours (its colours, its greys, and the mask the greys are drawn in), and two for each picture.
        val runsFrom = FIXED_PARTS + 1
        val picturesFrom = runsFrom + runs.size * RUN_PARTS
        val masks = runs.indices.map { index ->
            val mask = runsFrom + index * RUN_PARTS + 2
            "/M${index + 1} << /SMask << /Type /Mask /S /Luminosity /G $mask 0 R >> >>"
        }
        val shares = masks + faint.mapIndexed { index, of ->
            val share = num(of, COLOR_PLACES)
            "/G${index + 1} << /ca $share /CA $share >>"
        }
        val shadings = runs.indices.joinToString(" ") { "/S${it + 1} ${runsFrom + it * RUN_PARTS} 0 R" }
        val images = pictures.indices.joinToString(" ") { "/I${it + 1} ${picturesFrom + it * 2} 0 R" }
        out.part("<< /Type /Catalog /Pages 2 0 R >>")
        out.part("<< /Type /Pages /Kids [3 0 R] /Count 1 >>")
        out.part(
            "<< /Type /Page /Parent 2 0 R /MediaBox $box /Contents 4 0 R /Resources << " +
                "/Font << /F1 5 0 R /F2 6 0 R >> /ExtGState << ${shares.joinToString(" ")} >> " +
                "/Shading << $shadings >> /XObject << $images >> >> >>"
        )
        out.part("<< /Length ${content.size} >>", content)
        out.part("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding 7 0 R >>")
        out.part("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding 7 0 R >>")
        out.part("<< /Type /Encoding /BaseEncoding /WinAnsiEncoding /Differences [$TURKISH_LETTERS] >>")
        runs.forEachIndexed { index, run ->
            val greys = runsFrom + index * RUN_PARTS + 1
            out.part(run.shading("DeviceRGB", units) { it.threeParts() })
            out.part(run.shading("DeviceGray", units) { num(it.alpha, COLOR_PLACES) })
            // The greys fill a box as large as the page: how light each point is, is how much of the colours it has.
            val fill = "/A sh".encodeToByteArray()
            out.part(
                "<< /Type /XObject /Subtype /Form /BBox $box /Group << /S /Transparency /CS /DeviceGray >> " +
                    "/Resources << /Shading << /A $greys 0 R >> >> /Length ${fill.size} >>",
                fill
            )
        }
        pictures.forEachIndexed { index, (color, made) ->
            val mask = picturesFrom + index * 2 + 1
            val dot = byteArrayOf(color.red.toByte255(), color.green.toByte255(), color.blue.toByte255())
            out.part(
                "<< /Type /XObject /Subtype /Image /Width 1 /Height 1 /ColorSpace /DeviceRGB /BitsPerComponent 8 " +
                    "/SMask $mask 0 R /Length ${dot.size} >>",
                dot
            )
            val packed = packed(made.shares)
            out.part(
                "<< /Type /XObject /Subtype /Image /Width ${made.width} /Height ${made.height} " +
                    "/ColorSpace /DeviceGray /BitsPerComponent 8 /Interpolate true /Filter /RunLengthDecode " +
                    "/Length ${packed.size} >>",
                packed
            )
        }
        return out.whole()
    }
}

/**
 * This run of colours as a PDF's shading along a line of the page, in the colour space [space]: each colour as
 * [parts] writes it there, its three colours or, as a grey, how much of it there is. A run that is mirrored is
 * written once more past its end, the other way round.
 */
private fun Fade.shading(
    space: String,
    units: PageUnits,
    parts: (Color) -> String
): String {
    val all = if (mirrored) colors + colors.reversed().drop(1) else colors
    val end = if (mirrored) to + (to - from) else to
    val pieces = all.zipWithNext { one, next ->
        "<< /FunctionType 2 /Domain [0 1] /C0 [${parts(one)}] /C1 [${parts(next)}] /N 1 >>"
    }
    val function = if (pieces.size == 1) {
        pieces.single()
    } else {
        val bounds = (1 until pieces.size).joinToString(" ") { num(it.toFloat() / pieces.size, COLOR_PLACES) }
        val encode = pieces.joinToString(" ") { "0 1" }
        "<< /FunctionType 3 /Domain [0 1] /Functions [${pieces.joinToString(" ")}] /Bounds [$bounds] " +
            "/Encode [$encode] >>"
    }
    val line = "${units.x(from.x)} ${units.y(from.y)} ${units.x(end.x)} ${units.y(end.y)}"
    return "<< /ShadingType 2 /ColorSpace /$space /Coords [$line] /Function $function /Extend [true true] >>"
}

private fun Color.threeParts(): String = listOf(red, green, blue).joinToString(" ") { num(it, COLOR_PLACES) }

private fun Float.toByte255(): Byte = (this * BYTE).roundToInt().coerceIn(0, BYTE).toByte()

/**
 * [bytes] packed by runs, as a PDF's `RunLengthDecode` unpacks them: a run of one byte two to 128 times as a count
 * and the byte, and what does not repeat as a count and the bytes themselves, 128 of them at the most. A line of
 * writing is mostly nothing, and packs to a few bytes a row.
 */
internal fun packed(bytes: ByteArray): ByteArray {
    val out = ArrayList<Byte>(bytes.size / 2 + 2)
    var at = 0
    while (at < bytes.size) {
        var run = 1
        while (at + run < bytes.size && run < LONGEST_RUN && bytes[at + run] == bytes[at]) run++
        if (run > 1) {
            out += (TWO_RUNS + 1 - run).toByte()
            out += bytes[at]
            at += run
        } else {
            // As far as the next two that are the same, which are worth a run of their own.
            var end = at + 1
            while (end < bytes.size && end - at < LONGEST_RUN && !bytes.repeatsAt(end)) end++
            out += (end - at - 1).toByte()
            for (index in at until end) out += bytes[index]
            at = end
        }
    }
    out += END_OF_DATA.toByte()
    return out.toByteArray()
}

/** Whether the byte at [index] is followed by one like it. */
private fun ByteArray.repeatsAt(index: Int): Boolean = index + 1 < size && this[index] == this[index + 1]

/** A PDF file as it is put together: its parts one after another, and where in the file each begins. */
private class PdfFile {
    private val chunks = ArrayList<ByteArray>()
    private val starts = ArrayList<Int>()
    private var size = 0

    init {
        add("%PDF-1.4\n".encodeToByteArray())
    }

    private fun add(bytes: ByteArray) {
        chunks += bytes
        size += bytes.size
    }

    /** A part of the file: what it says of itself, and where it has one, the stream of bytes it holds. */
    fun part(
        says: String,
        stream: ByteArray? = null
    ) {
        starts += size
        add("${starts.size} 0 obj\n$says\n".encodeToByteArray())
        if (stream != null) {
            add("stream\n".encodeToByteArray())
            add(stream)
            add("\nendstream\n".encodeToByteArray())
        }
        add("endobj\n".encodeToByteArray())
    }

    /** The file, closed by the table of where its parts begin. */
    fun whole(): ByteArray {
        val table = size
        val rows = starts.joinToString("") { it.toString().padStart(OFFSET_DIGITS, '0') + " 00000 n \n" }
        val head = "xref\n0 ${starts.size + 1}\n" + "0".repeat(OFFSET_DIGITS) + " 65535 f \n"
        val foot = "trailer\n<< /Size ${starts.size + 1} /Root 1 0 R >>\nstartxref\n$table\n%%EOF\n"
        add((head + rows + foot).encodeToByteArray())
        val file = ByteArray(size)
        var at = 0
        chunks.forEach { chunk ->
            chunk.copyInto(file, at)
            at += chunk.size
        }
        return file
    }
}

private const val PERCENT = 100f

/** How much narrower and wider than Helvetica draws them a line's letters are made, to fill the room it had. */
private const val NARROWEST = 0.9f
private const val WIDEST = 1.1f
private const val HEX = 16
private const val BYTE = 255
private const val SCALE_PLACES = 5
private const val COLOR_PLACES = 4

/** How many parts every file has before its runs of colour and its pictures. */
private const val FIXED_PARTS = 7

/** How many parts a run of colours is: its colours, its greys, and the mask the greys are drawn in. */
private const val RUN_PARTS = 3

/** The longest run, and the longest stretch of bytes that do not repeat, that one count can tell. */
private const val LONGEST_RUN = 128
private const val TWO_RUNS = 256
private const val END_OF_DATA = 128

/** How many digits tell where a part begins. */
private const val OFFSET_DIGITS = 10
