package com.pantrixui.android.foundation.token

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import com.pantrixui.android.foundation.token.color.Dark
import com.pantrixui.android.foundation.token.color.Light
import com.pantrixui.android.foundation.token.color.PantrixColorScale
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.color.PantrixPalette
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.foundation.token.elevation.PantrixElevation
import com.pantrixui.android.foundation.token.iconsize.PantrixIconSizes
import com.pantrixui.android.foundation.token.motion.PantrixEasing
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.foundation.token.shadow.PantrixShadows
import com.pantrixui.android.foundation.token.shadow.ShadowLayer
import com.pantrixui.android.foundation.token.shape.PantrixShapes
import com.pantrixui.android.foundation.token.spacing.PantrixSpacing
import com.pantrixui.android.foundation.token.typography.buildPantrixTypography
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assume.assumeTrue
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * The library's tokens are the design system's: each token of `tokens.json`, the design system of Pantrix UI's
 * Compose Multiplatform library at the commit the build pins, has the value this library gives it. That file is
 * written from the Compose Multiplatform library's own values, so a token that differs is a value of this library
 * that has parted from that one.
 *
 * The build reads the file at the pinned commit and names it to the tests (`pantrix.cmp.tokens`). Where that library is
 * not checked out there is no file, and nothing is compared. The state opacities are kept by the components as
 * constants of their own, and are not compared here.
 */
@RunWith(RobolectricTestRunner::class)
class DesignTokensTest {
    private val system: JSONObject by lazy { JSONObject(File(System.getProperty(TOKENS_PROPERTY)).readText()) }

    @BeforeTest
    fun the_design_system_is_there() {
        assumeTrue("no design system to compare with", System.getProperty(TOKENS_PROPERTY) != null)
    }

    /** The colour tokens by name, each with its value in the light theme and in the dark one. */
    private val colours: Map<String, Pair<String, String>> by lazy {
        val raw = system.getJSONObject("color").getJSONArray("tokens").objects().associate { token ->
            val value = token.get("value")
            token.getString("name") to when (value) {
                is JSONObject -> value.getString("light") to value.getString("dark")
                else -> value.toString() to value.toString()
            }
        }
        raw.mapValues { (_, value) -> resolved(value.first, raw).first to resolved(value.second, raw).second }
    }

    @Test
    fun every_role_of_both_themes_is_the_design_system_s() {
        val light = roles(PantrixColors.Light)
        val dark = roles(PantrixColors.Dark)
        val expected = colours.filterKeys { it in light }
        assertEquals(light.keys, expected.keys, "the roles of the design system")
        assertEquals(expected.mapValues { it.value.first }, light.mapValues { it.value.hex() }, "the light theme")
        assertEquals(expected.mapValues { it.value.second }, dark.mapValues { it.value.hex() }, "the dark theme")
    }

    @Test
    fun every_shade_of_every_palette_is_the_design_system_s() {
        val shades = PantrixPalette.all.flatMap { (name, scale) ->
            scale.shades().map { (step, colour) -> "${name.lowercase()}-$step" to colour.hex() }
        }.toMap()
        val roles = roles(PantrixColors.Light).keys
        assertEquals(colours.keys - roles, shades.keys, "the palettes' shades of the design system")
        assertEquals(colours.filterKeys { it in shades }.mapValues { it.value.first }, shades)
        val alike = colours.filter { (name, value) -> name in shades && value.first == value.second }
        assertEquals(shades.keys, alike.keys, "a shade is the same in both themes")
    }

    /** Each role of the type scale: its size, its line, its weight and its letter spacing, which most have none of. */
    @Test
    fun the_type_scale_is_the_design_system_s() {
        val typography = buildPantrixTypography()
        val library = mapOf(
            "display" to typography.display,
            "headline" to typography.headline,
            "title" to typography.title,
            "callout" to typography.callout,
            "body" to typography.body,
            "label" to typography.label,
            "footnote" to typography.footnote,
            "caption" to typography.caption,
            "code" to typography.code
        ).mapValues { (_, style) -> style.measures() }
        val expected = system.getJSONObject("type").getJSONArray("groups").objects()
            .flatMap { it.getJSONArray("styles").objects() }
            .associate { style ->
                style.getString("name") to TypeMeasures(
                    size = style.getString("fontSize").px(),
                    lineHeight = style.getString("lineHeight").px(),
                    weight = style.getInt("fontWeight"),
                    letterSpacing = style.optString("letterSpacing").takeIf { it.isNotEmpty() }?.px() ?: 0f
                )
            }
        assertEquals(expected, library)
    }

    @Test
    fun the_steps_of_space_are_the_design_system_s() {
        val spacing = PantrixSpacing()
        assertEquals(
            family("spacing").mapValues { it.value.px() },
            mapOf(
                "space-none" to spacing.none,
                "space-xs" to spacing.xs,
                "space-sm" to spacing.sm,
                "space-md" to spacing.md,
                "space-lg" to spacing.lg,
                "space-xl" to spacing.xl,
                "space-xxl" to spacing.xxl
            ).mapValues { it.value.value }
        )
    }

