package com.pantrixui.android.components.overlay.anchored

import android.annotation.SuppressLint
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollDispatcher
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.layout.positionOnScreen
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.dismiss
import androidx.compose.ui.semantics.focused
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.round
import androidx.compose.ui.unit.takeOrElse
import androidx.compose.ui.unit.toOffset
import androidx.compose.ui.unit.toRect
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.pantrixui.android.components.common.LocalMeasuredCopy
import com.pantrixui.android.components.overlay.common.LocalOverlayScale
import com.pantrixui.android.components.overlay.common.drawnAt
import com.pantrixui.android.components.overlay.common.foldHalvesOf
import com.pantrixui.android.components.overlay.common.inward
import com.pantrixui.android.components.overlay.common.movedBy
import com.pantrixui.android.components.overlay.popover.PopoverAlignment
import com.pantrixui.android.components.overlay.popover.PopoverSide
import com.pantrixui.android.foundation.a11y.PantrixModalLayer
import com.pantrixui.android.foundation.adaptive.LocalPantrixWindow
import com.pantrixui.android.foundation.adaptive.OverlayWindow
import com.pantrixui.android.foundation.adaptive.rememberOverlayWindow
import com.pantrixui.android.foundation.overlay.pantrixTransientsRoot
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.testing.LocalTestTagPolicy
import com.pantrixui.android.foundation.testing.TestTagPolicy
import com.pantrixui.android.foundation.testing.pantrixAutomationRoot
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import kotlinx.coroutines.flow.dropWhile
import kotlinx.coroutines.flow.first
import kotlin.math.ceil

/**
 * The shell an anchored overlay is shown in: a layer above the app, placed beside its anchor and kept inside the
 * window.
 *
 * It is Compose's `Popup`, not the `Dialog` a modal overlay is built on: an anchored overlay dims nothing, leaves the
 * app under it in view and follows its anchor as the content moves. It never hides itself: a press outside it, Escape,
 * back and an anchor that has been scrolled out of view call [onDismissRequest], and the caller sets [visible] to
 * false. Once it has left, nothing of it is composed.
 *
 * While it is shown it has the keyboard, and the first press outside it only asks to close, unless it [passesPresses];
 * once it is told to close it has neither, and a press while it fades is the app's. The app under it shows no focus
 * until it has gone, as under a modal ([PantrixModalLayer]).
 *
 * While the keyboard is in use the focus is in the overlay: on its first control, or on the overlay itself where it
 * holds none, so that Escape reaches it either way. That is so from the start for one opened by the keyboard. One
 * opened by a touch or a click leaves the focus where it was until the keyboard comes into use, at any key. An
 * overlay that holds the focus itself has nothing to move it to, so the keys that scroll a page scroll what it holds
 * ([scrollByKey]). Once it has closed the focus is on the anchor: on the control in it that had the focus where one
 * had, and on its first control otherwise.
 *
 * Escape is handled here as well as by the popup's window, which hears it as back: a test's window does not.
 *
 * The layer is a popup, a window of its own, placed against where the anchor tells it stands on the screen.
 *
 * @param gap between the anchor and the overlay.
 * @param margin kept clear between the overlay and the edges of the window's safe area.
 * @param dismissible whether a press outside, Escape, back and an anchor scrolled out of view ask to dismiss.
 * @param paneTitle what a screen reader announces when the overlay appears.
 * @param matchAnchorWidth whether the overlay is exactly as wide as what it is placed against, as a field's list of
 *   choices is as wide as the field's box. It is still no wider than the window leaves it.
 * @param leastWidth the least the overlay is wide where it [matchAnchorWidth]: a list of choices wider than a narrow
 *   field's box. Unspecified for the anchor's width alone.
 * @param anchorPlace where what the overlay is placed against stands, told by the caller, where that is a part of
 *   the anchor and not all of it: a field's box, with the field's label over it and its help under it. Null where
 *   it is the anchor itself, whose place the shell reads.
 * @param leastHeight for an overlay asked under its anchor. With a height it gets shorter to stay there: it is as
 *   tall as the room under the anchor has, and what it holds scrolls, as a list of choices does. Where that room is
 *   less than this height as the overlay opens, it opens above its anchor, by the same measure. It is the room that
 *   decides the side and not the overlay's height at the time, so one that gets shorter as it is used stays where
 *   it is. With less than this height on both sides it keeps its height and lies over its anchor. With null it is
 *   placed by its own size, as any overlay is. Where the room under the anchor comes to be less than the overlay is
 *   tall while it is open, as it does when the keyboard comes up, what the anchor stands in is asked to scroll the
 *   anchor up first: in a page that scrolls the overlay stays under its anchor, as tall as it was.
 * @param leastHeightToStay the height that counts in the place of [leastHeight] once the overlay is beside its
 *   anchor: it stays on its side while the room there holds this much, and only with less goes to the other. The
 *   room changes under an open overlay, as the keyboard comes up, and one that gets shorter where it is can be
 *   followed. Null, and anything more than [leastHeight], for [leastHeight].
 * @param passesPresses whether a press outside the overlay goes on to what it lands on as well as asking to close, as
 *   a press outside a layer of a web page does, so that one press on what is beside the overlay both closes it and
 *   presses that. The overlay still has the keyboard while it is shown.
 * @param tallest how tall an overlay that is placed by its own size gets while it is open, where it opens shorter: its
 *   side is chosen for that height, so that it does not go to the other as it grows. Unspecified for one that keeps
 *   the height it opens with.
 * @param modifier applied to the overlay itself, inside the layer. Not to the anchor.
 * @param anchor what the overlay is placed beside. It is laid out where the caller put it, with the constraints that
 *   place gives, as if the overlay were not there. What only a parent reads, a weight or an alignment, cannot reach
 *   the parent from inside this call: a component that takes a modifier for its anchor puts it on a box around this
 *   call, and the anchor fills that box.
 * @param content what the overlay holds, handed the state to scroll it by where it is taller than its room: the state
 *   the keyboard scrolls while the overlay itself holds the focus. It lasts as long as the overlay is shown, so one
 *   that opens again starts at its top.
 */
