package com.pantrixui.android.components.overlay.snackbar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.DraggableState
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.AccessibilityManager
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.dismiss
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.common.underAPointer
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.focus.focusRingWhereItStands
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.a11y.minTouchTarget
import com.pantrixui.android.foundation.adaptive.FoldOrientation
import com.pantrixui.android.foundation.adaptive.FoldsInNode
import com.pantrixui.android.foundation.adaptive.rememberFoldsInNode
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.primitives.pantrixPressIndicationWithColor
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColor
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.color.contentOn
import com.pantrixui.android.foundation.token.style.toShape
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.coroutines.resume
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.sign
import kotlin.time.Duration.Companion.milliseconds

/** How long a snackbar stays when the user does nothing with it. */
public enum class SnackbarDuration {
    /** Four seconds, or longer where Android's accessibility settings ask for more time for its user. */
    Short,

    /** Ten seconds, or longer where Android's accessibility settings ask for more time for its user. */
    Long,

    /** Until the user acts on it or closes it, or the app dismisses it. */
    UntilDismissed
}

/** How a snackbar left. */
public enum class SnackbarResult {
    /** The user pressed its action. */
    ActionPerformed,

    /** Its time ran out, the user closed it, or the app dismissed it. */
    Dismissed
}

/**
 * What a snackbar is telling the user: one of the theme's colour roles, which also decides its icon and how it is
 * announced.
 *
 * The semantic tones, [Info], [Success], [Warning] and [Danger], reach the user as colour and as an icon, because
 * colour alone fails anyone who cannot see it. [Primary] and [Neutral] carry no meaning of their own, and have no icon.
 *
 * A snackbar is filled in every tone, from the role's `color` and `onColor` rather than its pale `container`: it floats
 * over the app's own content for a few seconds, and a pale bar would read as one more card on the page. [Primary] takes
 * the brand's `primary` role. [Neutral] takes the `neutral` role, a grey with no hue of its own, which Pantrix's
 * colours keep darker than the page in the light theme and lighter than it in the dark one.
 */
public enum class SnackbarTone {
    /** Something worth knowing that is neither good nor bad. */
    Info,

    /** Something that worked: saved, sent, uploaded. */
    Success,

    /** Something to look at before it becomes a problem. */
    Warning,

    /** Something that failed. The one tone announced assertively: it interrupts what a screen reader is saying. */
    Danger,

    /**
     * Something the app wants noticed, in the brand's colour, without an icon: a new version ready to install, a
     * feature to try.
     */
    Primary,

    /** Something the app did: a grey bar, without an icon. The default. */
    Neutral
}

/** A snackbar on screen or waiting for its turn: what it says, and a way for the app to take it away. */
@Suppress("LongParameterList") // One snackbar's parts and the continuation its result goes to: one value, not seven.
@Stable
public class SnackbarData internal constructor(
    /** What the snackbar says. */
    public val message: String,
    /** The action's label, or null for a snackbar without an action. */
    public val actionLabel: String?,
    /** How long it stays when nobody acts on it. */
    public val duration: SnackbarDuration,
    /** Whether it has a close button. */
    public val closeButton: Boolean,
    /** What it is telling the user: its colours, its icon and how it is announced. */
    public val tone: SnackbarTone,
    /**
     * Its automation key: the snackbar is `Snackbar_<tagKey>`, its action `SnackbarAction_<tagKey>`, its close button
     * `SnackbarClose_<tagKey>`.
     */
    public val tagKey: String?,
    private val continuation: CancellableContinuation<SnackbarResult>
) {
    /** Whether the snackbar has not left yet. */
    internal val isShowing: Boolean get() = continuation.isActive

    /**
     * Takes the snackbar away, and [PantrixSnackbarState.show] returns [SnackbarResult.Dismissed].
     * Does nothing once it has left.
     */
    public fun dismiss(): Unit = finish(SnackbarResult.Dismissed)

    internal fun performAction(): Unit = finish(SnackbarResult.ActionPerformed)

    private fun finish(result: SnackbarResult) {
        if (continuation.isActive) continuation.resume(result)
    }
}

