package com.pantrixui.android.components.chart.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.components.elements.divider.DividerDash
import com.pantrixui.android.components.elements.divider.asLineOnAFill
import com.pantrixui.android.components.elements.focus.focusRingWhereItStands
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.shape.takeOrElse
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey
import com.pantrixui.android.foundation.token.style.scaledForDensity

/**
 * A chart's geometry: how tall it is where nothing says, how thick its lines and how large its marks are, and the
 * room between its parts; and whether its fills have textures besides their colours.
 *
 * A chart is as tall as leaves room on a phone's screen for what is around it, and its values' lines stand a finger
 * apart.
 *
 * The rooms between the parts follow the density, the gaps between bars and between slices among them. The height,
 * the widths of the lines, the sizes of the marks and of the bubbles, a bar's width and corners, how far a pointed
 * slice stands out, how thick a gauge's arc is, how tall a meter's bar, a tracker's blocks and a navigator's strip
 * are, and the tooltip's corners and shadow do not: a chart's lines are as thick in a dense layout as in a roomy
 * one.
 *
 * @property height How tall a chart's plot is, with its axes, where the chart's modifier gives it no height. A
 *   legend above or under the plot adds its own.
 * @property lineWidth The width of a series' line.
 * @property markerSize The width and height of the mark on a point.
 * @property selectedMarkerSize The same of the mark on the point that is pointed at.
 * @property gridWidth The width of the grid's lines, of the lines along the axes and of the line that marks the
 *   place pointed at. Zero draws none.
 * @property labelGap Between the plot and what is written beside it and under it, and between that and an axis'
 *   title.
 * @property tickSpacing The least room between two values marked along the axis of values: what decides how many
 *   are marked where the axis does not say.
 * @property legendGap Between the legend and the chart it stands beside.
 * @property legendItemGap Between one entry of the legend and the next.
 * @property swatchSize How wide the sample of a series is in the legend and in the tooltip: a short run of its
 *   line, or a patch of its fill.
 * @property swatchGap Between that sample and the name after it.
 * @property tooltipShape The tooltip's corners: a step of the brand's shape scale, or a fixed shape.
 * @property tooltipHorizontalPadding Between the tooltip's sides and what it holds.
 * @property tooltipVerticalPadding Between its top and bottom and what it holds, and between its heading and rows.
 * @property tooltipGap Between the place pointed at and the tooltip beside it.
 * @property tooltipElevation The tooltip's shadow.
 * @property barGap Between two bars that stand side by side at a place. Bars too thin for it stand closer.
 * @property barMaxWidth The widest a bar is, however much room its place has: a chart of three places is not three
 *   slabs.
 * @property barRadius How round the corners of a bar's end are, the end away from nought. A funnel's, a Sankey's, a
 *   Gantt's, a heatmap's and a treemap's tiles, a meter group's parts and a status tracker's blocks take it too.
 * @property barBandShare How much of a place's band its bars take, more than nought and one at the most: the rest is
 *   the room between one place's bars and the next's. Bars are no wider than [barMaxWidth] all the same.
 * @property sliceGap Between two slices of a pie that lie side by side, the same from the pie's middle to its rim. It
 *   parts a polar chart's, a gauge's and a meter group's parts and the tiles of a heatmap and a treemap too.
 * @property selectedSliceOffset How far the slice of a pie that is pointed at stands out past the pie's rim. The pie
 *   keeps this much room about itself, so that the slice has where to stand.
 * @property gaugeWidth How thick the arc of a gauge is. An arc is no thicker than half its radius.
 * @property meterHeight How tall the bar of a meter group is.
 * @property trackerHeight How tall the blocks of a status tracker are.
 * @property bubbleMinSize How far across the smallest bubble of a scatter chart is: a point whose size is nothing,
 *   or too little to be seen as an area, is still a point.
 * @property bubbleMaxSize How far across its largest bubble is: the one whose size is the most of the chart's.
 * @property navigatorHeight How tall the strip under a chart's plot is, on which the part of the chart that is in
 *   view is marked and moved, in a chart whose zoom has one: how wide, beside a plot whose places go down its side.
 * @property markLineWidth The width of a mark's line: a target, a limit, a day. Zero draws none, and the mark's
 *   words are written all the same.
 * @property markBandAlpha How much of its colour a mark's band is drawn in, from nought to one: a band lies behind
 *   the series, and is a tint.
 * @property patterns Whether the fills of a chart's series, slices and tiles are drawn with textures besides their
 *   colours, and its lines broken in turn ([ChartPattern]): what tells them apart for a reader who cannot tell the
 *   colours apart. Left out, as the system is set: on where Android's colour correction is turned on, and off
 *   otherwise.
 * @property nodeWidth How wide a node of a sankey is.
 * @property nodeGap Between two nodes of a column of a sankey.
 * @property gridDash The dash the grid's lines are drawn in: none unless given, which draws them whole. A design whose
 *   grid is a dotted guide behind the data gives one.
 * @property areaAlpha How much of a series' colour a gradient fill has at its line, from nought to one, where it is
 *   strongest: Pantrix's own share unless given.
 * @property stackGap Between two parts of a stack of bars, which lets the ground part two fills for a reader who cannot
 *   tell their colours apart: nought in the preset, where the parts touch. It is taken from the part further from
 *   nought, a thin one gives less of itself, and the stack ends where it would.
 */
