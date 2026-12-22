package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.datatable.DataTableColumn
import com.pantrixui.android.components.data.datatable.PantrixDataTable
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.overlay.common.OverlayPresentation
import com.pantrixui.android.components.overlay.menu.PantrixMenu
import com.pantrixui.android.components.overlay.menu.PantrixMenuItem
import com.pantrixui.android.foundation.diagnostics.PantrixCheck
import com.pantrixui.android.foundation.diagnostics.PantrixFindings
import com.pantrixui.android.testing.RecordingAnalytics
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * A column that fits its content measures its header and its cells in a copy that is never placed. The copy is no
 * second table: its tags are not counted twice, an open menu in a cell opens once, beside the cell that is drawn, and
 * what the copy would report is reported nowhere.
 */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class DataTableFitCopyTest {
    @Test
    fun a_fitting_column_s_open_menu_opens_once_and_its_tags_are_counted_once() = runComposeUiTest {
        val findings = PantrixFindings()
        val analytics = RecordingAnalytics()
        setContent {
            TestTheme(diagnostics = findings, analytics = analytics) {
                Box(Modifier.fillMaxSize()) {
                    PantrixDataTable(
                        rows = FUNNELS,
                        columns = listOf(
                            DataTableColumn.text<String>(key = "name", header = "Funnel") { it },
                            DataTableColumn(key = "actions", header = "", fitsContent = true) { funnel ->
                                PantrixMenu(
                                    visible = funnel == OPEN,
                                    onDismissRequest = {},
                                    anchor = { PantrixButton(text = "More", onClick = {}, tagKey = "more_$funnel") },
                                    presentation = OverlayPresentation.Popover,
                                    tagKey = "menu_$funnel"
                                ) {
                                    PantrixMenuItem(text = "Rename", onClick = {}, tagKey = "rename")
                                }
                            }
                        ),
                        modifier = Modifier.width(600.dp),
                        rowKey = { it },
                        tagKey = "funnels"
                    )
                }
            }
        }
        waitForIdle()
        mainClock.advanceTimeBy(LONG_ENOUGH)
        onAllNodesWithText("Rename", useUnmergedTree = true).assertCountEquals(1)
        onAllNodes(taggedAs("Menu_menu_$OPEN"), useUnmergedTree = true).assertCountEquals(1)
        FUNNELS.forEach { funnel ->
            onAllNodes(taggedAs("Button_more_$funnel"), useUnmergedTree = true).assertCountEquals(1)
        }
        assertEquals(emptyList(), findings.all.filter { it.check == PantrixCheck.DuplicateTestTag })
        val opened = analytics.events.count { it.component == "Menu" && it.action == "open" }
        assertEquals(1, opened, "${analytics.events}")
    }

    /** A node whose tag is [tag], inside whatever scopes it stands in. */
    private fun taggedAs(tag: String) = SemanticsMatcher("tagged $tag") { node ->
        node.config.getOrNull(SemanticsProperties.TestTag)?.let { it == tag || it.endsWith(".$tag") } == true
    }

    private companion object {
        val FUNNELS = listOf("signup", "checkout", "onboarding")
        const val OPEN = "checkout"

        /** Longer than any finding waits: a tag carried twice waits a second and a half. */
        const val LONG_ENOUGH = 2_000L
    }
}
