package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.badge.BadgeColors
import com.pantrixui.android.components.elements.badge.BadgeTone
import com.pantrixui.android.components.navigation.common.DestinationPaint
import com.pantrixui.android.components.navigation.common.NavigationBadge
import com.pantrixui.android.components.navigation.common.NavigationColors
import com.pantrixui.android.components.navigation.common.NavigationIndicator
import com.pantrixui.android.components.navigation.common.NavigationItem
import com.pantrixui.android.components.navigation.common.NavigationPaint
import com.pantrixui.android.components.navigation.common.orTheme
import com.pantrixui.android.components.navigation.navigationbar.NavigationBarStyle
import com.pantrixui.android.components.navigation.navigationbar.PantrixNavigationBar
import com.pantrixui.android.foundation.icons.PantrixIcons
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The colours a navigation bar and a navigation rail share, worked out once for both and drawn here on a bar. One
 * that is set is drawn on its part and what follows from it follows, one that is left out stays the theme's, and a
 * destination that cannot be pressed is drawn in the theme's disabled colours whatever is given. What marks the
 * current destination, a pill or its colour alone, decides which colours there are to follow.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class NavigationColorsTest {
    /**
     * In [TOLD_APART], where a text's colour, the second text's, the disabled text's, the surface's and the
     * divider's are each a colour no other role has. The light theme gives each of them another role's colour, and a
     * bar that took that role would be the same bar there.
     */
    @Test
    fun a_bar_given_no_colours_is_drawn_in_the_theme_s() = runComposeUiTest {
        lateinit var painted: List<NavigationPaint>
        setContent {
            TestTheme(colors = TOLD_APART) {
                val nothing: NavigationColors? = null
                painted = listOf(
                    nothing.orTheme(pill = true),
                    NavigationColors().orTheme(pill = true),
                    nothing.orTheme(pill = false),
                    NavigationColors().orTheme(pill = false)
                )
            }
        }
        assertEquals(listOf(PILL, PILL, TINT, TINT), painted)
        assertNotEquals(PILL, TINT, "a pill and a colour alone mark alike")
    }

    @Test
    fun with_a_pill_a_colour_that_is_set_is_used_and_what_follows_from_it_follows() = runComposeUiTest {
        lateinit var painted: List<NavigationPaint>
        setContent { TestTheme(colors = TOLD_APART) { painted = GIVEN.map { it.orTheme(pill = true) } } }
        val text = TOLD_APART.textPrimary
        val expected = listOf(
            // A fill no role has: what is written on it keeps a text's colour, and the destinations the app is not
            // at, a disabled one and the line are told by it.
            PILL.copy(container = OWN_PURPLE).written(text),
            // A colour for what is written, on the theme's own ground: the current label and the others in the one.
            PILL.copy(quiet = OWN_AMBER, selectedLabel = OWN_AMBER, slots = OWN_AMBER),
            PILL.copy(pill = OWN_TEAL),
            PILL.copy(selectedIcon = OWN_ORANGE),
            // The colour that marks alone is nothing where a pill marks.
            PILL,
            PILL.copy(divider = OWN_BROWN)
        )
        assertEquals(expected, painted)
        assertEquals(GIVEN.size, (painted + PILL).toSet().size, "every change but that one shows")
    }

    /**
     * Where colour alone marks the current destination there is no pill, and a pill's colours are nothing: the
     * current destination has a colour of its own to give. The others are a share of what is written on a fill: the
     * theme names a second text for its own grounds alone, and something has to tell the current one from them.
     */
    @Test
    fun without_a_pill_the_current_destination_is_told_by_its_colour() = runComposeUiTest {
        lateinit var painted: List<NavigationPaint>
        setContent { TestTheme(colors = TOLD_APART) { painted = GIVEN.map { it.orTheme(pill = false) } } }
        val text = TOLD_APART.textPrimary
        val expected = listOf(
            TINT.copy(container = OWN_PURPLE).toldByColour(text),
            TINT.copy(
                quiet = OWN_AMBER.quiet(),
                selectedIcon = OWN_AMBER,
                selectedLabel = OWN_AMBER,
                slots = OWN_AMBER
            ),
            // A pill's fill and what is on it are nothing where no pill is drawn.
            TINT,
            TINT,
            TINT.copy(selectedIcon = OWN_PINK, selectedLabel = OWN_PINK),
            TINT.copy(divider = OWN_BROWN)
        )
        assertEquals(expected, painted)
    }

    /**
     * A fill that is a role's brings what the role pairs with it, for what is written on the bar and for the icon on
     * the pill, and what is given goes before the pair: a colour, and a line. The theme's own grounds, given, are
     * grounds still.
     */
    @Test
    fun a_fill_that_is_a_role_s_brings_its_pair_and_a_ground_stays_a_ground() = runComposeUiTest {
        val primary = TOLD_APART.primary
        val success = TOLD_APART.success
        val given = listOf(
            NavigationColors(container = primary.color),
            NavigationColors(container = primary.color, content = OWN_AMBER),
            NavigationColors(container = primary.color, divider = OWN_BROWN),
            NavigationColors(selectedContainer = success.color),
            NavigationColors(selectedContainer = success.color, selectedContent = OWN_PINK),
            NavigationColors(container = TOLD_APART.surface),
            NavigationColors(container = TOLD_APART.background)
        )
        lateinit var withAPill: List<NavigationPaint>
        lateinit var without: List<NavigationPaint>
        setContent {
            TestTheme(colors = TOLD_APART) {
                withAPill = given.map { it.orTheme(pill = true) }
                without = given.map { it.orTheme(pill = false) }
            }
        }
        val on = primary.onColor
        val onBrand = PILL.copy(container = primary.color)
        assertEquals(
            listOf(
                onBrand.written(on),
                onBrand.written(OWN_AMBER),
                onBrand.written(on).copy(divider = OWN_BROWN),
                PILL.copy(pill = success.color, selectedIcon = success.onColor),
                PILL.copy(pill = success.color, selectedIcon = OWN_PINK),
                PILL,
                PILL.copy(container = TOLD_APART.background)
            ),
            withAPill
        )
        val tinted = TINT.copy(container = primary.color)
        assertEquals(
            listOf(
                tinted.toldByColour(on),
                tinted.toldByColour(OWN_AMBER),
                tinted.toldByColour(on).copy(divider = OWN_BROWN),
                // A pill's fill, and what is on it, are nothing where no pill is drawn.
                TINT,
                TINT,
                TINT,
                TINT.copy(container = TOLD_APART.background)
            ),
            without
        )
        assertTrue(TOLD_APART.background != TOLD_APART.surface, "the two grounds are one colour: one is not told")
    }

    /**
     * A share of what is written is a share of what there is of it: a colour that is see-through already is not made
     * more solid for a destination that cannot be pressed, for one the app is not at, or for the line.
     */
    @Test
    fun on_a_fill_the_shares_are_of_a_colour_that_is_see_through_already() = runComposeUiTest {
        val veiled = OWN_AMBER.copy(alpha = 0.5f)
        lateinit var painted: NavigationPaint
        setContent {
            TestTheme(colors = TOLD_APART) {
                painted = NavigationColors(container = OWN_PURPLE, content = veiled).orTheme(pill = false)
            }
        }
        assertNotEquals(OWN_AMBER.faint(), veiled.faint(), "a see-through colour's share is a solid one's")
        assertEquals(veiled.faint(), painted.disabled, "a disabled destination")
        assertEquals(veiled.quiet(), painted.quiet, "a destination the app is not at")
        assertEquals(veiled.asALine(), painted.divider, "the line")
        assertEquals(veiled, painted.selectedLabel, "the destination the app is at")
    }

    /**
     * A destination that cannot be pressed has the theme's disabled colours. The current one keeps its pill, in the
     * theme's disabled fill, so that it still says where the app is; where colour alone marks, nothing is left to
     * say it.
     */
    @Test
    fun a_destination_is_painted_by_whether_the_app_is_at_it_and_it_can_be_pressed() {
        val disabled = PILL.disabled
        assertEquals(
            DestinationPaint(PILL.pill, PILL.selectedIcon, PILL.selectedLabel),
            PILL.destination(current = true, enabled = true)
        )
        assertEquals(
            DestinationPaint(TOLD_APART.disabledContainer, TOLD_APART.disabledContent, disabled),
            PILL.destination(current = true, enabled = false)
        )
        assertEquals(
            DestinationPaint(Color.Transparent, PILL.quiet, PILL.quiet),
            PILL.destination(current = false, enabled = true)
        )
        val closed = DestinationPaint(Color.Transparent, disabled, disabled)
        assertEquals(closed, PILL.destination(current = false, enabled = false))
        assertEquals(
            DestinationPaint(Color.Transparent, TINT.selectedIcon, TINT.selectedLabel),
            TINT.destination(current = true, enabled = true)
        )
        assertEquals(closed, TINT.destination(current = true, enabled = false))
    }

    /** On the theme's own ground: the pill and what is on it, the labels' colours, and the theme's line on top. */
    @Test
    fun on_the_theme_s_ground_each_part_is_drawn_in_its_own_colour() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Bar(colors = null) } }
        val theme = TOLD_APART
        val bar = drawnAs(BAR)
        assertEquals(theme.surface, bar[2, HAIRLINE_PX + 2], "the bar's fill")
        val current = drawnAs(CURRENT)
        val pill = assertNotNull(current.boundsOf(theme.primary.container), "no pill behind the current icon")
        assertTrue(pill.width in PILL_WIDTH_PX - 2..PILL_WIDTH_PX, "the pill is ${pill.width} pixels wide")
        assertEquals(PILL_HEIGHT_PX, pill.height, "the pill's height")
        assertEquals(theme.surface, current[pill.left + 2, pill.top + 2], "the pill's corner, which is cut round")
        val icon = assertNotNull(current.boundsOf(theme.primary.onContainer, within = pill), "no icon on the pill")
        assertTrue(icon.width in ICON_PX * 3 / 4..ICON_PX, "the icon is ${icon.width} pixels wide")
        assertTrue(icon.height in ICON_PX * 3 / 4..ICON_PX, "the icon is ${icon.height} pixels tall")
        assertEquals(theme.textPrimary, inkOf("Starred"), "the current destination's label")
        val other = drawnAs(OTHER)
        assertNull(other.boundsOf(theme.primary.container), "a pill behind a destination the app is not at")
        assertTrue(other.shows(theme.textSecondary), "the icon of a destination the app is not at")
        assertEquals(theme.textSecondary, inkOf("Inbox"))
        assertTrue(drawnAs(CLOSED).shows(theme.textDisabled), "the icon of a destination that cannot be pressed")
        assertEquals(theme.textDisabled, inkOf("Profile"))
        val rows = (0 until bar.height).filter { y -> bar[2, y] == theme.divider }
        assertEquals((0 until HAIRLINE_PX).toList(), rows, "the rows the theme's line covers, along the top")
    }

    /** A style that draws no line has none: the bar's fill runs to its top edge. */
    @Test
    fun a_style_that_draws_no_line_has_none() = runComposeUiTest {
        val plain = NavigationBarStyle(divider = false)
        setContent { ColorPage(colors = TOLD_APART) { Bar(colors = null, style = plain) } }
        val bar = drawnAs(BAR)
        assertEquals(TOLD_APART.surface, bar[2, 0], "the bar's fill at its top edge")
        assertFalse(bar.shows(TOLD_APART.divider), "a line where the style draws none")
    }

    @Test
    fun each_colour_is_drawn_on_its_own_part_of_the_bar() = runComposeUiTest {
        setContent { ColorPage { Bar(colors = OWN, style = NavigationBarStyle(divider = true)) } }
        val bar = drawnAs(BAR)
        assertEquals(OWN.container, bar[2, HAIRLINE_PX + 2], "the bar's fill")
        val current = drawnAs(CURRENT)
        val pill = assertNotNull(current.boundsOf(OWN.selectedContainer), "no pill in its own colour")
        assertNotNull(current.boundsOf(OWN.selectedContent, within = pill), "no icon in its own colour on the pill")
        assertEquals(OWN.content, inkOf("Starred"), "the current destination's label, under its pill")
        assertEquals(OWN.content, inkOf("Inbox"), "a destination the app is not at")
        assertTrue(drawnAs(OTHER).shows(OWN.content), "its icon")
        assertEquals(OWN.content.faint(), inkOf("Profile"), "a destination that cannot be pressed")
        // The line is a hairline along the top edge, inside the bar's height and from one side to the other.
        val rows = (0 until bar.height).filter { y -> bar[2, y] == OWN.divider }
        assertEquals((0 until HAIRLINE_PX).toList(), rows, "the rows the line covers")
        assertEquals(0 until bar.width, bar.columnsOf(OWN.divider, y = 0), "the line's run")
        val theme = LIGHT_THEME
        assertFalse(bar.shows(theme.surface) || bar.shows(theme.divider), "the theme's fill or its line")
        assertFalse(bar.shows(theme.primary.container), "the theme's pill")
    }

    /**
     * Where the style draws no pill the current destination's icon and label are the colour it is given to mark it
     * alone, whatever a pill and what is on it would be: a caller that paints the pill for one platform has not
     * painted the current destination unreadable on another.
     */
    @Test
    fun without_a_pill_the_current_destination_is_the_tint_and_never_what_is_on_a_pill() = runComposeUiTest {
        val style = NavigationBarStyle(indicator = NavigationIndicator.None)
        setContent { ColorPage { Bar(colors = OWN, style = style) } }
        assertEquals(OWN.selectedTint, inkOf("Starred"), "the current destination's label")
        val current = drawnAs(CURRENT)
        assertTrue(current.shows(OWN.selectedTint), "the current destination's icon")
        assertFalse(current.shows(OWN.selectedContent), "what is on a pill, where there is none")
        assertFalse(current.shows(OWN.selectedContainer), "a pill where the style draws none")
        assertEquals(OWN.content.quiet(), inkOf("Inbox"), "a destination the app is not at, a share of the others'")
    }

    /** Where the style draws no pill the current destination's icon and label are the brand's colour, and no more. */
    @Test
    fun without_a_pill_the_current_destination_is_the_brand_s_colour() = runComposeUiTest {
        val style = NavigationBarStyle(indicator = NavigationIndicator.None)
        setContent { ColorPage(colors = TOLD_APART) { Bar(colors = null, style = style) } }
        val theme = TOLD_APART
        val current = drawnAs(CURRENT)
        // In the pill's room, beside the icon: the bar's own fill. The soft edge of a letter in the brand's colour is
        // a pale tint of it, as a pill is, so the room is looked at and not the whole picture.
        val label = onNodeWithText("Starred", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val item = onNodeWithTag(CURRENT).fetchSemanticsNode().boundsInRoot
        val middleOfTheRoom = (label.top - item.top).toInt() - GAP_PX - PILL_HEIGHT_PX / 2
        assertEquals(theme.surface, current[current.width / 2 - BESIDE_THE_ICON_PX, middleOfTheRoom], "the pill's room")
        assertTrue(current.shows(theme.primary.color), "the current destination's icon")
        assertEquals(theme.primary.color, inkOf("Starred"))
        assertEquals(theme.textSecondary, inkOf("Inbox"))
    }

    /**
     * A current destination that cannot be pressed keeps its pill, in the theme's disabled fill with what the theme
     * draws on it, whatever the bar's own colours are. [TOLD_APART] tells both from the roles the light theme gives
     * the same.
     */
    @Test
    fun a_current_destination_that_cannot_be_pressed_is_the_theme_s_disabled_pair() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Bar(colors = OWN, selected = "profile") } }
        val closed = drawnAs(CLOSED)
        val pill = assertNotNull(closed.boundsOf(TOLD_APART.disabledContainer), "no pill in the disabled fill")
        assertNotNull(closed.boundsOf(TOLD_APART.disabledContent, within = pill), "no icon in what is drawn on it")
        assertFalse(closed.shows(OWN.selectedContainer), "the bar's own pill")
        assertEquals(OWN.content.faint(), inkOf("Profile"))
    }

    /** A badge is filled from its tone, or in its own colours, whatever the bar and the destination are. */
    @Test
    fun a_badge_keeps_its_tone_and_its_own_colours() = runComposeUiTest {
        val badged = listOf(
            NavigationItem(
                key = "starred",
                label = "Starred",
                icon = PantrixIcons.Star,
                badge = NavigationBadge(contentDescription = null, count = 3, tone = BadgeTone.Success)
            ),
            NavigationItem(
                key = "inbox",
                label = "Inbox",
                icon = PantrixIcons.Inbox,
                badge = NavigationBadge(contentDescription = null, colors = BadgeColors(container = OWN_TEAL))
            ),
            NavigationItem(key = "profile", label = "Profile", icon = PantrixIcons.Person)
        )
        setContent {
            ColorPage(colors = TOLD_APART) {
                Box(Modifier.width(BAR_WIDTH)) {
                    PantrixNavigationBar(items = badged, selected = "starred", onSelect = {}, tagKey = "main")
                }
            }
        }
        assertTrue(drawnAs(CURRENT).shows(TOLD_APART.success.color), "a badge in its tone's fill")
        assertTrue(drawnAs(OTHER).shows(OWN_TEAL), "a badge in a fill of its own")
        assertFalse(drawnAs(BAR).shows(TOLD_APART.danger.color), "a badge in the tone it has unless it is told")
    }

    /**
     * On a fill the theme's line would not read: the line along the top is a share of what is written there, drawn
     * over the fill, and the destinations are written in what the theme pairs with the fill.
     */
    @Test
    fun on_a_fill_the_line_is_a_share_of_what_is_written_there() = runComposeUiTest {
        val primary = TOLD_APART.primary
        val filled = NavigationColors(container = primary.color)
        val lined = NavigationBarStyle(divider = true)
        setContent { ColorPage(colors = TOLD_APART) { Bar(colors = filled, style = lined) } }
        val bar = drawnAs(BAR)
        val line = primary.onColor.asALine().compositeOver(primary.color)
        assertClose(line, bar[2, 0], "the line along the top edge, on the brand's fill")
        assertClose(line, bar[2, HAIRLINE_PX - 1], "the line's last row")
        assertEquals(primary.color, bar[2, HAIRLINE_PX], "the fill under the line")
        assertFalse(bar.shows(TOLD_APART.divider), "the theme's line on a fill")
        assertEquals(primary.onColor, inkOf("Inbox"), "a destination the app is not at, on the brand's fill")
    }
}

