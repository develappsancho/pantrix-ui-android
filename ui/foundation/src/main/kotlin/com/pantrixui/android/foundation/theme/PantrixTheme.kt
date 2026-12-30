package com.pantrixui.android.foundation.theme

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalViewConfiguration
import com.pantrixui.android.foundation.a11y.LocalModalLayers
import com.pantrixui.android.foundation.a11y.LocalPantrixPlatform
import com.pantrixui.android.foundation.a11y.ModalLayers
import com.pantrixui.android.foundation.a11y.PantrixPlatform
import com.pantrixui.android.foundation.a11y.PantrixViewConfiguration
import com.pantrixui.android.foundation.a11y.isUnderModalLayer
import com.pantrixui.android.foundation.a11y.rememberPantrixPlatform
import com.pantrixui.android.foundation.adaptive.LocalPantrixLayouts
import com.pantrixui.android.foundation.adaptive.LocalPantrixWindow
import com.pantrixui.android.foundation.adaptive.LocalWindowRoot
import com.pantrixui.android.foundation.adaptive.PantrixLayout
import com.pantrixui.android.foundation.adaptive.PantrixLayouts
import com.pantrixui.android.foundation.adaptive.PantrixWindow
import com.pantrixui.android.foundation.adaptive.WindowRoot
import com.pantrixui.android.foundation.adaptive.inheritedPantrixWindow
import com.pantrixui.android.foundation.adaptive.rememberPantrixLayouts
import com.pantrixui.android.foundation.adaptive.rememberPantrixWindow
import com.pantrixui.android.foundation.adaptive.standingForTheWindow
import com.pantrixui.android.foundation.analytics.LocalPantrixAnalytics
import com.pantrixui.android.foundation.analytics.PantrixAnalytics
import com.pantrixui.android.foundation.diagnostics.CheckThemeContrast
import com.pantrixui.android.foundation.diagnostics.CheckThemeStrings
import com.pantrixui.android.foundation.diagnostics.DiagnosticsDesk
import com.pantrixui.android.foundation.diagnostics.LocalDiagnosticsDesk
import com.pantrixui.android.foundation.diagnostics.LocalPantrixDiagnostics
import com.pantrixui.android.foundation.diagnostics.PantrixDiagnostics
import com.pantrixui.android.foundation.diagnostics.rememberDiagnosticsDesk
import com.pantrixui.android.foundation.l10n.LocalPantrixLocale
import com.pantrixui.android.foundation.l10n.LocalPantrixStrings
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.l10n.PantrixStrings
import com.pantrixui.android.foundation.overlay.LocalOpeners
import com.pantrixui.android.foundation.overlay.LocalTransients
import com.pantrixui.android.foundation.overlay.Openers
import com.pantrixui.android.foundation.overlay.Transients
import com.pantrixui.android.foundation.overlay.pantrixTransientsRoot
import com.pantrixui.android.foundation.platform.FollowSystemBars
import com.pantrixui.android.foundation.platform.LocalPantrixHaptics
import com.pantrixui.android.foundation.platform.PantrixHaptics
import com.pantrixui.android.foundation.platform.rememberPlatformHaptics
import com.pantrixui.android.foundation.platform.systemPantrixLocale
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.LocalTestTagPolicy
import com.pantrixui.android.foundation.testing.TestTagPolicy
import com.pantrixui.android.foundation.testing.pantrixAutomationRoot
import com.pantrixui.android.foundation.theme.preset.DesignPreset
import com.pantrixui.android.foundation.token.color.LocalPantrixColors
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.color.rememberPantrixColors
import com.pantrixui.android.foundation.token.density.LocalPantrixDensity
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.foundation.token.density.rememberPantrixDensity
import com.pantrixui.android.foundation.token.elevation.LocalPantrixElevation
import com.pantrixui.android.foundation.token.elevation.PantrixElevation
import com.pantrixui.android.foundation.token.elevation.rememberPantrixElevation
import com.pantrixui.android.foundation.token.iconsize.LocalPantrixIconSizes
import com.pantrixui.android.foundation.token.iconsize.PantrixIconSizes
import com.pantrixui.android.foundation.token.iconsize.rememberPantrixIconSizes
import com.pantrixui.android.foundation.token.motion.LocalPantrixMotion
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.foundation.token.motion.rememberSystemMotion
import com.pantrixui.android.foundation.token.shadow.LocalPantrixShadows
import com.pantrixui.android.foundation.token.shadow.PantrixShadows
import com.pantrixui.android.foundation.token.shadow.rememberPantrixShadows
import com.pantrixui.android.foundation.token.shape.LocalPantrixShapes
import com.pantrixui.android.foundation.token.shape.PantrixShapes
import com.pantrixui.android.foundation.token.shape.rememberPantrixShapes
import com.pantrixui.android.foundation.token.spacing.LocalPantrixSpacing
import com.pantrixui.android.foundation.token.spacing.PantrixSpacing
import com.pantrixui.android.foundation.token.spacing.rememberPantrixSpacing
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.LocalComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.LocalPantrixStyles
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey
import com.pantrixui.android.foundation.token.style.PantrixStyles
import com.pantrixui.android.foundation.token.style.pantrixStyles
import com.pantrixui.android.foundation.token.typography.LocalPantrixTextStyle
import com.pantrixui.android.foundation.token.typography.LocalPantrixTypography
import com.pantrixui.android.foundation.token.typography.PantrixTypography
import com.pantrixui.android.foundation.token.typography.rememberPantrixTypography
import com.pantrixui.android.foundation.token.typography.writtenIn

