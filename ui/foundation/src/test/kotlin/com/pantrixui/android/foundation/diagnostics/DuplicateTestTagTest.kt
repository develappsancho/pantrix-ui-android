package com.pantrixui.android.foundation.diagnostics

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToIndex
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
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** Two nodes of a window that carry one automation tag, which a test that looks for the tag cannot tell apart. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class DuplicateTestTagTest {
    @Test
    fun two_nodes_that_carry_one_tag_for_longer_than_a_page_transition_are_one_finding() = runComposeUiTest {
        val findings = PantrixFindings()
        setContent {
            PantrixTheme(diagnostics = findings) {
                TestScope(PAY) {
                    Column {
                        Box(Modifier.size(SIDE).pantrixTestTag(GO))
                        Box(Modifier.size(SIDE).pantrixTestTag(GO))
                    }
                }
            }
        }
        advanceTimeBy(LONG_ENOUGH)
        val finding = findings.all.single()
        assertEquals(PantrixCheck.DuplicateTestTag, finding.check)
        assertEquals("Button", finding.component)
        assertEquals(GO, finding.testTag)
        assertEquals(PAY, finding.screen)
        assertEquals(mapOf("count" to "2"), finding.values)
        assertTrue(GO in finding.message, finding.message)
    }

    @Test
    fun a_tag_carried_twice_for_a_moment_is_not_reported() = runComposeUiTest {
        mainClock.autoAdvance = false
        val findings = PantrixFindings()
        var twice by mutableStateOf(true)
        setContent {
            PantrixTheme(diagnostics = findings) {
                Box(Modifier.size(SIDE).pantrixTestTag(GO))
                if (twice) Box(Modifier.size(SIDE).pantrixTestTag(GO))
            }
        }
        advanceTimeBy(A_MOMENT)
        twice = false
        advanceTimeBy(LONG_ENOUGH)
        assertEquals(emptyList(), findings.all)
    }

    @Test
    fun a_tag_two_pages_carry_while_one_gives_way_to_the_other_is_not_reported() = runComposeUiTest {
        mainClock.autoAdvance = false
        val findings = PantrixFindings()
        var leaving by mutableStateOf(true)
        setContent {
            PantrixTheme(diagnostics = findings) {
                // The page that comes, and the one that goes while a transition shows them both.
                Box(Modifier.size(SIDE).pantrixTestTag(GO))
                if (leaving) Box(Modifier.size(SIDE).pantrixTestTag(GO))
            }
        }
        advanceTimeBy(A_TRANSITION)
        leaving = false
        advanceTimeBy(LONG_ENOUGH)
        assertEquals(emptyList(), findings.all)
    }

    @Test
    fun nodes_of_different_tags_are_no_finding_and_each_keeps_its_tag_for_a_test() = runComposeUiTest {
        val findings = PantrixFindings()
        setContent {
            PantrixTheme(diagnostics = findings) {
                Column {
                    Box(Modifier.size(SIDE).pantrixTestTag(GO))
                    Box(Modifier.size(SIDE).pantrixTestTag(BACK))
                }
            }
        }
        advanceTimeBy(LONG_ENOUGH)
        assertEquals(emptyList(), findings.all)
        onNodeWithTag(GO).assertExists()
        onNodeWithTag(BACK).assertExists()
    }

    @Test
    fun nothing_is_counted_while_the_diagnostics_are_off_and_the_tags_are_set_all_the_same() = runComposeUiTest {
        var desk: DiagnosticsDesk? = null
        setContent {
            PantrixTheme {
                desk = LocalDiagnosticsDesk.current
                Box(Modifier.size(SIDE).pantrixTestTag(GO))
                Box(Modifier.size(SIDE).pantrixTestTag(GO))
            }
        }
        advanceTimeBy(LONG_ENOUGH)
        assertEquals(0, desk?.tags?.count(GO))
        onAllNodesWithTag(GO).assertCountEquals(2)
    }

    @Test
    fun diagnostics_turned_on_while_the_screen_is_shown_count_the_tags_it_shows() = runComposeUiTest {
        val findings = PantrixFindings()
        var diagnostics: PantrixDiagnostics by mutableStateOf(PantrixDiagnostics.Off)
        setContent {
            PantrixTheme(diagnostics = diagnostics) {
                Box(Modifier.size(SIDE).pantrixTestTag(GO))
                Box(Modifier.size(SIDE).pantrixTestTag(GO))
            }
        }
        advanceTimeBy(LONG_ENOUGH)
        diagnostics = findings
        advanceTimeBy(LONG_ENOUGH)
        assertEquals(listOf(GO), findings.all.map { it.testTag })
    }

    @Test
    fun a_node_given_another_tag_is_counted_under_the_new_one() = runComposeUiTest {
        mainClock.autoAdvance = false
        val findings = PantrixFindings()
        var second by mutableStateOf(GO)
        setContent {
            PantrixTheme(diagnostics = findings) {
                Box(Modifier.size(SIDE).pantrixTestTag(GO))
                Box(Modifier.size(SIDE).pantrixTestTag(second))
            }
        }
        advanceTimeBy(A_MOMENT)
        second = BACK
        advanceTimeBy(LONG_ENOUGH)
        assertEquals(emptyList(), findings.all, "a tag the node no longer carries was reported")
        second = GO
        advanceTimeBy(LONG_ENOUGH)
        assertEquals(listOf(GO), findings.all.map { it.testTag })
    }

    @Test
    fun the_rows_of_a_list_that_scrolls_and_reuses_them_are_no_duplicates() = runComposeUiTest {
        val findings = PantrixFindings()
        setContent {
            PantrixTheme(diagnostics = findings) {
                LazyColumn(Modifier.height(LIST_HEIGHT).pantrixTestTag(LIST)) {
                    items(count = ROWS, key = { it }) { row -> Box(Modifier.size(SIDE).pantrixTestTag("Row_$row")) }
                }
            }
        }
        onNodeWithTag(LIST).performScrollToIndex(ROWS / 2)
        onNodeWithTag(LIST).performScrollToIndex(ROWS - 1)
        onNodeWithTag(LIST).performScrollToIndex(0)
        advanceTimeBy(LONG_ENOUGH)
        assertEquals(emptyList(), findings.all)
    }

    @Test
    fun a_finding_knows_where_one_of_its_nodes_is() = runComposeUiTest {
        val findings = PantrixFindings()
        setContent {
            PantrixTheme(diagnostics = findings) {
                Column {
                    Box(Modifier.size(SIDE).pantrixTestTag(GO))
                    Box(Modifier.size(SIDE).pantrixTestTag(GO))
                }
            }
        }
        advanceTimeBy(LONG_ENOUGH)
        val bounds = assertNotNull(findings.boundsOf(findings.all.single()))
        val nodes = onAllNodesWithTag(GO).fetchSemanticsNodes().map { it.boundsInWindow }
        assertTrue(nodes.any { it.isCloseTo(bounds) }, "$bounds is the bounds of neither node: $nodes")
    }

    @Test
    fun the_component_of_a_tag_is_the_name_its_last_part_starts_with() {
        assertEquals("Button", componentOf("Checkout.Button_pay"))
        assertEquals("Button", componentOf("Button#1k3z9"))
        assertEquals("IconButton", componentOf("FileItem_report.IconButton_remove"))
        assertEquals(null, componentOf("login_button"))
        assertEquals(null, componentOf("JsonView_doc.Line_$.items[0]"))
    }

    private fun Rect.isCloseTo(other: Rect): Boolean =
        listOf(left - other.left, top - other.top, right - other.right, bottom - other.bottom).all { it in -1f..1f }

    private companion object {
        const val PAY = "Pay"
        const val GO = "Pay.Button_go"
        const val BACK = "Pay.Button_back"
        const val LIST = "List_rows"
        const val ROWS = 200
        const val A_MOMENT = 300L

        /** As long as Android's page transition, and more: two pages stand together for it. */
        const val A_TRANSITION = 1_000L

        /** Longer than the second and a half a tag has to be carried twice before it is reported. */
        const val LONG_ENOUGH = 2_000L
        val SIDE = 20.dp
        val LIST_HEIGHT = 100.dp
    }
}