@Immutable
public class ChartStyle(
    public val height: Dp = Dp.Unspecified,
    public val lineWidth: Dp = Dp.Unspecified,
    public val markerSize: Dp = Dp.Unspecified,
    public val selectedMarkerSize: Dp = Dp.Unspecified,
    public val gridWidth: Dp = Dp.Unspecified,
    public val labelGap: Dp = Dp.Unspecified,
    public val tickSpacing: Dp = Dp.Unspecified,
    public val legendGap: Dp = Dp.Unspecified,
    public val legendItemGap: Dp = Dp.Unspecified,
    public val swatchSize: Dp = Dp.Unspecified,
    public val swatchGap: Dp = Dp.Unspecified,
    public val tooltipShape: ShapeSpec = ShapeSpec.Unspecified,
    public val tooltipHorizontalPadding: Dp = Dp.Unspecified,
    public val tooltipVerticalPadding: Dp = Dp.Unspecified,
    public val tooltipGap: Dp = Dp.Unspecified,
    public val tooltipElevation: Dp = Dp.Unspecified,
    public val barGap: Dp = Dp.Unspecified,
    public val barMaxWidth: Dp = Dp.Unspecified,
    public val barRadius: Dp = Dp.Unspecified,
    public val sliceGap: Dp = Dp.Unspecified,
    public val selectedSliceOffset: Dp = Dp.Unspecified,
    public val gaugeWidth: Dp = Dp.Unspecified,
    public val meterHeight: Dp = Dp.Unspecified,
    public val trackerHeight: Dp = Dp.Unspecified,
    public val bubbleMinSize: Dp = Dp.Unspecified,
    public val bubbleMaxSize: Dp = Dp.Unspecified,
    public val navigatorHeight: Dp = Dp.Unspecified,
    public val barBandShare: Float = Float.NaN,
    public val markLineWidth: Dp = Dp.Unspecified,
    public val markBandAlpha: Float = Float.NaN,
    public val patterns: Boolean? = null,
    public val nodeWidth: Dp = Dp.Unspecified,
    public val nodeGap: Dp = Dp.Unspecified,
    public val gridDash: DividerDash? = null,
    public val areaAlpha: Float = Float.NaN,
    public val stackGap: Dp = Dp.Unspecified
) : PantrixStyle<ChartStyle> {
    init {
        require(barBandShare.isNaN() || (barBandShare > 0f && barBandShare <= 1f)) {
            "A place's bars take more than nought of its band and all of it at the most: $barBandShare"
        }
        require(markBandAlpha.isNaN() || markBandAlpha in 0f..1f) {
            "A band is drawn in nought to all of its colour: $markBandAlpha"
        }
        require(areaAlpha.isNaN() || areaAlpha in 0f..1f) {
            "A fill is drawn in nought to all of its colour: $areaAlpha"
        }
    }

    override fun merge(other: ChartStyle?): ChartStyle = if (other == null) {
        this
    } else {
        ChartStyle(
            height = other.height.takeOrElse { height },
            lineWidth = other.lineWidth.takeOrElse { lineWidth },
            markerSize = other.markerSize.takeOrElse { markerSize },
            selectedMarkerSize = other.selectedMarkerSize.takeOrElse { selectedMarkerSize },
            gridWidth = other.gridWidth.takeOrElse { gridWidth },
            labelGap = other.labelGap.takeOrElse { labelGap },
            tickSpacing = other.tickSpacing.takeOrElse { tickSpacing },
            legendGap = other.legendGap.takeOrElse { legendGap },
            legendItemGap = other.legendItemGap.takeOrElse { legendItemGap },
            swatchSize = other.swatchSize.takeOrElse { swatchSize },
            swatchGap = other.swatchGap.takeOrElse { swatchGap },
            tooltipShape = other.tooltipShape.takeOrElse { tooltipShape },
            tooltipHorizontalPadding = other.tooltipHorizontalPadding.takeOrElse { tooltipHorizontalPadding },
            tooltipVerticalPadding = other.tooltipVerticalPadding.takeOrElse { tooltipVerticalPadding },
            tooltipGap = other.tooltipGap.takeOrElse { tooltipGap },
            tooltipElevation = other.tooltipElevation.takeOrElse { tooltipElevation },
            barGap = other.barGap.takeOrElse { barGap },
            barMaxWidth = other.barMaxWidth.takeOrElse { barMaxWidth },
            barRadius = other.barRadius.takeOrElse { barRadius },
            sliceGap = other.sliceGap.takeOrElse { sliceGap },
            selectedSliceOffset = other.selectedSliceOffset.takeOrElse { selectedSliceOffset },
            gaugeWidth = other.gaugeWidth.takeOrElse { gaugeWidth },
            meterHeight = other.meterHeight.takeOrElse { meterHeight },
            trackerHeight = other.trackerHeight.takeOrElse { trackerHeight },
            bubbleMinSize = other.bubbleMinSize.takeOrElse { bubbleMinSize },
            bubbleMaxSize = other.bubbleMaxSize.takeOrElse { bubbleMaxSize },
            navigatorHeight = other.navigatorHeight.takeOrElse { navigatorHeight },
            barBandShare = if (other.barBandShare.isNaN()) barBandShare else other.barBandShare,
            markLineWidth = other.markLineWidth.takeOrElse { markLineWidth },
            markBandAlpha = if (other.markBandAlpha.isNaN()) markBandAlpha else other.markBandAlpha,
            patterns = other.patterns ?: patterns,
            nodeWidth = other.nodeWidth.takeOrElse { nodeWidth },
            nodeGap = other.nodeGap.takeOrElse { nodeGap },
            gridDash = other.gridDash ?: gridDash,
            areaAlpha = if (other.areaAlpha.isNaN()) areaAlpha else other.areaAlpha,
            stackGap = other.stackGap.takeOrElse { stackGap }
        )
    }

    override fun scaled(scale: Float): ChartStyle = if (scale == 1f) {
        this
    } else {
        ChartStyle(
            height = height,
            lineWidth = lineWidth,
            markerSize = markerSize,
            selectedMarkerSize = selectedMarkerSize,
            gridWidth = gridWidth,
            labelGap = labelGap.scaledForDensity(scale),
            tickSpacing = tickSpacing.scaledForDensity(scale),
            legendGap = legendGap.scaledForDensity(scale),
            legendItemGap = legendItemGap.scaledForDensity(scale),
            swatchSize = swatchSize,
            swatchGap = swatchGap.scaledForDensity(scale),
            tooltipShape = tooltipShape,
            tooltipHorizontalPadding = tooltipHorizontalPadding.scaledForDensity(scale),
            tooltipVerticalPadding = tooltipVerticalPadding.scaledForDensity(scale),
            tooltipGap = tooltipGap.scaledForDensity(scale),
            tooltipElevation = tooltipElevation,
            barGap = barGap.scaledForDensity(scale),
            barMaxWidth = barMaxWidth,
            barRadius = barRadius,
            sliceGap = sliceGap.scaledForDensity(scale),
            selectedSliceOffset = selectedSliceOffset,
            gaugeWidth = gaugeWidth,
            meterHeight = meterHeight,
            trackerHeight = trackerHeight,
            bubbleMinSize = bubbleMinSize,
            bubbleMaxSize = bubbleMaxSize,
            navigatorHeight = navigatorHeight,
            barBandShare = barBandShare,
            markLineWidth = markLineWidth,
            markBandAlpha = markBandAlpha,
            patterns = patterns,
            nodeWidth = nodeWidth,
            nodeGap = nodeGap.scaledForDensity(scale),
            gridDash = gridDash,
            areaAlpha = areaAlpha,
            stackGap = stackGap.scaledForDensity(scale)
        )
    }

    /** Everything a style is, in the order it is declared: two that agree in all of it are one style. */
    private val all: List<Any?> get() = listOf(
        height,
        lineWidth,
        markerSize,
        selectedMarkerSize,
        gridWidth,
        labelGap,
        tickSpacing,
        legendGap,
        legendItemGap,
        swatchSize,
        swatchGap,
        tooltipShape,
        tooltipHorizontalPadding,
        tooltipVerticalPadding,
        tooltipGap,
        tooltipElevation,
        barGap,
        barMaxWidth,
        barRadius,
        sliceGap,
        selectedSliceOffset,
        gaugeWidth,
        meterHeight,
        trackerHeight,
        bubbleMinSize,
        bubbleMaxSize,
        navigatorHeight,
        barBandShare,
        markLineWidth,
        markBandAlpha,
        patterns,
        nodeWidth,
        nodeGap,
        gridDash,
        areaAlpha,
        stackGap
    )

    override fun equals(other: Any?): Boolean = this === other || (other is ChartStyle && all == other.all)

    override fun hashCode(): Int = all.hashCode()

    override fun toString(): String = "ChartStyle(height=$height, lineWidth=$lineWidth, markerSize=$markerSize, " +
        "selectedMarkerSize=$selectedMarkerSize, gridWidth=$gridWidth, labelGap=$labelGap, " +
        "tickSpacing=$tickSpacing, legendGap=$legendGap, legendItemGap=$legendItemGap, swatchSize=$swatchSize, " +
        "swatchGap=$swatchGap, tooltipShape=$tooltipShape, tooltipHorizontalPadding=$tooltipHorizontalPadding, " +
        "tooltipVerticalPadding=$tooltipVerticalPadding, tooltipGap=$tooltipGap, " +
        "tooltipElevation=$tooltipElevation, barGap=$barGap, barMaxWidth=$barMaxWidth, barRadius=$barRadius, " +
        "sliceGap=$sliceGap, selectedSliceOffset=$selectedSliceOffset, gaugeWidth=$gaugeWidth, " +
        "meterHeight=$meterHeight, trackerHeight=$trackerHeight, bubbleMinSize=$bubbleMinSize, " +
        "bubbleMaxSize=$bubbleMaxSize, navigatorHeight=$navigatorHeight, barBandShare=$barBandShare, " +
        "markLineWidth=$markLineWidth, markBandAlpha=$markBandAlpha, patterns=$patterns, nodeWidth=$nodeWidth, " +
        "nodeGap=$nodeGap, gridDash=$gridDash, areaAlpha=$areaAlpha, stackGap=$stackGap)"

    /** The chart's style key: `PantrixTheme.style(ChartStyle)`. */
    public companion object : PantrixStyleKey<ChartStyle>("chart") {
        /** Under a finger: a chart that leaves a phone's screen room, with its values' lines a finger apart. */
        override val preset: ChartStyle = ChartStyle(
            height = 220.dp,
            lineWidth = 2.dp,
            markerSize = 8.dp,
            selectedMarkerSize = 10.dp,
            gridWidth = 1.dp,
            labelGap = 8.dp,
            tickSpacing = 44.dp,
            legendGap = 8.dp,
            legendItemGap = 16.dp,
            swatchSize = 16.dp,
            swatchGap = 6.dp,
            tooltipShape = ShapeRole.Small,
            tooltipHorizontalPadding = 12.dp,
            tooltipVerticalPadding = 8.dp,
            tooltipGap = 16.dp,
            tooltipElevation = 3.dp,
            barGap = 2.dp,
            barMaxWidth = 40.dp,
            barRadius = 4.dp,
            sliceGap = 2.dp,
            selectedSliceOffset = 4.dp,
            gaugeWidth = 16.dp,
            meterHeight = 8.dp,
            trackerHeight = 32.dp,
            bubbleMinSize = 8.dp,
            bubbleMaxSize = 40.dp,
            navigatorHeight = 44.dp,
            barBandShare = BAR_BAND_SHARE,
            markLineWidth = 1.dp,
            markBandAlpha = MARK_BAND_ALPHA,
            nodeWidth = 12.dp,
            nodeGap = 8.dp,
            stackGap = 0.dp
        )

        override fun brandOverride(overrides: ComponentTokenOverrides): ChartStyle? {
            return if (overrides.hasOverridesFor(name)) {
                ChartStyle(
                    height = overrides.dimension("chart.height"),
                    lineWidth = overrides.dimension("chart.lineWidth"),
                    markerSize = overrides.dimension("chart.markerSize"),
                    selectedMarkerSize = overrides.dimension("chart.selectedMarkerSize"),
                    gridWidth = overrides.dimension("chart.gridWidth"),
                    labelGap = overrides.dimension("chart.labelGap"),
                    tickSpacing = overrides.dimension("chart.tickSpacing"),
                    legendGap = overrides.dimension("chart.legendGap"),
                    legendItemGap = overrides.dimension("chart.legendItemGap"),
                    swatchSize = overrides.dimension("chart.swatchSize"),
                    swatchGap = overrides.dimension("chart.swatchGap"),
                    tooltipShape = overrides.shape("chart.tooltipShape"),
                    tooltipHorizontalPadding = overrides.dimension("chart.tooltipHorizontalPadding"),
                    tooltipVerticalPadding = overrides.dimension("chart.tooltipVerticalPadding"),
                    tooltipGap = overrides.dimension("chart.tooltipGap"),
                    tooltipElevation = overrides.dimension("chart.tooltipElevation"),
                    barGap = overrides.dimension("chart.barGap"),
                    barMaxWidth = overrides.dimension("chart.barMaxWidth"),
                    barRadius = overrides.dimension("chart.barRadius"),
                    sliceGap = overrides.dimension("chart.sliceGap"),
                    selectedSliceOffset = overrides.dimension("chart.selectedSliceOffset"),
                    gaugeWidth = overrides.dimension("chart.gaugeWidth"),
                    meterHeight = overrides.dimension("chart.meterHeight"),
                    trackerHeight = overrides.dimension("chart.trackerHeight"),
                    bubbleMinSize = overrides.dimension("chart.bubbleMinSize"),
                    bubbleMaxSize = overrides.dimension("chart.bubbleMaxSize"),
                    navigatorHeight = overrides.dimension("chart.navigatorHeight"),
                    markLineWidth = overrides.dimension("chart.markLineWidth"),
                    nodeWidth = overrides.dimension("chart.nodeWidth"),
                    nodeGap = overrides.dimension("chart.nodeGap"),
                    stackGap = overrides.dimension("chart.stackGap"),
                    patterns = overrides.flag("chart.patterns")
                )
            } else {
                null
            }
        }
    }
}

