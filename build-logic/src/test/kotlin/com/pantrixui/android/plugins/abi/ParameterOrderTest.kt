package com.pantrixui.android.plugins.abi

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * A call that gives its arguments by position survives a parameter added at the end, or right before the `tagKey` of
 * what takes one, and nothing else.
 */
class ParameterOrderTest {
    private val before =
        """
        public final class com/pantrixui/android/foundation/theme/PantrixThemeKt {
        TABpublic static final fun PantrixTheme (ZLkotlin/jvm/functions/Function2;Landroidx/compose/runtime/Composer;II)V
        TABpublic static synthetic fun PantrixTheme${'$'}default (ZLkotlin/jvm/functions/Function2;ILjava/lang/Object;)V
        }

        public final class com/pantrixui/android/foundation/token/spacing/PantrixSpacing {
        TABpublic fun <init> (FF)V
        TABpublic synthetic fun <init> (FFILkotlin/jvm/internal/DefaultConstructorMarker;)V
        TABpublic final fun copy-a (FF)Lcom/pantrixui/android/foundation/token/spacing/PantrixSpacing;
        }
        """.trimIndent().replace("TAB", "\t")

    @Test
    fun `a composable's parameters stop before the composer, the synthetic functions are left out, and a hash goes`() {
        val functions = functionsOf(before)
        assertEquals(
            listOf(
                DumpedFunction(THEME, "PantrixTheme", listOf("Z", "Lkotlin/jvm/functions/Function2;")),
                DumpedFunction(SPACING, "<init>", listOf("F", "F")),
                DumpedFunction(SPACING, "copy", listOf("F", "F"))
            ),
            functions
        )
    }

    @Test
    fun `a parameter added last breaks no call`() {
        val after = before
            .replace("(ZLkotlin/jvm/functions/Function2;Landroidx", "(ZLkotlin/jvm/functions/Function2;[ILandroidx")
            .replace("<init> (FF)V", "<init> (FFF)V")
            .replace("copy-a (FF)", "copy-a (FFF)")
        assertEquals(emptyList(), brokenCalls(functionsOf(before), functionsOf(after)))
    }

    @Test
    fun `a parameter added before another, one that goes away, and a function that goes away break calls`() {
        val after = before
            .replace("(ZLkotlin/jvm/functions/Function2;Landroidx", "(FZLkotlin/jvm/functions/Function2;Landroidx")
            .replace("<init> (FF)V", "<init> (F)V")
            .replace("\tpublic final fun copy-a (FF)Lcom/pantrixui/android/foundation/token/spacing/PantrixSpacing;\n", "")
        val broken = brokenCalls(functionsOf(before), functionsOf(after))
        assertEquals(listOf("PantrixTheme", "<init>", "copy"), broken.map { it.name })
        assertTrue(broken.first().written.startsWith("PantrixThemeKt.PantrixTheme(Z, Function2"), broken.first().written)
    }

    private fun dump(vararg members: String): String = dumpOf("com/pantrixui/android/ButtonKt", *members)

    private fun dumpOf(
        owner: String,
        vararg members: String
    ): String = buildString {
        appendLine("public final class $owner {")
        members.forEach { appendLine("\t$it") }
        appendLine("}")
    }

    private fun tagsOf(code: String): TagPlaces = tagPlacesOf(listOf(code.trimIndent()))

    @Test
    fun `a function that takes a value class is known by its name without the hash after it`() {
        val functions = functionsOf(dump("public static final fun PantrixLink-NpZTi58 (${STRING}J${COMPOSER}II)V"))
        assertEquals(listOf("PantrixLink"), functions.map { it.name })
    }

    @Test
    fun `a parameter put in right before tagKey breaks nothing`() {
        val tags = tagsOf(
            """
            @Composable
            public fun PantrixButton(
                text: String,
                enabled: Boolean = true,
                loading: Boolean = false,
                tagKey: String? = null
            ) {
            }
            """
        )
        val before = functionsOf(dump("public static final fun PantrixButton (${STRING}Z$STRING${COMPOSER}II)V"))
        val after = functionsOf(dump("public static final fun PantrixButton (${STRING}ZZ$STRING${COMPOSER}II)V"))
        assertEquals(emptyList(), brokenCalls(before, after, tags))
        // Without the sources the key is a string like any other, and the new parameter stands among the others.
        assertEquals(listOf("ButtonKt.PantrixButton(String, Z, String)"), brokenCalls(before, after).map { it.written })
    }