/**
 * The theme built on [preset], a brand's look in one place: light or dark as the system is.
 *
 * A call lands here by naming a preset. Every other call, `PantrixTheme { … }` among them, is the form that takes
 * [PantrixColors].
 *
 * The theme also tells its content the window it is drawn in, [PantrixTheme.window]: the one Compose reports unless
 * [window] gives another, and inside another theme that theme's. [layouts] are the page's margin and gutter for each
 * class of that window; [PantrixTheme.layout] gives the ones of the class it is in.
 *
 * **Inside another theme** it takes from that one whatever it is not given, as the form that takes [PantrixColors]
 * does. The preset's own, its colours, type, shapes and component overrides, are the preset's, and it is as dark as the
 * theme around it: the preset's dark colours in a dark theme, whatever the system is set to.
 *
 * @param colors the colour roles: [preset]'s, as dark as the theme around it, or as the system where there is none.
 * @param typography the type scale: [preset]'s.
 * @param density the interface density, which the components' air is scaled by: an enclosing theme's, or `Comfortable`.
 * @param shapes the corner radii: [preset]'s.
 * @param motion the durations and easings: an enclosing theme's, or Pantrix's own, with every duration at nought while
 *   the system asks for less motion.
 * @param spacing the spacing scale, before the density scales it: what an enclosing theme was given, or Pantrix's own.
 * @param elevation the depths of the shadows: an enclosing theme's, or Pantrix's own.
 * @param platform the conventions the components follow, their touch target and their focus ring: what an enclosing
 *   theme was given, or the device's, the focus ring thickened while the system is in high contrast.
 * @param componentOverrides the brand's token overrides of single components: [preset]'s.
 * @param styles the style overrides the components take, on top of their presets: an enclosing theme's, or none.
 * @param locale the language the components speak and lay out in: an enclosing theme's, or the system's. Its
 *   `layoutDirection` alone is the direction everything inside the theme is laid out in, over a `LocalLayoutDirection`
 *   provided around the theme: a layout from the right is asked for with a locale written from the right, such as
 *   `PantrixLocale("en", LayoutDirection.Rtl)`. In a language that has both a dotless ı and an i, as Turkish has,
 *   [typography] draws no two letters as one, so that the i of an "fi" keeps its dot.
 * @param strings the components' own words: an enclosing theme's where it speaks [locale]'s language, or Pantrix's pack
 *   for that language.
 * @param testTagPolicy whether the components put their automation tags into the semantics tree: an enclosing theme's,
 *   or `TestTagPolicy.Stable`.
 * @param analytics where the components report what the user does with them: an enclosing theme's, or nowhere
 *   (`PantrixAnalytics.NoOp`).
 * @param haptics what plays the components' haptics: an enclosing theme's, or the device's own.
 * @param diagnostics where the checks of the running screen send their findings, colours that do not read and touch
 *   targets too small among them: an enclosing theme's, or off.
 * @param followSystemBars whether the outermost theme makes the icons of the status bar and the navigation bar follow
 *   its colours rather than the system's dark mode. A theme inside another changes nothing of it. An app that sets them
 *   itself, or whose bars are coloured, turns it off. docs/guide/system-bars/SYSTEM_BARS_GUIDE.md has the whole of it.
 * @param iconSizes the sizes icons are drawn at, which the density does not scale, as it does not scale type: an
 *   enclosing theme's, or Pantrix's own.
 * @param shadows the shadows the components' styles ask a step of, drawn as a page's are: an enclosing theme's, or
 *   Pantrix's own.
 * @param content what the theme is in effect for.
 */
