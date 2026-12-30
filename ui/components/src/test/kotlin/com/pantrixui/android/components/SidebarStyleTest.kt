package com.pantrixui.android.components

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.navigation.sidebar.SidebarGroup
import com.pantrixui.android.components.navigation.sidebar.SidebarItem
import com.pantrixui.android.components.navigation.sidebar.SidebarStyle
import com.pantrixui.android.components.navigation.sidebar.adaptiveSidebarCollapses
import com.pantrixui.android.components.navigation.sidebar.requireNoSections
import com.pantrixui.android.components.navigation.sidebar.sectionOf
import com.pantrixui.android.foundation.icons.PantrixIcons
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
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * A sidebar's style: its width as a column and as a rail, its rows at both levels, the line down a section and the
 * mark on the rail's edge, which Android's preset sets, of which density scales the rows and the room in them and
 * leaves the rest, and which a brand, a theme or a call can change one at a time. With it, what a sidebar's
 * rows are told by, its items and its groups, and the rule an adaptive sidebar takes its rail by.
 */
@RunWith(RobolectricTestRunner::class)
class SidebarStyleTest {
    @Test
    fun the_preset_is_a_column_of_248dp_with_rows_for_a_finger() {
        assertEquals(PHONE, SidebarStyle.preset)
        assertEquals(SIDEBAR_WIDTH, SidebarStyle.preset.width)
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        CHANGES.forEach { (name, one) ->
            val expected = one(PHONE)
            assertNotEquals(PHONE, expected, "$name is changed to what it was")
            assertEquals(expected, PHONE.merge(one(SidebarStyle())), "$name alone")
        }
        assertEquals(PHONE, PHONE.merge(SidebarStyle()))
        assertSame(PHONE, PHONE.merge(null))
    }

    @Test
    fun a_style_given_nothing_sets_nothing() {
        val unset = SidebarStyle()
        assertEquals(ShapeSpec.Unspecified, unset.shape)
        assertEquals(List(DIMENSIONS) { Dp.Unspecified }, unset.dimensions())
    }

    /** The rows and the room in them are air. A width, an icon, an indent and a line are not: they stay. */
    @Test
    fun density_scales_the_rows_and_the_room_in_them_and_leaves_the_rest() {
        assertSame(PHONE, PHONE.scaled(1f))
        val scaled = PHONE.scaled(1.5f)
        assertEquals(
            listOf(66.dp, 60.dp, 18.dp, 18.dp),
            listOf(scaled.rowHeight, scaled.childRowHeight, scaled.horizontalPadding, scaled.iconGap)
        )
        assertEquals(
            listOf(PHONE.width, PHONE.iconSize, PHONE.childIndent, PHONE.guideWidth),
            listOf(scaled.width, scaled.iconSize, scaled.childIndent, scaled.guideWidth)
        )
        // The rail's width, its icon and its mark are no air either.
        assertEquals(
            listOf(PHONE.collapsedWidth, PHONE.collapsedIconSize, PHONE.markerSize),
            listOf(scaled.collapsedWidth, scaled.collapsedIconSize, scaled.markerSize)
        )
        assertEquals(PHONE.shape, scaled.shape)
        PantrixDensity.entries.forEach { density ->
            val resolved = SidebarStyle.resolve(density = density)
            assertEquals(PHONE.scaled(density.scale), resolved, "at $density")
        }
    }