    @Test
    fun `a parameter put in before a tagKey that a content lambda follows breaks nothing`() {
        val tags = tagsOf(
            """
            @Composable
            public fun PantrixCard(
                onClick: () -> Unit,
                modifier: Modifier = Modifier,
                border: Border? = null,
                tagKey: String? = null,
                content: @Composable () -> Unit
            ) {
            }
            """
        )
        val start = "Lkotlin/jvm/functions/Function0;Landroidx/compose/ui/Modifier;"
        val end = "${STRING}Lkotlin/jvm/functions/Function2;${COMPOSER}II"
        val before = functionsOf(dump("public static final fun PantrixCard ($start$end)V"))
        val after = functionsOf(dump("public static final fun PantrixCard (${start}Lcom/pantrixui/android/Border;$end)V"))
        assertEquals(emptyList(), brokenCalls(before, after, tags))
    }

    @Test
    fun `a parameter put in before a string that is no tagKey breaks the call`() {
        val tags = tagsOf(
            """
            public fun dateLabel(
                count: Int,
                gender: Gender,
                locale: String
            ): String = ""
            """
        )
        val before = functionsOf(dump("public static final fun dateLabel (I$STRING)$STRING"))
        val after = functionsOf(dump("public static final fun dateLabel (ILcom/pantrixui/android/Gender;$STRING)$STRING"))
        assertEquals(listOf("ButtonKt.dateLabel(I, String)"), brokenCalls(before, after, tags).map { it.written })
    }

    @Test
    fun `a class's constructor and its copy take a new property right before tagKey`() {
        val tags = tagsOf(
            """
            public data class TabItem(
                val key: String,
                val label: String,
                val badge: Int? = null,
                val tagKey: String? = null
            )
            """
        )
        val type = "Lcom/pantrixui/android/TabItem;"
        val before = functionsOf(
            dumpOf(
                "com/pantrixui/android/TabItem",
                "public fun <init> ($STRING$STRING$STRING)V",
                "public final fun copy ($STRING$STRING$STRING)$type"
            )
        )
        val after = functionsOf(
            dumpOf(
                "com/pantrixui/android/TabItem",
                "public fun <init> (${STRING}${STRING}Ljava/lang/Integer;$STRING)V",
                "public final fun copy (${STRING}${STRING}Ljava/lang/Integer;$STRING)$type"
            )
        )
        assertEquals(emptyList(), brokenCalls(before, after, tags))
    }

    @Test
    fun `an extension's receiver is its first parameter`() {
        val tags = tagsOf(
            """
            public fun LazyListScope.treeItems(
                nodes: List<TreeNode>,
                expanded: Set<String>,
                tagKey: String? = null
            ) {
            }
            """
        )
        val scope = "Landroidx/compose/foundation/lazy/LazyListScope;Ljava/util/List;"
        val before = functionsOf(dump("public static final fun treeItems ($scope$STRING)V"))
        val after = functionsOf(dump("public static final fun treeItems (${scope}Ljava/util/Set;$STRING)V"))
        assertEquals(emptyList(), brokenCalls(before, after, tags))
    }

    @Test
    fun `what a module keeps to itself, and what comments and strings say, take no key`() {
        val tags = tagsOf(
            """
            /** public fun PantrixButton(text: String, enabled: Boolean, tagKey: String?) */
            internal fun PantrixButton(
                text: String,
                enabled: Boolean,
                tagKey: String?
            ) {
            }

            val example = "public fun PantrixButton(text: String, enabled: Boolean, tagKey: String?)"
            """
        )
        val button = functionsOf(dump("public static final fun PantrixButton (${STRING}Z$STRING${COMPOSER}II)V"))
        assertEquals(emptySet(), tags.of(button.single()))
    }

    @Test
    fun `a generic function's type arguments and a lambda's arrow are no brackets that hold a comma`() {
        val tags = tagsOf(
            """
            public fun <T> PantrixSegmentButton(
                options: List<SegmentOption<T>>,
                selected: T,
                onSelect: (T) -> Unit,
                labels: Map<String, Int> = emptyMap(),
                tagKey: String? = null
            ) {
            }
            """
        )
        val segment = functionsOf(dump("public static final fun PantrixSegmentButton (L;L;L;L;$STRING${COMPOSER}II)V"))
        assertEquals(setOf(4), tags.of(segment.single()))
    }

    private companion object {
        const val THEME = "com/pantrixui/android/foundation/theme/PantrixThemeKt"
        const val SPACING = "com/pantrixui/android/foundation/token/spacing/PantrixSpacing"
        const val STRING = "Ljava/lang/String;"
        const val COMPOSER = "Landroidx/compose/runtime/Composer;"
    }
}
