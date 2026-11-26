package com.pantrixui.android.components.chart.common

import androidx.compose.runtime.Immutable

/**
 * What lets a reader look closer at a part of a chart: given to a chart as its `zoom`, it lets them bring a part
 * of the chart's places into view, as wide as the chart, and move along the rest.
 *
 * The part in view is kept in the chart's [ChartState], as its `window`: a screen reads it there, and sets it with
 * `zoomTo` and `resetZoom`. Two charts given one state show the same part of their places, so that the one is
 * looked at closer as the other is. A Gantt chart given a zoom looks closer at its time the same way, and a scatter
 * chart at its two values, the part up its side kept as the state's `valueWindow`; neither has a navigator.
 *
 * - With a mouse: a wheel turned while Ctrl is held looks closer about the place under the pointer, and a wheel
 *   turned along the places moves along them: sideways, or up and down a chart whose places go down its side; so
 *   does a drag, while a part of them is in view. Any other turn is left to the page, and so is one that moves the
 *   part in view no further, at an end of the places.
 * - With fingers: two moved apart look closer about the point between them, and two moved along the chart take the
 *   places with them. One finger points at a place, as in any chart.
 * - With the keyboard, on the chart: plus looks closer and minus further off, about the place that is pointed at,
 *   nought shows all the places again, and the arrows bring the place they go to into view.
 * - With the [buttons], for whoever has none of those, or would rather not drag: back and on along the places,
 *   further off, closer, and all the places again.
 * - With the [navigator], a strip under the chart, or beside one whose places go down its side, that all the
 *   places lie on: the part in view is marked on it, dragged along it, and made wider and narrower by its two ends.
 *
 * The axes of values stay as all the values have them, so that they hold still while the reader moves along the
 * places; where the chart is to [fitValues], they are made again for the values in view as it is looked at closer,
 * and a stretch that changes little fills the plot. The navigator's lines stay on the axes of all the values.
 *
 * ```
 * PantrixLineChart(data = days, x = { it.day }, values = visits, zoom = ChartZoom(navigator = true))
 * ```
 *
 * @property closest How many times closer than all its places the chart may be looked at, at the most: twenty
 *   shows a twentieth of them. One or more.
 * @property buttons Whether the chart has its row of buttons, above its plot at the side lines end at.
 * @property navigator Whether the chart has the strip under its plot, or beside it where its places go down its
 *   side. It is as tall, or as wide, as the chart's style says, its `navigatorHeight`.
 * @property fitValues Whether the axes of values are made for the values of the places in view, and the marks,
 *   while a part of the places is in view: as an axis is made for all of them, from nought where it takes nought in
 *   and between the ends it is given where it has them.
 */
@Immutable
public class ChartZoom(
    public val closest: Float = 20f,
    public val buttons: Boolean = true,
    public val navigator: Boolean = false,
    public val fitValues: Boolean = false
) {
    init {
        require(closest >= 1f) { "A chart is looked at no further off than all its places: $closest" }
    }

    /** The narrowest part of its places the chart shows. */
    internal val least: Float get() = 1f / closest

    /** Everything a zoom is: two that agree in all of it are one zoom. */
    private val all: List<Any> get() = listOf(closest, buttons, navigator, fitValues)

    override fun equals(other: Any?): Boolean = this === other || (other is ChartZoom && all == other.all)

    override fun hashCode(): Int = all.hashCode()

    override fun toString(): String =
        "ChartZoom(closest=$closest, buttons=$buttons, navigator=$navigator, fitValues=$fitValues)"
}
