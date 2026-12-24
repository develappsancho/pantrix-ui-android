package com.pantrixui.android.foundation.token.color

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.takeOrElse
import com.pantrixui.android.foundation.platform.systemIsInHighContrast
import com.pantrixui.android.foundation.theme.preset.DesignPreset

/**
 * The colours of a Pantrix theme: six roles, the backdrop and the surfaces, the text, lines and marks drawn on them,
 * and the colours a chart tells its series apart by. Each role is a [PantrixColor], and `roles()` lists them.
 *
 * @property primary The brand's role: the main action, and what is selected.
 * @property success The role for what went well: a completed step, a saved change.
 * @property info The role for neutral information: a hint, a notice.
 * @property warning The role for what needs attention before it becomes a problem.
 * @property danger The role for what went wrong or cannot be undone: an error, a destructive button.
 * @property neutral The role with no hue of its own, for what should not draw the eye.
 * @property background The app's own backdrop, behind everything: what a scaffold fills.
 * @property surface A raised or grouped area: a card, a sheet, a dialog, a menu, a sidebar, a text field's box.
 * @property onSurface What is drawn on the theme's own grounds, [background] and [surface] alike, that is not text: an
 *   icon nothing else gives a colour, the press drawn over a checkbox. A text there is [textPrimary]. The two grounds
 *   have one such colour between them, as they have one primary text colour.
 * @property disabledContainer The fill of a control that cannot be used: a disabled button, a disabled switch's track.
 * @property disabledContent What is drawn on [disabledContainer], and the marks and edges of anything disabled: a
 *   disabled button's label, a disabled radio's ring, a disabled field's edge.
 * @property textPrimary The main text: what a text is drawn in on the theme's own grounds, [background] and
 *   [surface], unless it is given a colour. On a fill a text takes the colour that reads on the fill.
 * @property textSecondary Text of less weight: supporting text, a divider's label.
 * @property textDisabled The text of what cannot be used, where it stands on no fill: the label of a disabled
 *   checkbox, a disabled link, a disabled tab. The default themes give it [disabledContent]'s colour.
 * @property textInverse Text on a fill of the theme's opposite tone: white in the default light theme, all but black
 *   in the dark.
 * @property border The edge of a box that holds what says what it is: a text field, a chip. A soft line by design,
 *   stronger than [divider] and far quieter than text. It is below the 3:1 that WCAG 1.4.11 asks of an edge that
 *   alone marks a control: a product that has to meet it for its fields gives a stronger colour here.
 * @property borderHover That edge under a pointer: a notch stronger than [border].
 * @property borderStrong The mark of a control that is nothing but its mark: a checkbox's box, a radio button's ring,
 *   a switch that is off. At 3:1 against what it stands on (WCAG 1.4.11), so that the control is seen before it is
 *   chosen.
 * @property divider A line between items or sections, lighter than [border]: it separates, and marks no control's
 *   edge.
 * @property focusRing The ring around what has keyboard focus.
 * @property scrim The dimming laid over the app behind a modal: a dialog, a sheet, a drawer.
 * @property chart The colours a chart draws its series in, in the order it hands them out: the first series takes the
 *   first, and [chartColor] starts again at the first for a chart of more series than there are colours. They say
 *   nothing of what a series is, as a role does: a series that went wrong is drawn in `danger`, by its own colour.
 *   The default sets have ten, each at 3:1 against the set's grounds (WCAG 1.4.11), the same hues in the light set
 *   and in the dark, in an order that keeps those next to each other apart for every kind of colour vision. Colour
 *   alone does not carry ten series, to any eye: a chart of many marks them by more than their colour.
 */
@Immutable
public data class PantrixColors(
    // Brand
    val primary: PantrixColor,
    // Semantic
    val success: PantrixColor,
    val info: PantrixColor,
    val warning: PantrixColor,
    val danger: PantrixColor,
    val neutral: PantrixColor,
    // Background
    val background: Color,
    // Surface
    val surface: Color,
    val onSurface: Color,
    // Disable
    val disabledContainer: Color,
    val disabledContent: Color,
    // Text
    val textPrimary: Color,
    val textSecondary: Color,
    val textDisabled: Color,
    val textInverse: Color,
    // Utility
    val border: Color,
    val borderHover: Color,
    val borderStrong: Color,
    val divider: Color,
    val focusRing: Color,
    val scrim: Color,
    // Chart
    val chart: List<Color>
) {
    init {
        require(chart.isNotEmpty()) { "A chart draws its first series in the first of its colours: there is none" }
    }

    /**
     * The colour of a chart's series at [index], counted from nought: the colours of [chart] in their order, and
     * from the first again past the last.
     */
    public fun chartColor(index: Int): Color = chart[index.mod(chart.size)]

    /** The receiver of the built-in sets, `PantrixColors.Light` and `PantrixColors.Dark`. */
    public companion object
}

