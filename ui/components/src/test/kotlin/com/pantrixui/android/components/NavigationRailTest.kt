package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.navigation.common.NavigationBadge
import com.pantrixui.android.components.navigation.common.NavigationColors
import com.pantrixui.android.components.navigation.common.NavigationItem
import com.pantrixui.android.components.navigation.navigationrail.NavigationRailStyle
import com.pantrixui.android.components.navigation.navigationrail.PantrixNavigationRail
import com.pantrixui.android.foundation.a11y.PantrixPlatform
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.android.foundation.token.typography.PantrixTypography
import com.pantrixui.android.testing.RecordingAnalytics
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * A navigation rail: which destination the app is at and what a press reports, what TalkBack is told, how the
 * destinations stand in the rail under its header, the room the rail keeps clear, and what it does where it is
 * shorter than what it holds. What one destination is, the rail shares with the bar: the bar's tests hold it.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class NavigationRailTest {
    @Test
    fun a_destination_is_a_tab_and_the_one_the_app_is_at_is_selected() = runComposeUiTest {
        setContent { TestTheme { Rail(selected = "inbox") } }
        MAIL.forEach { item ->
            onNodeWithTag(item(item.key)).assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))
        }
        onNodeWithTag(item("inbox")).assertIsSelected().assertContentDescriptionEquals("Inbox, 3 unread")
        onNodeWithTag(item("starred")).assertIsNotSelected()
        onNodeWithTag(item("profile")).assertIsNotSelected()
        // The rail is read in its own order, and its destinations are one group of things to choose among.
        onNodeWithTag(RAIL).assert(SemanticsMatcher.expectValue(SemanticsProperties.IsTraversalGroup, true))
        onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.SelectableGroup) and hasAnyAncestor(hasTestTag(RAIL)))
            .assertExists()
    }

    /**
     * A press is reported with the destination's key, as the rail's own event, and never its label. A press on the
     * destination the app is at is reported too, and says so.
     */
    @Test
    fun a_press_reports_the_destination_s_key_and_the_current_one_s_too() = runComposeUiTest {
        val pressed = mutableListOf<String>()
        val analytics = RecordingAnalytics()
        setContent {
            TestTheme(analytics = analytics) {
                TestScope("Mail") { Rail(selected = "inbox", onSelect = { pressed += it }) }
            }
        }
        onNodeWithTag("Mail.$RAIL.Item_profile").performClick()
        onNodeWithTag("Mail.$RAIL.Item_inbox").performClick()
        assertEquals(listOf("profile", "inbox"), pressed)
        val reported = listOf("profile" to "false", "inbox" to "true").map { (key, again) ->
            PantrixUiEvent(
                component = "NavigationRail",
                action = "select",
                testTag = "Mail.$RAIL",
                screen = "Mail",
                props = mapOf("destination" to key, "reselected" to again)
            )
        }
        assertEquals(reported, analytics.events)
    }

    @Test
    fun a_destination_that_cannot_be_pressed_reports_nothing() = runComposeUiTest {
        val pressed = mutableListOf<String>()
        val closed = MAIL.take(2) + NavigationItem("profile", "Profile", PantrixIcons.Person, enabled = false)
        setContent { TestTheme { Rail(items = closed, onSelect = { pressed += it }) } }
        onNodeWithTag(item("profile")).assertIsNotEnabled().performClick().assertIsNotSelected()
        assertTrue(pressed.isEmpty(), "a disabled destination reported $pressed")
    }

    /** A screen that belongs to no destination has none of them marked; a key of a destination's own tags it. */
    @Test
    fun the_app_can_be_at_none_of_the_destinations_and_a_destination_has_a_tag_of_its_own() = runComposeUiTest {
        var selected by mutableStateOf<String?>(null)
        val named = MAIL.take(2) + NavigationItem("profile", "Profile", PantrixIcons.Person, tagKey = "me")
        setContent { TestTheme { Rail(items = named, selected = selected) } }
        listOf("starred", "inbox", "me").forEach { key -> onNodeWithTag(item(key)).assertIsNotSelected() }
        onNodeWithTag(item("profile")).assertDoesNotExist()
        selected = "profile"
        waitForIdle()
        onNodeWithTag(item("me")).assertIsSelected()
    }

    /**
     * The rail is as wide as its style and as tall as the room it is given. Its destinations are as wide as the rail
     * and stand one under another from the top, the style's room over the first and its gap between two.
     */
    @Test
    fun the_destinations_stand_one_under_another_from_the_top_of_the_rail() = runComposeUiTest {
        setContent { TestTheme { Rail() } }
        val rail = bounds(RAIL)
        assertEquals(PRESET.width, rail.width)
        assertEquals(HEIGHT, rail.height)
        MAIL.forEachIndexed { index, item ->
            val destination = bounds(item(item.key))
            assertEquals(PRESET.width, destination.width, "how wide ${item.key} is")
            assertEquals(PRESET.itemMinHeight, destination.height, "how tall ${item.key} is")
            assertNear(rail.left, destination.left, "where ${item.key} begins")
            val top = PRESET.verticalPadding + (PRESET.itemMinHeight + PRESET.itemSpacing) * index
            assertNear(rail.top + top, destination.top, "how far down ${item.key} is")
        }
    }

    /**
     * A header stands over the destinations, in the middle of the rail's width, under the style's room, and the
     * destinations begin the style's gap under it.
     */
    @Test
    fun a_header_stands_over_the_destinations_in_the_middle_of_the_rail() = runComposeUiTest {
        setContent { TestTheme { Rail(header = { Box(Modifier.testTag("header").size(HEADER)) }) } }
        val rail = bounds(RAIL)
        val header = bounds("header")
        assertNear(rail.top + PRESET.verticalPadding, header.top, "the header's top")
        assertNear(rail.left + (PRESET.width - HEADER) / 2, header.left, "the header in the middle")
        assertNear(header.bottom + PRESET.headerGap, bounds(item("starred")).top, "the first destination under it")
    }

    /** The style says how wide the rail is, how tall a destination and how far apart, and the room around them. */
    @Test
    fun the_rail_s_style_says_its_width_its_destinations_height_and_the_room_between() = runComposeUiTest {
        val style = NavigationRailStyle(
            width = 96.dp,
            itemMinHeight = 72.dp,
            itemSpacing = 10.dp,
            headerGap = 20.dp,
            verticalPadding = 14.dp
        )
        setContent { TestTheme { Rail(style = style, header = { Box(Modifier.testTag("header").size(HEADER)) }) } }
        val rail = bounds(RAIL)
        assertEquals(96.dp, rail.width)
        val header = bounds("header")
        assertNear(rail.top + 14.dp, header.top, "the header under the style's room")
        val first = bounds(item("starred"))
        assertNear(header.bottom + 20.dp, first.top, "the first destination under the style's gap")
        assertEquals(96.dp, first.width)
        assertEquals(72.dp, first.height)
        assertNear(first.bottom + 10.dp, bounds(item("inbox")).top, "the second destination, the style's gap on")
    }

    /** A style, or a density, can make a destination lower than a finger needs: it stays as tall as that. */
    @Test
    fun a_destination_is_never_lower_than_the_platform_s_touch_target() = runComposeUiTest {
        val finger = PantrixPlatform().minTouchTarget
        val low = NavigationRailStyle(itemMinHeight = 24.dp, indicatorHeight = 20.dp, labelGap = 0.dp)
        setContent { TestTheme { Rail(style = low) } }
        assertTrue(finger > 24.dp, "the touch target is no taller than the style: nothing is told")
        assertEquals(finger, bounds(item("inbox")).height)
    }

    /**
     * The rail's geometry is its destinations': the label stands the style's gap under the pill's room, which is as
     * tall as the style says, and a badge's top is level with an icon as large as the style says.
     */
    @Test
    fun the_rail_s_style_says_what_a_destination_holds() = runComposeUiTest {
        val style = NavigationRailStyle(indicatorHeight = 36.dp, iconSize = IconSizeSpec.Fixed(28.dp), labelGap = 10.dp)
        setContent { TestTheme { Rail(style = style) } }
        val destination = bounds(item("inbox"))
        val label = boundsOf("Inbox")
        val stack = 36.dp + 10.dp + label.height
        val top = destination.top + (destination.height - stack) / 2
        assertNear(top + 36.dp + 10.dp, label.top, "the label under the pill's room and the gap")
        val badge = onNodeWithContentDescription("3 unread", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertNear(top + (36.dp - 28.dp) / 2, badge.top, "the badge's top, level with the icon's")
        val iconEnd = destination.left + destination.width / 2 + 28.dp / 2
        assertNear(iconEnd, badge.left + badge.width / 2, "the badge's middle, on the icon's far edge")
    }

    /**
     * The rail's fill runs behind the room it is told to keep clear, at its top, its bottom and its start, and what
     * it holds stays inside what is left: a scaffold's side bar is drawn behind the system's bars.
     */
    @Test
    fun the_rail_keeps_its_insets_clear_and_fills_behind_them() = runComposeUiTest {
        val insets = PaddingValues(start = 20.dp, top = 30.dp, bottom = 40.dp)
        setContent {
            TestTheme {
                Box(Modifier.background(COLOR_PAGE).padding(start = 10.dp)) { Rail(insets = insets) }
            }
        }
        val rail = bounds(RAIL)
        assertEquals(PRESET.width + 20.dp, rail.width, "the rail with the room at its start")
        assertEquals(HEIGHT, rail.height)
        val first = bounds(item("starred"))
        assertNear(rail.left + 20.dp, first.left, "where the first destination begins")
        assertEquals(PRESET.width, first.width)
        assertNear(rail.top + 30.dp + PRESET.verticalPadding, first.top, "how far down it is, under the room")
        val drawn = onNodeWithTag(RAIL).captureToImage().toPixelMap()
        val fill = LIGHT_THEME.surface
        assertEquals(fill, drawn[2, 2], "the fill behind the room at the top and the start")
        assertEquals(fill, drawn[2, drawn.height - 2], "the fill behind the room at the bottom")
    }

    /**
     * A rail shorter than what it holds scrolls its destinations, and its header stays where it is: the last
     * destination is out of sight until it is scrolled to, and the header has not moved for it.
     */
    @Test
    fun a_rail_shorter_than_its_destinations_scrolls_them_under_its_header() = runComposeUiTest {
        val many = (1..8).map { NavigationItem("place$it", "Place $it", PantrixIcons.Folder) }
        setContent {
            TestTheme {
                Rail(items = many, selected = "place1", header = { Box(Modifier.testTag("header").size(HEADER)) })
            }
        }
        val header = bounds("header")
        onNodeWithTag(item("place1")).assertIsDisplayed()
        onNodeWithTag(item("place8")).assertIsNotDisplayed()
        onNodeWithTag(item("place8")).performScrollTo()
        waitForIdle()
        onNodeWithTag(item("place8")).assertIsDisplayed()
        onNodeWithTag(item("place1")).assertIsNotDisplayed()
        assertEquals(header, bounds("header"), "the header, which does not scroll")
        assertEquals(HEIGHT, bounds(RAIL).height, "the rail is no taller for what it holds")
    }

    @Test
    fun right_to_left_the_rail_s_room_at_its_start_is_at_the_right() = runComposeUiTest {
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Row { Rail(insets = PaddingValues(start = 20.dp)) }
                }
            }
        }
        val rail = bounds(RAIL)
        val first = bounds(item("starred"))
        assertNear(rail.left, first.left, "the destinations begin at the rail's left edge")
        assertNear(rail.right - 20.dp, first.right, "and end before the room at the right")
    }

    /** The labels are the theme's footnote unless the rail is given another type, and are drawn as it is told now. */
    @Test
    fun the_labels_are_set_in_the_footnote_type_unless_another_is_given() = runComposeUiTest {
        var given by mutableStateOf<TextStyle?>(null)
        lateinit var type: PantrixTypography
        setContent {
            TestTheme {
                type = PantrixTheme.typography
                Rail(labelStyle = given ?: PantrixTheme.typography.footnote)
            }
        }

        fun sizes(): List<Float> = MAIL.map { item ->
            onNodeWithText(item.label, useUnmergedTree = true).textLayout().layoutInput.style.fontSize.value
        }
        assertEquals(List(MAIL.size) { type.footnote.fontSize.value }, sizes())
        assertNotEquals(type.footnote.fontSize, type.body.fontSize, "the two types are one size: nothing is told")
        given = type.body
        waitForIdle()
        assertEquals(List(MAIL.size) { type.body.fontSize.value }, sizes())
    }

    /** A label too long for the rail is cut on its one line, a little clear of the rail's sides. */
    @Test
    fun a_label_too_long_for_the_rail_is_cut_on_one_line() = runComposeUiTest {
        val long = "Everything that was starred"
        val items = listOf(NavigationItem("starred", long, PantrixIcons.Star)) + MAIL.drop(1)
        setContent { TestTheme { Rail(items = items) } }
        val destination = bounds(item("starred"))
        val label = boundsOf(long)
        val lines = onNodeWithText(long, useUnmergedTree = true).textLayout().lineCount
        assertEquals(1, lines, "the lines of a long label")
        assertNear(destination.left + LABEL_ROOM, label.left, "where a long label begins")
        assertNear(destination.right - LABEL_ROOM, label.right, "where a long label ends")
        assertEquals(PRESET.itemMinHeight, destination.height, "a destination with a long label is no taller")
    }

    /**
     * The header is given no colour on the theme's own ground, where a text and an icon have their own, whatever is
     * around the rail; on a fill of the caller's, and where the caller gave one, what is written on the rail.
     */
    @Test
    fun the_header_is_given_the_rail_s_colour_on_a_fill_and_none_on_a_ground() = runComposeUiTest {
        val given = mutableMapOf<String, Color>()
        val rails = mapOf(
            "ground" to null,
            "filled" to NavigationColors(container = TOLD_APART.primary.color),
            "written" to NavigationColors(content = OWN_AMBER)
        )
        setContent {
            TestTheme(colors = TOLD_APART) {
                ProvidePantrixContentColor(OWN_PINK) {
                    Row {
                        rails.forEach { (name, colors) ->
                            val seen: @Composable ColumnScope.() -> Unit = {
                                given[name] = LocalPantrixContentColor.current
                            }
                            Rail(colors = colors, header = seen, key = name)
                        }
                    }
                }
            }
        }
        val expected = mapOf(
            "ground" to Color.Unspecified,
            "filled" to TOLD_APART.primary.onColor,
            "written" to OWN_AMBER
        )
        assertEquals(expected, given)
    }

    private fun ComposeUiTest.bounds(tag: String): DpRect = onNodeWithTag(tag).getUnclippedBoundsInRoot()

    private fun ComposeUiTest.boundsOf(text: String): DpRect =
        onNodeWithText(text, useUnmergedTree = true).getUnclippedBoundsInRoot()

    private fun assertNear(
        expected: Dp,
        actual: Dp,
        what: String
    ) {
        assertTrue(abs(expected.value - actual.value) <= 1f, "$what is at $actual, not at $expected")
    }
}

