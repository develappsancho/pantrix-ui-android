package com.pantrixui.android.components.container.common

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.overlay.sheet.SheetColors
import com.pantrixui.android.components.overlay.sheet.SheetDismissDistance
import com.pantrixui.android.components.overlay.sheet.SheetDismissVelocity
import com.pantrixui.android.components.overlay.sheet.SheetEdge
import com.pantrixui.android.components.overlay.sheet.SheetHeader
import com.pantrixui.android.components.overlay.sheet.SheetStyle
import com.pantrixui.android.components.overlay.sheet.orTheme
import com.pantrixui.android.components.overlay.sheet.withSquareBottom
import com.pantrixui.android.components.overlay.sheet.withSquareEnd
import com.pantrixui.android.components.overlay.sheet.withSquareStart
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.foundation.token.style.toShape
import kotlinx.coroutines.flow.first
import kotlin.math.roundToInt

/**
 * Where a keyboard's focus is as a scaffold's sheet opens and closes over its panes, and where it is moved: into the
 * sheet as it opens over a pane that had it, and back into a pane as it closes with the focus inside.
 */
internal interface SheetFocus {
    /** Whether the focus is in a pane the sheet opens over. */
    val inPanes: Boolean

    /** Whether the focus is in the sheet. */
    val inSheet: Boolean

    /** Moves the focus into the sheet. */
    fun intoSheet()

    /** Moves the focus back into the pane it goes back to as the sheet closes. */
    fun backToPanes()
}

/**
 * A sheet a scaffold draws in its own room, over its panes: how far it has come in from its edge, as a share of its
 * size along the way it moves, 0 closed and 1 open, less what a drag of its handle has [pull]ed it back. With it, the
 * item it was last shown for, which it still holds as it closes.
 */
@Stable
internal class ScaffoldSheet {
    val offset = Animatable(0f)

    /** The item the sheet was last shown for, where a scaffold shows one for each item. */
    var key: String? = null

    private var target by mutableStateOf(false)

    /** Whether the sheet's content is composed: while it is open, and while it slides away. */
    val isComposed: Boolean by derivedStateOf { target || offset.value > 0f }

    /** Whether the sheet's pane has been placed since it was composed: until then it takes no focus. */
    var isPlaced: Boolean by mutableStateOf(false)

    /** How far a drag of the handle has pulled the sheet back towards its edge, as a share of its size. */
    var pull: Float by mutableFloatStateOf(0f)

    /** How much of the sheet is in view: where it slid to, less what a drag pulled back. */
    val shown: Float get() = (offset.value - pull).coerceIn(0f, 1f)

    /**
     * Answers whether the sheet is to be [open]: in the sheet it slides in or away, and the [focus] a keyboard had in
     * the panes moves into it, and back out as it closes. Where it is not [inSheet] it is there at once.
     */
    suspend fun answer(
        open: Boolean,
        inSheet: Boolean,
        motion: PantrixMotion,
        focus: SheetFocus
    ) {
        target = open
        if (!inSheet) {
            pull = 0f
            offset.snapTo(if (open) 1f else 0f)
            return
        }
        val comesIn = open && focus.inPanes
        val goesBack = !open && focus.inSheet
        // A sheet let go past where it closes slides on from where the drag left it.
        if (pull > 0f) {
            offset.snapTo(shown)
            pull = 0f
        }
        val curve = if (open) motion.emphasizedEasing.curve else motion.standardEasing.curve
        offset.animateTo(if (open) 1f else 0f, tween(motion.duration(motion.normal), easing = curve))
        // Closed, the pane is no longer placed, though a scaffold may keep it composed: the next opening waits again.
        if (!open) isPlaced = false
        if (comesIn) {
            // With no motion the sheet has opened before its pane was first placed.
            snapshotFlow { isPlaced }.first { it }
            focus.intoSheet()
        }
        if (goesBack) focus.backToPanes()
    }

