package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.navigation.breadcrumb.BreadcrumbColors
import com.pantrixui.android.components.navigation.breadcrumb.BreadcrumbItem
import com.pantrixui.android.components.navigation.breadcrumb.BreadcrumbSeparator
import com.pantrixui.android.components.navigation.breadcrumb.BreadcrumbStyle
import com.pantrixui.android.components.navigation.breadcrumb.FoldedTrail
import com.pantrixui.android.components.navigation.breadcrumb.PantrixBreadcrumb
import com.pantrixui.android.components.navigation.breadcrumb.foldedTo
import com.pantrixui.android.components.navigation.breadcrumb.mostThatFit
import com.pantrixui.android.components.navigation.breadcrumb.requireOneKeyEach
import com.pantrixui.android.components.navigation.breadcrumb.sharedOut
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.android.foundation.token.iconsize.toDp
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.leaveTouchModeAsAKeyDoes
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * A breadcrumb: which of its pages are links and what a press reports, what TalkBack is told, how a long trail
 * folds its middle into a menu, and how the trail stands in its row and gives way where the row is narrow.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Suppress("LargeClass") // Every behaviour of the trail: its presses, its folding, its menu, its icons and its sizes.
class BreadcrumbTest {
    /** A press is reported with the page's key, and never its label, and says the page was in the row. */
    @Test
    fun a_press_on_a_page_above_reports_its_key() = runComposeUiTest {
        val pressed = mutableListOf<String>()
        val analytics = RecordingAnalytics()
        setContent {
            TestTheme(analytics = analytics) {
                TestScope("Docs") { Trail(onSelect = { pressed += it }) }
            }
        }
        onNodeWithTag("Docs.$TRAIL.Item_components").performClick()
        onNodeWithTag("Docs.$TRAIL.Item_home").performClick()
        assertEquals(listOf("components", "home"), pressed)
        assertEquals(
            listOf(
                Told("Breadcrumb", "select", "Docs.$TRAIL", mapOf("page" to "components", "folded" to "false")),
                Told("Breadcrumb", "select", "Docs.$TRAIL", mapOf("page" to "home", "folded" to "false"))
            ),
            analytics.events.map { Told(it.component, it.action, it.testTag, it.props) }
        )
        assertEquals(listOf("Docs", "Docs"), analytics.events.map { it.screen })
    }

    /** The last page is where the app is: it is a text, and a press on it is nothing. */
    @Test
    fun the_page_on_screen_is_not_pressed() = runComposeUiTest {
        val pressed = mutableListOf<String>()
        val analytics = RecordingAnalytics()
        setContent { TestTheme(analytics = analytics) { Trail(onSelect = { pressed += it }) } }
        onNodeWithTag(item("rail")).assertHasNoClickAction().performClick()
        assertTrue(
            pressed.isEmpty() && analytics.events.isEmpty(),
            "the page on screen reported $pressed and ${analytics.events}"
        )
    }

    @Test
    fun a_trail_of_one_page_is_the_page_on_screen_and_a_trail_of_none_is_empty() = runComposeUiTest {
        var pages by mutableStateOf(DEEP.take(1))
        val pressed = mutableListOf<String>()
        setContent { TestTheme { Trail(items = pages, onSelect = { pressed += it }) } }
        onNodeWithTag(item("home")).assertHasNoClickAction().assert(saidToBeTheCurrentPage)
        assertEquals(listOf("Home"), saidIn(TRAIL))
        pages = emptyList()
        waitForIdle()
        assertEquals(emptyList(), saidIn(TRAIL))
        assertTrue(pressed.isEmpty(), "a trail without a page above reported $pressed")
    }

