package com.pantrixui.android.components.overlay.modal

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.util.fastFirstOrNull
import com.pantrixui.android.components.common.LocalMeasuredCopy
import com.pantrixui.android.components.overlay.common.foldHalvesOf
import com.pantrixui.android.components.overlay.common.inward
import com.pantrixui.android.foundation.a11y.PantrixModalLayer
import com.pantrixui.android.foundation.adaptive.OverlayWindow
import com.pantrixui.android.foundation.adaptive.rememberOverlayWindow
import com.pantrixui.android.foundation.overlay.pantrixTransientsRoot
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.testing.LocalTestTagPolicy
import com.pantrixui.android.foundation.testing.TestTagPolicy
import com.pantrixui.android.foundation.testing.pantrixAutomationRoot
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.milliseconds

/** What asked a modal to close, for the component's analytics. */
internal enum class ModalDismissal {
    /** A click on the scrim, or the scrim's action for a screen reader. */
    Scrim,

    /** Back, Escape, or the back gesture. */
    Back
}

/**
 * The shell every modal overlay shares: a scrim and the content over the whole window, entering and leaving with the
 * theme's motion. The content sits where [placement] puts it: in the middle of the window's safe area, as a dialog
 * does, or along an edge, as a sheet does.
 *
 * **A fold.** Where a fold divides the window in two, held half open or between two screens, the content keeps to one
 * half and never lies across it ([partOf]): a dialog in the half it was opened from, a sheet along the bottom in the
 * lower half of a foldable on a table, a side sheet in the end half of one held like a book. The scrim covers both.
 * Where it was opened from is asked as it opens ([OverlayWindow.openedFrom]), and it stays in that half until it has
 * closed.
 *
 * **A frame.** Opened inside a [com.pantrixui.android.foundation.adaptive.PantrixWindowFrame], a picture of a window
 * drawn in the app's, the modal takes the frame for its window: the scrim covers the frame, the content is placed in it
 * and by its fold, and is drawn as much smaller as the frame is. It reaches none of the window's bars there. A press
 * outside the frame is a press on the scrim.
 *
 * The modal never hides itself. Back, Escape and a click on the scrim call [onDismissRequest], and the caller sets
 * [visible] to false. Once the exit has finished nothing is composed any more: no window, no layer, no semantics.
 *
 * **Close it to see it leave.** Because nothing is composed once it has closed, leaving the modal in the tree with
 * `visible = false` costs nothing, and it leaves with its motion. An *open* one that is taken out of the composition
 * instead, as a layout that swaps its content when its room changes does, is gone without one, and that is all: its
 * window ([ModalWindow]) is a window of its own, and closes with it.
 *
 * The enter starts one frame after the window has drawn for the first time. Opening a window takes its first frames:
 * an enter started with the composition can be over before the modal is first on screen, and the modal appears at
 * once.
 *
 * Focus follows the WAI-ARIA dialog pattern. A modal opened in keyboard input mode moves focus to the content's first
 * control, so Escape works at once; Tab then cycles within the content and never reaches the app. In touch input mode
 * focus stays where it was, because focus on a text field would raise the software keyboard. Once the modal has
 * closed, focus is back where it was. It never left: what the app had focused stays focused under the modal, and
 * shows no focus ring there until the modal is gone.
 *
 * Escape is handled here, from any focused control in the content, and not left to the window: a window that turns
 * Escape into back does it for the keys it hears, and a test's window turns none.
 *
 * @param scrimColor drawn over the app while the modal is shown, fading with the content.
 * @param placement where the content sits, and so how it enters and leaves.
 * @param margin kept clear between the content and the window's safe area, per side. It is part of the scrim: a click
 *   in it, right beside the content, asks to dismiss like a click anywhere else outside it.
 * @param dismissOnScrimClick whether a click on the scrim asks to dismiss. The scrim is then also a single "Close"
 *   action for a screen reader, read after the content; otherwise it is hidden from one.
 * @param dismissOnBack whether back and Escape ask to dismiss.
 * @param paneTitle what a screen reader announces when the modal appears.
 * @param pointer told how fast a pointer in the window was moving as it lifted, for content that follows the finger.
 * @param modifier applied to the content itself, inside its margin. A component puts its caller's modifier and its
 *   test tag here: the tagged node is the component as it is drawn, with the modal's name, and a press anywhere on it
 *   is a press on the component. The margin around it is scrim, and no part of it.
 * @param frameModifier applied to the box that holds the content and its margin: where a sheet is placed as a drag
 *   moves it, its strip of scrim with it.
 */
