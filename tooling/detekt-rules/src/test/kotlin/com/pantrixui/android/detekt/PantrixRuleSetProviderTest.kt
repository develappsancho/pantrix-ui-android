package com.pantrixui.android.detekt

import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Rule
import io.gitlab.arturbosch.detekt.test.yamlConfigFromContent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class PantrixRuleSetProviderTest {
    private fun rules(config: Config = Config.empty): Map<String, Rule> =
        PantrixRuleSetProvider().instance(config).rules.filterIsInstance<Rule>().associateBy { it.ruleId }

    private val defaults: String = assertNotNull(javaClass.getResource("/config/config.yml")).readText()

    // A configuration finds a rule by its id: an id other than its class's name is a rule nobody can turn on.
    @Test
    fun `each rule's id is its class's name`() {
        assertEquals(16, rules().size)
        rules().forEach { (id, rule) -> assertEquals(rule::class.simpleName, id) }
    }

    @Test
    fun `the default configuration names every rule and turns on the three an app keeps`() {
        assertTrue(defaults.startsWith("#") && "\nPantrixUIRule:\n" in defaults)
        rules().keys.forEach { assertTrue("\n  $it:\n    active: " in defaults, "$it is not in config.yml") }
        val on = rules(yamlConfigFromContent(defaults).subConfig("PantrixUIRule")).filterValues { it.active }.keys
        assertEquals(setOf("FixedSideLayout", "ImageWithoutDescription", "UntaggedControl"), on)
    }
}
