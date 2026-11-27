package com.pantrixui.android.demo

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import com.pantrixui.android.demo.samples.DiagnosticsDuplicateTag
import com.pantrixui.android.demo.samples.DiagnosticsGraphCycle
import com.pantrixui.android.demo.samples.DiagnosticsInspectorAtTheTop
import com.pantrixui.android.demo.samples.DiagnosticsInspectorOverAScreen
import com.pantrixui.android.demo.samples.DiagnosticsLog
import com.pantrixui.android.demo.samples.DiagnosticsLowContrast
import com.pantrixui.android.demo.samples.DiagnosticsMissingName
import com.pantrixui.android.demo.samples.DiagnosticsNoStrings
import com.pantrixui.android.demo.samples.DiagnosticsOwnComponent
import com.pantrixui.android.demo.samples.DiagnosticsShadowedShortcut
import com.pantrixui.android.demo.samples.DiagnosticsSmallTouchTarget
import com.pantrixui.android.demo.shell.demoCommandRoot
import com.pantrixui.android.demo.theme.AppTheme
import com.pantrixui.android.demo.theme.LocalDemoFindings
import com.pantrixui.android.foundation.diagnostics.PantrixCheck
import com.pantrixui.android.foundation.diagnostics.PantrixFindings
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * The pages "Diagnostics" and "Diagnostics Inspector": each example's own theme keeps what it finds and shows it.
 * Drawn as the app draws them, under the app's own shortcut, each example shows the findings it is about and no
 * other, and nothing of theirs reaches the app's own findings.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class DiagnosticsSamplesTest {
    @Test
    fun every_example_shows_the_finding_it_is_about_and_no_other() =
        runSizedComposeUiTest(width = WIDTH, height = HEIGHT) {
            lateinit var app: PantrixFindings
            setContent {
                AppTheme {
                    app = LocalDemoFindings.current
                    Column(Modifier.demoCommandRoot(onOpen = {}).verticalScroll(rememberScrollState())) {
                        DiagnosticsLowContrast()
                        DiagnosticsMissingName()
                        DiagnosticsSmallTouchTarget()
                        DiagnosticsDuplicateTag()
                        DiagnosticsNoStrings()
                        DiagnosticsShadowedShortcut()
                        DiagnosticsGraphCycle()
                        DiagnosticsOwnComponent()
                        DiagnosticsLog()
                    }
                }
            }
            mainClock.advanceTimeBy(LONG_ENOUGH)
            val shown = PantrixCheck.entries.associate { check ->
                check.name to onAllNodesWithText(check.name).fetchSemanticsNodes().size
            }
            // The brand's pale button and the app's own swatch read too low, and the graph and the app's own row of the
            // same steps both run in a circle; each other check is one example's.
            val twice = setOf(PantrixCheck.LowContrast, PantrixCheck.GraphCycle)
            val expected = PantrixCheck.entries.associate { check -> check.name to if (check in twice) 2 else 1 }
            assertEquals(expected, shown)
            assertEquals(emptyList(), app.all)
        }

    /** Each inspector on the page "Diagnostics Inspector" counts its own screen's two findings, and no other's. */
    @Test
    fun each_inspector_counts_the_two_findings_of_its_own_screen() =
        runSizedComposeUiTest(width = WIDTH, height = HEIGHT) {
            setContent {
                AppTheme {
                    Column(Modifier.demoCommandRoot(onOpen = {}).verticalScroll(rememberScrollState())) {
                        DiagnosticsInspectorOverAScreen()
                        DiagnosticsInspectorAtTheTop()
                    }
                }
            }
            mainClock.advanceTimeBy(LONG_ENOUGH)
            onNodeWithTag("Button_orders_findings").assertContentDescriptionEquals("Bulgular: 2")
            onNodeWithTag("Button_orders_top_findings").assertContentDescriptionEquals("Bulgular: 2")
        }

    private companion object {
        const val WIDTH = 900
        const val HEIGHT = 3000

        /** Longer than any finding waits: a tag carried twice waits a second and a half. */
        const val LONG_ENOUGH = 2_000L
    }
}
