package com.pantrixui.android.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.filedrop.FileDropStyle
import com.pantrixui.android.components.elements.filedrop.FileItemStyle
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
 * A drop zone's style and its file row's: tall enough for a thumb; density scales the room, the gaps and the dashes'
 * gaps and leaves the edge, the dashes, the corners and the icons; a brand, a theme or a call changes one field at a
 * time.
 */
@RunWith(RobolectricTestRunner::class)
class FileDropStyleTest {
    @Test
    fun the_zone_and_its_rows_are_tall_enough_for_a_thumb() {
        assertEquals(PHONE_ZONE, FileDropStyle.preset)
        assertEquals(PHONE_ROW, FileItemStyle.preset)
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        ZONE_CHANGES.forEach { (name, one) ->
            val expected = one(PHONE_ZONE)
            assertNotEquals(PHONE_ZONE, expected, "$name is changed to what it was")
            assertEquals(expected, PHONE_ZONE.merge(one(FileDropStyle())), "$name alone")
        }
        assertEquals(PHONE_ZONE, PHONE_ZONE.merge(FileDropStyle()))
        assertSame(PHONE_ZONE, PHONE_ZONE.merge(null))
        ROW_CHANGES.forEach { (name, one) ->
            val expected = one(PHONE_ROW)
            assertNotEquals(PHONE_ROW, expected, "$name is changed to what it was")
            assertEquals(expected, PHONE_ROW.merge(one(FileItemStyle())), "$name alone")
        }
        assertEquals(PHONE_ROW, PHONE_ROW.merge(FileItemStyle()))
        assertSame(PHONE_ROW, PHONE_ROW.merge(null))
    }

    @Test
    fun a_style_given_nothing_sets_nothing() {
        assertEquals(ShapeSpec.Unspecified, FileDropStyle().shape)
        assertEquals(List(ZONE_DIMENSIONS) { Dp.Unspecified }, FileDropStyle().dimensions())
        assertEquals(ShapeSpec.Unspecified, FileItemStyle().shape)
        assertEquals(List(ROW_DIMENSIONS) { Dp.Unspecified }, FileItemStyle().dimensions())
    }

    /** The room, the gaps and the dashes' gaps are air; the edge, the dashes, the corners and the icons are not. */
    @Test
    fun density_scales_the_room_and_leaves_the_edge_and_the_icons() {
        assertSame(PHONE_ZONE, PHONE_ZONE.scaled(1f))
        val zone = PHONE_ZONE.scaled(1.5f)
        assertEquals(listOf(210.dp, 24.dp, 1.dp, 6.dp, 6.dp, 32.dp, 12.dp), zone.dimensions())
        assertEquals(PHONE_ZONE.shape, zone.shape)
        assertSame(PHONE_ROW, PHONE_ROW.scaled(1f))
        val row = PHONE_ROW.scaled(1.5f)
        assertEquals(listOf(84.dp, 18.dp, 12.dp, 1.dp, 24.dp, 18.dp, 6.dp), row.dimensions())
        assertEquals(PHONE_ROW.shape, row.shape)
        PantrixDensity.entries.forEach { density ->
            assertEquals(PHONE_ZONE.scaled(density.scale), FileDropStyle.resolve(density = density))
            assertEquals(PHONE_ROW.scaled(density.scale), FileItemStyle.resolve(density = density))
        }
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        assertEquals(PHONE_ZONE, PHONE_ZONE.with())
        assertEquals(PHONE_ZONE.hashCode(), PHONE_ZONE.with().hashCode())
        val zones = ZONE_CHANGES.map { (_, one) -> one(PHONE_ZONE) }
        zones.forEach { assertNotEquals(PHONE_ZONE, it) }
        assertEquals(zones.size + 1, (zones + PHONE_ZONE).map { it.hashCode() }.toSet().size, "two hash alike")
        assertNotEquals<Any>(PHONE_ZONE, ShapeRole.Medium)
        assertEquals(
            "FileDropStyle(shape=Medium, minHeight=${140.dp}, padding=${16.dp}, borderWidth=${1.dp}, " +
                "dashLength=${6.dp}, dashGap=${4.dp}, iconSize=${IconSizeSpec.Fixed(32.dp)}, gap=${8.dp})",
            PHONE_ZONE.toString()
        )
        assertEquals(PHONE_ROW, PHONE_ROW.with())
        assertEquals(PHONE_ROW.hashCode(), PHONE_ROW.with().hashCode())
        val rows = ROW_CHANGES.map { (_, one) -> one(PHONE_ROW) }
        rows.forEach { assertNotEquals(PHONE_ROW, it) }
        assertEquals(rows.size + 1, (rows + PHONE_ROW).map { it.hashCode() }.toSet().size, "two hash alike")
        assertNotEquals<Any>(PHONE_ROW, ShapeRole.Small)
        assertEquals(
            "FileItemStyle(shape=Small, minHeight=${56.dp}, horizontalPadding=${12.dp}, verticalPadding=${8.dp}, " +
                "borderWidth=${1.dp}, iconSize=${IconSizeRole.ExtraLarge}, gap=${12.dp}, progressHeight=${4.dp})",
            PHONE_ROW.toString()
        )
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val zone = ComponentTokenOverrides(
            shapes = mapOf("fileDrop.shape" to ShapeRole.Full),
            dimensions = mapOf(
                "fileDrop.minHeight" to 100.dp,
                "fileDrop.padding" to 10.dp,
                "fileDrop.borderWidth" to 2.dp,
                "fileDrop.dashLength" to 8.dp,
                "fileDrop.dashGap" to 5.dp,
                "fileDrop.iconSize" to 30.dp,
                "fileDrop.gap" to 7.dp
            )
        )
        assertEquals(
            FileDropStyle(ShapeRole.Full, 100.dp, 10.dp, 2.dp, 8.dp, 5.dp, IconSizeSpec.Fixed(30.dp), 7.dp),
            FileDropStyle.brandOverride(zone)
        )
        val row = ComponentTokenOverrides(
            shapes = mapOf("fileItem.shape" to ShapeRole.Full),
            dimensions = mapOf(
                "fileItem.minHeight" to 50.dp,
                "fileItem.horizontalPadding" to 11.dp,
                "fileItem.verticalPadding" to 7.dp,
                "fileItem.borderWidth" to 2.dp,
                "fileItem.iconSize" to 22.dp,
                "fileItem.gap" to 9.dp,
                "fileItem.progressHeight" to 5.dp
            )
        )
        assertEquals(
            FileItemStyle(ShapeRole.Full, 50.dp, 11.dp, 7.dp, 2.dp, IconSizeSpec.Fixed(22.dp), 9.dp, 5.dp),
            FileItemStyle.brandOverride(row)
        )
        val none = ComponentTokenOverrides(dimensions = mapOf("menu.gap" to 4.dp))
        assertNull(FileDropStyle.brandOverride(none))
        assertNull(FileItemStyle.brandOverride(none))
    }