    /**
     * The row is one group named a breadcrumb; the pages are read in the trail's order, the last of them as the
     * current page; and the marks between them say nothing.
     */
    @Test
    fun a_screen_reader_is_told_the_trail_its_pages_and_which_one_is_on_screen() = runComposeUiTest {
        setContent { TestTheme { Trail(items = DEEP.take(3)) } }
        onNodeWithTag(TRAIL)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf("Breadcrumb")))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.IsTraversalGroup, true))
        assertEquals(listOf("Home", "Library", "Components"), saidIn(TRAIL))
        onNodeWithTag(item("components")).assert(saidToBeTheCurrentPage)
        listOf("home", "library").forEach { above ->
            onNodeWithTag(item(above)).assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.StateDescription))
        }
    }

    /** The row is one group, with a name TalkBack reads before what it holds. */
    @Test
    fun the_row_is_one_group_with_a_name() = runComposeUiTest {
        setContent { TestTheme { Trail(items = DEEP.take(3)) } }
        val row = onNodeWithTag(TRAIL)
        row.assert(SemanticsMatcher.expectValue(SemanticsProperties.IsTraversalGroup, true))
        row.assert(SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf("Breadcrumb")))
        onNodeWithTag(item("components")).assert(saidToBeTheCurrentPage)
    }

    @Test
    fun the_trail_is_named_in_the_theme_s_language() = runComposeUiTest {
        setContent { TestTheme(locale = PantrixLocale.Turkish) { Trail(maxItems = 3) } }
        onNodeWithTag(TRAIL)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf("Gezinti yolu")))
        onNodeWithTag(item("rail"))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Geçerli sayfa"))
        assertEquals(listOf("Home", "Tüm yolu göster", "Navigation", "Rail"), saidIn(TRAIL))
    }

    /** All of a trail that fits; and of a longer one its first page and its last ones, the others folded in order. */
    @Test
    fun a_trail_longer_than_its_row_keeps_its_first_page_and_its_last_ones() {
        @Suppress("DestructuringDeclarationWithTooManyEntries") // The trail's five pages, by name.
            val (home, library, components, navigation, rail) = DEEP
        assertEquals(FoldedTrail(shown = DEEP, folded = emptyList()), DEEP.foldedTo(Int.MAX_VALUE))
        assertEquals(FoldedTrail(shown = DEEP, folded = emptyList()), DEEP.foldedTo(5))
        assertSame(DEEP, DEEP.foldedTo(5).shown)
        assertEquals(FoldedTrail(listOf(home, components, navigation, rail), listOf(library)), DEEP.foldedTo(4))
        assertEquals(FoldedTrail(listOf(home, navigation, rail), listOf(library, components)), DEEP.foldedTo(3))
        assertEquals(FoldedTrail(listOf(home, rail), listOf(library, components, navigation)), DEEP.foldedTo(2))
        assertEquals(FoldedTrail(shown = emptyList(), folded = emptyList()), emptyList<BreadcrumbItem>().foldedTo(2))
    }

    @Test
    fun a_row_shows_two_pages_at_the_least() {
        listOf(1, 0, -3).forEach { few ->
            val refused = assertFailsWith<IllegalArgumentException> { DEEP.foldedTo(few) }
            assertTrue("$few" in refused.message.orEmpty(), "the refusal names the number: ${refused.message}")
        }
        // Too few is refused for a trail that would fit too: the number is wrong whatever the trail is today.
        assertFailsWith<IllegalArgumentException> { DEEP.take(1).foldedTo(1) }
    }

    @Test
    fun two_pages_cannot_share_a_key() {
        val twice = DEEP + BreadcrumbItem(key = "library", label = "Books")
        val refused = assertFailsWith<IllegalArgumentException> { requireOneKeyEach(twice) }
        assertTrue("library" in refused.message.orEmpty(), "the refusal names the key: ${refused.message}")
        requireOneKeyEach(DEEP)
        requireOneKeyEach(emptyList())
    }

    /** The trail refuses such pages where it is called, and says which key. */
    @Test
    fun a_trail_of_two_pages_with_one_key_is_refused_as_it_is_composed() = runComposeUiTest {
        val twice = DEEP + BreadcrumbItem(key = "library", label = "Books")
        val refused = assertFailsWith<IllegalArgumentException> { setContent { TestTheme { Trail(items = twice) } } }
        assertEquals("A page's key is its own in a trail: [library]", refused.message)
    }

    /**
     * The folded pages are not in the row: a button stands for them after the first page, and opens them as a menu
     * in the trail's order. One that is chosen closes the menu and is reported as a page of the row is, and said to
     * have been folded.
     */
    @Test
    fun the_folded_pages_open_as_a_menu_and_one_that_is_chosen_is_reported() = runComposeUiTest {
        val pressed = mutableListOf<String>()
        val analytics = RecordingAnalytics()
        setContent { TestTheme(analytics = analytics) { Trail(onSelect = { pressed += it }, maxItems = 3) } }
        assertEquals(listOf("Home", "Show full path", "Navigation", "Rail"), saidIn(TRAIL))
        onNodeWithText("Library").assertDoesNotExist()
        onNodeWithTag(MORE).performClick()
        assertEquals(listOf("Library", "Components"), saidIn(MENU))
        // The button is the trail's own: its press is reported under the name it has in the trail.
        val opened = Told("IconButton", "click", MORE, mapOf("variant" to "Text"))
        assertEquals(
            listOf(opened),
            analytics.events.take(1).map { Told(it.component, it.action, it.testTag, it.props) }
        )
        onNodeWithTag("$MENU.MenuItem_components").performClick()
        waitForIdle()
        onNodeWithText("Library").assertDoesNotExist()
        assertEquals(listOf("components"), pressed)
        assertEquals(
            listOf(Told("Breadcrumb", "select", TRAIL, mapOf("page" to "components", "folded" to "true"))),
            analytics.eventsOf("Breadcrumb").map { Told(it.component, it.action, it.testTag, it.props) }
        )
        // A page of the row is still one of the row.
        onNodeWithTag(item("navigation")).performClick()
        assertEquals(listOf("components", "navigation"), pressed)
        assertEquals(listOf("true", "false"), analytics.eventsOf("Breadcrumb").map { it.props["folded"] })
    }

    /** A page is named inside its trail by its key, or by a tag key of its own, and by itself in a trail of none. */
    @Test
    fun a_page_is_named_by_its_key_inside_its_trail() = runComposeUiTest {
        val named = DEEP.map { page ->
            when (page.key) {
                "library" -> BreadcrumbItem(key = "library", label = "Library", tagKey = "books")
                "rail" -> BreadcrumbItem(key = "rail", label = "Rail", tagKey = "here")
                else -> page
            }
        }
        setContent {
            TestTheme {
                Column {
                    Trail(items = named, maxItems = 3)
                    PantrixBreadcrumb(
                        items = DEEP.take(4).map { it.renamed("Other ${it.label}") },
                        onSelect = {},
                        maxItems = 2
                    )
                }
            }
        }
        listOf("$TRAIL.Item_home", "$TRAIL.Item_navigation", "$TRAIL.Item_here", MORE).forEach { tag ->
            onNodeWithTag(tag).assertExists()
        }
        onNodeWithTag("$TRAIL.Item_rail").assertDoesNotExist()
        // A folded page's row is named in the trail's menu the same way.
        onNodeWithTag(MORE).performClick()
        onNodeWithTag("$MENU.MenuItem_books").assertExists()
        onNodeWithTag("$MENU.MenuItem_library").assertDoesNotExist()
        onNodeWithTag("$MENU.MenuItem_components").performClick()
        waitForIdle()
        onNodeWithTag("Item_home").assert(hasText("Other Home"))
        onNodeWithTag("Item_navigation").assertExists()
        onNodeWithTag("More_pages").performClick()
        onNodeWithTag("MenuItem_library").assertExists()
        onNodeWithTag("MenuItem_components").assertExists()
    }

    /** The pages follow what the trail is given: other names, and another thing to tell. */
    @Test
    fun a_trail_given_other_pages_or_another_listener_follows_them() = runComposeUiTest {
        var pages by mutableStateOf(DEEP.take(3))
        var second by mutableStateOf(false)
        val told = mutableListOf<String>()
        val first: (String) -> Unit = { key -> told += "first $key" }
        val other: (String) -> Unit = { key -> told += "second $key" }
        setContent { TestTheme { Trail(items = pages, onSelect = if (second) other else first) } }
        onNodeWithTag(item("home")).performClick()
        second = true
        pages = DEEP.take(3).map { it.renamed("${it.label} (tr)") }
        waitForIdle()
        assertEquals(listOf("Home (tr)", "Library (tr)", "Components (tr)"), saidIn(TRAIL))
        onNodeWithTag(item("home")).performClick()
        onNodeWithTag(item("library")).performClick()
        assertEquals(listOf("first home", "second home", "second library"), told)
    }

    /**
     * A trail is a line of text: it starts where its row starts, each name is as wide as it is written, and a mark
     * of the style's size stands the style's room from the names beside it. The button of a folded trail takes a
     * mark's room.
     */
    @Test
    fun the_names_and_the_marks_stand_the_style_s_room_apart_from_the_row_s_start() = runComposeUiTest {
        var style by mutableStateOf<BreadcrumbStyle?>(null)
        var density by mutableStateOf(PantrixDensity.Comfortable)
        lateinit var pixels: Density
        setContent {
            TestTheme(density = density) {
                pixels = LocalDensity.current
                Column(Modifier.padding(start = 24.dp)) {
                    Trail(items = DEEP.take(3), style = style)
                    PantrixBreadcrumb(items = DEEP, onSelect = {}, maxItems = 3, style = style, tagKey = "folded")
                }
            }
        }
        val folded = "Breadcrumb_folded"

        fun rooms(): List<Dp> = listOf(
            bounds(item("home")).left - bounds(TRAIL).left,
            bounds(item("library")).left - bounds(item("home")).right,
            bounds(item("components")).left - bounds(item("library")).right,
            bounds(TRAIL).right - bounds(item("components")).right,
            bounds("$folded.Item_navigation").left - bounds("$folded.Item_home").right
        )
        assertDps(listOf(0.dp, 24.dp, 24.dp, 0.dp, 64.dp), rooms())
        assertDps(listOf(24.dp), listOf(bounds(TRAIL).left))
        style = BreadcrumbStyle(itemGap = 8.dp, separatorSize = 12.dp)
        waitForIdle()
        assertDps(listOf(0.dp, 28.dp, 28.dp, 0.dp, 68.dp), rooms())
        style = null
        density = PantrixDensity.Spacious
        waitForIdle()
        // The room follows the density, as the style scales it, to a whole pixel.
        val scaled = BreadcrumbStyle.resolve(density = PantrixDensity.Spacious).itemGap
        val gap = with(pixels) { scaled.roundToPx().toDp() }
        assertTrue(scaled > 4.dp && gap > 4.dp, "a spacious theme is no roomier: $scaled, $gap")
        assertDps(listOf(0.dp, gap * 2 + 16.dp, gap * 2 + 16.dp, 0.dp, gap * 4 + 48.dp), rooms())
    }

    /**
     * A trail marked by slashes keeps a mark's room between its pages, as one marked by arrows does, so that it folds
     * as that one does; and its slashes say nothing to a screen reader.
     */
    @Test
    fun a_trail_marked_by_slashes_keeps_a_mark_s_room_and_says_nothing_of_its_slashes() = runComposeUiTest {
        var separator by mutableStateOf(BreadcrumbSeparator.Chevron)
        setContent { TestTheme { Trail(items = DEEP.take(3), style = BreadcrumbStyle(separator = separator)) } }

        fun rooms(): List<Dp> = listOf(
            bounds(item("library")).left - bounds(item("home")).right,
            bounds(item("components")).left - bounds(item("library")).right
        )
        val arrows = rooms()
        separator = BreadcrumbSeparator.Slash
        waitForIdle()
        assertDps(arrows, rooms())
        assertEquals(listOf("Home", "Library", "Components"), saidIn(TRAIL))
        assertTrue(onAllNodes(hasText("/")).fetchSemanticsNodes().isEmpty())
    }

    /**
     * A trail told a lower row is as tall as its names, to sit as a line of text over a title. A touch beside a name,
     * above the row, still follows it: the theme gives a small target its touch without room in the layout.
     */
    @Test
    fun a_row_told_a_lower_height_is_as_tall_as_its_names_and_a_touch_beside_a_name_still_follows_it() =
        runComposeUiTest {
            var followed: String? = null
            setContent {
                TestTheme {
                    Column(Modifier.padding(top = 40.dp)) {
                        Trail(onSelect = { followed = it }, style = BreadcrumbStyle(minHeight = 16.dp))
                    }
                }
            }
            val row = bounds(TRAIL)
            val name = bounds(item("home"))
            assertTrue(row.height < TARGET, "the row is ${row.height} tall")
            assertDps(listOf(name.height), listOf(row.height), "the row is its names' height")
            onNodeWithTag(item("home")).performTouchInput { click(Offset(centerX, -6.dp.toPx())) }
            assertEquals("home", followed)
        }

    /** The trail's links are underlined at rest, as every link on Android is. */
    @Test
    fun the_links_are_underlined_at_rest() = runComposeUiTest {
        setContent { TestTheme { Trail() } }
        val underlined = onNodeWithTag(item("home")).textLayout().layoutInput.text.spanStyles
            .any { it.item.textDecoration == TextDecoration.Underline }
        assertTrue(underlined)
    }

    /** The row is Android's touch target tall, the names and the button in its middle; or what it is told. */
    @Test
    fun the_row_is_as_tall_as_android_s_touch_target() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    Trail(maxItems = 3)
                    PantrixBreadcrumb(
                        items = DEEP,
                        onSelect = {},
                        modifier = Modifier.height(26.dp),
                        tagKey = "low"
                    )
                }
            }
        }
        val row = bounds(TRAIL)
        assertDps(listOf(TARGET), listOf(row.height), "the row")
        listOf(item("home"), item("navigation"), item("rail")).forEach { name ->
            val text = bounds(name)
            assertTrue(text.height < TARGET, "$name is ${text.height} tall")
            assertDps(listOf((TARGET - text.height) / 2), listOf(text.top - row.top), name, within = 0.5.dp)
        }
        // The button is the smallest one, in the middle of the row.
        val more = bounds(MORE)
        assertDps(listOf(24.dp, 24.dp), listOf(more.width, more.height), "the button")
        assertDps(listOf(row.top + TARGET / 2), listOf(more.top + more.height / 2), "the button's middle")
        assertDps(listOf(26.dp), listOf(bounds("Breadcrumb_low").height), "a row told its height")
        val told = bounds("Breadcrumb_low.Item_home").height
        assertDps(listOf(bounds(item("home")).height), listOf(told), "a name in a row told its height")
    }

    /**
     * A link is as wide as its name, and a touch beside it still reaches it: Android's touch target is around
     * it, in a row that is as tall. A touch further off than that is not the link's.
     */
    @Test
    fun a_touch_within_android_s_target_of_a_link_follows_it() = runComposeUiTest {
        val pressed = mutableListOf<String>()
        setContent {
            TestTheme {
                Column(Modifier.padding(40.dp)) { Trail(items = DEEP.take(3), onSelect = { pressed += it }) }
            }
        }
        // The name is a 20dp line in a row of 48dp: 14dp of the target are over it, and 14dp under.
        onNodeWithTag(item("home")).performTouchInput { click(Offset(centerX, -10.dp.toPx())) }
        onNodeWithTag(item("library")).performTouchInput { click(Offset(centerX, height + 10.dp.toPx())) }
        assertEquals(listOf("home", "library"), pressed)
        onNodeWithTag(item("home")).performTouchInput { click(Offset(centerX, -30.dp.toPx())) }
        assertEquals(listOf("home", "library"), pressed)
    }

    /** The button takes a mark's room, and a finger beside it still presses it: its target is Android's. */
    @Test
    fun a_touch_within_android_s_target_of_the_button_opens_the_folded_pages() = runComposeUiTest {
        setContent {
            TestTheme { Column(Modifier.padding(40.dp)) { Trail(maxItems = 3) } }
        }
        // The button is 24dp in a row of 48dp: 12dp of its target are over it.
        onNodeWithTag(MORE).performTouchInput { click(Offset(centerX, -8.dp.toPx())) }
        assertEquals(listOf("Library", "Components"), saidIn(MENU))
    }

    /**
     * A row too narrow for all of the trail folds the pages after the first, as few of them as it takes. With all
     * the room the trail asks for it shows the trail whole, and with a little less it has folded one page.
     */
    @Test
    fun a_trail_too_long_for_its_row_folds_as_few_pages_as_it_takes() = runComposeUiTest {
        var room by mutableStateOf(700.dp)
        // The room is the test's and not the window's, which is a phone's on a phone.
        setContent { TestTheme { Box(Modifier.requiredWidth(room)) { Trail() } } }
        val whole = bounds(TRAIL).width
        val library = bounds(item("library")).width
        assertEquals(DEEP.map { it.label }, saidIn(TRAIL))

        fun saidIn(width: Dp): List<String> {
            room = width
            waitForIdle()
            return saidIn(TRAIL)
        }
        assertEquals(DEEP.map { it.label }, saidIn(whole), "in all the room it asks for")
        val more = "Show full path"
        assertEquals(listOf("Home", more, "Components", "Navigation", "Rail"), saidIn(whole - 1.dp))
        // Folding a page saves its name and costs a mark, with the button in the page's place: a row that is a
        // little narrower than that folds another.
        val withOneFolded = whole - library + 16.dp
        assertEquals(listOf("Home", more, "Components", "Navigation", "Rail"), saidIn(withOneFolded))
        assertEquals(listOf("Home", more, "Navigation", "Rail"), saidIn(withOneFolded - 1.dp))
        assertEquals(listOf("Home", more, "Rail"), saidIn(150.dp))
        assertEquals(DEEP.map { it.label }, saidIn(700.dp), "with room again")
        assertDps(listOf(whole), listOf(bounds(TRAIL).width), "a trail that fits is as wide as it is")
    }

    /**
     * What a trail asks for is worked out before any of it is composed, and to the pixel as it is then laid out: in
     * a type, with icons and with sizes of its own too, the trail is whole in all it asks for and folded in less.
     */
    @Test
    fun a_trail_with_icons_and_sizes_of_its_own_is_whole_in_exactly_what_it_asks_for() = runComposeUiTest {
        var room by mutableStateOf(700.dp)
        val pages = listOf(ICONS_ALONE[0], WITH_ICONS[1], DEEP[2], DEEP[3], WITH_ICONS[2])
        setContent {
            TestTheme {
                Box(Modifier.requiredWidth(room)) {
                    PantrixBreadcrumb(
                        items = pages,
                        onSelect = {},
                        textStyle = PantrixTheme.typography.footnote,
                        style = BreadcrumbStyle(
                            itemGap = 6.dp,
                            separatorSize = 12.dp,
                            iconSize = IconSizeSpec.Fixed(20.dp)
                        ),
                        tagKey = "docs"
                    )
                }
            }
        }
        val all = pages.map { it.label }
        val whole = bounds(TRAIL).width
        assertEquals(all, saidIn(TRAIL))
        room = whole
        waitForIdle()
        assertEquals(all, saidIn(TRAIL), "in all it asks for")
        room = whole - 1.dp
        waitForIdle()
        assertEquals(listOf("Home", "Show full path", "Components", "Navigation", "Rail"), saidIn(TRAIL))
    }

    /** The caller's number holds whatever the room is, and the room folds further than the number where it has to. */
    @Test
    fun a_row_never_shows_more_pages_than_it_is_told_and_fewer_where_it_is_narrow() = runComposeUiTest {
        var room by mutableStateOf(700.dp)
        setContent { TestTheme { Box(Modifier.requiredWidth(room)) { Trail(maxItems = 4) } } }
        val more = "Show full path"
        assertEquals(listOf("Home", more, "Components", "Navigation", "Rail"), saidIn(TRAIL))
        room = 150.dp
        waitForIdle()
        assertEquals(listOf("Home", more, "Rail"), saidIn(TRAIL))
    }

    /**
     * Where the first page and the last do not fit beside the button either, it is the names that give way: the
     * trail is as wide as the row and no wider, a short name keeps all of its width, and the long ones are cut to
     * one width.
     */
    @Test
    fun where_the_first_and_the_last_page_do_not_fit_the_long_names_are_cut_to_one_width() = runComposeUiTest {
        var pages by mutableStateOf(LONG.drop(1))
        var room by mutableStateOf(700.dp)
        setContent { TestTheme { Box(Modifier.requiredWidth(room)) { Trail(items = pages) } } }
        val whole = listOf("systems", "navigation").map { bounds(item(it)).width }
        assertDps(listOf(whole[0] + whole[1] + 24.dp), listOf(bounds(TRAIL).width), "a trail that fits")
        room = 260.dp
        waitForIdle()
        // Two pages have nothing to fold.
        assertEquals(listOf("Design systems and libraries", "Navigation in a narrow window"), saidIn(TRAIL))
        val cut = listOf("systems", "navigation").map { bounds(item(it)).width }
        assertDps(listOf(260.dp), listOf(bounds(TRAIL).width), "a trail in a row it does not fit in", within = 1.dp)
        assertDps(listOf(cut[0]), listOf(cut[1]), "the two long names")
        assertTrue(cut[0] < whole[0] && cut[1] < whole[1], "the long names are $cut, and were $whole")
        // Three pages fold the middle one first, and then the long name that is left gives way to the short one.
        pages = LONG
        room = 700.dp
        waitForIdle()
        val home = bounds(item("home")).width
        room = 200.dp
        waitForIdle()
        assertEquals(listOf("Home", "Show full path", "Navigation in a narrow window"), saidIn(TRAIL))
        assertDps(listOf(home), listOf(bounds(item("home")).width), "the short name")
        val left = 200.dp - 64.dp - home
        assertDps(listOf(left), listOf(bounds(item("navigation")).width), "the long one", within = 1.dp)
        // Still one line each.
        assertDps(listOf(bounds(item("home")).height), listOf(bounds(item("navigation")).height), "a cut name's line")
        // A name with an icon before it gives way as one: the icon keeps its room and the name is cut inside the row.
        pages = listOf(LONG[0], BreadcrumbItem(key = "navigation", label = LONG[2].label, icon = PantrixIcons.Star))
        room = 150.dp
        waitForIdle()
        val beside = bounds(item("navigation"))
        val itsRoom = 150.dp - home - 24.dp - 20.dp
        assertDps(listOf(150.dp, itsRoom), listOf(bounds(TRAIL).width, beside.width), "a name beside its icon", 1.dp)
        assertDps(listOf(bounds(TRAIL).right), listOf(beside.right), "the name ends with the row", 1.dp)
    }

    /**
     * A trail given less room than even the marks between its two pages, as a row's weighted child can be, is cut at
     * its own end: nothing of it is drawn over what stands beside it.
     */
    @Test
    fun a_trail_given_less_than_its_marks_is_cut_at_its_own_end() = runComposeUiTest {
        setContent {
            TestTheme {
                Row(Modifier.testTag(BESIDE).background(Color.White)) {
                    Box(Modifier.width(TOO_NARROW)) { Trail(items = SHORT) }
                    Spacer(Modifier.size(80.dp, 48.dp))
                }
            }
        }
        val pixels = onNodeWithTag(BESIDE).captureToImage().toPixelMap()
        val from = with(density) { TOO_NARROW.roundToPx() } + 1
        val drawn = (from until pixels.width).sumOf { x ->
            (0 until pixels.height).count { y -> pixels[x, y] != Color.White }
        }
        assertEquals(0, drawn, "pixels of the trail drawn past its end")
    }

    /**
     * How many pages a row holds, by what each asks for: all of them where they fit with their marks and gaps, and
     * otherwise as many as fit beside the button, which is a mark wide. Never fewer than the first and the last.
     */
    @Test
    fun a_row_holds_as_many_pages_as_fit_beside_the_button_for_the_rest() {
        val widths = listOf(40, 50, 60, 70, 30)

        fun most(room: Int): Int = mostThatFit(widths, room, mark = 16, gap = 4)
        // Whole: 250 of pages, and four marks with a gap on each side.
        assertEquals(listOf(5, 4), listOf(most(346), most(345)))
        // Folded to four: the first and the last three are 200, with five marks and eight gaps.
        assertEquals(listOf(4, 3), listOf(most(312), most(311)))
        // To three: 140, four marks and six gaps. To two: 70, three marks and four gaps.
        assertEquals(listOf(3, 2), listOf(most(228), most(227)))
        assertEquals(listOf(2, 2, 2, 2), listOf(most(134), most(133), most(0), most(-20)))
        assertEquals(5, most(Int.MAX_VALUE))
        // Another mark and another gap: whole is 250 and four times 28, folded to four is 200, 60 and 64.
        assertEquals(listOf(5, 4, 4, 3), listOf(362, 361, 324, 323).map { mostThatFit(widths, it, mark = 12, gap = 8) })
        // Three pages fold to two; two, one and none have nothing to fold, whatever the room.
        assertEquals(listOf(3, 2), listOf(78, 77).map { mostThatFit(listOf(10, 10, 10), it, mark = 16, gap = 4) })
        listOf(listOf(500, 500), listOf(500), emptyList()).forEach { short ->
            assertEquals(2, mostThatFit(short, room = 10, mark = 16, gap = 4), "of $short")
        }
    }

    /**
     * A row of one page is refused where the trail is called, as two pages of one key are: as it is composed, and
     * not only once it is laid out. The trail here stands in a parent that never measures it.
     */
    @Test
    fun a_row_told_to_show_one_page_is_refused_as_it_is_composed() = runComposeUiTest {
        val refused = assertFailsWith<IllegalArgumentException> {
            setContent {
                TestTheme { Layout(content = { Trail(maxItems = 1) }) { _, _ -> layout(0, 0) {} } }
            }
        }
        assertTrue("maxItems was 1" in refused.message.orEmpty(), "the refusal says the number: ${refused.message}")
    }

    /**
     * A parent that sizes its children by what they ask for is answered without the row being composed: as tall as
     * a row is, as wide as all of the trail the caller lets it show, and at the least as wide as its first page and
     * its last beside the button, both whole.
     */
    @Test
    fun a_trail_says_what_it_asks_for_by_itself() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    Trail(items = DEEP.take(3))
                    Row(Modifier.testTag("as_tall").height(IntrinsicSize.Min)) {
                        PantrixBreadcrumb(items = DEEP.take(3), onSelect = {}, tagKey = "tall")
                        Box(Modifier.width(10.dp).fillMaxHeight())
                    }
                    Box(Modifier.testTag("as_wide").width(IntrinsicSize.Max)) {
                        // Told to show as many pages as it has: all of them, and no button.
                        PantrixBreadcrumb(items = DEEP.take(3), onSelect = {}, maxItems = 3, tagKey = "wide")
                    }
                    Box(Modifier.testTag("as_wide_as_told").width(IntrinsicSize.Max)) {
                        PantrixBreadcrumb(items = DEEP, onSelect = {}, maxItems = 3, tagKey = "told")
                    }
                    Box(Modifier.testTag("as_narrow").width(IntrinsicSize.Min)) {
                        PantrixBreadcrumb(items = DEEP, onSelect = {}, tagKey = "narrow")
                    }
                    Row(Modifier.testTag("at_the_tallest").height(IntrinsicSize.Max)) {
                        PantrixBreadcrumb(items = DEEP.take(2), onSelect = {}, tagKey = "tallest")
                    }
                    Row(Modifier.testTag("as_its_type").height(IntrinsicSize.Min)) {
                        // A line of one text is as tall as its letters, whatever its line height: 64sp is taller.
                        val large = TextStyle(fontSize = 64.sp, lineHeight = 80.sp)
                        PantrixBreadcrumb(items = DEEP.take(2), onSelect = {}, textStyle = large, tagKey = "type")
                    }
                    Row(Modifier.testTag("as_its_marks").height(IntrinsicSize.Min)) {
                        val marks = BreadcrumbStyle(separatorSize = 64.dp)
                        PantrixBreadcrumb(items = DEEP.take(2), onSelect = {}, style = marks, tagKey = "marks")
                    }
                    Row(Modifier.testTag("as_its_icons").height(IntrinsicSize.Min)) {
                        val icons = BreadcrumbStyle(iconSize = IconSizeSpec.Fixed(72.dp))
                        PantrixBreadcrumb(items = ICONS_ALONE, onSelect = {}, style = icons, tagKey = "icons")
                    }
                }
            }
        }
        val row = bounds(TRAIL)
        assertDps(listOf(48.dp, 48.dp), listOf(row.height, bounds("as_tall").height), "as tall as a row")
        assertDps(listOf(48.dp), listOf(bounds("at_the_tallest").height), "at the tallest it could be")
        listOf("type" to "as_its_type", "marks" to "as_its_marks", "icons" to "as_its_icons").forEach { (key, box) ->
            val trail = bounds("Breadcrumb_$key").height
            assertTrue(trail > 48.dp, "a trail whose $key are taller than a touch target is $trail tall")
            assertDps(listOf(trail), listOf(bounds(box).height), "as tall as its $key", within = 1.dp)
        }
        assertDps(listOf(row.width), listOf(bounds("as_wide").width), "as wide as the trail")
        assertEquals(listOf("Home", "Library", "Components"), saidIn("Breadcrumb_wide"))
        val more = "Show full path"
        assertEquals(listOf("Home", more, "Navigation", "Rail"), saidIn("Breadcrumb_told"))
        assertDps(listOf(bounds("Breadcrumb_told").width), listOf(bounds("as_wide_as_told").width), "as it is told")
        assertEquals(listOf("Home", more, "Rail"), saidIn("Breadcrumb_narrow"))
        assertDps(listOf(bounds("Breadcrumb_narrow").width), listOf(bounds("as_narrow").width), "at the least")
        val home = bounds(item("home")).width
        assertDps(listOf(home), listOf(bounds("Breadcrumb_narrow.Item_home").width), "its first page is whole")
        assertDps(listOf(home), listOf(bounds("Breadcrumb_told.Item_home").width), "and where it is told how many")
    }

    /**
     * A page's icon stands before its name, the style's room from it, and the two give way as one name. A press on
     * a link's icon follows the link, and the icon is no stop of its own for the keyboard and nothing to read.
     */
    @Test
    fun a_page_s_icon_stands_before_its_name_and_a_press_on_it_follows_the_page() = runComposeUiTest {
        val pressed = mutableListOf<String>()
        setContent { TestTheme { Trail(items = WITH_ICONS, onSelect = { pressed += it }) } }
        assertEquals(listOf("Home", "Library", "Rail"), saidIn(TRAIL))
        val row = bounds(TRAIL)
        val names = listOf("home", "library", "rail").map { bounds(item(it)) }
        // An icon of 16dp and 4dp to the name; between two pages a mark with 4dp on each side, and the next icon.
        val rooms = listOf(names[0].left - row.left, names[1].left - names[0].right, names[2].left - names[1].right)
        assertDps(listOf(20.dp, 44.dp, 44.dp), rooms, "the room before each name")
        assertDps(listOf(row.right), listOf(names[2].right), "the row ends with its last name")
        // The icons are before their names: a touch in the middle of each.
        onNodeWithTag(TRAIL).performTouchInput { click(Offset(8.dp.toPx(), centerY)) }
        assertEquals(listOf("home"), pressed)
        val library = (names[1].left - row.left - 12.dp)
        onNodeWithTag(TRAIL).performTouchInput { click(Offset(library.toPx(), centerY)) }
        assertEquals(listOf("home", "library"), pressed)
        val rail = (names[2].left - row.left - 12.dp)
        onNodeWithTag(TRAIL).performTouchInput { click(Offset(rail.toPx(), centerY)) }
        assertEquals(listOf("home", "library"), pressed, "the page on screen's icon is pressed no more than its name")
        // An icon is no second thing to press for TalkBack: the two links are all there is to press.
        assertEquals(2, onAllNodes(hasClickAction() and hasAnyAncestor(hasTestTag(TRAIL))).fetchSemanticsNodes().size)
        // From one link Tab goes to the next link, and not to the icon before it: a keyboard in use, as in touch
        // mode a link takes no focus.
        leaveTouchModeAsAKeyDoes()
        onNode(hasClickAction() and hasAnyAncestor(hasTestTag(item("home")))).requestFocus()
        onNode(isFocused()).performKeyInput { pressKey(Key.Tab) }
        onNode(isFocused() and hasAnyAncestor(hasTestTag(item("library")))).assertExists()
    }

    /**
     * A page shown by its icon alone is a button named by the page, as large as the smallest button and with an
     * icon's room in the row; the page on screen shown so is a picture named by the page, said to be the current
     * one. A page without an icon is written whatever it is told.
     */
    @Test
    fun a_page_shown_by_its_icon_alone_is_named_by_the_page() = runComposeUiTest {
        val pressed = mutableListOf<String>()
        var pages by mutableStateOf(ICONS_ALONE)
        // A mark of another size than an icon: the two are told apart.
        val marks = BreadcrumbStyle(separatorSize = 12.dp)
        setContent { TestTheme { Trail(items = pages, onSelect = { pressed += it }, style = marks) } }
        assertEquals(listOf("Home", "Library", "Rail"), saidIn(TRAIL))
        val home = onNodeWithTag(item("home"))
        home.assert(SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf("Home")))
        home.assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
        assertDps(listOf(24.dp, 24.dp), listOf(bounds(item("home")).width, bounds(item("home")).height))
        home.performClick()
        assertEquals(listOf("home"), pressed)
        // An icon's room for the button, a mark and the gaps: 16dp, and 4, 12 and 4 to the name after it.
        assertDps(listOf(36.dp), listOf(bounds(item("library")).left - bounds(TRAIL).left))
        onNodeWithTag(item("rail"))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf("Rail")))
            .assert(saidToBeTheCurrentPage)
            .assertHasNoClickAction()
        assertDps(listOf(16.dp), listOf(bounds(item("rail")).width), "the page on screen, as large as an icon")
        assertDps(listOf(bounds(TRAIL).right), listOf(bounds(item("rail")).right))
        // Told to stand alone and given no icon: the names are written.
        pages = ICONS_ALONE.map { BreadcrumbItem(key = it.key, label = it.label, iconOnly = true) }
        waitForIdle()
        listOf("home", "library", "rail").forEach { page ->
            onNodeWithTag(item(page)).assert(hasText(DEEP.labelOf(page)))
        }
    }

    /**
     * An icon before a name and an icon that stands alone are drawn alike: as large as the style's icon, whatever
     * the mark is, and in the middle of the row. The icon here is smaller than a line of the names, so that one in
     * the middle of its name's height is told from one at the top of it.
     */
    @Test
    fun an_icon_before_a_name_is_drawn_as_one_that_stands_alone_is() = runComposeUiTest {
        val sizes = BreadcrumbStyle(separatorSize = 20.dp, iconSize = IconSizeSpec.Fixed(12.dp))
        val pages = listOf(
            BreadcrumbItem(key = "home", label = "Home", icon = PantrixIcons.Folder),
            BreadcrumbItem(key = "files", label = "Files", icon = PantrixIcons.Folder, iconOnly = true),
            BreadcrumbItem(key = "rail", label = "Rail", icon = PantrixIcons.Folder, iconOnly = true)
        )
        setContent { ColorPage { Trail(items = pages, style = sizes) } }
        val image = drawnAs(TRAIL)
        val left = onNodeWithTag(TRAIL).fetchSemanticsNode().boundsInRoot.left

        fun drawnIn(
            from: Float,
            to: Float
        ): IntRect {
            val room = IntRect((from - left).roundToInt(), 0, (to - left).roundToInt(), image.height)
            return assertNotNull(image.boundsOfAnythingBut(COLOR_PAGE, within = room), "no icon from $from to $to")
        }
        val name = onNodeWithTag(item("home")).fetchSemanticsNode().boundsInRoot
        val current = onNodeWithTag(item("rail")).fetchSemanticsNode().boundsInRoot
        val link = onNodeWithTag(item("files")).fetchSemanticsNode().boundsInRoot.center.x
        val icon = 12 * COLOR_PAGE_PX
        val beforeAName = drawnIn(left, name.left)
        val aloneAsALink = drawnIn(link - icon / 2, link + icon / 2)
        val aloneOnScreen = drawnIn(current.left, current.right)
        listOf(aloneAsALink, aloneOnScreen).forEach { alone ->
            assertEquals(beforeAName.size, alone.size, "an icon alone is as large as one before a name")
            assertEquals(beforeAName.top, alone.top, "and as high in the row")
        }
        assertTrue(beforeAName.width in icon * 3 / 5..icon, "a 12dp icon is ${beforeAName.width} pixels wide")
    }

    /** A folded page has its icon in the menu, before its name, whether the row would show it by the icon alone. */
    @Test
    fun a_folded_page_s_icon_is_in_the_menu_before_its_name() = runComposeUiTest {
        val pages = listOf(
            DEEP[0],
            BreadcrumbItem(key = "library", label = "Library", icon = PantrixIcons.Folder, iconOnly = true),
            DEEP[2],
            DEEP[4]
        )
        setContent { TestTheme { Trail(items = pages, maxItems = 2) } }
        onNodeWithTag(MORE).performClick()
        assertEquals(listOf("Library", "Components"), saidIn(MENU))
        val row = bounds("$MENU.MenuItem_library").left
        // The names themselves, which a row of the menu holds as its own text.
        val withIcon = onNodeWithText("Library", useUnmergedTree = true).getBoundsInRoot().left - row
        val plain = bounds("$MENU.MenuItem_components").left
        val without = onNodeWithText("Components", useUnmergedTree = true).getBoundsInRoot().left - plain
        assertTrue(withIcon > without + 16.dp, "the name is $withIcon in beside an icon, and $without in without")
    }

    /**
     * The focus ring of the button that stands for the folded pages is drawn inside the button: the button hangs
     * over the room between it and the marks, and a ring around it would run into them.
     */
    @Test
    fun the_ring_of_the_button_of_a_folded_trail_is_inside_the_button() = runComposeUiTest {
        // A keyboard in use: in touch mode the button takes no focus, and no ring is drawn.
        setKeyboardContent {
            ColorPage {
                PantrixBreadcrumb(
                    items = DEEP,
                    onSelect = {},
                    maxItems = 2,
                    colors = BreadcrumbColors(link = OWN_PURPLE),
                    tagKey = "docs"
                )
            }
        }
        val ring = LIGHT_THEME.focusRing
        assertNull(drawnAs(TRAIL).boundsOf(ring), "a ring where nothing has the focus")
        onNodeWithTag(MORE).requestFocus()
        waitForIdle()
        val drawn = assertNotNull(drawnAs(TRAIL).boundsOf(ring), "no ring on the button with the focus")
        // The button is 24dp, and a ring around it would be 32dp across with its gap.
        val button = 24 * COLOR_PAGE_PX
        assertTrue(drawn.width in button - 2..button && drawn.height in button - 2..button, "the ring is $drawn")
    }

    /**
     * What names of some widths are given in a row: all of it where it is enough, and otherwise the longest are cut
     * to one width, in the order they stand.
     */
    @Test
    fun names_too_long_for_the_room_are_cut_from_the_longest() {
        val fits = listOf(38, 84, 200)
        assertSame(fits, sharedOut(fits, room = 400))
        assertSame(fits, sharedOut(fits, room = 322))
        assertEquals(listOf(38, 84, 199), sharedOut(fits, room = 321))
        assertEquals(listOf(38, 84, 158), sharedOut(fits, room = 280))
        assertEquals(listOf(158, 38, 84), sharedOut(listOf(200, 38, 84), room = 280))
        assertEquals(listOf(38, 71, 71), sharedOut(fits, room = 180))
        assertEquals(listOf(30, 30, 30), sharedOut(fits, room = 90))
        assertEquals(listOf(150, 40, 150), sharedOut(listOf(300, 40, 300), room = 340))
        assertEquals(listOf(93, 93, 93), sharedOut(listOf(150, 150, 150), room = 280))
        assertEquals(listOf(0, 0, 0), sharedOut(fits, room = 0))
        assertEquals(listOf(0, 0, 0), sharedOut(fits, room = -40))
        assertEquals(listOf(120), sharedOut(listOf(200), room = 120))
        assertEquals(emptyList(), sharedOut(emptyList(), room = 120))
        assertEquals(emptyList(), sharedOut(emptyList(), room = -1))
    }

    /** Read from the right, the trail runs from the right: its first page is at the row's right end. */
    @Test
    fun read_from_the_right_the_trail_starts_at_the_right() = runComposeUiTest {
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Trail(items = DEEP.take(3))
                }
            }
        }
        assertDps(listOf(bounds(TRAIL).right), listOf(bounds(item("home")).right))
        assertDps(listOf(24.dp), listOf(bounds(item("home")).left - bounds(item("library")).right))
        assertDps(listOf(bounds(TRAIL).left), listOf(bounds(item("components")).left))
    }

    /** The pages are set in the type the trail is given, and in a text's own type when it is given none. */
    @Test
    fun the_pages_are_set_in_the_trail_s_type() = runComposeUiTest {
        lateinit var label: TextStyle
        lateinit var footnote: TextStyle
        setContent {
            TestTheme {
                label = PantrixTheme.typography.label
                footnote = PantrixTheme.typography.footnote
                Column {
                    Trail(items = DEEP.take(2))
                    PantrixBreadcrumb(items = DEEP.take(2), onSelect = {}, textStyle = footnote, tagKey = "small")
                }
            }
        }
        assertTrue(footnote.fontSize < label.fontSize, "the footnote is no smaller than the label")
        listOf(TRAIL to label, "Breadcrumb_small" to footnote).forEach { (trail, type) ->
            listOf("home", "library").forEach { page ->
                val set = onNodeWithTag("$trail.Item_$page").textLayout().layoutInput
                assertEquals(type.fontSize to type.lineHeight, set.style.fontSize to set.style.lineHeight, page)
                assertEquals(1, set.maxLines, "$page on one line")
            }
        }
    }

    /** A list that changes in place, as a state list does, is followed as one that is given anew is. */
    @Test
    fun a_trail_whose_list_grows_in_place_is_followed() = runComposeUiTest {
        val pages = mutableStateListOf<BreadcrumbItem>().apply { addAll(DEEP.take(3)) }
        setContent { TestTheme { Trail(items = pages, maxItems = 3) } }
        assertEquals(listOf("Home", "Library", "Components"), saidIn(TRAIL))
        pages += DEEP[3]
        waitForIdle()
        assertEquals(listOf("Home", "Show full path", "Components", "Navigation"), saidIn(TRAIL))
    }

    /** Two pages of the same values are one page to a list that is compared, and a page says what it holds. */
    @Test
    fun pages_with_the_same_values_are_equal_and_name_their_fields() {
        fun page(
            key: String = "home",
            label: String = "Home",
            icon: ImageVector? = PantrixIcons.Folder,
            iconOnly: Boolean = true,
            tagKey: String? = "start"
        ) = BreadcrumbItem(key = key, label = label, icon = icon, iconOnly = iconOnly, tagKey = tagKey)
        val page = page()
        assertEquals(page, page())
        assertEquals(page.hashCode(), page().hashCode())
        val others = listOf(
            page(key = "house"),
            page(label = "House"),
            page(icon = PantrixIcons.Star),
            page(icon = null),
            page(iconOnly = false),
            page(tagKey = "first"),
            page(tagKey = null)
        )
        others.forEach { other -> assertNotEquals(page, other) }
        assertEquals(others.size + 1, (others + page).map { it.hashCode() }.toSet().size, "two of them hash alike")
        assertNotEquals<Any>(page, "home")
        assertEquals("BreadcrumbItem(key=home, label=Home, icon=Folder, iconOnly=true, tagKey=start)", page.toString())
        assertEquals(
            "BreadcrumbItem(key=home, label=Home, icon=null, iconOnly=false, tagKey=null)",
            BreadcrumbItem(key = "home", label = "Home").toString()
        )
        // An icon before a name is not an icon alone.
        assertEquals(
            "BreadcrumbItem(key=home, label=Home, icon=Star, iconOnly=false, tagKey=null)",
            page(icon = PantrixIcons.Star, iconOnly = false, tagKey = null).toString()
        )
    }

    /** The row folds as soon as it is told a shorter one, and to another length after. */
    @Test
    fun a_trail_told_another_number_of_pages_folds_to_it() = runComposeUiTest {
        var most by mutableStateOf(Int.MAX_VALUE)
        setContent { TestTheme { Trail(maxItems = most) } }
        assertEquals(DEEP.map { it.label }, saidIn(TRAIL))
        most = 3
        waitForIdle()
        assertEquals(listOf("Home", "Show full path", "Navigation", "Rail"), saidIn(TRAIL))
        most = 4
        waitForIdle()
        assertEquals(listOf("Home", "Show full path", "Components", "Navigation", "Rail"), saidIn(TRAIL))
    }

    /** A type taller than Android's touch target makes the row as tall as itself. */
    @Test
    fun a_trail_in_a_large_type_is_as_tall_as_its_type() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixBreadcrumb(
                    items = DEEP.take(2),
                    onSelect = {},
                    textStyle = TextStyle(fontSize = 60.sp, lineHeight = 90.sp),
                    tagKey = "large"
                )
            }
        }
        val name = bounds("Breadcrumb_large.Item_home").height
        assertTrue(name > TARGET, "the name is $name tall")
        assertDps(listOf(name), listOf(bounds("Breadcrumb_large").height), "the row of a large type")
    }

    /** A trail told its width takes it, and its names are as they are written, from the row's start. */
    @Test
    fun a_trail_told_its_width_keeps_its_names_as_they_are_written() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    Trail(items = DEEP.take(3))
                    PantrixBreadcrumb(
                        items = DEEP.take(3),
                        onSelect = {},
                        modifier = Modifier.width(340.dp),
                        tagKey = "wide"
                    )
                }
            }
        }
        val wide = "Breadcrumb_wide"
        assertDps(listOf(340.dp), listOf(bounds(wide).width), "the row told its width")
        listOf("home", "library", "components").forEach { page ->
            val own = bounds(item(page))
            val told = bounds("$wide.Item_$page")
            assertDps(listOf(own.left, own.width), listOf(told.left, told.width), page)
        }
    }

    /**
     * The button of a folded trail is drawn as large as a mark, whatever the style's mark is: its three dots in a
     * mark of 24dp are twice as wide as in one of 12dp, and inside the mark's room.
     */
    @Test
    fun the_button_of_a_folded_trail_is_drawn_as_large_as_a_mark() = runComposeUiTest {
        setContent {
            ColorPage {
                MARKS.forEach { size ->
                    PantrixBreadcrumb(
                        items = DEEP,
                        onSelect = {},
                        maxItems = 2,
                        style = BreadcrumbStyle(separatorSize = size.dp),
                        tagKey = "marks$size"
                    )
                }
            }
        }
        val (small, large) = MARKS.map { size ->
            val trail = "Breadcrumb_marks$size"
            val row = onNodeWithTag(trail).fetchSemanticsNode().boundsInRoot
            val from = onNodeWithTag("$trail.Item_home").fetchSemanticsNode().boundsInRoot.right
            val to = onNodeWithTag("$trail.Item_rail").fetchSemanticsNode().boundsInRoot.left
            val middle = ((from + to) / 2 - row.left).roundToInt()
            val image = drawnAs(trail)
            val room = IntRect(middle - size * COLOR_PAGE_PX / 2, 0, middle + size * COLOR_PAGE_PX / 2, image.height)
            val drawn = image.boundsOfAnythingBut(COLOR_PAGE, within = room)
            val dots = assertNotNull(drawn, "no dots in a ${size}dp mark")
            assertTrue(dots.width < room.width, "the dots of a ${size}dp mark fill its room: ${dots.width}")
            dots.width
        }
        assertTrue(abs(large - small * 2) <= 4, "the dots are $small and $large pixels wide")
    }

    /** What is said in the node tagged [tag]: the texts and the descriptions of what is in it, in their order. */
    private fun ComposeUiTest.saidIn(tag: String): List<String> = onAllNodes(hasAnyAncestor(hasTestTag(tag)))
        .fetchSemanticsNodes()
        .mapNotNull { node ->
            val text = node.config.getOrNull(SemanticsProperties.Text)?.joinToString { it.text }
            text ?: node.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString()
        }

    private fun ComposeUiTest.bounds(tag: String): DpRect = onNodeWithTag(tag).getBoundsInRoot()
}

