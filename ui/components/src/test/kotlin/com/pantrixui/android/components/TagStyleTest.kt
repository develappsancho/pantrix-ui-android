package com.pantrixui.android.components

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.tag.TagSizeStyle
import com.pantrixui.android.components.data.tag.TagStyle
import com.pantrixui.android.components.elements.divider.DividerDash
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
 * A tag's style: its corners and its edge, and for each of its four sizes a height, the room around its words, an
 * icon, a dot and a type, of which density scales the room and leaves the marks and the type, and which a brand, a
 * theme or a call can change one at a time.
 */
@RunWith(RobolectricTestRunner::class)
class TagStyleTest {
    /** Lower than a chip, a medium tag 24dp, and with small corners where a chip is round. */
    @Test
    fun a_tag_is_lower_than_a_chip() {
        assertEquals(ANDROID, TagStyle.preset)
    }

    /** Each size is taller than the one before it, and its words a step of the type scale: caption up to label. */
    @Test
    fun the_four_sizes_step_up_in_height_and_type() {
        assertEquals(listOf(18.dp, 20.dp, 22.dp, 28.dp), POINTER.sizes().map { it.height })
        assertEquals(listOf(20.dp, 22.dp, 24.dp, 32.dp), ANDROID.sizes().map { it.height })
        assertEquals(
            listOf(TypeRole.Caption, TypeRole.Caption, TypeRole.Footnote, TypeRole.Label),
            POINTER.sizes().map { it.textRole }
        )
        assertEquals(listOf(null, null, null, null), POINTER.sizes().map { it.textWeight }, "the roles' own weights")
    }

    @Test
    fun a_merged_size_takes_what_the_other_sets_and_keeps_the_rest() {
        SIZE_CHANGES.forEach { (name, one) ->
            val expected = one(MEDIUM)
            assertNotEquals(MEDIUM, expected, "$name is changed to what it was")
            assertEquals(expected, MEDIUM.merge(one(TagSizeStyle())), "$name alone")
        }
        assertEquals(MEDIUM, MEDIUM.merge(TagSizeStyle()))
        assertSame(MEDIUM, MEDIUM.merge(null))
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        val bold = TagSizeStyle(textWeight = FontWeight.Bold)
        val merged = ANDROID.merge(TagStyle(shape = ShapeRole.Full, small = bold))
        assertEquals(ShapeRole.Full, merged.shape)
        assertEquals(ANDROID.borderWidth, merged.borderWidth)
        assertEquals(ANDROID.small.merge(bold), merged.small)
        assertEquals(
            listOf(ANDROID.extraSmall, ANDROID.medium, ANDROID.large),
            listOf(merged.extraSmall, merged.medium, merged.large)
        )
        assertEquals(2.dp, ANDROID.merge(TagStyle(borderWidth = 2.dp)).borderWidth)
        val dashed = ANDROID.merge(TagStyle(borderDash = DividerDash(dash = 3.dp)))
        assertEquals(DividerDash(dash = 3.dp), dashed.borderDash)
        assertEquals(ANDROID.sizes(), dashed.sizes())
        assertEquals(dashed, dashed.merge(TagStyle()), "a style that sets no dash keeps the one there is")
        assertEquals(ANDROID, ANDROID.merge(TagStyle()))
        assertSame(ANDROID, ANDROID.merge(null))
    }

    @Test
    fun a_style_given_nothing_sets_nothing() {
        val unset = TagStyle()
        assertEquals(ShapeSpec.Unspecified, unset.shape)
        assertEquals(Dp.Unspecified, unset.borderWidth)
        assertNull(unset.borderDash)
        assertNull(ANDROID.borderDash)
        unset.sizes().forEach { size ->
            assertEquals(List(DIMENSIONS) { Dp.Unspecified }, size.dimensions())
            assertEquals(IconSizeSpec.Unspecified, size.iconSize)
            assertNull(size.textRole)
            assertNull(size.textWeight)
        }
    }

