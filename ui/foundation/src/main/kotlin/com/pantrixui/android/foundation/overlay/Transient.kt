package com.pantrixui.android.foundation.overlay

import android.view.KeyEvent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.KeyInputModifierNode
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalView
import androidx.core.view.ViewCompat

/**
 * Says that something has come up by itself over the window, as a tooltip does: a thing no one opened, which takes no
 * focus, and which has to go as lightly as it came. While it is [shown]:
 *
 * - **Escape puts it away**, wherever in the window the focus is. The key was pressed for it and goes no further: to
 *   no control, and to no host that would hear it as back. What a pointer or the focus brought up is dismissed without
 *   moving either (WCAG 1.4.13).
 * - **The next one puts it away.** One such thing is shown in a window at a time: a second one, brought up by the
 *   keyboard's focus while a pointer rests somewhere else, takes the place of the first.
 *
 * Either way [onDismiss] is called, and the caller stops showing it.
 *
 * Escape is heard at a root of the window's content: the outermost `PantrixTheme`'s, and in an overlay that is a
 * window of its own, the node that carries [pantrixTransientsRoot]. A key reaches a root from wherever the focus is
 * under it, and while nothing under it has the focus the root hears the keys nothing in its window took.
 *
 * @param shown whether it is up.
 * @param onDismiss called for Escape, and when another transient comes up in the window.
 */
@Composable
public fun PantrixTransient(
    shown: Boolean,
    onDismiss: () -> Unit
) {
    val transients = LocalTransients.current
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    val transient = remember { Transient { currentOnDismiss() } }
    DisposableEffect(transients, transient, shown) {
        if (shown) transients.show(transient)
        onDispose { transients.hide(transient) }
    }
}

/**
 * Makes this node a root at which Escape is heard for the window's transients: pressed anywhere under it, the key
 * puts away what [PantrixTransient] says is shown, before any control under this node hears it, and goes no further.
 * With nothing shown the key is not this node's, and goes on as if this were not here.
 *
 * The outermost `PantrixTheme` is such a root for the app's own content. An overlay that takes the keyboard for
 * itself, a dialog or a popover, is a window of its own: it puts this on the node that holds what it shows, and a key
 * pressed in it reaches nothing of the app under it. An overlay of the app's own puts
 * [com.pantrixui.android.foundation.testing.pantrixAutomationRoot] on that node too: the theme's mark does not reach
 * its window, and its test tags reach UI automation through that one.
 *
 * A key reaches a control that has the focus, and what stands around it. Under a root where no control has it, as in
 * a dialog that a touch opened, the root listens for the keys that nothing in its window took. A dialog's window asks
 * its listeners before it takes Escape for itself: what is up goes, and the dialog stays. A popover's window, where
 * back closes it, takes Escape before anything it shows is asked: it closes at once, and what was up in it goes with
 * it.
 *
 * A root is also where the overlays opened from under it hear where the user was: the last press under it, and the
 * control under it that has the focus, where a key was pressed after that press. A dialog on a foldable opens in the
 * half of the fold it was opened from (`OverlayWindow.openedFrom`). The root looks at each press and each key before
 * what is under it does, and takes neither.
 */
public fun Modifier.pantrixTransientsRoot(): Modifier =
    this.then(TransientsRootElement).tellingOpeners().hearingEscapeWithNoFocus()

/** One thing that has come up by itself, and how it is put away. */
internal class Transient(val dismiss: () -> Unit)

/** What has come up by itself in one window: one thing at a time. */
@Stable
internal class Transients {
    /** What is up, and null while nothing is. */
    var shown: Transient? by mutableStateOf(null)
        private set

    /** [transient] has come up. What was up before it goes. */
    fun show(transient: Transient) {
        val before = shown
        shown = transient
        before?.dismiss()
    }

    /** [transient] is no longer up. */
    fun hide(transient: Transient) {
        if (shown === transient) shown = null
    }

    /** Puts away what is up, and says whether anything was. */
    fun dismiss(): Boolean {
        val up = shown ?: return false
        up.dismiss()
        return true
    }
}

/**
 * The transients of the window the content is in. The outermost theme stands for its window and gives its content a
 * set of its own; where no theme is around the content, it is this one, shared, and no root hears Escape for it.
 */
internal val LocalTransients: ProvidableCompositionLocal<Transients> = staticCompositionLocalOf { Transients() }

/**
 * Lets Escape be heard at a root while nothing under it has the focus, where a key reaches no content at all.
 *
 * A key that nothing in the window takes is handed to the view's listeners for it before the system falls back on
 * it: where the device's key map says so, an Escape that nobody took is back, and the screen is left. In touch mode
 * nothing has the focus, so that is where Escape is heard: the root takes no focus for it, which would bring the
 * window out of touch mode. The listener is androidx.core's, which Android has from API 28 and the library keeps
 * below it.
 */
internal fun Modifier.hearingEscapeWithNoFocus(): Modifier = composed {
    val view = LocalView.current
    val transients = LocalTransients.current
    DisposableEffect(view, transients) {
        // The lifting of an Escape that put something away is no Escape of the system's either.
        var taken = false
        val listener = ViewCompat.OnUnhandledKeyEventListenerCompat { _, event ->
            if (event.keyCode != KeyEvent.KEYCODE_ESCAPE) {
                false
            } else if (event.action == KeyEvent.ACTION_DOWN) {
                taken = transients.dismiss()
                taken
            } else {
                taken.also { taken = false }
            }
        }
        ViewCompat.addOnUnhandledKeyEventListener(view, listener)
        onDispose { ViewCompat.removeOnUnhandledKeyEventListener(view, listener) }
    }
    this
}

private data object TransientsRootElement : ModifierNodeElement<TransientsRootNode>() {
    override fun create(): TransientsRootNode = TransientsRootNode()

    override fun update(node: TransientsRootNode) = Unit

    override fun InspectorInfo.inspectableProperties() {
        name = "pantrixTransientsRoot"
    }
}

private class TransientsRootNode :
    Modifier.Node(),
    KeyInputModifierNode,
    CompositionLocalConsumerModifierNode {
    override fun onPreKeyEvent(event: androidx.compose.ui.input.key.KeyEvent): Boolean =
        event.type == KeyEventType.KeyDown && event.key == Key.Escape && currentValueOf(LocalTransients).dismiss()

    override fun onKeyEvent(event: androidx.compose.ui.input.key.KeyEvent): Boolean = false
}