/** [actual] are [expected], each to within [within]: a pixel is not always a whole dp. */
private fun assertDps(
    expected: List<Dp>,
    actual: List<Dp>,
    message: String = "",
    within: Dp = 0.34.dp
) {
    val apart = expected.zip(actual).map { (one, other) -> abs((one - other).value) }
    val same = expected.size == actual.size && apart.all { it <= within.value }
    assertTrue(same, "$message: expected $expected, and it is $actual")
}

@Composable
private fun Trail(
    items: List<BreadcrumbItem> = DEEP,
    onSelect: (String) -> Unit = {},
    maxItems: Int = Int.MAX_VALUE,
    style: BreadcrumbStyle? = null
) {
    PantrixBreadcrumb(items = items, onSelect = onSelect, maxItems = maxItems, style = style, tagKey = "docs")
}

private fun BreadcrumbItem.renamed(label: String): BreadcrumbItem =
    BreadcrumbItem(key = key, label = label, tagKey = tagKey)

private fun item(key: String): String = "$TRAIL.Item_$key"

private val saidToBeTheCurrentPage: SemanticsMatcher =
    SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Current page")

private const val TRAIL = "Breadcrumb_docs"
private const val BESIDE = "Beside"
private val TOO_NARROW = 6.dp
private val SHORT = listOf(BreadcrumbItem(key = "root", label = "$"), BreadcrumbItem(key = "orders", label = "orders"))
private const val MORE = "$TRAIL.More_pages"
private const val MENU = "Menu_docs_more"