@SuppressLint("ModifierParameter") // After what places the overlay: every caller names each.
@Composable
internal fun PantrixAnchoredOverlay(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    side: PopoverSide,
    alignment: PopoverAlignment,
    gap: Dp,
    margin: Dp,
    dismissible: Boolean,
    paneTitle: String?,
    matchAnchorWidth: Boolean = false,
    leastWidth: Dp = Dp.Unspecified,
    anchorPlace: AnchorPlace? = null,
    leastHeight: Dp? = null,
    leastHeightToStay: Dp? = null,
    passesPresses: Boolean = false,
    tallest: Dp = Dp.Unspecified,
    modifier: Modifier = Modifier,
    anchor: @Composable () -> Unit,
    content: @Composable (scroll: ScrollState) -> Unit
) {
    // A copy that is only measured draws its anchor and never opens: the real one beside it does.
    val open = visible && !LocalMeasuredCopy.current
    val visibility = rememberVisibility(open)
    val anchorsOwnPlace = remember { AnchorPlace() }
    val place = anchorPlace ?: anchorsOwnPlace
    val anchorFocus = remember { FocusRequester() }
    val anchorScroll = remember { NestedScrollDispatcher() }
    var anchorHasTheFocus by remember { mutableStateOf(false) }
    val dismiss = rememberDismissal(onDismissRequest)
    val placement = AnchoredPlacement(side, alignment, gap, margin, matchAnchorWidth, leastHeight, leastHeightToStay)
        .copy(leastWidth = leastWidth, tallest = tallest)

    // The box holds the anchor and nothing else, and tells where it stands: that is what the overlay is placed
    // against. It hands the anchor the constraints it was given, the least width among them: without that an anchor
    // given a weight by its caller would be handed a share it need not fill. The box is no focus group: a caller that
    // listens for the focus around this call hears its anchor's, as if the overlay were not there.
    Box(
        modifier = Modifier
            .onFocusChanged { anchorHasTheFocus = it.hasFocus }
            .focusRequester(anchorFocus)
            // The anchor scrolls nothing itself: through this its overlay asks what it stands in to scroll.
            .nestedScroll(NoScrollOfItsOwn, anchorScroll)
            .tellingItsPlaceTo(anchorsOwnPlace),
        propagateMinConstraints = true
    ) {
        anchor()
        // Shown, or on its way out: the state it was last in is the shown one until its exit has run, and also for
        // one closed while it was still on its way in.
        if (open || visibility.currentState) {
            // Told to close, it is in no one's way while it fades: the keyboard and the next press are the app's.
            val shown = visibility.targetState
            // What the app shows under the overlay is under it from here on: it draws no focus until the overlay is
            // gone.
            PantrixModalLayer {
                AnchoredLayer(
                    visibility = visibility,
                    placement = placement,
                    anchor = place,
                    scroll = anchorScroll.takeIf { leastHeight != null },
                    properties = anchoredPopupProperties(
                        shown = shown,
                        dismissible = dismissible,
                        interactive = true,
                        passesPresses = passesPresses
                    ),
                    onDismiss = dismiss,
                    modifier = modifier
                ) { framed ->
                    OverlayContent(
                        shown = shown,
                        dismissible = dismissible,
                        paneTitle = paneTitle,
                        onDismiss = dismiss,
                        modifier = framed,
                        content = content
                    )
                }
            }
        }
    }

    if (dismissible) ClosesOnceOutOfView(open, place, dismiss)

    // Asked to go and still on the screen: the moment it was closed.
    GivesTheFocusBack(open, closing = { visibility.currentState && !anchorHasTheFocus }, anchorFocus)
}

