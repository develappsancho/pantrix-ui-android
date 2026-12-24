package com.pantrixui.android.foundation.diagnostics

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.foundation.a11y.minTouchTarget
import com.pantrixui.android.foundation.advanceTimeBy
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/** A control whose parent gives it less room than the theme's touch target. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class SmallTouchTargetTest {
    @Test
    fun a_control_given_less_room_than_its_target_for_half_a_second_is_a_finding() = runComposeUiTest {
        val findings = PantrixFindings()
        setContent {
            PantrixTheme(diagnostics = findings) {
                TestScope(FORM) { Room(SQUEEZED) }
            }
        }
        advanceTimeBy(A_SECOND)
        val finding = findings.all.single()
        assertEquals(PantrixCheck.SmallTouchTarget, finding.check)
        assertEquals("Button", finding.component)
        assertEquals(TAG, finding.testTag)
        assertEquals(FORM, finding.screen)
        assertEquals(mapOf("width" to "40", "height" to "40", "needed" to "48"), finding.values)
    }

    @Test
    fun a_control_squeezed_one_way_is_given_its_room_that_way() = runComposeUiTest {
        val findings = PantrixFindings()
        setContent {
            PantrixTheme(diagnostics = findings) {
                Box(Modifier.width(NARROW)) { Box(Modifier.pantrixTestTag(TAG).minTouchTarget(TARGET)) }
            }
        }
        advanceTimeBy(A_SECOND)
        assertEquals(mapOf("width" to "30", "height" to "48", "needed" to "48"), findings.all.single().values)
    }

    @Test
    fun a_control_given_its_room_is_no_finding() = runComposeUiTest {
        val findings = PantrixFindings()
        setContent { PantrixTheme(diagnostics = findings) { Room(ROOMY) } }
        advanceTimeBy(A_SECOND)
        assertEquals(emptyList(), findings.all)
    }

    /** A window that has no size yet, a tab opened behind another, lays its controls out in no room at all. */
    @Test
    fun a_control_in_no_room_at_all_is_no_finding() = runComposeUiTest {
        val findings = PantrixFindings()
        setContent { PantrixTheme(diagnostics = findings) { Room(0.dp) } }
        mainClock.advanceTimeBy(A_SECOND)
        assertEquals(emptyList(), findings.all)
    }

    @Test
    fun a_control_squeezed_for_a_moment_as_a_row_opens_is_no_finding() = runComposeUiTest {
        mainClock.autoAdvance = false
        val findings = PantrixFindings()
        var side by mutableStateOf(SQUEEZED)
        setContent { PantrixTheme(diagnostics = findings) { Room(side) } }
        advanceTimeBy(A_MOMENT)
        side = ROOMY
        advanceTimeBy(A_SECOND)
        assertEquals(emptyList(), findings.all)
    }

    @Test
    fun diagnostics_turned_on_later_find_a_control_squeezed_before() = runComposeUiTest {
        val findings = PantrixFindings()
        var diagnostics: PantrixDiagnostics by mutableStateOf(PantrixDiagnostics.Off)
        setContent { PantrixTheme(diagnostics = diagnostics) { Room(SQUEEZED) } }
        advanceTimeBy(A_SECOND)
        diagnostics = findings
        advanceTimeBy(A_SECOND)
        assertEquals(listOf(PantrixCheck.SmallTouchTarget), findings.all.map { it.check })
    }

    /** A button of [TARGET] in a room of [side]. */
    @Composable
    private fun Room(side: Dp) {
        Box(Modifier.size(side)) { Box(Modifier.pantrixTestTag(TAG).minTouchTarget(TARGET)) }
    }

    private companion object {
        const val FORM = "Form"
        const val TAG = "Form.Button_ok"
        const val A_MOMENT = 300L
        const val A_SECOND = 1_000L
        val TARGET = 48.dp
        val SQUEEZED = 40.dp
        val ROOMY = 64.dp
        val NARROW = 30.dp
    }
}