/**
 * The snackbars an app asks for: one on screen at a time, the others waiting their turn in the order they were asked
 * for.
 *
 * A [PantrixSnackbarHost] puts them on screen. Keep one state for the part of the app one host covers, usually the
 * whole app, so snackbars from any screen queue behind each other.
 */
@Stable
public class PantrixSnackbarState {
    private val queue = Mutex()

    /** The snackbar on screen, or null. */
    public var current: SnackbarData? by mutableStateOf(null)
        private set

    /**
     * Shows a snackbar once the snackbars asked for before it have left, and returns how it left.
     *
     * Cancelling the coroutine that called it takes the snackbar away, or drops it before its turn.
     *
     * @param message what happened, in a short sentence: "Conversation archived".
     * @param actionLabel a short verb for the one thing the user can do about it: "Undo".
     * @param duration how long the snackbar stays when nobody acts on it. A snackbar with an action stays until the
     *   user acts on it or closes it: a few seconds are too few for some people to reach the action.
     * @param closeButton whether the snackbar has a close button. A snackbar that stays until it is dismissed has one.
     * @param tone what the snackbar is telling the user: its colours, an icon for a semantic tone, and for an error an
     *   assertive announcement.
     * @param tagKey the snackbar's automation key: the snackbar is `Snackbar_<tagKey>`, its action
     *   `SnackbarAction_<tagKey>` and its close button `SnackbarClose_<tagKey>`.
     */
    @Suppress("LongParameterList") // One snackbar in one call, and every part but the message has a default.
    public suspend fun show(
        message: String,
        actionLabel: String? = null,
        duration: SnackbarDuration = if (actionLabel == null) {
            SnackbarDuration.Short
        } else {
            SnackbarDuration.UntilDismissed
        },
        closeButton: Boolean = duration == SnackbarDuration.UntilDismissed,
        tone: SnackbarTone = SnackbarTone.Neutral,
        tagKey: String? = null
    ): SnackbarResult = queue.withLock {
        try {
            suspendCancellableCoroutine { continuation ->
                current = SnackbarData(message, actionLabel, duration, closeButton, tone, tagKey, continuation)
            }
        } finally {
            current = null
        }
    }
}

/** A [PantrixSnackbarState] that lives as long as the composition that remembers it. */
@Composable
public fun rememberPantrixSnackbarState(): PantrixSnackbarState = remember { PantrixSnackbarState() }

/**
 * The snackbars of the layout around this composable, or null where nothing provides them.
 *
 * A layout that puts a [PantrixSnackbarHost] over its content provides the host's state here, so a screen inside it
 * shows a snackbar without the state being passed down to it: `LocalPantrixSnackbars.current?.show(...)`, in a
 * coroutine. [com.pantrixui.android.components.container.scaffold.PantrixScaffold], given its `snackbars`, provides
 * them.
 */
public val LocalPantrixSnackbars: ProvidableCompositionLocal<PantrixSnackbarState?> = staticCompositionLocalOf { null }

/**
 * Puts the snackbars of [state] on screen: short messages about what the app has just done, each with at most one
 * action, in a neutral, primary or semantic tone, one at a time.
 *
 * Put the host over the app, as the last child of a `Box` that fills the window, so snackbars appear above the
 * content; [com.pantrixui.android.components.container.scaffold.PantrixScaffold], given the state, does that itself,
 * between its bars. The host fills the space it is given and places each snackbar by [SnackbarStyle.placement] inside
 * the window's safe area: in the middle of the bottom edge, unless a style places it elsewhere. A snackbar belongs to
 * the app, not to a dialog or a sheet, and one of those opened over the host covers its snackbars.
 *
 * Beside an upright fold, a foldable held like a book or a hinge between two screens, a snackbar keeps to a half and
 * never lies across the fold: one in the bottom end corner to the end half, every other one to the start half, in the
 * middle of it or in its corner as it is placed. A snackbar as wide as a phone's window, in a corner too, would reach
 * past the fold otherwise.
 *
 * A snackbar never takes focus and never blocks the app; a screen reader announces it without interrupting, and one in
 * the [SnackbarTone.Danger] tone assertively. It leaves after its [SnackbarDuration], which waits while the pointer is
 * over it, focus is inside it or it is being dragged, and then starts again, or when the user presses its action or its
 * close button, swipes it sideways, presses Escape with focus inside it, or uses a screen reader's dismiss action.
 *
 * @param state the snackbars to show; [PantrixSnackbarState.show] asks for one.
 * @param modifier the host's modifier. The host fills the space it is given.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets change.
 * @param colors the colours of every snackbar this host shows, where they are not their tones': the ones set here,
 *   with the tone's for the rest.
 */
