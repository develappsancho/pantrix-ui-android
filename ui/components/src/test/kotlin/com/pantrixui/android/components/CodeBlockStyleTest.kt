package com.pantrixui.android.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.card.CardStyle
import com.pantrixui.android.components.data.codeblock.CodeBlockStyle
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.foundation.token.iconsize.IconSizeRole
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.pantrixStyles
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertSame

/**
 * A code block's style: the room around its lines, its header's height, the gap after the line numbers, the icons, the
 * edge, a mark's bar and the corners, of which density scales the room and leaves the rest, and which a brand, a theme
 * or a call can change one at a time.
 */
@RunWith(RobolectricTestRunner::class)
class CodeBlockStyleTest {
    /** Lines of code stand close, and nothing in them is pressed: Android leaves 2dp over and under a line's words. */
    @Test
    fun the_lines_stand_close() {
        assertEquals(ANDROID, CodeBlockStyle.preset)
    }

    /** The block is a block on a page, as a card is, and has a card's corners. */
    @Test
    fun the_corners_are_the_card_s() {
        assertEquals(CardStyle.preset.shape, CodeBlockStyle.preset.shape)
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        CHANGES.forEach { (name, one) ->
            val expected = one(ANDROID)
            assertNotEquals(ANDROID, expected, "$name is changed to what it was")
            assertEquals(expected, ANDROID.merge(one(CodeBlockStyle())), "$name alone")
        }
        assertEquals(ANDROID, ANDROID.merge(CodeBlockStyle()))
        assertSame(ANDROID, ANDROID.merge(null))
    }

    @Test
    fun a_style_given_nothing_sets_nothing() {
        val unset = CodeBlockStyle()
        assertEquals(ShapeSpec.Unspecified, unset.shape)
        assertEquals(List(DIMENSIONS) { Dp.Unspecified }, unset.dimensions())
    }

    /**
     * The room around the words is air, and so is a header's height. An icon, an edge, a bar and a shape are marks,
     * and a denser screen has the same.
     */
    @Test
    fun density_scales_the_paddings_the_header_and_the_gap_and_leaves_the_rest() {
        assertSame(ANDROID, ANDROID.scaled(1f))
        val scaled = ANDROID.with(barWidth = 5.dp).scaled(1.5f)
        // The header's own line and room are not set in a preset: they follow the edge and the room, scaled with them.
        assertEquals(
            listOf(18.dp, 12.dp, 3.dp, 66.dp, 18.dp, 16.dp, 1.dp, 5.dp, Dp.Unspecified, Dp.Unspecified),
            scaled.dimensions()
        )
        assertEquals(ANDROID.shape, scaled.shape)
        PantrixDensity.entries.forEach { density ->
            val resolved = CodeBlockStyle.resolve(density = density)
            assertEquals(ANDROID.scaled(density.scale), resolved, "at $density")
        }
    }

    /** A style that sets one field is still a style that sets one field after it is scaled. */
    @Test
    fun what_a_style_does_not_set_stays_unset_when_it_is_scaled() {
        assertEquals(CodeBlockStyle(gutterGap = 24.dp), CodeBlockStyle(gutterGap = 16.dp).scaled(1.5f))
        assertEquals(CodeBlockStyle(linePadding = 6.dp), CodeBlockStyle(linePadding = 4.dp).scaled(1.5f))
        assertEquals(CodeBlockStyle(headerHeight = 60.dp), CodeBlockStyle(headerHeight = 40.dp).scaled(1.5f))
        assertEquals(
            CodeBlockStyle(iconSize = IconSizeSpec.Fixed(20.dp)),
            CodeBlockStyle(iconSize = IconSizeSpec.Fixed(20.dp)).scaled(1.5f)
        )
        assertEquals(CodeBlockStyle(borderWidth = 2.dp), CodeBlockStyle(borderWidth = 2.dp).scaled(1.5f))
        assertEquals(CodeBlockStyle(barWidth = 2.dp), CodeBlockStyle(barWidth = 2.dp).scaled(1.5f))
        assertEquals(CodeBlockStyle(headerLineWidth = 2.dp), CodeBlockStyle(headerLineWidth = 2.dp).scaled(1.5f))
        assertEquals(
            CodeBlockStyle(headerHorizontalPadding = 9.dp),
            CodeBlockStyle(headerHorizontalPadding = 6.dp).scaled(1.5f)
        )
        val round = CodeBlockStyle(shape = ShapeRole.Full)
        assertEquals(round, round.scaled(1.5f))
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        val same = ANDROID.with()
        assertEquals(ANDROID, same)
        assertEquals(ANDROID.hashCode(), same.hashCode())
        assertEquals(same, same, "a style and itself")
        val others = CHANGES.map { (_, one) -> one(ANDROID) }
        others.forEach { other -> assertNotEquals(ANDROID, other) }
        assertEquals(others.size + 1, (others + ANDROID).map { it.hashCode() }.toSet().size, "two of them hash alike")
        assertNotEquals<Any>(ANDROID, ShapeRole.Medium)
        assertEquals(
            "CodeBlockStyle(shape=Medium, horizontalPadding=${12.dp}, verticalPadding=${8.dp}, " +
                "linePadding=${2.dp}, headerHeight=${50.dp}, gutterGap=${13.dp}, iconSize=${IconSizeRole.Medium}, " +
                "borderWidth=${1.dp}, barWidth=${5.dp}, headerLineWidth=${Dp.Unspecified}, " +
                "headerHorizontalPadding=${Dp.Unspecified})",
            ANDROID.with(headerHeight = 50.dp, gutterGap = 13.dp, barWidth = 5.dp).toString()
        )
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            shapes = mapOf("codeBlock.shape" to ShapeRole.Full),
            dimensions = mapOf(
                "codeBlock.horizontalPadding" to 20.dp,
                "codeBlock.verticalPadding" to 14.dp,
                "codeBlock.linePadding" to 6.dp,
                "codeBlock.headerHeight" to 60.dp,
                "codeBlock.gutterGap" to 22.dp,
                "codeBlock.iconSize" to 18.dp,
                "codeBlock.borderWidth" to 2.dp,
                "codeBlock.barWidth" to 5.dp,
                "codeBlock.headerLineWidth" to 1.dp,
                "codeBlock.headerHorizontalPadding" to 8.dp
            )
        )
        val branded = CodeBlockStyle(
            shape = ShapeRole.Full,
            horizontalPadding = 20.dp,
            verticalPadding = 14.dp,
            linePadding = 6.dp,
            headerHeight = 60.dp,
            gutterGap = 22.dp,
            iconSize = IconSizeSpec.Fixed(18.dp),
            borderWidth = 2.dp,
            barWidth = 5.dp,
            headerLineWidth = 1.dp,
            headerHorizontalPadding = 8.dp
        )
        assertEquals(branded, CodeBlockStyle.brandOverride(brand))
        // One token is enough: the other fields stay unset, and the preset keeps them.
        val gapOnly = ComponentTokenOverrides(dimensions = mapOf("codeBlock.gutterGap" to 20.dp))
        assertEquals(CodeBlockStyle(gutterGap = 20.dp), CodeBlockStyle.brandOverride(gapOnly))
        assertNull(CodeBlockStyle.brandOverride(ComponentTokenOverrides(dimensions = mapOf("card.elevation" to 4.dp))))
    }

    @Test
    fun a_theme_s_override_goes_over_the_brand_s_and_the_density_over_both() {
        val brand = ComponentTokenOverrides(dimensions = mapOf("codeBlock.gutterGap" to 20.dp))
        val styles = pantrixStyles(
            CodeBlockStyle.override(CodeBlockStyle(linePadding = 6.dp))
        )
        val branded = ANDROID.with(gutterGap = 20.dp)
        assertEquals(branded, CodeBlockStyle.resolve(brand))
        assertEquals(branded.with(linePadding = 6.dp), CodeBlockStyle.resolve(brand, styles))
        assertEquals(
            CodeBlockStyle.resolve(brand, styles).scaled(PantrixDensity.Spacious.scale),
            CodeBlockStyle.resolve(brand, styles, PantrixDensity.Spacious)
        )
    }
}

