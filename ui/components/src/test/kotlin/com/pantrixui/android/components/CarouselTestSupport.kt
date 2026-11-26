package com.pantrixui.android.components

import androidx.compose.runtime.Composable
import com.pantrixui.android.components.data.carousel.CarouselControls
import com.pantrixui.android.components.data.carousel.CarouselStyle
import com.pantrixui.android.foundation.token.style.ProvidePantrixStyles
import com.pantrixui.android.foundation.token.style.pantrixStyles

/** The theme's styles with a carousel's two buttons shown, which Android leaves to a style to ask for. */
private val BUTTONS = pantrixStyles(CarouselStyle.override(CarouselStyle(controls = CarouselControls.Always)))

/**
 * Shows the two buttons of each carousel in [content], for a test of what they do: a swipe turns the slides on
 * Android, and the buttons are shown where a style asks for them.
 */
@Composable
internal fun WithCarouselButtons(content: @Composable () -> Unit) {
    ProvidePantrixStyles(BUTTONS, content)
}