    /** Each corner of a step, and a pill's, which the design system writes longer than any side. */
    @Test
    fun the_corners_are_the_design_system_s() {
        val shapes = PantrixShapes()
        assertEquals(
            family("radius").mapValues { it.value.px() },
            mapOf(
                "radius-none" to shapes.none,
                "radius-xs" to shapes.xs,
                "radius-sm" to shapes.sm,
                "radius-md" to shapes.md,
                "radius-lg" to shapes.lg,
                "radius-xl" to shapes.xl,
                "radius-full" to shapes.full
            ).mapValues { it.value.corner() }
        )
    }

    @Test
    fun the_sizes_of_an_icon_are_the_design_system_s() {
        val sizes = PantrixIconSizes()
        assertEquals(
            family("icon-size").mapValues { it.value.px() },
            mapOf(
                "icon-size-xs" to sizes.xs,
                "icon-size-sm" to sizes.sm,
                "icon-size-md" to sizes.md,
                "icon-size-lg" to sizes.lg,
                "icon-size-xl" to sizes.xl
            ).mapValues { it.value.value }
        )
    }

    @Test
    fun the_steps_of_elevation_are_the_design_system_s() {
        assertEquals(family("elevation").mapValues { it.value.px() }, elevations().mapValues { it.value.value })
    }

    /**
     * The design system draws a shadow at each step of elevation but none: one below, as long as the step and twice as
     * soft, and one all round, as soft as the step is long. Android draws its own from the step alone.
     */
    @Test
    fun a_shadow_stands_at_each_step_of_elevation_but_none() {
        val steps = elevations().filterKeys { it != "elevation-none" }
            .mapKeys { (name, _) -> name.replace("elevation-", "shadow-") }
            .mapValues { (_, height) -> height.value }
        val shadows = family("shadow").filterKeys { !it.startsWith(SHADOW_ROLE) }.mapValues { (_, shadow) ->
            val (below, round) = shadow.split(", ").map { part -> part.split(" ").map { it.removeSuffix("px") } }
            assertEquals(below[2].toFloat(), round[2].toFloat() * 2, "the shadow below is twice as soft: $shadow")
            round[2].toFloat()
        }
        assertEquals(shadows, steps)
    }

    /** The scale of shadows a style asks for a step of is drawn as the design system writes it, layer by layer. */
    @Test
    fun the_shadows_a_style_asks_for_are_the_design_system_s() {
        val shadows = PantrixShadows()
        assertEquals(
            family("shadow").filterKeys { it.startsWith(SHADOW_ROLE) },
            mapOf("xs" to shadows.xs, "sm" to shadows.sm, "md" to shadows.md, "lg" to shadows.lg, "xl" to shadows.xl)
                .entries.associate { (step, shadow) -> SHADOW_ROLE + step to shadow.layers.joinToString { it.css() } }
        )
    }

    @Test
    fun the_densities_are_the_design_system_s() {
        assertEquals(
            family("density").mapValues { it.value.toFloat() },
            PantrixDensity.entries.associate { "density-${it.name.lowercase()}" to it.scale }
        )
    }

    @Test
    fun the_durations_are_the_design_system_s() {
        val motion = PantrixMotion()
        assertEquals(
            family("duration").mapValues { it.value.removeSuffix("ms").toInt() },
            mapOf("duration-fast" to motion.fast, "duration-normal" to motion.normal, "duration-slow" to motion.slow)
        )
    }

    /** A curve is compared by its path: where it stands at each tenth of the way. */
    @Test
    fun the_curves_are_the_design_system_s() {
        val curves = family("easing").mapValues { (_, value) ->
            val points = value.removePrefix("cubic-bezier(").removeSuffix(")").split(",").map { it.trim().toFloat() }
            CubicBezierEasing(points[0], points[1], points[2], points[3]).path()
        }
        assertEquals(curves, PantrixEasing.entries.associate { "easing-${it.name.lowercase()}" to it.curve.path() })
    }

    /** A family the design system has and this test reads nothing of would part from the library unseen. */
    @Test
    fun every_family_of_the_design_system_is_compared() {
        val families = system.keys().asSequence().toSet() - setOf("name", "version", "meta")
        assertEquals(
            setOf(
                "color",
                "type",
                "spacing",
                "radius",
                "icon-size",
                "elevation",
                "shadow",
                "opacity",
                "density",
                "duration",
                "easing"
            ),
            families
        )
    }

    /** The tokens of [name], the family's, by their names. */
    private fun family(name: String): Map<String, String> =
        system.getJSONObject(name).getJSONArray("tokens").objects()
            .associate { it.getString("name") to it.getString("value") }

