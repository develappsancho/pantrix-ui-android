package com.pantrixui.android.detekt

import com.pantrixui.android.detekt.rules.EmptyComposableDefault
import com.pantrixui.android.detekt.rules.SettingInStrings
import com.pantrixui.android.detekt.rules.UnmarkedComponent
import io.gitlab.arturbosch.detekt.test.TestConfig
import io.gitlab.arturbosch.detekt.test.lint
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The rules about how a component is declared: its marks, its strings pack, the defaults of its slots. */
class MarkingRulesTest {
    @Test
    fun `a public Pantrix composable is a component with two examples, or a part`() {
        val rule = UnmarkedComponent()
        assertEquals(1, rule.lint("@Composable fun PantrixThing() {}").size)
        val oneExample = "@PantrixComponent(name = \"Thing\") @PantrixExample(title = \"a\") @Composable fun PantrixThing() {}"
        assertTrue("shows 1 @PantrixExample" in rule.lint(oneExample).single().message)
        val twoExamples =
            """
            @PantrixComponent(name = "Thing")
            @PantrixExample(title = "a")
            @PantrixExample(title = "b")
            @Composable fun PantrixThing(text: String) {}
            @Composable fun PantrixThing(count: Int) {}
            """.trimIndent()
        assertEquals(0, rule.lint(twoExamples).size)
        assertEquals(0, rule.lint("@PantrixComponentPart(of = \"Menu\") @Composable fun PantrixMenuItem() {}").size)
        assertEquals(0, rule.lint("@Composable private fun PantrixInner() {}").size)
        assertEquals(0, rule.lint("@Composable fun Helper() {}").size)
    }

    @Test
    fun `a strings pack holds words only`() {
        val rule = SettingInStrings()
        val pack =
            """
            class PantrixStrings(
                val close: String,
                val months: List<String>,
                val dateWords: DateWords,
                val uses24HourClock: Boolean,
                private val cache: Int
            ) {
                val firstDay: Int get() = 1
                fun pageOf(page: Int, pages: Int): String = ""
                fun weekStart(): Int = 1
            }
            """.trimIndent()
        val messages = rule.lint(pack).map { it.message }
        assertEquals(3, messages.size)
        assertTrue(messages.any { "PantrixStrings.uses24HourClock is a Boolean" in it })
        assertTrue(messages.any { "PantrixStrings.weekStart returns Int" in it })
        assertEquals(0, rule.lint("class OtherStrings(val flag: Boolean)").size)
        assertEquals(1, SettingInStrings(TestConfig("classNames" to listOf("AppWords"))).lint("class AppWords(val n: Int)").size)
    }

    @Test
    fun `a composable slot's default is null, not an empty lambda`() {
        val rule = EmptyComposableDefault()
        assertEquals(1, rule.lint("@Composable fun C(content: @Composable () -> Unit = {}) {}").size)
        assertEquals(1, rule.lint("val slot: @Composable () -> Unit = {}").size)
        assertEquals(0, rule.lint("@Composable fun C(content: (@Composable () -> Unit)? = null) {}").size)
        assertEquals(0, rule.lint("@Composable fun C(onClick: () -> Unit = {}) {}").size)
        assertEquals(0, rule.lint("@Composable fun C(content: @Composable () -> Unit = { Box() }) {}").size)
    }
}