@Composable
public fun PantrixTheme(
    preset: DesignPreset,
    colors: PantrixColors = rememberPantrixColors(preset, darkTheme = inheritedDarkThemeOrSystem()),
    typography: PantrixTypography = preset.typography(),
    density: PantrixDensity = inheritedOr(LocalPantrixDensity) { rememberPantrixDensity() },
    shapes: PantrixShapes = preset.shapes(),
    motion: PantrixMotion = inheritedOr(LocalPantrixMotion) { rememberSystemMotion() },
    spacing: PantrixSpacing = asGivenOr(ThemeAsGiven::spacing) { rememberPantrixSpacing() },
    elevation: PantrixElevation = inheritedOr(LocalPantrixElevation) { rememberPantrixElevation() },
    platform: PantrixPlatform = asGivenOr(ThemeAsGiven::platform) { rememberPantrixPlatform() },
    window: PantrixWindow = inheritedPantrixWindow() ?: rememberPantrixWindow(),
    layouts: PantrixLayouts = asGivenOr(ThemeAsGiven::layouts) { rememberPantrixLayouts() },
    componentOverrides: ComponentTokenOverrides = preset.componentOverrides(),
    styles: PantrixStyles = inheritedOr(LocalPantrixStyles) { PantrixStyles.None },
    locale: PantrixLocale = inheritedOr(LocalPantrixLocale) { systemPantrixLocale() },
    strings: PantrixStrings = inheritedStringsOr(locale),
    testTagPolicy: TestTagPolicy = inheritedOr(LocalTestTagPolicy) { TestTagPolicy.Stable },
    analytics: PantrixAnalytics = inheritedOr(LocalPantrixAnalytics) { PantrixAnalytics.NoOp },
    haptics: PantrixHaptics = inheritedOr(LocalPantrixHaptics) { rememberPlatformHaptics() },
    diagnostics: PantrixDiagnostics = inheritedOr(LocalPantrixDiagnostics) { PantrixDiagnostics.Off },
    followSystemBars: Boolean = true,
    iconSizes: PantrixIconSizes = inheritedOr(LocalPantrixIconSizes) { rememberPantrixIconSizes() },
    shadows: PantrixShadows = inheritedOr(LocalPantrixShadows) { rememberPantrixShadows() },
    content: @Composable () -> Unit
) {
    ProvidePantrixTheme(
        colors = colors,
        typography = typography,
        density = density,
        shapes = shapes,
        motion = motion,
        spacing = spacing,
        elevation = elevation,
        platform = platform,
        window = window,
        layouts = layouts,
        componentOverrides = componentOverrides,
        styles = styles,
        locale = locale,
        strings = strings,
        testTagPolicy = testTagPolicy,
        analytics = analytics,
        haptics = haptics,
        diagnostics = diagnostics,
        preset = preset,
        followSystemBars = followSystemBars,
        iconSizes = iconSizes,
        shadows = shadows,
        content = content
    )
}

