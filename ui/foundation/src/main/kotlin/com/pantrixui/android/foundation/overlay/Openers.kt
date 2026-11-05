package com.pantrixui.android.foundation.overlay

import android.annotation.SuppressLint
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusTargetModifierNode
import androidx.compose.ui.focus.Focusability
import androidx.compose.ui.focus.getFocusedRect
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.KeyInputModifierNode
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.PointerInputModifierNode
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.requireLayoutCoordinates
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.foundation.adaptive.toScreen

/**
 * What the roots of one window's layers last heard, for an overlay to be opened where the user was: where the last
 * press landed, on the screen, and whether a key was pressed after it, and so the control that has the focus is where
 * the user is. Set at the roots as a press or a key reaches them, and asked once as an overlay opens; it is no state a
 * composition follows.
 */
internal class Openers {
    private var press: Offset? = null
    private var keyCameLast = false

    /** The roots that hold the focus or have held it, the one that took it last at the end. */
    private val focused = mutableListOf<OpenerRootNode>()

    fun pressed(onScreen: Offset) {
        press = onScreen
        keyCameLast = false
    }

    fun keyPressed() {
        keyCameLast = true
    }

    fun tookTheFocus(root: OpenerRootNode) {
        focused.remove(root)
        focused += root
    }

    fun left(root: OpenerRootNode) {
        focused.remove(root)
    }

    /**
     * Where an overlay opened now is opened from, on the screen: the last press, or after a key the middle of the
     * focused control, in the root that took the focus last and has it still.
     */
    fun openedFrom(): Offset? {
        if (!keyCameLast) return press
        return focused.asReversed().firstNotNullOfOrNull { it.focusedCenterOnScreen() } ?: press
    }
}

/**
 * What the roots of the window's layers tell. The outermost theme gives its window a set of its own; outside a theme
 * there is none, and no overlay is told where it was opened from.
 */
internal val LocalOpeners = staticCompositionLocalOf<Openers?> { null }

/** Makes this node a root that tells [Openers] where the user presses and whether a key was pressed. */
internal fun Modifier.tellingOpeners(): Modifier = this then OpenerRootElement

private data object OpenerRootElement : ModifierNodeElement<OpenerRootNode>() {
    override fun create(): OpenerRootNode = OpenerRootNode()

    override fun update(node: OpenerRootNode) = Unit

    override fun InspectorInfo.inspectableProperties() {
        name = "tellingOpeners"
    }
}

/**
 * A root of a layer of the window, as [Openers] hears of it. It looks at each press before what it lands on does, and
 * at each key before the focused control does, and takes neither: a press goes on to what stands under the root as
 * well, beside it in its parent, as if it were not there.
 *
 * It is a group of the focus as well, as `Modifier.focusGroup()` is, which no key or press stops at: that is how it
 * finds the control that has the focus under it, and where that is.
 */
internal class OpenerRootNode :
    DelegatingNode(),
    PointerInputModifierNode,
    KeyInputModifierNode,
    CompositionLocalConsumerModifierNode {
    private var openers: Openers? = null

    private val group = delegate(
        FocusTargetModifierNode(focusability = Focusability.Never) { previous, current ->
            if (current.hasFocus && !previous.hasFocus) openers?.tookTheFocus(this)
        }
    )

    // The openers are the window's, given once by its outermost theme: they do not change while the root stands.
    @SuppressLint("SuspiciousCompositionLocalModifierRead")
    override fun onAttach() {
        openers = currentValueOf(LocalOpeners)
    }

    override fun onDetach() {
        openers?.left(this)
        openers = null
    }

    override fun onPointerEvent(
        pointerEvent: PointerEvent,
        pass: PointerEventPass,
        bounds: IntSize
    ) {
        if (pass != PointerEventPass.Initial || pointerEvent.type != PointerEventType.Press) return
        val down = pointerEvent.changes.firstOrNull { it.changedToDownIgnoreConsumed() } ?: return
        openers?.pressed(requireLayoutCoordinates().toScreen(down.position))
    }

    override fun onCancelPointerInput() = Unit

    // It only looks: what stands under the root, beside it in its parent, is pressed through it as before.
    override fun sharePointerInputWithSiblings(): Boolean = true

    override fun onPreKeyEvent(event: KeyEvent): Boolean {
        if (event.type == KeyEventType.KeyDown) openers?.keyPressed()
        return false
    }

    override fun onKeyEvent(event: KeyEvent): Boolean = false

    /** The middle of the control that has the focus under this root, on the screen; null where none has it. */
    fun focusedCenterOnScreen(): Offset? {
        val rect = group.takeIf { isAttached }?.getFocusedRect() ?: return null
        return requireLayoutCoordinates().toScreen(rect.center)
    }
}