    /** A style that sets one field is still a style that sets one field after it is scaled. */
    @Test
    fun what_a_style_does_not_set_stays_unset_when_it_is_scaled() {
        assertEquals(SidebarStyle(rowHeight = 60.dp), SidebarStyle(rowHeight = 40.dp).scaled(1.5f))
        assertEquals(SidebarStyle(width = 300.dp), SidebarStyle(width = 300.dp).scaled(1.5f))
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        val same = PHONE.with()
        assertEquals(PHONE, same)
        assertEquals(PHONE.hashCode(), same.hashCode())
        val others = CHANGES.map { (_, one) -> one(PHONE) }
        others.forEach { other -> assertNotEquals(PHONE, other) }
        assertEquals(others.size + 1, (others + PHONE).map { it.hashCode() }.toSet().size, "two of them hash alike")
        assertNotEquals<Any>(PHONE, ShapeRole.Medium)
        assertEquals(
            "SidebarStyle(width=${248.dp}, collapsedWidth=${76.dp}, rowHeight=${44.dp}, childRowHeight=${40.dp}, " +
                "shape=Medium, horizontalPadding=${12.dp}, iconSize=${IconSizeRole.Large}, " +
                "collapsedIconSize=${IconSizeRole.ExtraLarge}, iconGap=${12.dp}, childIndent=${32.dp}, " +
                "guideWidth=${1.dp}, markerSize=${4.dp}, columnMarker=null, headerDivider=null)",
            PHONE.toString()
        )
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            shapes = mapOf("sidebar.shape" to ShapeRole.Large),
            dimensions = mapOf(
                "sidebar.width" to 280.dp,
                "sidebar.collapsedWidth" to 80.dp,
                "sidebar.rowHeight" to 48.dp,
                "sidebar.childRowHeight" to 42.dp,
                "sidebar.horizontalPadding" to 16.dp,
                "sidebar.iconSize" to 22.dp,
                "sidebar.collapsedIconSize" to 26.dp,
                "sidebar.iconGap" to 14.dp,
                "sidebar.childIndent" to 36.dp,
                "sidebar.guideWidth" to 2.dp,
                "sidebar.markerSize" to 6.dp
            )
        )
        val branded = SidebarStyle(
            width = 280.dp,
            collapsedWidth = 80.dp,
            rowHeight = 48.dp,
            childRowHeight = 42.dp,
            shape = ShapeRole.Large,
            horizontalPadding = 16.dp,
            iconSize = IconSizeSpec.Fixed(22.dp),
            collapsedIconSize = IconSizeSpec.Fixed(26.dp),
            iconGap = 14.dp,
            childIndent = 36.dp,
            guideWidth = 2.dp,
            markerSize = 6.dp
        )
        assertEquals(branded, SidebarStyle.brandOverride(brand))
        val flags = ComponentTokenOverrides(flags = mapOf("sidebar.headerDivider" to false))
        assertEquals(SidebarStyle(headerDivider = false), SidebarStyle.brandOverride(flags))
        // One token is enough: the other fields stay unset, and the preset keeps them.
        val widthOnly = ComponentTokenOverrides(dimensions = mapOf("sidebar.width" to 280.dp))
        assertEquals(SidebarStyle(width = 280.dp), SidebarStyle.brandOverride(widthOnly))
        assertNull(SidebarStyle.brandOverride(ComponentTokenOverrides(dimensions = mapOf("icon.size" to 24.dp))))
    }

    @Test
    fun a_theme_s_override_goes_over_the_brand_s_and_the_density_over_both() {
        val brand = ComponentTokenOverrides(dimensions = mapOf("sidebar.width" to 280.dp))
        val circle = ShapeSpec.Fixed(CircleShape)
        val styles = pantrixStyles(SidebarStyle.override(SidebarStyle(shape = circle, childIndent = 40.dp)))
        val branded = PHONE.with(width = 280.dp)
        assertEquals(branded, SidebarStyle.resolve(brand))
        val themed = branded.with(shape = circle, childIndent = 40.dp)
        assertEquals(themed, SidebarStyle.resolve(brand, styles))
        assertEquals(
            themed.scaled(PantrixDensity.Spacious.scale),
            SidebarStyle.resolve(brand, styles, PantrixDensity.Spacious)
        )
    }

    @Test
    fun items_and_groups_with_the_same_values_are_equal_and_say_what_they_hold() {
        val crashes = SidebarItem("crashes", "Crashes")
        val quality = SidebarItem("quality", "Quality", PantrixIcons.Search, listOf(crashes), tagKey = "q")
        val again = listOf(SidebarItem("crashes", "Crashes"))
        val same = SidebarItem("quality", "Quality", PantrixIcons.Search, again, tagKey = "q")
        assertEquals(quality, same)
        assertEquals(quality.hashCode(), same.hashCode())
        val others = listOf(
            SidebarItem("quality", "Quality", PantrixIcons.Search, listOf(crashes), detail = "87 open", tagKey = "q"),
            SidebarItem("other", "Quality", PantrixIcons.Search, listOf(crashes), tagKey = "q"),
            SidebarItem("quality", "Other", PantrixIcons.Search, listOf(crashes), tagKey = "q"),
            SidebarItem("quality", "Quality", PantrixIcons.Star, listOf(crashes), tagKey = "q"),
            SidebarItem("quality", "Quality", PantrixIcons.Search, emptyList(), tagKey = "q"),
            SidebarItem("quality", "Quality", PantrixIcons.Search, listOf(crashes), enabled = false, tagKey = "q"),
            SidebarItem("quality", "Quality", PantrixIcons.Search, listOf(crashes), tagKey = "other")
        )
        others.forEach { other -> assertNotEquals(quality, other) }
        assertEquals(others.size + 1, (others + quality).map { it.hashCode() }.toSet().size, "two hash alike")
        assertNotEquals<Any>(quality, "quality")
        val said = "SidebarItem(key=quality, label=Quality, children=1, detail=null, enabled=true, badge=false, " +
            "tagKey=q)"
        assertEquals(said, quality.toString())
        val untold = listOf(crashes.detail, crashes.enabled, crashes.tagKey)
        assertEquals(listOf(null, true, null), untold, "what an item has untold")

        val group = SidebarGroup(crashes, quality)
        assertEquals(SidebarGroup(listOf(crashes, quality)), group)
        assertEquals(SidebarGroup(listOf(crashes, quality)).hashCode(), group.hashCode())
        assertNotEquals(SidebarGroup(quality, crashes), group, "the order is part of a group")
        assertNotEquals<Any>(group, listOf(crashes, quality))
        assertEquals("SidebarGroup(2 items, title=null)", group.toString())
        val titled = SidebarGroup(listOf(crashes, quality), title = "Quality")
        assertNotEquals(titled, group, "the title is part of a group")
        assertNotEquals(titled.hashCode(), group.hashCode())
        assertEquals("Quality", titled.title)
        assertEquals("SidebarGroup(2 items, title=Quality)", titled.toString())
    }

    /**
     * The section that holds a destination is found by the destination's key: it is the one written heavier, and the
     * one the rail marks. A top-level destination has none, and neither has a section itself.
     */
    @Test
    fun the_section_that_holds_a_destination_is_found_by_the_destination_s_key() {
        val quality = SidebarItem("quality", "Quality", children = listOf(SidebarItem("crashes", "Crashes")))
        val analytics = SidebarItem("analytics", "Analytics", children = listOf(SidebarItem("events", "Events")))
        val groups = listOf(SidebarGroup(SidebarItem("overview", "Overview")), SidebarGroup(quality, analytics))
        assertEquals("quality", groups.sectionOf("crashes"))
        assertEquals("analytics", groups.sectionOf("events"))
        assertNull(groups.sectionOf("overview"), "a top-level destination")
        assertNull(groups.sectionOf("quality"), "a section itself")
        assertNull(groups.sectionOf("nowhere"))
        assertNull(groups.sectionOf(null))
        assertNull(emptyList<SidebarGroup>().sectionOf("crashes"))
    }

    /**
     * An adaptive sidebar takes its rail where its column would leave what stands beside it less than the page needs
     * for two panes, and keeps the column with exactly that much or more. Room without an end leaves any amount.
     */
    @Test
    fun an_adaptive_sidebar_takes_the_rail_where_its_column_would_leave_the_page_too_little() {
        assertTrue(adaptiveSidebarCollapses(offered = 1087.dp, column = 248.dp, contentMinimum = 840.dp))
        assertFalse(adaptiveSidebarCollapses(offered = 1088.dp, column = 248.dp, contentMinimum = 840.dp))
        assertTrue(adaptiveSidebarCollapses(offered = 400.dp, column = 248.dp, contentMinimum = 840.dp))
        // A wider column leaves less, and a page that needs less is left enough.
        assertTrue(adaptiveSidebarCollapses(offered = 1100.dp, column = 300.dp, contentMinimum = 840.dp))
        assertFalse(adaptiveSidebarCollapses(offered = 900.dp, column = 248.dp, contentMinimum = 600.dp))
        assertFalse(adaptiveSidebarCollapses(offered = Dp.Infinity, column = 248.dp, contentMinimum = 840.dp))
    }

    /** A pinned destination is under the rows, where a section would have nowhere to open what it holds. */
    @Test
    fun a_pinned_destination_that_has_children_is_refused_by_its_key() {
        val section = SidebarItem("quality", "Quality", children = listOf(SidebarItem("crashes", "Crashes")))
        requireNoSections(listOf(SidebarItem("settings", "Settings"), SidebarItem("help", "Help")))
        requireNoSections(emptyList())
        val refused = assertFailsWith<IllegalArgumentException> {
            requireNoSections(listOf(SidebarItem("settings", "Settings"), section))
        }
        assertTrue("quality" in refused.message.orEmpty(), "the message does not name the section: ${refused.message}")
        assertTrue("settings" !in refused.message.orEmpty(), "the message names a destination that is none")
    }
}