/**
 * One colour role: the colour at full strength, a softer container of the same hue, and what is drawn on each.
 *
 * @property color The role at full strength: a solid button's fill.
 * @property onColor Text and icons on [color].
 * @property container The role softened: a soft button's fill, a tinted area.
 * @property onContainer Text and icons on [container].
 */
@Immutable
public data class PantrixColor(
    val color: Color,
    val onColor: Color,
    val container: Color,
    val onContainer: Color
)

/** Pantrix's own colours: the dark set when [darkTheme], the light one otherwise. */
@Composable
public fun rememberPantrixColors(darkTheme: Boolean): PantrixColors {
    // The two sets are constants: nothing to remember, and a remembered one would not follow darkTheme when it changes.
    return defaultPantrixColors(darkTheme)
}

/** [preset]'s colours, dark while the system is, and following it when it switches. */
@Composable
public fun rememberPantrixColors(preset: DesignPreset): PantrixColors =
    rememberPantrixColors(preset, darkTheme = isSystemInDarkTheme())

/**
 * [preset]'s colours, the dark set when [darkTheme]: for an app that lets its reader choose light or dark, and for a
 * theme inside another, which is as dark as the theme around it and not as the system is.
 *
 * ```
 * val dark = settings.dark ?: isSystemInDarkTheme()
 * PantrixTheme(preset = Brand, colors = rememberPantrixColors(Brand, darkTheme = dark)) { App() }
 * ```
 *
 * @param preset whose colours they are.
 * @param darkTheme whether the dark set is given.
 */
@Composable
public fun rememberPantrixColors(
    preset: DesignPreset,
    darkTheme: Boolean
): PantrixColors {
    // Read ahead of the high-contrast palettes: no preset has one yet, so it changes nothing today.
    val highContrast = systemIsInHighContrast()
    return remember(preset, darkTheme, highContrast) {
        preset.colors(darkTheme)
    }
}

/**
 * The colour roles in effect, which `PantrixTheme` provides: what `PantrixTheme.colors` reads. Outside a theme,
 * [PantrixColors.Light].
 */
public val LocalPantrixColors: ProvidableCompositionLocal<PantrixColors> =
    staticCompositionLocalOf { defaultPantrixColors(false) }

private fun defaultPantrixColors(darkTheme: Boolean): PantrixColors {
    return if (darkTheme) {
        PantrixColors.Dark
    } else {
        PantrixColors.Light
    }
}

/** Pantrix's own light colours: what a theme given no preset is drawn in while it is light. */
public val PantrixColors.Companion.Light: PantrixColors
    get() = LightColors

/** Pantrix's own dark colours: what a theme given no preset is drawn in while it is dark. */
public val PantrixColors.Companion.Dark: PantrixColors
    get() = DarkColors