/**
 * The way back once an overlay is no longer [open]: a keyboard user left the anchor to reach it, so the anchor is where
 * they go on from. Where the focus never left the anchor it stays on the control that has it, and this is not
 * [closing]: the one that opened the overlay, which in an anchor of several is not always the first.
 */
@Composable
private fun GivesTheFocusBack(
    open: Boolean,
    closing: () -> Boolean,
    anchor: FocusRequester
) {
    val inputModeManager = LocalInputModeManager.current
    LaunchedEffect(open) {
        if (!open && closing() && inputModeManager.inputMode == InputMode.Keyboard) {
            anchor.requestFocus(FocusDirection.Enter)
        }
    }
}

/**
 * Asks to close an [open] overlay once nothing of its anchor, at [place], is in view any more. The overlay follows its
 * anchor, and past the edge of what scrolls it there is nothing to be beside: it would stand over a bar the anchor has
 * gone under. One that opened with its anchor out of view waits for it to come.
 */
@Composable
private fun ClosesOnceOutOfView(
    open: Boolean,
    place: AnchorPlace,
    dismiss: () -> Unit
) {
    LaunchedEffect(open, place) {
        if (!open) return@LaunchedEffect
        snapshotFlow { place.inView }.dropWhile { !it }.first { !it }
        dismiss()
    }
}

/**
 * The shell of an anchored overlay that only shows something beside its anchor, as a tooltip does: a layer placed and
 * kept inside the window as [PantrixAnchoredOverlay]'s is, which takes nothing from the app.
 *
 * It takes no focus and no key, and the app under it is under no modal layer: its focus, its focus ring and its
 * keyboard are what they were. A press outside it calls [onPressOutside] and goes on to what it landed on, so that
 * putting the overlay away is never a press the app loses. Nothing is asked of the anchor when it leaves.
 *
 * Its layer is a popup of its own, as [PantrixAnchoredOverlay]'s is. It comes up by itself, wherever its anchor is.
 *
 * When the window changes size [onWindowResized] is called: what was beside its anchor in one window is beside
 * something else in the next, and the caller puts the overlay away.
 *
 * @param onPressOutside called for a press outside the overlay while it is shown. The press is the app's as well.
 * @param onWindowResized called when the window has changed size, shown or not.
 * @param gap between the anchor and the overlay.
 * @param margin kept clear between the overlay and the edges of the window's safe area.
 * @param modifier applied to the overlay itself, inside the layer. Not to the anchor.
 * @param anchorModifier applied to the anchor's place, the box it is laid out in where this is called.
 * @param anchor what the overlay is placed beside, laid out as [PantrixAnchoredOverlay] lays its anchor out.
 */
@Composable
internal fun PantrixAnchoredLabel(
    visible: Boolean,
    onPressOutside: () -> Unit,
    onWindowResized: () -> Unit,
    side: PopoverSide,
    alignment: PopoverAlignment,
    gap: Dp,
    margin: Dp,
    modifier: Modifier = Modifier,
    anchorModifier: Modifier = Modifier,
    anchor: @Composable () -> Unit,
    content: @Composable () -> Unit
) {
    val window = LocalWindowInfo.current.containerSize
    val seen = remember { WindowSeen(window) }
    val currentOnWindowResized by rememberUpdatedState(onWindowResized)
    SideEffect {
        if (window != seen.size) {
            seen.size = window
            currentOnWindowResized()
        }
    }
    // A copy that is only measured never shows its label: the real one beside it does.
    val open = visible && !LocalMeasuredCopy.current
    val visibility = rememberVisibility(open)
    val place = remember { AnchorPlace() }
    val currentOnPressOutside by rememberUpdatedState(onPressOutside)
    val pressOutside = remember { { currentOnPressOutside() } }
    Box(modifier = anchorModifier.tellingItsPlaceTo(place), propagateMinConstraints = true) {
        anchor()
        if (open || visibility.currentState) {
            AnchoredLayer(
                visibility = visibility,
                placement = AnchoredPlacement(side, alignment, gap, margin),
                anchor = place,
                scroll = null,
                properties = anchoredPopupProperties(
                    shown = visibility.targetState,
                    dismissible = true,
                    interactive = false,
                    passesPresses = true
                ),
                onDismiss = pressOutside,
                modifier = modifier
            ) { framed ->
                Box(framed) { content() }
            }
        }
    }
}

