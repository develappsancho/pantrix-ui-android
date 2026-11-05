package com.pantrixui.android.foundation.adaptive

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.WindowInfo
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.isSpecified
import kotlin.math.roundToInt

/**
 * A window whose size the test sets, as Android sets the real one's. Provided as `LocalWindowInfo`, it is what
 * the theme's window reads: a test resizes the window by setting [size].
 */
internal class ResizableWindowInfo(size: DpSize) : WindowInfo {
    var size: DpSize by mutableStateOf(size)

    override val isWindowFocused: Boolean get() = true

    override val containerDpSize: DpSize get() = size

    override val containerSize: IntSize
        get() = if (size.isSpecified) {
            IntSize(size.width.value.roundToInt(), size.height.value.roundToInt())
        } else {
            IntSize.Zero
        }
}
