package com.pantrixui.android.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.PaintingStyle
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.pantrixui.android.components.chart.export.ClosePath
import com.pantrixui.android.components.chart.export.CurveTo
import com.pantrixui.android.components.chart.export.Cut
import com.pantrixui.android.components.chart.export.Fade
import com.pantrixui.android.components.chart.export.Filled
import com.pantrixui.android.components.chart.export.Flat
import com.pantrixui.android.components.chart.export.LineTo
import com.pantrixui.android.components.chart.export.MoveTo
import com.pantrixui.android.components.chart.export.PathBuilder
import com.pantrixui.android.components.chart.export.PdfPicture
import com.pantrixui.android.components.chart.export.Restore
import com.pantrixui.android.components.chart.export.Save
import com.pantrixui.android.components.chart.export.Stroked
import com.pantrixui.android.components.chart.export.Turn
import com.pantrixui.android.components.chart.export.VectorCanvas
import com.pantrixui.android.components.chart.export.VectorPicture
import com.pantrixui.android.components.chart.export.VectorStep
import com.pantrixui.android.components.chart.export.Words
import com.pantrixui.android.components.chart.export.arcPath
import com.pantrixui.android.components.chart.export.escaped
import com.pantrixui.android.components.chart.export.helveticaCode
import com.pantrixui.android.components.chart.export.helveticaWide
import com.pantrixui.android.components.chart.export.helveticaWidth
import com.pantrixui.android.components.chart.export.kept
import com.pantrixui.android.components.chart.export.legendRows
import com.pantrixui.android.components.chart.export.num
import com.pantrixui.android.components.chart.export.ovalPath
import com.pantrixui.android.components.chart.export.packed
import com.pantrixui.android.components.chart.export.rectPath
import com.pantrixui.android.components.chart.export.roundRectPath
import com.pantrixui.android.components.chart.export.toPdf
import com.pantrixui.android.components.chart.export.toSvg
import com.pantrixui.android.components.chart.export.written
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.math.tan
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A picture kept as what was drawn, and the files written from it: the canvas that keeps lines, shapes and words,
 * the SVG and the PDF that are made of them, and the small things both are written with.
 */
@RunWith(RobolectricTestRunner::class)
class ChartExportFilesTest {
    private val red = Color(red = 1f, green = 0f, blue = 0f)
    private val blue = Color(red = 0f, green = 0f, blue = 1f)

