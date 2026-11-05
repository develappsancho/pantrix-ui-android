package com.pantrixui.android.detekt

import com.pantrixui.android.detekt.rules.ColorOutsideTokens
import com.pantrixui.android.detekt.rules.FixedSideLayout
import com.pantrixui.android.detekt.rules.ImageWithoutDescription
import com.pantrixui.android.detekt.rules.SizeOutsideStyle
import io.gitlab.arturbosch.detekt.test.lint
import kotlin.test.Test
import kotlin.test.assertEquals

/** The rules about how a component is drawn: its sides, its sizes, its colours, its pictures. */
class LayoutRulesTest {
    @Test
    fun `layout follows the language's direction`() {
        val rule = FixedSideLayout()
        assertEquals(1, rule.lint("val m = Modifier.absolutePadding(left = 4.dp)").size)
        assertEquals(1, rule.lint("val m = Modifier.absoluteOffset(x = 4.dp)").size)
        assertEquals(1, rule.lint("val a = AbsoluteAlignment.Left").size)
        assertEquals(1, rule.lint("val a = Arrangement.Absolute.Left").size)
        assertEquals(0, rule.lint("val m = Modifier.padding(start = 4.dp)").size)
        assertEquals(0, rule.lint("import androidx.compose.ui.AbsoluteAlignment").size)
    }

    @Test
    fun `a size lives in a style or a named constant`() {
        val rule = SizeOutsideStyle()
        assertEquals(1, rule.lint("fun f() { Box(Modifier.size(12.dp)) }").size)
        assertEquals(1, rule.lint("fun f() { val local = 12.dp }").size)
        assertEquals(0, rule.lint("private val GRIP_WIDTH = 4.dp").size)
        assertEquals(0, rule.lint("private val INSET = -2.dp").size)
        assertEquals(0, rule.lint("fun f() { Box(Modifier.size(1.dp).padding(0.dp)) }").size)
    }

    @Test
    fun `a colour comes from the theme, not from numbers`() {
        val rule = ColorOutsideTokens()
        assertEquals(1, rule.lint("val c = Color(0xFFB3261E)").size)
        assertEquals(1, rule.lint("val c = Color(1f, 0f, 0f)").size)
        assertEquals(0, rule.lint("val c = Color(colors.primary)").size)
        assertEquals(0, rule.lint("val c = Color.Unspecified").size)
    }

    @Test
    fun `a picture says what it shows`() {
        val rule = ImageWithoutDescription()
        assertEquals(1, rule.lint("fun f() { PantrixImage(painter, Modifier) }").size)
        assertEquals(1, rule.lint("fun f() { PantrixIcon(icon, contentDescription = \" \") }").size)
        assertEquals(1, rule.lint("fun f() { PantrixImage(painter, Modifier, \"\") }").size)
        assertEquals(0, rule.lint("fun f() { PantrixImage(painter, contentDescription = null) }").size)
        assertEquals(0, rule.lint("fun f() { PantrixIcon(icon, strings.close) }").size)
    }
}