/** Built once: a getter that built them on every read made a new set each time a component asked for one. */
private val LightColors: PantrixColors = PantrixColors(
    primary = PantrixColor(
        color = PantrixPalette.Blue.shade600,
        onColor = Color.White,
        container = PantrixPalette.Blue.shade100,
        onContainer = PantrixPalette.Blue.shade800
    ),
    // Semantic
    success = PantrixColor(
        // 700 rather than 600: white on Green600 is 3.30:1, on Green700 5.02:1.
        color = PantrixPalette.Green.shade700,
        onColor = Color.White,
        container = PantrixPalette.Green.shade100,
        onContainer = PantrixPalette.Green.shade900
    ),
    info = PantrixColor(
        // White on Cyan600 is 3.68:1, on Cyan700 5.36:1.
        color = PantrixPalette.Cyan.shade700,
        onColor = Color.White,
        container = PantrixPalette.Cyan.shade100,
        onContainer = PantrixPalette.Cyan.shade900
    ),
    warning = PantrixColor(
        // White on Amber600 is 3.19:1, on Amber700 5.02:1.
        color = PantrixPalette.Amber.shade700,
        onColor = Color.White,
        container = PantrixPalette.Amber.shade100,
        onContainer = PantrixPalette.Amber.shade900
    ),
    danger = PantrixColor(
        color = PantrixPalette.Red.shade600,
        onColor = Color.White,
        container = PantrixPalette.Red.shade100,
        onContainer = PantrixPalette.Red.shade900
    ),
    neutral = PantrixColor(
        color = PantrixPalette.Slate.shade600,
        onColor = Color.White,
        container = PantrixPalette.Slate.shade100,
        onContainer = PantrixPalette.Slate.shade900
    ),
    // Background: a surface stands forward of it, as it does in the dark set.
    background = PantrixPalette.Slate.shade50,
    // Surface
    surface = Color.White,
    onSurface = PantrixPalette.Slate.shade900,
    // Disable
    disabledContent = PantrixPalette.Slate.shade400,
    disabledContainer = PantrixPalette.Slate.shade200,
    // Text
    textPrimary = PantrixPalette.Slate.shade900,
    textSecondary = PantrixPalette.Slate.shade600,
    textDisabled = PantrixPalette.Slate.shade400,
    textInverse = Color.White,
    // Utility
    // A box's edge, soft by design: 1.48:1 on the surface and 1.42:1 on the background. Slate500 was drawn too sharp
    // around a field.
    border = PantrixPalette.Slate.shade300,
    // A notch stronger, for the edge under a pointer: 2.56:1 on the surface.
    borderHover = PantrixPalette.Slate.shade400,
    // A checkbox's box and a radio button's ring, at 3:1 against what they stand on (WCAG 1.4.11): 4.76:1 on the
    // surface and 4.55:1 on the background.
    borderStrong = PantrixPalette.Slate.shade500,
    divider = PantrixPalette.Slate.shade200,
    focusRing = PantrixPalette.Blue.shade500,
    scrim = Color(0x52000000),
    // A hue's 600 where that is at 3:1 on the surface and on the background, and a step lighter or darker where the
    // colour before it or after it is too near for an eye that does not tell red from green, or blue from yellow.
    chart = listOf(
        PantrixPalette.Blue.shade600,
        PantrixPalette.Orange.shade600,
        PantrixPalette.Emerald.shade600,
        PantrixPalette.Red.shade700,
        PantrixPalette.Pink.shade500,
        PantrixPalette.Teal.shade700,
        PantrixPalette.Indigo.shade700,
        PantrixPalette.Rose.shade600,
        PantrixPalette.Amber.shade700,
        PantrixPalette.Sky.shade600
    )
)

private val DarkColors: PantrixColors = PantrixColors(
    // Brand
    primary = PantrixColor(
        color = PantrixPalette.Blue.shade400,
        onColor = PantrixPalette.Blue.shade950,
        container = PantrixPalette.Blue.shade900,
        onContainer = PantrixPalette.Blue.shade100
    ),
    // Semantic
    success = PantrixColor(
        color = PantrixPalette.Green.shade400,
        onColor = PantrixPalette.Green.shade950,
        container = PantrixPalette.Green.shade900,
        onContainer = PantrixPalette.Green.shade100
    ),
    info = PantrixColor(
        color = PantrixPalette.Cyan.shade400,
        onColor = PantrixPalette.Cyan.shade950,
        container = PantrixPalette.Cyan.shade900,
        onContainer = PantrixPalette.Cyan.shade100
    ),
    warning = PantrixColor(
        color = PantrixPalette.Amber.shade400,
        onColor = PantrixPalette.Amber.shade950,
        container = PantrixPalette.Amber.shade900,
        onContainer = PantrixPalette.Amber.shade100
    ),
    danger = PantrixColor(
        color = PantrixPalette.Red.shade400,
        onColor = PantrixPalette.Red.shade950,
        container = PantrixPalette.Red.shade900,
        onContainer = PantrixPalette.Red.shade100
    ),
    neutral = PantrixColor(
        color = PantrixPalette.Slate.shade400,
        onColor = PantrixPalette.Slate.shade950,
        container = PantrixPalette.Slate.shade800,
        onContainer = PantrixPalette.Slate.shade100
    ),
    // Background
    background = PantrixPalette.Slate.shade950,
    // Surface
    surface = PantrixPalette.Slate.shade900,
    onSurface = PantrixPalette.Slate.shade50,
    // Disable
    disabledContent = PantrixPalette.Slate.shade600,
    disabledContainer = PantrixPalette.Slate.shade800,
    // Text
    textPrimary = PantrixPalette.Slate.shade50,
    textSecondary = PantrixPalette.Slate.shade400,
    textDisabled = PantrixPalette.Slate.shade600,
    textInverse = PantrixPalette.Slate.shade950,
    // Utility
    // The light set's soft edge on a dark ground: 1.72:1 on the surface and 1.95:1 on the background. The light
    // set's own shade, Slate300, is 12:1 here, brighter than a label beside it.
    border = PantrixPalette.Slate.shade700,
    // A notch stronger, for the edge under a pointer: 2.36:1 on the surface.
    borderHover = PantrixPalette.Slate.shade600,
    // 3.75:1 on the surface and 4.24:1 on the background.
    borderStrong = PantrixPalette.Slate.shade500,
    divider = PantrixPalette.Slate.shade800,
    focusRing = PantrixPalette.Blue.shade400,
    scrim = Color(0x99000000),
    // The light set's hues in its order, so that a series keeps its hue when the theme turns: a hue's 400, and a step
    // to either side for the same reason as there.
    chart = listOf(
        PantrixPalette.Blue.shade400,
        PantrixPalette.Orange.shade500,
        PantrixPalette.Emerald.shade300,
        PantrixPalette.Red.shade500,
        PantrixPalette.Pink.shade300,
        PantrixPalette.Teal.shade500,
        PantrixPalette.Indigo.shade300,
        PantrixPalette.Rose.shade400,
        PantrixPalette.Amber.shade300,
        PantrixPalette.Sky.shade300
    )
)

