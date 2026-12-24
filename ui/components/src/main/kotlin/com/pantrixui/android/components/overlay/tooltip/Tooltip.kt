package com.pantrixui.android.components.overlay.tooltip

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.overlay.anchored.PantrixAnchoredLabel
import com.pantrixui.android.components.overlay.popover.PopoverAlignment
import com.pantrixui.android.components.overlay.popover.PopoverSide
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.diagnostics.checkName
import com.pantrixui.android.foundation.overlay.PantrixTransient
import com.pantrixui.android.foundation.platform.HapticType
import com.pantrixui.android.foundation.platform.PantrixHaptics
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.style.toShape

/**
 * A short label that names the control it is anchored to: an icon button's name, a truncated label in full.
 *
 * It shows what the control already says. A screen reader reads the control itself and the label is hidden from it:
 * a tooltip is a way of showing a name, not a place for anything new. Give the control the same words, as its
 * `contentDescription` or its text.
 *
 * It comes up by itself and takes nothing from the app: no focus and no key, and no press but one on the label
 * itself and the one that is held to ask for it. What it names keeps working while it is up, and so does whatever is
 * pressed to put it away.
 *
 * - **A pointer** brings it up once it has rested on the control for the style's `pointerRestMillis`, and takes it
 *   away as it leaves. It may cross onto the label and rest there: the label stays while the pointer is on either. A
 *   mouse button on the control puts it away until the pointer has left and come back.
 * - **The keyboard's focus** brings it up at once, where a focus ring is drawn, and takes it away as it leaves.
 *   Escape puts it away while the control keeps the focus.
 * - **A press that is held**, a finger's long press on the control, brings it up, and it stays until something is
 *   pressed: one that left with the finger would never be read. That press asked what the control is and presses
 *   nothing as it lifts. A tap is the control's alone and brings nothing up, and a press that travels is the start of
 *   a scroll.
 *
 * [state] is the switch all of these throw, and a screen can throw it too.
 *
 * It sits on [side] of the control, centred on it, on the opposite side where the window has no room for it, and
 * never closer than the style's margin to the window's edges, its system bars or the keyboard. It is put away while
 * its control is under a dialog, a sheet or an open popover, when its control scrolls out of view, and when the
 * window changes size.
 *
 * @param text what the control is called: a few words, and the ones the control itself says.
 * @param modifier applied to the control's place, the box the control is laid out in where the tooltip is called: an
 *   alignment or a weight there places the control, and the label goes with it.
 * @param side the side of the control the tooltip prefers. [PopoverSide.Start] and [PopoverSide.End] follow the
 *   layout direction.
 * @param enabled false puts it away and keeps it away, for a control whose name is already in view.
 * @param state whether the tooltip is up, and the handle that shows and hides it.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets change.
 * @param colors this call's own colours. Only the ones it sets change; the rest stay the theme's.
 * @param tagKey a locale-independent key for automation: the label's tag is `Tooltip_<tagKey>`.
 * @param anchor the control the tooltip names, laid out where this is called and as that place asks. A control that
 *   is pressed, a button or an icon, or a text that is only read: one with a long press of its own, a text field or
 *   text that can be selected, would have that press taken from it on a touch screen.
 */
@PantrixComponent(
    name = "Tooltip",
    category = "overlay",
    description = "A short label naming the control it is anchored to, shown while a pointer rests on the control, " +
        "while it has the keyboard's focus, and from a long press on it until the next press.",
    keywords = ["hint", "hover text", "info tip", "hover label", "long press label"]
)
@PantrixExample(
    title = "The name of an icon button",
    code = """
PantrixTooltip(text = stringResource(R.string.refresh), tagKey = "refresh") {
    PantrixIconButton(
        imageVector = PantrixIcons.Refresh,
        contentDescription = stringResource(R.string.refresh),
        onClick = onRefresh,
        tagKey = "refresh"
    )
}
"""
)
@PantrixExample(
    title = "A label too long for its column, in full",
    code = """
PantrixTooltip(text = file.name, side = PopoverSide.End, tagKey = file.id) {
    PantrixText(text = file.name, maxLines = 1)
}
"""
)
@PantrixExample(
    title = "A hint the screen brings up itself",
    code = """
val hint = rememberPantrixTooltipState()
LaunchedEffect(firstRun) { if (firstRun) hint.show() }
PantrixTooltip(text = stringResource(R.string.search), state = hint, tagKey = "search") {
    PantrixIconButton(
        imageVector = PantrixIcons.Search,
        contentDescription = stringResource(R.string.search),
        onClick = onSearch,
        tagKey = "search"
    )
}
"""
)
@Composable
public fun PantrixTooltip(
    text: String,
    modifier: Modifier = Modifier,
    side: PopoverSide = PopoverSide.Top,
    enabled: Boolean = true,
    state: PantrixTooltipState = rememberPantrixTooltipState(),
    style: TooltipStyle? = null,
    colors: TooltipColors? = null,
    tagKey: String? = null,
    anchor: @Composable () -> Unit
) {
    TaggedTooltip(
        text = text,
        tag = rememberPantrixTestTag("Tooltip", tagKey = tagKey),
        modifier = modifier,
        side = side,
        enabled = enabled,
        state = state,
        style = style,
        colors = colors,
        anchor = anchor
    )
}

