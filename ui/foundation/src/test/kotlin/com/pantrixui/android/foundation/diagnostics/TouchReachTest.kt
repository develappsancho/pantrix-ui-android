package com.pantrixui.android.foundation.diagnostics

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.foundation.a11y.checkTouchTarget
import com.pantrixui.android.foundation.advanceTimeBy
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * A control whose press reaches past what it draws: no finding while it reaches the touch target each way, and the
 * room it is pressed in where its neighbours leave it less, measured by its own size and what it may reach.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class TouchReachTest {
    @Test
    fun a_control_that_reaches_its_target_each_way_is_no_finding() = runComposeUiTest {
        val findings = PantrixFindings()
        setContent { PantrixTheme(diagnostics = findings) { Reaching(beyond = DpSize(12.dp, 12.dp)) } }
        advanceTimeBy(A_SECOND)
        assertEquals(emptyList(), findings.all)
    }

    @Test
    fun a_control_its_neighbours_leave_too_little_beside_it_is_a_finding_of_its_reach() = runComposeUiTest {
        val findings = PantrixFindings()
        setContent { PantrixTheme(diagnostics = findings) { Reaching(beyond = DpSize(4.dp, 30.dp)) } }
        advanceTimeBy(A_SECOND)
        val finding = findings.all.single()
        assertEquals(PantrixCheck.SmallTouchTarget, finding.check)
        assertEquals(TAG, finding.testTag)
        // 24 and 4 on either side across; 24 and as far as it needs, 12 on either side, up and down.
        assertEquals(mapOf("width" to "32", "height" to "48", "needed" to "48"), finding.values)
    }

    @Test
    fun with_the_diagnostics_off_nothing_is_found() = runComposeUiTest {
        val findings = PantrixFindings()
        setContent { PantrixTheme { Reaching(beyond = DpSize(0.dp, 0.dp)) } }
        advanceTimeBy(A_SECOND)
        assertEquals(emptyList(), findings.all)
    }

    @Composable
    private fun Reaching(beyond: DpSize) {
        Box(Modifier.pantrixTestTag(TAG).checkTouchTarget(48.dp, beyond).size(24.dp))
    }

    private companion object {
        const val TAG = "StatusBar_doc.Item_size"
        const val A_SECOND = 1_000L
    }
}