/**
 * The one colour that whatever is drawn on [container] takes: a role's `onColor` on its colour and its `onContainer`
 * on its container. [Color.Unspecified] where the set has no one colour for it: on its own grounds, the background
 * and the surface, and on a colour it does not have.
 *
 * On its own grounds the set gives each kind of content a colour of its own: a text is `textPrimary`, an icon is
 * `onSurface`. So a container filled with a ground gives what it holds no content colour, and each component draws
 * there in its own default. A fill is where they all take the one colour that reads on it.
 *
 * It goes by the colour alone, and a theme may use one colour twice: the dark theme fills a disabled control with the
 * colour of its neutral container. So the disabled pair is looked at last. A fill that is a role's gets the role's
 * content colour, which reads on it, and the disabled content colour is the answer only for a fill that is nothing
 * but the disabled container. What is disabled asks for `disabledContent` itself.
 *
 * `onSurface` used as a fill, as a tooltip is filled, takes `textInverse`, the ink the set keeps for it. It is looked
 * at after the roles as well.
 */
public fun PantrixColors.contentColorFor(container: Color): Color = if (isGround(container)) {
    Color.Unspecified
} else {
    roles().firstNotNullOfOrNull { role -> role.contentColorFor(container) }
        ?: textInverse.takeIf { container == onSurface }
        ?: disabledContentFor(container)
}

/** Whether [color] is one of the set's own grounds: its background, or its surface. */
private fun PantrixColors.isGround(color: Color): Boolean = color == background || color == surface

/** The disabled pair, looked at after every role: the disabled content colour on the disabled container alone. */
private fun PantrixColors.disabledContentFor(container: Color): Color = if (container == disabledContainer) {
    disabledContent
} else {
    Color.Unspecified
}

/**
 * The colour to draw on a fill a component was given, where it was given none for what is drawn on it: the one this
 * set pairs with [given] where that is a role's colour, as [contentColorFor] finds it, `textPrimary` where it is one
 * of the set's grounds, and [otherwise] where it is neither.
 *
 * A caller that fills a chip with a role's colour and says no more means the role's content with it, as a surface
 * takes it: the component's usual content could not be read on that fill. On the set's background or its surface
 * what a component draws is written as a text is there. A fill the set does not have says nothing of what reads on
 * it, and its content is the caller's to give.
 *
 * @param given the fill the caller gave, or [Color.Unspecified] where it gave none.
 * @param usual the fill the component has without being given one. Given again, it changes nothing: what a component
 *   draws on its usual fill is not always that fill's pair, as a segment button's label on its pill is not.
 * @param otherwise what the component draws on its usual fill, and on a fill this set has no pair for.
 */
public fun PantrixColors.contentOn(
    given: Color,
    usual: Color,
    otherwise: Color
): Color = when {
    !given.isSpecified || given == usual -> otherwise
    isGround(given) -> textPrimary
    else -> contentColorFor(given).takeOrElse { otherwise }
}

/** Every role in this set, in the order they are declared. */
public fun PantrixColors.roles(): List<PantrixColor> = listOf(primary, success, info, warning, danger, neutral)

private fun PantrixColor.contentColorFor(fill: Color): Color? = when (fill) {
    color -> onColor
    container -> onContainer
    else -> null
}