    /** The height and the room are air. The icon, the dot, the type, the edge and the corners are not. */
    @Test
    fun density_scales_the_height_and_the_room_and_leaves_the_marks_and_the_type() {
        assertSame(ANDROID, ANDROID.scaled(1f))
        assertSame(MEDIUM, MEDIUM.scaled(1f))
        val scaled = ANDROID.scaled(1.5f)
        assertEquals(listOf(36.dp, 12.dp, 6.dp, 6.dp), scaled.medium.dimensions())
        assertEquals(ANDROID.medium.iconSize, scaled.medium.iconSize)
        assertEquals(ANDROID.medium.textRole, scaled.medium.textRole)
        assertEquals(listOf(30.dp, 33.dp, 36.dp, 48.dp), scaled.sizes().map { it.height })
        assertEquals(ANDROID.shape, scaled.shape)
        assertEquals(ANDROID.borderWidth, scaled.borderWidth)
        val dash = DividerDash(dash = 3.dp, gap = 2.dp)
        assertEquals(dash, TagStyle(borderDash = dash).scaled(1.5f).borderDash, "a dash is a mark, and stays")
        PantrixDensity.entries.forEach { density ->
            val resolved = TagStyle.resolve(density = density)
            assertEquals(ANDROID.scaled(density.scale), resolved, "at $density")
        }
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        val same = MEDIUM.with()
        assertEquals(MEDIUM, same)
        assertEquals(MEDIUM.hashCode(), same.hashCode())
        val others = SIZE_CHANGES.map { (_, one) -> one(MEDIUM) }
        others.forEach { other -> assertNotEquals(MEDIUM, other) }
        assertEquals(others.size + 1, (others + MEDIUM).map { it.hashCode() }.toSet().size, "two of them hash alike")
        assertEquals(TagStyle(shape = ShapeRole.Full, medium = MEDIUM), TagStyle(shape = ShapeRole.Full, medium = same))
        assertNotEquals(TagStyle(small = SMALL), TagStyle(large = SMALL))
        assertNotEquals<Any>(TagStyle(), TagSizeStyle())
        val dashed = TagStyle(borderDash = DividerDash(dash = 3.dp))
        assertNotEquals(TagStyle(), dashed)
        assertNotEquals(TagStyle().hashCode(), dashed.hashCode())
        assertEquals(
            "TagSizeStyle(height=${22.dp}, horizontalPadding=${8.dp}, iconPadding=${4.dp}, " +
                "iconSize=${IconSizeRole.Small}, dotSize=${6.dp}, textRole=Footnote, textWeight=null)",
            MEDIUM.toString()
        )
        assertEquals(
            "TagStyle(shape=ExtraSmall, borderWidth=${1.dp}, extraSmall=${ANDROID.extraSmall}, " +
                "small=${ANDROID.small}, medium=${ANDROID.medium}, large=${ANDROID.large}, borderDash=null)",
            ANDROID.toString()
        )
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            shapes = mapOf("tag.shape" to ShapeRole.Full),
            dimensions = mapOf(
                "tag.borderWidth" to 2.dp,
                "tag.size.small.height" to 18.dp,
                "tag.size.medium.height" to 28.dp,
                "tag.size.medium.horizontalPadding" to 10.dp,
                "tag.size.medium.iconPadding" to 6.dp,
                "tag.size.medium.iconSize" to 16.dp,
                "tag.size.medium.dotSize" to 8.dp
            )
        )
        val branded = TagStyle(
            shape = ShapeRole.Full,
            borderWidth = 2.dp,
            small = TagSizeStyle(height = 18.dp),
            medium = TagSizeStyle(
                height = 28.dp,
                horizontalPadding = 10.dp,
                iconPadding = 6.dp,
                iconSize = IconSizeSpec.Fixed(16.dp),
                dotSize = 8.dp
            )
        )
        assertEquals(branded, TagStyle.brandOverride(brand))
        val dotOnly = ComponentTokenOverrides(dimensions = mapOf("tag.size.large.dotSize" to 8.dp))
        assertEquals(TagStyle(large = TagSizeStyle(dotSize = 8.dp)), TagStyle.brandOverride(dotOnly))
        assertNull(TagStyle.brandOverride(ComponentTokenOverrides(dimensions = mapOf("chip.height" to 40.dp))))
    }

    @Test
    fun a_theme_s_override_goes_over_the_brand_s_and_the_density_over_both() {
        val brand = ComponentTokenOverrides(dimensions = mapOf("tag.size.medium.height" to 28.dp))
        val roomier = TagStyle(medium = TagSizeStyle(horizontalPadding = 12.dp))
        val styles = pantrixStyles(TagStyle.override(roomier))
        val branded = ANDROID.merge(TagStyle(medium = TagSizeStyle(height = 28.dp)))
        assertEquals(branded, TagStyle.resolve(brand))
        assertEquals(branded.merge(roomier), TagStyle.resolve(brand, styles))
    }
}

