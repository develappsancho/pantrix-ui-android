package com.pantrixui.android.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.date.common.DatePickerPresentation
import com.pantrixui.android.components.date.elasticdatepicker.ElasticDatePickerLayout
import com.pantrixui.android.components.date.elasticdatepicker.PantrixElasticDatePicker
import com.pantrixui.android.foundation.date.PantrixTimePoint.Relative
import com.pantrixui.android.foundation.date.PantrixTimeRange
import com.pantrixui.android.foundation.date.PantrixTimeUnit.Minutes
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * An elastic date picker's panels set close, as Elastic UI's are: an end's popover as wide as its calendar and the
 * times beside it, the theme's `sm` inside its edge and between its parts, its controls a step lower than a form's,
 * and Apply at the end of the moment's field wherever the two fit side by side.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ElasticDatePickerPanelTest {
    /**
     * An end's popover is its calendar at the calendar's own width, seven days of 48 and 12 either side, the times' 80
     * beside it 8 apart, and 8 inside its edge: 464 in all, on every tab. Nothing is left over beside the days.
     */
    @Test
    fun an_end_s_panel_is_as_wide_as_its_calendar_and_its_times() = runComposeUiTest {
        openTheStart()
        val panel = control("Popover_${KEY}_start")
        val tabs = control("Tabs_${KEY}_start_tab")
        assertEquals(464.dp, panel.width)
        assertEquals(8.dp, tabs.left - panel.left, "the popover's room inside its edge")
        assertEquals(8.dp, panel.right - tabs.right)
        // Under Apply the row's own 4, which a field keeps for its touch target round its box, and the popover's 8.
        assertEquals(12.dp, panel.bottom - control("Button_${KEY}_start_apply").bottom)
        val calendar = control("DatePicker_${KEY}_start_calendar")
        assertEquals(360.dp, calendar.width, "the calendar at its own width")
        assertEquals(tabs.left, calendar.left)
        assertEquals(8.dp, calendar.top - tabs.bottom, "the parts the theme's sm apart")
        assertEquals(48.dp, tagged(".Day_").first().width, "a day's own room")
        val absolute = control("Tabs_${KEY}_start_tab.Tab_start_absolute")
        assertTrue((absolute.width - tabs.width / 3).value in -1f..1f, "the tabs share the row: $tabs, $absolute")
        onNodeWithTag("Tabs_${KEY}_start_tab.Tab_start_relative").performClick()
        waitForIdle()
        assertEquals(464.dp, control("Popover_${KEY}_start").width, "the same width on each tab")
        onNodeWithTag("Tabs_${KEY}_start_tab.Tab_start_now").performClick()
        waitForIdle()
        assertEquals(464.dp, control("Popover_${KEY}_start").width)
        assertEquals(tabs.width, control("Button_${KEY}_start_to_now").width, "Now's button as wide as the panel")
    }

    /**
     * The panel's controls are 40 tall, 8 under a form's 48, and a time of the list is as tall: the tabs, a field, a
     * time of the list, Apply and Now's button.
     */
    @Test
    fun the_panel_s_controls_are_a_step_lower() = runComposeUiTest {
        openTheStart()
        assertEquals(40.dp, control("Tabs_${KEY}_start_tab").height, "the tabs")
        assertEquals(40.dp, control("TextField_${KEY}_start_moment").height, "the moment's field")
        assertEquals(40.dp, control("Button_${KEY}_start_apply").height, "Apply")
        val (time, next) = tagged(".Time_start_")
        assertEquals(40.dp, next.top - time.top, "a time of the list")
        onNodeWithTag("Tabs_${KEY}_start_tab.Tab_start_relative").performClick()
        waitForIdle()
        assertEquals(40.dp, control("TextField_${KEY}_start_amount").height, "the amount")
        assertEquals(40.dp, control("Select_${KEY}_start_unit").height, "the unit's box")
        onNodeWithTag("Tabs_${KEY}_start_tab.Tab_start_now").performClick()
        waitForIdle()
        assertEquals(40.dp, control("Button_${KEY}_start_to_now").height, "Now's button")
    }

    /**
     * An end's tabs are laid out lower than Android's touch target, and a touch just under one still reaches it:
     * Compose takes a touch within the target to the nearest tab.
     */
    @Test
    fun a_touch_just_under_a_lower_tab_reaches_it() = runComposeUiTest {
        // The start is 90 minutes ago: its panel opens on the relative tab.
        openTheStart(tab = null)
        onNodeWithTag("Tabs_${KEY}_start_tab.Tab_start_absolute").performTouchInput {
            click(Offset(centerX, height + 2.dp.toPx()))
        }
        waitForIdle()
        onNodeWithTag("DatePicker_${KEY}_start_calendar").assertExists()
    }

    /** On a phone 411 wide the moment's field and Apply share a row, Apply at its end and on its line. */
    @Test
    @Config(qualifiers = "w411dp-h800dp-mdpi")
    fun apply_stands_at_the_end_of_the_moment_s_field_where_both_fit() = runComposeUiTest {
        openTheStart()
        val field = control("TextField_${KEY}_start_moment")
        val apply = control("Button_${KEY}_start_apply")
        assertTrue(apply.left >= field.right, "beside the field: $field, $apply")
        assertEquals((field.top + field.bottom) / 2, (apply.top + apply.bottom) / 2, "on the same line")
        assertEquals(control("Tabs_${KEY}_start_tab").right, apply.right, "at the panel's end")
        // The row is as tall as its tallest part, the field and the 4 it keeps above and below for the touch target.
        assertEquals(12.dp, field.top - control("DatePicker_${KEY}_start_calendar").bottom)
    }

    /**
     * On a phone 360 wide the field wants its own width: Apply is its tick alone, named Apply, at the end of the
     * field's line, and the field has the rest of it. Only the tick is composed.
     */
    @Test
    @Config(qualifiers = "w360dp-h800dp-mdpi")
    fun apply_is_its_tick_alone_where_the_two_do_not_fit() = runComposeUiTest {
        openTheStart()
        theTickStandsBesideTheField()
    }

    /**
     * The field wants Android's least width of a field, 280, and Apply its 72 and the gap 8: 360 in all. A window 392
     * wide leaves the panel 360 inside its padding and the two share the row; one a dp narrower does not.
     */
    @Test
    @Config(qualifiers = "w392dp-h800dp-mdpi")
    fun apply_and_the_field_share_the_row_where_the_panel_has_just_their_room() = runComposeUiTest {
        openTheStart()
        val field = control("TextField_${KEY}_start_moment")
        val apply = control("Button_${KEY}_start_apply")
        assertEquals(360.dp, apply.right - field.left, "the panel's room inside its padding")
        assertEquals(8.dp, apply.left - field.right, "beside the field, a gap apart")
        onNodeWithTag("Button_${KEY}_start_apply").assert(hasText("Apply"))
    }

    /** 8 short of the field's and Apply's room, less than the gap twice: Apply is its tick. */
    @Test
    @Config(qualifiers = "w384dp-h800dp-mdpi")
    fun apply_is_its_tick_short_of_their_room() = runComposeUiTest {
        openTheStart()
        theTickStandsBesideTheField()
    }

    /** In a window 320 wide the relative tab's Apply is its tick as well. */
    @Test
    @Config(qualifiers = "w320dp-h800dp-mdpi")
    fun a_narrow_window_has_the_tick_beside_the_field() = runComposeUiTest {
        openTheStart(tab = "relative")
        theTickStandsBesideTheField(field = "TextField_${KEY}_start_falls")
    }

    /** Apply as its tick: one, named Apply, a square at the end of the field's line, a gap after the field. */
    private fun ComposeUiTest.theTickStandsBesideTheField(field: String = "TextField_${KEY}_start_moment") {
        val box = control(field)
        val tick = control("Button_${KEY}_start_apply")
        onAllNodes(hasTestTag("Button_${KEY}_start_apply"), useUnmergedTree = true).assertCountEquals(1)
        onAllNodes(hasText("Apply"), useUnmergedTree = true).assertCountEquals(0)
        onNodeWithTag("Button_${KEY}_start_apply").assert(hasContentDescription("Apply"))
        assertEquals(tick.right - tick.left, tick.bottom - tick.top, "a square")
        assertEquals((box.top + box.bottom) / 2, (tick.top + tick.bottom) / 2, "on the field's line")
        assertEquals(8.dp, tick.left - box.right, "a gap after the field")
        assertEquals(control("Tabs_${KEY}_start_tab").right, tick.right, "at the panel's end")
    }

    /** A sheet's panel has the panel's controls as well: the tabs and the fields 40 tall. */
    @Test
    fun a_sheet_s_panel_has_the_panel_s_controls() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixElasticDatePicker(
                    range = UNNAMED,
                    onRangeChange = {},
                    presentation = DatePickerPresentation.Sheet,
                    tagKey = KEY
                )
            }
        }
        onNodeWithTag("ElasticDatePicker_$KEY.Button_start").performClick()
        untilShown()
        assertEquals(40.dp, control("Tabs_${KEY}_start_tab").height)
        assertEquals(40.dp, control("TextField_${KEY}_start_amount").height)
        assertEquals(40.dp, control("Button_${KEY}_start_apply").height)
    }

    /**
     * With `Dialog` an end's panel opens in a dialog as wide as its popover would be, 464, the panel's 8 inside its
     * edge, and with no title over it. A press on the scrim closes it alone.
     */
    @Test
    fun an_end_s_panel_opens_in_a_dialog_where_asked() = runComposeUiTest {
        show(presentation = { DatePickerPresentation.Dialog })
        onNodeWithTag("ElasticDatePicker_$KEY.Button_start").performClick()
        untilShown()
        val dialog = control("Dialog_${KEY}_start")
        val tabs = control("Tabs_${KEY}_start_tab")
        assertEquals(464.dp, dialog.right - dialog.left)
        assertEquals(8.dp, tabs.left - dialog.left, "the panel's room inside the edge")
        assertEquals(8.dp, tabs.top - dialog.top, "the tabs first, with no title over them")
        onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading)).assertCountEquals(0)
        onNode(SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, "Start date")).assertExists()
        // The dialog's window covers the screen: its corner is scrim.
        onNode(isDialog()).performTouchInput { click(Offset(1f, 1f)) }
        waitForIdle()
        onNodeWithTag("Dialog_${KEY}_start").assertDoesNotExist()
        onNodeWithTag("Popover_${KEY}_start").assertDoesNotExist()
    }

    /** The quick menu in a dialog is the popover's 400 wide. */
    @Test
    fun the_quick_menu_in_a_dialog_is_400_wide() = runComposeUiTest {
        show(presentation = { DatePickerPresentation.Dialog })
        onNodeWithTag("ElasticDatePicker_$KEY.Button_quick_menu").performClick()
        untilShown()
        val dialog = control("Dialog_${KEY}_quick_menu")
        assertEquals(400.dp, dialog.right - dialog.left)
        onNode(SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, "Quick select")).assertExists()
    }

    /** A sheet's panel has no title over it either: the tabs stand first. A screen reader is told its part's name. */
    @Test
    fun a_sheet_s_panel_has_no_title() = runComposeUiTest {
        show(presentation = { DatePickerPresentation.Sheet })
        onNodeWithTag("ElasticDatePicker_$KEY.Button_end").performClick()
        untilShown()
        onNodeWithTag("Sheet_${KEY}_end").assertExists()
        onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading)).assertCountEquals(0)
        onNode(SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, "End date")).assertExists()
    }

    /** The menu of a picker that is its refresh alone is named by that, in a sheet as in a dialog. */
    @Test
    fun the_menu_of_the_refresh_alone_is_named_auto_refresh() = runComposeUiTest {
        var presentation by mutableStateOf(DatePickerPresentation.Sheet)
        show(presentation = { presentation }, layout = ElasticDatePickerLayout.AutoRefreshOnly)
        onNodeWithTag("ElasticDatePicker_$KEY.Button_auto_refresh").performClick()
        untilShown()
        onNodeWithTag("Sheet_${KEY}_quick_menu").assertExists()
        onNode(SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, "Auto refresh")).assertExists()
        presentation = DatePickerPresentation.Dialog
        untilShown()
        onNodeWithTag("Dialog_${KEY}_quick_menu").assertExists()
        onNode(SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, "Auto refresh")).assertExists()
        onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading)).assertCountEquals(0)
    }

    /** The relative tab's Apply is at the end of the field the end falls on now. */
    @Test
    fun the_relative_tab_s_apply_stands_at_the_end_of_its_field() = runComposeUiTest {
        openTheStart(tab = "relative")
        val field = control("TextField_${KEY}_start_falls")
        val apply = control("Button_${KEY}_start_apply")
        assertTrue(apply.left >= field.right, "beside the field: $field, $apply")
        assertEquals(field.top, apply.top)
    }

    /** The quick menu is Elastic UI's 400 wide, and its four controls still share one row in English. */
    @Test
    fun the_quick_menu_is_400_wide() = runComposeUiTest {
        show()
        onNodeWithTag("ElasticDatePicker_$KEY.Button_quick_menu").performClick()
        waitForIdle()
        assertEquals(400.dp, control("Popover_${KEY}_quick_menu").width)
        val unit = control("Select_${KEY}_unit")
        val apply = control("Button_${KEY}_quick_apply")
        assertTrue(apply.left >= unit.right, "beside the unit: $unit, $apply")
        assertEquals(40.dp, unit.height)
        assertEquals(40.dp, apply.height)
    }

    /** A picker with its start's panel open on [tab]. */
    private fun ComposeUiTest.openTheStart(tab: String? = "absolute") {
        show()
        onNodeWithTag("ElasticDatePicker_$KEY.Button_start").performClick()
        waitForIdle()
        if (tab != null) {
            onNodeWithTag("Tabs_${KEY}_start_tab.Tab_start_$tab").performClick()
            waitForIdle()
        }
    }

    private fun ComposeUiTest.show(
        presentation: () -> DatePickerPresentation = { DatePickerPresentation.Popover },
        layout: ElasticDatePickerLayout = ElasticDatePickerLayout.Full
    ) {
        setContent {
            TestTheme {
                PantrixElasticDatePicker(
                    range = UNNAMED,
                    onRangeChange = {},
                    presentation = presentation(),
                    layout = layout,
                    tagKey = KEY
                )
            }
        }
    }

    private fun ComposeUiTest.control(tag: String): DpRect =
        onNodeWithTag(tag, useUnmergedTree = true).getUnclippedBoundsInRoot()

    /** The nodes whose tag holds [part], from the top: a day of the calendar, a time of the list. */
    private fun ComposeUiTest.tagged(part: String): List<DpRect> {
        val holds = SemanticsMatcher("a tag holding $part") {
            it.config.getOrNull(SemanticsProperties.TestTag)?.contains(part) == true
        }
        val nodes = onAllNodes(holds, useUnmergedTree = true)
        return List(nodes.fetchSemanticsNodes().size) { nodes[it].getUnclippedBoundsInRoot() }.sortedBy { it.top }
    }
}

private const val KEY = "range"

/** From 90 to 30 minutes ago: a range with no name, whose two ends stand in the field. */
private val UNNAMED = PantrixTimeRange(Relative(-90, Minutes), Relative(-30, Minutes))
