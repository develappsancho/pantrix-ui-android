package com.pantrixui.android.components.container.common

import androidx.compose.foundation.focusGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.DpSize
import com.pantrixui.android.foundation.adaptive.BoxWithPantrixWindow
import com.pantrixui.android.foundation.adaptive.LocalPantrixWindow
import com.pantrixui.android.foundation.adaptive.PantrixBreakpoints
import com.pantrixui.android.foundation.adaptive.PantrixWindow
import com.pantrixui.android.foundation.adaptive.WindowHeightClass
import com.pantrixui.android.foundation.adaptive.WindowPosture
import com.pantrixui.android.foundation.adaptive.WindowWidthClass
import com.pantrixui.android.foundation.testing.pantrixTestTag

/**
 * A scaffold's pane: as large as the room the layout gives it, and told that room as its window. TalkBack reads it as
 * one group, named [title] as it comes into view; it is a focus group that gives the focus back to the control that
 * had it last. While a sheet of the scaffold is open over it, it is [behind]: hidden from TalkBack, and the focus
 * coming to it goes into the sheet, [sheetRequester].
 */
@Composable
internal fun ScaffoldPane(
    tag: String?,
    requester: FocusRequester,
    onFocus: (Boolean) -> Unit,
    title: String?,
    behind: Boolean,
    sheetRequester: FocusRequester,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    PaneRoom(
        modifier = modifier
            .pantrixTestTag(tag)
            .semantics {
                isTraversalGroup = true
                if (title != null) paneTitle = title
                if (behind) hideFromAccessibility()
            }
            .onFocusChanged { onFocus(it.hasFocus) }
            .focusRequester(requester)
            // Outside the restorer, so that it is this that the focus coming in asks while the sheet is open.
            .focusProperties { if (behind) onEnter = { sheetRequester.requestFocus() } }
            .focusRestorer()
            .focusGroup(),
        content = content
    )
}

/**
 * A box as large as the room the layout gives it, whose content is told that room as its window, with the posture of
 * the window it is in: a pane's content asks the pane, not the window, as a screen in a window of the pane's size does.
 */
@Composable
internal fun PaneRoom(
    modifier: Modifier,
    content: @Composable () -> Unit
) {
    val window = LocalPantrixWindow.current
    BoxWithPantrixWindow(modifier = modifier, propagateMinConstraints = true) { room ->
        val pane = remember(room, window) { PaneWindow(room, window) }
        CompositionLocalProvider(LocalPantrixWindow provides pane, content = content)
    }
}

/** A pane's room told as a window: its size and classes, and the posture of the [window] the pane is in. */
private class PaneWindow(
    private val room: PantrixWindow,
    private val window: PantrixWindow
) : PantrixWindow {
    override val size: DpSize get() = room.size
    override val widthClass: WindowWidthClass get() = room.widthClass
    override val heightClass: WindowHeightClass get() = room.heightClass
    override val posture: WindowPosture get() = window.posture
    override val breakpoints: PantrixBreakpoints get() = room.breakpoints

    override fun toString(): String =
        "PantrixWindow(size=$size, widthClass=$widthClass, heightClass=$heightClass, posture=$posture)"
}
