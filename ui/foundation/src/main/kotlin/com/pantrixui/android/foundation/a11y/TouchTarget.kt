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
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.ViewConfiguration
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
 * Reserves at least [min] in the layout without changing what the component draws.
 *
 * This half of the problem is the easy half. The other half is hit-testing, which Compose
 * takes from `ViewConfiguration.minimumTouchTargetSize` — a fixed value this modifier cannot
 * reach. A component that only applies this modifier lays out at 48dp and still only *responds*
 * within its visual bounds, which is the kind of defect that never shows up in a screenshot.
 *
 * `PantrixTheme` therefore also overrides `LocalViewConfiguration` with [PantrixViewConfiguration],
 * so both halves use the same number. The pair is the Foundation-only equivalent of Material 3's
 * `LocalMinimumInteractiveComponentSize`.
 *
 * While the theme's diagnostics are on, a component that is given less room than [min] for half a second is reported
 * as [PantrixCheck.SmallTouchTarget]: whatever stands around it laid it out, and lets it be pressed, in less.
 */
public fun Modifier.minTouchTarget(min: Dp): Modifier = this then TouchTargetElement(min)

/** The element of the node that reserves a touch target and tells the diagnostics where it is squeezed. */
private data class TouchTargetElement(private val min: Dp) : ModifierNodeElement<TouchTargetNode>() {
    override fun create(): TouchTargetNode = TouchTargetNode(min)

    override fun update(node: TouchTargetNode) {
        node.min = min
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "minTouchTarget"
        properties["min"] = min
    }
}

/**
 * Lays its content out in at least [min] each way, in the middle of it. Where the diagnostics where it stands are on
 * and the room it is given is less than [min], it suspects a [PantrixCheck.SmallTouchTarget], named after the nearest
 * automation tag at it or around it: the component it reserves the target of.
 */
private class TouchTargetNode(var min: Dp) :
    Modifier.Node(),
    LayoutModifierNode,
    CompositionLocalConsumerModifierNode,
    SuspicionHolder {
    override var sink: PantrixDiagnostics = PantrixDiagnostics.Off
        private set

    override val reportAfterNanos: Long
        get() = LASTING_NANOS

    private var desk: DiagnosticsDesk? = null
    private var room: DpSize = DpSize.Zero

    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints
    ): MeasureResult {
        val placeable = measurable.measure(constraints)
        val minPx = min.roundToPx()
        val width = maxOf(placeable.width, minPx)
        val height = maxOf(placeable.height, minPx)
        watch(constraints, minPx, width, height)
        return layout(width, height) {
            placeable.placeRelative((width - placeable.width) / 2, (height - placeable.height) / 2)
        }
    }

    /** Raises a suspicion while the room the constraints give is less than [minPx], and drops it once it is not. */
    private fun MeasureScope.watch(
        constraints: Constraints,
        minPx: Int,
        width: Int,
        height: Int
    ) {
        // Read in the layout, so that diagnostics turned on or off measure the node again.
        val diagnostics = currentValueOf(LocalPantrixDiagnostics)
        val squeezed = constraints.maxWidth < minPx || constraints.maxHeight < minPx
        // No room at all is a window that has no size yet: nobody sees a control there.
        val unseen = constraints.maxWidth == 0 || constraints.maxHeight == 0
        if (!diagnostics.isOn || !squeezed || unseen) {
            withdraw()
            return
        }
        sink = diagnostics
        room = DpSize(minOf(constraints.maxWidth, width).toDp(), minOf(constraints.maxHeight, height).toDp())
        desk = currentValueOf(LocalDiagnosticsDesk)?.also { it.raise(this@TouchTargetNode, this@TouchTargetNode) }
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
        val width = room.width.value.roundToInt()
        val height = room.height.value.roundToInt()
        return PantrixFinding(
            check = PantrixCheck.SmallTouchTarget,
            component = component,
            testTag = tagged?.tag,
            screen = currentValueOf(LocalTestScope),
            message = "${component ?: "A control"} is given ${width}x${height}dp of room, less than the ${needed}dp " +
                "touch target, and is laid out and pressed in less. Give it at least ${needed}dp each way.",
            values = mapOf(WIDTH to "$width", HEIGHT to "$height", NEEDED to "$needed")
        )
    }

    override fun boundsInWindow(): Rect? = boundsInWindowOrNull()
}

private const val WIDTH = "width"
private const val HEIGHT = "height"
private const val NEEDED = "needed"

/**
 * Makes Compose's hit-test expansion agree with the theme's touch target.
 *
 * Provided by `PantrixTheme`; delegates everything except the touch target so future Compose
 * additions to `ViewConfiguration` keep working without a change here.
 *
 * @param delegate The configuration everything but the touch target comes from: the one already in effect.
 * @param minTouchTarget The touch target, the same both ways.
 */
public class PantrixViewConfiguration(
    private val delegate: ViewConfiguration,
    private val minTouchTarget: Dp
) : ViewConfiguration by delegate {
    override val minimumTouchTargetSize: DpSize
        get() = DpSize(minTouchTarget, minTouchTarget)
}