@PantrixComponent(
    name = "Snackbar",
    category = "overlay",
    description = "A short message about what the app has just done, with at most one action; one at a time, it " +
        "leaves on its own and never takes focus.",
    keywords = ["toast", "notification", "undo", "flash message", "status message"]
)
@PantrixExample(
    title = "Undo an archive",
    code = """
val snackbars = rememberPantrixSnackbarState()
val scope = rememberCoroutineScope()
val context = LocalContext.current
Box(Modifier.fillMaxSize()) {
    Inbox(
        onArchive = { conversation ->
            archive(conversation)
            scope.launch {
                val result = snackbars.show(
                    message = context.getString(R.string.conversation_archived),
                    actionLabel = context.getString(R.string.undo),
                    tagKey = "archived"
                )
                if (result == SnackbarResult.ActionPerformed) unarchive(conversation)
            }
        }
    )
    PantrixSnackbarHost(snackbars)
}
"""
)
@PantrixExample(
    title = "Confirm that a change was saved",
    code = """
scope.launch {
    snackbars.show(message = context.getString(R.string.settings_saved), tagKey = "settings_saved")
}
"""
)
@PantrixExample(
    title = "Report a failure in the danger tone",
    code = """
scope.launch {
    val result = snackbars.show(
        message = context.getString(R.string.upload_failed),
        actionLabel = context.getString(R.string.retry),
        tone = SnackbarTone.Danger,
        tagKey = "upload_failed"
    )
    if (result == SnackbarResult.ActionPerformed) retryUpload()
}
"""
)
@PantrixExample(
    title = "Every snackbar in colours of the app's own, under a scaffold",
    code = """
val primary = PantrixTheme.colors.primary
PantrixScaffold(
    snackbars = snackbars,
    snackbarHost = {
        PantrixSnackbarHost(snackbars, colors = SnackbarColors(container = primary.color, content = primary.onColor))
    }
) { padding ->
    Inbox(Modifier.padding(padding))
}
"""
)
@Composable
public fun PantrixSnackbarHost(
    state: PantrixSnackbarState,
    modifier: Modifier = Modifier,
    style: SnackbarStyle? = null,
    colors: SnackbarColors? = null
) {
    val resolved = PantrixTheme.style(SnackbarStyle, style)
    val placement = resolved.placement ?: SnackbarPlacement.BottomCenter
    // The snackbar on screen stays composed while it leaves; the next one enters once it has left.
    var shown by remember(state) { mutableStateOf<SnackbarData?>(null) }
    val visibility = remember(state) { MutableTransitionState(false) }
    LaunchedEffect(state, visibility) {
        snapshotFlow { state.current }.collectLatest { next ->
            val leaving = shown
            if (leaving != null && leaving !== next) {
                visibility.targetState = false
                snapshotFlow { visibility.isIdle }.first { it }
            }
            shown = next
            visibility.targetState = next != null
        }
    }
    val folds = rememberFoldsInNode()
    Box(
        modifier = modifier
            .fillMaxSize()
            .then(folds.modifier)
            .inItsHalf(folds, atTheEnd = placement == SnackbarPlacement.BottomEnd)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = placement.alignment
    ) {
        // The snackbar brings its margin with it, inside the fade rather than around it; see Snackbar.
        AnimatedVisibility(
            visibleState = visibility,
            enter = placement.enter(resolved.margin),
            exit = placement.exit()
        ) {
            shown?.let { data ->
                key(data) { Snackbar(data = data, style = resolved, colors = colors) }
            }
        }
    }
}

