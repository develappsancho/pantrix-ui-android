package com.pantrixui.android.detekt

import com.pantrixui.android.detekt.rules.KDocNotASentence
import com.pantrixui.android.detekt.rules.LiteralTextInLibrary
import com.pantrixui.android.detekt.rules.UndocumentedParameter
import io.gitlab.arturbosch.detekt.test.lint
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The rules about words: what a component says, and what its KDoc says of it. */
class TextRulesTest {
    @Test
    fun `what a component says is not a literal`() {
        val rule = LiteralTextInLibrary()
        assertEquals(1, rule.lint("fun f() { PantrixButton(text = \"Save\", onClick = {}) }").size)
        assertEquals(1, rule.lint("fun f() { PantrixText(\"Hello\") }").size)
        assertEquals(1, rule.lint("fun f() { Modifier.semantics { contentDescription = \"Close\" } }").size)
        assertEquals(0, rule.lint("fun f() { PantrixButton(text = strings.save, onClick = {}) }").size)
        assertEquals(0, rule.lint("fun f() { PantrixText(\"·\") }").size)
        assertEquals(0, rule.lint("fun f() { Crossfade(label = \"Step\") {} }").size)
    }

    @Test
    fun `a KDoc's summary is a sentence`() {
        val rule = KDocNotASentence()
        assertEquals(1, rule.lint("/** the button */\nval a = 1").size)
        assertEquals(1, rule.lint("/** The button */\nval a = 1").size)
        assertEquals(0, rule.lint("/** The button a person presses. */\nval a = 1").size)
        assertEquals(0, rule.lint("/** `tagKey` names it. */\nval a = 1").size)
        assertEquals(0, rule.lint("/** iOS draws it lower. */\nval a = 1").size)
        assertEquals(0, rule.lint("/** The days of a week: */\nval a = 1").size)
    }

    @Test
    fun `each parameter of a public declaration is described`() {
        val rule = UndocumentedParameter()
        val finding = rule.lint("/** Draws a thing. */\nfun draw(size: Int, color: Long) {}").map { it.message }
        assertEquals(2, finding.size)
        assertTrue(finding.any { "`size` of `draw`" in it })
        val described = "/** Draws a thing of [size].\n * @param color its colour.\n */\nfun draw(size: Int, color: Long) {}"
        assertEquals(0, rule.lint(described).size)
        assertEquals(0, rule.lint("/**\n * A thing.\n * @property size how big.\n */\nclass Thing(val size: Int)").size)
        assertEquals(0, rule.lint("fun draw(size: Int) {}").size)
        assertEquals(0, rule.lint("/** Draws. */\nprivate fun draw(size: Int) {}").size)
        assertEquals(0, rule.lint("/** A kind. */\nenum class Kind(internal val code: Int) { A(1) }").size)
    }
}
