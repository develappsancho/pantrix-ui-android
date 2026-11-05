package com.pantrixui.android.plugins.parity

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ParityTest {
    private val cmp =
        """
        public final class com/pantrixui/components/elements/button/ButtonKt {
        	public static final fun PantrixButton (Ljava/lang/String;Lkotlin/jvm/functions/Function0;Landroidx/compose/runtime/Composer;II)V
        }

        public abstract interface annotation class com/pantrixui/annotations/PantrixComponent : java/lang/annotation/Annotation {
        	public abstract fun name ()Ljava/lang/String;
        }

        public final class com/pantrixui/foundation/generated/resources/Res {
        	public static final field INSTANCE Lcom/pantrixui/foundation/generated/resources/Res;
        }
        """.trimIndent()

    private val expected = AbiDump.parse(Parity.toAndroidPackages(cmp))

    @Test
    fun `a dump is read as classes with their members, by name`() {
        val button = expected.classes.getValue("com/pantrixui/android/components/elements/button/ButtonKt")
        assertEquals(1, button.members.size)
        assertTrue(button.members.single().startsWith("public static final fun PantrixButton (Ljava/lang/String;"))
        val annotation = "public abstract interface annotation class com/pantrixui/android/annotations/PantrixComponent : " +
            "java/lang/annotation/Annotation {"
        assertEquals("com/pantrixui/android/annotations/PantrixComponent", AbiDump.nameOf(annotation))
        assertEquals(6, expected.declarations.size)
    }

    @Test
    fun `the other library's packages are moved into this library's, in names and in signatures alike`() {
        val moved = Parity.toAndroidPackages("fun f (Lcom/pantrixui/foundation/Theme;)Lcom/pantrixui/components/X;")
        assertEquals("fun f (Lcom/pantrixui/android/foundation/Theme;)Lcom/pantrixui/android/components/X;", moved)
    }

    @Test
    fun `an empty library has everything still to write, and fails nothing`() {
        val report = Parity.compare(expected, AbiDump.parse(""), KnownDifferences(emptyList()), emptySet())
        assertEquals(0, report.written)
        assertEquals(6, report.total)
        assertEquals(6, report.missing.size)
        assertFalse(report.fails)
    }

    @Test
    fun `what is missing in a package declared complete fails`() {
        val report = Parity.compare(
            expected,
            AbiDump.parse(""),
            KnownDifferences(emptyList()),
            setOf("com.pantrixui.android.components")
        )
        assertEquals(2, report.missingWhereComplete.size)
        assertTrue(report.fails)
    }

    @Test
    fun `an extra declaration fails unless a known difference says why`() {
        val actual = AbiDump.parse(
            """
            public final class com/pantrixui/android/foundation/AndroidOnlyKt {
            	public static final fun haptics ()V
            }
            """.trimIndent()
        )
        assertTrue(Parity.compare(expected, actual, KnownDifferences(emptyList()), emptySet()).fails)
        val known = KnownDifferences.parse(
            """
            # Android's own: no counterpart in the other library.
            com/pantrixui/android/foundation/AndroidOnlyKt # Android's haptics have no counterpart elsewhere
            com/pantrixui/android/foundation/generated/resources/Res # Compose Multiplatform's resources; R in this library
            """.trimIndent()
        )
        val report = Parity.compare(expected, actual, known, emptySet())
        assertTrue(report.extra.isEmpty())
        assertTrue(report.stale.isEmpty())
        assertEquals(4, report.explained.size)
        assertFalse(report.fails)
    }

    @Test
    fun `a known difference that matches nothing is stale and fails`() {
        val known = KnownDifferences.parse("com/pantrixui/android/foundation/Gone # it was once different")
        val report = Parity.compare(expected, AbiDump.parse(""), known, emptySet())
        assertEquals(1, report.stale.size)
        assertTrue(report.fails)
    }

    @Test
    fun `a known difference says why`() {
        assertFailsWith<IllegalArgumentException> { KnownDifferences.parse("com/pantrixui/android/foundation/Foo") }
    }

    @Test
    fun `a member's signature that differs is missing in one form and extra in the other`() {
        val actual = AbiDump.parse(
            """
            public final class com/pantrixui/android/components/elements/button/ButtonKt {
            	public static final fun PantrixButton (Ljava/lang/String;Landroidx/compose/runtime/Composer;II)V
            }
            """.trimIndent()
        )
        val report = Parity.compare(expected, actual, KnownDifferences(emptyList()), emptySet())
        assertEquals(1, report.extra.size)
        assertTrue(report.missing.any { it.member?.contains("Function0") == true })
        assertTrue(report.fails)
    }

    @Test
    fun `the report lists what fails first and the work by package`() {
        val text = Parity.compare(expected, AbiDump.parse(""), KnownDifferences(emptyList()), emptySet()).text(":ui:x")
        assertTrue(text.startsWith("Parity of :ui:x"))
        assertTrue("0 of 6 declarations written, 6 still to write" in text)
        assertTrue("Still to write in com.pantrixui.android.components.elements.button (2):" in text)
    }

    @Test
    fun `complete packages are read one a line, with comments`() {
        assertEquals(
            setOf("com.pantrixui.android.annotations", "com.pantrixui.android.components.elements"),
            CompletePackages.parse("# 12.3\ncom.pantrixui.android.annotations\n\ncom.pantrixui.android.components.elements # 12.4, 1\n")
        )
    }
}
