package com.pantrixui.android.components.chart.cartesian

import com.pantrixui.android.components.chart.common.ChartDataLabelPriority
import kotlin.math.abs

/**
 * A label that is to be written.
 *
 * @property text Its words.
 * @property amount The number they write.
 * @property levels The series whose value it is, as it stands in the plot.
 * @property index The place the value is at.
 * @property start Whether it is written at the end its mark starts from, as the lower value of a range is, and not
 *   at the end the mark reaches.
 */
internal class Label(
    val text: String,
    val amount: Double,
    val levels: RunLevels,
    val index: Int,
    val start: Boolean = false
)

/**
 * A label with the plot it stands in: the one its series' axis reads.
 *
 * @property label The label.
 * @property own The plot by that axis.
 */
internal class Asked(
    val label: Label,
    val own: PlotGeometry
) {
    /** Which labels its series has written first. */
    val priority: ChartDataLabelPriority
        get() = label.levels.run.series.labels?.priority ?: ChartDataLabelPriority.InOrder

    /**
     * How far along its axis the number goes, from nought: what the largest are told by. In a stack that stands as
     * shares the number is a share, and so is what is compared.
     */
    val reach: Double
        get() {
            val levels = label.levels
            val share = levels.to[label.index]?.minus(levels.from[label.index])
                .takeIf { levels.run.series.pile != null }
            val axis = maxOf(abs(own.scale.least), abs(own.scale.most))
            return if (axis > 0.0) abs(share ?: label.amount) / axis else 0.0
        }
}

/**
 * These labels in the order they are written: those of the series that ask for the largest first, from the furthest
 * along its axis, then those of the series that ask for the latest, from the last place, and then the others as they
 * are. Two that are alike keep the order they have.
 */
internal fun List<Asked>.byPriority(): List<Asked> {
    val asked = groupBy { it.priority }
    return asked[ChartDataLabelPriority.Largest].orEmpty().sortedByDescending { it.reach } +
        asked[ChartDataLabelPriority.Latest].orEmpty().sortedByDescending { it.label.index } +
        asked[ChartDataLabelPriority.InOrder].orEmpty()
}
