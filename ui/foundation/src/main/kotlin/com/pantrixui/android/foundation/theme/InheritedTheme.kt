package com.pantrixui.android.foundation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocal
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.luminance
import com.pantrixui.android.foundation.a11y.PantrixPlatform
import com.pantrixui.android.foundation.adaptive.PantrixLayouts
import com.pantrixui.android.foundation.l10n.LocalPantrixLocale
import com.pantrixui.android.foundation.l10n.LocalPantrixStrings
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.l10n.PantrixStrings
import com.pantrixui.android.foundation.theme.preset.DesignPreset
import com.pantrixui.android.foundation.token.color.LocalPantrixColors
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.color.rememberPantrixColors
import com.pantrixui.android.foundation.token.spacing.PantrixSpacing
import com.pantrixui.android.foundation.token.typography.LocalPantrixTypography
import com.pantrixui.android.foundation.token.typography.PantrixTypography

/**
 * What a theme was given that its content cannot read back from it: the three values it scales by its density before
 * it hands them on, its spacing, its layout measures and its conventions, the type scale it writes in its language, and
 * the preset its look is built on.
 *
 * A theme inside another takes from the one around it whatever it is not given itself, so that
 * `PantrixTheme(darkTheme = true) { … }` around a dark part of a light screen changes the colours and nothing else:
 * the conventions the app told its theme, the language and the place its events are reported to stay the app's. Most
 * of a theme's values are handed on as they were given, and the theme inside reads them where they are. The three
 * are handed on scaled, and a theme that took them so would scale them a second time: it takes them from here, as
 * they were given, and scales them by its own density. So it is with the type, which an English part of a Turkish page
 * writes in its own language. And the colours say nothing of the set they are one half of: the preset is what a dark
 * part of a brand's light theme asks for the brand's dark colours.
 *
 * @property spacing The spacing the theme was given, before its density.
 * @property layouts The layout measures the theme was given, before its density.
 * @property platform The conventions the theme was given, before its density.
 * @property typography The type scale the theme was given, before its language.
 * @property writtenTypography The type scale the theme hands on: [typography] in its language.
 * @property preset The preset the look in effect is built on, and null where it is built on none: a theme's own, or
 * the one of the theme around it where it names none.
 */
@Immutable
internal class ThemeAsGiven(
    val spacing: PantrixSpacing,
    val layouts: PantrixLayouts,
    val platform: PantrixPlatform,
    val typography: PantrixTypography,
    val writtenTypography: PantrixTypography,
    val preset: DesignPreset?
)

/** What the nearest theme around a call was given, and null where there is no theme around it. */
internal val LocalPantrixThemeAsGiven: ProvidableCompositionLocal<ThemeAsGiven?> = staticCompositionLocalOf { null }

/**
 * What [local] holds where this call is inside a theme, and null where it is in none: what a theme inside another
 * takes for a value it is not given. Outside a theme a local holds its own default, which is nothing to inherit.
 */
@Composable
@ReadOnlyComposable
internal fun <T> inherited(local: CompositionLocal<T>): T? =
    if (LocalPantrixThemeAsGiven.current != null) local.current else null

/**
 * The value the theme around this call has, read from the local named first; where no theme is around the call, what
 * the braces give. It is the default of a value a theme hands on as it was given: a theme inside another takes it
 * from the one around it, and a theme that stands alone makes its own.
 */
@Composable
internal inline fun <T : Any> inheritedOr(
    local: CompositionLocal<T>,
    otherwise: @Composable () -> T
): T = inherited(local) ?: otherwise()

/**
 * What the theme around this call was given for the value named first, before that theme scaled it; where no theme is
 * around the call, what the braces give. It is the default of the spacing, the layout measures and the conventions,
 * which the theme inside scales by its own density.
 */
@Composable
internal inline fun <T> asGivenOr(
    given: (ThemeAsGiven) -> T,
    otherwise: @Composable () -> T
): T {
    val around = LocalPantrixThemeAsGiven.current
    return if (around != null) given(around) else otherwise()
}

/**
 * The type scale the theme around this call was given, before that theme wrote it in its language: the theme inside
 * writes it in its own. Where something between the two provides another scale it is that one, and where no theme is
 * around the call, what the braces give.
 */
@Composable
internal inline fun inheritedTypographyOr(otherwise: @Composable () -> PantrixTypography): PantrixTypography {
    val around = LocalPantrixThemeAsGiven.current ?: return otherwise()
    val inEffect = LocalPantrixTypography.current
    return if (inEffect == around.writtenTypography) around.typography else inEffect
}

/**
 * Whether the theme around this call is dark, and whether the system is where no theme is around it: a theme inside
 * a dark one is dark unless it is told otherwise, whatever the system is set to.
 */
@Composable
@ReadOnlyComposable
internal fun inheritedDarkThemeOrSystem(): Boolean = inherited(LocalPantrixColors)?.isDark() ?: isSystemInDarkTheme()

/**
 * The colours of the theme around this call where they are as dark as [darkTheme] asks. A theme inside another keeps
 * its colours, a brand's among them, unless it is told to be dark in a light one or light in a dark one.
 *
 * Told so, it takes the set of that kind from the preset the look around it is built on: a dark part of a brand's
 * light theme is in the brand's dark colours. Where the look is built on no preset, and where no theme is around the
 * call, the set is Pantrix's own.
 */
@Composable
internal fun inheritedColorsOrOwn(darkTheme: Boolean): PantrixColors {
    val around = inherited(LocalPantrixColors)
    val preset = inheritedPreset()
    return when {
        around != null && around.isDark() == darkTheme -> around
        preset != null -> rememberPantrixColors(preset, darkTheme)
        else -> rememberPantrixColors(darkTheme)
    }
}

/** The preset the look around this call is built on, and null where it is built on none or no theme is around it. */
@Composable
@ReadOnlyComposable
internal fun inheritedPreset(): DesignPreset? = LocalPantrixThemeAsGiven.current?.preset

/**
 * The strings of the theme around this call where its language is [locale], and [locale]'s own where it is another
 * or no theme is around it: strings an app gave its theme are kept inside it, and a theme given another language
 * takes that language's.
 */
@Composable
@ReadOnlyComposable
internal fun inheritedStringsOr(locale: PantrixLocale): PantrixStrings =
    if (inherited(LocalPantrixLocale) == locale) LocalPantrixStrings.current else PantrixStrings.forLocale(locale)

/** Whether these are the colours of a dark theme: its backdrop is nearer black than white. */
internal fun PantrixColors.isDark(): Boolean = background.luminance() < HALF_LUMINANCE

private const val HALF_LUMINANCE = 0.5f