/** The Android and the iOS preset, which the tests change a field at a time. */
private val PHONE = SidebarStyle(
    width = 248.dp,
    collapsedWidth = 76.dp,
    rowHeight = 44.dp,
    childRowHeight = 40.dp,
    shape = ShapeRole.Medium,
    horizontalPadding = 12.dp,
    iconSize = IconSizeRole.Large,
    collapsedIconSize = IconSizeRole.ExtraLarge,
    iconGap = 12.dp,
    childIndent = 32.dp,
    guideWidth = 1.dp,
    markerSize = 4.dp
)

private val SIDEBAR_WIDTH = 248.dp

/** How many of a style's fields are sizes. */
private const val DIMENSIONS = 11

/** Each field changed by itself, by its name. */
private val CHANGES: List<Pair<String, (SidebarStyle) -> SidebarStyle>> = listOf(
    "width" to { it.with(width = 300.dp) },
    "collapsedWidth" to { it.with(collapsedWidth = 90.dp) },
    "rowHeight" to { it.with(rowHeight = 50.dp) },
    "childRowHeight" to { it.with(childRowHeight = 46.dp) },
    "shape" to { it.with(shape = ShapeRole.Large) },
    "horizontalPadding" to { it.with(horizontalPadding = 20.dp) },
    "iconSize" to { it.with(iconSize = IconSizeSpec.Fixed(26.dp)) },
    "collapsedIconSize" to { it.with(collapsedIconSize = IconSizeSpec.Fixed(30.dp)) },
    "iconGap" to { it.with(iconGap = 6.dp) },
    "childIndent" to { it.with(childIndent = 48.dp) },
    "guideWidth" to { it.with(guideWidth = 3.dp) },
    "markerSize" to { it.with(markerSize = 7.dp) },
    "columnMarker" to { it.with(columnMarker = true) },
    "headerDivider" to { it.with(headerDivider = false) }
)