@Composable
internal fun ModalHost(
    visible: Boolean,
    onDismissRequest: (ModalDismissal) -> Unit,
    scrimColor: Color,
    placement: ModalPlacement,
    margin: PaddingValues,
    dismissOnScrimClick: Boolean,
    dismissOnBack: Boolean,
    paneTitle: String?,
    modifier: Modifier = Modifier,
    frameModifier: Modifier = Modifier,
    pointer: ModalPointer = remember { ModalPointer() },
    content: @Composable () -> Unit
) {
    // A copy that is only measured never opens: the real one beside it does.
    val open = visible && !LocalMeasuredCopy.current
    val transition = remember { MutableTransitionState(false) }
    // Hiding starts the exit at once; showing waits for the window's first frame, below.
    if (!open) transition.targetState = false
    if (!open && !transition.currentState && transition.isIdle) return

    val currentOnDismissRequest by rememberUpdatedState(onDismissRequest)
    val dismissByScrim = remember { { currentOnDismissRequest(ModalDismissal.Scrim) } }
    val dismissByBack = remember { { currentOnDismissRequest(ModalDismissal.Back) } }
    val overlay = rememberOverlayWindow()
    // Asked once, as it opens: the half of a fold it was opened from is where it stays until it has closed.
    val openedFrom = remember { overlay.openedFrom() }
    // Over a frame the scrim does not reach the window's bars, and their icons are the app's.
    val barScrim = if (overlay.frame == null) scrimColor else Color.Transparent
    // What the app shows under the modal is under it from here on: it draws no focus ring until the modal is gone.
    PantrixModalLayer {
        ModalWindow(onBack = dismissByBack.takeIf { dismissOnBack }, scrimColor = barScrim) {
            val firstDraw = remember { CompletableDeferred<Unit>() }
            LaunchedEffect(open) {
                if (open) {
                    // A window that never draws still shows the modal, once the timeout has passed.
                    withTimeoutOrNull(FIRST_DRAW_TIMEOUT_MILLIS.milliseconds) { firstDraw.await() }
                    withFrameNanos {}
                    transition.targetState = true
                }
            }
            val tagsShown = LocalTestTagPolicy.current == TestTagPolicy.Stable
            Box(
                modifier = Modifier
                    .fillingTheWindow(LocalWindowInfo.current.containerSize)
                    .thenIf(condition = tagsShown) { pantrixAutomationRoot() }
                    // The modal has the keyboard, and a key pressed in it reaches nothing of the app under it:
                    // Escape is heard here for a tooltip that is up in the modal, before the modal takes the key.
                    .pantrixTransientsRoot()
                    .drawBehind { firstDraw.complete(Unit) }
                    // It takes nothing, and stands still under every press in the window. Compose leaves out a move
                    // that no part of the press sees as a change of place, and a sheet that follows the finger sees
                    // none: where a touch moves in whole pixels, every other move would be left out and the sheet
                    // would follow at half the finger's speed. This part always sees the finger move, and so it is
                    // also where the finger's speed is measured.
                    .pointerInput(pointer) { trackReleaseVelocity(pointer) }
            ) {
                AnimatedVisibility(
                    visibleState = transition,
                    enter = EnterTransition.None,
                    exit = ExitTransition.None
                ) {
                    ScrimAndContent(
                        overlay = overlay,
                        openedFrom = openedFrom,
                        scrimColor = scrimColor,
                        placement = placement,
                        margin = margin,
                        paneTitle = paneTitle,
                        onScrimClick = dismissByScrim.takeIf { dismissOnScrimClick },
                        onEscape = dismissByBack.takeIf { dismissOnBack },
                        modifier = modifier,
                        frameModifier = frameModifier,
                        content = content
                    )
                }
            }
        }
    }
}

