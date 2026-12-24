package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.components.overlay.inspector.PantrixDiagnosticsInspector
import com.pantrixui.android.foundation.diagnostics.PantrixFindings
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.token.color.Light
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.testing.advanceTimeBy
import com.pantrixui.android.testing.untilShown
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The inspector over an app: a button with the number of findings, their list, and the outline of the one chosen. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class DiagnosticsInspectorTest {
    @Test
    fun nothing_is_shown_while_nothing_has_been_found() = runComposeUiTest {
        val findings = PantrixFindings()
        setContent { Inspected(findings, name = "Close") }
        advanceTimeBy(A_SECOND)
        onNodeWithTag(BUTTON).assertDoesNotExist()
    }

    @Test
    fun the_button_says_how_many_findings_there_are_and_opens_their_list() = runComposeUiTest {
        val findings = PantrixFindings()
        setContent { Inspected(findings, name = " ") }
        advanceTimeBy(A_SECOND)
        onNodeWithTag(BUTTON).assertContentDescriptionEquals("Findings: 1")
        onNodeWithTag(BUTTON).performClick()
        untilShown()
        onNodeWithText("MissingName").assertExists()
        onNodeWithTag(FINDING).assertExists()
    }

    @Test
    fun a_chosen_finding_is_outlined_where_its_node_is_until_the_next_press() = runComposeUiTest {
        val findings = PantrixFindings()
        setContent { Inspected(findings, name = " ") }
        advanceTimeBy(A_SECOND)
        onNodeWithTag(BUTTON).performClick()
        untilShown()
        onNodeWithTag(FINDING).performClick()
        onNodeWithTag(LIST).assertDoesNotExist()
        val node = onNodeWithTag(CLOSE).fetchSemanticsNode().boundsInRoot
        val around = IntRect(
            node.left.roundToInt() - ROOM,
            node.top.roundToInt() - ROOM,
            node.right.roundToInt() + ROOM,
            node.bottom.roundToInt() + ROOM
        )
        val outline = assertNotNull(outlineIn(around), "no outline is drawn around the node")
        assertTrue(outline.width >= node.width.roundToInt() - 1, "the outline is narrower than the node: $outline")
        onNodeWithTag(SCREEN).performClick()
        assertNull(outlineIn(around), "the outline stays after a press")
    }

    @Test
    fun clearing_forgets_the_findings_and_takes_the_button_away() = runComposeUiTest {
        val findings = PantrixFindings()
        setContent { Inspected(findings, name = " ") }
        advanceTimeBy(A_SECOND)
        onNodeWithTag(BUTTON).performClick()
        untilShown()
        onNodeWithTag(CLEAR).performClick()
        assertEquals(emptyList(), findings.all)
        onNodeWithTag(BUTTON).assertDoesNotExist()
    }

    /** The findings keep a sheet's own room at its two sides, as its title does. */
    @Test
    fun the_findings_stand_clear_of_the_sheet_s_sides() = runComposeUiTest {
        val findings = PantrixFindings()
        setContent { Inspected(findings, name = " ") }
        mainClock.advanceTimeBy(A_SECOND)
        onNodeWithTag(BUTTON).performClick()
        untilShown()
        val sheet = onNodeWithTag(LIST).getUnclippedBoundsInRoot()
        listOf(FINDING, CLEAR).forEach { tag ->
            val part = onNodeWithTag(tag).getUnclippedBoundsInRoot()
            assertEquals(16.dp to 16.dp, part.left - sheet.left to sheet.right - part.right, tag)
        }
    }

    /** Where the danger role's colour is drawn within [around]: the outline, and nothing where there is none. */
    private fun ComposeUiTest.outlineIn(around: IntRect): IntRect? =
        onRoot().captureToImage().toPixelMap().boundsOf(PantrixColors.Light.danger.color, within = around)

    /** An app whose icon button is named [name], under an inspector of [findings]. */
    @Composable
    private fun Inspected(
        findings: PantrixFindings,
        name: String
    ) {
        TestTheme(diagnostics = findings) {
            PantrixDiagnosticsInspector(findings, tagKey = "inspector") {
                Box(Modifier.fillMaxSize().pantrixTestTag(SCREEN)) {
                    PantrixIconButton(
                        imageVector = PantrixIcons.Close,
                        contentDescription = name,
                        onClick = {},
                        modifier = Modifier.align(Alignment.Center).padding(PADDING),
                        tagKey = "close"
                    )
                }
            }
        }
    }

    private companion object {
        const val BUTTON = "Button_inspector_findings"
        const val LIST = "Sheet_inspector_list"
        const val FINDING = "Card_inspector_finding_1"
        const val CLEAR = "Button_inspector_clear"
        const val CLOSE = "IconButton_close"
        const val SCREEN = "Screen"
        const val A_SECOND = 1_000L

        // The outline goes around the control's touch target, which is larger than what it draws.
        const val ROOM = 8
        val PADDING = 8.dp
    }
}
