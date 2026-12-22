package com.pantrixui.android.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartSeries
import com.pantrixui.android.components.chart.cartesian.LineSeries
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartDash
import com.pantrixui.android.components.chart.common.ChartFill
import com.pantrixui.android.components.chart.common.ChartMarker
import com.pantrixui.android.components.chart.common.ChartMissing
import com.pantrixui.android.components.chart.common.ChartPaint
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.common.Swatch
import com.pantrixui.android.components.chart.common.SwatchBox
import com.pantrixui.android.components.chart.common.drawMarker
import com.pantrixui.android.components.chart.common.orTheme
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.foundation.token.color.Dark
import com.pantrixui.android.foundation.token.color.PantrixColors
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * What a chart is drawn in: the theme's chart colours for its series, in their order, the theme's lines and words
 * around them, and on a fill what reads there. Looked at where the roles of the theme are told apart.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Suppress("LargeClass") // Every colour a chart is drawn in: its series, its lines and words, on a fill.
class ChartColorsTest {
    /**
     * A chart's colours are the theme's: its series the chart colours, its grid the divider, the lines along its
     * axes the edge of a box, its words the secondary text, and the line through the place pointed at the edge
     * under a pointer. Its tooltip is a card: the surface, the edge, and the two text colours. A value that goes up
     * is drawn in the role for what went well, and one that goes down in the role for what went wrong.
     */
    @Test
    fun a_chart_is_painted_with_the_theme_s_colours() = runComposeUiTest {
        var colors by mutableStateOf(TOLD_APART)
        var paint: ChartPaint? = null
        setContent { TestTheme(colors = colors) { paint = null.orTheme() } }
        listOf(TOLD_APART, PantrixColors.Dark).forEach { theme ->
            colors = theme
            waitForIdle()
            assertEquals(
                ChartPaint(
                    series = theme.chart,
                    grid = theme.divider,
                    axis = theme.border,
                    label = theme.textSecondary,
                    crosshair = theme.borderHover,
                    tooltipContainer = theme.surface,
                    tooltipBorder = theme.border,
                    tooltipText = theme.textPrimary,
                    tooltipLabel = theme.textSecondary,
                    disabled = theme.textDisabled,
                    ring = theme.focusRing,
                    rising = theme.success.color,
                    falling = theme.danger.color
                ),
                paint
            )
        }
    }

    /** A colour a chart is given is used, and one it is not given stays the theme's. */
    @Test
    fun a_chart_s_own_colours_go_over_the_theme_s_one_at_a_time() = runComposeUiTest {
        var own by mutableStateOf(ChartColors())
        var paint: ChartPaint? = null
        setContent { TestTheme(colors = TOLD_APART) { paint = own.orTheme() } }
        val themed = checkNotNull(paint)
        val each: List<Pair<ChartColors, (ChartPaint) -> Color>> = listOf(
            ChartColors(grid = OWN_PURPLE) to { it.grid },
            ChartColors(axis = OWN_PURPLE) to { it.axis },
            ChartColors(label = OWN_PURPLE) to { it.label },
            ChartColors(crosshair = OWN_PURPLE) to { it.crosshair },
            ChartColors(tooltipContainer = OWN_PURPLE) to { it.tooltipContainer },
            ChartColors(tooltipBorder = OWN_PURPLE) to { it.tooltipBorder },
            ChartColors(tooltipText = OWN_PURPLE) to { it.tooltipText },
            ChartColors(tooltipLabel = OWN_PURPLE) to { it.tooltipLabel },
            ChartColors(rising = OWN_PURPLE) to { it.rising },
            ChartColors(falling = OWN_PURPLE) to { it.falling }
        )
        each.forEachIndexed { index, (colors, field) ->
            own = colors
            waitForIdle()
            val now = checkNotNull(paint)
            assertEquals(OWN_PURPLE, field(now), "the colour $index")
            assertEquals(1, each.count { (_, other) -> other(now) != other(themed) }, "the colour $index, alone")
            assertEquals(themed.series, now.series)
        }
        own = ChartColors(series = listOf(OWN_TEAL, OWN_ORANGE))
        waitForIdle()
        assertEquals(themed.copy(series = listOf(OWN_TEAL, OWN_ORANGE)), paint)
    }

    /**
     * On a fill, which gives what stands on it a colour, the theme's lines and words are not known to read: the
     * words are written in that colour, the grid and the axes drawn in a share of it, and the ring is that colour.
     * The series are drawn as they are, and the tooltip is a card of the theme's own.
     */
    @Test
    fun on_a_fill_the_lines_and_the_words_come_from_what_is_written_there() = runComposeUiTest {
        var paint: ChartPaint? = null
        val theme = TOLD_APART
        setContent {
            TestTheme(colors = theme) { PantrixSurface(color = theme.primary.color) { paint = null.orTheme() } }
        }
        val written = theme.primary.onColor
        assertEquals(
            ChartPaint(
                series = theme.chart,
                grid = written.asALine(),
                axis = written.asALine(),
                label = written,
                crosshair = written,
                tooltipContainer = theme.surface,
                tooltipBorder = theme.border,
                tooltipText = theme.textPrimary,
                tooltipLabel = theme.textSecondary,
                disabled = written.asALine(),
                ring = written,
                rising = theme.success.color,
                falling = theme.danger.color
            ),
            paint
        )
    }

