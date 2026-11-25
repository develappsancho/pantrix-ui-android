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
 * Tells the theme's diagnostics, while they are on, what a screen reader says for [component]: a [name] that stays
 * blank for a second and a half is reported as [PantrixCheck.MissingName]. A name that comes a moment late, as one an
 * app loads after its first frame does, is not. A null name is no name given here, as for a picture that is only
 * decoration or a control that is named by its text, and is not reported; a control that has no other name passes a
 * blank one.
 *
 * @param component The component's name in a finding, e.g. `IconButton`.
 * @param name What a screen reader says for it: its `contentDescription`, its `label` or its `title`.
 */
public fun Modifier.checkName(
    component: String,
    name: String?
): Modifier = this then NameElement(component, name)

private data class NameElement(
    private val component: String,
    private val name: String?
) : ModifierNodeElement<NameNode>() {
    override fun create(): NameNode = NameNode(component, name)

    override fun update(node: NameNode) {
        node.update(component, name)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "checkName"
        properties["component"] = component
        properties["name"] = this@NameElement.name
    }
}

/**
 * Holds a suspicion while the diagnostics where it stands are on and the name it is told is blank, named after the
 * nearest automation tag at it or around it. A name that changes and stays blank keeps the suspicion it raised, so
 * that the time it has lasted is not started again.
 */
private class NameNode(
    private var component: String,
    private var name: String?
) : Modifier.Node(),
    ObserverModifierNode,
    CompositionLocalConsumerModifierNode,
    SuspicionHolder {
    override var sink: PantrixDiagnostics = PantrixDiagnostics.Off
        private set

    override val reportAfterNanos: Long
        get() = MISSING_NAME_NANOS

    private var desk: DiagnosticsDesk? = null

    fun update(
        component: String,
        name: String?
    ) {
        this.component = component
        this.name = name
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
        var diagnostics = PantrixDiagnostics.Off
        var window: DiagnosticsDesk? = null
        observeReads {
            diagnostics = currentValueOf(LocalPantrixDiagnostics)
            window = currentValueOf(LocalDiagnosticsDesk)
        }
        val blank = name?.isBlank() == true
        if (!diagnostics.isOn || !blank || window != desk) withdraw()
        if (!diagnostics.isOn || !blank || desk != null) return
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
            check = PantrixCheck.MissingName,
            component = component,
            testTag = tag,
            screen = currentValueOf(LocalTestScope),
            message = "$component has a blank name, and a screen reader says nothing for it. Give it a name that " +
                "says what it is or does, in the app's language."
        )
    }

    override fun boundsInWindow(): Rect? = boundsInWindowOrNull()
}

/**
 * How long a blank name has to last before it is reported: as long as a tag two nodes carry. A name an app loads after
 * its first frame is blank until then.
 */
internal const val MISSING_NAME_NANOS: Long = 1_500_000_000L