/** The size of the window an overlay was last composed in. */
private class WindowSeen(var size: IntSize)

/**
 * Where an anchor stands on the screen, in the screen's pixels, and null until it has been placed. The anchor's box
 * tells it as it is placed and as it moves, and its overlay is placed against it.
 *
 * It is the screen's and not the window's: an overlay's layer is a window of its own, so the anchor of an overlay
 * opened inside another, a field's list in a popover, stands in a window the list is not placed in.
 */
@Stable
internal class AnchorPlace {
    var onScreen: IntRect? by mutableStateOf(null)

    /** Whether anything of the anchor is in view: false once what scrolls it has taken all of it past its edge. */
    var inView: Boolean by mutableStateOf(true)
}

/** Tells [place] where this stands on the screen, whenever that changes: its own bounds, uncut by what holds it. */
internal fun Modifier.tellingItsPlaceTo(place: AnchorPlace): Modifier = onGloballyPositioned { coordinates ->
    place.onScreen = IntRect(coordinates.onScreen(), coordinates.size)
    // An anchor of no size is never in view, and its overlay is beside it all the same.
    place.inView = coordinates.size == IntSize.Zero || !coordinates.boundsInWindow().isEmpty
}

/** Where this stands on the screen; in its window where no place on the screen is told. */
private fun LayoutCoordinates.onScreen(): IntOffset {
    val screen = positionOnScreen()
    return (if (screen.isSpecified) screen else positionInWindow()).round()
}

/**
 * Where an overlay's layer is composed: the place on the screen of what its popup is composed in, and the corner of
 * the window that is in.
 */
@Stable
private class LayerPlace {
    var onScreen: IntOffset? by mutableStateOf(null)
    var windowOnScreen: IntOffset by mutableStateOf(IntOffset.Zero)
}

/** Tells [place] where this, what a popup is composed in, and its window's corner are on the screen. */
private fun Modifier.tellingItsPlaceTo(place: LayerPlace): Modifier = onGloballyPositioned { coordinates ->
    val onScreen = coordinates.onScreen()
    place.onScreen = onScreen
    place.windowOnScreen = onScreen - coordinates.positionInWindow().round()
}

/**
 * The room an overlay is placed in, on the screen: given to what it holds, so that an overlay opened inside it is
 * placed in the same room. An overlay's layer is a window of its own, no larger than the overlay, and the list a field
 * in it opens belongs to the window around it. Null outside an overlay.
 */
private val LocalOverlayRoom: ProvidableCompositionLocal<IntRect?> = compositionLocalOf { null }

/**
 * Whether the overlay the content is in is kept above its anchor: what an overlay arranges itself by where it keeps
 * a part of itself next to the anchor, as a list keeps its search field next to its box.
 *
 * It is told of an overlay that is kept beside its anchor by the room there (`leastHeight`). It is false under the
 * anchor, over it, for an overlay that is placed by its size, and outside an overlay.
 */
internal val LocalOverlayIsAbove: ProvidableCompositionLocal<Boolean> = compositionLocalOf { false }

/** What an overlay that is kept beside its anchor remembers of itself for as long as it is shown. */
@Stable
private class KeptBeside {
    /** Where it was last: under its anchor or above it, and how tall it could be there. Null for neither side. */
    var last: Beside? = null

    /** Whether what its anchor stands in has shown that it scrolls no further up. */
    var scrolledOut: Boolean by mutableStateOf(false)
}

/** How a layer asks what its anchor stands in to scroll, and how tall its overlay is now, in pixels. */
private class RoomAsked(
    val of: NestedScrollDispatcher,
    val forHeight: Int
)

/** An anchor scrolls nothing itself, and takes nothing of what scrolls in it. */
private object NoScrollOfItsOwn : NestedScrollConnection

/**
 * Whether an overlay is on the screen or on its way there, and where its enter and its exit run.
 *
 * The enter is asked for here, while the overlay is being composed, and not from an effect a frame later. An
 * `AnimatedVisibility` whose target is still false composes nothing, so the popup's first layout would measure an
 * empty overlay and place it where one of no size goes: that first placement is a real window move, and the overlay
 * would be seen sliding from it into its place.
 */
@Composable
private fun rememberVisibility(visible: Boolean): MutableTransitionState<Boolean> {
    val visibility = remember { MutableTransitionState(false) }
    visibility.targetState = visible
    return visibility
}