/** Android's preset, which the tests change a field at a time. */
private val ANDROID = CodeBlockStyle(
    shape = ShapeRole.Medium,
    horizontalPadding = 12.dp,
    verticalPadding = 8.dp,
    linePadding = 2.dp,
    headerHeight = 44.dp,
    gutterGap = 12.dp,
    iconSize = IconSizeRole.Medium,
    borderWidth = 1.dp,
    barWidth = 3.dp
)

/** How many of a style's fields are sizes: all but its shape. */
private const val DIMENSIONS = 10

/** Each field changed by itself, by its name. */
private val CHANGES: List<Pair<String, (CodeBlockStyle) -> CodeBlockStyle>> = listOf(
    "shape" to { it.with(shape = ShapeRole.Full) },
    "horizontalPadding" to { it.with(horizontalPadding = 20.dp) },
    "verticalPadding" to { it.with(verticalPadding = 14.dp) },
    "linePadding" to { it.with(linePadding = 6.dp) },
    "headerHeight" to { it.with(headerHeight = 60.dp) },
    "gutterGap" to { it.with(gutterGap = 22.dp) },
    "iconSize" to { it.with(iconSize = IconSizeSpec.Fixed(18.dp)) },
    "borderWidth" to { it.with(borderWidth = 2.dp) },
    "barWidth" to { it.with(barWidth = 5.dp) },
    "headerLineWidth" to { it.with(headerLineWidth = 2.dp) },
    "headerHorizontalPadding" to { it.with(headerHorizontalPadding = 6.dp) }
)

private fun CodeBlockStyle.dimensions(): List<Dp> = listOf(
    horizontalPadding,
    verticalPadding,
    linePadding,
    headerHeight,
    gutterGap,
    iconSize.onOwnScale,
    borderWidth,
    barWidth,
    headerLineWidth,
    headerHorizontalPadding
)

/** [this] with the fields given changed, and the rest as they are. */
@Suppress("LongParameterList") // One for each field of the style.
private fun CodeBlockStyle.with(
    shape: ShapeSpec = this.shape,
    horizontalPadding: Dp = this.horizontalPadding,
    verticalPadding: Dp = this.verticalPadding,
    linePadding: Dp = this.linePadding,
    headerHeight: Dp = this.headerHeight,
    gutterGap: Dp = this.gutterGap,
    iconSize: IconSizeSpec = this.iconSize,
    borderWidth: Dp = this.borderWidth,
    barWidth: Dp = this.barWidth,
    headerLineWidth: Dp = this.headerLineWidth,
    headerHorizontalPadding: Dp = this.headerHorizontalPadding
): CodeBlockStyle = CodeBlockStyle(
    shape = shape,
    horizontalPadding = horizontalPadding,
    verticalPadding = verticalPadding,
    linePadding = linePadding,
    headerHeight = headerHeight,
    gutterGap = gutterGap,
    iconSize = iconSize,
    borderWidth = borderWidth,
    barWidth = barWidth,
    headerLineWidth = headerLineWidth,
    headerHorizontalPadding = headerHorizontalPadding
)