    /** A series takes the colour of its place among the chart's series, and past the last colour the first again. */
    @Test
    fun a_series_takes_the_colour_of_its_place() {
        val paint = ChartPaint(
            series = listOf(OWN_TEAL, OWN_ORANGE, OWN_BROWN),
            grid = Color.Red,
            axis = Color.Red,
            label = Color.Red,
            crosshair = Color.Red,
            tooltipContainer = Color.Red,
            tooltipBorder = Color.Red,
            tooltipText = Color.Red,
            tooltipLabel = Color.Red,
            disabled = Color.Red,
            ring = Color.Red
        )
        val places = (0..6).map { paint.of(it, own = Color.Unspecified) }
        assertEquals(listOf(OWN_TEAL, OWN_ORANGE, OWN_BROWN, OWN_TEAL, OWN_ORANGE, OWN_BROWN, OWN_TEAL), places)
        assertEquals(OWN_PINK, paint.of(1, own = OWN_PINK))
    }

    /**
     * The series are drawn in the theme's chart colours, in their order. A series that names a colour is drawn in
     * it and takes none from the others: the third series is still drawn in the third colour.
     */
    @Test
    fun the_series_are_drawn_in_the_chart_colours_in_their_order() = runComposeUiTest {
        var series by mutableStateOf(lines(2))
        setContent { ColorPage(colors = TOLD_APART) { Visits(series = series) } }
        val chart = TOLD_APART.chart
        assertEquals(listOf(true, true, false), chart.take(3).map { plot().shows(it) })
        series = lines(3)
        waitForIdle()
        assertEquals(listOf(true, true, true, false), chart.take(4).map { plot().shows(it) })
        series = lines(3, own = mapOf(1 to OWN_PURPLE))
        waitForIdle()
        val drawn = plot()
        assertEquals(listOf(true, false, true), chart.take(3).map { drawn.shows(it) })
        assertTrue(drawn.shows(OWN_PURPLE))
    }

    /** A series the legend has taken out is not drawn, and the others keep their colours. */
    @Test
    fun a_series_taken_out_is_not_drawn_and_the_others_keep_their_colours() = runComposeUiTest {
        val state = ChartState()
        setContent { ColorPage(colors = TOLD_APART) { Visits(series = lines(3), state = state) } }
        val chart = TOLD_APART.chart
        state.toggle("b")
        waitForIdle()
        assertEquals(listOf(true, false, true), chart.take(3).map { plot().shows(it) })
        state.toggle("a")
        waitForIdle()
        assertEquals(listOf(false, false, true), chart.take(3).map { plot().shows(it) })
    }

    /** A chart's own colours are handed out in the place of the theme's, and from the first again past the last. */
    @Test
    fun a_chart_s_own_series_colours_are_handed_out_in_their_order() = runComposeUiTest {
        val own = ChartColors(series = listOf(OWN_TEAL, OWN_ORANGE))
        setContent { ColorPage(colors = TOLD_APART) { Visits(series = lines(2), colors = own) } }
        val drawn = plot()
        assertTrue(drawn.shows(OWN_TEAL) && drawn.shows(OWN_ORANGE))
        assertFalse(drawn.shows(TOLD_APART.chart[0]) || drawn.shows(TOLD_APART.chart[1]))
    }

    /**
     * The grid is drawn in the theme's divider and the line under the plot in the edge of a box, and each is drawn
     * only where its axis has it: an axis that is not there draws nothing of itself.
     */
    @Test
    fun the_grid_and_the_axis_lines_are_the_theme_s_and_drawn_where_their_axis_has_them() = runComposeUiTest {
        var xAxis by mutableStateOf<ChartAxis?>(ChartAxis())
        var yAxis by mutableStateOf<ChartAxis?>(ChartAxis())
        setContent { ColorPage(colors = TOLD_APART) { Visits(xAxis = xAxis, yAxis = yAxis) } }
        val theme = TOLD_APART

        fun lines(): Pair<Boolean, Boolean> = plot().run { shows(theme.divider) to shows(theme.border) }
        assertEquals(true to true, lines(), "the grid across, and the line under the plot")
        yAxis = ChartAxis(grid = false)
        waitForIdle()
        assertEquals(false to true, lines(), "no grid")
        xAxis = ChartAxis(line = false)
        waitForIdle()
        assertEquals(false to false, lines(), "neither")
        yAxis = ChartAxis(grid = false, line = true)
        waitForIdle()
        assertEquals(false to true, lines(), "the line along the values alone")
        xAxis = ChartAxis(line = false, grid = true)
        yAxis = ChartAxis(grid = false)
        waitForIdle()
        assertEquals(true to false, lines(), "the grid of the places alone")
        xAxis = null
        yAxis = null
        waitForIdle()
        assertEquals(false to false, lines(), "no axis, no line")
    }

