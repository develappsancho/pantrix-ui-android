package com.pantrixui.android.components.common

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.LayoutAwareModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.PointerInputModifierNode
import androidx.compose.ui.node.TouchBoundsExpansion
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.launch

/**
 * Lets a control be pressed past what it draws, as far as it needs to be [min] each way and no farther than [beyond] on
 * either side, without taking that room in the layout: a dense bar's button, which keeps the bar's height and is still
 * as large as Android's touch target under a finger, and a pressable tag in a tight row.
 *
 * Only a press that starts outside what the control draws is taken here, and is the control's press: its indication
 * shows through [interactionSource], and a press let go there, with no more than a touch's slop of movement, runs
 * [onClick]. A press inside is the control's own clickable's. The reach is the same on both sides of each way, so
 * the control stays in the middle of what it is pressed in; `Modifier.checkTouchTarget` tells the diagnostics the
 * same reach.
 */
internal fun Modifier.pressReach(
    min: Dp,
    beyond: DpSize,
    enabled: Boolean,
    interactionSource: MutableInteractionSource,
    onClick: () -> Unit
): Modifier = this then PressReachElement(min, beyond, enabled, interactionSource, onClick)

/** How far a press reaches past a side [size] pixels long, to be [min] long, and no farther than [beyond]. */
internal fun reachOf(
    size: Int,
    min: Int,
    beyond: Int
): Int = minOf(beyond, ((min - size).coerceAtLeast(0) + 1) / 2)

private data class PressReachElement(
    val min: Dp,
    val beyond: DpSize,
    val enabled: Boolean,
    val interactionSource: MutableInteractionSource,
    val onClick: () -> Unit
) : ModifierNodeElement<PressReachNode>() {
    override fun create(): PressReachNode = PressReachNode(min, beyond, enabled, interactionSource, onClick)

    override fun update(node: PressReachNode) {
        node.min = min
        node.beyond = beyond
        node.enabled = enabled
        node.interactionSource = interactionSource
        node.onClick = onClick
        if (!enabled) node.cancel()
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "pressReach"
        properties["min"] = min
        properties["beyond"] = beyond
        properties["enabled"] = enabled
    }
}

private class PressReachNode(
    var min: Dp,
    var beyond: DpSize,
    var enabled: Boolean,
    var interactionSource: MutableInteractionSource,
    var onClick: () -> Unit
) : Modifier.Node(),
    PointerInputModifierNode,
    LayoutAwareModifierNode,
    CompositionLocalConsumerModifierNode {
    private var size = IntSize.Zero
    private var down: PointerId? = null
    private var downAt = Offset.Zero
    private var press: PressInteraction.Press? = null

    override fun onRemeasured(size: IntSize) {
        this.size = size
    }

    override val touchBoundsExpansion: TouchBoundsExpansion
        get() = with(currentValueOf(LocalDensity)) {
            val minPx = min.roundToPx()
            val across = reachOf(size.width, minPx, beyond.width.roundToPx())
            val upDown = reachOf(size.height, minPx, beyond.height.roundToPx())
            TouchBoundsExpansion(start = across, top = upDown, end = across, bottom = upDown)
        }

    override fun onPointerEvent(
        pointerEvent: PointerEvent,
        pass: PointerEventPass,
        bounds: IntSize
    ) {
        if (pass != PointerEventPass.Main || !enabled) return
        val change = pointerEvent.changes.firstOrNull() ?: return
        when (pointerEvent.type) {
            PointerEventType.Press -> if (down == null && !change.isConsumed && !change.position.isInside(bounds)) {
                down = change.id
                downAt = change.position
                change.consume()
                start(change.position)
            }

            PointerEventType.Move -> if (change.id == down) {
                val slop = currentValueOf(LocalViewConfiguration).touchSlop
                if ((change.position - downAt).getDistance() > slop) cancel()
            }

            PointerEventType.Release -> if (change.id == down) {
                change.consume()
                down = null
                finish()
                onClick()
            }

            else -> Unit
        }
    }

    override fun onCancelPointerInput() {
        cancel()
    }

    override fun onDetach() {
        cancel()
    }

    private fun start(at: Offset) {
        val pressed = PressInteraction.Press(at)
        press = pressed
        coroutineScope.launch { interactionSource.emit(pressed) }
    }

    private fun finish() {
        val pressed = press ?: return
        press = null
        coroutineScope.launch { interactionSource.emit(PressInteraction.Release(pressed)) }
    }

    /** Lets go of a press that is not to run: moved too far, taken by another, or the control gone or disabled. */
    fun cancel() {
        down = null
        val pressed = press ?: return
        press = null
        if (isAttached) coroutineScope.launch { interactionSource.emit(PressInteraction.Cancel(pressed)) }
    }

    private fun Offset.isInside(bounds: IntSize): Boolean =
        x >= 0f && y >= 0f && x < bounds.width && y < bounds.height
}
