package com.pantrixui.android.foundation.token.style

import androidx.compose.runtime.Stable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.isSpecified
import com.pantrixui.android.foundation.token.density.PantrixDensity

/**
 * A component's style: the geometry and appearance its preset decides and a brand, a theme or a part of the tree can
 * change.
 *
 * Every field has an unspecified value (`Dp.Unspecified`, `Float.NaN`, `ShapeSpec.Unspecified`,
 * `null`), so one type is both a complete preset and a partial override, as `TextStyle` is:
 * `ButtonStyle(shape = ShapeRole.Medium)` changes the shape and leaves the other fields to the style
 * underneath.
 */
public interface PantrixStyle<S> {
    /** This style with every field [other] specifies taken from [other]; `null` returns this. */
    public fun merge(other: S?): S

    /**
     * This style with its **air** multiplied by the interface density, and nothing else.
     *
     * Heights, paddings, gaps and margins scale; strokes, borders, dividers, elevations, icon sizes
     * and dots do not. A compact screen is a screen with less air in it — not one whose hairlines
     * are 0.85 of a hairline, whose icons are blurry, and whose shadows are shallower. That
     * distinction cannot be made generically, which is why every style makes it for itself.
     *
     * A scale of `1f` must return a style equal to this one: `PantrixDensity.Comfortable` is the
     * default, and a screenshot baseline recorded at it must not move when this arrives.
     *
     * Use [scaledForDensity], which leaves an unspecified dimension unspecified — a partial override
     * has to stay partial through a scaling or it stops being an override and becomes a value.
     *
     * @param scale the interface density's scale, `PantrixDensity.scale`.
     */
    public fun scaled(scale: Float): S
}

/**
 * A dimension scaled by the interface density.
 *
 * `Dp.Unspecified` is NaN, and NaN times anything is NaN — so this would work without the check.
 * It is here because "unspecified stays unspecified" is the rule that keeps a partial style partial,
 * and a rule that only holds by accident is a rule waiting to stop holding.
 *
 * @param scale the interface density's scale, `PantrixDensity.scale`.
 */
public fun Dp.scaledForDensity(scale: Float): Dp = if (isSpecified) this * scale else this

/**
 * Names a component's style and holds its preset.
 *
 * A style declares its key as its companion object, so the style type names itself:
 * `PantrixTheme.style(ButtonStyle)` reads it and `ButtonStyle.override(…)` overrides it. The key lives with its
 * component; nothing in core lists the components.
 *
 * @property name The style's name, and the first segment of the paths a brand overrides it with: `"button"` in
 *   `"button.shape"`.
 */
@Stable
public abstract class PantrixStyleKey<S : PantrixStyle<S>>(public val name: String) {
    /** The style a component has when nothing changes it. Complete: every field is specified. */
    public abstract val preset: S

    /** The fields [overrides] sets for this style, or null when it sets none. */
    public open fun brandOverride(overrides: ComponentTokenOverrides): S? = null

    /**
     * An override of this style, for [pantrixStyles]: [style] names only the fields it changes.
     *
     * @param style the fields that change, over the style underneath.
     */
    public fun override(style: S): PantrixStyleOverride<S> = PantrixStyleOverride(key = this, style = style)

    /**
     * The style in force: its preset, the brand's [componentOverrides], the theme's and the subtree's [styles], and
     * then the [density]. What `PantrixTheme.style` returns, for code that has no composition.
     *
     * Density last and not first, so an application that sets a height gets a scaled height rather
     * than an unscaled one — the setting belongs to the person using the screen, and it applies to
     * whatever the screen decided.
     */
    public fun resolve(
        componentOverrides: ComponentTokenOverrides = ComponentTokenOverrides.None,
        styles: PantrixStyles = PantrixStyles.None,
        density: PantrixDensity = PantrixDensity.Comfortable
    ): S = preset
        .merge(brandOverride(componentOverrides))
        .merge(styles.overrideFor(this))
        .scaled(density.scale)

    override fun toString(): String = "PantrixStyleKey($name)"
}
