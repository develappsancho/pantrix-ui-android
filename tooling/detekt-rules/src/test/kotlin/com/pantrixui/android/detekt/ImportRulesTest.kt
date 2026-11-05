package com.pantrixui.android.detekt

import com.pantrixui.android.detekt.rules.NoFoundationPrimitive
import com.pantrixui.android.detekt.rules.NoMaterialImport
import io.gitlab.arturbosch.detekt.test.lint
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The two rules that look at what a file names: Material, and Foundation's text primitives. */
class ImportRulesTest {
    private val material = NoMaterialImport()
    private val primitive = NoFoundationPrimitive()

    @Test
    fun `Material is found by an import, a qualified call and a type`() {
        assertEquals(1, material.lint("import androidx.compose.material3.Text").size)
        assertEquals(1, material.lint("import androidx.compose.material.icons.Icons").size)
        assertEquals(1, material.lint("fun f() { androidx.compose.material3.Text(\"a\") }").size)
        assertEquals(1, material.lint("val s: androidx.compose.material3.ColorScheme? = null").size)
        val finding = material.lint("import androidx.compose.material3.Button").single()
        assertTrue("comes from Material (androidx.compose.material3)" in finding.message)
    }

    @Test
    fun `what only begins like Material, and Foundation itself, are left alone`() {
        assertEquals(0, material.lint("import androidx.compose.materialx.Thing").size)
        assertEquals(0, material.lint("import androidx.compose.foundation.layout.Box").size)
        assertEquals(0, material.lint("package androidx.compose.material3.sample").size)
    }

    @Test
    fun `a text primitive is found and its wrapper named`() {
        val finding = primitive.lint("import androidx.compose.foundation.text.BasicTextField").single()
        assertTrue("use PantrixTextField" in finding.message)
        assertEquals(1, primitive.lint("fun f() { androidx.compose.foundation.text.BasicText(\"a\") }").size)
        assertEquals(1, primitive.lint("import androidx.compose.foundation.text.BasicSecureTextField").size)
        assertEquals(0, primitive.lint("import androidx.compose.foundation.text.KeyboardOptions").size)
    }
}