    /** A colour as the design system writes it, `{blue-600}` read as that shade, in the light and in the dark theme. */
    private fun resolved(
        value: String,
        raw: Map<String, Pair<String, String>>
    ): Pair<String, String> = if (value.startsWith("{")) {
        checkNotNull(raw[value.removeSurrounding("{", "}")]) { "$value names no token" }
    } else {
        value to value
    }

    /** The colours of a theme by the names the design system gives their roles. */
    private fun roles(colors: PantrixColors): Map<String, Color> = buildMap {
        listOf(
            "primary" to colors.primary,
            "success" to colors.success,
            "info" to colors.info,
            "warning" to colors.warning,
            "danger" to colors.danger,
            "neutral" to colors.neutral
        ).forEach { (name, role) ->
            put("$name-color", role.color)
            put("$name-on-color", role.onColor)
            put("$name-container", role.container)
            put("$name-on-container", role.onContainer)
        }
        put("background", colors.background)
        put("surface", colors.surface)
        put("on-surface", colors.onSurface)
        put("disabled-container", colors.disabledContainer)
        put("disabled-content", colors.disabledContent)
        put("text-primary", colors.textPrimary)
        put("text-secondary", colors.textSecondary)
        put("text-disabled", colors.textDisabled)
        put("text-inverse", colors.textInverse)
        put("border", colors.border)
        put("border-hover", colors.borderHover)
        put("border-strong", colors.borderStrong)
        put("divider", colors.divider)
        put("focus-ring", colors.focusRing)
        put("scrim", colors.scrim)
        colors.chart.forEachIndexed { index, colour -> put("chart-${index + 1}", colour) }
    }

    private fun elevations(): Map<String, Dp> {
        val elevation = PantrixElevation()
        return mapOf(
            "elevation-none" to elevation.none,
            "elevation-sm" to elevation.sm,
            "elevation-md" to elevation.md,
            "elevation-lg" to elevation.lg,
            "elevation-xl" to elevation.xl
        )
    }

    private fun PantrixColorScale.shades(): List<Pair<Int, Color>> = listOf(
        50 to shade50,
        100 to shade100,
        200 to shade200,
        300 to shade300,
        400 to shade400,
        500 to shade500,
        600 to shade600,
        700 to shade700,
        800 to shade800,
        900 to shade900,
        950 to shade950
    )

    /** The size of a type role, a dp and an sp each a pixel of the design system. */
    private data class TypeMeasures(
        val size: Float,
        val lineHeight: Float,
        val weight: Int,
        val letterSpacing: Float
    )

    private fun TextStyle.measures(): TypeMeasures = TypeMeasures(
        size = fontSize.value,
        lineHeight = lineHeight.value,
        weight = checkNotNull(fontWeight) { "a type role has a weight" }.weight,
        letterSpacing = letterSpacing.value.takeIf { !it.isNaN() } ?: 0f
    )

    /**
     * A shape's corner on a square larger than any it is drawn on: a pill's, half the side, is what the design system
     * writes as a corner no side reaches.
     */
    private fun Shape.corner(): Float {
        if (this !is CornerBasedShape) return 0f
        val corner = topStart.toPx(Size(SIDE, SIDE), Density(1f))
        return if (corner >= SIDE / 2) PILL else corner
    }

    private fun Easing.path(): List<Float> = (0..TENTHS).map { transform(it / TENTHS.toFloat()) }

    private companion object {
        const val TOKENS_PROPERTY = "pantrix.cmp.tokens"
        const val SIDE = 1_000f
        const val PILL = 9_999f
        const val TENTHS = 10
    }
}

/** The objects of this array, in its order. */
private fun JSONArray.objects(): List<JSONObject> = (0 until length()).map { getJSONObject(it) }

/** A length as the design system writes it, `16px`. */
private fun String.px(): Float = removeSuffix("px").toFloat()

/** A colour as the design system writes it: `#rrggbb`, with its alpha after it where it lets anything through. */
private fun Color.hex(): String {
    val argb = toArgb()
    val rgb = "%06x".format(argb and RGB)
    val alpha = (argb ushr ALPHA_SHIFT) and BYTE
    return if (alpha == BYTE) "#$rgb" else "#$rgb${"%02x".format(alpha)}"
}

private const val RGB = 0xFFFFFF
private const val BYTE = 0xFF
private const val ALPHA_SHIFT = 24

/** What the names of the shadows a style asks for start with, among the design system's shadows. */
private const val SHADOW_ROLE = "shadow-role-"

/** This layer as the design system writes one: across, down, how soft, how much larger where it is, and its colour. */
private fun ShadowLayer.css(): String {
    val lengths = listOfNotNull(offsetX, offsetY, blur, spread.takeIf { it.value != 0f }).map { it.value.toInt() }
    val argb = color.toArgb()
    val rgba = "%06x%02x".format(argb and 0xFFFFFF, argb ushr 24)
    return lengths.joinToString(" ") { if (it == 0) "0" else "${it}px" } + " #$rgba"
}