    /**
     * A drag of the handle let go: past [far], or flung faster than [fast] towards the edge, the sheet closes by
     * [onClose]; otherwise it settles back to open. [pulledBy] is how far it was pulled, in pixels, and [velocity]
     * how fast, towards the edge being positive.
     */
    suspend fun release(
        pulledBy: Float,
        velocity: Float,
        far: Float,
        fast: Float,
        motion: PantrixMotion,
        onClose: () -> Unit
    ) {
        if (pulledBy > far || velocity > fast) {
            onClose()
        } else {
            animate(pull, 0f, animationSpec = tween(motion.duration(motion.normal))) { value, _ -> pull = value }
        }
    }
}

/**
 * A [ScaffoldSheet] remembered, answering whether it is to be [open] while its pane is [inSheet], for the item
 * [shown] where there is one.
 */
@Composable
internal fun rememberScaffoldSheet(
    open: Boolean,
    shown: String?,
    inSheet: Boolean,
    focus: SheetFocus
): ScaffoldSheet {
    val sheet = remember { ScaffoldSheet() }
    if (shown != null) sheet.key = shown
    val motion = PantrixTheme.motion
    LaunchedEffect(sheet, open, inSheet) { sheet.answer(open, inSheet, motion, focus) }
    return sheet
}

/** Where a scaffold's sheet lies over its panes: along which [edge], and the [margin] of scrim it leaves. */
internal class SheetRoom(
    val sheet: ScaffoldSheet,
    val edge: SheetEdge,
    val margin: Dp
)

/**
 * Measures a scaffold's sheet over its panes and returns how it is placed: the [scrim] as large as the room, and the
 * sheet's [pane] along its edge, in from it as far as the sheet is shown. Along the end edge the pane is [sideWidth]
 * wide and no wider than leaves the margin of scrim at the start, and along the start edge the same at the other
 * side; along the bottom edge it is as wide as the room and as tall as leaves the margin at the top.
 */
internal fun MeasureScope.sheetOver(
    room: SheetRoom,
    scrim: List<Measurable>,
    pane: List<Measurable>,
    width: Int,
    height: Int,
    sideWidth: Dp
): Placeable.PlacementScope.() -> Unit {
    val margin = room.margin.roundToPx()
    val bottom = room.edge == SheetEdge.Bottom
    val wide = if (bottom) width else sideWidth.roundToPx().coerceAtMost(width - margin).coerceAtLeast(0)
    val tall = if (bottom) (height - margin).coerceAtLeast(0) else height
    val scrims = scrim.map { it.measure(Constraints.fixed(width, height)) }
    val panes = pane.map { it.measure(Constraints.fixed(wide, tall)) }
    return {
        val shown = room.sheet.shown
        if (shown > 0f) {
            scrims.forEach { it.place(0, 0, zIndex = SCRIM_LAYER) }
            panes.forEach {
                when (room.edge) {
                    SheetEdge.Bottom -> it.place(0, height - (tall * shown).roundToInt(), zIndex = SHEET_LAYER)
                    SheetEdge.Start -> it.placeRelative((wide * shown).roundToInt() - wide, 0, zIndex = SHEET_LAYER)
                    else -> it.placeRelative(width - (wide * shown).roundToInt(), 0, zIndex = SHEET_LAYER)
                }
            }
        }
    }
}

/**
 * A pane that is beside a scaffold's others or in its sheet over them, [inSheet]: then the sheet's surface along its
 * [edge], under its [title] and close button, and along the bottom edge with a handle a drag pulls it closed by. Both
 * are one composition, the content in one place in it, so that what the content remembers is kept as it moves from
 * one to the other. In the sheet a keyboard's focus comes in at its header and stays inside while the sheet is
 * open, [trap]. [modifier] is the pane's, in either place.
 */