/** How much of a place's band its bars take, where the style does not say: seven tenths. */
internal const val BAR_BAND_SHARE = 0.7f

/** How much of its colour a mark's band is drawn in, where the style does not say. */
private const val MARK_BAND_ALPHA = 0.12f

/**
 * What a chart is painted with, for a chart that does not take the theme's colours: a colour that is set is used,
 * and one that is left out stays the theme's.
 *
 * ```
 * // A chart in the brand's two colours, whatever the theme's chart colours are:
 * PantrixChart(series = series, colors = ChartColors(series = listOf(brand, accent)))
 * ```
 *
 * A chart has no fill of its own: it is drawn on what it stands on. On the theme's own grounds its lines and its
 * words are the theme's. On a fill, which gives what stands on it a colour, the theme's are not known to read: the
 * words are written in that colour and the lines drawn in a share of it. The colours of the series are drawn as
 * they are given wherever the chart stands, and on a fill it is the caller who knows which read there.
 *
 * @property series The colours the series are drawn in, in the order they are handed out, for the series that name
 *   none of their own. Empty, they are the theme's chart colours.
 * @property grid The lines drawn across the chart at the marks of an axis. The theme's `divider`.
 * @property axis The line along an axis. The theme's `border`.
 * @property label What is written beside the axes: the values, the places and the axes' titles, and the names in
 *   the legend. The theme's `textSecondary`.
 * @property crosshair The line that marks the place pointed at. The theme's `borderHover`: stronger than the grid
 *   it crosses, and quieter than the series it stands behind.
 * @property tooltipContainer The tooltip's fill. The theme's `surface`.
 * @property tooltipBorder The tooltip's edge. The theme's `border`.
 * @property tooltipText The tooltip's heading and its values. The theme's `textPrimary`.
 * @property tooltipLabel The names of the series in the tooltip. The theme's `textSecondary`.
 * @property rising What a value that goes up is drawn in: a step of a waterfall that adds. The theme's `success`.
 * @property falling What a value that goes down is drawn in: a step of a waterfall that takes away. The theme's
 *   `danger`.
 */
