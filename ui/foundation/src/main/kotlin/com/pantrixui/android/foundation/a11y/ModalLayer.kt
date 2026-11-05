package com.pantrixui.android.foundation.a11y

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Says that [content] is a modal overlay's: something shown over the app that takes its keys and its clicks until it
 * closes, as a dialog and a sheet do. While it is composed,
 * [com.pantrixui.android.foundation.theme.PantrixTheme.isUnderModal] is true for everything else in the window and
 * false in [content]. An overlay opened later lies over an earlier one, whose content is under a modal from then on.
 *
 * Pantrix's own modal overlays say so themselves. An app's own, built on `Dialog`, puts what it shows in this, around
 * the `Dialog` or inside it, so that what it covers stops looking focused: under a modal the focus stays where it was,
 * to be there again when the modal closes, and a focus ring is drawn only where a key would reach it. That `Dialog`
 * is a window of its own: [com.pantrixui.android.foundation.testing.pantrixAutomationRoot] on the root of what it
 * shows lets its test tags reach UI automation.
 *
 * The window is the one of the outermost theme around the call: a theme inside another is in the same window, and two
 * themes side by side are in two.
 */
@Composable
public fun PantrixModalLayer(content: @Composable () -> Unit) {
    val layers = LocalModalLayers.current
    val layer = remember { ModalLayer() }
    DisposableEffect(layers, layer) {
        layers.show(layer)
        onDispose { layers.hide(layer) }
    }
    CompositionLocalProvider(LocalModalLayer provides layer, content = content)
}

/** One modal overlay, told from the others by being itself. */
internal class ModalLayer

/** The modal overlays shown in one window, in the order they were opened. */
@Stable
internal class ModalLayers {
    private val shown = mutableStateListOf<ModalLayer>()

    fun show(layer: ModalLayer) {
        shown += layer
    }

    fun hide(layer: ModalLayer) {
        shown -= layer
    }

    /**
     * Whether an overlay is shown over the content of [layer], and over the app's own where [layer] is null: any at
     * all lies over the app, and one opened later lies over an overlay. An overlay that is not among the shown yet is
     * about to be the latest of them, and nothing lies over it.
     */
    fun isOver(layer: ModalLayer?): Boolean {
        if (layer == null) return shown.isNotEmpty()
        val place = shown.indexOf(layer)
        return place != -1 && place < shown.lastIndex
    }
}

/**
 * The overlays of the window the content is in. The outermost theme stands for its window and gives its content a set
 * of its own; where no theme is around the content, it is this one, shared.
 */
internal val LocalModalLayers: ProvidableCompositionLocal<ModalLayers> = staticCompositionLocalOf { ModalLayers() }

/** The overlay the content is in, and null in the app's own content. */
internal val LocalModalLayer: ProvidableCompositionLocal<ModalLayer?> = staticCompositionLocalOf { null }

/** Whether a modal overlay is shown over the content this is read in. */
@Composable
@ReadOnlyComposable
internal fun isUnderModalLayer(): Boolean = LocalModalLayers.current.isOver(LocalModalLayer.current)
