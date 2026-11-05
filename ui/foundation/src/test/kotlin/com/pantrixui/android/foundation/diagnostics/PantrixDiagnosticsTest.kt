package com.pantrixui.android.foundation.diagnostics

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import com.pantrixui.android.foundation.advanceTimeBy
import com.pantrixui.android.foundation.advanceTimeByFrame
import com.pantrixui.android.foundation.theme.PantrixTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * Where a theme's findings go, and when: on a frame after a check raised them, once while they hold, and after half a
 * second where a layout raised them.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class PantrixDiagnosticsTest {
    @Test
    fun a_theme_looks_for_nothing_unless_it_is_given_diagnostics() = runComposeUiTest {
        var seen: PantrixDiagnostics? = null
        setContent { PantrixTheme { seen = LocalPantrixDiagnostics.current } }
        assertSame(PantrixDiagnostics.Off, seen)
        assertFalse(PantrixDiagnostics.Off.isOn)
        assertTrue(PantrixDiagnostics.Log.isOn)
    }

    @Test
    fun a_theme_inside_another_reports_where_that_one_does_unless_it_is_told_otherwise() = runComposeUiTest {
        val outer = PantrixFindings()
        val inner = PantrixFindings()
        var inheriting: PantrixDiagnostics? = null
        var told: PantrixDiagnostics? = null
        setContent {
            PantrixTheme(diagnostics = outer) {
                PantrixTheme { inheriting = LocalPantrixDiagnostics.current }
                PantrixTheme(diagnostics = inner) { told = LocalPantrixDiagnostics.current }
            }
        }
        assertSame(outer, inheriting)
        assertSame(inner, told)
    }

    @Test
    fun findings_are_kept_once_in_the_order_they_came_and_every_one_is_handed_on() {
        val handedOn = mutableListOf<PantrixFinding>()
        val findings = PantrixFindings(then = { handedOn += it })
        findings.report(BLANK_NAME)
        findings.report(SMALL_TARGET)
        findings.report(BLANK_NAME)
        assertEquals(listOf(BLANK_NAME, SMALL_TARGET), findings.all)
        assertEquals(listOf(BLANK_NAME, SMALL_TARGET, BLANK_NAME), handedOn)
        findings.clear()
        assertEquals(emptyList(), findings.all)
    }

    @Test
    fun a_suspicion_is_reported_on_the_frame_after_it_was_raised() = runComposeUiTest {
        mainClock.autoAdvance = false
        val findings = PantrixFindings()
        setContent { PantrixTheme(diagnostics = findings) { Raising(KEY) { Holder(findings) } } }
        assertEquals(emptyList(), findings.all, "a finding was reported while the screen was composed")
        advanceTimeByFrame()
        assertEquals(listOf(BLANK_NAME), findings.all)
    }

    @Test
    fun a_suspicion_a_layout_raises_is_reported_once_it_has_lasted_half_a_second() = runComposeUiTest {
        mainClock.autoAdvance = false
        val findings = PantrixFindings()
        setContent {
            PantrixTheme(diagnostics = findings) { Raising(KEY) { Holder(findings, reportAfterNanos = LASTING_NANOS) } }
        }
        advanceTimeBy(ALMOST_HALF_A_SECOND)
        assertEquals(emptyList(), findings.all, "reported before it had lasted half a second")
        advanceTimeBy(MORE_THAN_THE_REST)
        assertEquals(listOf(BLANK_NAME), findings.all)
    }

    @Test
    fun a_suspicion_dropped_before_half_a_second_is_not_reported() = runComposeUiTest {
        mainClock.autoAdvance = false
        val findings = PantrixFindings()
        var held by mutableStateOf(true)
        setContent {
            PantrixTheme(diagnostics = findings) {
                if (held) Raising(KEY) { Holder(findings, reportAfterNanos = LASTING_NANOS) }
            }
        }
        advanceTimeBy(ALMOST_HALF_A_SECOND)
        held = false
        advanceTimeBy(A_SECOND)
        assertEquals(emptyList(), findings.all)
    }

    @Test
    fun a_suspicion_is_reported_once_while_it_holds_and_again_when_it_comes_back() = runComposeUiTest {
        mainClock.autoAdvance = false
        val told = mutableListOf<PantrixFinding>()
        val sink = PantrixDiagnostics { told += it }
        var held by mutableStateOf(true)
        setContent {
            PantrixTheme(diagnostics = sink) {
                if (held) Raising(KEY) { Holder(sink) }
            }
        }
        advanceTimeBy(A_SECOND)
        assertEquals(1, told.size, "told while it held")
        held = false
        advanceTimeByFrame()
        held = true
        advanceTimeBy(A_SECOND)
        assertEquals(2, told.size, "told after it came back")
    }

    @Test
    fun holders_of_one_key_are_one_suspicion_and_the_diagnostics_of_each_are_told_once() = runComposeUiTest {
        mainClock.autoAdvance = false
        val page = PantrixFindings()
        val panel = PantrixFindings()
        setContent {
            PantrixTheme(diagnostics = page) {
                Raising(KEY) { Holder(page) }
                Raising(KEY) { Holder(page) }
                PantrixTheme(diagnostics = panel) { Raising(KEY) { Holder(panel) } }
            }
        }
        advanceTimeBy(A_SECOND)
        assertEquals(listOf(BLANK_NAME), page.all)
        assertEquals(listOf(BLANK_NAME), panel.all)
    }

    @Test
    fun the_desk_waits_on_frames_only_until_what_it_holds_is_reported() = runComposeUiTest {
        mainClock.autoAdvance = false
        val findings = PantrixFindings()
        var desk: DiagnosticsDesk? = null
        setContent {
            PantrixTheme(diagnostics = findings) {
                desk = LocalDiagnosticsDesk.current
                Raising(KEY) { Holder(findings, reportAfterNanos = LASTING_NANOS) }
            }
        }
        advanceTimeByFrame()
        assertTrue(desk?.isWatching == true, "the desk is not waiting for the suspicion to last")
        advanceTimeBy(A_SECOND)
        assertFalse(desk?.isWatching == true, "the desk still waits on frames with nothing to report")
    }

    @Test
    fun a_finding_is_written_to_the_log_with_its_check_its_place_and_its_values() {
        val finding = PantrixFinding(
            check = PantrixCheck.LowContrast,
            component = "Button",
            testTag = "Pay.Button_go",
            screen = "Pay",
            message = "The content is hard to read on the container.",
            values = mapOf("ratio" to "2.9", "needed" to "4.5")
        )
        assertEquals(
            "Pantrix LowContrast: The content is hard to read on the container. " +
                "(component Button, tag Pay.Button_go, screen Pay, ratio 2.9, needed 4.5)",
            finding.written()
        )
        val bare = PantrixFinding(
            check = PantrixCheck.NoStringsForLanguage,
            component = null,
            testTag = null,
            screen = null,
            message = "German."
        )
        assertEquals("Pantrix NoStringsForLanguage: German.", bare.written())
    }

    /** Raises what [holder] makes under [key] while it is in the composition, and drops it when it leaves. */
    @Composable
    private fun Raising(
        key: Any,
        holder: () -> SuspicionHolder
    ) {
        val desk = LocalDiagnosticsDesk.current ?: return
        DisposableEffect(desk, key) {
            val made = holder()
            desk.raise(key, made)
            onDispose { desk.drop(key, made) }
        }
    }

    /** What a check would hold: a blank name in [sink]'s theme. */
    private class Holder(
        override val sink: PantrixDiagnostics,
        override val reportAfterNanos: Long = 0L
    ) : SuspicionHolder {
        override fun finding(): PantrixFinding = BLANK_NAME

        override fun boundsInWindow(): Rect? = null
    }

    private companion object {
        const val KEY = "key"
        const val ALMOST_HALF_A_SECOND = 400L
        const val MORE_THAN_THE_REST = 150L
        const val A_SECOND = 1_000L
        val BLANK_NAME = PantrixFinding(
            check = PantrixCheck.MissingName,
            component = "IconButton",
            testTag = "IconButton_close",
            screen = null,
            message = "The name is blank."
        )
        val SMALL_TARGET = BLANK_NAME.copy(check = PantrixCheck.SmallTouchTarget, message = "The target is small.")
    }
}
