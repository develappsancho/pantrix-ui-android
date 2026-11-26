package com.pantrixui.android.components

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.common.inkOn
import com.pantrixui.android.components.chart.common.rememberChartState
import com.pantrixui.android.components.chart.funnel.FunnelStage
import com.pantrixui.android.components.chart.funnel.PantrixFunnelChart
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.testing.RecordingAnalytics
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A funnel on the screen: what a screen reader is told, what the tooltip says, how a pointer, a finger and the keys
 * point at its stages and press them, and what it draws, looked at in pixels.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class FunnelChartTest {
    private val stages = listOf(
        FunnelStage("visits", "Visits", 3000),
        FunnelStage("signups", "Sign-ups", 1240),
        FunnelStage("paid", "Paid", 310)
    )

    /** The tests' funnel, in a box of a width, tagged `Funnel_steps`. */
    @SuppressLint("ModifierParameter") // The helper's own modifier, given by name where a test needs it.
    @Composable
    private fun Funnel(
        of: List<FunnelStage> = stages,
        modifier: Modifier = Modifier,
        labels: ChartDataLabels? = ChartDataLabels(),
        tooltip: ChartTooltip? = ChartTooltip(),
        state: ChartState = rememberChartState(),
        description: String? = null,
        onSelect: ((ChartPoint) -> Unit)? = null,
        style: ChartStyle? = null,
        colors: ChartColors? = null
    ) {
        Box(Modifier.width(TILES_WIDTH)) {
            PantrixFunnelChart(
                stages = of,
                modifier = modifier,
                labels = labels,
                tooltip = tooltip,
                state = state,
                description = description,
                onSelect = onSelect,
                style = style,
                colors = colors,
                tagKey = "steps"
            )
        }
    }

    /** A screen reader is told the chart, by its description or by its stages' names, and then each stage. */
    @Test
    fun a_screen_reader_is_told_the_chart_and_then_each_stage() = runComposeUiTest {
        var description by mutableStateOf<String?>(null)
        setContent { TestTheme { Funnel(description = description) } }
        assertEquals("Chart: Visits, Sign-ups, Paid", saidOf(PLOT))
        val said = listOf("Visits: 3,000 (100%)", "Sign-ups: 1,240 (41.3%)", "Paid: 310 (10.3%)")
        assertEquals(said, (1..3).map { saidOf(stage(it)) })
        description = "From a visit to a payment"
        waitForIdle()
        assertEquals("From a visit to a payment", saidOf(PLOT))
        onNodeWithTag(FUNNEL).assertExists()
    }

    /** The stages lie one under another in their order, each a row as wide as the chart and as tall as the next. */
    @Test
    fun the_stages_lie_one_under_another() = runComposeUiTest {
        setContent { TestTheme { Funnel(modifier = Modifier.height(152.dp)) } }
        val rows = (1..3).map { boundsOf(stage(it)) }
        val plot = boundsOf(PLOT)
        rows.forEach { row ->
            assertTrue(abs((row.right - row.left).value - (plot.right - plot.left).value) < 1f, "as wide as the chart")
            assertTrue(abs((row.bottom - row.top).value - 49.3f) < 1.5f, "a third of it, less the gaps: $row")
        }
        assertTrue(rows[0].bottom <= rows[1].top && rows[1].bottom <= rows[2].top, "in their order: $rows")
        assertTrue(abs((plot.bottom - plot.top).value - 152f) < 0.5f, "as tall as it is told")
    }

    /** The tooltip says the stage that is pointed at: its name and its value with its share, with no heading. */
    @Test
    fun the_tooltip_tells_the_stage_that_is_pointed_at() = runComposeUiTest {
        val state = ChartState()
        var tooltip by mutableStateOf<ChartTooltip?>(ChartTooltip())
        setContent { TestTheme { Funnel(tooltip = tooltip, state = state) } }
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
        state.selection = ChartSelection("signups")
        waitForIdle()
        assertEquals(listOf("Sign-ups", "1,240 (41.3%)"), textsUnder(TOOLTIP))
        tooltip = ChartTooltip(format = { "${it.toInt()} people" })
        waitForIdle()
        assertEquals(listOf("Sign-ups", "1240 people (41.3%)"), textsUnder(TOOLTIP))
        state.selection = ChartSelection("nobody")
        waitForIdle()
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
        state.selection = ChartSelection("paid")
        tooltip = null
        waitForIdle()
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
    }

    /** A mouse points at the stage whose row it is over, and lets go as it leaves the chart. */
    @Test
    fun a_mouse_points_at_the_stage_whose_row_it_is_over() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Funnel(state = state) } }
        listOf(1 to "visits", 3 to "paid", 2 to "signups").forEach { (number, key) ->
            plot().performMouseInput { moveTo(over(number)) }
            waitForIdle()
            assertEquals(ChartSelection(key), state.selection, "over the stage $number")
        }
        // Beside a narrow stage, in its row: the row is the stage's to a pointer.
        plot().performMouseInput { moveTo(Offset(4f, over(3).y)) }
        waitForIdle()
        assertEquals(ChartSelection("paid"), state.selection)
        plot().performMouseInput { exit() }
        waitForIdle()
        assertNull(state.selection)
    }

    /**
     * A press hands the stage over and reports it by its key; a finger on the stage it points at lets go of it, and
     * a screen reader presses a stage by its box.
     */
    @Test
    fun a_press_hands_the_stage_over_and_reports_it() = runComposeUiTest {
        val state = ChartState()
        val pressed = mutableListOf<ChartPoint>()
        val analytics = RecordingAnalytics()
        setContent {
            TestTheme(analytics = analytics) {
                Funnel(state = state, onSelect = { pressed += it })
            }
        }
        plot().performTouchInput { click(over(2)) }
        waitForIdle()
        assertEquals(ChartSelection("signups"), state.selection)
        val told = pressed.map { listOf(it.series, it.name, it.x, it.label, it.value, it.text) }
        assertEquals(listOf(listOf<Any>("signups", "Sign-ups", "signups", "Sign-ups", 1240.0, "1,240 (41.3%)")), told)
        assertEquals(
            listOf(PantrixUiEvent("Funnel", "select", FUNNEL, null, mapOf("stage" to "signups"))),
            analytics.events
        )
        plot().performTouchInput { click(over(2)) }
        waitForIdle()
        assertNull(state.selection, "a finger on the stage it points at lets go of it")
        onNodeWithTag(stage(3)).performSemanticsAction(SemanticsActions.OnClick)
        waitForIdle()
        assertEquals(ChartSelection("paid"), state.selection)
        assertEquals(listOf("signups", "paid"), pressed.map { it.series })
    }

    /**
     * The arrows down and up go from stage to stage and stay at the ends, Home and End go to the first and the
     * last, Escape lets go, and Enter presses.
     */
    @Test
    fun the_arrows_go_from_stage_to_stage() = runComposeUiTest {
        val state = ChartState()
        val pressed = mutableListOf<ChartPoint>()
        setKeyboardContent {
            TestTheme { Funnel(state = state, onSelect = { pressed += it }) }
        }
        plot().requestFocus()
        waitForIdle()
        val steps = listOf(
            Key.DirectionDown to "visits",
            Key.DirectionDown to "signups",
            Key.DirectionDown to "paid",
            Key.DirectionDown to "paid",
            Key.DirectionUp to "signups",
            Key.MoveHome to "visits",
            Key.DirectionUp to "visits",
            Key.MoveEnd to "paid"
        )
        steps.forEach { (key, at) ->
            press(key)
            assertEquals(ChartSelection(at), state.selection, "after $key")
        }
        press(Key.Enter)
        assertEquals(listOf("paid"), pressed.map { it.series })
        press(Key.Escape)
        assertNull(state.selection)
    }

    /** Two stages with one key cannot be told apart: the chart refuses them. */
    @Test
    fun two_stages_with_one_key_are_refused() = runComposeUiTest {
        val twice = listOf(FunnelStage("a", "A", 2), FunnelStage("a", "B", 1))
        assertFailsWith<IllegalArgumentException> { setContent { TestTheme { Funnel(of = twice) } } }
    }

    /**
     * A stage is drawn in the colour of its place, or its own, as wide at its top as it counts for and narrowing
     * to the width of the next: beside it, in its row, there is the page. Two stages are a gap apart.
     */
    @Test
    fun a_stage_is_drawn_as_wide_as_it_counts_for() = runComposeUiTest {
        val two = listOf(FunnelStage("a", "A", 400), FunnelStage("b", "B", 200, OWN_PINK))
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixFunnelChart(two, Modifier.width(200.dp).height(100.dp), labels = null, tagKey = "steps")
            }
        }
        val drawn = drawnAs(PLOT)
        val first = TOLD_APART.chart[0]
        assertEquals(800 to 400, drawn.width to drawn.height)
        // The first stage: as wide as the chart at its top, and half as wide at its foot, in the middle.
        assertClose(first, drawn[12, 4], "the first stage's top, where lines start")
        assertClose(first, drawn[787, 4], "and where they end")
        assertClose(COLOR_PAGE, drawn[4, 190], "beside its foot, which is narrower")
        assertClose(first, drawn[210, 190], "inside its foot")
        assertClose(first, drawn[400, 100], "its middle")
        // Two dp between the two.
        (197..202).forEach { y -> assertClose(COLOR_PAGE, drawn[400, y], "between the stages, at $y") }
        // The last keeps its width, and is drawn in its own colour.
        assertClose(OWN_PINK, drawn[210, 210], "the second stage's top")
        assertClose(OWN_PINK, drawn[210, 395], "and its foot")
        assertClose(COLOR_PAGE, drawn[190, 300], "beside it")
        assertNull(drawn.boundsOf(TOLD_APART.chart[1]), "no stage in the colour of the second place")
    }

    /**
     * The stage that is pointed at has a ring inside its shape, in the one of black and white that reads on its
     * colour, and no other stage has one.
     */
    @Test
    fun the_stage_pointed_at_has_a_ring_inside_its_shape() = runComposeUiTest {
        val state = ChartState()
        val two = listOf(FunnelStage("a", "A", 400), FunnelStage("b", "B", 200))
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixFunnelChart(
                    stages = two,
                    modifier = Modifier.width(200.dp).height(100.dp),
                    labels = null,
                    tooltip = null,
                    state = state,
                    tagKey = "steps"
                )
            }
        }
        val first = TOLD_APART.chart[0]
        val ring = inkOn(first.compositeOver(TOLD_APART.surface))
        assertClose(first, drawnAs(PLOT)[400, 3], "the stage's top edge, before")
        state.selection = ChartSelection("a")
        waitForIdle()
        val drawn = drawnAs(PLOT)
        assertClose(ring, drawn[400, 3], "the ring along the stage's top")
        assertClose(ring, drawn[400, 192], "and along its foot")
        assertClose(first, drawn[400, 100], "the stage inside its ring")
        assertClose(COLOR_PAGE, drawn[4, 190], "nothing of the ring outside the shape")
        assertClose(TOLD_APART.chart[1], drawn[400, 207], "the other stage has none")
    }

    /**
     * A stage has its name and its value written in it, in what reads on its colour; one too narrow for them has
     * them beside it, in the colour of the chart's words. With no labels nothing is written.
     */
    @Test
    fun a_stage_s_words_are_written_in_it_or_beside_it() = runComposeUiTest {
        var labels by mutableStateOf<ChartDataLabels?>(ChartDataLabels())
        val two = listOf(FunnelStage("a", "A", 400), FunnelStage("b", "B", 20))
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixFunnelChart(two, Modifier.width(200.dp).height(100.dp), labels = labels, tagKey = "steps")
            }
        }
        val first = TOLD_APART.chart[0]
        val inside = inkOn(first.compositeOver(TOLD_APART.surface))
        val beside = TOLD_APART.textSecondary
        val drawn = drawnAs(PLOT)
        val written = assertNotNull(drawn.boundsOf(inside, within = IntRect(250, 40, 550, 160)))
        assertTrue(abs(written.left + written.right - 800) <= 8, "in the middle of the stage: $written")
        val aside = assertNotNull(drawn.boundsOf(beside), "the narrow stage's words, beside it")
        assertTrue(aside.left > 420 && aside.top > 204, "past the stage, in its row: $aside")
        labels = null
        waitForIdle()
        assertNull(drawnAs(PLOT).boundsOf(beside), "no words beside a stage")
        assertNull(drawnAs(PLOT).boundsOf(inside), "and none in one")
    }

    private fun ComposeUiTest.plot(): SemanticsNodeInteraction = onNodeWithTag(PLOT)

    private fun ComposeUiTest.over(number: Int): Offset = middleOf(stage(number), within = PLOT)

    private fun ComposeUiTest.press(key: Key) {
        plot().performKeyInput { pressKey(key) }
        waitForIdle()
    }

    private companion object {
        const val FUNNEL = "Funnel_steps"
        const val PLOT = "$FUNNEL.Plot"
        const val TOOLTIP = "$FUNNEL.Tooltip"

        fun stage(number: Int): String = "$FUNNEL.Stage_$number"
    }
}
