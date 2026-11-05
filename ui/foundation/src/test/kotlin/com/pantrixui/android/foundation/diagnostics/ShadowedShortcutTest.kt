package com.pantrixui.android.foundation.diagnostics

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.foundation.advanceTimeBy
import com.pantrixui.android.foundation.keyboard.PantrixShortcut
import com.pantrixui.android.foundation.keyboard.onShortcut
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/** A shortcut that a node around it hears first, and that never runs where it is. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ShadowedShortcutTest {
    @Test
    fun a_shortcut_inside_another_of_the_same_keys_is_a_finding_on_the_inner_one() = runComposeUiTest {
        val findings = PantrixFindings()
        setContent { Theme(findings) { Nested(outer = SEARCH, inner = SEARCH) } }
        advanceTimeBy(A_SECOND)
        val finding = findings.all.single()
        assertEquals(PantrixCheck.ShadowedShortcut, finding.check)
        assertEquals(INNER, finding.testTag)
        assertEquals("Palette", finding.component)
        assertEquals(mapOf("shortcut" to "Ctrl+K"), finding.values)
    }

    @Test
    fun shortcuts_of_other_keys_and_shortcuts_side_by_side_are_no_finding() = runComposeUiTest {
        val findings = PantrixFindings()
        setContent {
            Theme(findings) {
                Column {
                    Nested(outer = SEARCH, inner = SAVE)
                    Box(Modifier.size(SIDE).onShortcut(SEARCH) { })
                    Box(Modifier.size(SIDE).onShortcut(SEARCH) { })
                }
            }
        }
        advanceTimeBy(A_SECOND)
        assertEquals(emptyList(), findings.all)
    }

    @Test
    fun an_outer_shortcut_that_is_off_lets_the_key_through_until_it_is_turned_on() = runComposeUiTest {
        val findings = PantrixFindings()
        var outerOn by mutableStateOf(false)
        setContent { Theme(findings) { Nested(outer = SEARCH, inner = SEARCH, outerOn = outerOn) } }
        advanceTimeBy(A_SECOND)
        assertEquals(emptyList(), findings.all)
        outerOn = true
        advanceTimeBy(A_SECOND)
        assertEquals(listOf(INNER), findings.all.map { it.testTag })
    }

    @Test
    fun the_finding_ends_with_the_outer_shortcut_and_comes_back_with_it() = runComposeUiTest {
        val told = mutableListOf<PantrixFinding>()
        var outer by mutableStateOf(true)
        setContent {
            Theme(PantrixDiagnostics { told += it }) {
                if (outer) Nested(outer = SEARCH, inner = SEARCH) else Nested(outer = SAVE, inner = SEARCH)
            }
        }
        advanceTimeBy(A_SECOND)
        outer = false
        advanceTimeBy(A_SECOND)
        outer = true
        advanceTimeBy(A_SECOND)
        assertEquals(2, told.size, "told while the outer one was there, and again when it came back")
    }

    @Composable
    private fun Theme(
        diagnostics: PantrixDiagnostics,
        content: @Composable () -> Unit
    ) {
        PantrixTheme(diagnostics = diagnostics, content = content)
    }

    /** A box that hears [outer] around one, tagged [INNER], that hears [inner]. */
    @Composable
    private fun Nested(
        outer: PantrixShortcut,
        inner: PantrixShortcut,
        outerOn: Boolean = true
    ) {
        Box(Modifier.onShortcut(outer, enabled = outerOn) { }) {
            Box(Modifier.size(SIDE).pantrixTestTag(INNER).onShortcut(inner) { })
        }
    }

    private companion object {
        const val INNER = "Palette_search"
        const val A_SECOND = 1_000L
        val SIDE = 20.dp
        val SEARCH = PantrixShortcut(Key.K, ctrl = true)
        val SAVE = PantrixShortcut(Key.S, ctrl = true)
    }
}