/** [PantrixTooltip] with its whole [tag], for a component whose tooltips are parts of it. */
@Composable
internal fun TaggedTooltip(
    text: String,
    tag: String?,
    modifier: Modifier = Modifier,
    side: PopoverSide = PopoverSide.Top,
    enabled: Boolean = true,
    state: PantrixTooltipState = rememberPantrixTooltipState(),
    style: TooltipStyle? = null,
    colors: TooltipColors? = null,
    anchor: @Composable () -> Unit
) {
    val resolved = PantrixTheme.style(TooltipStyle, style)
    val paint = colors.orTheme()
    val scope = rememberCoroutineScope()
    val triggers = remember(state, scope) { TooltipTriggers(state, scope) }
    // Turned off, or with its control under a modal layer, nothing brings the tooltip up, and whatever did is undone,
    // the screen's own asking too: it is not there when the layer goes, to name a control no one is asking about.
    val heard = enabled && !PantrixTheme.isUnderModal
    // Read whether or not it is heard: what the screen asks of a tooltip that is not is to be undone as well.
    val asked = state.visible
    val up = heard && asked
    SideEffect {
        triggers.restMillis = resolved.pointerRestMillis.orNoRest()
        triggers.heard = heard
    }
    // While it is up it is the window's one tooltip: Escape puts it away wherever the focus is, and so does another
    // tooltip that comes up.
    PantrixTransient(shown = up, onDismiss = triggers::putAway)
    PantrixAnchoredLabel(
        visible = up,
        onPressOutside = triggers::putAway,
        onWindowResized = triggers::putAway,
        side = side,
        alignment = PopoverAlignment.Center,
        gap = resolved.gap,
        margin = resolved.margin,
        modifier = Modifier
            .pantrixTestTag(tag)
            .checkName("Tooltip", text)
            .checkContrast("Tooltip") {
                listOf(ContrastPair("content on container", paint.content, paint.container, ContrastNeed.Text))
            }
            .hoveredBy(triggers, TooltipPart.Label),
        anchorModifier = modifier,
        anchor = { TooltipAnchor(triggers = triggers, up = up, anchor = anchor) }
    ) {
        // A label that leaves the screen from under a pointer tells nothing of the pointer's leaving. It is told here.
        DisposableEffect(triggers) { onDispose { triggers.labelGone() } }
        TooltipLabel(text = text, style = resolved, colors = paint)
    }
}

/**
 * The label itself, without the layer it is shown in: the text on a fill, as wide as its text up to the style's
 * widest. Its text is hidden from a screen reader, which reads the control: the same words twice would be noise.
 */
@Composable
internal fun TooltipLabel(
    text: String,
    style: TooltipStyle,
    colors: TooltipColors,
    modifier: Modifier = Modifier
) {
    PantrixSurface(
        modifier = modifier.widthIn(max = style.maxWidth),
        color = colors.container,
        contentColor = colors.content,
        shape = style.shape.toShape(),
        elevation = style.elevation
    ) {
        PantrixText(
            text = text,
            modifier = Modifier
                .padding(horizontal = style.horizontalPadding, vertical = style.verticalPadding)
                .semantics { hideFromAccessibility() },
            style = PantrixTheme.typography.caption
        )
    }
}

/**
 * The control the tooltip names, in a box that hears what brings the tooltip up and puts it away: a pointer over it,
 * a press on it, its focus and Escape, and, while the tooltip is [up], whether it is in view. It takes none of them
 * from the control but Escape while the tooltip is up, and a press that was held to ask for the tooltip.
 */