private fun SidebarStyle.dimensions(): List<Dp> = listOf(
    width,
    collapsedWidth,
    rowHeight,
    childRowHeight,
    horizontalPadding,
    iconSize.onOwnScale,
    collapsedIconSize.onOwnScale,
    iconGap,
    childIndent,
    guideWidth,
    markerSize
)

/** [this] with the fields given changed, and the rest as they are. */
@Suppress("LongParameterList") // One for each field of the style.
private fun SidebarStyle.with(
    rowHeight: Dp = this.rowHeight,
    childRowHeight: Dp = this.childRowHeight,
    shape: ShapeSpec = this.shape,
    horizontalPadding: Dp = this.horizontalPadding,
    iconSize: IconSizeSpec = this.iconSize,
    iconGap: Dp = this.iconGap,
    childIndent: Dp = this.childIndent,
    guideWidth: Dp = this.guideWidth,
    width: Dp = this.width,
    collapsedWidth: Dp = this.collapsedWidth,
    collapsedIconSize: IconSizeSpec = this.collapsedIconSize,
    markerSize: Dp = this.markerSize,
    columnMarker: Boolean? = this.columnMarker,
    headerDivider: Boolean? = this.headerDivider
): SidebarStyle = SidebarStyle(
    width = width,
    collapsedWidth = collapsedWidth,
    rowHeight = rowHeight,
    childRowHeight = childRowHeight,
    shape = shape,
    horizontalPadding = horizontalPadding,
    iconSize = iconSize,
    collapsedIconSize = collapsedIconSize,
    iconGap = iconGap,
    childIndent = childIndent,
    guideWidth = guideWidth,
    markerSize = markerSize,
    columnMarker = columnMarker,
    headerDivider = headerDivider
)