/** A bar of three destinations as wide as three pills and a little more: the current one, another, and a closed one. */
@Composable
private fun Bar(
    colors: NavigationColors?,
    style: NavigationBarStyle? = null,
    selected: String = "starred"
) {
    Box(Modifier.width(BAR_WIDTH)) {
        PantrixNavigationBar(
            items = DESTINATIONS,
            selected = selected,
            onSelect = {},
            style = style,
            colors = colors,
            tagKey = "main"
        )
    }
}

private val DESTINATIONS = listOf(
    NavigationItem(key = "starred", label = "Starred", icon = PantrixIcons.Star),
    NavigationItem(key = "inbox", label = "Inbox", icon = PantrixIcons.Inbox),
    NavigationItem(key = "profile", label = "Profile", icon = PantrixIcons.Person, enabled = false)
)

/** What the theme's colours make of a bar that is given none and marks with a pill, in [TOLD_APART]. */
private val PILL = NavigationPaint(
    container = TOLD_APART.surface,
    quiet = TOLD_APART.textSecondary,
    pill = TOLD_APART.primary.container,
    selectedIcon = TOLD_APART.primary.onContainer,
    selectedLabel = TOLD_APART.textPrimary,
    disabled = TOLD_APART.textDisabled,
    divider = TOLD_APART.divider,
    // On the theme's surface what stands in a rail's header has its own colours.
    slots = Color.Unspecified,
    disabledPill = TOLD_APART.disabledContainer,
    disabledOnPill = TOLD_APART.disabledContent,
    ring = TOLD_APART.focusRing
)