/** A rail in a room of [HEIGHT] with the mail's three destinations, the second with a count that says what it is. */
@Composable
private fun Rail(
    items: List<NavigationItem> = MAIL,
    selected: String? = "inbox",
    onSelect: (String) -> Unit = {},
    labelStyle: TextStyle = PantrixTheme.typography.footnote,
    style: NavigationRailStyle? = null,
    colors: NavigationColors? = null,
    header: (@Composable ColumnScope.() -> Unit)? = null,
    insets: PaddingValues = PaddingValues(),
    key: String = KEY
) {
    Box(Modifier.height(HEIGHT)) {
        PantrixNavigationRail(
            items = items,
            selected = selected,
            onSelect = onSelect,
            labelStyle = labelStyle,
            style = style,
            colors = colors,
            header = header,
            insets = insets,
            tagKey = key
        )
    }
}

private val MAIL = listOf(
    NavigationItem(key = "starred", label = "Starred", icon = PantrixIcons.Star),
    NavigationItem(
        key = "inbox",
        label = "Inbox",
        icon = PantrixIcons.Inbox,
        badge = NavigationBadge(contentDescription = "3 unread", count = 3)
    ),
    NavigationItem(key = "profile", label = "Profile", icon = PantrixIcons.Person)
)

private fun item(key: String): String = "$RAIL.Item_$key"

private const val KEY = "main"
private const val RAIL = "NavigationRail_main"

/** The room the tests give a rail: taller than three destinations and shorter than eight. */
private val HEIGHT = 400.dp

/** A header's side in the tests: a square, narrower than the rail. */
private val HEADER = 40.dp

/** The preset every platform has. */
private val PRESET = NavigationRailStyle.preset

/** How far a label keeps from its destination's sides: the theme's smallest step. */
private val LABEL_ROOM = 4.dp