    /** A grid thinner than a pixel is drawn all the same, as a hairline: only a grid of no width is not drawn. */
    @Test
    fun a_grid_thinner_than_a_pixel_is_drawn() = runComposeUiTest {
        var style by mutableStateOf(ChartStyle(gridWidth = 0.dp))
        setContent { ColorPage(colors = TOLD_APART) { Visits(legend = null, style = style) } }

        fun ink(): Int = plot().let { drawn ->
            (0 until drawn.width).sumOf { x -> (0 until drawn.height).count { !drawn[x, it].isCloseTo(COLOR_PAGE) } }
        }
        val bare = ink()
        // A fifth of a dp: four fifths of a pixel of the page.
        style = ChartStyle(gridWidth = 0.2.dp)
        waitForIdle()
        assertTrue(ink() > bare, "no grid of four fifths of a pixel")
    }

    /** What is written beside the axes is in the theme's secondary text, and an axis that writes nothing draws none. */
    @Test
    fun what_is_written_beside_the_axes_is_the_secondary_text() = runComposeUiTest {
        var labels by mutableStateOf(true)
        setContent {
            ColorPage(colors = TOLD_APART) {
                Visits(xAxis = ChartAxis(labels = labels), yAxis = ChartAxis(labels = labels), legend = null)
            }
        }
        assertTrue(plot().shows(TOLD_APART.textSecondary))
        labels = false
        waitForIdle()
        assertFalse(plot().shows(TOLD_APART.textSecondary))
    }

    /** The place that is pointed at has a line through it, in the edge under a pointer, unless the tooltip says no. */
    @Test
    fun the_place_pointed_at_is_marked_by_a_line() = runComposeUiTest {
        var tooltip by mutableStateOf<ChartTooltip?>(ChartTooltip())
        var style by mutableStateOf<ChartStyle?>(null)
        val state = ChartState()
        setContent {
            ColorPage(colors = TOLD_APART) { Visits(tooltip = tooltip, state = state, legend = null, style = style) }
        }
        val line = TOLD_APART.borderHover
        assertFalse(plot().shows(line))
        state.selection = ChartSelection("Feb")
        waitForIdle()
        assertTrue(plot().shows(line))
        tooltip = ChartTooltip(crosshair = false)
        waitForIdle()
        assertFalse(plot().shows(line))
        // A chart with no tooltip still marks the place.
        tooltip = null
        waitForIdle()
        assertTrue(plot().shows(line))
        // The line is as wide as the grid's: a style whose lines have no width draws none, not a hair of one.
        // Over the place, above the highest value there, is the page alone.
        style = ChartStyle(gridWidth = 0.dp)
        waitForIdle()
        val bare = plot()
        val strip = boundsOf(chartPlace(2))
        val top = ((strip.top - boundsOf(CHART_PLOT).top).value * PIXELS).roundToInt()
        val high = top + ((strip.bottom - strip.top).value * PIXELS / 20).roundToInt()
        val around = (placeX(2) - 3..placeX(2) + 3).map { bare[it, high] }
        assertTrue(around.all { it.isCloseTo(COLOR_PAGE) }, "no line at the place: $around")
    }

    /**
     * A value that is pointed at has a larger mark with a soft ring of its series' colour around it: of every series
     * at the place, or of the one that is pointed at.
     */
    @Test
    fun a_value_that_is_pointed_at_has_a_ring_of_its_colour() = runComposeUiTest {
        var tooltip by mutableStateOf(ChartTooltip())
        val state = ChartState()
        setContent { ColorPage(colors = TOLD_APART) { Visits(tooltip = tooltip, state = state) } }
        val rings = TOLD_APART.chart.take(2).map { it.copy(alpha = RING).compositeOver(COLOR_PAGE) }

        // The soft edge of a line passes through every share of its colour, a ring's among them: what is counted
        // is how much more of the ring's colour there is than a line's edge has.
        fun ringed(): List<Int> = plot().let { drawn -> rings.map(drawn::countOf) }
        val none = ringed()
        state.selection = ChartSelection("Jan")
        waitForIdle()
        val both = ringed()
        assertTrue(both[0] > none[0] + A_RING && both[1] > none[1] + A_RING, "no place $none, a place $both")
        tooltip = ChartTooltip(shared = false)
        state.selection = ChartSelection("Jan", series = "mobile")
        waitForIdle()
        val one = ringed()
        assertTrue(one[0] < none[0] + A_RING / 2 && one[1] > none[1] + A_RING, "no place $none, one series $one")
    }