/**
 * The theme without a preset, in Pantrix's own look: light or dark as [darkTheme] says, and as the system is when it
 * is left out.
 *
 * `PantrixTheme { … }` lands here, as does every call that names no preset. The form that takes a [DesignPreset] has no
 * default for its preset, so no call fits both.
 *
 * [window] and [layouts] are as in the form that takes a [DesignPreset].
 *
 * **Inside another theme** it takes from that one whatever it is not given: a dark part of a light screen is
 * `PantrixTheme(darkTheme = true) { … }`, and nothing but the colours changes in it. The conventions the app told its
 * theme, the density, the language and its strings, the styles, the place events are reported to and the one findings
 * go to are the outer theme's inside it, and what it is given is its own. It is as dark as the theme around it unless
 * [darkTheme] says otherwise, and keeps that theme's colours while it is. Told to be dark in a light theme, it takes
 * the dark colours of the preset that theme's look is built on, Pantrix's own dark set where it is built on none, or
 * the [colors] it is given. A theme draws no ground: the dark part's own is a surface or a card inside it. Nor is it a
 * layout: what stands in it is laid out by what the theme stands in, as if the theme were not there.
 *
 * @param typography the type scale: an enclosing theme's, or Pantrix's own.
 * @param density the interface density, which the components' air is scaled by: an enclosing theme's, or `Comfortable`.
 * @param shapes the corner radii: an enclosing theme's, or Pantrix's own.
 * @param motion the durations and easings: an enclosing theme's, or Pantrix's own, with every duration at nought while
 *   the system asks for less motion.
 * @param spacing the spacing scale, before the density scales it: what an enclosing theme was given, or Pantrix's own.
 * @param elevation the depths of the shadows: an enclosing theme's, or Pantrix's own.
 * @param platform the conventions the components follow, their touch target and their focus ring: what an enclosing
 *   theme was given, or the device's, the focus ring thickened while the system is in high contrast.
 * @param componentOverrides the brand's token overrides of single components: an enclosing theme's, or none.
 * @param styles the style overrides the components take, on top of their presets: an enclosing theme's, or none.
 * @param locale the language the components speak and lay out in: an enclosing theme's, or the system's. Its
 *   `layoutDirection` alone is the direction everything inside the theme is laid out in, over a `LocalLayoutDirection`
 *   provided around the theme: a layout from the right is asked for with a locale written from the right, such as
 *   `PantrixLocale("en", LayoutDirection.Rtl)`. In a language that has both a dotless ı and an i, as Turkish has,
 *   [typography] draws no two letters as one, so that the i of an "fi" keeps its dot.
 * @param strings the components' own words: an enclosing theme's where it speaks [locale]'s language, or Pantrix's pack
 *   for that language.
 * @param testTagPolicy whether the components put their automation tags into the semantics tree: an enclosing theme's,
 *   or `TestTagPolicy.Stable`.
 * @param analytics where the components report what the user does with them: an enclosing theme's, or nowhere
 *   (`PantrixAnalytics.NoOp`).
 * @param haptics what plays the components' haptics: an enclosing theme's, or the device's own.
 * @param diagnostics where the checks of the running screen send their findings, colours that do not read and touch
 *   targets too small among them: an enclosing theme's, or off.
 * @param followSystemBars whether the outermost theme makes the icons of the status bar and the navigation bar follow
 *   its colours rather than the system's dark mode. A theme inside another changes nothing of it. An app that sets them
 *   itself, or whose bars are coloured, turns it off. docs/guide/system-bars/SYSTEM_BARS_GUIDE.md has the whole of it.
 * @param iconSizes the sizes icons are drawn at, which the density does not scale, as it does not scale type: an
 *   enclosing theme's, or Pantrix's own.
 * @param shadows the shadows the components' styles ask a step of, drawn as a page's are: an enclosing theme's, or
 *   Pantrix's own.
 * @param content what the theme is in effect for.
 */
