package com.pantrixui.android.detekt

import com.pantrixui.android.detekt.rules.EmptyComposableDefault
import com.pantrixui.android.detekt.rules.SettingInStrings
import com.pantrixui.android.detekt.rules.TagKeyLast
import com.pantrixui.android.detekt.rules.UnmarkedComponent
import io.gitlab.arturbosch.detekt.test.TestConfig
import io.gitlab.arturbosch.detekt.test.lint
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The rules about how a component is declared: its marks, its strings pack, the defaults of its slots, where its key
 * stands.
 */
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
                fun copy(change: PantrixStrings.() -> Unit): PantrixStrings = this
                override fun hashCode(): Int = 0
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

    @Test
    fun `a component's tagKey is followed only by the content it draws`() {
        val rule = TagKeyLast()
        val twoPane =
            """
            @Composable
            public fun PantrixTwoPane(
                first: @Composable () -> Unit,
                tagKey: String? = null,
                onFirstSizeChange: ((PaneSize) -> Unit)? = null,
                handleColors: PaneHandleColors? = null
            ) {}
            """.trimIndent()
        val finding = rule.lint(twoPane).single()
        assertTrue("`PantrixTwoPane` is followed by `onFirstSizeChange`, `handleColors`" in finding.message)
        val popover =
            """
            @Composable
            public fun PantrixPopover(
                expanded: Boolean,
                tagKey: String? = null,
                presentation: OverlayPresentation = OverlayPresentation.Popover,
                content: @Composable ColumnScope.() -> Unit
            ) {}
            """.trimIndent()
        assertTrue("followed by `presentation`:" in rule.lint(popover).single().message)
        val item = "public class TabItem(public val key: String, public val tagKey: String? = null, public val badge: String? = null)"
        assertEquals(1, rule.lint(item).size)
        val action =
            "@Composable public fun PantrixTreeView(nodes: List<TreeNode>, tagKey: String? = null, " +
                "rowAction: ((TreeNode) -> TreeRowAction?)? = null) {}"
        assertEquals(1, rule.lint(action).size, "a lambda that draws nothing")
    }

    @Test
    fun `a tagKey that is last, or that one content lambda follows, is where it belongs`() {
        val code =
            """
            @Composable
            public fun PantrixButton(text: String, tagKey: String? = null) {}

            @Composable
            public fun PantrixCard(onClick: () -> Unit, tagKey: String? = null, content: @Composable () -> Unit) {}

            @Composable
            public fun PantrixAvatar(name: String, tagKey: String? = null, image: (@Composable () -> Unit)? = null) {}

            @Composable
            public fun PantrixLazyPageScaffold(title: String, tagKey: String? = null, content: LazyListScope.() -> Unit) {}

            public class AccordionSection(
                public val key: String,
                public val tagKey: String? = null,
                public val content: @Composable ColumnScope.() -> Unit
            )
            """.trimIndent()
        assertEquals(0, TagKeyLast().lint(code).size)
    }

    @Test
    fun `what works on a key, and what a module keeps to itself, is no component`() {
        val code =
            """
            public fun pantrixTestTagOf(component: String, tagKey: String?, scope: TestScope? = null): String = ""

            @Composable
            internal fun PopoverFrame(tagKey: String?, padding: Dp) {}

            internal class SlidesParts(val tagKey: String?, val overlaid: Boolean)

            public class Strip internal constructor(public val tagKey: String?, public val wide: Boolean)

            internal interface Field {
                @Composable
                fun Picker(modifier: Modifier, tagKey: String?, closes: () -> Unit)
            }

            internal object DateField : Field {
                @Composable
                override fun Picker(modifier: Modifier, tagKey: String?, closes: () -> Unit) {}
            }

            @Composable
            public fun Page() {
                @Composable
                fun Row(tagKey: String?, wide: Boolean) {}
            }
            """.trimIndent()
        assertEquals(0, TagKeyLast().lint(code).size)
    }
}
