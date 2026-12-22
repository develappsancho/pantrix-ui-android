package com.pantrixui.android.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.navigation.breadcrumb.BreadcrumbColors
import com.pantrixui.android.components.navigation.breadcrumb.BreadcrumbItem
import com.pantrixui.android.components.navigation.breadcrumb.BreadcrumbSeparator
import com.pantrixui.android.components.navigation.breadcrumb.BreadcrumbStyle
import com.pantrixui.android.components.navigation.breadcrumb.PantrixBreadcrumb
import com.pantrixui.android.foundation.icons.PantrixIcons
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * A breadcrumb's colours, as they are drawn: its links, the page on screen, the marks between two pages and the
 * button that stands for the folded ones. On the theme's own ground each is a colour of the theme's, on a fill they
 * are what is written on that fill, and a colour of the trail's own goes over both.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class BreadcrumbColorsTest {
    /** In [TOLD_APART], where the three are colours no other role has. */
    @Test
    fun on_the_theme_s_ground_the_links_the_page_on_screen_and_the_marks_are_each_the_theme_s() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Trails(colors = null) } }
        val theme = TOLD_APART
        assertEquals(Drawn(theme.primary.color, theme.textPrimary, theme.textSecondary), drawn())
    }

    /** A fill says what is written on it, and all of the trail is written in that: a link is told by its line. */
    @Test
    fun on_a_fill_all_of_the_trail_is_what_is_written_on_the_fill() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                OnAFill { Trails(colors = null) }
            }
        }
        assertEquals(Drawn(OWN_AMBER, OWN_AMBER, OWN_AMBER), drawn())
    }

    @Test
    fun each_colour_of_its_own_is_drawn_on_its_own_part_of_the_trail() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Trails(colors = OWN) } }
        assertEquals(Drawn(OWN.link, OWN.current, OWN.separator), drawn())
    }

    /** A colour that is set changes its own part alone, on the theme's ground and on a fill. */
    @Test
    fun a_colour_that_is_set_leaves_the_others_as_they_were() = runComposeUiTest {
        var colors by mutableStateOf(BreadcrumbColors(link = OWN.link))
        var filled by mutableStateOf(false)
        setContent {
            ColorPage(colors = TOLD_APART) {
                if (filled) OnAFill { Trails(colors) } else Trails(colors)
            }
        }
        val theme = TOLD_APART
        assertEquals(Drawn(OWN.link, theme.textPrimary, theme.textSecondary), drawn())
        colors = BreadcrumbColors(current = OWN.current)
        waitForIdle()
        assertEquals(Drawn(theme.primary.color, OWN.current, theme.textSecondary), drawn())
        colors = BreadcrumbColors(separator = OWN.separator)
        waitForIdle()
        assertEquals(Drawn(theme.primary.color, theme.textPrimary, OWN.separator), drawn())
        filled = true
        waitForIdle()
        assertEquals(Drawn(OWN_AMBER, OWN_AMBER, OWN.separator), drawn())
        colors = BreadcrumbColors(link = OWN.link)
        waitForIdle()
        assertEquals(Drawn(OWN.link, OWN_AMBER, OWN_AMBER), drawn())
        colors = BreadcrumbColors(current = OWN.current)
        waitForIdle()
        assertEquals(Drawn(OWN_AMBER, OWN.current, OWN_AMBER), drawn())
    }

    /**
     * What the trails on the page are drawn in. The links and the marks of all of them are looked at, and they are
     * one colour each: the marks between the pages of the whole trail, those and the button of the folded one, the
     * slash of the fourth, and the icons of the third, before a link, alone as a link, and before the page on screen.
     */
    private fun ComposeUiTest.drawn(): Drawn {
        val links = listOf("$WHOLE.Item_home", "$WHOLE.Item_components", "$FOLDED.Item_home", "$FOLDED.Item_components")
            .flatMap { link -> underlinesOf(link) }
        // The fourth trail's page on screen is its icon alone, and has no text to ask.
        val current = listOf(WHOLE, FOLDED, ICONS).map { trail ->
            onNodeWithTag("$trail.Item_rail").textLayout().layoutInput.style.color
        }
        val marks = inkBetween(WHOLE, "home", "components") + inkBetween(WHOLE, "components", "rail") +
            inkBetween(FOLDED, "home", "components") + inkBetween(FOLDED, "components", "rail") +
            inkBetween(ALONE, "home", "rail")
        val alone = drawnAs("$ICONS.Item_files")
        val icons = inkBefore("home") + CANDIDATES.filter { alone.shows(it) }
        val onScreen = drawnAs("$ALONE.Item_rail")
        val currentIcons = inkBefore("rail") + CANDIDATES.filter { onScreen.shows(it) }
        return Drawn(links.toSet(), current.toSet(), marks, icons, currentIcons)
    }

    /** The colours the page tagged [link] is underlined in: a link's is one. */
    private fun ComposeUiTest.underlinesOf(link: String): List<Color> = onNodeWithTag(link)
        .textLayout()
        .layoutInput
        .text
        .spanStyles
        .filter { it.item.textDecoration == TextDecoration.Underline }
        .map { it.item.color }

    /**
     * The colours, among those a trail could be drawn in, of what stands between the names of the pages [page] and
     * [next] of the trail tagged [trail]: a mark, or two marks and the button between them.
     */
    private fun ComposeUiTest.inkBetween(
        trail: String,
        page: String,
        next: String
    ): Set<Color> {
        val row = onNodeWithTag(trail).fetchSemanticsNode().boundsInRoot
        val from = onNodeWithTag("$trail.Item_$page").fetchSemanticsNode().boundsInRoot.right - row.left
        val to = onNodeWithTag("$trail.Item_$next").fetchSemanticsNode().boundsInRoot.left - row.left
        return inkIn(trail, from.roundToInt(), to.roundToInt())
    }

    /** The colours of the icon before the name of [page], in the trail whose pages have icons. */
    private fun ComposeUiTest.inkBefore(page: String): Set<Color> {
        val row = onNodeWithTag(ICONS).fetchSemanticsNode().boundsInRoot
        val name = onNodeWithTag("$ICONS.Item_$page").fetchSemanticsNode().boundsInRoot.left - row.left
        return inkIn(ICONS, name.roundToInt() - ICON_AND_GAP_PX, name.roundToInt())
    }

    /** The colours a trail could be drawn in that are in the picture of [trail] from the column [from] to [to]. */
    private fun ComposeUiTest.inkIn(
        trail: String,
        from: Int,
        to: Int
    ): Set<Color> {
        val image = drawnAs(trail)
        val within = IntRect(from.coerceAtLeast(0), 0, to, image.height)
        return CANDIDATES.filter { image.boundsOf(it, within = within) != null }.toSet()
    }
}