@Composable
private fun Snackbar(
    data: SnackbarData,
    style: SnackbarStyle,
    colors: SnackbarColors?
) {
    val toneColors = colors.orToneOf(data.tone)
    val tag = rememberPantrixTestTag("Snackbar", tagKey = data.tagKey)
    val events = rememberSnackbarEvents(data, tag)
    LaunchedEffect(data) { events.opened() }

    val interactions = remember { MutableInteractionSource() }
    val hovered by interactions.collectIsHoveredAsState()
    var focusInside by remember { mutableStateOf(false) }
    val swipe = rememberSnackbarSwipe()
    // The pointer over the snackbar, focus inside it and a drag hold it; once they end, its whole time starts again.
    SnackbarTimeout(
        data = data,
        held = hovered || focusInside || swipe.dragging,
        onTimeout = { events.leave("timeout") }
    )

    // The margin is inside every layer that fades the snackbar: the host's fade, and the swipe's. A layer drawn at less
    // than full opacity goes through an offscreen buffer its own size, and one only the snackbar's size cut its shadow
    // away. The margin is the room the shadow needs, and it takes no presses: the screen beneath still gets them.
    Box(Modifier.snackbarSwipeLayer(swipe).padding(style.margin)) {
        PantrixSurface(
            modifier = Modifier
                .pantrixTestTag(tag)
                .checkContrast("Snackbar") { toneColors.readablePairs() }
                .widthIn(max = style.maxWidth)
                .fillMaxWidth()
                .snackbarDrag(swipe, onSwipedAway = { events.leave("swipe") })
                .hoverable(interactions)
                .onFocusChanged { focusInside = it.hasFocus }
                .snackbarDismissal(data.tone, onDismiss = { events.leave("back") }),
            color = toneColors.container,
            contentColor = toneColors.content,
            shape = style.shape.toShape(),
            elevation = style.elevation
        ) {
            SnackbarContent(
                data = data,
                contentColor = toneColors.content,
                minHeight = style.minHeight,
                onAction = events::act,
                onClose = { events.leave("close") }
            )
        }
    }
}

/** What a snackbar reports, and each way it leaves: once it has left, nothing more is reported. */
private class SnackbarEvents(
    private val data: SnackbarData,
    private val report: (action: String, props: Map<String, String>) -> Unit
) {
    fun opened() {
        report(
            "open",
            mapOf(
                "action" to (data.actionLabel != null).toString(),
                "duration" to data.duration.name,
                "tone" to data.tone.name
            )
        )
    }

    /** The user or the time takes the snackbar away, and [via] says how. */
    fun leave(via: String) {
        if (data.isShowing) {
            report("dismiss", mapOf("via" to via))
            data.dismiss()
        }
    }

    fun act() {
        if (data.isShowing) {
            report("action", emptyMap())
            data.performAction()
        }
    }
}

@Composable
private fun rememberSnackbarEvents(
    data: SnackbarData,
    tag: String?
): SnackbarEvents {
    val analytics = PantrixTheme.analytics
    val screen = LocalTestScope.current
    return remember(data, tag, analytics, screen) {
        SnackbarEvents(data) { action, props ->
            analytics.track(
                PantrixUiEvent(component = "Snackbar", action = action, testTag = tag, screen = screen, props = props)
            )
        }
    }
}

/**
 * Takes the snackbar away once its time has run out while nothing held it. A hold starts its whole time again, and a
 * snackbar that stays until it is dismissed has no time to run out.
 */