@Composable
public fun PantrixTheme(
    darkTheme: Boolean = inheritedDarkThemeOrSystem(),
    colors: PantrixColors = inheritedColorsOrOwn(darkTheme),
    typography: PantrixTypography = inheritedTypographyOr { rememberPantrixTypography() },
    density: PantrixDensity = inheritedOr(LocalPantrixDensity) { rememberPantrixDensity() },
    shapes: PantrixShapes = inheritedOr(LocalPantrixShapes) { rememberPantrixShapes() },
    motion: PantrixMotion = inheritedOr(LocalPantrixMotion) { rememberSystemMotion() },
    spacing: PantrixSpacing = asGivenOr(ThemeAsGiven::spacing) { rememberPantrixSpacing() },
    elevation: PantrixElevation = inheritedOr(LocalPantrixElevation) { rememberPantrixElevation() },
    platform: PantrixPlatform = asGivenOr(ThemeAsGiven::platform) { rememberPantrixPlatform() },
    window: PantrixWindow = inheritedPantrixWindow() ?: rememberPantrixWindow(),
    layouts: PantrixLayouts = asGivenOr(ThemeAsGiven::layouts) { rememberPantrixLayouts() },
    componentOverrides: ComponentTokenOverrides =
        inheritedOr(LocalComponentTokenOverrides) { ComponentTokenOverrides.None },
    styles: PantrixStyles = inheritedOr(LocalPantrixStyles) { PantrixStyles.None },
    locale: PantrixLocale = inheritedOr(LocalPantrixLocale) { systemPantrixLocale() },
    strings: PantrixStrings = inheritedStringsOr(locale),
    testTagPolicy: TestTagPolicy = inheritedOr(LocalTestTagPolicy) { TestTagPolicy.Stable },
    analytics: PantrixAnalytics = inheritedOr(LocalPantrixAnalytics) { PantrixAnalytics.NoOp },
    haptics: PantrixHaptics = inheritedOr(LocalPantrixHaptics) { rememberPlatformHaptics() },
    diagnostics: PantrixDiagnostics = inheritedOr(LocalPantrixDiagnostics) { PantrixDiagnostics.Off },
    followSystemBars: Boolean = true,
    iconSizes: PantrixIconSizes = inheritedOr(LocalPantrixIconSizes) { rememberPantrixIconSizes() },
    shadows: PantrixShadows = inheritedOr(LocalPantrixShadows) { rememberPantrixShadows() },
    content: @Composable () -> Unit
) {
    ProvidePantrixTheme(
        colors = colors,
        typography = typography,
        density = density,
        shapes = shapes,
        motion = motion,
        spacing = spacing,
        elevation = elevation,
        platform = platform,
        window = window,
        layouts = layouts,
        componentOverrides = componentOverrides,
        styles = styles,
        locale = locale,
        strings = strings,
        testTagPolicy = testTagPolicy,
        analytics = analytics,
        haptics = haptics,
        diagnostics = diagnostics,
        // The look is still the one the theme around this one built on a preset, where it did.
        preset = inheritedPreset(),
        followSystemBars = followSystemBars,
        iconSizes = iconSizes,
        shadows = shadows,
        content = content
    )
}