/** The same where colour alone marks the current destination: no pill, and the brand's colour for all of it. */
private val TINT = PILL.copy(
    pill = Color.Transparent,
    selectedIcon = TOLD_APART.primary.color,
    selectedLabel = TOLD_APART.primary.color
)

/** A colour for each part of a bar, every one unlike the others and unlike the theme's. */
private val OWN = NavigationColors(
    container = OWN_PURPLE,
    content = OWN_AMBER,
    selectedContainer = OWN_TEAL,
    selectedContent = OWN_ORANGE,
    selectedTint = OWN_PINK,
    divider = OWN_BROWN
)

/** Each colour given by itself. */
private val GIVEN = listOf(
    NavigationColors(container = OWN.container),
    NavigationColors(content = OWN.content),
    NavigationColors(selectedContainer = OWN.selectedContainer),
    NavigationColors(selectedContent = OWN.selectedContent),
    NavigationColors(selectedTint = OWN.selectedTint),
    NavigationColors(divider = OWN.divider)
)

/**
 * [this], a bar with a pill, on a fill that is no ground of the theme's and written in [content]: the current label
 * and the others in it, a disabled destination and the line in a share of it.
 */
private fun NavigationPaint.written(content: Color): NavigationPaint = copy(
    quiet = content,
    selectedLabel = content,
    disabled = content.faint(),
    divider = content.asALine(),
    slots = content,
    ring = content
)

