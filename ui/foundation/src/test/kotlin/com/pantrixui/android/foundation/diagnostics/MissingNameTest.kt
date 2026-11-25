package com.pantrixui.android.foundation.diagnostics

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.foundation.advanceTimeBy
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/** A control or a picture whose name, what a screen reader says for it, is blank. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class MissingNameTest {
    @Test
    fun a_blank_name_is_a_finding() = runComposeUiTest {
        val findings = PantrixFindings()
        setContent { PantrixTheme(diagnostics = findings) { TestScope(TOOLBAR) { Named(" ") } } }
        advanceTimeBy(LONG_ENOUGH)
        val finding = findings.all.single()
        assertEquals(PantrixCheck.MissingName, finding.check)
        assertEquals("IconButton", finding.component)
        assertEquals(TAG, finding.testTag)
        assertEquals(TOOLBAR, finding.screen)
    }

    @Test
    fun a_name_and_no_name_given_are_no_finding() = runComposeUiTest {
        val findings = PantrixFindings()
        setContent {
            PantrixTheme(diagnostics = findings) {
                Column {
                    Named("Close")
                    Named(null, tag = "Toolbar.IconButton_menu")
                }
            }
        }
        advanceTimeBy(LONG_ENOUGH)
        assertEquals(emptyList(), findings.all)
    }

    /**
     * A name that comes a moment late, as one an app loads after its first frame does, is no finding; one that is
     * still blank after a second and a half is, and a blank name that changes keeps its time.
     */
    @Test
    fun a_name_that_comes_a_moment_late_is_no_finding() = runComposeUiTest {
        // The clock is driven by hand: a suspicion waits on frames, which a test's own clock would run through.
        mainClock.autoAdvance = false
        val findings = PantrixFindings()
        var name by mutableStateOf("")
        setContent { PantrixTheme(diagnostics = findings) { Named(name) } }
        advanceTimeBy(A_SECOND)
        name = "Close"
        advanceTimeBy(LONG_ENOUGH)
        assertEquals(emptyList(), findings.all, "named within the wait")
        name = ""
        advanceTimeBy(A_SECOND)
        name = " "
        advanceTimeBy(A_SECOND)
        assertEquals(1, findings.all.size, "blank the whole while, though it changed")
    }

    @Test
    fun a_name_that_is_emptied_is_a_finding_until_it_is_given_again() = runComposeUiTest {
        val told = mutableListOf<PantrixFinding>()
        var name by mutableStateOf("Close")
        setContent { PantrixTheme(diagnostics = PantrixDiagnostics { told += it }) { Named(name) } }
        advanceTimeBy(A_SECOND)
        name = ""
        advanceTimeBy(LONG_ENOUGH)
        name = "Close"
        advanceTimeBy(A_SECOND)
        name = ""
        advanceTimeBy(LONG_ENOUGH)
        assertEquals(2, told.size, "told each time the name was emptied")
    }

    /** An icon button tagged [tag] whose name is [name]. */
    @Composable
    private fun Named(
        name: String?,
        tag: String = TAG
    ) {
        Box(Modifier.size(SIDE).pantrixTestTag(tag).checkName("IconButton", name))
    }

    private companion object {
        const val TOOLBAR = "Toolbar"
        const val TAG = "Toolbar.IconButton_close"
        const val A_SECOND = 1_000L

        /** Longer than a blank name is waited for before it is reported. */
        const val LONG_ENOUGH = 2_000L
        val SIDE = 20.dp
    }
}
