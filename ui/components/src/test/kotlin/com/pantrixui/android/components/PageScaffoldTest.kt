package com.pantrixui.android.components

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.page.PageAction
import com.pantrixui.android.components.container.page.PageScaffoldStyle
import com.pantrixui.android.components.container.page.PageScroll
import com.pantrixui.android.components.container.page.PageTitlePlacement
import com.pantrixui.android.components.container.page.PageWidth
import com.pantrixui.android.components.container.page.PantrixLazyPageScaffold
import com.pantrixui.android.components.container.page.PantrixPageScaffold
import com.pantrixui.android.components.container.scaffold.LocalPantrixScaffoldPadding
import com.pantrixui.android.components.container.scaffold.PantrixScaffold
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.a11y.scrollPadding
import com.pantrixui.android.foundation.adaptive.PantrixWindow
import com.pantrixui.android.foundation.adaptive.PantrixWindowFrame
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.typography.PantrixTypography
import com.pantrixui.android.testing.RecordingAnalytics
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * The page is laid out in a window of a fixed size, so that its width class is the test's: 360dp is Compact, 700dp
 * Medium, 900dp Expanded and 1300dp Large. Where a test measures, it measures from the page's own corner.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class PageScaffoldTest {
    @Test
    fun the_bar_has_the_title_its_subtitle_and_a_back_button_and_the_title_is_the_page_s_heading_and_name() =
        runComposeUiTest {
            var backs = 0
            setContent {
                Window(COMPACT) {
                    PantrixPageScaffold(
                        title = "Orders",
                        subtitle = "3 open",
                        onBack = { backs++ },
                        tagKey = "orders"
                    ) { PantrixText("Rows") }
                }
            }
            onNodeWithTag("TopBar_orders").assertExists()
            onNodeWithText("Orders").assert(isHeading())
            onNodeWithText("3 open").assertExists()
            onNodeWithTag("PageScaffold_orders")
                .assert(SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, "Orders"))
            onNodeWithContentDescription("Back").performClick()
            assertEquals(1, backs)
        }

    @Test
    fun adaptive_writes_the_title_in_the_content_from_expanded_on_and_in_the_bar_below() = runComposeUiTest {
        var width by mutableStateOf(EXPANDED)
        setContent {
            Window(width) {
                PantrixPageScaffold(title = "Orders", titlePlacement = PageTitlePlacement.Adaptive, tagKey = "orders") {
                    PantrixText("Rows")
                }
            }
        }
        onNodeWithTag("TopBar_orders").assertDoesNotExist()
        onNodeWithText("Orders").assert(isHeading())
        width = MEDIUM
        waitForIdle()
        onNodeWithTag("TopBar_orders").assertExists()
    }

    /**
     * In the content, the title is the page's heading at every width, a phone's too, with its subtitle and its
     * actions, and the page has no bar: the shell around it draws its own. The window is still named after it.
     */
    @Test
    fun in_the_content_the_title_is_a_heading_at_every_width_and_the_page_has_no_bar() = runComposeUiTest {
        var width by mutableStateOf(COMPACT)
        setContent {
            Window(width) {
                PantrixPageScaffold(
                    title = "Paste anything",
                    subtitle = "Any text, any format",
                    actions = listOf(NEW),
                    titlePlacement = PageTitlePlacement.Content,
                    tagKey = "start"
                ) { PantrixText("Rows") }
            }
        }
        for (each in listOf(COMPACT, MEDIUM, EXPANDED)) {
            width = each
            waitForIdle()
            onNodeWithTag("TopBar_start").assertDoesNotExist()
            onNodeWithText("Paste anything").assert(isHeading())
            onNodeWithText("Any text, any format").assertExists()
            onNodeWithTag("PageScaffold_start.Action_new").assertExists()
            onNodeWithTag("PageScaffold_start")
                .assert(SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, "Paste anything"))
        }
    }

    /**
     * The heading in the content is set in the type the app gives it, a start screen's large title, and the line
     * under it too; the title in the bar keeps the bar's type.
     */
    @Test
    fun a_heading_in_the_content_takes_the_type_it_is_given_and_the_bar_s_title_does_not() = runComposeUiTest {
        var placement by mutableStateOf(PageTitlePlacement.Content)
        lateinit var type: PantrixTypography
        setContent {
            Window(COMPACT) {
                type = PantrixTheme.typography
                PantrixPageScaffold(
                    title = "Paste anything",
                    subtitle = "Any text, any format",
                    titlePlacement = placement,
                    titleStyle = PantrixTheme.typography.display,
                    subtitleStyle = PantrixTheme.typography.title,
                    tagKey = "start"
                ) { PantrixText("Rows") }
            }
        }
        assertEquals(type.display.fontSize, sizeOf("Paste anything"))
        assertEquals(type.title.fontSize, sizeOf("Any text, any format"))
        placement = PageTitlePlacement.Bar
        waitForIdle()
        onNodeWithTag("TopBar_start").assertExists()
        assertNotEquals(type.display.fontSize, sizeOf("Paste anything"), "the bar's title took the content's type")
    }

    @Test
    fun in_a_wide_page_an_action_is_a_button_with_its_label_and_a_press_tells_its_key() = runComposeUiTest {
        val pressed = mutableListOf<String>()
        setContent {
            Window(MEDIUM) {
                PantrixPageScaffold(
                    title = "Orders",
                    actions = listOf(EXPORT, NEW),
                    onAction = { pressed += it },
                    tagKey = "orders"
                ) { PantrixText("Rows") }
            }
        }
        onNodeWithTag("PageScaffold_orders.Action_export").assertExists()
        onNodeWithText("New order").performClick()
        onNodeWithText("Export").performClick()
        assertEquals(listOf("new", "export"), pressed)
    }

    @Test
    fun in_a_compact_page_an_action_is_its_icon_and_one_without_an_icon_is_in_the_menu() = runComposeUiTest {
        val pressed = mutableListOf<String>()
        setContent {
            Window(COMPACT) {
                PantrixPageScaffold(
                    title = "Orders",
                    actions = listOf(EXPORT, ARCHIVE),
                    onAction = { pressed += it },
                    tagKey = "orders"
                ) { PantrixText("Rows") }
            }
        }
        onNodeWithContentDescription("Export").performClick()
        onNodeWithText("Archive").assertDoesNotExist()
        onNodeWithTag("PageScaffold_orders.More_actions").performClick()
        untilShown()
        onNodeWithText("Archive").performClick()
        assertEquals(listOf("export", "archive"), pressed)
    }

    @Test
    fun what_has_no_room_folds_into_the_menu_and_the_first_given_is_the_last_to_fold() = runComposeUiTest {
        val many = (1..8).map { PageAction(key = "a$it", label = "Action $it", icon = PantrixIcons.Star) }
        setContent {
            Window(COMPACT) {
                PantrixPageScaffold(title = "Orders", actions = many, tagKey = "orders") { PantrixText("Rows") }
            }
        }
        onNodeWithTag("PageScaffold_orders.Action_a1").assertExists()
        onNodeWithTag("PageScaffold_orders.Action_a8").assertDoesNotExist()
        onNodeWithTag("PageScaffold_orders.More_actions").performClick()
        untilShown()
        onNodeWithText("Action 8").assertExists()
        onNodeWithText("Action 1").assertDoesNotExist()
    }

    @Test
    fun actions_that_share_a_key_are_refused() = runComposeUiTest {
        val failure = assertFailsWith<IllegalArgumentException> {
            setContent {
                Window(COMPACT) {
                    PantrixPageScaffold(title = "Orders", actions = listOf(EXPORT, EXPORT)) { PantrixText("Rows") }
                }
            }
            waitForIdle()
        }
        assertTrue("export" in failure.message.orEmpty(), "the failure says: ${failure.message}")
    }

    @Test
    fun the_page_keeps_clear_of_the_enclosing_scaffold_and_starts_its_content_at_the_page_s_margin() =
        runComposeUiTest {
            setContent {
                Window(COMPACT) {
                    PantrixScaffold(
                        bottomBar = { _ -> Box(Modifier.fillMaxWidth().height(BAR)) },
                        windowInsets = WindowInsets(top = 24.dp, bottom = 16.dp)
                    ) {
                        PantrixPageScaffold(title = "Orders", tagKey = "orders") {
                            Box(Modifier.testTag("content").size(10.dp))
                        }
                    }
                }
            }
            val page = onNodeWithTag("PageScaffold_orders").getBoundsInRoot()
            val bar = onNodeWithTag("TopBar_orders").getBoundsInRoot()
            val content = onNodeWithTag("content").getBoundsInRoot()
            // The bar's fill runs behind the status bar: it starts at the page's top, and is taller by its inset.
            assertEquals(page.top, bar.top)
            assertEquals(24.dp + 54.dp, bar.bottom - bar.top)
            // A Compact window's page margin, and the room above the content on Android.
            assertEquals(16.dp, content.left - page.left)
            assertEquals(16.dp, content.top - bar.bottom)
        }

    @Test
    fun a_page_inside_a_page_keeps_clear_of_the_scaffold_s_padding_only_once() = runComposeUiTest {
        var inside: PaddingValues? = null
        setContent {
            Window(COMPACT) {
                PantrixScaffold(windowInsets = WindowInsets(top = 24.dp)) {
                    PantrixPageScaffold(title = "Outer", tagKey = "outer") {
                        inside = LocalPantrixScaffoldPadding.current
                        Box(Modifier.height(300.dp)) {
                            PantrixPageScaffold(title = "Inner", tagKey = "inner") { PantrixText("Rows") }
                        }
                    }
                }
            }
        }
        waitForIdle()
        assertEquals(0.dp, inside?.calculateTopPadding())
        // The inner bar is a bar's height alone: no status bar's inset over it a second time.
        val bar = onNodeWithTag("outer.TopBar_inner").getBoundsInRoot()
        assertEquals(54.dp, bar.bottom - bar.top)
    }

    @Test
    fun a_page_of_the_content_s_width_stands_at_the_start_no_wider_than_the_theme_says() = runComposeUiTest {
        var width by mutableStateOf(PageWidth.Content)
        setContent {
            Window(LARGE) {
                PantrixPageScaffold(title = "Orders", width = width, tagKey = "orders") {
                    Box(Modifier.testTag("content").fillMaxWidth().height(10.dp))
                }
            }
        }
        val page = onNodeWithTag("PageScaffold_orders").getBoundsInRoot()
        val content = onNodeWithTag("content").getBoundsInRoot()
        // A Large window's page margin is 32dp, and its content is 1040dp wide at the most.
        assertEquals(32.dp, content.left - page.left)
        assertEquals(1040.dp, content.right - content.left)
        width = PageWidth.Full
        waitForIdle()
        val full = onNodeWithTag("content").getBoundsInRoot()
        assertEquals(LARGE - 64.dp, full.right - full.left)
    }

    /**
     * A centred page is as wide as a page of the content's width, in the middle of the page with its heading; a
     * list's page keeps its rows there too.
     */
    @Test
    fun a_centred_page_and_list_stand_in_the_middle_with_their_heading() = runComposeUiTest {
        var list by mutableStateOf(false)
        setContent {
            Window(LARGE) {
                if (list) {
                    PantrixLazyPageScaffold(title = "Start", width = PageWidth.Centered, tagKey = "start") {
                        item { Box(Modifier.testTag("content").fillMaxWidth().height(10.dp)) }
                    }
                } else {
                    PantrixPageScaffold(
                        title = "Start",
                        titlePlacement = PageTitlePlacement.Content,
                        width = PageWidth.Centered,
                        tagKey = "start"
                    ) { Box(Modifier.testTag("content").fillMaxWidth().height(10.dp)) }
                }
            }
        }
        val page = onNodeWithTag("PageScaffold_start").getBoundsInRoot()
        // Past a Large window's 32dp margins, the 1040dp column has half of the rest at each side.
        val side = 32.dp + (LARGE - 64.dp - 1040.dp) / 2
        val content = onNodeWithTag("content").getBoundsInRoot()
        assertEquals(side, content.left - page.left)
        assertEquals(1040.dp, content.right - content.left)
        assertEquals(side, onNodeWithText("Start").getBoundsInRoot().left - page.left, "the heading with it")
        list = true
        waitForIdle()
        val rows = onNodeWithTag("content").getBoundsInRoot()
        assertEquals(side, rows.left - page.left)
        assertEquals(1040.dp, rows.right - rows.left)
    }

    /**
     * The style sets the room between the heading's title and the line under it, and how wide that line runs at most;
     * left unset, the line stands right under the title and as wide as the heading.
     */
    @Test
    fun the_style_sets_the_heading_s_gap_and_how_wide_its_line_runs() = runComposeUiTest {
        var style by mutableStateOf<PageScaffoldStyle?>(null)
        setContent {
            Window(LARGE) {
                PantrixPageScaffold(
                    title = "Paste anything",
                    subtitle = LONG_LINE,
                    titlePlacement = PageTitlePlacement.Content,
                    style = style,
                    tagKey = "start"
                ) { PantrixText("Rows") }
            }
        }
        val gap = {
            onNodeWithText(LONG_LINE).getBoundsInRoot().top - onNodeWithText("Paste anything").getBoundsInRoot().bottom
        }
        val wide = { onNodeWithText(LONG_LINE).getBoundsInRoot().let { it.right - it.left } }
        assertEquals(0.dp, gap())
        assertTrue(wide() > 720.dp, "a line as wide as the heading: ${wide()}")
        style = PageScaffoldStyle(headingGap = 8.dp, subtitleMaxWidth = 720.dp)
        waitForIdle()
        assertEquals(8.dp, gap())
        assertTrue(wide() <= 720.dp, "a line of 720dp at the most: ${wide()}")
    }

    /** A style given over another keeps what it does not set, the heading's gap and line among them. */
    @Test
    fun a_page_s_style_merges_and_compares_its_heading_s_fields() {
        val merged = PageScaffoldStyle(headingGap = 8.dp).merge(PageScaffoldStyle(subtitleMaxWidth = 720.dp))
        assertEquals(PageScaffoldStyle(headingGap = 8.dp, subtitleMaxWidth = 720.dp), merged)
        assertNotEquals(PageScaffoldStyle(headingGap = 8.dp), PageScaffoldStyle(headingGap = 12.dp))
        assertEquals(16.dp, PageScaffoldStyle(headingGap = 8.dp, subtitleMaxWidth = 720.dp).scaled(2f).headingGap)
        assertEquals(720.dp, PageScaffoldStyle(subtitleMaxWidth = 720.dp).scaled(2f).subtitleMaxWidth, "a read width")
    }

    @Test
    fun a_page_and_a_list_s_page_take_the_page_s_width_unless_told_otherwise() = runComposeUiTest {
        var list by mutableStateOf(false)
        setContent {
            Window(LARGE) {
                if (list) {
                    PantrixLazyPageScaffold(title = "Orders", tagKey = "orders") {
                        item { Box(Modifier.testTag("content").fillMaxWidth().height(10.dp)) }
                    }
                } else {
                    PantrixPageScaffold(title = "Orders", tagKey = "orders") {
                        Box(Modifier.testTag("content").fillMaxWidth().height(10.dp))
                    }
                }
            }
        }
        // Past a Large window's 32dp page margins the content takes all the room: no theme's width bounds it.
        val page = onNodeWithTag("content").getBoundsInRoot()
        assertEquals(LARGE - 64.dp, page.right - page.left)
        list = true
        waitForIdle()
        val rows = onNodeWithTag("content").getBoundsInRoot()
        assertEquals(LARGE - 64.dp, rows.right - rows.left)
    }

    @Test
    fun the_header_scrolls_with_the_content_and_the_sticky_header_stays_under_the_bar() = runComposeUiTest {
        setContent {
            Window(COMPACT) {
                PantrixPageScaffold(
                    title = "Orders",
                    header = { Box(Modifier.testTag("header").fillMaxWidth().height(40.dp)) },
                    stickyHeader = { Box(Modifier.testTag("sticky").fillMaxWidth().height(40.dp)) },
                    tagKey = "orders"
                ) { Box(Modifier.fillMaxWidth().height(2000.dp)) }
            }
        }
        val sticky = onNodeWithTag("sticky").getBoundsInRoot().top
        val header = onNodeWithTag("header").getBoundsInRoot().top
        onNodeWithTag("PageScaffold_orders").performTouchInput { swipeUp() }
        waitForIdle()
        assertEquals(sticky, onNodeWithTag("sticky").getBoundsInRoot().top)
        assertTrue(onNodeWithTag("header").getBoundsInRoot().top < header)
    }

    @Test
    fun content_that_scrolls_itself_is_given_the_room_to_keep_and_that_of_a_page_that_scrolls_keeps_none() =
        runComposeUiTest {
            var scroll by mutableStateOf(PageScroll.None)
            var given: PaddingValues? = null
            setContent {
                Window(COMPACT) {
                    PantrixPageScaffold(title = "Orders", scroll = scroll, padding = PaddingValues(bottom = 56.dp)) {
                        given = contentPadding
                    }
                }
            }
            waitForIdle()
            assertEquals(16.dp, given?.calculateTopPadding())
            assertEquals(16.dp + 56.dp, given?.calculateBottomPadding())
            scroll = PageScroll.Page
            waitForIdle()
            assertEquals(0.dp, given?.calculateBottomPadding())
        }

    /**
     * A row that takes the focus behind a bar along the page's foot, which the list scrolls beneath, is shown above
     * the bar where it says the list's room; the page's own header does.
     */
    @Test
    fun what_takes_the_focus_in_a_list_s_page_is_shown_above_the_bar_at_its_foot() = runComposeUiTest {
        var given: PaddingValues? = null
        setContent {
            Window(COMPACT) {
                PantrixLazyPageScaffold(
                    title = "Orders",
                    header = { Box(Modifier.testTag("header").fillMaxWidth().height(40.dp).focusable()) },
                    padding = PaddingValues(bottom = BAR),
                    tagKey = "orders"
                ) {
                    given = contentPadding
                    val shown = Modifier.scrollPadding(contentPadding)
                    items(40) { row -> Box(shown.testTag("row$row").fillMaxWidth().height(40.dp).focusable()) }
                }
            }
        }
        assertEquals(16.dp + BAR, given?.calculateBottomPadding(), "the page's room and the bar's")
        val foot = HEIGHT - BAR
        val behind = (0 until 40).map { "row$it" }.first { tag ->
            onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty() &&
                onNodeWithTag(tag).getBoundsInRoot().bottom > foot
        }
        onNodeWithTag(behind).requestFocus()
        waitForIdle()
        val shown = onNodeWithTag(behind).getBoundsInRoot()
        assertTrue(shown.bottom <= foot, "the focused row ends at ${shown.bottom}, the bar starts at $foot")
        // Back at the top, the header: the page's own row, scrolled back under the bar's top edge and focused.
        onNodeWithTag("PageScaffold_orders").performTouchInput { swipeDown() }
        waitForIdle()
        onNodeWithTag("header").requestFocus()
        waitForIdle()
        assertTrue(onNodeWithTag("header").getBoundsInRoot().top >= 0.dp, "the header in view")
    }

    @Test
    fun a_list_s_page_has_its_heading_and_its_header_as_its_first_rows() = runComposeUiTest {
        setContent {
            Window(EXPANDED) {
                PantrixLazyPageScaffold(
                    title = "Orders",
                    titlePlacement = PageTitlePlacement.Adaptive,
                    header = { Box(Modifier.testTag("header").fillMaxWidth().height(40.dp)) },
                    state = rememberLazyListState(),
                    tagKey = "orders"
                ) {
                    items(100) { row -> PantrixText("Row $row") }
                }
            }
        }
        val heading = onNodeWithText("Orders").assert(isHeading()).getBoundsInRoot()
        val header = onNodeWithTag("header").getBoundsInRoot()
        val first = onNodeWithText("Row 0").getBoundsInRoot()
        assertTrue(heading.bottom <= header.top && header.bottom <= first.top)
        onNodeWithTag("PageScaffold_orders").performTouchInput { swipeUp() }
        waitForIdle()
        onNodeWithText("Orders").assertDoesNotExist()
    }

    @Test
    fun a_page_with_a_key_reports_itself_shown_without_its_title_and_one_without_a_key_does_not() =
        runComposeUiTest {
            val analytics = RecordingAnalytics()
            var keyed by mutableStateOf(true)
            setContent {
                TestTheme(analytics = analytics) {
                    TestScope("Admin") {
                        if (keyed) {
                            PantrixPageScaffold(title = "Orders", tagKey = "orders") { PantrixText("Rows") }
                        } else {
                            PantrixPageScaffold(title = "Products") { PantrixText("Rows") }
                        }
                    }
                }
            }
            waitForIdle()
            assertEquals(
                listOf(PantrixUiEvent("PageScaffold", "show", "Admin.PageScaffold_orders", "Admin")),
                analytics.events.filter { it.component == "PageScaffold" }
            )
            keyed = false
            waitForIdle()
            assertEquals(1, analytics.events.count { it.component == "PageScaffold" })
            assertTrue(analytics.events.none { "Orders" in it.toString() || "Products" in it.toString() })
        }

    @Test
    fun what_the_app_puts_in_the_page_is_named_inside_the_page_s_scope_and_the_page_s_own_parts_are_not() =
        runComposeUiTest {
            setContent {
                Window(MEDIUM) {
                    PantrixPageScaffold(
                        title = "Orders",
                        actions = listOf(EXPORT),
                        trailing = { PantrixButton(text = "Account", onClick = {}, tagKey = "account") },
                        header = { PantrixButton(text = "Filter", onClick = {}, tagKey = "filter") },
                        tagKey = "orders"
                    ) {
                        PantrixButton(text = "Save", onClick = {}, tagKey = "save")
                    }
                }
            }
            onNodeWithTag("orders.Button_save").assertExists()
            onNodeWithTag("orders.Button_filter").assertExists()
            onNodeWithTag("orders.Button_account").assertExists()
            onNodeWithTag("PageScaffold_orders.Action_export").assertExists()
            onNodeWithTag("TopBar_orders").assertExists()
        }

    @Test
    fun a_large_title_stands_under_the_bar() = runComposeUiTest {
        setContent {
            Window(COMPACT) {
                PantrixPageScaffold(title = "Orders", largeTitle = true, tagKey = "orders") { PantrixText("Rows") }
            }
        }
        onNodeWithTag("TopBar_orders.Title_large").assertExists()
    }
}