private val DEEP = listOf(
    BreadcrumbItem(key = "home", label = "Home"),
    BreadcrumbItem(key = "library", label = "Library"),
    BreadcrumbItem(key = "components", label = "Components"),
    BreadcrumbItem(key = "navigation", label = "Navigation"),
    BreadcrumbItem(key = "rail", label = "Rail")
)

private val LONG = listOf(
    BreadcrumbItem(key = "home", label = "Home"),
    BreadcrumbItem(key = "systems", label = "Design systems and libraries"),
    BreadcrumbItem(key = "navigation", label = "Navigation in a narrow window")
)

/** A trail whose pages have icons before their names, the page on screen too. */
private val WITH_ICONS = listOf(
    BreadcrumbItem(key = "home", label = "Home", icon = PantrixIcons.Folder),
    BreadcrumbItem(key = "library", label = "Library", icon = PantrixIcons.Star),
    BreadcrumbItem(key = "rail", label = "Rail", icon = PantrixIcons.Calendar)
)

/** A trail whose first page and last are shown by their icons alone, with a written one between them. */
private val ICONS_ALONE = listOf(
    BreadcrumbItem(key = "home", label = "Home", icon = PantrixIcons.Folder, iconOnly = true),
    BreadcrumbItem(key = "library", label = "Library"),
    BreadcrumbItem(key = "rail", label = "Rail", icon = PantrixIcons.Calendar, iconOnly = true)
)

private fun List<BreadcrumbItem>.labelOf(key: String): String = first { it.key == key }.label

/** The sizes of the marks a button is looked at beside, in dp, and how many pixels a dp is on the colour page. */
private val MARKS = listOf(12, 24)
private const val COLOR_PAGE_PX = 4

/** The row's height: Android's touch target. */
private val TARGET = 48.dp