@Immutable
public data class ChartColors(
    public val series: List<Color> = emptyList(),
    public val grid: Color = Color.Unspecified,
    public val axis: Color = Color.Unspecified,
    public val label: Color = Color.Unspecified,
    public val crosshair: Color = Color.Unspecified,
    public val tooltipContainer: Color = Color.Unspecified,
    public val tooltipBorder: Color = Color.Unspecified,
    public val tooltipText: Color = Color.Unspecified,
    public val tooltipLabel: Color = Color.Unspecified,
    public val rising: Color = Color.Unspecified,
    public val falling: Color = Color.Unspecified
)

/**
 * What a chart is drawn in: the caller's colours, the theme's where one is not set, and what follows from them.
 *
 * @property disabled What the legend's entry of a series that is out of sight is drawn in.
 * @property ring The focus ring: the theme's on the theme's grounds, and on a fill what is written there.
 * @property rising What a value that goes up is drawn in.
 * @property falling What a value that goes down is drawn in.
 * @property ground What a cell or a tile whose colour is not opaque is laid on before it is drawn: the theme's
 *   surface, whatever the tooltip's fill is and whatever the chart stands on. Black or white is written on the cell
 *   by its colour as it lies there, so it reads on any ground.
 */
@Immutable
internal data class ChartPaint(
    val series: List<Color>,
    val grid: Color,
    val axis: Color,
    val label: Color,
    val crosshair: Color,
    val tooltipContainer: Color,
    val tooltipBorder: Color,
    val tooltipText: Color,
    val tooltipLabel: Color,
    val disabled: Color,
    val ring: Color,
    val rising: Color = Color.Unspecified,
    val falling: Color = Color.Unspecified,
    val ground: Color = tooltipContainer
) {
    /** The colour of the series in the place [index] among its chart's, which names [own] or none. */
    fun of(
        index: Int,
        own: Color
    ): Color = own.takeOrElse { series[index.mod(series.size)] }
}