/**
 * Where an overlay sits against its anchor, how far from it and from the window's edges, whether it is as wide as
 * the anchor, and the least height at which it is made shorter to be beside the anchor, if it is at all: one to
 * take a side as it opens, and one to stay on the side it has.
 */
private data class AnchoredPlacement(
    val side: PopoverSide,
    val alignment: PopoverAlignment,
    val gap: Dp,
    val margin: Dp,
    val asWideAsTheAnchor: Boolean = false,
    val leastToTakeASide: Dp? = null,
    val leastToStay: Dp? = null,
    val leastWidth: Dp = Dp.Unspecified,
    val tallest: Dp = Dp.Unspecified
) {
    /** The least heights in pixels, or null for an overlay that is placed by its size. */
    fun least(density: Density): LeastBeside? = leastToTakeASide?.let { toTakeASide ->
        with(density) { LeastBeside(toTakeASide.roundToPx(), (leastToStay ?: toTakeASide).roundToPx()) }
    }
}

/**
 * The overlay's layer, while it is shown or leaving: the popup, placed beside where [anchor] says the anchor stands,
 * in the room the window has, and in it the content, which is handed the modifier that makes it as large as that room
 * at the most, puts the component's own [modifier] on it and fades it in and out.
 */
@Composable
private fun AnchoredLayer(
    visibility: MutableTransitionState<Boolean>,
    placement: AnchoredPlacement,
    anchor: AnchorPlace,
    scroll: NestedScrollDispatcher?,
    properties: PopupProperties,
    onDismiss: () -> Unit,
    modifier: Modifier,
    content: @Composable (framed: Modifier) -> Unit
) {
    val layer = remember { LayerPlace() }
    val overlay = rememberOverlayWindow()
    val density = drawnDensity(overlay)
    // Read only while the overlay is shown: the keyboard's inset changes at every frame it moves, and an overlay that
    // is closed has no use for it. On the screen, as the anchor is; the room of the overlay this one is opened in
    // where there is one, which is kept to a frame and a half of a fold already.
    val ownRoom = windowRoom().translate(layer.windowOnScreen)
    val room = LocalOverlayRoom.current ?: ownRoom.keptTo(overlay, anchor.onScreen, layer.windowOnScreen)
    val gap = with(density) { placement.gap.roundToPx() }
    val margin = with(density) { placement.margin.roundToPx() }
    val tallest = with(density) { placement.tallest.takeOrElse { 0.dp }.roundToPx() }
    // An overlay that is kept beside its anchor has its side from the room there, and not from its size.
    val least = placement.least(density)
    var height by remember { mutableIntStateOf(0) }
    val beside = keptBeside(least, anchor, room, clear = gap + margin, asked = scroll?.let { RoomAsked(it, height) })
    val side = if (beside?.under == false) PopoverSide.Top else placement.side
    val keepsItsSide = least != null
    val provider = remember(side, placement.alignment, gap, margin, room, keepsItsSide, tallest, anchor, layer) {
        AnchoredPositionProvider(
            side = side,
            alignment = placement.alignment,
            gap = gap,
            margin = margin,
            room = room,
            keepsItsSide = keepsItsSide,
            tallest = tallest,
            anchor = { anchor.onScreen },
            layer = { layer.onScreen }
        )
    }
    val most = with(density) { mostIn(room, margin) }
    val inItsRoom = Modifier.inItsRoom(most, placement, anchor, beside, density)
    val tagsShown = LocalTestTagPolicy.current == TestTagPolicy.Stable
    // What the popup is composed in tells where the layer is: the popup's place is counted from it.
    Box(Modifier.tellingItsPlaceTo(layer)) {
        Popup(popupPositionProvider = provider, onDismissRequest = onDismiss, properties = properties) {
            AnimatedVisibility(
                visibleState = visibility,
                // The popup is a window of its own, out of reach of the mark the theme puts on the app's.
                modifier = Modifier.thenIf(condition = tagsShown) { pantrixAutomationRoot() },
                // Not AnimatedVisibility's own fade and scale: see [enterExitLayer].
                enter = EnterTransition.None,
                exit = ExitTransition.None
            ) {
                val (alpha, scale) = enterAndExit()
                CompositionLocalProvider(
                    LocalOverlayIsAbove provides (beside?.under == false),
                    LocalOverlayRoom provides room,
                    LocalDensity provides density,
                    LocalOverlayScale provides overlay.scale,
                    // What it holds is told of the window it is shown over: a frame's, and never a pane's room.
                    LocalPantrixWindow provides overlay.window
                ) {
                    content(
                        inItsRoom
                            .then(modifier)
                            .onSizeChanged { height = it.height }
                            .enterExitLayer(alpha, scale)
                    )
                }
            }
        }
    }
}