@Suppress("LongMethod") // One provider for each part of the theme: splitting it would only scatter the list.
@Composable
private fun ProvidePantrixTheme(
    colors: PantrixColors,
    typography: PantrixTypography,
    density: PantrixDensity,
    shapes: PantrixShapes,
    motion: PantrixMotion,
    spacing: PantrixSpacing,
    elevation: PantrixElevation,
    platform: PantrixPlatform,
    window: PantrixWindow,
    layouts: PantrixLayouts,
    componentOverrides: ComponentTokenOverrides,
    styles: PantrixStyles,
    locale: PantrixLocale,
    strings: PantrixStrings,
    testTagPolicy: TestTagPolicy,
    analytics: PantrixAnalytics,
    haptics: PantrixHaptics,
    diagnostics: PantrixDiagnostics,
    preset: DesignPreset?,
    followSystemBars: Boolean,
    iconSizes: PantrixIconSizes,
    shadows: PantrixShadows,
    content: @Composable () -> Unit
) {
    val scaledSpacing = remember(spacing, density) { spacing.scaled(density.scale) }
    val scaledLayouts = remember(layouts, density) { layouts.scaled(density.scale) }
    val scaledPlatform = remember(platform, density) { platform.scaled(density) }
    val written = remember(typography, locale) { typography.writtenIn(locale) }
    // As they were given: a theme inside this one scales the three by its own density, and not a second time, and
    // writes the type in its own language.
    val asGiven = remember(spacing, layouts, platform, typography, written, preset) {
        ThemeAsGiven(spacing, layouts, platform, typography, written, preset)
    }
    // Read before this theme provides its own: whether a theme around this one shows the tags to automation already.
    val tagsShownAround = inherited(LocalTestTagPolicy) == TestTagPolicy.Stable
    // The outermost theme stands for the window its content is drawn in: the modal overlays opened in it are its own,
    // and so is what comes up by itself in it.
    val outermost = LocalPantrixThemeAsGiven.current == null
    val modalLayers = inherited(LocalModalLayers) ?: remember { ModalLayers() }
    val transients = inherited(LocalTransients) ?: remember { Transients() }
    // Where its overlays are opened from, and the window they are shown over: the outermost theme's, for its window.
    val openers = inherited(LocalOpeners) ?: remember { Openers() }
    val currentWindow = rememberUpdatedState(window)
    val windowRoot = inherited(LocalWindowRoot) ?: remember { WindowRoot(currentWindow) }
    // What the checks of the window suspect, kept for the window as its overlays are.
    val diagnosticsDesk = inherited(LocalDiagnosticsDesk) ?: rememberDiagnosticsDesk()
    val pantrixViewConfiguration = LocalViewConfiguration.current.let { base ->
        remember(base, scaledPlatform) { PantrixViewConfiguration(base, scaledPlatform.minTouchTarget) }
    }
    val selectionColors = rememberSelectionColors(colors)

    CompositionLocalProvider(
        LocalPantrixColors provides colors,
        LocalPantrixTypography provides written,
        LocalPantrixTextStyle provides written.label,
        // No content colour at the root: Unspecified means "the component's own default" (PantrixContentColor),
        // which is how a spinner on its own gets the brand's colour. A colour seeded here hid every such default.
        LocalPantrixDensity provides density,
        LocalPantrixShapes provides shapes,
        LocalPantrixMotion provides motion,
        LocalPantrixSpacing provides scaledSpacing,
        LocalPantrixIconSizes provides iconSizes,
        LocalPantrixShadows provides shadows,
        LocalPantrixElevation provides elevation,
        LocalPantrixPlatform provides scaledPlatform,
        LocalPantrixWindow provides window,
        LocalPantrixLayouts provides scaledLayouts,
        LocalPantrixThemeAsGiven provides asGiven,
        LocalPantrixStyles provides styles,
        LocalComponentTokenOverrides provides componentOverrides,
        LocalPantrixLocale provides locale,
        LocalPantrixStrings provides strings,
        LocalTestTagPolicy provides testTagPolicy,
        LocalPantrixAnalytics provides analytics,
        LocalPantrixHaptics provides haptics,
        LocalPantrixDiagnostics provides diagnostics,
        LocalDiagnosticsDesk provides diagnosticsDesk,
        LocalModalLayers provides modalLayers,
        LocalTransients provides transients,
        LocalOpeners provides openers,
        LocalWindowRoot provides windowRoot,
        // Foundation draws selection handles and the highlight in its own blue unless told otherwise.
        LocalTextSelectionColors provides selectionColors,
        // Writing direction comes from the locale, so a component never inspects the language.
        LocalLayoutDirection provides locale.layoutDirection,
        // Makes hit-testing agree with the layout reservation minTouchTarget makes.
        LocalViewConfiguration provides pantrixViewConfiguration
    ) {
        CheckTheme(colors, locale, strings, diagnostics, diagnosticsDesk)
        // The window's system bars are the outermost theme's to set: a dark card in a light screen changes none.
        if (outermost && followSystemBars) FollowSystemBars(dark = colors.isDark())
        ThemeRoot(
            outermost = outermost,
            showsTags = testTagPolicy == TestTagPolicy.Stable && !tagsShownAround,
            windowRoot = windowRoot,
            content = content
        )
    }
}

/** What a brand or a language makes of the theme itself, where the diagnostics are on. */
@Composable
private fun CheckTheme(
    colors: PantrixColors,
    locale: PantrixLocale,
    strings: PantrixStrings,
    diagnostics: PantrixDiagnostics,
    desk: DiagnosticsDesk
) {
    val screen = LocalTestScope.current
    CheckThemeContrast(colors, diagnostics, desk, screen)
    CheckThemeStrings(locale, strings, diagnostics, desk, screen)
}

/**
 * The root of a theme's content. The outermost theme is the root of its window's content: where Escape is heard for
 * what has come up by itself in the window, and where a press or a key tells the overlays where they are opened from.
 * The outermost theme that asks [showsTags] to UI automation. A box around the content does these; a theme that is
 * neither adds none, and what stands in it is laid out by what the theme stands in.
 */