/**
 * What the window holds: the scrim over the room [overlay] tells, the window or a frame, and the content where
 * [placement] puts it in the part of the room it keeps to, the two entering and leaving together.
 *
 * The content keeps clear of the insets along the edges of the window its part reaches, and is clear of the others.
 * What it holds hears which those are ([LocalModalReach]): a sheet lies under the status bar only where it reaches
 * the top.
 */
@Composable
private fun AnimatedVisibilityScope.ScrimAndContent(
    overlay: OverlayWindow,
    openedFrom: Offset?,
    scrimColor: Color,
    placement: ModalPlacement,
    margin: PaddingValues,
    paneTitle: String?,
    onScrimClick: (() -> Unit)?,
    onEscape: (() -> Unit)?,
    modifier: Modifier,
    frameModifier: Modifier,
    content: @Composable () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    val inputModeManager = LocalInputModeManager.current
    // The modal's window lies where the app's does, as large: a dialog fills it.
    val layer = LocalWindowInfo.current.containerSize.toSize()
    val frame = overlay.frame
    val room = frame ?: Rect(Offset.Zero, layer)
    val halves = foldHalvesOf(room, overlay.folds)
    val part = placement.partOf(room, halves, openedFrom, LocalLayoutDirection.current)
    val reach = reachOf(part, layer, inFrame = frame != null)
    // A side sheet in its half of a book is that half: the half beside it is all scrim, and no strip is kept.
    val sideSheet = placement == ModalPlacement.End || placement == ModalPlacement.Start
    val fillsThePart = sideSheet && halves?.upright == true
    // Along the edges the part does not reach the content is clear of the insets already.
    val clearAlready = reach.sidesNotReached?.let { Modifier.consumeWindowInsets(WindowInsets.safeDrawing.only(it)) }
    Box(Modifier.fillMaxSize().semantics { isTraversalGroup = true }) {
        Scrim(
            color = scrimColor,
            onDismiss = onScrimClick,
            drawnOver = frame,
            modifier = Modifier.animateEnterExit(enter = placement.scrimEnter(), exit = placement.scrimExit())
        )
        ModalRoomFrame(overlay = overlay, room = room) {
            Box(
                modifier = Modifier
                    .placedAt(part.translate(-room.topLeft).inward())
                    .then(clearAlready ?: Modifier)
                    .windowInsetsPadding(placement.insets),
                contentAlignment = placement.alignment
            ) {
                CompositionLocalProvider(LocalModalReach provides reach) {
                    ModalContent(
                        placement = placement,
                        margin = if (fillsThePart) PaddingValues() else margin,
                        fillsThePart = fillsThePart,
                        paneTitle = paneTitle,
                        onEscape = onEscape,
                        focusRequester = focusRequester,
                        modifier = modifier,
                        frameModifier = frameModifier,
                        content = content
                    )
                }
            }
        }
    }
    LaunchedEffect(Unit) {
        // One frame first: which control comes first is decided from where the controls are placed, and the window
        // lays its content out after composing it.
        withFrameNanos {}
        if (inputModeManager.inputMode == InputMode.Keyboard) {
            focusRequester.requestFocus(FocusDirection.Enter)
        }
    }
}

/**
 * The content in its frame and margin, entering and leaving where [placement] says, and where Escape is heard. Where
 * it [fillsThePart] it is as large as the part of the window it keeps to, whatever size it would take.
 */
