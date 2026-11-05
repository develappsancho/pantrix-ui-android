package com.pantrixui.android.plugins.abi

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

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
    fun `a composable's parameters stop before the composer, and the synthetic functions are left out`() {
        val functions = functionsOf(before)
        assertEquals(
            listOf(
                DumpedFunction(THEME, "PantrixTheme", listOf("Z", "Lkotlin/jvm/functions/Function2;")),
                DumpedFunction(SPACING, "<init>", listOf("F", "F")),
                DumpedFunction(SPACING, "copy-a", listOf("F", "F"))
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
        assertEquals(listOf("PantrixTheme", "<init>", "copy-a"), broken.map { it.name })
        assertTrue(broken.first().written.startsWith("PantrixThemeKt.PantrixTheme(Z, Function2"), broken.first().written)
    }

    private companion object {
        const val THEME = "com/pantrixui/android/foundation/theme/PantrixThemeKt"
        const val SPACING = "com/pantrixui/android/foundation/token/spacing/PantrixSpacing"
    }
}