/**
 * The density an overlay is drawn by: opened in a frame drawn smaller, it is drawn as much smaller, as what the frame
 * holds is. By its density, so that its places stay the screen's pixels; not a second time where the overlay it is
 * opened in has done that.
 */
@Composable
private fun drawnDensity(overlay: OverlayWindow): Density {
    val outer = LocalDensity.current
    val scale = overlay.scale / LocalOverlayScale.current
    return remember(outer, scale) { outer.drawnAt(scale) }
}

/** How opaque and how large the overlay is as it enters and leaves: the fade and the scale of [enterExitLayer]. */
@Composable
private fun AnimatedVisibilityScope.enterAndExit(): Pair<State<Float>, State<Float>> {
    val motion = PantrixTheme.motion
    val alpha = transition.animateFloat(
        transitionSpec = { tween(motion.fadeMillis(targetState), easing = motion.standardEasing.curve) },
        label = "AnchoredOverlayAlpha"
    ) { state -> if (state == EnterExitState.Visible) 1f else 0f }
    val scale = transition.animateFloat(
        transitionSpec = { tween(motion.duration(motion.normal), easing = motion.standardEasing.curve) },
        label = "AnchoredOverlayScale"
    ) { state -> if (state == EnterExitState.PreEnter) ENTER_INITIAL_SCALE else 1f }
    return alpha to scale
}

/**
 * Where an overlay that is kept beside its anchor is, by the room there: the side, and the height it has on it. Null
 * for an overlay that is placed by its size, which has no [least] height, and for one with too little room on both
 * sides of its anchor.
 *
 * Its side is kept while it is shown ([roomBeside]). What it was on is remembered once a composition is done, so that
 * one thrown away decides nothing.
 *
 * Under its anchor, an overlay that the room has come to be too short for, as the keyboard took it, first asks what
 * the anchor stands in to scroll the anchor up by what is missing, and no further than the anchor stays in the room.
 * A page that scrolls makes the room, and the overlay stays as it is. Until the page has answered the overlay is left
 * where it was, so that the frame between does not send it to the other side; where the page scrolls no further, or
 * nothing scrolls at all, the overlay gets shorter and in the end changes sides, as [roomBeside] says.
 *
 * @param asked how to ask for that scroll, and how tall the overlay is now. Null for an overlay that asks for none.
 */
@Composable
private fun keptBeside(
    least: LeastBeside?,
    anchor: AnchorPlace,
    room: IntRect,
    clear: Int,
    asked: RoomAsked?
): Beside? {
    val kept = remember { KeptBeside() }
    val stands = anchor.onScreen
    if (least == null || stands == null) return null
    val last = kept.last
    // How much taller the overlay is than the room under its anchor, and how far up the anchor can go.
    val under = room.bottom - stands.bottom - clear
    val short = if (asked != null && last?.under == true) asked.forHeight - under else 0
    val up = minOf(short, stands.top - room.top - clear)
    val asks = asked != null && up > 0 && !kept.scrolledOut
    val beside = if (asks) last else roomBeside(stands, room, clear, least, last?.under)
    SideEffect {
        kept.last = beside
        if (asked != null && asks) {
            // A finger that moved up by as much: what the anchor stands in scrolls it up, as far as it scrolls.
            val wanted = Offset(x = 0f, y = -up.toFloat())
            val given = asked.of.dispatchPostScroll(Offset.Zero, wanted, NestedScrollSource.SideEffect)
            if (-given.y < up - HALF_A_PIXEL) kept.scrolledOut = true
        }
    }
    return beside
}

/** A dismissal that stays one lambda and calls the latest [onDismissRequest]: the layer keeps what it was given. */
@Composable
private fun rememberDismissal(onDismissRequest: () -> Unit): () -> Unit {
    val current by rememberUpdatedState(onDismissRequest)
    return remember { { current() } }
}

/**
 * Makes an overlay no larger than [most], which is what its window has room for; exactly as wide as its anchor where
 * its [placement] is as wide as the anchor, or its least width where that is more; and no taller than the room it is
 * kept in [beside] its anchor, where it is kept in one: what it holds scrolls there.
 */