@Composable
private fun SnackbarTimeout(
    data: SnackbarData,
    held: Boolean,
    onTimeout: () -> Unit
) {
    val accessibilityManager = LocalAccessibilityManager.current
    val timeout = remember(data, accessibilityManager) { data.timeoutMillis(accessibilityManager) }
    val currentOnTimeout by rememberUpdatedState(onTimeout)
    LaunchedEffect(data, timeout, held) {
        if (!held && timeout != Long.MAX_VALUE) {
            delay(timeout.milliseconds)
            currentOnTimeout()
        }
    }
}

/**
 * A snackbar's sideways drag: how far it has gone and whether it is being dragged. [distance] and [velocity] are
 * [SnackbarSwipeDistance] and [SnackbarSwipeVelocity] in pixels, and [settleMillis] is how long a short drag takes to
 * settle back.
 */
@Stable
private class SnackbarSwipe(
    val distance: Float,
    val velocity: Float,
    val settleMillis: Int
) {
    var offset by mutableFloatStateOf(0f)
    var width by mutableIntStateOf(0)
    var dragging by mutableStateOf(false)
    val draggable: DraggableState = DraggableState { delta -> offset += delta }

    /** Opaque at rest and transparent one width away, in step with the drag. */
    val alpha: Float get() = if (width == 0) 1f else (1f - abs(offset) / width).coerceIn(0f, 1f)
}

@Composable
private fun rememberSnackbarSwipe(): SnackbarSwipe {
    val density = LocalDensity.current
    val motion = PantrixTheme.motion
    val settleMillis = motion.duration(motion.fast)
    return remember(density, settleMillis) {
        with(density) { SnackbarSwipe(SnackbarSwipeDistance.toPx(), SnackbarSwipeVelocity.toPx(), settleMillis) }
    }
}

/** Moves the snackbar and its margin with the drag, and fades them in step with it. */
private fun Modifier.snackbarSwipeLayer(swipe: SnackbarSwipe): Modifier = graphicsLayer {
    translationX = swipe.offset
    alpha = swipe.alpha
}

/**
 * Follows a sideways drag. Released past [SnackbarSwipe.distance], or flung faster than [SnackbarSwipe.velocity], the
 * snackbar leaves the way it was going; otherwise it settles back.
 */
private fun Modifier.snackbarDrag(
    swipe: SnackbarSwipe,
    onSwipedAway: () -> Unit
): Modifier = this
    .onSizeChanged { swipe.width = it.width }
    .draggable(
        state = swipe.draggable,
        orientation = Orientation.Horizontal,
        onDragStarted = { swipe.dragging = true },
        onDragStopped = { velocity ->
            swipe.dragging = false
            if (abs(swipe.offset) > swipe.distance || abs(velocity) > swipe.velocity) {
                val direction = if (swipe.offset != 0f) sign(swipe.offset) else sign(velocity)
                onSwipedAway()
                animate(swipe.offset, direction * swipe.width) { value, _ -> swipe.offset = value }
            } else {
                animate(swipe.offset, 0f, animationSpec = tween(swipe.settleMillis)) { value, _ ->
                    swipe.offset = value
                }
            }
        }
    )

/**
 * Escape with focus inside takes the snackbar away. A screen reader announces it, one in the danger tone
 * assertively, and can dismiss it.
 */
private fun Modifier.snackbarDismissal(
    tone: SnackbarTone,
    onDismiss: () -> Unit
): Modifier = this
    .onPreviewKeyEvent { event ->
        val escape = event.type == KeyEventType.KeyDown && event.key == Key.Escape
        if (escape) onDismiss()
        escape
    }
    .semantics(mergeDescendants = true) {
        liveRegion = if (tone == SnackbarTone.Danger) LiveRegionMode.Assertive else LiveRegionMode.Polite
        dismiss {
            onDismiss()
            true
        }
    }

