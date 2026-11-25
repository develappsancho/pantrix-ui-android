package com.pantrixui.android.foundation.a11y

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.findNearestAncestor
import androidx.compose.ui.node.invalidateMeasurement
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import com.pantrixui.android.foundation.diagnostics.DiagnosticsDesk
import com.pantrixui.android.foundation.diagnostics.LASTING_NANOS
import com.pantrixui.android.foundation.diagnostics.LocalDiagnosticsDesk
import com.pantrixui.android.foundation.diagnostics.LocalPantrixDiagnostics
import com.pantrixui.android.foundation.diagnostics.PantrixCheck
import com.pantrixui.android.foundation.diagnostics.PantrixDiagnostics
import com.pantrixui.android.foundation.diagnostics.PantrixFinding
import com.pantrixui.android.foundation.diagnostics.SuspicionHolder
import com.pantrixui.android.foundation.diagnostics.TaggedNode
import com.pantrixui.android.foundation.diagnostics.boundsInWindowOrNull
import com.pantrixui.android.foundation.diagnostics.componentOf
import com.pantrixui.android.foundation.diagnostics.isOn
import com.pantrixui.android.foundation.testing.LocalTestScope
import kotlin.math.roundToInt

/**
 * Tells the diagnostics how large a control is pressed in where its press reaches past what it is laid out in: a
 * control that keeps its drawn size in a dense row and takes the presses around it, as a status bar's button does
 * above and under its bar, rather than reserving the room with [minTouchTarget].
 *
 * The control is taken to reach as far as it needs to be [min] each way, and no farther than [beyond] on either side
 * of each way: a row's neighbours share the room between them. While the diagnostics where it stands are on and that
 * reach is less than [min] either way for half a second, it is reported as [PantrixCheck.SmallTouchTarget]. It changes
 * neither the layout nor what is pressed: the control's own press handles its reach.
 *
 * @param min the touch target: `PantrixTheme.platform.minTouchTarget`.
 * @param beyond how far the press may reach past the control on either side: its width to the start and to the end,
 *   its height above and under it.
 */
public fun Modifier.checkTouchTarget(
    min: Dp,
    beyond: DpSize
): Modifier = this then TouchReachElement(min, beyond)

/**
 * How far a press reaches past a side of a control [size] pixels long, to be [min] pixels long, and no farther than
 * [beyond]: the same on both sides, so the control stays in the middle of what it is pressed in.
 */
internal fun touchReach(
    size: Int,
    min: Int,
    beyond: Int
): Int = minOf(beyond, ((min - size).coerceAtLeast(0) + 1) / 2)

private data class TouchReachElement(
    private val min: Dp,
    private val beyond: DpSize
) : ModifierNodeElement<TouchReachNode>() {
    override fun create(): TouchReachNode = TouchReachNode(min, beyond)

    override fun update(node: TouchReachNode) {
        node.min = min
        node.beyond = beyond
        node.invalidateMeasurement()
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "checkTouchTarget"
        properties["min"] = min
        properties["beyond"] = beyond
    }
}

/**
 * Measures its content as it is and works out the room it is pressed in with [touchReach]. Where the diagnostics
 * where it stands are on and that room is less than [min], it suspects a [PantrixCheck.SmallTouchTarget], named after
 * the nearest automation tag at it or around it.
 */
private class TouchReachNode(
    var min: Dp,
    var beyond: DpSize
) : Modifier.Node(),
    LayoutModifierNode,
    CompositionLocalConsumerModifierNode,
    SuspicionHolder {
    override var sink: PantrixDiagnostics = PantrixDiagnostics.Off
        private set

    override val reportAfterNanos: Long
        get() = LASTING_NANOS

    private var desk: DiagnosticsDesk? = null
    private var reach: DpSize = DpSize.Zero

    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints
    ): MeasureResult {
        val placeable = measurable.measure(constraints)
        val minPx = min.roundToPx()
        val width = placeable.width + 2 * touchReach(placeable.width, minPx, beyond.width.roundToPx())
        val height = placeable.height + 2 * touchReach(placeable.height, minPx, beyond.height.roundToPx())
        // Read in the layout, so that diagnostics turned on or off measure the node again.
        val diagnostics = currentValueOf(LocalPantrixDiagnostics)
        if (diagnostics.isOn && (width < minPx || height < minPx)) {
            sink = diagnostics
            reach = DpSize(width.toDp(), height.toDp())
            desk = currentValueOf(LocalDiagnosticsDesk)?.also { it.raise(this@TouchReachNode, this@TouchReachNode) }
        } else {
            withdraw()
        }
        return layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    }

    private fun withdraw() {
        desk?.drop(this, this)
        desk = null
    }

    override fun onDetach() {
        withdraw()
    }

    override fun finding(): PantrixFinding? {
        if (!isAttached) return null
        val tagged = findNearestAncestor(TaggedNode.Key) as? TaggedNode
        val component = tagged?.tag?.let(::componentOf)
        val needed = min.value.roundToInt()
        val width = reach.width.value.roundToInt()
        val height = reach.height.value.roundToInt()
        return PantrixFinding(
            check = PantrixCheck.SmallTouchTarget,
            component = component,
            testTag = tagged?.tag,
            screen = currentValueOf(LocalTestScope),
            message = "${component ?: "A control"} is pressed in ${width}x${height}dp, less than the ${needed}dp " +
                "touch target, even where its press reaches past what it draws. Give it more room beside it.",
            values = mapOf(WIDTH to "$width", HEIGHT to "$height", NEEDED to "$needed")
        )
    }

    override fun boundsInWindow(): Rect? = boundsInWindowOrNull()
}

private const val WIDTH = "width"
private const val HEIGHT = "height"
private const val NEEDED = "needed"