@Composable
private fun Modifier.inItsRoom(
    most: DpSize,
    placement: AnchoredPlacement,
    anchor: AnchorPlace,
    beside: Beside?,
    density: Density
): Modifier {
    // Read as a width alone: where the anchor stands changes at every frame of a scroll, and its width almost never.
    val anchorWidth by remember(anchor) { derivedStateOf { anchor.onScreen?.width } }
    val theAnchorsWidth = anchorWidth.takeIf { placement.asWideAsTheAnchor }?.let { width ->
        val asWide = with(density) { width.toDp() }
        Modifier.width(if (placement.leastWidth.isSpecified) maxOf(asWide, placement.leastWidth) else asWide)
    }
    val theHeightBeside = beside?.let { Modifier.heightIn(max = with(density) { it.height.toDp() }) }
    return sizeIn(maxWidth = most.width, maxHeight = most.height)
        .then(theHeightBeside ?: Modifier)
        .then(theAnchorsWidth ?: Modifier)
}

/**
 * The content in its layer: where Escape is heard, where the keyboard's focus goes while the overlay is shown, and
 * what a screen reader is told of it.
 */
@Composable
private fun OverlayContent(
    shown: Boolean,
    dismissible: Boolean,
    paneTitle: String?,
    onDismiss: () -> Unit,
    modifier: Modifier,
    content: @Composable (scroll: ScrollState) -> Unit
) {
    val focus = remember { FocusRequester() }
    // An overlay that holds nothing to focus takes the focus itself, and only then: with a control inside, that
    // control is where a keyboard starts, and the overlay is no stop of its own.
    var holdsTheFocus by remember { mutableStateOf(false) }
    var hasTheFocus by remember { mutableStateOf(false) }
    var theFocusIsInside by remember { mutableStateOf(false) }
    val scroll = rememberScrollState()
    val step = with(LocalDensity.current) { KeyScrollStep.toPx() }
    Box(
        modifier = modifier
            // The overlay has the keyboard, and a key pressed in it reaches nothing of the app under it: Escape is
            // heard here for a tooltip that is up in the overlay, before the overlay takes the key for itself. The
            // popup's window takes Escape before its content is asked, and closes with the tooltip in it.
            .pantrixTransientsRoot()
            .onKeyEvent { event ->
                if (dismissible && event.isEscapeDown()) {
                    onDismiss()
                    true
                } else {
                    // With the focus on a control inside, the arrows are that control's, and Compose scrolls a page
                    // for it. The overlay scrolls what it holds only where it holds the focus itself.
                    hasTheFocus && scroll.scrollByKey(event, step)
                }
            }
            .focusRequester(focus)
            .onFocusChanged {
                hasTheFocus = it.isFocused
                theFocusIsInside = it.hasFocus
            }
            .focusProperties { canFocus = holdsTheFocus }
            .focusTarget()
            .semantics {
                if (paneTitle != null) this.paneTitle = paneTitle
                // Where the overlay is what holds the focus, it says so, as a control does.
                if (holdsTheFocus) focused = hasTheFocus
                // No scrim stands around an anchored overlay for a screen reader to press: it closes it from here.
                if (dismissible) {
                    dismiss {
                        onDismiss()
                        true
                    }
                }
            }
    ) {
        content(scroll)
    }
    // Whenever the keyboard is in use and the overlay is shown: as it opens, as it opens again before it has faded
    // away, and as the keyboard comes into use after a touch or a click opened it.
    val keyboard = LocalInputModeManager.current.inputMode == InputMode.Keyboard
    LaunchedEffect(shown, keyboard) {
        if (shown && keyboard) {
            // One frame first: which control comes first is decided once the layer has laid its content out, and a
            // Tab that brought the keyboard in has moved the focus by then.
            withFrameNanos {}
            if (!theFocusIsInside && !focus.requestFocus(FocusDirection.Enter)) {
                holdsTheFocus = true
                focus.requestFocus(FocusDirection.Enter)
            }
        }
    }
}

/**
 * This room, the window's on the screen, kept to the frame [overlay] says the overlay is opened in, and to the half of
 * a fold [anchor] mostly stands in: an anchored overlay never lies across a fold. [windowOnScreen] is where the app's
 * window is on the screen, which the frame and the folds are placed in. A frame scrolled out of the room leaves the
 * room as it is, and so does an anchor that has not told its place yet.
 */
private fun IntRect.keptTo(
    overlay: OverlayWindow,
    anchor: IntRect?,
    windowOnScreen: IntOffset
): IntRect {
    val shift = windowOnScreen.toOffset()
    val whole = toRect()
    val framed = overlay.frame?.translate(shift)?.intersect(whole)?.takeUnless { it.isEmpty } ?: whole
    val folds = overlay.folds.map { it.movedBy(shift) }
    val half = anchor?.let { foldHalvesOf(framed, folds)?.holdingMostOf(it.toRect()) }
    return if (half == null && framed === whole) this else (half ?: framed).inward()
}

