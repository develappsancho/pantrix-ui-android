package com.pantrixui.android.components.container.supportingpane

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * What a [PantrixSupportingPaneScaffold] shows: whether its supporting pane stands beside the main content, whether it
 * is open over the main content where there is no room beside it, and how wide it was dragged. An app reads it,
 * changes it, and keeps it across a change of configuration and a process's death: [rememberSupportingPaneState]
 * saves it.
 *
 * ```
 * val comments = rememberSupportingPaneState()
 * PantrixSupportingPaneScaffold(
 *     state = comments,
 *     main = { Document(onComments = { comments.show() }) },
 *     supporting = { Comments() }
 * )
 * ```
 *
 * The two are kept apart. Where the room has space for both, the supporting pane stands beside the main content from
 * the start, until [hide] puts it away. Where it has not, the supporting pane is closed until [show] opens it. So a
 * window made narrower does not open a sheet over the main content by itself, and a supporting pane open over the main
 * content stays in view, beside it, as the window is made wider.
 *
 * @param initiallyShownBeside whether the supporting pane stands beside the main content at first, where there is
 *   room for both.
 */
@Stable
public class SupportingPaneState(initiallyShownBeside: Boolean = true) {
    /** Whether the supporting pane stands beside the main content where the room has space for both. */
    public var isShownBeside: Boolean by mutableStateOf(initiallyShownBeside)
        private set

    /**
     * Whether the supporting pane is open where there is no room beside the main content: in a sheet over it, or in
     * its place, as the scaffold's presentation says. Closed at first.
     */
    public var isOpenOver: Boolean by mutableStateOf(false)
        private set

    /**
     * How wide the supporting pane was made by its handle beside the main content, or [Dp.Unspecified] while it is as
     * wide as the scaffold's style says. Kept with the rest of the state, and set by an app that remembers a reader's
     * width itself.
     */
    public var supportingWidth: Dp by mutableStateOf(Dp.Unspecified)

    /**
     * Whether the scaffold's room has space for the supporting pane beside the main content, as it was last laid out;
     * null before the scaffold has laid out its room.
     */
    internal var isBeside: Boolean? by mutableStateOf(null)

    /**
     * Whether the supporting pane is in view as the scaffold's room stands: beside the main content, or over it.
     * Before the scaffold has laid out its room, whether it is to be in view wherever the room puts it.
     */
    public val isShown: Boolean
        get() = when (isBeside) {
            true -> isShownBeside
            false -> isOpenOver
            null -> isShownBeside && isOpenOver
        }

    /**
     * Shows the supporting pane: beside the main content where there is room, over it where there is not. Called
     * before the scaffold has laid out its room, as at a screen's start, it shows the pane wherever the room puts it.
     */
    public fun show() {
        if (isBeside != false) isShownBeside = true
        if (isBeside != true) isOpenOver = true
    }

    /**
     * Hides the supporting pane: beside the main content where there is room, and closes it over the main content
     * where there is not. What the back button, the back gesture and Escape do while it is open over the main
     * content. Called before the scaffold has laid out its room, it hides the pane wherever the room puts it.
     */
    public fun hide() {
        if (isBeside != false) isShownBeside = false
        if (isBeside != true) isOpenOver = false
    }

    /** The room grew to have space beside the main content: a supporting pane open over it stays in view, beside. */
    internal fun cameBeside() {
        if (isOpenOver) {
            isShownBeside = true
            isOpenOver = false
        }
    }

    /** Saves the state as whether the supporting pane is shown beside, open over, and its width in dp. */
    public companion object {
        /** What [rememberSupportingPaneState] saves a state with. */
        public val Saver: Saver<SupportingPaneState, *> = listSaver(
            save = { listOf(it.isShownBeside, it.isOpenOver, it.supportingWidth.value) },
            restore = { saved ->
                SupportingPaneState(initiallyShownBeside = saved[0] as Boolean).apply {
                    isOpenOver = saved[1] as Boolean
                    supportingWidth = (saved[2] as Number).toFloat().dp
                }
            }
        )
    }
}

/**
 * A [SupportingPaneState] remembered and saved, so that whether the supporting pane is shown, and its width, come back
 * after a change of configuration and a process's death.
 *
 * @param initiallyShownBeside whether the supporting pane stands beside the main content at first, where there is
 *   room for both.
 */
@Composable
public fun rememberSupportingPaneState(initiallyShownBeside: Boolean = true): SupportingPaneState =
    rememberSaveable(saver = SupportingPaneState.Saver) { SupportingPaneState(initiallyShownBeside) }
