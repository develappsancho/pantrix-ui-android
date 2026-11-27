package com.pantrixui.android.plugins.ai

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** What [TypeKinds] makes of a type as a signature writes it. */
class TypeKindsTest {
    private val library = mapOf(
        "NavigationItem" to "com.pantrixui.android.components.navigation.NavigationItem",
        "ButtonVariant" to "com.pantrixui.android.components.elements.button.ButtonVariant",
        "ChartSeries" to "com.pantrixui.android.components.chart.common.ChartSeries",
        "ChartSeries.Line" to "com.pantrixui.android.components.chart.common.ChartSeries.Line"
    )

    private val kinds = TypeKinds(
        resolve = { library[it] },
        isEnum = { it.endsWith("ButtonVariant") }
    )

    private fun kind(type: String) = kinds.of(type, typeParameters = setOf("T")).kind

    @Test
    fun a_value_written_out_is_data() {
        assertEquals("string", kind("String"))
        assertEquals("boolean", kind("Boolean"))
        assertEquals("integer", kind("Int"))
        assertEquals("integer", kind("Long"))
        assertEquals("number", kind("Float"))
        assertEquals("number", kind("Number"))
        assertEquals("color", kind("Color"))
        assertEquals("dimension", kind("Dp"))
        assertEquals("dimension", kind("TextUnit"))
    }

    @Test
    fun a_lambda_is_code_and_a_composable_one_is_a_slot() {
        assertEquals("composable", kind("@Composable () -> Unit"))
        assertEquals("composable", kind("(@Composable () -> Unit)?"))
        assertEquals("composable", kind("@Composable RowScope.() -> Unit"))
        assertEquals("function", kind("() -> Unit"))
        assertEquals("function", kind("(Boolean) -> Unit"))
        assertEquals("function", kind("((Double) -> String)?"))
        assertEquals("function", kind("suspend () -> Unit"))
        assertEquals("modifier", kind("Modifier"))
    }

    @Test
    fun a_type_of_the_library_is_named_by_its_id() {
        val variant = kinds.of("ButtonVariant")
        assertEquals("enum", variant.kind)
        assertEquals("com.pantrixui.android.components.elements.button.ButtonVariant", variant.ref)
        assertEquals("type", kind("ChartSeries"))
        assertEquals("com.pantrixui.android.components.chart.common.ChartSeries.Line", kinds.of("ChartSeries.Line").ref)
    }

    @Test
    fun a_collection_names_the_type_it_holds() {
        val items = kinds.of("List<NavigationItem>")
        assertEquals("list", items.kind)
        assertEquals("com.pantrixui.android.components.navigation.NavigationItem", items.ref)
        val series = kinds.of("Map<String, ChartSeries>")
        assertEquals("map", series.kind)
        assertEquals("com.pantrixui.android.components.chart.common.ChartSeries", series.ref)
        assertNull(kinds.of("List<String>").ref)
        assertNull(kinds.of("List<(Int) -> Unit>").ref)
        assertEquals("list", kind("IntArray"))
    }

    @Test
    fun what_takes_null_says_so_and_what_is_none_of_these_is_external() {
        assertTrue(kinds.of("String?").nullable)
        assertTrue(kinds.of("(() -> Unit)?").nullable)
        assertFalse(kinds.of("String").nullable)
        assertEquals("generic", kind("T"))
        assertEquals("generic", kind("T?"))
        assertEquals("external", kind("TextStyle"))
        assertNull(kinds.of("TextStyle").ref)
    }
}
