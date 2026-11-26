package com.pantrixui.android.components.data.codeeditor

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.WindowInfo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlin.math.roundToInt

/**
 * Where the row of keys is laid out at the editor's foot, in pixels: how far down the window its foot is, and how far
 * down the editor's column its top is, which is as far as it can go up over the code.
 */
@Stable
internal class RowPlace {
    var foot: Int by mutableIntStateOf(0)
    var top: Int by mutableIntStateOf(0)
}

/**
 * Lays the row out at the editor's foot, and draws it as far above that as a phone's [keyboard] covers its foot: on
 * the keyboard's top edge, over the code. A scrolled page has the editor's foot under the keyboard where the editor is
 * taller than the room above it, and the row there could not be reached.
 *
 * The keyboard is the window's: the window is laid out under it, as an edge-to-edge window is, and tells Compose how
 * much of it the keyboard covers (`WindowInsets.ime`). Where it tells nothing, the row stays at the foot. Only where
 * the row is drawn moves, not where it is laid out: the editor is as tall as it was, and where the row stands does not
 * change what it stands over.
 */
internal fun Modifier.aboveTheKeyboard(
    place: RowPlace,
    keyboard: WindowInsets,
    window: WindowInfo
): Modifier = this
    .onGloballyPositioned { laid ->
        place.foot = (laid.positionInWindow().y + laid.size.height).roundToInt()
        place.top = laid.positionInParent().y.roundToInt()
    }
    .offset { IntOffset(0, -rowLift(place.foot, place.top, window.containerSize.height, keyboard.getBottom(this))) }

/**
 * How far up a row whose foot is [foot] pixels down a window [windowHeight] tall is drawn, where a keyboard covers the
 * window's last [keyboard] pixels: as far as puts its foot on the keyboard's top edge, and no more than [room].
 */
internal fun rowLift(
    foot: Int,
    room: Int,
    windowHeight: Int,
    keyboard: Int
): Int {
    if (keyboard <= 0 || windowHeight <= 0) return 0
    return (foot - (windowHeight - keyboard)).coerceIn(0, room.coerceAtLeast(0))
}

/**
 * The room the row takes under the code, as a page that scrolls is to keep it when it shows the caret: the row's
 * height while it stands, and nothing while it does not.
 */
internal fun rowRoom(
    engine: CodeEditorEngine,
    density: Density
): PaddingValues = PaddingValues(bottom = with(density) { engine.rowHeight.toDp() })

/**
 * Has the lines and a page around the editor show the caret, with the row's room under it, each time a phone's
 * [keyboard] has come up or changed its height and stays so for a moment. A page that scrolls keeps what has the
 * focus on the screen as the keyboard takes its room, by its own means and not by asking: the caret's line is kept
 * above the keyboard, and the row, which stands on the keyboard, would be drawn over it.
 */
@Composable
internal fun ShowsTheCaretOverTheKeyboard(
    engine: CodeEditorEngine,
    keyboard: WindowInsets
) {
    val density = LocalDensity.current
    LaunchedEffect(engine, keyboard, density) {
        snapshotFlow { keyboard.getBottom(density) }.collectLatest { height ->
            if (height > 0) {
                delay(KEYBOARD_SETTLES_MS)
                engine.showCaret()
            }
        }
    }
}

/** Asks the lines, and a page around the editor, to show the caret's place in the field, once the field is laid out. */
internal suspend fun CodeEditorEngine.showCaret() {
    val layout = windowLaid?.layout ?: return
    val caret = field.selection.end.coerceIn(0, layout.layoutInput.text.length)
    caretRequester.bringIntoView(layout.getCursorRect(caret))
}

/** How long a keyboard's height stays the same before it is taken to have come to rest: its sliding in has ended. */
private const val KEYBOARD_SETTLES_MS = 120L