@Composable
internal fun SheetPane(
    inSheet: Boolean,
    edge: SheetEdge,
    title: String?,
    style: SheetStyle,
    sheet: ScaffoldSheet,
    tag: String?,
    closeTag: String?,
    requester: FocusRequester,
    onFocus: (Boolean) -> Unit,
    trap: Boolean,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val colors = (null as SheetColors?).orTheme()
    val around = LocalPantrixContentColor.current
    val bottom = edge == SheetEdge.Bottom
    DisposableEffect(sheet) { onDispose { sheet.isPlaced = false } }
    val tall = remember { mutableFloatStateOf(0f) }
    val header = remember { FocusRequester() }
    val shape = style.shape.toShape()
    PantrixSurface(
        modifier = modifier
            .pantrixTestTag(tag)
            .onPlaced { sheet.isPlaced = true }
            .onSizeChanged { tall.floatValue = it.height.toFloat() }
            .semantics {
                isTraversalGroup = true
                if (title != null) paneTitle = title
            }
            .onFocusChanged { onFocus(it.hasFocus) }
            .focusRequester(requester)
            // Outside the restorer, so that it is this that the focus going out asks while the sheet is open.
            .focusProperties { if (trap) onExit = { cancelFocusChange() } }
            // Coming into a sheet for the first time, the focus starts at its header, where a dialog's does, and not
            // at its leftmost control, which Compose's way in picks: a text field there would open the keyboard.
            .focusRestorer(fallback = if (inSheet) header else FocusRequester.Default)
            .focusGroup(),
        color = if (inSheet) colors.container else Color.Transparent,
        contentColor = if (inSheet) Color.Unspecified else around,
        shape = when {
            !inSheet -> RectangleShape
            bottom -> shape.withSquareBottom()
            edge == SheetEdge.Start -> shape.withSquareStart()
            else -> shape.withSquareEnd()
        },
        elevation = if (inSheet) style.elevation else 0.dp
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (inSheet) {
                SheetHeader(
                    title = title,
                    style = style,
                    colors = colors,
                    handle = bottom,
                    onClose = onClose,
                    closeTag = closeTag,
                    modifier = Modifier
                        .focusRequester(header)
                        .then(if (bottom) Modifier.pullsClosed(sheet, tall, onClose) else Modifier)
                )
            }
            PaneRoom(modifier = Modifier.weight(1f).fillMaxWidth(), content = content)
        }
    }
}

/**
 * A drag down on a bottom sheet's header pulls the sheet with it; let go far enough, or flung, it closes by
 * [onClose], and otherwise it settles back. [tall] is the sheet's height, in pixels.
 */
@Composable
private fun Modifier.pullsClosed(
    sheet: ScaffoldSheet,
    tall: MutableFloatState,
    onClose: () -> Unit
): Modifier {
    val density = LocalDensity.current
    val motion = PantrixTheme.motion
    val close by rememberUpdatedState(onClose)
    val far = with(density) { SheetDismissDistance.toPx() }
    val fast = with(density) { SheetDismissVelocity.toPx() }
    val state = rememberDraggableState { delta ->
        val extent = tall.floatValue
        if (extent > 0f) sheet.pull = (sheet.pull + delta / extent).coerceIn(0f, sheet.offset.value)
    }
    return draggable(
        state = state,
        orientation = Orientation.Vertical,
        onDragStopped = { velocity ->
            sheet.release(sheet.pull * tall.floatValue, velocity, far, fast, motion) { close() }
        }
    )
}

/**
 * The scrim under a scaffold's sheet, over its panes: it fades in with the sheet, and a press on it closes the sheet.
 * TalkBack has the sheet's close button and does not read it.
 */
@Composable
internal fun SheetScrim(
    sheet: ScaffoldSheet,
    tag: String?,
    onClose: () -> Unit
) {
    val color = (null as SheetColors?).orTheme().scrim
    val close by rememberUpdatedState(onClose)
    Box(
        modifier = Modifier
            .pantrixTestTag(tag)
            .semantics { hideFromAccessibility() }
            .pointerInput(Unit) { detectTapGestures { close() } }
            .drawBehind { drawRect(color, alpha = sheet.shown) }
    )
}

/**
 * The back button, the back gesture and a keyboard's Escape, which Android makes a back where nothing takes it, while a
 * scaffold's sheet is open: they close it. Composed after the panes' handlers, and again as the sheet opens, so that
 * it is the one back goes to.
 */
@Composable
internal fun CloseOnBack(
    enabled: Boolean,
    onBack: () -> Unit
) {
    if (LocalNavigationEventDispatcherOwner.current == null) return
    val navigation = rememberNavigationEventState(currentInfo = NavigationEventInfo.None)
    NavigationBackHandler(state = navigation, isBackEnabled = enabled, onBackCompleted = onBack)
}
