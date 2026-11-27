package com.pantrixui.android.samples.material3

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/**
 * The sample's app: a Material screen and a Pantrix screen side by side, drawn from one theme. It starts as a Material
 * app, its brand's scheme in the system's light or dark, and its controls switch the theme it is written in and the
 * dark. The system bars' icons follow the dark too: the outermost Pantrix theme, the one `PantrixThemeFromMaterial`
 * makes or Pantrix's own, sets them.
 */
@Composable
fun Material3SampleApp() {
    var source by remember { mutableStateOf(ThemeSource.Material) }
    val systemDark = isSystemInDarkTheme()
    var dark by remember { mutableStateOf(systemDark) }
    SampleThemes(source = source, dark = dark) {
        SampleScreen(
            source = source,
            onSourceChange = { source = it },
            dark = dark,
            onDarkChange = { dark = it }
        )
    }
}
