package com.pantrixui.android.detekt

import com.pantrixui.android.detekt.rules.DrawnPastTheFile
import io.gitlab.arturbosch.detekt.test.lint
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** What a chart draws is in the file it is taken out as: a text goes through what writes it there too. */
class DrawnPastTheFileTest {
    private val rule = DrawnPastTheFile()

    @Test
    fun `a text drawn past the file is told what keeps it`() {
        val finding = rule.lint("fun DrawScope.name() { drawText(laid, color, at) }").single()
        assertTrue("drawWords" in finding.message, finding.message)
    }

    @Test
    fun `an image, a layer and a round run of colour are not in the file`() {
        assertEquals(1, rule.lint("fun DrawScope.a() { drawImage(picture) }").size)
        assertEquals(1, rule.lint("fun DrawScope.b() { drawContext.canvas.saveLayer(box, paint) }").size)
        assertEquals(1, rule.lint("fun DrawScope.c() { drawCircle(Brush.radialGradient(colors)) }").size)
        assertEquals(1, rule.lint("fun DrawScope.d() { drawCircle(Brush.sweepGradient(colors)) }").size)
    }

    @Test
    fun `what the file keeps is drawn as it is`() {
        val code =
            """
            fun DrawScope.chart() {
                drawWords(laid, color, at)
                drawPath(path, color)
                fillPath(path, Brush.verticalGradient(colors), fade)
                clipRect(0f, 0f, 1f, 1f) { drawLine(color, from, to) }
            }
            """.trimIndent()
        assertEquals(0, rule.lint(code).size)
    }
}