/** These colours with the theme's where one is not set: what a chart is drawn in where it stands. */
@Composable
@ReadOnlyComposable
internal fun ChartColors?.orTheme(): ChartPaint {
    val theme = PantrixTheme.colors
    val own = this ?: ChartColors()
    val around = LocalPantrixContentColor.current
    // A chart is drawn on what it stands on. A ground gives what stands on it no colour, and a fill gives the one
    // that reads on it.
    val onAGround = !around.isSpecified

    // A line of the theme's own where the chart stands on one of its grounds, and on a fill a share of what is
    // written there.
    fun line(role: Color): Color = if (onAGround) role else around.asLineOnAFill()
    return ChartPaint(
        series = own.series.ifEmpty { theme.chart },
        grid = own.grid.takeOrElse { line(theme.divider) },
        axis = own.axis.takeOrElse { line(theme.border) },
        label = own.label.takeOrElse { if (onAGround) theme.textSecondary else around },
        crosshair = own.crosshair.takeOrElse { if (onAGround) theme.borderHover else around },
        tooltipContainer = own.tooltipContainer.takeOrElse { theme.surface },
        tooltipBorder = own.tooltipBorder.takeOrElse { theme.border },
        tooltipText = own.tooltipText.takeOrElse { theme.textPrimary },
        tooltipLabel = own.tooltipLabel.takeOrElse { theme.textSecondary },
        disabled = if (onAGround) theme.textDisabled else around.asLineOnAFill(),
        ring = focusRingWhereItStands(),
        rising = own.rising.takeOrElse { theme.success.color },
        falling = own.falling.takeOrElse { theme.danger.color },
        ground = theme.surface
    )
}
