package com.pantrixui.android.components.data.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.common.underAPointer
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.selection.rememberPartTestTag
import com.pantrixui.android.components.overlay.tooltip.PantrixTooltip
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.platform.rememberPantrixClipboard
import com.pantrixui.android.foundation.primitives.pantrixPressIndicationWithColor
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * What the button that copies is drawn in.
 *
 * @property container The fill behind the button: the view's own, so that what passes under the button is covered.
 * @property ink What a pointer's mark and a press are drawn in.
 * @property mark What the button's icon is drawn in.
 * @property ring What the focus ring is drawn in.
 */
@Immutable
internal class CopyColors(
    val container: Color,
    val ink: Color,
    val mark: Color,
    val ring: Color
)

/**
 * What the view the button copies is, and what the button looks like in it.
 *
 * @property component The view's name, as its presses are reported: the copy is that component's `copy` event.
 * @property clipLabel What the copied text is called on a clipboard that names what it holds: a name, the same in
 *   every language.
 * @property tag The view's automation tag, which the button's own is built from and its copy is reported under.
 * @property tagKey The view's own key, or null when it has none: the button is its part `Button_copy`.
 * @property colors What the button is drawn in.
 * @property iconSize The width and height of the icon.
 */
@Immutable
internal class CopyLook(
    val component: String,
    val clipLabel: String,
    val tag: String?,
    val tagKey: String?,
    val colors: CopyColors,
    val iconSize: Dp
)

/**
 * The button of a view that copies what the view shows: all of it, as [text] gives it when the button is pressed.
 * For a moment after a copy it shows a tick and says so to a screen reader, unless the system shows every copy
 * itself.
 *
 * @param text what is copied, asked for at the press.
 * @param onCopy told whether the text got to the clipboard.
 * @param modifier where the view puts the button.
 */
@Composable
internal fun CopyButton(
    text: () -> String,
    look: CopyLook,
    onCopy: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier
) {
    val paint = look.colors
    val strings = PantrixTheme.strings
    val analytics = PantrixTheme.analytics
    val screen = LocalTestScope.current
    val clipboard = rememberPantrixClipboard()
    val scope = rememberCoroutineScope()
    val source = remember { MutableInteractionSource() }
    val shape = PantrixTheme.shapes.sm
    var copied by remember { mutableStateOf(false) }
    // How many copies got there: the tick's moment starts again with each.
    var copies by remember { mutableIntStateOf(0) }
    LaunchedEffect(copies) {
        if (copied) {
            delay(COPIED_MILLIS)
            copied = false
        }
    }

    suspend fun copy() {
        val done = clipboard.copyText(text(), label = look.clipLabel)
        analytics.track(PantrixUiEvent(look.component, COPY, look.tag, screen, mapOf("copied" to "$done")))
        // Said again where it still stands as copied: TalkBack is told of a change of words.
        if (done && copied) {
            copied = false
            // The first copy's moment is over: left to run, it would take the second's tick away.
            copies++
            delay(SAID_AGAIN_MILLIS)
        }
        copied = done
        if (done) copies++
        onCopy?.invoke(done)
    }

    // Where the button stands is the box's: a tooltip's modifier is its label's.
    Box(modifier = modifier) {
        PantrixTooltip(text = if (copied) strings.copied else strings.copy) {
            Box(
                modifier = Modifier
                    .pantrixTestTag(rememberPartTestTag(look.tag, look.tagKey, part = "Button", key = COPY))
                    .size(COPY_SIZE)
                    .focusRing(source, shape, paint.ring, PantrixTheme.platform.focusRingWidth, inset = true)
                    .clip(shape)
                    .background(paint.container)
                    .underAPointer(source, paint.ink)
                    .clickable(
                        interactionSource = source,
                        indication = pantrixPressIndicationWithColor(paint.ink),
                        role = Role.Button,
                        onClick = { scope.launch { copy() } }
                    )
                    .semantics {
                        contentDescription = if (copied) strings.copied else strings.copy
                        // Where the system shows every copy itself it is not said a second time.
                        if (copied && !clipboard.traits.announcedBySystem) liveRegion = LiveRegionMode.Polite
                    },
                contentAlignment = Alignment.Center
            ) {
                PantrixIcon(
                    imageVector = if (copied) PantrixIcons.Check else PantrixIcons.Copy,
                    contentDescription = null,
                    size = look.iconSize,
                    tint = paint.mark
                )
            }
        }
    }
}

/**
 * How long the button has its own name between two copies: longer than the tenth of a second Android gathers changes
 * for before it tells a screen reader.
 */
private const val SAID_AGAIN_MILLIS = 200L

/** How wide and how tall the button that copies is. */
internal val COPY_SIZE: Dp = 28.dp

/** How far the button that copies stands from the view's edge, and what is beside it from the button. */
internal val COPY_INSET: Dp = 4.dp

/** The room the button takes from a view's corner, down and across: itself, and what is between it and the edge. */
internal val COPY_ROOM: Dp = COPY_SIZE + COPY_INSET

/** How long the button that copies shows that it did. */
private const val COPIED_MILLIS = 2000L
private const val COPY = "copy"
