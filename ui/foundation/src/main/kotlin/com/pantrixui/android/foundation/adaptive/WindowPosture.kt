package com.pantrixui.android.foundation.adaptive

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.toComposeRect
import androidx.compose.ui.platform.LocalContext
import androidx.window.WindowSdkExtensions
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker
import androidx.window.layout.WindowLayoutInfo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map

/** Which way a fold runs across its window. */
public enum class FoldOrientation {
    /** From the top of the window to its bottom: the two halves are side by side. */
    Vertical,

    /** From one side of the window to the other: one half is above the other. */
    Horizontal
}

/**
 * A fold or a hinge in a window: a folding feature of Jetpack WindowManager's.
 *
 * @property bounds Where it is, in pixels and in the window's coordinates. A fold in one screen has no thickness: its
 *   bounds are a line, as wide as zero. A hinge between two screens is as wide as the gap. Two panes split at the
 *   fold leave this strip between them, and what is touched keeps clear of it.
 * @property orientation Which way it runs.
 * @property isHalfOpened Whether the device is held partly open, the two halves at an angle. Opened flat, it is not.
 * @property isSeparating Whether the window is in two pieces here, with nothing to be laid across: a fold held half
 *   open, or a hinge between two screens at any angle. A fold opened flat separates nothing.
 * @property isOccluding Whether it hides a strip of the window, as a hinge between two screens does.
 */
@Immutable
public data class WindowFold(
    public val bounds: Rect,
    public val orientation: FoldOrientation,
    public val isHalfOpened: Boolean,
    public val isSeparating: Boolean,
    public val isOccluding: Boolean
)

/**
 * How the window's device is folded: the folds that cross the window, and none on a device that has none.
 *
 * The two postures a layout is written for are [isBook] and [isTabletop]. A fold opened flat is in [folds] and
 * changes nothing: the screen is one piece.
 *
 * @property folds The folds crossing the window.
 */
@Immutable
public data class WindowPosture(public val folds: List<WindowFold> = emptyList()) {
    /**
     * Held half open with the fold upright, like a book: two panes side by side, split at the fold, with nothing
     * across it.
     */
    public val isBook: Boolean
        get() = folds.any { it.isHalfOpened && it.orientation == FoldOrientation.Vertical }

    /**
     * Held half open with the fold lying across, like a laptop on a table: what is looked at goes above the fold;
     * controls, forms and the navigation go below it.
     */
    public val isTabletop: Boolean
        get() = folds.any { it.isHalfOpened && it.orientation == FoldOrientation.Horizontal }

    /** The fold the window is in two pieces at, or null when it is one piece: content keeps clear of this one. */
    public val separatingFold: WindowFold?
        get() = folds.firstOrNull { it.isSeparating }

    /** Holds [Flat], the posture of a window no fold crosses. */
    public companion object {
        /** No fold: every phone and tablet that does not fold. */
        public val Flat: WindowPosture = WindowPosture()
    }
}

/**
 * The folds Jetpack WindowManager reports for the activity's window, followed as the device is folded, opened and
 * turned. Flat on a device with no fold, and for content that is in no activity. An app that reads a fold by its own
 * means gives its posture to [rememberPantrixWindow] instead.
 *
 * A device with window extensions 9 or later tells its folds at once, and the first composition has them. An older
 * one is flat in the first composition: its folds come with WindowManager's first report, a moment later.
 */
@Composable
public fun systemWindowPosture(): WindowPosture {
    val context = LocalContext.current
    return remember(context) { context.windowPostureSource() }.collectPosture()
}

/** A window's posture when it is first asked, and each posture it takes from then on. */
internal class WindowPostureSource(
    val current: WindowPosture,
    val changes: Flow<WindowPosture>
) {
    /** The posture now: [current] in the first composition, then the latest of [changes]. */
    @Composable
    fun collectPosture(): WindowPosture = changes.collectAsState(initial = current).value
}

/** The posture of the window of the activity this context belongs to; flat for good when it belongs to none. */
private fun Context.windowPostureSource(): WindowPostureSource {
    val activity = findActivity() ?: return WindowPostureSource(WindowPosture.Flat, emptyFlow())
    val tracker = WindowInfoTracker.getOrCreate(activity)
    return WindowPostureSource(
        current = tracker.currentWindowPosture(activity, WindowSdkExtensions.getInstance().extensionVersion),
        changes = tracker.windowLayoutInfo(activity).map { it.toWindowPosture() }
    )
}

/** The activity under the wrappers a theme or a dialog puts around it, or null when the context is not one's. */
private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * The posture WindowManager can tell without waiting for its first report, which it does from window extensions
 * [CURRENT_LAYOUT_EXTENSION] on. Flat on an older device, and where the tracker in place has no answer.
 */
@SuppressLint("RequiresWindowSdk")
internal fun WindowInfoTracker.currentWindowPosture(
    context: Context,
    extensionVersion: Int
): WindowPosture {
    if (extensionVersion < CURRENT_LAYOUT_EXTENSION) return WindowPosture.Flat
    return try {
        getCurrentWindowLayoutInfo(context).toWindowPosture()
    } catch (_: UnsupportedOperationException) {
        WindowPosture.Flat
    } catch (_: NotImplementedError) {
        WindowPosture.Flat
    }
}

/** WindowManager's report as a posture: its folding features, in the order it gives them. */
internal fun WindowLayoutInfo.toWindowPosture(): WindowPosture =
    WindowPosture(displayFeatures.filterIsInstance<FoldingFeature>().map { it.toWindowFold() })

/** A folding feature as a fold: half opened is its state, and a hinge that hides the screen occludes fully. */
internal fun FoldingFeature.toWindowFold(): WindowFold = WindowFold(
    bounds = bounds.toComposeRect(),
    orientation = when (orientation) {
        FoldingFeature.Orientation.VERTICAL -> FoldOrientation.Vertical
        else -> FoldOrientation.Horizontal
    },
    isHalfOpened = state == FoldingFeature.State.HALF_OPENED,
    isSeparating = isSeparating,
    isOccluding = occlusionType == FoldingFeature.OcclusionType.FULL
)

/** The window extensions version from which WindowManager answers `getCurrentWindowLayoutInfo`. */
private const val CURRENT_LAYOUT_EXTENSION = 9
