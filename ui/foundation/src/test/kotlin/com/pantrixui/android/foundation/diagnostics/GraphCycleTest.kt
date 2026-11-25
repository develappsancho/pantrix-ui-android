package com.pantrixui.android.foundation.diagnostics

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.foundation.advanceTimeBy
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/** A graph's links that close a circle: reported while there are any, and nothing measured while the checks are off. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class GraphCycleTest {
    @Test
    fun a_link_that_closes_a_circle_is_a_finding() = runComposeUiTest {
        val findings = PantrixFindings()
        setContent { PantrixTheme(diagnostics = findings) { Cycles(listOf("c → a")) } }
        advanceTimeBy(A_SECOND)
        val finding = findings.all.single()
        assertEquals(PantrixCheck.GraphCycle, finding.check)
        assertEquals("Graph", finding.component)
        assertEquals(TAG, finding.testTag)
        assertEquals(mapOf("cycles" to "c → a"), finding.values)
    }

    @Test
    fun no_circle_and_checks_that_are_off_find_nothing() = runComposeUiTest {
        val findings = PantrixFindings()
        var on by mutableStateOf<PantrixDiagnostics>(PantrixDiagnostics.Off)
        var cycles by mutableStateOf(emptyList<String>())
        setContent { PantrixTheme(diagnostics = on) { Cycles(cycles) } }
        cycles = listOf("b → a")
        advanceTimeBy(A_SECOND)
        assertEquals(emptyList(), findings.all, "off, nothing is looked for")
        on = findings
        cycles = emptyList()
        advanceTimeBy(A_SECOND)
        assertEquals(emptyList(), findings.all, "on, but no circle")
        cycles = listOf("b → a")
        advanceTimeBy(A_SECOND)
        assertEquals(PantrixCheck.GraphCycle, findings.all.single().check, "a circle once they are on")
    }

    @androidx.compose.runtime.Composable
    private fun Cycles(cycles: List<String>) {
        Box(Modifier.size(40.dp).pantrixTestTag(TAG).checkGraphCycles(component = "Graph", cycles = cycles))
    }

    private companion object {
        const val TAG = "Graph_flow"
        const val A_SECOND = 1_000L
    }
}