/**
 * What the parts of the trails on the page are drawn in: one colour each, where the trails are drawn alike. A link's
 * icon is the link's colour, and the page on screen's icon that page's.
 */
private data class Drawn(
    val links: Set<Color>,
    val current: Set<Color>,
    val marks: Set<Color>,
    val linkIcons: Set<Color>,
    val currentIcon: Set<Color>
) {
    constructor(
        link: Color,
        current: Color,
        mark: Color
    ) : this(setOf(link), setOf(current), setOf(mark), setOf(link), setOf(current))
}

/** A fill that is no ground of the theme's, and says what is written on it: [OWN_AMBER]. */
@Composable
private fun OnAFill(content: @Composable ColumnScope.() -> Unit) {
    PantrixSurface(color = OWN_BROWN, contentColor = OWN_AMBER) { Column(content = content) }
}

/**
 * A whole trail of three pages; under it one of four that is folded to three, its second page behind the button; one
 * whose pages have icons, the second shown by its icon alone; and one whose page on screen is shown by its icon alone,
 * marked from the page before it by a slash.
 */
@Composable
private fun ColumnScope.Trails(colors: BreadcrumbColors?) {
    PantrixBreadcrumb(
        items = PAGES.filter { it.key != "library" },
        onSelect = {},
        modifier = Modifier.padding(horizontal = 8.dp),
        colors = colors,
        tagKey = "whole"
    )
    PantrixBreadcrumb(
        items = PAGES,
        onSelect = {},
        modifier = Modifier.padding(horizontal = 8.dp),
        maxItems = 3,
        colors = colors,
        tagKey = "folded"
    )
    PantrixBreadcrumb(
        items = listOf(
            BreadcrumbItem(key = "home", label = "Home", icon = PantrixIcons.Folder),
            BreadcrumbItem(key = "files", label = "Files", icon = PantrixIcons.Star, iconOnly = true),
            BreadcrumbItem(key = "rail", label = "Rail", icon = PantrixIcons.Calendar)
        ),
        onSelect = {},
        modifier = Modifier.padding(horizontal = 8.dp),
        colors = colors,
        tagKey = "icons"
    )
    PantrixBreadcrumb(
        items = listOf(
            BreadcrumbItem(key = "home", label = "Home"),
            BreadcrumbItem(key = "rail", label = "Rail", icon = PantrixIcons.Calendar, iconOnly = true)
        ),
        onSelect = {},
        modifier = Modifier.padding(horizontal = 8.dp),
        style = BreadcrumbStyle(separator = BreadcrumbSeparator.Slash),
        colors = colors,
        tagKey = "alone"
    )
}

private const val WHOLE = "Breadcrumb_whole"
private const val FOLDED = "Breadcrumb_folded"
private const val ICONS = "Breadcrumb_icons"
private const val ALONE = "Breadcrumb_alone"

/** An icon of 16dp and the 4dp to its name, in the colour page's pixels. */
private const val ICON_AND_GAP_PX = 80

private val PAGES = listOf(
    BreadcrumbItem(key = "home", label = "Home"),
    BreadcrumbItem(key = "library", label = "Lib"),
    BreadcrumbItem(key = "components", label = "Docs"),
    BreadcrumbItem(key = "rail", label = "Rail")
)

private val OWN = BreadcrumbColors(link = OWN_PURPLE, current = OWN_TEAL, separator = OWN_ORANGE)

/** Every colour a part of a trail is drawn in here, the theme's and its own: what a mark is looked for among. */
private val CANDIDATES = listOf(
    TOLD_APART.primary.color,
    TOLD_APART.textPrimary,
    TOLD_APART.textSecondary,
    TOLD_APART.onSurface,
    OWN_AMBER,
    OWN_PURPLE,
    OWN_TEAL,
    OWN_ORANGE
)
