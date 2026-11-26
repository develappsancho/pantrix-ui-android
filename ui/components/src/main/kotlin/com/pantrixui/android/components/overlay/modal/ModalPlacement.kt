package com.pantrixui.android.components.overlay.modal

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import com.pantrixui.android.foundation.theme.PantrixTheme

/** Where a modal's content sits in the window, which also decides how it enters and leaves. */
internal enum class ModalPlacement {
    /** In the middle of the window's safe area, fading and growing in: a dialog. */
    Center,

    /**
     * Near the top of the window's safe area, in its middle across, fading and growing in as a dialog does: a command
     * palette, whose field stays where it is while the list under it grows and shrinks.
     */
    Top,

    /** Along the bottom edge, sliding up: a sheet. It reaches the edge and pads what it holds by the bottom insets. */
    Bottom,

    /**
     * Along the bottom edge like [Bottom], and free to reach under the status bar as well: a sheet that fills the whole
     * window. It keeps clear of the side insets only, and pads what it holds by the top and bottom insets.
     */
    BottomUnderStatusBar,

    /**
     * Along the end edge, the left one in a right-to-left layout, sliding in from it: a side sheet. It reaches the end,
     * top and bottom edges, behind the system bars, and pads what it holds by their insets.
     */
    End,

    /**
     * Along the start edge, the right one in a right-to-left layout, sliding in from it: a side sheet that holds an
     * app's menu. It reaches the start, top and bottom edges, behind the system bars, and pads what it holds by their
     * insets.
     */
    Start
}

internal val ModalPlacement.alignment: Alignment
    get() = when (this) {
        ModalPlacement.Center -> Alignment.Center
        ModalPlacement.Top -> Alignment.TopCenter
        ModalPlacement.Bottom, ModalPlacement.BottomUnderStatusBar -> Alignment.BottomCenter
        ModalPlacement.End -> Alignment.CenterEnd
        ModalPlacement.Start -> Alignment.CenterStart
    }

/**
 * The insets the content is kept inside. Content in the middle keeps clear of them all. Content along the bottom edge
 * reaches it, under the navigation bar and the keyboard, so that its surface meets the edge; content free to reach
 * under the status bar keeps clear of the side insets only; content along a side edge keeps clear of the inset of the
 * other side only. Each pads what it holds by the insets it reaches under.
 */
internal val ModalPlacement.insets: WindowInsets
    @Composable get() = when (this) {
        ModalPlacement.Center, ModalPlacement.Top -> WindowInsets.safeDrawing
        ModalPlacement.Bottom -> WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
        ModalPlacement.BottomUnderStatusBar -> WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)
        ModalPlacement.End -> WindowInsets.safeDrawing.only(WindowInsetsSides.Start)
        ModalPlacement.Start -> WindowInsets.safeDrawing.only(WindowInsetsSides.End)
    }

/**
 * How the content enters. In the middle it fades in and grows a little; with motion reduced it is there at once, at
 * its own size. A sheet travels its whole height, or its whole width from a side edge, so it enters over the slow
 * duration and leaves over the normal one: at the shorter ones it is in place, or gone, before the eye has followed
 * it.
 */
@Composable
@ReadOnlyComposable
internal fun ModalPlacement.enter(): EnterTransition {
    val motion = PantrixTheme.motion
    val endSide = endSideSign()
    val slide = tween<IntOffset>(motion.duration(motion.slow), easing = motion.emphasizedEasing.curve)
    val fade = fadeIn(tween(motion.duration(motion.normal), easing = motion.standardEasing.curve))
    val grow = scaleIn(
        animationSpec = tween(motion.duration(motion.normal), easing = motion.standardEasing.curve),
        initialScale = if (motion.reduceMotion) 1f else ENTER_INITIAL_SCALE
    )
    return when (this) {
        ModalPlacement.Center, ModalPlacement.Top -> fade + grow
        ModalPlacement.Bottom, ModalPlacement.BottomUnderStatusBar -> slideInVertically(slide) { height -> height }
        ModalPlacement.End -> slideInHorizontally(slide) { width -> width * endSide }
        ModalPlacement.Start -> slideInHorizontally(slide) { width -> -width * endSide }
    }
}

/**
 * How the content leaves: a fade from the middle, quicker than the enter, and from an edge a slide back to where it
 * came from.
 */
@Composable
@ReadOnlyComposable
internal fun ModalPlacement.exit(): ExitTransition {
    val motion = PantrixTheme.motion
    val endSide = endSideSign()
    val slide = tween<IntOffset>(motion.duration(motion.normal), easing = motion.standardEasing.curve)
    return when (this) {
        ModalPlacement.Center, ModalPlacement.Top -> {
            fadeOut(tween(motion.duration(motion.fast), easing = motion.standardEasing.curve))
        }

        ModalPlacement.Bottom, ModalPlacement.BottomUnderStatusBar -> {
            slideOutVertically(slide) { height -> height }
        }

        ModalPlacement.End -> {
            slideOutHorizontally(slide) { width -> width * endSide }
        }

        ModalPlacement.Start -> {
            slideOutHorizontally(slide) { width -> -width * endSide }
        }
    }
}

/** The scrim fades in over the time the content takes to enter: a sheet's over its slide, a dialog's over its fade. */
@Composable
@ReadOnlyComposable
internal fun ModalPlacement.scrimEnter(): EnterTransition {
    val motion = PantrixTheme.motion
    val millis = if (isFloating) motion.normal else motion.slow
    return fadeIn(tween(motion.duration(millis), easing = motion.standardEasing.curve))
}

/** The scrim fades out over the time the content takes to leave. */
@Composable
@ReadOnlyComposable
internal fun ModalPlacement.scrimExit(): ExitTransition {
    val motion = PantrixTheme.motion
    val millis = if (isFloating) motion.fast else motion.normal
    return fadeOut(tween(motion.duration(millis), easing = motion.standardEasing.curve))
}

/**
 * Which way the end edge lies along x, which a slide's offsets count in: right, 1, and in a right-to-left layout left,
 * -1.
 */
@Composable
@ReadOnlyComposable
private fun endSideSign(): Int = if (LocalLayoutDirection.current == LayoutDirection.Ltr) 1 else -1

/** Whether the content stands apart from every edge, as a dialog and a command palette do, and fades in and out. */
private val ModalPlacement.isFloating: Boolean
    get() = this == ModalPlacement.Center || this == ModalPlacement.Top

/** The scale the content in the middle grows from as it enters. */
private const val ENTER_INITIAL_SCALE = 0.96f
