package com.pantrixui.android.foundation.diagnostics

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.ObserverModifierNode
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.findNearestAncestor
import androidx.compose.ui.node.observeReads
import androidx.compose.ui.platform.InspectorInfo
import com.pantrixui.android.foundation.testing.LocalTestScope

/**
 * Tells the theme's diagnostics, while they are on, of the links of a graph drawn by [component] that close a circle:
 * any in [cycles] is reported as [PantrixCheck.GraphCycle], with each written as the app would name it, `a → b`. None
 * is reported for an empty list.
 *
 * ```
 * // A graph of the app's own, whose layout found the links that close a circle.
 * Canvas(Modifier.checkGraphCycles(component = "Flow", cycles = backLinks.map { "${it.from} → ${it.to}" })) { … }
 * ```
 *
 * @param component The component's name in a finding, e.g. `Graph`.
 * @param cycles The links that close a circle, each as `from → to`.
 */
public fun Modifier.checkGraphCycles(
    component: String,
    cycles: List<String>
): Modifier = this then CycleElement(component, cycles)

private data class CycleElement(
    private val component: String,
    private val cycles: List<String>
) : ModifierNodeElement<CycleNode>() {
    override fun create(): CycleNode = CycleNode(component, cycles)

    override fun update(node: CycleNode) {
        node.update(component, cycles)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "checkGraphCycles"
        properties["component"] = component
        properties["cycles"] = cycles
    }
}

/**
 * Holds a suspicion while the diagnostics where it stands are on and it is told of a link that closes a circle,
 * named after the nearest automation tag at it or around it.
 */
private class CycleNode(
    private var component: String,
    private var cycles: List<String>
) : Modifier.Node(),
    ObserverModifierNode,
    CompositionLocalConsumerModifierNode,
    SuspicionHolder {
    override var sink: PantrixDiagnostics = PantrixDiagnostics.Off
        private set

    override val reportAfterNanos: Long
        get() = 0L

    private var desk: DiagnosticsDesk? = null

    fun update(
        component: String,
        cycles: List<String>
    ) {
        this.component = component
        this.cycles = cycles
        if (isAttached) look()
    }

    override fun onAttach() {
        look()
    }

    override fun onDetach() {
        withdraw()
    }

    override fun onObservedReadsChanged() {
        look()
    }

    private fun look() {
        withdraw()
        var diagnostics = PantrixDiagnostics.Off
        var window: DiagnosticsDesk? = null
        observeReads {
            diagnostics = currentValueOf(LocalPantrixDiagnostics)
            window = currentValueOf(LocalDiagnosticsDesk)
        }
        if (!diagnostics.isOn || cycles.isEmpty()) return
        sink = diagnostics
        desk = window?.also { it.raise(this, this) }
    }

    private fun withdraw() {
        desk?.drop(this, this)
        desk = null
    }

    override fun finding(): PantrixFinding? {
        if (!isAttached) return null
        val tag = (findNearestAncestor(TaggedNode.Key) as? TaggedNode)?.tag
        return PantrixFinding(
            check = PantrixCheck.GraphCycle,
            component = component,
            testTag = tag,
            screen = currentValueOf(LocalTestScope),
            message = "$component's links run in a circle: ${cycles.joinToString()} closes it, and is drawn " +
                "backwards. Leave the link out, or turn it round, where the graph is meant to have no circle.",
            values = mapOf("cycles" to cycles.joinToString())
        )
    }

    override fun boundsInWindow(): Rect? = boundsInWindowOrNull()
}