/** Where in the window an overlay may be, in the window's pixels: what no system bar, cutout or keyboard covers. */
@Composable
private fun windowRoom(): IntRect {
    val window = LocalWindowInfo.current.containerSize
    val insets = WindowInsets.safeDrawing
    val density = LocalDensity.current
    val direction = LocalLayoutDirection.current
    return IntRect(
        left = insets.getLeft(density, direction),
        top = insets.getTop(density),
        right = window.width - insets.getRight(density, direction),
        bottom = window.height - insets.getBottom(density)
    )
}

/**
 * The largest an overlay may be: [room] less the [margin] at each edge, both in pixels. One wider or taller than that
 * could not keep its margin wherever it was placed; what it holds wraps or scrolls instead.
 */
private fun Density.mostIn(
    room: IntRect,
    margin: Int
): DpSize = DpSize(
    width = (room.width - 2 * margin).coerceAtLeast(0).toDp(),
    height = (room.height - 2 * margin).coerceAtLeast(0).toDp()
)

private fun KeyEvent.isEscapeDown(): Boolean = type == KeyEventType.KeyDown && key == Key.Escape

/** How long the overlay fades towards [target]: in over the normal duration, and out over the fast one. */
private fun PantrixMotion.fadeMillis(target: EnterExitState): Int =
    duration(if (target == EnterExitState.Visible) normal else fast)

/**
 * Fades and scales the overlay on a layer [ShadowRoom] larger than the overlay on every side.
 *
 * Less than opaque, a layer is drawn through an offscreen buffer its own size, and a shadow cast inside it is cut to
 * that buffer. On a layer only the overlay's size the shadow, which falls outside the overlay, would be cut away for
 * the whole enter: none below, grey square corners, and all of it at once on the frame the fade ends. Recorded with
 * room around the overlay, the buffer holds the shadow as well, and the two fade together.
 *
 * Only the drawing is larger. The overlay's size, and where a press lands, stay its own: a padding around the content
 * would have moved the overlay off its anchor, and taken presses meant for the app beside it.
 */
private fun Modifier.enterExitLayer(
    alpha: State<Float>,
    scale: State<Float>
): Modifier = drawWithCache {
    val room = ShadowRoom.roundToPx()
    val layer = obtainGraphicsLayer()
    val recorded = IntSize(ceil(size.width).toInt() + 2 * room, ceil(size.height).toInt() + 2 * room)
    onDrawWithContent {
        layer.record(size = recorded) {
            translate(left = room.toFloat(), top = room.toFloat()) { this@onDrawWithContent.drawContent() }
        }
        layer.topLeft = IntOffset(-room, -room)
        layer.alpha = alpha.value
        layer.scaleX = scale.value
        layer.scaleY = scale.value
        drawLayer(layer)
    }
}

/**
 * `PopupProperties` for an anchored overlay.
 *
 * An [interactive] one takes the keyboard and the first press outside it while it is [shown], and neither once it has
 * been told to close; one that [passesPresses] takes the keyboard alone, and a press outside it is told to it and goes
 * on to the app. One that is not interactive takes neither at any time: a press outside it is told to it and is the
 * app's all the same.
 *
 * The popup is a window of its own, which is what gives it the back button. Its place is counted from the top of the
 * app's window, under the status bar, and the overlay is kept clear of the bars by the room it is placed in. A window
 * that takes the keyboard keeps a touch outside it from the app's unless it is not touch modal: then the app's window
 * has the touch, and the popup hears of it as a touch outside.
 */
internal fun anchoredPopupProperties(
    shown: Boolean,
    dismissible: Boolean,
    interactive: Boolean,
    passesPresses: Boolean
): PopupProperties = if (passesPresses && interactive && shown) {
    PopupProperties(
        flags = WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
        dismissOnBackPress = dismissible,
        dismissOnClickOutside = dismissible
    )
} else {
    PopupProperties(
        focusable = interactive && shown,
        dismissOnBackPress = interactive && dismissible,
        dismissOnClickOutside = shown && dismissible
    )
}

/**
 * The room kept around an overlay while it fades. Overlays float up to 8dp, and at 8dp a shadow reaches about 14dp
 * past the surface.
 */
private val ShadowRoom = 24.dp

/** A scroll that came this short of what was asked did not come short: positions are whole pixels. */
private const val HALF_A_PIXEL = 0.5f

/** How large an overlay starts its enter. */
private const val ENTER_INITIAL_SCALE = 0.96f

/** How far an arrow key scrolls what an overlay holds: two lines of text, as an arrow moves a page in a browser. */
private val KeyScrollStep = 40.dp
