package com.pantrixui.android.components

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.funnel.FunnelShape
import com.pantrixui.android.components.chart.funnel.FunnelStage
import com.pantrixui.android.components.chart.funnel.PantrixFunnelChart
import com.pantrixui.android.components.container.tab.PantrixTabs
import com.pantrixui.android.components.container.tab.TabIndicatorWidth
import com.pantrixui.android.components.container.tab.TabItem
import com.pantrixui.android.components.container.tab.TabsStyle
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.components.overlay.commandpalette.CommandGroup
import com.pantrixui.android.components.overlay.commandpalette.PantrixCommand
import com.pantrixui.android.components.overlay.commandpalette.PantrixCommandPalette
import com.pantrixui.android.components.overlay.select.PantrixSelect
import com.pantrixui.android.components.overlay.select.SelectOption
import com.pantrixui.android.components.overlay.select.SelectStyle
import com.pantrixui.android.foundation.token.typography.TypeRole
import com.pantrixui.android.testing.untilShown
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The second round of the console's findings: a standing funnel bar rounded at its free end alone, a command group's
 * note listed by itself, an option's mark on its name's line and a list wider than its box, a gap between tabs, a
 * group head's type, and the word for a field that has to be filled.
 */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class ConsoleSecondRoundTest {
    /** A standing bar is square where it stands and round at its free end: a corner at its foot is the bar's colour. */
    @Test
    fun a_standing_bar_is_round_at_its_free_end_alone() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixFunnelChart(
                    stages = listOf(FunnelStage("a", "A", 100)),
                    modifier = Modifier.width(120.dp).height(160.dp),
                    labels = null,
                    tooltip = null,
                    shape = FunnelShape.Steps,
                    orientation = Orientation.Horizontal,
                    style = ChartStyle(barRadius = 24.dp, gridWidth = 0.dp),
                    colors = ChartColors(series = listOf(BAR)),
                    tagKey = "steps"
                )
            }
        }
        val plot = drawnAs("Funnel_steps.Plot")
        val inset = 2
        assertEquals(BAR, plot[inset, plot.height - 1 - inset], "the foot's corner is square")
        assertTrue(plot[inset, inset] != BAR, "the free end's corner is round")
    }

    /** A group with a note is listed without commands while something else is listed, its note after its own mark. */
    @Test
    fun a_group_with_a_note_is_listed_by_itself() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixCommandPalette(
                    visible = true,
                    onDismissRequest = {},
                    commands = listOf(PantrixCommand(key = "new", label = "New project", group = "Create")),
                    onRun = {},
                    query = remember { TextFieldState() },
                    groups = listOf(CommandGroup("Actions", note = NOTE, noteLeading = { PantrixText("🔒") })),
                    tagKey = "notes"
                )
            }
        }
        untilShown()
        onNodeWithText("Actions", useUnmergedTree = true).assertExists()
        onNodeWithText(NOTE, useUnmergedTree = true).assertExists()
        assertTrue(boundsOfText("🔒").right <= boundsOfText(NOTE).left, "the note's mark before it")
        // Where nothing matches, the empty place says so, and no note stands alone.
        onNodeWithTag("CommandPalette_notes.TextField_query").performTextInput("zzz")
        waitForIdle()
        onNodeWithText(NOTE, useUnmergedTree = true).assertDoesNotExist()
    }

    /** An option's mark stands on its name's line, and a list given a least width is wider than its narrow box. */
    @Test
    fun an_option_s_mark_is_on_its_name_and_the_list_is_wider_than_its_box() = runComposeUiTest {
        setContent {
            TestTheme {
                Box(Modifier.fillMaxSize()) {
                    PantrixSelect(
                        options = listOf(
                            SelectOption(
                                value = "viewer",
                                label = "Viewer",
                                supportingText = "Reads everything",
                                leading = { PantrixText("●") }
                            )
                        ),
                        selected = null,
                        onSelect = {},
                        modifier = Modifier.offset(16.dp, 16.dp).width(150.dp),
                        style = SelectStyle(minListWidth = 260.dp),
                        tagKey = "role"
                    )
                }
            }
        }
        onNodeWithTag("Select_role").performClick()
        waitForIdle()
        val mark = boundsOfText("●")
        val name = boundsOfText("Viewer")
        val middle = (mark.top + mark.bottom) / 2
        assertTrue(middle in name.top..name.bottom, "the mark on the name's line")
        // The list is in a window of its own.
        val list = onNodeWithTag("SelectList_role").fetchSemanticsNode().boundsOnTheScreen
        val box = onNodeWithTag("Select_role").fetchSemanticsNode().boundsOnTheScreen
        assertTrue(list.width > box.width + 1f, "the list wider than its box")
        assertEquals(box.left, list.left, 1f, "the list lines up with the box's start")
    }

    /** An option with a note under its label keeps room above and below the two lines. */
    @Test
    fun an_option_with_a_note_keeps_room_above_and_below() = runComposeUiTest {
        setContent {
            TestTheme {
                Box(Modifier.fillMaxSize()) {
                    PantrixSelect(
                        options = listOf(SelectOption("viewer", "Viewer", supportingText = "Reads all")),
                        selected = null,
                        onSelect = {},
                        modifier = Modifier.offset(16.dp, 16.dp).width(200.dp),
                        tagKey = "noted"
                    )
                }
            }
        }
        onNodeWithTag("Select_noted").performClick()
        waitForIdle()
        val row = onNodeWithTag("Select_noted.SelectOption_0").fetchSemanticsNode().boundsInRoot
        val name = boundsOfText("Viewer")
        val note = boundsOfText("Reads all")
        val room = with(density) { 4.dp.toPx() } - 0.5f
        assertTrue(name.top - row.top >= room, "room above the label: ${name.top - row.top}")
        assertTrue(row.bottom - note.bottom >= room, "room below the note: ${row.bottom - note.bottom}")
    }

    /** Tabs a gap apart, with no padding, start at the row's edge and stand the gap apart. */
    @Test
    fun tabs_stand_a_gap_apart() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixTabs(
                    tabs = listOf(TabItem("Overview"), TabItem("History")),
                    selectedIndex = 0,
                    onSelect = {},
                    scrollable = true,
                    style = TabsStyle(
                        horizontalPadding = 0.dp,
                        edgePadding = 0.dp,
                        minTabWidth = 0.dp,
                        indicatorWidth = TabIndicatorWidth.Content,
                        gap = 20.dp
                    ),
                    tagKey = "apart"
                )
            }
        }
        val row = onNodeWithTag("Tabs_apart").fetchSemanticsNode().boundsInRoot
        val first = boundsOfText("Overview")
        val second = boundsOfText("History")
        assertEquals(row.left, first.left, 1f, "the first label at the row's edge")
        assertEquals(20.dp.value * density.density, second.left - first.right, 2f, "the labels the gap apart")
        assertEquals(20.dp, TabsStyle().merge(TabsStyle(gap = 20.dp)).gap)
    }

    /** A group's head is set in the style's role and weight. */
    @Test
    fun a_group_head_takes_the_style_s_type() {
        val style = SelectStyle(groupRole = TypeRole.Caption, groupWeight = FontWeight.Bold)
        val merged = SelectStyle().merge(style)
        assertEquals(TypeRole.Caption, merged.groupRole)
        assertEquals(FontWeight.Bold, merged.groupWeight)
        assertEquals(240.dp, SelectStyle(minListWidth = 120.dp).scaled(2f).minListWidth)
    }

    /** A field that has to be filled writes the theme's word for it after its label, in the place of "Optional". */
    @Test
    fun a_required_field_says_so() = runComposeUiTest {
        setContent {
            TestTheme {
                RequiredField()
            }
        }
        assertTrue(boundsOfText("Required").left >= boundsOfText("Name").right, "the word after the label")
        onNodeWithText("Optional", useUnmergedTree = true).assertDoesNotExist()
    }

    @Composable
    private fun RequiredField() {
        PantrixTextField(
            state = rememberTextFieldState(),
            label = "Name",
            optional = true,
            required = true,
            tagKey = "name"
        )
    }

    private fun ComposeUiTest.boundsOfText(text: String): Rect =
        onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    private companion object {
        val BAR = Color(0xFF1B5E20)
        const val NOTE = "Viewers cannot change projects."
    }
}