    /** The room under a line is filled with a tint of the series' colour, or with the colour fading to nothing. */
    @Test
    fun the_room_under_a_line_is_filled_with_its_series_colour() = runComposeUiTest {
        var fill by mutableStateOf(ChartFill.None)
        setContent {
            ColorPage(colors = TOLD_APART) {
                val filled = LineSeries("a", "A", FOUR_MONTHS, x = { it.name }, y = { it.desktop }, fill = fill)
                Visits(series = listOf(filled))
            }
        }
        val colour = TOLD_APART.chart.first()
        val tint = colour.copy(alpha = TINT).compositeOver(COLOR_PAGE)
        val strongest = colour.copy(alpha = AT_THE_LINE).compositeOver(COLOR_PAGE)
        val faint = colour.copy(alpha = NEARLY_CLEAR).compositeOver(COLOR_PAGE)
        val line = plot().countOf(colour)
        // A line's soft edge has a little of every share of its colour: far less of the tint than the line itself.
        assertTrue(plot().countOf(tint) < line / 2, "a line has no fill: ${plot().countOf(tint)} of the tint, $line")
        fill = ChartFill.Solid
        waitForIdle()
        val flat = plot()
        val tinted = flat.countOf(tint)
        assertTrue(tinted > line, "a tint all over: $tinted pixels of it")
        assertTrue(flat.countOf(faint) < line / 2, "and nowhere fainter: ${flat.countOf(faint)} pixels")
        fill = ChartFill.Gradient
        waitForIdle()
        val faded = plot()
        assertTrue(faded.shows(strongest), "strongest at the line")
        // It passes through the tint on its way down, in a band of it, and goes on to all but nothing.
        assertTrue(faded.countOf(tint) < tinted / 2, "a band of the tint: ${faded.countOf(tint)} of $tinted pixels")
        assertTrue(faded.countOf(faint) > line, "fading out: ${faded.countOf(faint)} pixels all but clear")
    }

    /**
     * A line in dashes or in dots is drawn in less of its colour than a whole one, and a line with marks on its
     * points in more.
     */
    @Test
    fun dashes_take_from_a_line_and_marks_add_to_it() = runComposeUiTest {
        var dash by mutableStateOf(ChartDash.Solid)
        var marker by mutableStateOf(ChartMarker.None)
        setContent {
            ColorPage(colors = TOLD_APART) {
                Visits(
                    series = listOf(
                        LineSeries(
                            key = "a",
                            name = "A",
                            data = FOUR_MONTHS,
                            x = { it.name },
                            y = { it.desktop },
                            marker = marker,
                            dash = dash
                        )
                    ),
                    legend = null
                )
            }
        }
        val colour = TOLD_APART.chart.first()

        fun drawn(): Int = plot().countOf(colour)
        val whole = drawn()
        dash = ChartDash.Dashed
        waitForIdle()
        val dashed = drawn()
        dash = ChartDash.Dotted
        waitForIdle()
        val dotted = drawn()
        assertTrue(dotted < dashed && dashed < whole, "whole $whole, dashed $dashed, dotted $dotted")
        dash = ChartDash.Solid
        val marked = ChartMarker.entries.drop(1).map { shape ->
            marker = shape
            waitForIdle()
            drawn()
        }
        assertTrue(marked.all { it > whole }, "whole $whole, with marks $marked")
    }

    /** The legend writes a series' name in the secondary text, and faint when the series is taken out. */
    @Test
    fun the_legend_writes_a_series_that_is_out_faint() = runComposeUiTest {
        val state = ChartState()
        setContent { ColorPage(colors = TOLD_APART) { Visits(state = state) } }
        assertEquals(TOLD_APART.textSecondary, inkOf("Desktop", within = CHART))
        assertTrue(legend("desktop").shows(TOLD_APART.chart[0]), "the sample is in the series' colour")
        state.toggle("desktop")
        waitForIdle()
        assertEquals(TOLD_APART.textDisabled, inkOf("Desktop", within = CHART))
        assertEquals(TOLD_APART.textSecondary, inkOf("Mobile", within = CHART))
        assertFalse(legend("desktop").shows(TOLD_APART.chart[0]), "and its sample is not in its colour any more")
        assertTrue(legend("desktop").shows(TOLD_APART.textDisabled))
    }

    /** The tooltip is a card of the theme's: its heading and values in the primary text, its names in the secondary. */
    @Test
    fun the_tooltip_is_written_in_the_theme_s_text() = runComposeUiTest {
        val state = ChartState().also { it.selection = ChartSelection("Feb") }
        setContent { ColorPage(colors = TOLD_APART) { Visits(state = state) } }
        val theme = TOLD_APART
        assertEquals(theme.textPrimary, inkOf("Feb", within = CHART_TOOLTIP))
        assertEquals(theme.textPrimary, inkOf("300", within = CHART_TOOLTIP))
        assertEquals(theme.textSecondary, inkOf("Desktop", within = CHART_TOOLTIP))
        val card = drawnAs(CHART_TOOLTIP)
        assertTrue(card.shows(theme.surface) && card.shows(theme.border), "the card's fill and its edge")
        assertTrue(card.shows(theme.chart[0]) && card.shows(theme.chart[1]), "the samples of the two series")
    }

    /** A chart with values on both sides of nought has a line at nought, in the colour of the lines along its axes. */
    @Test
    fun a_chart_that_crosses_nought_has_a_line_there() = runComposeUiTest {
        var low by mutableStateOf(100)
        setContent {
            ColorPage(colors = TOLD_APART) {
                val rows = listOf("Jan" to low, "Feb" to 300, "Mar" to 200)
                Visits(
                    series = listOf(LineSeries("a", "A", rows, x = { it.first }, y = { it.second })),
                    width = NARROW,
                    xAxis = ChartAxis(line = false),
                    yAxis = ChartAxis(grid = false)
                )
            }
        }
        assertFalse(plot().shows(TOLD_APART.border), "every value is over nought")
        low = -100
        waitForIdle()
        assertTrue(plot().shows(TOLD_APART.border), "a line at nought")
    }