    @Test
    fun a_theme_s_override_goes_over_the_brand_s_and_the_density_over_both() {
        val brand = ComponentTokenOverrides(dimensions = mapOf("fileDrop.minHeight" to 100.dp))
        val styles = pantrixStyles(FileDropStyle.override(FileDropStyle(gap = 2.dp)))
        val branded = PHONE_ZONE.with(minHeight = 100.dp)
        assertEquals(branded, FileDropStyle.resolve(brand))
        assertEquals(branded.with(gap = 2.dp), FileDropStyle.resolve(brand, styles))
    }
}

private val PHONE_ZONE = FileDropStyle(
    ShapeRole.Medium,
    140.dp,
    16.dp,
    1.dp,
    6.dp,
    4.dp,
    IconSizeSpec.Fixed(32.dp),
    8.dp
)
private val PHONE_ROW = FileItemStyle(ShapeRole.Small, 56.dp, 12.dp, 8.dp, 1.dp, IconSizeRole.ExtraLarge, 12.dp, 4.dp)

private const val ZONE_DIMENSIONS = 7
private const val ROW_DIMENSIONS = 7

private val ZONE_CHANGES: List<Pair<String, (FileDropStyle) -> FileDropStyle>> = listOf(
    "shape" to { it.with(shape = ShapeRole.Full) },
    "minHeight" to { it.with(minHeight = 100.dp) },
    "padding" to { it.with(padding = 10.dp) },
    "borderWidth" to { it.with(borderWidth = 2.dp) },
    "dashLength" to { it.with(dashLength = 8.dp) },
    "dashGap" to { it.with(dashGap = 5.dp) },
    "iconSize" to { it.with(iconSize = IconSizeSpec.Fixed(30.dp)) },
    "gap" to { it.with(gap = 7.dp) }
)

private val ROW_CHANGES: List<Pair<String, (FileItemStyle) -> FileItemStyle>> = listOf(
    "shape" to { it.with(shape = ShapeRole.Full) },
    "minHeight" to { it.with(minHeight = 50.dp) },
    "horizontalPadding" to { it.with(horizontalPadding = 11.dp) },
    "verticalPadding" to { it.with(verticalPadding = 7.dp) },
    "borderWidth" to { it.with(borderWidth = 2.dp) },
    "iconSize" to { it.with(iconSize = IconSizeSpec.Fixed(22.dp)) },
    "gap" to { it.with(gap = 9.dp) },
    "progressHeight" to { it.with(progressHeight = 5.dp) }
)

private fun FileDropStyle.dimensions(): List<Dp> =
    listOf(minHeight, padding, borderWidth, dashLength, dashGap, iconSize.onOwnScale, gap)

private fun FileItemStyle.dimensions(): List<Dp> =
    listOf(minHeight, horizontalPadding, verticalPadding, borderWidth, iconSize.onOwnScale, gap, progressHeight)

@Suppress("LongParameterList") // One for each field of the style.
private fun FileDropStyle.with(
    shape: ShapeSpec = this.shape,
    minHeight: Dp = this.minHeight,
    padding: Dp = this.padding,
    borderWidth: Dp = this.borderWidth,
    dashLength: Dp = this.dashLength,
    dashGap: Dp = this.dashGap,
    iconSize: IconSizeSpec = this.iconSize,
    gap: Dp = this.gap
): FileDropStyle = FileDropStyle(shape, minHeight, padding, borderWidth, dashLength, dashGap, iconSize, gap)

@Suppress("LongParameterList") // One for each field of the style.
private fun FileItemStyle.with(
    shape: ShapeSpec = this.shape,
    minHeight: Dp = this.minHeight,
    horizontalPadding: Dp = this.horizontalPadding,
    verticalPadding: Dp = this.verticalPadding,
    borderWidth: Dp = this.borderWidth,
    iconSize: IconSizeSpec = this.iconSize,
    gap: Dp = this.gap,
    progressHeight: Dp = this.progressHeight
): FileItemStyle =
    FileItemStyle(shape, minHeight, horizontalPadding, verticalPadding, borderWidth, iconSize, gap, progressHeight)
