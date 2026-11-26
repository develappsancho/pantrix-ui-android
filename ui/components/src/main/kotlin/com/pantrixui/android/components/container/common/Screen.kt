package com.pantrixui.android.components.container.common

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.minus
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.foundation.a11y.scrollPadding
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * What a screen tells beyond itself as it comes into the composition: the theme's analytics that it is shown, where it
 * has a [tagKey].
 *
 * @param component the screen's component, the event's.
 * @param tag the screen's own tag, the event's.
 * @param outer the test scope the screen stands in, the event's screen.
 */
@Composable
internal fun ScreenShown(
    component: String,
    tagKey: String?,
    tag: String,
    outer: String?
) {
    if (tagKey != null) {
        val analytics = PantrixTheme.analytics
        LaunchedEffect(tag) {
            analytics.track(PantrixUiEvent(component = component, action = "show", testTag = tag, screen = outer))
        }
    }
}

/**
 * [content] inside the screen's [TestScope], where the screen has a key: the app's components there are named inside
 * it.
 */
@Composable
internal fun Scoped(
    tagKey: String?,
    content: @Composable () -> Unit
) {
    if (tagKey == null) content() else TestScope(tagKey, content)
}

/**
 * What a bar along the bottom, [foot] high, covers of a column that ends above the keyboard: its room, less what the
 * keyboard takes, and never below nought. With the keyboard up the column ends above it and the bar is behind it.
 * Left in, the column would jump by the bar's room as one starts typing in a field just above the keyboard. It is
 * read when it is asked for.
 */
@Composable
internal fun behindABar(foot: Dp): PaddingValues = PaddingValues(bottom = foot) - WindowInsets.ime.asPaddingValues()

/**
 * A column that scrolls with [state] and ends above the keyboard. The room of a bar along the bottom, [foot] high, is
 * not taken here but kept inside the scroll, and a field that takes the focus is brought into view over that bar.
 */
@Composable
internal fun Modifier.scrollAboveTheKeyboard(
    state: ScrollState,
    foot: Dp = 0.dp
): Modifier = imePadding().verticalScroll(state).scrollPadding(behindABar(foot))