@Composable
private fun TooltipAnchor(
    triggers: TooltipTriggers,
    up: Boolean,
    anchor: @Composable () -> Unit
) {
    val inputModeManager = LocalInputModeManager.current
    val haptics = PantrixTheme.haptics
    val isUp by rememberUpdatedState(up)
    Box(
        modifier = Modifier
            .hoveredBy(triggers, TooltipPart.Control)
            .pressedBy(triggers, haptics)
            .onFocusChanged { focus ->
                // The keyboard's focus, as a focus ring is the keyboard's: a click that leaves the focus on the
                // control has just put the tooltip away.
                val byKeyboard = inputModeManager.inputMode == InputMode.Keyboard
                triggers.focusChanged(focused = focus.hasFocus, byKeyboard = byKeyboard)
            }
            .onKeyEvent { event ->
                val escape = isUp && event.isEscapeDown()
                if (escape) triggers.putAway()
                escape
            }
            .thenIf(condition = up) {
                onGloballyPositioned { triggers.controlInView(inView = !it.boundsInWindow().isEmpty) }
            },
        // The control is laid out as its place asks, the least width among it.
        propagateMinConstraints = true
    ) {
        anchor()
    }
}

/**
 * Tells [triggers] when a pointer comes over this [part] of the tooltip and when it leaves, before what is under it
 * hears of the pointer, and takes nothing. What comes over and leaves is a pointer that hovers: a mouse, a touchpad's
 * pointer, a stylus held over the screen. A finger's going down and its lifting are told as neither.
 *
 * A layer that comes over the page, a popover the control has opened or a dialog, takes the pointer from what is
 * under it, and gives it back as it goes. A pointer that is back at the very point it left from has not moved: it is
 * told to have left, and not to have come again. One that really leaves is last seen outside the part and comes back
 * inside it, never at the same point.
 */
private fun Modifier.hoveredBy(
    triggers: TooltipTriggers,
    part: TooltipPart
): Modifier = pointerInput(triggers, part) {
    awaitPointerEventScope {
        var leftAt: Offset? = null
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            val at = event.changes.firstOrNull()?.position
            if (event.type == PointerEventType.Exit) {
                leftAt = at
                triggers.pointerOver(part, over = false)
            }
            if (event.type == PointerEventType.Enter && at != leftAt) triggers.pointerOver(part, over = true)
        }
    }
}

/**
 * Tells [triggers] of a press on this, before the control under it hears the press. A press of any kind puts the
 * tooltip away as it goes down, and the control receives the same press and does its own work with it.
 *
 * A finger that holds its press, without travelling, for as long as Android takes a long press to be, is asking what
 * the control is. The tooltip comes up under it, with the bump a long press gives, and what is left of that press is
 * taken, so that its lifting presses nothing. A mouse asks by resting, and holds no press for it. Where the tooltip
 * does not come up, turned off or with its control under a modal layer, the press is the control's to the end.
 */
private fun Modifier.pressedBy(
    triggers: TooltipTriggers,
    haptics: PantrixHaptics
): Modifier = pointerInput(triggers, haptics) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        triggers.putAway()
        if (down.type != PointerType.Mouse && isHeldWithoutTravelling(down) && triggers.pressHeld()) {
            haptics.perform(HapticType.LongPress)
            takeUntilItLifts()
        }
    }
}

/**
 * Whether the pointer that went [down] stays down, and within the touch slop, for as long as a long press takes: how
 * far it travels is what tells a held press from the start of a scroll. It is read through `pressed` and not through
 * consumption, because the control under it consumes the press as its own.
 */
private suspend fun AwaitPointerEventScope.isHeldWithoutTravelling(down: PointerInputChange): Boolean {
    val gaveUp = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
        do {
            val change = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == down.id }
            val distance = change?.let { (it.position - down.position).getDistance() } ?: 0f
            val held = change?.pressed == true && distance <= viewConfiguration.touchSlop
        } while (held)
    }
    return gaveUp == null
}

/** Takes what is left of a press, to the lifting of its last pointer: nothing under this hears how it ended. */
private suspend fun AwaitPointerEventScope.takeUntilItLifts() {
    do {
        val event = awaitPointerEvent(PointerEventPass.Initial)
        event.changes.forEach { it.consume() }
    } while (event.changes.any { it.pressed })
}

private fun KeyEvent.isEscapeDown(): Boolean = type == KeyEventType.KeyDown && key == Key.Escape

/** The pointer's rest in milliseconds, and none where no style names one. */
internal fun Int?.orNoRest(): Long = (this ?: 0).toLong()
