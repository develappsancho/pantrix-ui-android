package com.pantrixui.android.components.container.common

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.NavigationEventTransitionState
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import kotlinx.coroutines.launch

/**
 * Where a pane that one pane at a time shows over another is, as a share of the room it is moved towards the end: 0
 * in its place, 1 off past the end. With it, the item last opened in it and the item whose pane is leaving.
 */
@Stable
internal class PaneSlide(initialKey: String?) {
    val offset = Animatable(0f)

    /** The item open as the scaffold last answered it. */
    var lastKey: String? by mutableStateOf(initialKey)

    /** The item whose pane is sliding away, still shown until it is gone. */
    var leavingKey: String? by mutableStateOf(null)

    /**
     * Answers the item [selected]: [single], a pane opened slides in from the end and one closed slides away, and
     * then [onOpened] or [onClosed] moves the focus a keyboard had in the pane that went into the one that came;
     * otherwise the pane is in its place.
     */
    suspend fun answer(
        selected: String?,
        single: Boolean,
        motion: PantrixMotion,
        onOpened: () -> Unit,
        onClosed: () -> Unit
    ) {
        val before = lastKey
        val time = motion.duration(motion.slow)
        when {
            single && selected != null && before == null -> {
                leavingKey = null
                offset.snapTo(1f)
                lastKey = selected
                offset.animateTo(0f, tween(time, easing = motion.emphasizedEasing.curve))
                onOpened()
            }

            single && selected == null && before != null -> {
                leavingKey = before
                lastKey = null
                offset.animateTo(1f, tween(time, easing = motion.standardEasing.curve))
                onClosed()
                leavingKey = null
                offset.snapTo(0f)
            }

            else -> {
                leavingKey = null
                offset.snapTo(0f)
                lastKey = selected
            }
        }
    }
}

/**
 * The pane to show over the other, or none: [key] is the item open, or the one whose pane is still sliding away.
 * [opening] is the frame in which an item was opened in one pane, before its pane was moved off to slide in.
 */
internal class ShownPane(
    val key: String?,
    val opening: Boolean,
    val slide: PaneSlide
)

/**
 * The pane shown over the other and where it is while one pane at a time shows it, kept by [selected]: it slides in
 * as an item is opened and away as it is closed, and [onOpened] and [onClosed] move the keyboard's focus with it.
 */
@Composable
internal fun rememberShownPane(
    selected: String?,
    single: Boolean,
    onOpened: () -> Unit,
    onClosed: () -> Unit
): ShownPane {
    val slide = remember { PaneSlide(selected) }
    val motion = PantrixTheme.motion
    val opened by rememberUpdatedState(onOpened)
    val closed by rememberUpdatedState(onClosed)
    LaunchedEffect(slide, selected, single) { slide.answer(selected, single, motion, { opened() }, { closed() }) }
    // The frame in which the selection changed, before the effect has answered it: the pane that opens is still off
    // at the end, and the one that closes still shown.
    val opening = single && selected != null && slide.lastKey == null
    val closing = single && selected == null && slide.lastKey != null
    return ShownPane(key = selected ?: slide.leavingKey ?: slide.lastKey.takeIf { closing }, opening, slide)
}

/**
 * The back button, the back gesture and a keyboard's Escape, which Android makes a back where nothing takes it, while
 * one pane at a time shows a pane over another: the gesture moves the pane with the finger, and once it is done
 * [onBack] closes it. The handler is the latest of the screen's while it is composed, so the caller composes it again
 * for each item opened. Where no owner of navigation events is found, a window that is not a `ComponentActivity`'s or
 * a `ComponentDialog`'s, there is no back to hear.
 */
@Composable
internal fun BackWithSlide(
    slide: PaneSlide,
    enabled: Boolean,
    onBack: () -> Unit
) {
    if (LocalNavigationEventDispatcherOwner.current == null) return
    val navigation = rememberNavigationEventState(currentInfo = NavigationEventInfo.None)
    val motion = PantrixTheme.motion
    val scope = rememberCoroutineScope()
    NavigationBackHandler(
        state = navigation,
        isBackEnabled = enabled,
        onBackCancelled = {
            scope.launch {
                slide.offset.animateTo(0f, tween(motion.duration(motion.normal), easing = motion.standardEasing.curve))
            }
        },
        onBackCompleted = onBack
    )
    LaunchedEffect(navigation, slide) {
        snapshotFlow { (navigation.transitionState as? NavigationEventTransitionState.InProgress)?.latestEvent }
            .collect { event -> if (event != null) slide.offset.snapTo(event.progress.coerceIn(0f, 1f)) }
    }
}

/**
 * A scaffold drawn within its own room while a pane slides, so that it does not pass over what stands beside the
 * scaffold; at rest nothing is cut, and a focus ring at a pane's edge is drawn whole.
 */
internal fun Modifier.clipWhileSliding(slide: PaneSlide): Modifier = drawWithContent {
    if (slide.offset.value > 0f) clipRect { this@drawWithContent.drawContent() } else drawContent()
}

/** The [ground] under a pane while [slide] has it moved from its place, read when it is drawn. */
internal fun Modifier.slidingGround(
    slide: PaneSlide,
    ground: Color
): Modifier = drawBehind { if (slide.offset.value > 0f) drawRect(ground) }
