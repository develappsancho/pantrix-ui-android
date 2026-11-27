package com.pantrixui.android.samples.material3

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.graphics.Color
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.material3.MaterialThemeFromPantrix
import com.pantrixui.android.material3.PantrixThemeFromMaterial

/** Which theme the app is written in: the other is made of it through the bridge. */
enum class ThemeSource {
    /** A Material app's own theme, its brand's scheme: Pantrix's components take it. */
    Material,

    /** Pantrix's own theme: Material's components take it. */
    Pantrix
}

/**
 * The app's two themes, made of one: [source]'s, as dark as [dark], and the other one made of it. Inside [content]
 * both a `MaterialTheme` and a `PantrixTheme` stand, so that each screen is written in its own system's components
 * and both read alike. When [source] changes, [content] moves into the other theme with what it holds: the screen
 * changes its look, not its values.
 */
@Composable
fun SampleThemes(
    source: ThemeSource,
    dark: Boolean,
    content: @Composable () -> Unit
) {
    val currentContent by rememberUpdatedState(content)
    val screen = remember { movableContentOf { currentContent() } }
    when (source) {
        ThemeSource.Material -> MaterialTheme(colorScheme = if (dark) BRAND_DARK else BRAND_LIGHT) {
            PantrixThemeFromMaterial(screen)
        }

        ThemeSource.Pantrix -> PantrixTheme(darkTheme = dark) {
            MaterialThemeFromPantrix(screen)
        }
    }
}

/** The brand's light scheme: a teal, as Material's theme builder makes it of one colour. */
internal val BRAND_LIGHT: ColorScheme = lightColorScheme(
    primary = Color(0xFF006A6A),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF9CF1F0),
    onPrimaryContainer = Color(0xFF002020),
    inversePrimary = Color(0xFF80D5D4),
    secondary = Color(0xFF4A6363),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCCE8E7),
    onSecondaryContainer = Color(0xFF051F1F),
    tertiary = Color(0xFF4B607C),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD3E4FF),
    onTertiaryContainer = Color(0xFF041C35),
    background = Color(0xFFF4FBFA),
    onBackground = Color(0xFF161D1D),
    surface = Color(0xFFF4FBFA),
    onSurface = Color(0xFF161D1D),
    surfaceVariant = Color(0xFFDAE5E4),
    onSurfaceVariant = Color(0xFF3F4948),
    inverseSurface = Color(0xFF2B3231),
    inverseOnSurface = Color(0xFFECF2F1),
    outline = Color(0xFF6F7979),
    outlineVariant = Color(0xFFBEC9C8),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEFF5F4),
    surfaceContainer = Color(0xFFE9EFEE),
    surfaceContainerHigh = Color(0xFFE3E9E8),
    surfaceContainerHighest = Color(0xFFDDE4E3)
)

/** The brand's dark scheme, the same teal's dark tones. */
internal val BRAND_DARK: ColorScheme = darkColorScheme(
    primary = Color(0xFF80D5D4),
    onPrimary = Color(0xFF003737),
    primaryContainer = Color(0xFF004F4F),
    onPrimaryContainer = Color(0xFF9CF1F0),
    inversePrimary = Color(0xFF006A6A),
    secondary = Color(0xFFB0CCCB),
    onSecondary = Color(0xFF1B3534),
    secondaryContainer = Color(0xFF324B4B),
    onSecondaryContainer = Color(0xFFCCE8E7),
    tertiary = Color(0xFFB3C8E8),
    onTertiary = Color(0xFF1C314B),
    tertiaryContainer = Color(0xFF334863),
    onTertiaryContainer = Color(0xFFD3E4FF),
    background = Color(0xFF0E1514),
    onBackground = Color(0xFFDDE4E3),
    surface = Color(0xFF0E1514),
    onSurface = Color(0xFFDDE4E3),
    surfaceVariant = Color(0xFF3F4948),
    onSurfaceVariant = Color(0xFFBEC9C8),
    inverseSurface = Color(0xFFDDE4E3),
    inverseOnSurface = Color(0xFF2B3231),
    outline = Color(0xFF889392),
    outlineVariant = Color(0xFF3F4948),
    surfaceContainerLowest = Color(0xFF090F0F),
    surfaceContainerLow = Color(0xFF161D1D),
    surfaceContainer = Color(0xFF1A2121),
    surfaceContainerHigh = Color(0xFF252B2B),
    surfaceContainerHighest = Color(0xFF2F3636)
)