/** A window of [width] by [HEIGHT], whose class the page reads; laid out at that size whatever the test's window. */
@Composable
private fun Window(
    width: Dp,
    content: @Composable () -> Unit
) {
    TestTheme {
        PantrixWindowFrame(PantrixWindow(DpSize(width, HEIGHT)), Modifier.requiredSize(width, HEIGHT)) { content() }
    }
}

private val EXPORT = PageAction(key = "export", label = "Export", icon = PantrixIcons.Download)
private val NEW = PageAction(key = "new", label = "New order", icon = PantrixIcons.Plus, primary = true)
private val ARCHIVE = PageAction(key = "archive", label = "Archive")

/** A line under a heading long enough to run past 720dp in a Large window. */
private const val LONG_LINE = "JSON, CSV, YAML, TOML, XML or plain text: whatever you paste, it is read, shown as " +
    "a tree and a table, checked against its schema and turned into any other of them, all on this device."

private val COMPACT = 360.dp
private val MEDIUM = 700.dp
private val EXPANDED = 900.dp
private val LARGE = 1300.dp
private val HEIGHT = 640.dp
private val BAR = 56.dp

/** The size of the type the text [text] is set in, as its layout reads it. */
@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.sizeOf(text: String): TextUnit {
    val layouts = mutableListOf<TextLayoutResult>()
    onNodeWithText(text).performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
    return layouts.first().layoutInput.style.fontSize
}