    /**
     * What [draw] draws in a box a hundred by fifty, as a canvas that keeps it has it: between the save and the
     * restore a draw scope puts around all it draws.
     */
    private fun kept(draw: DrawScope.() -> Unit): List<VectorStep> {
        val canvas = VectorCanvas()
        CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, canvas, Size(100f, 50f), draw)
        assertEquals(Save to Restore, canvas.steps.first() to canvas.steps.last())
        return canvas.steps.drop(1).dropLast(1)
    }

    private fun picture(
        vararg steps: VectorStep,
        scale: Float = 1f
    ): VectorPicture = VectorPicture(width = 100f, height = 50f, scale = scale, steps = steps.toList())

    /** A number is written the same on every platform: as short as it can be, and never as a power of ten. */
    @Test
    fun a_number_is_written_short_and_the_same_everywhere() {
        assertEquals("5", num(5f))
        assertEquals("5.5", num(5.5f))
        assertEquals("0.25", num(0.25f))
        assertEquals("0.33", num(1f / 3f))
        assertEquals("0.67", num(2f / 3f), "rounded, not cut")
        assertEquals("-12.1", num(-12.1f))
        assertEquals("0", num(-0.001f), "nothing has no sign")
        assertEquals("0", num(0f))
        assertEquals("1000000", num(1_000_000f))
        assertEquals("0.00002", num(0.00002f, places = 5))
        assertEquals("0", num(0.00002f), "too small for two places")
        assertEquals("3", num(2.999f))
        assertEquals("0.33333", num(1f / 3f, places = 5))
        assertEquals("0", num(Float.NaN))
        assertEquals("0", num(Float.POSITIVE_INFINITY))
        assertEquals("7", num(7.4f, places = 0))
    }

    /** The five signs that mean something to XML are written as what stands for them, and nothing else is. */
    @Test
    fun the_signs_of_xml_are_written_as_what_stands_for_them() {
        assertEquals("a &lt; b &amp; c &gt; d", escaped("a < b & c > d"))
        assertEquals("&quot;it&apos;s&quot;", escaped("\"it's\""))
        assertEquals("Şubat (₺) 100%", escaped("Şubat (₺) 100%"))
        assertEquals("", escaped(""))
    }

    /** A path is its steps: built one after another, a curve by one point kept as the same curve by two. */
    @Test
    fun a_path_is_built_step_by_step() {
        val path = PathBuilder().moveTo(0f, 0f).lineTo(30f, 0f).quadTo(60f, 0f, 60f, 30f).close().build()
        assertEquals(listOf(MoveTo(0f, 0f), LineTo(30f, 0f)), path.steps.take(2))
        assertTrue(path.steps[2] is CurveTo && path.steps[3] == ClosePath && path.steps.size == 4, "${path.steps}")
        // As it is written, to two places: two thirds of the way are not the same number in a browser.
        assertEquals("M0 0 L30 0 C50 0 60 10 60 30 Z", path.written())
        // A line back to where the path began says nothing that closing it does not.
        val back = PathBuilder().moveTo(1f, 2f).lineTo(9f, 2f).lineTo(9f, 8f).lineTo(1f, 2f).close().build()
        assertEquals("M1 2 L9 2 L9 8 Z", back.written())
        // After it is closed a path stands where it began: the next curve by one point starts from there.
        val again = PathBuilder().moveTo(9f, 9f).lineTo(40f, 9f).close().quadTo(9f, 39f, 39f, 39f).build()
        assertEquals("M9 9 L40 9 Z C9 29 19 39 39 39", again.written())
        // And after a curve it stands where the curve ended.
        val after = PathBuilder().moveTo(0f, 0f).curveTo(0f, 5f, 5f, 10f, 10f, 10f).quadTo(20f, 10f, 20f, 20f).build()
        assertEquals("M0 0 C0 5 5 10 10 10 C16.67 10 20 13.33 20 20", after.written())
    }

    /** A rectangle, a round one, an oval and an arc are paths: four corners, or curves that go round. */
    @Test
    fun the_shapes_are_paths() {
        val box = Rect(10f, 20f, 50f, 40f)
        assertEquals("M10 20 L50 20 L50 40 L10 40 Z", rectPath(box).written())
        assertEquals(rectPath(box), roundRectPath(box, radiusX = 0f, radiusY = 5f), "no corner to round")
        val round = roundRectPath(box, radiusX = 4f, radiusY = 4f)
        assertEquals(MoveTo(14f, 20f), round.steps.first())
        assertEquals(4, round.steps.count { it is CurveTo }, "a curve at each corner")
        assertEquals(LineTo(46f, 20f), round.steps[1], "the top side, between its two corners")
        // A corner is no rounder than half its side: a radius of a hundred on a side of twenty is ten.
        val pill = roundRectPath(box, radiusX = 100f, radiusY = 100f)
        assertEquals(MoveTo(30f, 20f), pill.steps.first(), "half of forty in from the left")
        assertEquals(ovalPath(box), pill)
        // Each corner is a quarter of an oval, pulled round by two points 0.4477 of its radius from the corner.
        val card = roundRectPath(Rect(0f, 0f, 100f, 50f), radiusX = 10f, radiusY = 20f)
        assertEquals(
            "M10 0 L90 0 C95.52 0 100 8.95 100 20 L100 30 C100 41.05 95.52 50 90 50 " +
                "L10 50 C4.48 50 0 41.05 0 30 L0 20 C0 8.95 4.48 0 10 0 Z",
            card.written()
        )
        // An oval's corners leave nothing of its sides: four curves and nothing straight. A pill has two sides.
        assertEquals(
            "M50 0 C77.61 0 100 11.19 100 25 C100 38.81 77.61 50 50 50 C22.39 50 0 38.81 0 25 C0 11.19 22.39 0 50 0 Z",
            ovalPath(Rect(0f, 0f, 100f, 50f)).written()
        )
        assertEquals(
            "M10 0 C15.52 0 20 4.48 20 10 L20 40 C20 45.52 15.52 50 10 50 C4.48 50 0 45.52 0 40 L0 10 " +
                "C0 4.48 4.48 0 10 0 Z",
            roundRectPath(Rect(0f, 0f, 20f, 50f), radiusX = 10f, radiusY = 10f).written()
        )
        // The top of an oval's right-hand quarter ends at the middle of its right side.
        val quarter = pill.steps.filterIsInstance<CurveTo>().first()
        assertEquals(50f to 30f, quarter.x to quarter.y)
        // A quarter of a circle from three o'clock goes down to six, pulled round by two points.
        val arc = arcPath(Rect(0f, 0f, 20f, 20f), start = 0f, sweep = 90f, toCentre = false)
        assertEquals(MoveTo(20f, 10f), arc.steps.first())
        val curve = arc.steps.single { it is CurveTo } as CurveTo
        assertTrue(abs(curve.x - 10f) < HAIR && abs(curve.y - 20f) < HAIR, "the arc ends at six o'clock: $curve")
        assertTrue(abs(curve.x1 - 20f) < HAIR && abs(curve.y1 - 15.52f) < 0.01f, "pulled down from three: $curve")
        // A whole turn is four pieces, and a slice has its two lines to the middle.
        val slice = arcPath(Rect(0f, 0f, 20f, 20f), start = 0f, sweep = 360f, toCentre = true)
        assertEquals(4, slice.steps.count { it is CurveTo })
        assertEquals(listOf(MoveTo(10f, 10f), LineTo(20f, 10f)), slice.steps.take(2))
        assertEquals(ClosePath, slice.steps.last())
        // A quarter of a circle, and half an oval from six o'clock round to twelve as a slice: two pieces, each
        // pulled round by the oval's own two radii.
        val wide = Rect(0f, 0f, 100f, 100f)
        assertEquals("M100 50 C100 77.61 77.61 100 50 100", arcPath(wide, 0f, 90f, toCentre = false).written())
        val half = arcPath(Rect(0f, 0f, 100f, 50f), start = 90f, sweep = 180f, toCentre = true)
        assertEquals("M50 25 L50 50 C22.39 50 0 38.81 0 25 C0 11.19 22.39 0 50 0 Z", half.written())
        // A piece is a quarter turn at the most: a degree more is two pieces.
        assertEquals(2, arcPath(wide, 0f, 91f, toCentre = false).steps.count { it is CurveTo })
        // Against the clock an arc goes up from three to twelve.
        val back = arcPath(Rect(0f, 0f, 20f, 20f), start = 0f, sweep = -90f, toCentre = false)
        val up = back.steps.single { it is CurveTo } as CurveTo
        assertTrue(abs(up.x - 10f) < HAIR && abs(up.y) < HAIR, "an arc against the clock ends at twelve: $up")
    }

    /**
     * A canvas that keeps what is drawn keeps a shape as a path and what it is filled or stroked with: its colour
     * with how much of it there is, a line's width, its ends, its corners and its dashes.
     */
    @Test
    fun a_canvas_keeps_what_is_drawn_on_it() {
        val dashes = PathEffect.dashPathEffect(floatArrayOf(4f, 2f))
        var canvas: VectorCanvas? = null
        val steps = kept {
            val own = drawContext.canvas as VectorCanvas
            canvas = own
            own.dashed(dashes, listOf(4f, 2f))
            drawRect(red, Offset(10f, 5f), Size(30f, 20f))
            val faint = blue.copy(alpha = 0.5f)
            drawLine(faint, Offset(0f, 0f), Offset(100f, 50f), strokeWidth = 3f, cap = StrokeCap.Round)
            drawLine(blue, Offset(0f, 10f), Offset(100f, 10f), strokeWidth = 2f, pathEffect = dashes)
            drawCircle(red, radius = 5f, center = Offset(50f, 25f), style = Stroke(1f, join = StrokeJoin.Bevel))
            drawRoundRect(blue, Offset(0f, 0f), Size(20f, 10f), CornerRadius(2f))
        }
        assertEquals(Filled(rectPath(Rect(10f, 5f, 40f, 25f)), Flat(red)), steps[0])
        val line = steps[1] as Stroked
        assertEquals("M0 0 L100 50", line.path.written())
        assertEquals(listOf<Any?>(3f, StrokeCap.Round, null), listOf(line.width, line.cap, line.dash))
        assertEquals(0.5f, line.color.alpha, 0.01f, "how much of the line's colour there is")
        assertEquals(listOf(4f, 2f), (steps[2] as Stroked).dash, "the dashes the canvas was told of")
        val ring = steps[3] as Stroked
        assertEquals(StrokeJoin.Bevel to 1f, ring.join to ring.width)
        assertEquals(ovalPath(Rect(45f, 20f, 55f, 30f)), ring.path)
        assertEquals(Filled(roundRectPath(Rect(0f, 0f, 20f, 10f), 2f, 2f), Flat(blue)), steps[4])
        assertEquals(5, steps.size)
    }

    /**
     * A canvas keeps the rule a path is filled by, what is cut off by a path but not what is cut out, a picture
     * made larger or leaning, and points as the lines and the dots they are drawn as.
     */
    @Test
    fun a_canvas_keeps_rules_sizes_and_points() {
        val ring = Path().apply {
            fillType = PathFillType.EvenOdd
            moveTo(3f, 7f)
            lineTo(10f, 7f)
            lineTo(10f, 20f)
            close()
        }
        val open = Path().apply {
            moveTo(3f, 7f)
            lineTo(10f, 7f)
        }
        val pairs = listOf(Offset(0f, 0f), Offset(10f, 0f), Offset(20f, 5f), Offset(30f, 5f))
        val steps = kept {
            drawPath(ring, red)
            drawPath(open, red)
            clipPath(ring) { drawRect(blue) }
            clipPath(open, ClipOp.Difference) { drawRect(blue) }
            scale(scaleX = 2f, scaleY = 3f, pivot = Offset.Zero) { drawRect(blue) }
            drawPoints(pairs, PointMode.Lines, red, strokeWidth = 2f)
        }
        val first = steps[0] as Filled
        val second = steps[1] as Filled
        assertEquals("M3 7 L10 7 L10 20 Z" to true, first.path.written() to first.evenOdd)
        assertEquals("M3 7 L10 7" to false, second.path.written() to second.evenOdd)
        assertEquals(listOf(Cut(ring.kept())), steps.filterIsInstance<Cut>(), "what is cut out is not kept")
        assertTrue(Turn(a = 2f, b = 0f, c = 0f, d = 3f, e = 0f, f = 0f) in steps, "made larger: $steps")
        assertEquals(listOf("M0 0 L10 0", "M20 5 L30 5"), steps.takeLast(2).map { (it as Stroked).path.written() })
        // Points in a row are joined one to the next, points alone are dots, and one left over is left out.
        val canvas = VectorCanvas()
        val paint = Paint().apply {
            style = PaintingStyle.Stroke
            strokeWidth = 2f
            color = blue
        }
        canvas.drawPoints(PointMode.Polygon, listOf(Offset(0f, 0f), Offset(10f, 0f), Offset(10f, 10f)), paint)
        canvas.drawPoints(PointMode.Points, listOf(Offset(4f, 4f)), paint)
        canvas.drawPoints(PointMode.Lines, listOf(Offset(0f, 0f), Offset(1f, 1f), Offset(2f, 2f)), paint)
        canvas.drawRawPoints(PointMode.Lines, floatArrayOf(0f, 0f, 5f, 5f, 9f), paint)
        assertEquals(
            listOf("M0 0 L10 0", "M10 0 L10 10", "M4 4 L4 4", "M0 0 L1 1", "M0 0 L5 5"),
            canvas.steps.map { (it as Stroked).path.written() }
        )
        canvas.skew(sx = 0.5f, sy = 0.25f)
        assertEquals(Turn(a = 1f, b = tan(0.25f), c = tan(0.5f), d = 1f, e = 0f, f = 0f), canvas.steps.last())
        // A run of colours told beside a path goes by the path's rule too.
        val told = VectorCanvas().apply {
            fill(ring, Flat(red))
            fill(open, Flat(red))
        }
        assertEquals(listOf(true, false), told.steps.map { (it as Filled).evenOdd })
    }

    /** What is cut off and what is turned is kept between a save and its restore, in the order it was done. */
    @Test
    fun a_canvas_keeps_what_is_cut_off_and_turned() {
        val steps = kept {
            clipRect(left = 10f, top = 0f, right = 60f, bottom = 50f) { drawRect(red) }
            translate(left = 5f, top = 7f) { drawRect(blue, size = Size(1f, 1f)) }
            rotate(degrees = 90f, pivot = Offset.Zero) { drawRect(blue, size = Size(1f, 1f)) }
        }
        assertEquals(Save, steps[0])
        assertEquals(Cut(rectPath(Rect(10f, 0f, 60f, 50f))), steps[1])
        assertTrue(steps[2] is Filled)
        assertEquals(Restore, steps[3])
        assertTrue(Turn(a = 1f, b = 0f, c = 0f, d = 1f, e = 5f, f = 7f) in steps, "a move")
        val quarter = steps.filterIsInstance<Turn>().single { abs(it.b - 1f) < HAIR }
        val turned = abs(quarter.a) < HAIR && abs(quarter.c + 1f) < HAIR && abs(quarter.d) < HAIR
        assertTrue(turned, "a quarter turn: $quarter")
        assertEquals(steps.count { it == Save }, steps.count { it == Restore }, "every save is undone")
    }

    /** A path of the platform's is kept as its steps, a curve of its own kind as the curve it draws. */
    @Test
    fun a_path_of_the_platform_is_kept_as_its_steps() {
        val path = Path().apply {
            moveTo(0f, 0f)
            lineTo(30f, 0f)
            quadraticTo(60f, 0f, 60f, 30f)
            cubicTo(60f, 40f, 50f, 50f, 40f, 50f)
            close()
        }
        val steps = kept { drawPath(path, red) }
        val filled = steps.single() as Filled
        assertEquals("M0 0 L30 0 C50 0 60 10 60 30 C60 40 50 50 40 50 Z", filled.path.written())
        assertEquals(Flat(red), filled.ink)
        // A run of colours, which a paint does not say, is told to the canvas beside the path.
        val canvas = VectorCanvas()
        val fade = Fade(Offset(0f, 0f), Offset(0f, 50f), listOf(red, red.copy(alpha = 0f)), mirrored = true)
        canvas.fill(path, fade)
        assertEquals(fade, (canvas.steps.single() as Filled).ink)
    }

    /**
     * An SVG is as large as the picture is in the file's units, and has a path for each shape with its colour and
     * its line, a group for what is cut off or turned, and its words as text in the middle of the room they had.
     */
    @Test
    fun an_svg_is_written_from_what_was_kept() {
        val words = Words("A < B", x = 10f, baseline = 30f, size = 12f, width = 40f, color = blue, bold = true)
        val svg = picture(
            Filled(rectPath(Rect(0f, 0f, 100f, 50f)), Flat(red.copy(alpha = 0.5f))),
            Save,
            Cut(rectPath(Rect(10f, 0f, 60f, 50f))),
            Turn(a = 1f, b = 0f, c = 0f, d = 1f, e = 5f, f = 7f),
            Stroked(rectPath(Rect(0f, 0f, 10f, 10f)), blue, 2f, StrokeCap.Round, StrokeJoin.Round, listOf(4f, 2f)),
            Restore,
            words,
            scale = 2f
        ).toSvg()
        val lines = svg.trim().split("\n")
        assertEquals(
            "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"50\" height=\"25\" viewBox=\"0 0 50 25\">",
            lines.first()
        )
        assertEquals("</svg>", lines.last())
        assertTrue("<g transform=\"scale(0.5)\">" in lines, "drawn at two pixels to a unit, written at one")
        val fill = "<path d=\"M0 0 L100 0 L100 50 L0 50 Z\" fill=\"#ff0000\" fill-opacity=\"0.50196\"/>"
        assertTrue(fill in lines, svg)
        assertTrue("<clipPath id=\"p1\"><path d=\"M10 0 L60 0 L60 50 L10 50 Z\"/></clipPath>" in lines, svg)
        assertTrue("<g clip-path=\"url(#p1)\">" in lines && "<g transform=\"matrix(1 0 0 1 5 7)\">" in lines, svg)
        val stroke = "<path d=\"M0 0 L10 0 L10 10 L0 10 Z\" fill=\"none\" stroke=\"#0000ff\" stroke-width=\"2\" " +
            "stroke-linecap=\"round\" stroke-linejoin=\"round\" stroke-dasharray=\"4 2\"/>"
        assertTrue(stroke in lines, svg)
        val text = lines.single { it.startsWith("<text") }
        assertTrue("x=\"30\" y=\"30\"" in text && "text-anchor=\"middle\"" in text, "in the middle of its room: $text")
        assertTrue("font-size=\"12\" font-weight=\"600\"" in text && text.endsWith(">A &lt; B</text>"), text)
        assertTrue("font-family=\"Helvetica, Arial, sans-serif\"" in text && "fill=\"#0000ff\">" in text, text)
        // Every group that was opened is closed, and the two of the cut and the turn before the words.
        assertEquals(lines.count { it.startsWith("<g") }, lines.count { it == "</g>" })
        assertTrue(lines.indexOf("</g>") < lines.indexOf(text), "the cut lasts until its restore")
    }

    /** A run of colours is a gradient of the file's own, with a stop for each colour, turned back where mirrored. */
    @Test
    fun a_run_of_colours_is_a_gradient_in_an_svg() {
        val colors = listOf(red.copy(alpha = 0.32f), red.copy(alpha = 0f))
        val fade = Fade(Offset(0f, 10f), Offset(0f, 40f), colors, mirrored = true)
        val svg = picture(Filled(rectPath(Rect(0f, 0f, 9f, 9f)), fade, evenOdd = true)).toSvg()
        val gradient = "<linearGradient id=\"p1\" gradientUnits=\"userSpaceOnUse\" " +
            "x1=\"0\" y1=\"10\" x2=\"0\" y2=\"40\" spreadMethod=\"reflect\">" +
            "<stop offset=\"0\" stop-color=\"#ff0000\" stop-opacity=\"0.32157\"/>" +
            "<stop offset=\"1\" stop-color=\"#ff0000\" stop-opacity=\"0\"/></linearGradient>"
        assertTrue(gradient in svg, svg)
        assertTrue("<path d=\"M0 0 L9 0 L9 9 L0 9 Z\" fill=\"url(#p1)\" fill-rule=\"evenodd\"/>" in svg, svg)
        assertTrue(svg.indexOf("<defs>") in 1 until svg.indexOf("<g "), "what is referred to comes first")
        val plain = picture(Filled(rectPath(Rect(0f, 0f, 9f, 9f)), fade.copy(mirrored = false))).toSvg()
        assertTrue("spreadMethod=\"pad\"" in plain)
        assertFalse("<defs>" in picture(Filled(rectPath(Rect(0f, 0f, 9f, 9f)), Flat(red))).toSvg())
    }

    /** Two fills as faint as each other share one faintness in a PDF, and a third, fainter one has its own. */
    @Test
    fun a_pdf_keeps_each_faintness_once() {
        val pdf = picture(
            Filled(rectPath(Rect(0f, 0f, 10f, 10f)), Flat(red.copy(alpha = 0.5f))),
            Filled(rectPath(Rect(20f, 0f, 30f, 10f)), Flat(blue.copy(alpha = 0.5f))),
            Filled(rectPath(Rect(40f, 0f, 50f, 10f)), Flat(blue.copy(alpha = 0.25f)))
        ).toPdf().decodeToString()
        assertTrue("/ExtGState << /G1 << /ca 0.502 /CA 0.502 >> /G2 << /ca 0.251 /CA 0.251 >> >>" in pdf, pdf)
        assertEquals(2, pdf.split("/G1 gs").size - 1, pdf)
        assertEquals(1, pdf.split("/G2 gs").size - 1, pdf)
        assertFalse("/G3" in pdf, pdf)
    }

    /**
     * A PDF is a file of numbered parts and a table of where each begins: the table is right, the page is as
     * large as the picture, and what is drawn stands in the page's one stream, as long as it says.
     */
    @Test
    fun a_pdf_is_written_from_what_was_kept() {
        val pdf = picture(
            Filled(rectPath(Rect(0f, 0f, 100f, 50f)), Flat(red.copy(alpha = 0.5f))),
            Save,
            Cut(rectPath(Rect(10f, 0f, 60f, 50f))),
            Stroked(rectPath(Rect(0f, 0f, 10f, 10f)), blue, 2f, StrokeCap.Round, StrokeJoin.Bevel, listOf(4f, 2f)),
            Restore,
            scale = 2f
        ).toPdf().decodeToString()
        assertTrue(pdf.startsWith("%PDF-1.4\n") && pdf.trimEnd().endsWith("%%EOF"), pdf.take(40))
        assertTrue("/MediaBox [0 0 50 25]" in pdf, "the page in the file's units")
        // The parts every file has: what it is, its one page and what the page refers to, and its two typefaces.
        val head = "%PDF-1.4\n1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n" +
            "2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n" +
            "3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 50 25] /Contents 4 0 R /Resources << " +
            "/Font << /F1 5 0 R /F2 6 0 R >> /ExtGState << /G1 << /ca 0.502 /CA 0.502 >> >> " +
            "/Shading <<  >> /XObject <<  >> >> >>\nendobj\n4 0 obj\n<< /Length "
        assertTrue(pdf.startsWith(head), pdf)
        val faces = "5 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding 7 0 R >>\nendobj\n" +
            "6 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding 7 0 R >>\nendobj\n" +
            "7 0 obj\n<< /Type /Encoding /BaseEncoding /WinAnsiEncoding /Differences [129 /Gbreve "
        assertTrue(faces in pdf, pdf)
        assertTrue(pdf.endsWith("trailer\n<< /Size 8 /Root 1 0 R >>\nstartxref\n${pdf.indexOf("xref\n0 8")}\n%%EOF\n"))
        // Every point where it stands on the page: half as far along, and as far up from the foot as it was down
        // from the top. Nothing turns or sizes the page as a whole.
        assertFalse(" cm" in pdf, "the page is turned or sized: $pdf")
        assertTrue("q /G1 gs 1 0 0 rg 0 25 m 50 25 l 50 0 l 0 0 l h f Q\n" in pdf, pdf)
        assertTrue("/G1 << /ca 0.502 /CA 0.502 >>" in pdf, "how much of the red there is")
        assertTrue("q\n5 25 m 30 25 l 30 0 l 5 0 l h W n\n" in pdf, pdf)
        // A line half as wide, and its dashes half as long.
        assertTrue("q 0 0 1 RG 1 w 1 J 2 j [2 1] 0 d 0 25 m 5 25 l 5 20 l 0 20 l h S Q\nQ\n" in pdf, pdf)
        // Each part begins where the table says, and the table where the file's last lines say.
        val last = pdf.substring(pdf.lastIndexOf("startxref") + "startxref".length)
        val table = last.trim().split("\n").first().toInt()
        assertTrue(pdf.substring(table).startsWith("xref\n0 8\n0000000000 65535 f \n"), "the table of seven parts")
        val rows = pdf.substring(table).split("\n").drop(3).take(7)
        rows.forEachIndexed { index, row ->
            val at = row.take(10).toInt()
            assertTrue(pdf.substring(at).startsWith("${index + 1} 0 obj\n"), "part ${index + 1} at $at")
        }
        val length = Regex("<< /Length (\\d+) >>\nstream\n").find(pdf)
        val from = checkNotNull(length).range.last + 1
        val after = pdf.substring(from + length.groupValues[1].toInt())
        assertEquals("\nendstream", after.take(10), "the stream is as long as it says")
    }

    /**
     * Words are written in Helvetica, in the middle of the room they had and a tenth wider or narrower at the most;
     * Turkish letters by the codes the file gives them, and a line with a letter Helvetica has none for as a
     * picture, or not at all where none is to be had.
     */
    @Test
    fun a_pdf_writes_its_words_in_helvetica() {
        // "Hi" in Helvetica at ten: 722 and 222 thousandths of ten, 9.44 wide. In a room of 9.44 it is as it is.
        // Its letters stand on a line thirty down a page of fifty: twenty up from the page's foot.
        val exact = picture(Words("Hi", x = 20f, baseline = 30f, size = 10f, width = 9.44f, color = blue)).toPdf()
        assertTrue("q 0 0 1 rg BT /F1 10 Tf 100 Tz 1 0 0 1 20 20 Tm <4869> Tj ET Q" in exact.decodeToString())
        // Drawn at two pixels to a point it is half as large, where it stood.
        val small = picture(Words("Hi", x = 20f, baseline = 30f, size = 10f, width = 9.44f, color = blue), scale = 2f)
        assertTrue("BT /F1 5 Tf 100 Tz 1 0 0 1 10 10 Tm <4869> Tj" in small.toPdf().decodeToString())
        // In a room twice as wide it is a tenth wider and no more, in the room's middle.
        val roomy = picture(Words("Hi", x = 20f, baseline = 30f, size = 10f, width = 18.88f, color = blue))
        val wide = roomy.toPdf().decodeToString()
        assertTrue("/F1 10 Tf 110 Tz 1 0 0 1 24.25 20 Tm <4869> Tj" in wide, wide)
        val tight = picture(Words("Hi", x = 20f, baseline = 30f, size = 10f, width = 4.72f, color = blue, bold = true))
        assertTrue("/F2 10 Tf 90 Tz" in tight.toPdf().decodeToString(), "a tenth narrower, in the bold")
        // Six letters of Turkish have codes of the file's own, which its encoding names.
        val letters = Words("Ğğİış Ş", x = 0f, baseline = 9f, size = 10f, width = 30f, color = blue)
        val turkish = picture(letters).toPdf().decodeToString()
        assertTrue("<818d8f9088209d>" in turkish, turkish)
        val named = "/Differences [129 /Gbreve 136 /scedilla 141 /gbreve 143 /Idotaccent /dotlessi 157 /Scedilla]"
        assertTrue(named in turkish, turkish)
        assertEquals(listOf(129, 141, 143, 144, 157, 136), "ĞğİıŞş".map(::helveticaCode))
        assertEquals(listOf(65, 122, 32, 126, 233, 150), listOf('A', 'z', ' ', '~', 'é', '–').map(::helveticaCode))
        assertNull(helveticaCode('₺'))
        assertNull(helveticaCode('ب'))
        assertNull(helveticaCode('\n'))
        // A line Helvetica cannot write is a picture where one is made, and is left out where none is.
        val lira = Words("5 ₺", x = 0f, baseline = 9f, size = 10f, width = 20f, color = blue)
        val none = picture(lira).toPdf().decodeToString()
        assertFalse("Tj" in none || "Do" in none, "a line with no letters and no picture is not written")
        assertEquals(9.44f, helveticaWide("Hi", size = 10f), HAIR)
        // A letter with no width of its own is taken to be as wide as a digit.
        assertEquals(listOf(278, 556, 667, 222, 778, 556), listOf(' ', '0', 'A', 'i', 'Ğ', 'ъ').map(::helveticaWidth))
    }

    /**
     * What a picture turned is turned on the page about the same point, said in the page's units; and a run of
     * colours is two runs along the same line of the page, with a mask as large as the page for the greys.
     */
    @Test
    fun a_pdf_turns_and_fades_in_the_page_s_own_units() {
        val fade = Fade(Offset(0f, 10f), Offset(0f, 40f), listOf(red.copy(alpha = 0.5f), red.copy(alpha = 0f)))
        val pdf = picture(
            Save,
            Turn(a = 1f, b = 0f, c = 0f, d = 1f, e = 5f, f = 7f),
            Restore,
            Save,
            Turn(a = 0f, b = 1f, c = -1f, d = 0f, e = 0f, f = 0f),
            Restore,
            Filled(rectPath(Rect(0f, 10f, 100f, 40f)), fade),
            scale = 2f
        ).toPdf().decodeToString()
        // Five along and seven down in pixels is two and a half along and three and a half down in points.
        assertTrue("q\n1 0 0 1 2.5 -3.5 cm\nQ\n" in pdf, pdf)
        // A quarter turn about the picture's corner, which is the page's top left: twenty-five up from its foot.
        assertTrue("q\n0 -1 1 0 -25 25 cm\nQ\n" in pdf, pdf)
        assertTrue("q /M1 gs 0 20 m 50 20 l 50 5 l 0 5 l h W n /S1 sh Q\n" in pdf, pdf)
        assertTrue("/ShadingType 2 /ColorSpace /DeviceRGB /Coords [0 20 0 5] " in pdf, "the colours along the page")
        assertTrue("/ShadingType 2 /ColorSpace /DeviceGray /Coords [0 20 0 5] " in pdf, "and the greys beside them")
        assertTrue("/C0 [0.502] /C1 [0] /N 1" in pdf, "how much of the colour there is, from its start to its end")
        assertTrue("/Subtype /Form /BBox [0 0 50 25] " in pdf, "a mask as large as the page")
        assertTrue("/M1 << /SMask << /Type /Mask /S /Luminosity /G 10 0 R >> >>" in pdf, pdf)
        // A run that is mirrored goes on as far again past its end, the other way round.
        val mirrored = picture(Filled(rectPath(Rect(0f, 0f, 100f, 50f)), fade.copy(mirrored = true))).toPdf()
        val turned = mirrored.decodeToString()
        assertTrue("/Coords [0 40 0 -20] " in turned && "/Bounds [0.5] /Encode [0 1 0 1]" in turned, turned)
        assertTrue("/C0 [0.502] /C1 [0] /N 1 >> << /FunctionType 2 /Domain [0 1] /C0 [0] /C1 [0.502]" in turned)
    }

    /**
     * Helvetica's widths are its own: each row of sixteen by its sum, the first and the last letter of each run
     * and what stands just outside them, the signs that have codes of Windows' encoding, and the bold a little
     * wider on the whole.
     */
    @Test
    fun helvetica_s_widths_are_its_own() {
        val ascii = (32..126).map { helveticaWidth(it.toChar()) }
        val latin = (160..255).map { helveticaWidth(it.toChar()) }
        assertEquals(listOf(6576, 8424, 10905, 9582, 7558, 7013), ascii.chunked(16).map { it.sum() })
        assertEquals(listOf(7634, 8054, 9504, 11529, 8061, 8867), latin.chunked(16).map { it.sum() })
        // The space and the tilde, the space that does not break and the y with two dots; and outside the two runs
        // a letter is as wide as a digit.
        val ends = listOf(' ', '~', '\u00A0', '\u00FF', '\u007F', '\u009F', '\u0100')
        assertEquals(listOf(278, 584, 278, 500, 556, 556, 556), ends.map(::helveticaWidth))
        assertEquals(listOf<Int?>(32, 126, 160, 255, null, null, null), ends.map(::helveticaCode))
        assertEquals(listOf(556, 584), listOf('é', '±').map(::helveticaWidth))
        val signs = "€…‘’“”•–—™"
        assertEquals(listOf<Int?>(128, 133, 145, 146, 147, 148, 149, 150, 151, 153), signs.map(::helveticaCode))
        assertEquals(listOf(556, 1000, 222, 222, 333, 333, 350, 556, 1000, 1000), signs.map(::helveticaWidth))
        assertEquals(listOf(778, 556, 278, 278, 667, 500), "ĞğİıŞş".map(::helveticaWidth))
        assertEquals(9.44f * 1.04f, helveticaWide("Hi", size = 10f, bold = true), HAIR)
        assertEquals(0f, helveticaWide("", size = 10f))
    }

    /** A picture of a line of writing is laid on the page as its colour through a mask of its shares, packed. */
    @Test
    fun a_pdf_lays_a_picture_of_a_line_it_cannot_write() {
        val shares = ByteArray(8) { if (it in 2..5) 200.toByte() else 0 }
        val orange = Color(red = 1f, green = 0.5f, blue = 0f, alpha = 0.5f)
        val lira = Words("5 ₺", x = 3f, baseline = 9f, size = 10f, width = 20f, color = orange, top = 1f, height = 12f)
        val pdf = picture(lira, scale = 2f).toPdf { PdfPicture(4, 2, shares) }.letters()
        // As wide and as tall as the line's box and its foot where the box's is, in the page's units: the box ends
        // thirteen down a picture of fifty, which is eighteen and a half up a page of twenty-five. As faint as
        // the line was.
        assertTrue("q /G1 gs 10 0 0 6 1.5 18.5 cm /I1 Do Q\n" in pdf, pdf)
        assertTrue("/XObject << /I1 8 0 R >>" in pdf, pdf)
        // The line's colour as a picture of one dot, through a mask of how much of it each pixel has.
        val dot = "8 0 obj\n<< /Type /XObject /Subtype /Image /Width 1 /Height 1 /ColorSpace /DeviceRGB " +
            "/BitsPerComponent 8 /SMask 9 0 R /Length 3 >>\nstream\n"
        assertTrue(dot in pdf, pdf)
        assertEquals(listOf(255, 128, 0), pdf.substringAfter(dot).take(3).map { it.code })
        val mask = "9 0 obj\n<< /Type /XObject /Subtype /Image /Width 4 /Height 2 /ColorSpace /DeviceGray " +
            "/BitsPerComponent 8 /Interpolate true /Filter /RunLengthDecode /Length 7 >>\nstream\n"
        assertTrue(mask in pdf, pdf)
        assertEquals(listOf(255, 0, 253, 200, 255, 0, 128), pdf.substringAfter(mask).take(7).map { it.code })
        assertPartsWhereTheTableSays(pdf, parts = 9)
        // A line with no box to say how tall it is has no picture, and neither has one nobody draws.
        val flat = picture(lira.copy(height = 0f)).toPdf { PdfPicture(4, 2, shares) }.letters()
        assertFalse("/I1 Do" in flat || "/Subtype /Image" in flat, flat)
        assertFalse("/I1 Do" in picture(lira).toPdf { null }.letters())
        assertEquals(byteArrayOf(-1, 0, -3, 200.toByte(), -1, 0, -128).toList(), packed(shares).toList())
    }

    /**
     * A file's parts are numbered in a row: the seven every file has, then three for each run of colours and two
     * for each picture, and what refers to one names it by its number.
     */
    @Test
    fun a_pdf_numbers_its_runs_and_its_pictures() {
        val fade = Fade(Offset(0f, 0f), Offset(0f, 10f), listOf(red, blue))
        val square = rectPath(Rect(0f, 0f, 10f, 10f))
        val lira = Words("₺", x = 0f, baseline = 9f, size = 10f, width = 8f, color = red, top = 0f, height = 12f)
        val pdf = picture(Filled(square, fade), Filled(square, fade.copy(mirrored = true)), lira, lira.copy(x = 9f))
            .toPdf { PdfPicture(1, 1, byteArrayOf(9)) }
            .letters()
        assertTrue("/Shading << /S1 8 0 R /S2 11 0 R >>" in pdf, pdf)
        val masks = "/M1 << /SMask << /Type /Mask /S /Luminosity /G 10 0 R >> >> " +
            "/M2 << /SMask << /Type /Mask /S /Luminosity /G 13 0 R >> >>"
        assertTrue(masks in pdf, pdf)
        assertTrue("/Shading << /A 9 0 R >> >>" in pdf && "/Shading << /A 12 0 R >> >>" in pdf, "the masks' greys")
        assertTrue("/XObject << /I1 14 0 R /I2 16 0 R >>" in pdf, pdf)
        assertTrue("/SMask 15 0 R" in pdf && "/SMask 17 0 R" in pdf, "the pictures' masks")
        assertTrue("/S1 sh" in pdf && "/S2 sh" in pdf && "/I1 Do" in pdf && "/I2 Do" in pdf, pdf)
        assertPartsWhereTheTableSays(pdf, parts = 17)
        // A run is its colours from one end to the other and on past both; a mask is its greys, drawn.
        val there = "/C0 [1 0 0] /C1 [0 0 1] /N 1 >>"
        val run = "8 0 obj\n<< /ShadingType 2 /ColorSpace /DeviceRGB /Coords [0 50 0 40] " +
            "/Function << /FunctionType 2 /Domain [0 1] $there /Extend [true true] >>\nendobj\n"
        assertTrue(run in pdf, pdf)
        assertTrue("/Length 5 >>\nstream\n/A sh\nendstream\n" in pdf, "the mask draws its greys")
        // Mirrored, it is its colours there and back, a function for each way and one that joins the two.
        val back = "<< /FunctionType 2 /Domain [0 1] /C0 [0 0 1] /C1 [1 0 0] /N 1 >>"
        val joined = "11 0 obj\n<< /ShadingType 2 /ColorSpace /DeviceRGB /Coords [0 50 0 30] /Function " +
            "<< /FunctionType 3 /Domain [0 1] /Functions [<< /FunctionType 2 /Domain [0 1] $there $back] " +
            "/Bounds [0.5] /Encode [0 1 0 1] >> /Extend [true true] >>\nendobj\n"
        assertTrue(joined in pdf, pdf)
    }

    /**
     * A PDF closes what a picture left open and nothing more; says of a shape filled by the even and odd rule that
     * it is, in one colour or in a run of them; and of a line how its ends and its corners are. An SVG says the
     * same of a line, and nothing where they are as they are when nothing is said.
     */
    @Test
    fun the_files_say_a_fill_s_rule_and_a_line_s_ends() {
        fun String.alone(line: String): Int = split("\n").count { it == line }
        val square = rectPath(Rect(0f, 0f, 10f, 10f))
        val open = picture(Save, Save, Filled(square, Flat(red)), Restore).toPdf().decodeToString()
        assertEquals(2 to 2, open.alone("q") to open.alone("Q"), "a save that was left open is closed at the end")
        val even = picture(Save, Restore, Restore).toPdf().decodeToString()
        assertEquals(1 to 1, even.alone("q") to even.alone("Q"), "nothing is closed that was not opened")
        val fade = Fade(Offset(0f, 0f), Offset(0f, 10f), listOf(red, blue))
        val odd = picture(Filled(square, Flat(red), evenOdd = true), Filled(square, fade, evenOdd = true)).toPdf()
        val ruled = odd.decodeToString()
        assertTrue("q 1 0 0 rg 0 50 m 10 50 l 10 40 l 0 40 l h f* Q\n" in ruled, ruled)
        assertTrue("q /M1 gs 0 50 m 10 50 l 10 40 l 0 40 l h W* n /S1 sh Q\n" in ruled, ruled)
        val plain = picture(Filled(square, Flat(red)), Filled(square, fade)).toPdf().decodeToString()
        assertTrue("l h f Q\n" in plain && "l h W n /S1 sh Q\n" in plain, plain)

        fun line(
            cap: StrokeCap,
            join: StrokeJoin
        ): VectorPicture = picture(Stroked(square, blue, 1f, cap, join))
        assertTrue("1 w 0 J 0 j [] 0 d" in line(StrokeCap.Butt, StrokeJoin.Miter).toPdf().decodeToString())
        assertTrue("1 w 1 J 1 j [] 0 d" in line(StrokeCap.Round, StrokeJoin.Round).toPdf().decodeToString())
        assertTrue("1 w 2 J 2 j [] 0 d" in line(StrokeCap.Square, StrokeJoin.Bevel).toPdf().decodeToString())
        val cut = line(StrokeCap.Square, StrokeJoin.Bevel).toSvg()
        assertTrue("stroke-width=\"1\" stroke-linecap=\"square\" stroke-linejoin=\"bevel\"/>" in cut, cut)
        val bare = line(StrokeCap.Butt, StrokeJoin.Miter).toSvg()
        assertTrue("stroke-width=\"1\"/>" in bare, "ends, corners or dashes that were not asked for: $bare")
        // A turn is written to five places, which is more than a place on a page needs and no more.
        val fine = picture(Turn(a = 0.1234567f, b = 0f, c = 0f, d = 1f, e = 0f, f = 0f))
        assertTrue("\n0.12346 0 0 1 0 0 cm\n" in fine.toPdf().decodeToString(), fine.toPdf().decodeToString())
        assertTrue("<g transform=\"matrix(0.12346 0 0 1 0 0)\">" in fine.toSvg(), fine.toSvg())
        // What was turned with nothing saved before it lasts to the end, where its group is closed.
        assertEquals(2 to 2, fine.toSvg().split("<g ").size - 1 to fine.toSvg().split("</g>").size - 1)
        // A line of no letters is as wide as it is, and is not stretched to a room it has nothing to fill with.
        val none = picture(Words("", x = 0f, baseline = 9f, size = 10f, width = 20f, color = blue)).toPdf()
        assertTrue("/F1 10 Tf 100 Tz 1 0 0 1 10 41 Tm <> Tj" in none.decodeToString(), none.decodeToString())
    }

    /**
     * Bytes are packed by runs: a run as a count and its byte, what does not repeat as a count and the bytes, and
     * a mark at the end. Unpacked as a PDF unpacks them, they are what they were.
     */
    @Test
    fun bytes_are_packed_by_runs() {
        assertEquals(listOf<Byte>(-128), packed(ByteArray(0)).toList())
        assertEquals(listOf<Byte>(0, 7, -128), packed(byteArrayOf(7)).toList())
        assertEquals(listOf<Byte>(-2, 7, -128), packed(byteArrayOf(7, 7, 7)).toList())
        assertEquals(listOf<Byte>(1, 1, 2, -1, 3, 0, 4, -128), packed(byteArrayOf(1, 2, 3, 3, 4)).toList())
        val long = ByteArray(1000) { index ->
            when {
                index < 300 -> 0
                index < 620 -> (index * 31 % 251).toByte()
                else -> 9
            }
        }
        assertEquals(long.toList(), unpackedRuns(packed(long)))
        assertTrue(packed(long).size < 400, "a thousand bytes, most of them runs: ${packed(long).size}")
        val noise = ByteArray(300) { (it * 97 % 256).toByte() }
        assertEquals(noise.toList(), unpackedRuns(packed(noise)))
    }

    /** A legend's entries stand in rows under a picture: as many to a row as have room, in their order. */
    @Test
    fun the_entries_of_a_legend_stand_in_rows() {
        assertEquals(listOf(listOf(0, 1, 2)), legendRows(listOf(30f, 30f, 30f), wide = 110f, gap = 10f))
        assertEquals(listOf(listOf(0, 1), listOf(2)), legendRows(listOf(30f, 30f, 30f), wide = 109f, gap = 10f))
        assertEquals(listOf(listOf(0), listOf(1), listOf(2)), legendRows(listOf(30f, 30f, 30f), wide = 69f, gap = 10f))
        assertEquals(listOf(listOf(0), listOf(1, 2)), legendRows(listOf(500f, 30f, 30f), wide = 100f, gap = 10f))
        assertEquals(listOf(listOf(0, 1), listOf(2), listOf(3)), legendRows(listOf(30f, 30f, 500f, 30f), 100f, 10f))
        assertEquals(emptyList(), legendRows(emptyList(), wide = 100f, gap = 10f))
        assertEquals(listOf(listOf(0)), legendRows(listOf(30f), wide = 0f, gap = 10f))
    }

    /** Each of a file's [parts] begins where its table says, and the table where the file's last lines say. */
    private fun assertPartsWhereTheTableSays(
        pdf: String,
        parts: Int
    ) {
        val last = pdf.substring(pdf.lastIndexOf("startxref") + "startxref".length)
        val table = last.trim().split("\n").first().toInt()
        assertTrue(pdf.substring(table).startsWith("xref\n0 ${parts + 1}\n0000000000 65535 f \n"), "$parts parts")
        val rows = pdf.substring(table).split("\n").drop(3).take(parts)
        rows.forEachIndexed { index, row ->
            val at = row.take(10).toInt()
            assertTrue(pdf.substring(at).startsWith("${index + 1} 0 obj\n"), "part ${index + 1} at $at")
        }
        assertTrue("trailer\n<< /Size ${parts + 1} /Root 1 0 R >>" in pdf, "the table's size")
    }

    private companion object {
        /** Floats are told apart by more than this. */
        const val HAIR = 1e-3f
    }
}