@Composable
private fun ThemeRoot(
    outermost: Boolean,
    showsTags: Boolean,
    windowRoot: WindowRoot,
    content: @Composable () -> Unit
) {
    if (outermost || showsTags) {
        Box(
            modifier = Modifier
                .thenIf(condition = showsTags) { pantrixAutomationRoot() }
                .thenIf(condition = outermost) { pantrixTransientsRoot().standingForTheWindow(windowRoot) },
            // The box that shows the tags lays its content out as it always has. One that is here as the root alone
            // hands on the constraints it was given, as if it were not here.
            propagateMinConstraints = !showsTags
        ) {
            content()
        }
    } else {
        content()
    }
}

/** Foundation's selection handles and highlight in the primary role's colour, where it draws its own blue. */
@Composable
private fun rememberSelectionColors(colors: PantrixColors): TextSelectionColors = remember(colors) {
    TextSelectionColors(
        handleColor = colors.primary.color,
        backgroundColor = colors.primary.color.copy(alpha = SELECTION_HIGHLIGHT_ALPHA)
    )
}

/**
 * The theme's values where a composable reads them, `PantrixTheme.colors.primary` or `PantrixTheme.spacing.md`: each
 * is what the nearest enclosing `PantrixTheme { … }` provides.
 */
public data object PantrixTheme {
    /** The colour roles in effect: `PantrixTheme.colors.primary.color`, `PantrixTheme.colors.surface`. */
    public val colors: PantrixColors
        @Composable @ReadOnlyComposable
        get() = LocalPantrixColors.current

    /**
     * Whether the nearest theme is dark, its colours' ground a dark one; outside every theme, whether the system is in
     * its dark mode. It is what a theme told nothing of the dark is: an app's own theme that chooses colours of its own
     * by it, a code editor's syntax, follows a dark theme around it, in a preview or a test as in the app.
     */
    public val isDark: Boolean
        @Composable @ReadOnlyComposable
        get() = inheritedDarkThemeOrSystem()

    /** The type scale in effect: `PantrixTheme.typography.body`. */
    public val typography: PantrixTypography
        @Composable @ReadOnlyComposable
        get() = LocalPantrixTypography.current

    /** The interface density in effect, which the components' air is scaled by. */
    public val density: PantrixDensity
        @Composable @ReadOnlyComposable
        get() = LocalPantrixDensity.current

    /** The corner radii in effect: `PantrixTheme.shapes.md`. */
    public val shapes: PantrixShapes
        @Composable @ReadOnlyComposable
        get() = LocalPantrixShapes.current

    /** The durations and easings in effect, every duration at nought while the system asks for less motion. */
    public val motion: PantrixMotion
        @Composable @ReadOnlyComposable
        get() = LocalPantrixMotion.current

    /** The spacing scale in effect, scaled by the density: `PantrixTheme.spacing.md`. */
    public val spacing: PantrixSpacing
        @Composable @ReadOnlyComposable
        get() = LocalPantrixSpacing.current

    /** The icon size scale in effect, which the density does not scale: `PantrixTheme.iconSizes.md`. */
    public val iconSizes: PantrixIconSizes
        @Composable @ReadOnlyComposable
        get() = LocalPantrixIconSizes.current

    /** The shadow scale in effect, drawn as a page's shadows are: `PantrixTheme.shadows.sm`. */
    public val shadows: PantrixShadows
        @Composable @ReadOnlyComposable
        get() = LocalPantrixShadows.current

    /** The depths of the shadows in effect. */
    public val elevation: PantrixElevation
        @Composable @ReadOnlyComposable
        get() = LocalPantrixElevation.current

    /** The conventions in effect: the touch target and the focus ring. */
    public val platform: PantrixPlatform
        @Composable @ReadOnlyComposable
        get() = LocalPantrixPlatform.current

    /**
     * The window the content is drawn in: the class of its width and of its height, its size and how its device is
     * folded. A layout chooses by it, `PantrixTheme.window.widthClass >= WindowWidthClass.Expanded`, and is composed
     * again when the class changes.
     */
    public val window: PantrixWindow
        @Composable @ReadOnlyComposable
        get() = LocalPantrixWindow.current