    /**
     * The sample of a series shows how the series is drawn: a run of its line from end to end of the sample, with
     * less of its colour in dashes and less again in dots, with its mark on it, or a patch in the middle for a
     * series that is filled.
     */
    @Test
    fun a_series_sample_shows_how_the_series_is_drawn() = runComposeUiTest {
        val samples = listOf(
            Swatch(patch = false),
            Swatch(patch = false, dash = ChartDash.Dashed),
            Swatch(patch = false, dash = ChartDash.Dotted),
            Swatch(patch = false, marker = ChartMarker.Square),
            Swatch(patch = true)
        )
        setContent {
            ColorPage {
                val style = ChartStyle.resolve()
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    samples.forEachIndexed { place, sample ->
                        // With room at its sides, so that what is drawn past the sample's own box is seen.
                        Box(Modifier.testTag("sample_$place").padding(horizontal = 4.dp)) {
                            SwatchBox(sample, OWN_PURPLE, style, COLOR_PAGE)
                        }
                    }
                }
            }
        }
        val inked = samples.indices.map { drawnAs("sample_$it").countOf(OWN_PURPLE) }

        @Suppress("DestructuringDeclarationWithTooManyEntries") // The five samples, by what they are.
            val (plain, dashed, dotted, marked, filled) = inked
        val counts = "plain $plain, dashed $dashed, dotted $dotted, marked $marked, filled $filled"
        assertTrue(dotted in 1 until dashed && dashed < plain && plain < marked && marked < filled, counts)
        // A sample is sixteen dp by twelve, 64 pixels by 48, with sixteen pixels of room at each side here: the
        // line two dp wide along its middle, from end to end and no further, and the patch as wide as the sample is
        // tall, in its middle.
        val line = assertNotNull(drawnAs("sample_0").boundsOf(OWN_PURPLE))
        assertEquals(listOf(20, 28), listOf(line.top, line.bottom), "the line")
        assertTrue(abs(line.left - 16) <= 1 && abs(line.right - 80) <= 1, "from end to end of the sample: $line")
        val patch = assertNotNull(drawnAs("sample_4").boundsOf(OWN_PURPLE))
        assertEquals(IntRect(24, 0, 72, 48), patch, "the patch")
    }

    /** The tooltip shows each series by its own sample: a line for a line, and a patch for a series that is filled. */
    @Test
    fun the_tooltip_shows_each_series_by_its_own_sample() = runComposeUiTest {
        val state = ChartState().also { it.selection = ChartSelection("Mar") }
        setContent {
            ColorPage(colors = TOLD_APART) {
                val months = FOUR_MONTHS
                Visits(
                    series = listOf(
                        LineSeries("line", "Line", months, x = { it.name }, y = { it.desktop }),
                        LineSeries("area", "Area", months, x = { it.name }, y = { it.mobile }, fill = ChartFill.Solid)
                    ),
                    width = NARROW,
                    legend = null,
                    state = state
                )
            }
        }
        val card = drawnAs(CHART_TOOLTIP)
        val line = card.countOf(TOLD_APART.chart[0])
        val patch = card.countOf(TOLD_APART.chart[1])
        assertTrue(line in 1 until patch / 2, "the line's sample is $line pixels of its colour, the patch $patch")
    }

    /**
     * The marks are of one size: each is drawn about its middle, as far out as its shape goes, and covers what a
     * circle of the size does, so that no shape weighs more on the eye than another.
     */
    @Test
    fun the_marks_cover_the_same_area_about_their_middle() = runComposeUiTest {
        setContent {
            ColorPage {
                Row {
                    ChartMarker.entries.forEach { marker ->
                        Canvas(Modifier.size(MARK_BOX.dp).testTag("mark_$marker")) {
                            drawMarker(marker, center, MARK.dp.toPx(), OWN_PURPLE)
                        }
                    }
                }
            }
        }
        // Sixteen dp at four pixels to a dp: a circle 64 pixels across.
        val across = MARK * PIXELS
        val circle = PI * across * across / 4
        // How far each shape goes from its middle: to either side, up, and down.
        val reaches = mapOf(
            ChartMarker.None to Triple(0.5f, 0.5f, 0.5f),
            ChartMarker.Circle to Triple(0.5f, 0.5f, 0.5f),
            ChartMarker.Square to Triple(0.443f, 0.443f, 0.443f),
            ChartMarker.Diamond to Triple(0.627f, 0.627f, 0.627f),
            ChartMarker.Triangle to Triple(0.6735f, 0.778f, 0.389f)
        )
        ChartMarker.entries.forEach { marker ->
            val drawn = drawnAs("mark_$marker")
            val area = drawn.countOf(OWN_PURPLE)
            assertTrue(abs(area - circle) < circle * 0.08, "$marker covers $area pixels, and a circle $circle")
            val bounds = assertNotNull(drawn.boundsOf(OWN_PURPLE))
            val middle = MARK_BOX * PIXELS / 2
            val (aside, up, down) = reaches.getValue(marker)
            val sides = listOf(middle - aside * across, middle + aside * across)
            val expected = sides + listOf(middle - up * across, middle + down * across)
            listOf(bounds.left, bounds.right, bounds.top, bounds.bottom).zip(expected).forEach { (edge, at) ->
                assertTrue(abs(edge - at) <= 2f, "$marker is drawn in $bounds, and its edges belong at $expected")
            }
        }
    }

    /**
     * A line in dashes is two of its widths on and three off, between the rounds of its ends, and a line in dots a
     * dot to every two and a half: as many of each as go into the line's length.
     */
    @Test
    fun dashes_and_dots_are_measured_by_the_line_s_width() = runComposeUiTest {
        var dash by mutableStateOf(ChartDash.Solid)
        setContent {
            ColorPage(colors = TOLD_APART) {
                Visits(
                    series = listOf(LineSeries("a", "A", FOUR_MONTHS, x = { it.name }, y = { 200 }, dash = dash)),
                    width = NARROW,
                    yAxis = ChartAxis(min = 0.0, max = 400.0),
                    legend = null
                )
            }
        }
        val colour = TOLD_APART.chart.first()
        val whole = assertNotNull(plot().boundsOf(colour))
        val row = (whole.top + whole.bottom) / 2

        fun runs(): Int {
            val drawn = plot()
            val on = (0 until drawn.width).map { x -> drawn[x, row].isCloseTo(colour) }
            return on.indices.count { x -> on[x] && (x == 0 || !on[x - 1]) }
        }
        assertEquals(1, runs(), "a whole line is one run")
        // The line is two dp wide: eight pixels.
        val width = 2 * PIXELS
        dash = ChartDash.Dashed
        waitForIdle()
        val dashes = runs()
        assertTrue(abs(dashes - whole.width / (width * 5f)) <= 1.5f, "$dashes dashes along ${whole.width} pixels")
        dash = ChartDash.Dotted
        waitForIdle()
        val dots = runs()
        assertTrue(abs(dots - whole.width / (width * 2.5f)) <= 1.5f, "$dots dots along ${whole.width} pixels")
    }

    /** Two values are enough for a line, and for the room under it to be filled. */
    @Test
    fun two_values_are_a_line_and_the_room_under_it() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                val rows = listOf("Jan" to 100, "Feb" to 300)
                val filled = LineSeries("a", "A", rows, x = { it.first }, y = { it.second }, fill = ChartFill.Solid)
                Visits(series = listOf(filled), width = NARROW, legend = null)
            }
        }
        val colour = TOLD_APART.chart.first()
        val drawn = plot()
        val halfway = (placeX(1, of = 2) + placeX(2, of = 2)) / 2
        assertNotNull(drawn.boundsOf(colour, within = IntRect(halfway - 2, 0, halfway + 3, drawn.height)), "the line")
        // Halfway along, the line is at 200 of an axis from nought to 300: a sixth of the way up is under it.
        val strip = boundsOf(chartPlace(1))
        val foot = ((strip.bottom - boundsOf(CHART_PLOT).top).value * PIXELS).roundToInt()
        val tall = ((strip.bottom - strip.top).value * PIXELS).roundToInt()
        val tint = colour.copy(alpha = TINT).compositeOver(COLOR_PAGE)
        assertClose(tint, drawn[halfway, foot - tall / 6], "the room under the line")
    }

    /**
     * Where a row has no value the line stops and starts again, or goes on over it when it is told to; and a value
     * with no neighbour on either side is a dot.
     */
    @Test
    fun a_line_is_cut_at_a_missing_value_and_a_lone_value_is_a_dot() = runComposeUiTest {
        var missing by mutableStateOf(ChartMissing.Gap)
        setContent {
            ColorPage(colors = TOLD_APART) {
                val rows = listOf("Jan" to 100, "Feb" to null, "Mar" to 200, "Apr" to 300)
                Visits(
                    series = listOf(LineSeries("a", "A", rows, x = { it.first }, y = { it.second }, missing = missing)),
                    width = NARROW,
                    legend = null
                )
            }
        }
        val colour = TOLD_APART.chart.first()

        fun at(number: Int): IntRect? {
            val drawn = plot()
            val x = placeX(number)
            return drawn.boundsOf(colour, within = IntRect(x - 2, 0, x + 3, drawn.height))
        }
        assertNotNull(at(1), "the first value stands alone, and is a dot")
        assertNull(at(2), "nothing where the value is missing")
        assertNotNull(at(3), "the line after it")
        // The two values after it are a line from the one to the other, not a dot on the first.
        val halfway = (placeX(3) + placeX(4)) / 2
        assertNotNull(plot().let { it.boundsOf(colour, within = IntRect(halfway - 2, 0, halfway + 3, it.height)) })
        missing = ChartMissing.Connect
        waitForIdle()
        assertNotNull(at(2), "the line goes on over the missing value")
    }

    /**
     * A fading fill is a third of the series' colour at the point furthest from nought and all but clear at nought,
     * on either side of it: a line that goes under nought is filled up to nought from below.
     */
    @Test
    fun a_fading_fill_is_strongest_furthest_from_nought_on_either_side() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                val rows = listOf("Jan" to 100, "Feb" to 400, "Mar" to -200, "Apr" to 100)
                Visits(
                    series = listOf(
                        LineSeries("a", "A", rows, x = { it.first }, y = { it.second }, fill = ChartFill.Gradient)
                    ),
                    width = NARROW,
                    xAxis = ChartAxis(line = false),
                    yAxis = ChartAxis(min = -400.0, max = 400.0, grid = false),
                    legend = null
                )
            }
        }
        val colour = TOLD_APART.chart.first()
        val drawn = plot()
        val line = assertNotNull(drawn.boundsOf(colour))
        // The line is eight pixels wide: its top is at 400 and its foot at -200, three quarters of the axis apart.
        val peak = line.top + PIXELS
        val dip = line.bottom - PIXELS
        val nought = peak + (dip - peak) * 2 / 3

        fun share(
            x: Int,
            y: Int
        ): Float = (drawn[x, y].blue - COLOR_PAGE.blue) / (colour.blue - COLOR_PAGE.blue)
        val under = share(placeX(2), peak + CLEAR_OF_THE_LINE)
        assertTrue(under in 0.22f..0.34f, "just under the highest value: $under of the colour")
        val atNought = share(placeX(2), nought - 3 * PIXELS)
        assertTrue(atNought < 0.05f, "near nought, under the highest value: $atNought of the colour")
        val over = share(placeX(3), dip - CLEAR_OF_THE_LINE)
        assertTrue(over in 0.08f..0.2f, "just over the lowest value, under nought: $over of the colour")
    }

    /** The value that is pointed at has a mark on it, larger than a mark of the line's: a dot on a line with none. */
    @Test
    fun a_value_that_is_pointed_at_has_a_mark_on_it() = runComposeUiTest {
        val state = ChartState()
        setContent {
            // With no tooltip: in a chart this narrow the card has no room beside the place, and stands over it.
            ColorPage(colors = TOLD_APART) {
                Visits(series = visitSeries().take(1), width = NARROW, tooltip = null, state = state)
            }
        }
        val colour = TOLD_APART.chart.first()
        val line = plot().countOf(colour)
        state.selection = ChartSelection("Feb")
        waitForIdle()
        val marked = plot().countOf(colour)
        assertTrue(marked > line + A_MARK, "the line alone $line pixels, with the mark $marked")
    }

    /**
     * Each axis writes what it has, where it stands: the places under the plot and their title under them, the
     * values beside the plot and their title turned along its side. An axis that is not there writes nothing.
     */
    @Test
    fun each_axis_writes_its_own_labels_and_its_title() = runComposeUiTest {
        var xAxis by mutableStateOf<ChartAxis?>(ChartAxis(labels = false))
        var yAxis by mutableStateOf<ChartAxis?>(ChartAxis(labels = false))
        setContent {
            ColorPage(colors = TOLD_APART) { Visits(width = NARROW, xAxis = xAxis, yAxis = yAxis, legend = null) }
        }
        val whole = plot()

        fun written(): IntRect? = plot().boundsOf(TOLD_APART.textSecondary)
        assertNull(written(), "two axes that write nothing")
        xAxis = ChartAxis()
        waitForIdle()
        val places = assertNotNull(written(), "the places")
        assertTrue(places.top > whole.height * 3 / 4 && places.width > whole.width / 2, "under the plot: $places")
        xAxis = ChartAxis(labels = false, title = "Month")
        waitForIdle()
        val under = assertNotNull(written(), "the title of the places")
        assertTrue(under.top > whole.height * 3 / 4 && under.width < whole.width / 2, "under the plot: $under")
        assertTrue(under.width > under.height, "and written along it: $under")
        xAxis = ChartAxis(labels = false)
        yAxis = ChartAxis(labels = false, title = "Visits")
        waitForIdle()
        // Turned to read up the side: taller than it is wide, at the chart's edge, about the middle of its height.
        val beside = assertNotNull(written(), "the title of the values")
        assertTrue(beside.height > beside.width && beside.right < whole.width / 4, "along the side: $beside")
        val middle = (beside.top + beside.bottom) / 2
        assertTrue(abs(middle - whole.height / 2) < whole.height / 8, "about the middle of ${whole.height}: $beside")
        yAxis = ChartAxis()
        waitForIdle()
        val values = assertNotNull(written(), "the values")
        assertTrue(values.right < whole.width / 3 && values.height > whole.height / 2, "beside the plot: $values")
        xAxis = null
        yAxis = null
        waitForIdle()
        assertNull(written(), "no axis, nothing written")
    }

    /** A legend's entry and the plot have the theme's focus ring while the keys are on them. */
    @Test
    fun a_legend_s_entry_and_the_plot_have_a_focus_ring() = runComposeUiTest {
        setKeyboardContent { ColorPage(colors = TOLD_APART) { Visits(width = NARROW) } }
        val ring = TOLD_APART.focusRing
        assertEquals(setOf(ring), ringOf(stand = CHART, focus = chartLegend("mobile"), among = listOf(ring)))
        // The plot's ring is the longer of the two: with the focus gone from the entry there is more of it yet.
        assertEquals(setOf(ring), ringOf(stand = CHART, focus = CHART_PLOT, among = listOf(ring)))
    }

    /**
     * What an axis says of its marks reaches what is drawn: told to mark one step it goes up to a rounder value than
     * with as many marks as have room, and the line stands lower under it.
     */
    @Test
    fun an_axis_marks_as_many_values_as_it_is_told() = runComposeUiTest {
        var yAxis by mutableStateOf(ChartAxis())
        setContent {
            ColorPage(colors = TOLD_APART) {
                val rows = listOf("Jan" to 10, "Feb" to 110, "Mar" to 60)
                Visits(
                    series = listOf(LineSeries("a", "A", rows, x = { it.first }, y = { it.second })),
                    width = NARROW,
                    yAxis = yAxis,
                    legend = null
                )
            }
        }
        val colour = TOLD_APART.chart.first()

        fun top(): Int = assertNotNull(plot().boundsOf(colour)).top
        // By fifty, to a hundred and fifty, with the room it has; and by a hundred, to two hundred, in one step.
        val byRoom = top()
        yAxis = ChartAxis(ticks = 1)
        waitForIdle()
        val byOne = top()
        assertTrue(byOne > byRoom + plot().height / 10, "the highest value at $byRoom, and under one step at $byOne")
    }

    /** One filled series among a chart's lines is enough for the axis to start from nought, as an area chart's does. */
    @Test
    fun one_filled_series_starts_the_axis_from_nought() = runComposeUiTest {
        var fill by mutableStateOf(ChartFill.None)
        setContent {
            ColorPage(colors = TOLD_APART) {
                val rows = listOf("Jan" to 300, "Feb" to 400, "Mar" to 350)
                Visits(
                    series = listOf(
                        LineSeries("a", "A", rows, x = { it.first }, y = { it.second }),
                        LineSeries("b", "B", rows, x = { it.first }, y = { it.second - 20 }, fill = fill)
                    ),
                    width = NARROW,
                    legend = null
                )
            }
        }
        val colour = TOLD_APART.chart.first()

        fun tall(): Int = assertNotNull(plot().boundsOf(colour)).height
        // From 250 to 400 the first line takes two thirds of the plot's height, and from nought a quarter.
        val amongLines = tall()
        fill = ChartFill.Solid
        waitForIdle()
        assertTrue(tall() < amongLines / 2, "the line took $amongLines pixels, and from nought takes ${tall()}")
    }

    /**
     * Where the place [number] of [of] stands, in the pixels of the plot: at the outer edge of its strip for the
     * first and the last place, and in the middle of it for the others.
     */
    private fun ComposeUiTest.placeX(
        number: Int,
        of: Int = 4
    ): Int {
        val plot = boundsOf(CHART_PLOT)
        val strip = boundsOf(chartPlace(number))
        val x = when (number) {
            1 -> strip.left
            of -> strip.right
            else -> (strip.left + strip.right) / 2
        }
        return ((x - plot.left).value * PIXELS).roundToInt()
    }

    /** [count] series named `a`, `b` and so on, each drawn in the colour [own] gives its place, or in the theme's. */
    private fun lines(
        count: Int,
        own: Map<Int, Color> = emptyMap()
    ): List<ChartSeries> = List(count) { place ->
        val key = ('a' + place).toString()
        LineSeries(
            key = key,
            name = key,
            data = FOUR_MONTHS,
            x = { it.name },
            y = { (it.desktop ?: 0) + place * APART },
            color = own[place] ?: Color.Unspecified
        )
    }

    private fun ComposeUiTest.plot(): PixelMap = drawnAs(CHART_PLOT)

    private fun ComposeUiTest.legend(series: String): PixelMap = drawnAs(chartLegend(series))

    private companion object {
        /** How far the tests' series are from each other, so that no line covers another. */
        const val APART = 90

        /** How much of a series' colour its fill and the ring around its pointed value have, as the chart draws. */
        const val TINT = 0.16f
        const val AT_THE_LINE = 0.32f
        const val RING = 0.24f

        /** How much of its colour a fading fill has near nought, where a flat tint has four times as much. */
        const val NEARLY_CLEAR = 0.04f

        /** Fewer pixels than the ring around one value covers, and more than a line's edge has of its colour. */
        const val A_RING = 1000

        /** Fewer pixels than the mark on a pointed value adds to its line: a dot ten dp across. */
        const val A_MARK = 500

        /** How many pixels the colour page has to a dp. */
        const val PIXELS = 4

        /** A chart narrower than the colour page, which is 240dp wide. */
        val NARROW = 200.dp

        /** A mark of the size the tests draw, and the box they draw it in, in dp. */
        const val MARK = 16
        const val MARK_BOX = 32

        /** Far enough from a line's middle, in pixels, to be clear of the line where it turns. */
        const val CLEAR_OF_THE_LINE = 40
    }
}
