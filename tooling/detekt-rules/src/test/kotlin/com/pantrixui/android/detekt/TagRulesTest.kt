package com.pantrixui.android.detekt

import com.pantrixui.android.detekt.rules.RawTestTag
import com.pantrixui.android.detekt.rules.TagFromVisibleText
import com.pantrixui.android.detekt.rules.UntaggedControl
import io.gitlab.arturbosch.detekt.test.TestConfig
import io.gitlab.arturbosch.detekt.test.lint
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The rules about automation tags: where they come from, how they are set, and the controls that need one. */
class TagRulesTest {
    @Test
    fun `a tag is not made from text a person reads`() {
        val rule = TagFromVisibleText()
        assertTrue("made from 'label'" in rule.lint("val t = rememberPantrixTestTag(\"Button\", label)").single().message)
        assertEquals(1, rule.lint("val k = title.asTagKey()").size)
        assertEquals(1, rule.lint("fun f() { PantrixChip(label = name, tagKey = label.lowercase()) }").size)
        assertEquals(0, rule.lint("val t = rememberPantrixTestTag(\"Button\", tagKey)").size)
        assertEquals(0, rule.lint("fun f() { PantrixButton(text = text, onClick = {}, tagKey = \"save\") }").size)
        assertEquals(1, TagFromVisibleText(TestConfig("textNames" to listOf("name"))).lint("val k = name.asTagKey()").size)
    }

    @Test
    fun `a component's tag goes through pantrixTestTag`() {
        val rule = RawTestTag()
        assertEquals(1, rule.lint("val m = Modifier.testTag(\"x\")").size)
        assertEquals(0, rule.lint("val m = Modifier.pantrixTestTag(tag)").size)
    }

    @Test
    fun `a control is given a tagKey, a form field or a modifier that tags it`() {
        val rule = UntaggedControl()
        val finding = rule.lint("fun f() { PantrixButton(text = strings.save, onClick = {}) }").single()
        assertTrue("PantrixButton is given no tagKey" in finding.message)
        assertEquals(1, rule.lint("fun f() { PantrixTextArea(state = comment) }").size)
        assertEquals(1, rule.lint("fun f() { PantrixChoiceChip(name, selected = on, onSelect = { pick(name) }) }").size)
        assertEquals(1, rule.lint("fun f() { PantrixButton(onClick = {}) { PantrixText(text, Modifier.testTag(\"x\")) } }").size)
        val tagged =
            """
            fun f() {
                PantrixButton(text = strings.save, onClick = {}, tagKey = "save")
                PantrixTextField(field = form.email)
                PantrixSwitchButton(checked = on, onCheckedChange = {}, modifier = Modifier.testTag("wifi"))
                PantrixCheckbox(checked, {}, Modifier.testTag("terms"))
                PantrixChip(label = strings.examples, onClick = null)
                PantrixText(text = strings.title)
            }
            """.trimIndent()
        assertEquals(0, rule.lint(tagged).size)
    }

    @Test
    fun `a list row is a control only where it is pressed`() {
        val rule = UntaggedControl()
        assertEquals(1, rule.lint("fun f() { PantrixListItem(headline = name, onClick = { open(id) }) }").size)
        assertEquals(0, rule.lint("fun f() { PantrixListItem(headline = name) }").size)
    }

    @Test
    fun `a list row that is a switch as a whole is a control, and one that only shows its state is none`() {
        val rule = UntaggedControl()
        val row = "PantrixListItem(headline = name, checked = dark"
        assertEquals(1, rule.lint("fun f() { $row, onCheckedChange = { dark = it }) }").size)
        assertEquals(0, rule.lint("fun f() { $row, onCheckedChange = { dark = it }, tagKey = \"dark\") }").size)
        assertEquals(0, rule.lint("fun f() { $row, onCheckedChange = null) }").size)
    }

    @Test
    fun `a tag set with Pantrix's own modifier is a tag, on the control and not in what it holds`() {
        val rule = UntaggedControl()
        val own = "PantrixCard(modifier = Modifier.pantrixTestTag(tag), onClick = { open(id) }) { Order(id) }"
        assertEquals(0, rule.lint("fun f() { $own }").size)
        assertEquals(0, rule.lint("fun f() { PantrixCheckbox(checked, {}, Modifier.pantrixTestTag(tag)) }").size)
        val inside = "PantrixCard(onClick = {}) { PantrixText(name, Modifier.pantrixTestTag(tag)) }"
        assertEquals(1, rule.lint("fun f() { $inside }").size)
    }

    @Test
    fun `a card and a tag that are pressed need a key, and ones that are only read do not`() {
        val rule = UntaggedControl()
        for (control in listOf("PantrixCard(%s) { Order(id) }", "PantrixTag(text = \"Beta\", %s)")) {
            fun found(arguments: String): Int = rule.lint("fun f() { ${control.format(arguments)} }").size
            assertEquals(1, found("onClick = { open(id) }"), control)
            assertEquals(0, found("onClick = { open(id) }, tagKey = \"order\""), control)
            assertEquals(0, found("onClick = null"), control)
            assertEquals(0, found(""), control)
        }
    }

    @Test
    fun `a graph, a toolbar and a status bar are controls`() {
        val rule = UntaggedControl()
        assertEquals(1, rule.lint("fun f() { PantrixGraph(nodes = cards, links = links) { Card(it) } }").size)
        assertEquals(0, rule.lint("fun f() { PantrixGraph(cards, links, tagKey = \"doc\") { Card(it) } }").size)
        assertEquals(1, rule.lint("fun f() { PantrixToolbar(start = actions) }").size)
        assertEquals(0, rule.lint("fun f() { PantrixToolbar(actions, tagKey = \"document\") }").size)
        assertEquals(1, rule.lint("fun f() { PantrixStatusBar(start = { text(\"caret\", caret) }) }").size)
        assertEquals(0, rule.lint("fun f() { PantrixStatusBar(start = { }, tagKey = \"document\") }").size)
    }

    @Test
    fun `a chart is a control only where its places are chosen`() {
        val rule = UntaggedControl()
        assertEquals(1, rule.lint("fun f() { PantrixBarChart(rows, x = X, values = V, onSelect = { open() }) }").size)
        assertEquals(0, rule.lint("fun f() { PantrixBarChart(rows, x = X, values = V) }").size)
        assertEquals(0, rule.lint("fun f() { PantrixBarChart(rows, x = X, values = V, onSelect = null) }").size)
        assertEquals(0, rule.lint("fun f() { PantrixPieChart(slices = s, onSelect = {}, tagKey = \"share\") }").size)
        assertEquals(1, rule.lint("fun f() { PantrixStatusTracker(blocks = b, onSelect = {}) }").size)
    }

    @Test
    fun `it looks at the controls it is told of`() {
        val told = UntaggedControl(TestConfig("components" to listOf("AppButton")))
        assertEquals(1, told.lint("fun f() { AppButton(onClick = {}) }").size)
        assertEquals(0, told.lint("fun f() { PantrixButton(onClick = {}) }").size)
    }
}