@Composable
private fun AnimatedVisibilityScope.ModalContent(
    placement: ModalPlacement,
    margin: PaddingValues,
    fillsThePart: Boolean,
    paneTitle: String?,
    onEscape: (() -> Unit)?,
    focusRequester: FocusRequester,
    modifier: Modifier,
    frameModifier: Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .thenIf(condition = fillsThePart) { fillMaxSize() }
            .animateEnterExit(enter = placement.enter(), exit = placement.exit())
            .then(frameModifier)
            .padding(margin)
            // Inside the margin: what the component tags is as large as the component is drawn.
            .then(modifier)
            // A press on the content belongs to the content: it must not reach the scrim. This sits inside
            // the margin, so a press right beside the content still does.
            .pointerInput(Unit) {}
            .onKeyEvent { event ->
                if (onEscape != null && event.isEscapeDown()) {
                    onEscape()
                    true
                } else {
                    false
                }
            }
            .focusRequester(focusRequester)
            .focusGroup()
            .semantics { if (paneTitle != null) this.paneTitle = paneTitle },
        propagateMinConstraints = fillsThePart
    ) {
        content()
    }
}

/**
 * The dimming over the app. Where a click on it dismisses, it is one action for a screen reader too, called by the
 * theme's word for closing; where it does not, it is a fill and nothing more, which a screen reader passes over.
 *
 * It takes every press in the window, and dims all of it, or only [drawnOver] where that is given: the frame a modal
 * was opened in, over which it is shown.
 */
@Composable
private fun Scrim(
    color: Color,
    onDismiss: (() -> Unit)?,
    drawnOver: Rect?,
    modifier: Modifier
) {
    val close = PantrixTheme.strings.close
    val interaction = if (onDismiss == null) {
        Modifier
    } else {
        Modifier
            .pointerInput(onDismiss) { detectTapGestures { onDismiss() } }
            .semantics {
                contentDescription = close
                // After the content: a screen reader reaches the way out once it has read the modal.
                traversalIndex = 1f
                onClick {
                    onDismiss()
                    true
                }
            }
    }
    val fill = if (drawnOver == null) {
        Modifier.background(color)
    } else {
        Modifier.drawBehind { drawRect(color = color, topLeft = drawnOver.topLeft, size = drawnOver.size) }
    }
    Box(modifier.fillMaxSize().then(fill).then(interaction))
}

private fun KeyEvent.isEscapeDown(): Boolean = type == KeyEventType.KeyDown && key == Key.Escape

/**
 * How fast the pointer in a modal's window was moving as it lifted, in pixels a second: what content that follows the
 * finger settles by.
 *
 * It is read off the window, which stands still. A sheet that follows the finger does not see the finger move under
 * it, and what it measured of the finger's speed would not be the speed the finger lifted at.
 */
@Stable
internal class ModalPointer {
    /** Zero from the moment a pointer goes down until it lifts, and after a press that was cancelled. */
    var releaseVelocity: Velocity = Velocity.Zero
        private set

    internal fun pressed() {
        releaseVelocity = Velocity.Zero
    }

    internal fun released(velocity: Velocity) {
        releaseVelocity = velocity
    }
}

/**
 * Follows the first pointer of each press through the window and tells [pointer] its speed as it lifts. It looks
 * before the content does and takes nothing, so the content has the speed by the time it hears of the lift.
 */
private suspend fun PointerInputScope.trackReleaseVelocity(pointer: ModalPointer) = awaitEachGesture {
    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
    val tracker = VelocityTracker()
    pointer.pressed()
    tracker.addPointerInputChange(down)
    var lifted = false
    while (!lifted) {
        // A press that is taken away has no lift, and no speed.
        val change = awaitPointerEvent(PointerEventPass.Initial).changes.fastFirstOrNull { it.id == down.id } ?: break
        tracker.addPointerInputChange(change)
        lifted = change.changedToUpIgnoreConsumed()
    }
    if (lifted) pointer.released(tracker.calculateVelocity())
}

/** How long the enter waits for the window's first frame before it starts anyway. */
private const val FIRST_DRAW_TIMEOUT_MILLIS = 500L