private val EXTRA_SMALL = TagSizeStyle(
    height = 18.dp,
    horizontalPadding = 6.dp,
    iconPadding = 4.dp,
    iconSize = IconSizeRole.ExtraSmall,
    dotSize = 5.dp,
    textRole = TypeRole.Caption
)

private val SMALL = EXTRA_SMALL.with(height = 20.dp)

private val MEDIUM = TagSizeStyle(
    height = 22.dp,
    horizontalPadding = 8.dp,
    iconPadding = 4.dp,
    iconSize = IconSizeRole.Small,
    dotSize = 6.dp,
    textRole = TypeRole.Footnote
)

private val LARGE = TagSizeStyle(
    height = 28.dp,
    horizontalPadding = 12.dp,
    iconPadding = 6.dp,
    iconSize = IconSizeRole.Medium,
    dotSize = 8.dp,
    textRole = TypeRole.Label
)

private val POINTER = TagStyle(
    shape = ShapeRole.ExtraSmall,
    borderWidth = 1.dp,
    extraSmall = EXTRA_SMALL,
    small = SMALL,
    medium = MEDIUM,
    large = LARGE
)

/** Android's tags. */
private val ANDROID = TagStyle(
    shape = ShapeRole.ExtraSmall,
    borderWidth = 1.dp,
    extraSmall = EXTRA_SMALL.with(height = 20.dp),
    small = SMALL.with(height = 22.dp),
    medium = MEDIUM.with(height = 24.dp),
    large = LARGE.with(height = 32.dp)
)

/** How many of a size's fields are sizes in dp: its height, its room, the room by its icon and its dot. */
private const val DIMENSIONS = 4

/** Each field of a size changed by itself, by its name. */
private val SIZE_CHANGES: List<Pair<String, (TagSizeStyle) -> TagSizeStyle>> = listOf(
    "height" to { it.with(height = 28.dp) },
    "horizontalPadding" to { it.with(horizontalPadding = 10.dp) },
    "iconPadding" to { it.with(iconPadding = 6.dp) },
    "iconSize" to { it.with(iconSize = IconSizeSpec.Fixed(16.dp)) },
    "dotSize" to { it.with(dotSize = 8.dp) },
    "textRole" to { it.with(textRole = TypeRole.Label) },
    "textWeight" to { it.with(textWeight = FontWeight.Bold) }
)

/** The four sizes, from the smallest. */
private fun TagStyle.sizes(): List<TagSizeStyle> = listOf(extraSmall, small, medium, large)

private fun TagSizeStyle.dimensions(): List<Dp> = listOf(height, horizontalPadding, iconPadding, dotSize)

/** [this] with the fields given changed, and the rest as they are. */
private fun TagSizeStyle.with(
    height: Dp = this.height,
    horizontalPadding: Dp = this.horizontalPadding,
    iconPadding: Dp = this.iconPadding,
    iconSize: IconSizeSpec = this.iconSize,
    dotSize: Dp = this.dotSize,
    textRole: TypeRole? = this.textRole,
    textWeight: FontWeight? = this.textWeight
): TagSizeStyle = TagSizeStyle(
    height = height,
    horizontalPadding = horizontalPadding,
    iconPadding = iconPadding,
    iconSize = iconSize,
    dotSize = dotSize,
    textRole = textRole,
    textWeight = textWeight
)
