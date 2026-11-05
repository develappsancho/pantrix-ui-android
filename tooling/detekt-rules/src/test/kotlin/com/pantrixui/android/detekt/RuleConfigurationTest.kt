package com.pantrixui.android.detekt

import io.github.detekt.test.utils.compileContentForTest
import io.gitlab.arturbosch.detekt.api.Rule
import io.gitlab.arturbosch.detekt.test.lint
import io.gitlab.arturbosch.detekt.test.yamlConfigFromContent
import kotlin.test.Test
import kotlin.test.assertEquals

/*
 * The rules as detekt makes them: the set is given the configuration of `PantrixUIRule`, and each rule reads its own
 * settings from its part of it. A setting read from the wrong level passes a test given a TestConfig, which answers
 * every level alike, and is lost in a real run.
 */
class RuleConfigurationTest {
    private fun rules(yaml: String): Map<String, Rule> = PantrixRuleSetProvider()
        .instance(yamlConfigFromContent(yaml).subConfig("PantrixUIRule"))
        .rules
        .filterIsInstance<Rule>()
        .associateBy { it.ruleId }

    @Test
    fun `each rule reads its allowed paths from its own settings`() {
        val rules = rules(
            """
            PantrixUIRule:
              NoFoundationPrimitive:
                active: true
                allowedPathPattern: 'Text\.kt$'
              RawTestTag:
                active: true
                allowedPathPattern: 'TestTag\.kt$'
              SizeOutsideStyle:
                active: true
                allowedPathPattern: 'Style[^/]*\.kt$'
              ColorOutsideTokens:
                active: true
                allowedPathPattern: 'Style[^/]*\.kt$'
            """.trimIndent()
        )

        fun findings(
            rule: String,
            code: String,
            file: String
        ) = rules.getValue(rule).lint(compileContentForTest(code, file)).size

        val primitive = "import androidx.compose.foundation.text.BasicText"
        assertEquals(0, findings("NoFoundationPrimitive", primitive, "Text.kt"))
        assertEquals(1, findings("NoFoundationPrimitive", primitive, "Card.kt"))
        assertEquals(0, findings("RawTestTag", "val m = Modifier.testTag(tag)", "TestTag.kt"))
        assertEquals(1, findings("RawTestTag", "val m = Modifier.testTag(tag)", "Card.kt"))
        assertEquals(0, findings("SizeOutsideStyle", "val s = CardStyle(height = 40.dp)", "CardStyle.kt"))
        assertEquals(1, findings("SizeOutsideStyle", "val s = CardStyle(height = 40.dp)", "Card.kt"))
        assertEquals(0, findings("ColorOutsideTokens", "val c = CardColors(Color(0xFF000000))", "CardStyle.kt"))
        assertEquals(1, findings("ColorOutsideTokens", "val c = CardColors(Color(0xFF000000))", "Card.kt"))
    }

    @Test
    fun `a rule that is off reports nothing`() {
        val rules = rules("PantrixUIRule:\n  FixedSideLayout:\n    active: false")
        assertEquals(0, rules.getValue("FixedSideLayout").lint("val m = Modifier.absolutePadding(left = 4.dp)").size)
    }
}