/**
 * [this], a bar without a pill, on such a fill: the current destination in [content] and the others in a share of
 * it.
 */
private fun NavigationPaint.toldByColour(content: Color): NavigationPaint = copy(
    quiet = content.quiet(),
    selectedIcon = content,
    selectedLabel = content,
    disabled = content.faint(),
    divider = content.asALine(),
    slots = content,
    ring = content
)

/** How much of what is written a destination that cannot be pressed keeps on a fill of the caller's. */
private const val DISABLED_SHARE = 0.38f

/** How much of it a destination the app is not at keeps where colour alone marks the one it is at. */
private const val QUIET_SHARE = 0.6f

private fun Color.faint(): Color = copy(alpha = alpha * DISABLED_SHARE)

private fun Color.quiet(): Color = copy(alpha = alpha * QUIET_SHARE)

private const val BAR = "NavigationBar_main"
private const val CURRENT = "$BAR.Item_starred"
private const val OTHER = "$BAR.Item_inbox"
private const val CLOSED = "$BAR.Item_profile"

/** Three destinations of 68dp each: a pill of 56dp is inside its own. */
private val BAR_WIDTH = 204.dp

/** The preset's pill, its icon and a hairline on the colour page, which has four pixels to a dp. */
private const val PILL_WIDTH_PX = 224
private const val PILL_HEIGHT_PX = 112
private const val ICON_PX = 80
private const val HAIRLINE_PX = 4

/** The preset's gap between the pill's room and the label there, and a place in the room clear of the icon. */
private const val GAP_PX = 16
private const val BESIDE_THE_ICON_PX = 80