/** The snackbar's row: the tone's icon, the message, and the action and the close button when it has them. */
@Composable
private fun SnackbarContent(
    data: SnackbarData,
    contentColor: Color,
    minHeight: Dp,
    onAction: () -> Unit,
    onClose: () -> Unit
) {
    val spacing = PantrixTheme.spacing
    val typography = PantrixTheme.typography
    val actionTag = rememberPantrixTestTag("SnackbarAction", tagKey = data.tagKey)
    val closeTag = rememberPantrixTestTag("SnackbarClose", tagKey = data.tagKey)
    val hasControls = data.actionLabel != null || data.closeButton
    Row(
        modifier = Modifier
            .heightIn(min = minHeight)
            .padding(start = spacing.lg, end = if (hasControls) spacing.xs else spacing.lg),
        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        data.tone.icon()?.let { icon ->
            // Decorative: the message says what happened, and the tone is part of how it is announced.
            PantrixIcon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.padding(end = spacing.xs),
                tint = contentColor
            )
        }
        PantrixText(
            text = data.message,
            modifier = Modifier.weight(1f).padding(vertical = spacing.md),
            style = typography.body,
            color = contentColor
        )
        data.actionLabel?.let { label ->
            SnackbarControl(tag = actionTag, tint = contentColor, shape = PantrixTheme.shapes.xs, onClick = onAction) {
                PantrixText(
                    text = label,
                    modifier = Modifier.padding(horizontal = spacing.sm),
                    style = typography.label,
                    color = contentColor
                )
            }
        }
        if (data.closeButton) {
            SnackbarControl(
                tag = closeTag,
                tint = contentColor,
                shape = CircleShape,
                description = PantrixTheme.strings.close,
                onClick = onClose
            ) {
                // Null: the button carries the description, and repeating it would announce it twice.
                PantrixIcon(imageVector = PantrixIcons.Close, contentDescription = null, tint = contentColor)
            }
        }
    }
}

/**
 * A snackbar's action or close button: Android's touch target, a focus ring, and press feedback in the snackbar's text
 * colour.
 */
