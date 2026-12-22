package com.pantrixui.android.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.treeview.TreeViewStyle
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.foundation.token.iconsize.IconSizeRole
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.pantrixStyles
import com.pantrixui.android.foundation.token.typography.TypeRole
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertSame

/**
 * A tree's style: a row's height, the indent, the twisty's size, the gap, the padding, the guides' width, the corners
 * and the labels' type, of which density scales the room and leaves the rest, and which a brand, a theme or a call can
 * change one at a time.
 */
@RunWith(RobolectricTestRunner::class)
class TreeViewStyleTest {
    /** Android's list row: 48dp with a 24dp indent. */
    @Test
    fun a_row_is_android_s_list_row() {
        assertEquals(ANDROID, TreeViewStyle.preset)
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        CHANGES.forEach { (name, one) ->
            val expected = one(ANDROID)
            assertNotEquals(ANDROID, expected, "$name is changed to what it was")
            assertEquals(expected, ANDROID.merge(one(TreeViewStyle())), "$name alone")
        }
        assertEquals(ANDROID, ANDROID.merge(TreeViewStyle()))
        assertSame(ANDROID, ANDROID.merge(null))
    }

    @Test
    fun a_style_given_nothing_sets_nothing() {
        val unset = TreeViewStyle()
        assertEquals(ShapeSpec.Unspecified, unset.shape)
        assertNull(unset.labelRole)
        assertEquals(List(DIMENSIONS) { Dp.Unspecified }, unset.dimensions())
    }

    /** The room around the words is air. The indent, an icon, a line and a shape are marks, and keep their size. */
    @Test
    fun density_scales_the_height_the_gap_and_the_padding_and_leaves_the_rest() {
        assertSame(ANDROID, ANDROID.scaled(1f))
        val scaled = ANDROID.scaled(1.5f)
        assertEquals(listOf(72.dp, 24.dp, 20.dp, 12.dp, 12.dp, 1.dp), scaled.dimensions())
        assertEquals(ANDROID.shape, scaled.shape)
        assertEquals(ANDROID.labelRole, scaled.labelRole)
        PantrixDensity.entries.forEach { density ->
            val resolved = TreeViewStyle.resolve(density = density)
            assertEquals(ANDROID.scaled(density.scale), resolved, "at $density")
        }
        assertEquals(TreeViewStyle(rowHeight = 60.dp), TreeViewStyle(rowHeight = 40.dp).scaled(1.5f))
        assertEquals(TreeViewStyle(indent = 20.dp), TreeViewStyle(indent = 20.dp).scaled(1.5f))
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        val same = ANDROID.with()
        assertEquals(ANDROID, same)
        assertEquals(ANDROID.hashCode(), same.hashCode())
        val others = CHANGES.map { (_, one) -> one(ANDROID) }
        others.forEach { other -> assertNotEquals(ANDROID, other) }
        assertEquals(others.size + 1, (others + ANDROID).map { it.hashCode() }.toSet().size, "two of them hash alike")
        assertNotEquals<Any>(ANDROID, ShapeRole.Small)
        assertEquals(
            "TreeViewStyle(shape=Small, rowHeight=${48.dp}, indent=${24.dp}, iconSize=${IconSizeRole.Large}, " +
                "gap=${8.dp}, horizontalPadding=${8.dp}, guideWidth=${1.dp}, labelRole=Body)",
            ANDROID.toString()
        )
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            shapes = mapOf("treeView.shape" to ShapeRole.Full),
            dimensions = mapOf(
                "treeView.rowHeight" to 40.dp,
                "treeView.indent" to 18.dp,
                "treeView.iconSize" to 22.dp,
                "treeView.gap" to 10.dp,
                "treeView.horizontalPadding" to 12.dp,
                "treeView.guideWidth" to 2.dp
            )
        )
        val branded = TreeViewStyle(
            shape = ShapeRole.Full,
            rowHeight = 40.dp,
            indent = 18.dp,
            iconSize = IconSizeSpec.Fixed(22.dp),
            gap = 10.dp,
            horizontalPadding = 12.dp,
            guideWidth = 2.dp
        )
        assertEquals(branded, TreeViewStyle.brandOverride(brand))
        val indentOnly = ComponentTokenOverrides(dimensions = mapOf("treeView.indent" to 18.dp))
        assertEquals(TreeViewStyle(indent = 18.dp), TreeViewStyle.brandOverride(indentOnly))
        assertNull(TreeViewStyle.brandOverride(ComponentTokenOverrides(dimensions = mapOf("card.elevation" to 4.dp))))
    }

    @Test
    fun a_theme_s_override_goes_over_the_brand_s_and_the_density_over_both() {
        val brand = ComponentTokenOverrides(dimensions = mapOf("treeView.rowHeight" to 40.dp))
        val styles = pantrixStyles(TreeViewStyle.override(TreeViewStyle(indent = 30.dp)))
        val branded = ANDROID.with(rowHeight = 40.dp)
        assertEquals(branded, TreeViewStyle.resolve(brand))
        assertEquals(branded.with(indent = 30.dp), TreeViewStyle.resolve(brand, styles))
    }
}

private val ANDROID = TreeViewStyle(
    shape = ShapeRole.Small,
    rowHeight = 48.dp,
    indent = 24.dp,
    iconSize = IconSizeRole.Large,
    gap = 8.dp,
    horizontalPadding = 8.dp,
    guideWidth = 1.dp,
    labelRole = TypeRole.Body
)

/** How many of a style's fields are sizes: all but its shape. */
private const val DIMENSIONS = 6

/** Each field changed by itself, by its name. */
private val CHANGES: List<Pair<String, (TreeViewStyle) -> TreeViewStyle>> = listOf(
    "shape" to { it.with(shape = ShapeRole.Full) },
    "rowHeight" to { it.with(rowHeight = 40.dp) },
    "indent" to { it.with(indent = 18.dp) },
    "iconSize" to { it.with(iconSize = IconSizeSpec.Fixed(22.dp)) },
    "gap" to { it.with(gap = 10.dp) },
    "horizontalPadding" to { it.with(horizontalPadding = 12.dp) },
    "guideWidth" to { it.with(guideWidth = 2.dp) },
    "labelRole" to { it.with(labelRole = TypeRole.Code) }
)

private fun TreeViewStyle.dimensions(): List<Dp> =
    listOf(rowHeight, indent, iconSize.onOwnScale, gap, horizontalPadding, guideWidth)

/** [this] with the fields given changed, and the rest as they are. */
@Suppress("LongParameterList") // One for each field of the style.
private fun TreeViewStyle.with(
    shape: ShapeSpec = this.shape,
    rowHeight: Dp = this.rowHeight,
    indent: Dp = this.indent,
    iconSize: IconSizeSpec = this.iconSize,
    gap: Dp = this.gap,
    horizontalPadding: Dp = this.horizontalPadding,
    guideWidth: Dp = this.guideWidth,
    labelRole: TypeRole? = this.labelRole
): TreeViewStyle = TreeViewStyle(
    shape = shape,
    rowHeight = rowHeight,
    indent = indent,
    iconSize = iconSize,
    gap = gap,
    horizontalPadding = horizontalPadding,
    guideWidth = guideWidth,
    labelRole = labelRole
)