    /**
     * The measures a page is laid out by in the window in effect: the margin at its sides and the gutter between its
     * columns, as the class of the window's width has them. A phone's margin is 16dp and a large tablet's 32dp.
     * ```
     * Column(Modifier.padding(horizontal = PantrixTheme.layout.margin)) { … }
     * ```
     * The reader is composed again when the class changes, and not as the window is resized within it. The theme's
     * `layouts` are where the measures come from, and its density scales them.
     */
    public val layout: PantrixLayout
        @Composable @ReadOnlyComposable
        get() = LocalPantrixLayouts.current.forWidth(LocalPantrixWindow.current.widthClass)

    /**
     * The measures for [window] and not for the window in effect: what a component asks of its own box, whose room
     * is not the window's.
     * ```
     * BoxWithPantrixWindow(modifier) { box ->
     *     Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.layout(box).gutter)) { … }
     * }
     * ```
     */
    @Composable
    @ReadOnlyComposable
    public fun layout(window: PantrixWindow): PantrixLayout = LocalPantrixLayouts.current.forWidth(window.widthClass)

    /** The language in effect: the one the components speak and lay out in. */
    public val locale: PantrixLocale
        @Composable @ReadOnlyComposable
        get() = LocalPantrixLocale.current

    /** The components' own words in effect, in [locale]'s language. */
    public val strings: PantrixStrings
        @Composable @ReadOnlyComposable
        get() = LocalPantrixStrings.current

    /** Where the components report what the user does with them. */
    public val analytics: PantrixAnalytics
        @Composable @ReadOnlyComposable
        get() = LocalPantrixAnalytics.current

    /** What plays the components' haptics. */
    public val haptics: PantrixHaptics
        @Composable @ReadOnlyComposable
        get() = LocalPantrixHaptics.current

    /**
     * Whether a modal overlay is shown over the content this is read in: a dialog, a sheet, or an app's own in a
     * [com.pantrixui.android.foundation.a11y.PantrixModalLayer]. What lies under one takes no key and no click until it
     * closes, and should not look as if it did. The focus stays where it was under it, so that it is there again when
     * the overlay closes, and no focus ring is drawn there meanwhile.
     *
     * The content of an overlay is not under it, and is under one opened after it.
     */
    public val isUnderModal: Boolean
        @Composable @ReadOnlyComposable
        get() = isUnderModalLayer()

    /** The brand's component overrides in effect. A theme inside this one keeps them unless it is given others. */
    public val componentOverrides: ComponentTokenOverrides
        @Composable @ReadOnlyComposable
        get() = LocalComponentTokenOverrides.current

    /**
     * The style overrides in effect: the theme's `styles` and every enclosing
     * [com.pantrixui.android.foundation.token.style.ProvidePantrixStyles]'.
     */
    public val styles: PantrixStyles
        @Composable @ReadOnlyComposable
        get() = LocalPantrixStyles.current

    /**
     * [key]'s style, with the brand's, the theme's and every enclosing
     * [com.pantrixui.android.foundation.token.style.ProvidePantrixStyles]' overrides applied:
     * `PantrixTheme.style(ButtonStyle).pressedScale`.
     */
    @Composable
    @ReadOnlyComposable
    public fun <S : PantrixStyle<S>> style(key: PantrixStyleKey<S>): S = key.resolve(
        componentOverrides = LocalComponentTokenOverrides.current,
        styles = LocalPantrixStyles.current,
        density = LocalPantrixDensity.current
    )

    /**
     * [key]'s style with [override] on top of every other layer: what a component that takes its
     * style as a parameter draws with, as `PantrixButton(style = ButtonStyle(…))` does.
     *
     * The override goes where a [com.pantrixui.android.foundation.token.style.ProvidePantrixStyles] around the call
     * would put it, over the brand's, the theme's and every enclosing one's, and it comes before the density: a height
     * given here is scaled like any other. Only the fields it sets change, and `null` changes nothing.
     */
    @Composable
    @ReadOnlyComposable
    public fun <S : PantrixStyle<S>> style(
        key: PantrixStyleKey<S>,
        override: S?
    ): S {
        val styles = LocalPantrixStyles.current
        return key.resolve(
            componentOverrides = LocalComponentTokenOverrides.current,
            styles = if (override == null) styles else styles + pantrixStyles(key.override(override)),
            density = LocalPantrixDensity.current
        )
    }
}

private const val SELECTION_HIGHLIGHT_ALPHA = 0.4f