@Composable
private fun SnackbarControl(
    tag: String?,
    tint: Color,
    shape: Shape,
    onClick: () -> Unit,
    description: String? = null,
    content: @Composable () -> Unit
) {
    val platform = PantrixTheme.platform
    val source = remember { MutableInteractionSource() }
    // Described, the button is one leaf: what is in it is a picture of the description, and a node of its own would
    // give the button a second node for it. An action is named by the label in it instead.
    val described = description?.let { Modifier.clearAndSetSemantics { contentDescription = it } } ?: Modifier
    Box(
        modifier = Modifier
            .pantrixTestTag(tag)
            .minTouchTarget(platform.minTouchTarget)
            .focusRing(interactionSource = source, shape, focusRingWhereItStands(), platform.focusRingWidth)
            .clip(shape)
            .underAPointer(source, tint)
            .clickable(
                interactionSource = source,
                indication = pantrixPressIndicationWithColor(tint),
                role = Role.Button,
                onClick = onClick
            )
            .then(described)
            .padding(PantrixTheme.spacing.xs),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

/**
 * How long this snackbar stays when nothing holds it: its duration, lengthened by Android's accessibility settings
 * for a user who needs more time.
 */
private fun SnackbarData.timeoutMillis(accessibilityManager: AccessibilityManager?): Long {
    val millis = when (duration) {
        SnackbarDuration.Short -> SNACKBAR_SHORT_MILLIS
        SnackbarDuration.Long -> SNACKBAR_LONG_MILLIS
        SnackbarDuration.UntilDismissed -> return Long.MAX_VALUE
    }
    return accessibilityManager?.calculateRecommendedTimeoutMillis(
        originalTimeoutMillis = millis,
        containsIcons = closeButton,
        containsText = true,
        containsControls = actionLabel != null || closeButton
    ) ?: millis
}

/**
 * Has what this is put on keep to a half of the host where an upright fold divides it ([folds]): the end one
 * [atTheEnd], the start one otherwise, whatever the layout direction makes of them. It is measured as wide as that half
 * and placed in it, while the host keeps its size. Nothing changes where no such fold crosses the host.
 */
private fun Modifier.inItsHalf(
    folds: FoldsInNode,
    atTheEnd: Boolean
): Modifier = layout { measurable, constraints ->
    val strip = folds.separatingFold?.takeIf { it.orientation == FoldOrientation.Vertical }?.bounds
    if (strip == null || !constraints.hasBoundedWidth) {
        val placeable = measurable.measure(constraints)
        layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    } else {
        val width = constraints.maxWidth
        // The left half, or the right one; in whole pixels inside it: it ends short of the fold, not on it.
        val theLeft = atTheEnd == (layoutDirection == LayoutDirection.Rtl)
        val left = if (theLeft) 0 else ceil(strip.right).toInt().coerceIn(0, width)
        val right = if (theLeft) floor(strip.left).toInt().coerceIn(0, width) else width
        val half = (right - left).coerceAtLeast(0)
        val placeable = measurable.measure(constraints.copy(minWidth = half, maxWidth = half))
        layout(width, placeable.height) { placeable.place(left, 0) }
    }
}

private val SnackbarPlacement.alignment: Alignment
    get() = when (this) {
        SnackbarPlacement.Top -> Alignment.TopCenter
        SnackbarPlacement.BottomStart -> Alignment.BottomStart
        SnackbarPlacement.BottomCenter -> Alignment.BottomCenter
        SnackbarPlacement.BottomEnd -> Alignment.BottomEnd
    }

/**
 * A snackbar slides in a little from its edge as it fades in, and fades out. With reduce motion it appears and
 * leaves at once.
 */
@Composable
@ReadOnlyComposable
private fun SnackbarPlacement.enter(margin: Dp): EnterTransition {
    val motion = PantrixTheme.motion
    val fromTop = this == SnackbarPlacement.Top
    // Half the snackbar's own height: what slides is the snackbar and its margin, and the margin is not part of it.
    val marginPx = with(LocalDensity.current) { margin.roundToPx() }
    return fadeIn(tween(motion.duration(motion.normal), easing = motion.standardEasing.curve)) +
        slideInVertically(tween(motion.duration(motion.normal), easing = motion.emphasizedEasing.curve)) { height ->
            val half = (height - 2 * marginPx) / 2
            if (fromTop) -half else half
        }
}

@Composable
@ReadOnlyComposable
private fun SnackbarPlacement.exit(): ExitTransition {
    val motion = PantrixTheme.motion
    return fadeOut(tween(motion.duration(motion.fast), easing = motion.standardEasing.curve))
}

/**
 * These colours with the colours of [tone]'s role where one is not set: what a snackbar is drawn in. A snackbar is
 * filled in every tone, from the role's `color` and `onColor` rather than its pale `container`.
 */
@Composable
@ReadOnlyComposable
internal fun SnackbarColors?.orToneOf(tone: SnackbarTone): SnackbarColors {
    val theme = PantrixTheme.colors
    val role = tone.role(theme)
    val own = this ?: SnackbarColors()
    return SnackbarColors(
        container = own.container.takeOrElse { role.color },
        content = own.content.takeOrElse {
            theme.contentOn(own.container, usual = role.color, otherwise = role.onColor)
        }
    )
}

/** The theme role this tone names. */
private fun SnackbarTone.role(colors: PantrixColors): PantrixColor = when (this) {
    SnackbarTone.Info -> colors.info
    SnackbarTone.Success -> colors.success
    SnackbarTone.Warning -> colors.warning
    SnackbarTone.Danger -> colors.danger
    SnackbarTone.Primary -> colors.primary
    SnackbarTone.Neutral -> colors.neutral
}

/** The tone's icon; a primary or neutral snackbar has none. */
private fun SnackbarTone.icon(): ImageVector? = when (this) {
    SnackbarTone.Info -> PantrixIcons.Info
    SnackbarTone.Success -> PantrixIcons.Success
    SnackbarTone.Warning -> PantrixIcons.Warning
    SnackbarTone.Danger -> PantrixIcons.Error
    SnackbarTone.Primary, SnackbarTone.Neutral -> null
}

/** What a snackbar in these colours is read by: its words on its container. */
private fun SnackbarColors.readablePairs(): List<ContrastPair> =
    listOf(ContrastPair("content on container", content, container, ContrastNeed.Text))
