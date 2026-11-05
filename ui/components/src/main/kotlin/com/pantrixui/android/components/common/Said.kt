package com.pantrixui.android.components.common

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics

/**
 * [words], said politely to a screen reader as they change, and shown to no one: how many commands a search left, how
 * many files a drop zone took.
 */
@Composable
internal fun Said(words: String) {
    Box(
        Modifier.semantics {
            liveRegion = LiveRegionMode.Polite
            contentDescription = words
        }
    )
}
