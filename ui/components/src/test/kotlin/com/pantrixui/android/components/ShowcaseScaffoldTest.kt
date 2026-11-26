package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.page.PantrixPageScaffold
import com.pantrixui.android.components.container.showcase.PantrixShowcaseScaffold
import com.pantrixui.android.components.container.showcase.ShowcaseBarScope
import com.pantrixui.android.components.container.showcase.ShowcaseFormLayout
import com.pantrixui.android.components.container.showcase.ShowcaseFrame
import com.pantrixui.android.components.container.showcase.ShowcaseScaffoldScope
import com.pantrixui.android.components.container.showcase.ShowcaseScaffoldStyle
import com.pantrixui.android.components.container.showcase.ShowcaseSide
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.adaptive.FoldOrientation
import com.pantrixui.android.foundation.adaptive.PantrixWindow
import com.pantrixui.android.foundation.adaptive.PantrixWindowFrame
import com.pantrixui.android.foundation.adaptive.WindowFold
import com.pantrixui.android.foundation.adaptive.WindowPosture
import com.pantrixui.android.foundation.adaptive.WindowWidthClass
import com.pantrixui.android.foundation.analytics.PantrixAnalytics
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.testing.RecordingAnalytics
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The scaffold is laid out in a window of a fixed size, so that its width class is the test's: 360dp is Compact,
 * 700dp Medium, 900dp Expanded and 1300dp Large. Where a test measures, the style's rooms are its own, the same on
 * every platform, and it measures from the window's corner.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ShowcaseScaffoldTest {
    @Test
    fun in_a_narrow_room_only_the_form_is_shown_and_the_showcase_is_not_composed() = runComposeUiTest {
        var composed = 0
        setContent {
            Window(COMPACT) {
                SignIn(showcase = {
                    SideEffect { composed++ }
                    PantrixText("Quote")
                })
            }
        }
        onNodeWithTag(FORM).assertExists()
        onNodeWithTag(SHOWCASE).assertDoesNotExist()
        onNodeWithText("Quote").assertDoesNotExist()
        assertEquals(0, composed)
    }

    @Test
    fun from_expanded_the_showcase_stands_at_the_start_and_takes_half_the_room() = runComposeUiTest {
        setContent { Window(EXPANDED) { SignIn() } }
        val showcase = at(SHOWCASE)
        val form = at(FORM)
        assertNear(0.dp, showcase.left)
        assertNear(EXPANDED / 2, showcase.right)
        assertNear(EXPANDED / 2, form.left)
        assertNear(EXPANDED, form.right)
        assertNear(HEIGHT, showcase.bottom)
    }

    @Test
    fun at_the_end_the_showcase_is_on_the_right_and_from_right_to_left_each_side_is_mirrored() = runComposeUiTest {
        var side by mutableStateOf(ShowcaseSide.End)
        var direction by mutableStateOf(LayoutDirection.Ltr)
        setContent {
            Window(EXPANDED) {
                // Inside the theme, which gives its own locale's direction.
                CompositionLocalProvider(LocalLayoutDirection provides direction) { SignIn(showcaseSide = side) }
            }
        }
        assertNear(EXPANDED / 2, at(SHOWCASE).left)
        direction = LayoutDirection.Rtl
        waitForIdle()
        assertNear(0.dp, at(SHOWCASE).left)
        side = ShowcaseSide.Start
        waitForIdle()
        assertNear(EXPANDED / 2, at(SHOWCASE).left)
    }

    /**
     * The form keeps what it holds as the room changes: a phone turned on its side, a window widened past Large and
     * narrowed again. What the form remembers, and the showcase too while it is shown, is not lost with the layout.
     */
    @Test
    fun what_the_form_and_the_showcase_remember_stays_as_the_room_changes() = runComposeUiTest {
        var width by mutableStateOf(COMPACT)
        var showcase by mutableStateOf(true)
        setContent {
            Window(width) {
                PantrixShowcaseScaffold(
                    showcase = if (showcase) ({ Counter("seen") }) else null,
                    windowInsets = WindowInsets(0),
                    style = STYLE
                ) { Counter("typed") }
            }
        }
        onNodeWithText("typed 0").performClick()
        for (room in listOf(EXPANDED, LARGE, EXPANDED, COMPACT)) {
            width = room
            waitForIdle()
            onNodeWithText("typed 1").assertExists()
        }
        width = EXPANDED
        waitForIdle()
        onNodeWithText("seen 0").performClick()
        width = LARGE
        waitForIdle()
        onNodeWithText("seen 1").assertExists()
        // A screen with only its form, a card in a Large room and edge to edge in a narrower one.
        showcase = false
        for (room in listOf(LARGE, COMPACT, LARGE)) {
            width = room
            waitForIdle()
            onNodeWithText("typed 1").assertExists()
        }
    }

    @Test
    fun the_showcase_is_shown_from_the_class_it_is_given_on() = runComposeUiTest {
        var width by mutableStateOf(MEDIUM)
        var from by mutableStateOf(WindowWidthClass.Expanded)
        setContent { Window(width) { SignIn(showcaseFrom = from) } }
        onNodeWithTag(SHOWCASE).assertDoesNotExist()
        from = WindowWidthClass.Medium
        waitForIdle()
        onNodeWithTag(SHOWCASE).assertExists()
        width = EXPANDED
        from = WindowWidthClass.Large
        waitForIdle()
        onNodeWithTag(SHOWCASE).assertDoesNotExist()
    }

    @Test
    fun the_scaffold_goes_by_its_own_width_not_the_window_s() = runComposeUiTest {
        setContent {
            Window(EXPANDED) {
                Box(Modifier.requiredSize(COMPACT, HEIGHT)) { SignIn() }
            }
        }
        onNodeWithTag(SHOWCASE).assertDoesNotExist()
    }

    @Test
    fun adaptive_is_a_card_in_the_middle_from_large_on_and_edge_reaches_the_window_s_edges() = runComposeUiTest {
        var frame by mutableStateOf(ShowcaseFrame.Adaptive)
        setContent { Window(LARGE) { SignIn(frame = frame) } }
        // 1120dp wide at the most, and 32dp from the window's edges: as tall as the window less them.
        val card = at(SHOWCASE)
        assertNear((LARGE - CARD_WIDTH) / 2, card.left)
        assertNear(CARD_MARGIN, card.top)
        assertNear(HEIGHT - CARD_MARGIN, card.bottom)
        assertNear(LARGE / 2, at(FORM).left)
        frame = ShowcaseFrame.Edge
        waitForIdle()
        assertNear(0.dp, at(SHOWCASE).left)
        assertNear(0.dp, at(SHOWCASE).top)
    }

    @Test
    fun a_card_with_no_showcase_is_as_wide_as_the_form_and_as_tall_as_what_it_holds() = runComposeUiTest {
        setContent {
            Window(LARGE) {
                PantrixShowcaseScaffold(windowInsets = WindowInsets(0), style = STYLE, tagKey = "reset") {
                    Box(Modifier.fillMaxWidth().height(PART_FORM))
                }
            }
        }
        val form = at("ShowcaseScaffold_reset.Pane_form")
        assertNear(FORM_WIDTH + FORM_PADDING * 2, form.right - form.left)
        assertNear(PART_FORM + FORM_PADDING * 2, form.bottom - form.top)
        assertNear(HEIGHT / 2, (form.top + form.bottom) / 2)
    }

    @Test
    fun centred_holds_the_header_the_form_and_the_footer_together_in_the_middle() = runComposeUiTest {
        setContent { Window(COMPACT) { Parts(ShowcaseFormLayout.Centered) } }
        // The block of three, 200dp with its gaps, stands in the middle of the 640dp column.
        assertNear(220.dp, at("header").top)
        assertNear(270.dp, at("form").top)
        assertNear(380.dp, at("footer").top)
    }

    @Test
    fun spread_puts_the_header_at_the_top_the_footer_at_the_foot_and_the_form_between_them() = runComposeUiTest {
        setContent { Window(COMPACT) { Parts(ShowcaseFormLayout.Spread) } }
        assertNear(0.dp, at("header").top)
        // Between the header and its gap, and the footer's gap: the form in the middle of 540dp.
        assertNear(270.dp, at("form").top)
        assertNear(HEIGHT - PART_EDGE, at("footer").top)
    }

    @Test
    fun what_does_not_fit_scrolls_on_the_form_s_side_and_the_showcase_stays() = runComposeUiTest {
        setContent {
            Window(EXPANDED) {
                SignIn {
                    Box(Modifier.fillMaxWidth().height(HEIGHT * 2))
                    PantrixButton(text = "Last", onClick = {}, tagKey = "last")
                }
            }
        }
        val before = at(text = "Quote")
        onNodeWithTag("sign_in.Button_last").performScrollTo()
        assertTrue(at("sign_in.Button_last").bottom <= HEIGHT + 1.dp)
        assertEquals(before, at(text = "Quote"))
    }

    @Test
    fun the_top_bar_runs_across_the_form_s_side_and_a_weight_pushes_its_last_part_to_the_end() = runComposeUiTest {
        setContent {
            Window(EXPANDED) {
                SignIn(topBar = {
                    Spacer(Modifier.weight(1f))
                    Box(Modifier.size(40.dp).testTag("language"))
                })
            }
        }
        val language = at("language")
        assertNear(EXPANDED - FORM_PADDING, language.right)
        assertNear(BAR_PADDING, language.top)
    }

    /**
     * The bars stand at the top and at the foot of the form's side and stay there as the form scrolls between them.
     * Where the showcase is not shown, a line parts each from the form; beside the showcase there is none.
     */
    @Test
    fun the_bars_stay_as_the_form_scrolls_and_a_line_parts_them_from_it_where_the_showcase_is_not_shown() =
        runComposeUiTest {
            var width by mutableStateOf(COMPACT)
            setContent {
                Window(width) {
                    SignIn(
                        topBar = { Box(Modifier.size(40.dp).testTag("logo")) },
                        bottomBar = { Box(Modifier.size(20.dp).testTag("copyright")) }
                    ) {
                        Box(Modifier.fillMaxWidth().height(HEIGHT * 2))
                        PantrixButton(text = "Last", onClick = {}, tagKey = "last")
                    }
                }
            }
            val logo = at("logo")
            val copyright = at("copyright")
            assertNear(BAR_PADDING, logo.top)
            assertNear(HEIGHT - BAR_PADDING, copyright.bottom)
            // Each bar is its rooms, its row and the line between it and the form.
            val top = at(TOP_BAR)
            val bottom = at(BOTTOM_BAR)
            assertTrue(top.bottom - top.top > BAR_PADDING * 2 + 40.dp, "a line under the top bar: $top")
            assertTrue(copyright.top - bottom.top > BAR_PADDING, "a line over the bottom bar: $bottom")
            onNodeWithTag("sign_in.Button_last").performScrollTo()
            assertEquals(logo, at("logo"))
            assertEquals(copyright, at("copyright"))
            width = EXPANDED
            waitForIdle()
            val beside = at(TOP_BAR)
            assertNear(BAR_PADDING * 2 + 40.dp, beside.bottom - beside.top)
        }

    @Test
    fun a_bar_with_nothing_in_it_takes_no_room() = runComposeUiTest {
        setContent {
            Window(COMPACT) {
                SignIn(topBar = { if (showcaseShown) Box(Modifier.size(40.dp)) })
            }
        }
        val top = at(TOP_BAR)
        assertNear(0.dp, top.bottom - top.top)
    }

    @Test
    fun each_part_is_told_whether_the_showcase_is_shown() = runComposeUiTest {
        var width by mutableStateOf(EXPANDED)
        setContent {
            Window(width) {
                SignIn(
                    topBar = { PantrixText(if (showcaseShown) "Bar beside" else "Bar alone") },
                    header = { PantrixText(if (showcaseShown) "Beside" else "Alone") }
                )
            }
        }
        onNodeWithText("Beside").assertExists()
        onNodeWithText("Bar beside").assertExists()
        width = COMPACT
        waitForIdle()
        onNodeWithText("Alone").assertExists()
        onNodeWithText("Bar alone").assertExists()
    }

    @Test
    fun a_fold_upright_puts_the_showcase_in_one_half_and_the_form_in_the_other() = runComposeUiTest {
        setContent {
            val window = folded(LocalDensity.current, FoldOrientation.Vertical)
            Window(FOLDED, window = window) { SignIn() }
        }
        // Compact as the room is, the fold shares it: each side stops at the strip the fold keeps clear.
        assertNear(FOLDED / 2 - FOLD_CLEAR, at(SHOWCASE).right)
        assertNear(FOLDED / 2 + FOLD_CLEAR, at(FORM).left)
    }

    @Test
    fun a_fold_across_leaves_only_the_form() = runComposeUiTest {
        setContent {
            val window = folded(LocalDensity.current, FoldOrientation.Horizontal)
            Window(FOLDED, window = window) { SignIn(showcaseFrom = WindowWidthClass.Compact) }
        }
        onNodeWithTag(SHOWCASE).assertDoesNotExist()
        onNodeWithTag(FORM).assertExists()
    }

    @Test
    fun the_showcase_s_background_runs_under_the_bars_and_what_both_sides_hold_keeps_clear_of_them() =
        runComposeUiTest {
            setContent {
                Window(EXPANDED) {
                    SignIn(
                        showcaseBackground = { Box(Modifier.fillMaxSize().testTag("picture")) },
                        topBar = {
                            Spacer(Modifier.weight(1f))
                            Box(Modifier.size(40.dp).testTag("language"))
                        },
                        windowInsets = WindowInsets(left = 16.dp, top = 24.dp, right = 12.dp, bottom = 8.dp)
                    )
                }
            }
            val picture = at("picture")
            assertNear(0.dp, picture.top)
            assertNear(0.dp, picture.left)
            assertNear(HEIGHT, picture.bottom)
            val quote = at(text = "Quote")
            assertNear(16.dp + SHOWCASE_PADDING, quote.left)
            assertNear(24.dp + SHOWCASE_PADDING, quote.top)
            val language = at("language")
            assertNear(EXPANDED - 12.dp - FORM_PADDING, language.right)
            assertNear(24.dp + BAR_PADDING, language.top)
        }

    @Test
    fun the_form_is_read_and_takes_the_focus_first_and_the_showcase_after_it_as_one_group() = runComposeUiTest {
        lateinit var focus: FocusManager
        setKeyboardContent {
            focus = LocalFocusManager.current
            Window(EXPANDED) {
                SignIn(showcase = { PantrixButton(text = "Watch", onClick = {}, tagKey = "watch") })
            }
        }
        onNodeWithTag(FORM).assert(SemanticsMatcher.expectValue(SemanticsProperties.TraversalIndex, 0f))
        onNodeWithTag(SHOWCASE)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.TraversalIndex, 1f))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.IsTraversalGroup, true))
        // The showcase stands first, at the start; the focus goes to the form first all the same.
        runOnIdle { focus.moveFocus(FocusDirection.Next) }
        onNodeWithTag("sign_in.Button_go").assertIsFocused()
    }

    @Test
    fun a_scaffold_with_a_key_reports_itself_shown_names_its_pane_and_scopes_what_it_holds() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        setContent {
            Window(EXPANDED, analytics = analytics) {
                TestScope("Auth") { SignIn(title = "Sign in") }
            }
        }
        waitForIdle()
        assertEquals(
            listOf(PantrixUiEvent("ShowcaseScaffold", "show", "Auth.ShowcaseScaffold_sign_in", "Auth")),
            analytics.events.filter { it.component == "ShowcaseScaffold" }
        )
        onNodeWithTag("Auth.ShowcaseScaffold_sign_in")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, "Sign in"))
        onNodeWithTag("Auth.ShowcaseScaffold_sign_in.Pane_form").assertExists()
        onNodeWithTag("Auth.ShowcaseScaffold_sign_in.Pane_showcase").assertExists()
        onNodeWithTag("Auth.sign_in.Button_go").assertExists()
        assertTrue(analytics.events.none { "Sign in" in it.toString() })
    }

    @Test
    fun a_scaffold_inside_a_page_s_scroll_is_laid_out_in_the_room_it_is_given() = runComposeUiTest {
        setContent {
            Window(EXPANDED) {
                PantrixPageScaffold(title = "Examples") {
                    // The page's margins leave it less than Expanded.
                    Box(Modifier.fillMaxWidth().height(HEIGHT)) {
                        SignIn(title = "Sign in", showcaseFrom = WindowWidthClass.Medium)
                    }
                }
            }
        }
        onNodeWithTag(SHOWCASE).assertExists()
        onNodeWithTag(FORM).assertExists()
    }
}

/** A sign-in screen keyed `sign_in`, with a quote as its showcase and a button as its form, none of the insets. */
@Composable
private fun SignIn(
    showcase: @Composable BoxScope.() -> Unit = { PantrixText("Quote") },
    showcaseBackground: (@Composable BoxScope.() -> Unit)? = null,
    title: String? = null,
    topBar: (@Composable ShowcaseBarScope.() -> Unit)? = null,
    header: (@Composable ShowcaseScaffoldScope.() -> Unit)? = null,
    bottomBar: (@Composable ShowcaseBarScope.() -> Unit)? = null,
    showcaseSide: ShowcaseSide = ShowcaseSide.Start,
    showcaseFrom: WindowWidthClass = WindowWidthClass.Expanded,
    frame: ShowcaseFrame = ShowcaseFrame.Adaptive,
    windowInsets: WindowInsets = WindowInsets(0),
    content: @Composable ShowcaseScaffoldScope.() -> Unit = {
        PantrixButton(text = "Sign in", onClick = {}, tagKey = "go")
    }
) {
    PantrixShowcaseScaffold(
        showcase = showcase,
        showcaseBackground = showcaseBackground,
        title = title,
        topBar = topBar,
        header = header,
        bottomBar = bottomBar,
        showcaseSide = showcaseSide,
        showcaseFrom = showcaseFrom,
        frame = frame,
        windowInsets = windowInsets,
        style = STYLE,
        tagKey = "sign_in",
        content = content
    )
}

/** A button that counts its presses, named [name] and the count: what a part remembers. */
@Composable
private fun Counter(name: String) {
    var count by remember { mutableIntStateOf(0) }
    PantrixButton(text = "$name $count", onClick = { count++ })
}

/** A form's side of three boxes of known heights, laid out as [layout] says, its gap 10dp and no room at its edges. */
@Composable
private fun Parts(layout: ShowcaseFormLayout) {
    PantrixShowcaseScaffold(
        header = { Box(Modifier.fillMaxWidth().height(PART_EDGE).testTag("header")) },
        footer = { Box(Modifier.fillMaxWidth().height(PART_EDGE).testTag("footer")) },
        formLayout = layout,
        windowInsets = WindowInsets(0),
        style = ShowcaseScaffoldStyle(formPadding = 0.dp, sectionGap = 10.dp)
    ) {
        Box(Modifier.fillMaxWidth().height(PART_FORM).testTag("form"))
    }
}

/** A window of [width] by [HEIGHT], whose class the scaffold reads: that size whatever the test's own window. */
@Composable
private fun Window(
    width: Dp,
    window: PantrixWindow = PantrixWindow(DpSize(width, HEIGHT)),
    analytics: PantrixAnalytics = PantrixAnalytics.NoOp,
    content: @Composable () -> Unit
) {
    TestTheme(analytics = analytics) {
        PantrixWindowFrame(window, Modifier.requiredSize(width, HEIGHT).testTag(WINDOW)) { content() }
    }
}

/**
 * A window [FOLDED] wide held half open, its fold [orientation] through its middle: a hinge [FOLD_CLEAR] wide at each
 * side of the middle, which the panes keep clear of.
 */
private fun folded(
    density: Density,
    orientation: FoldOrientation
): PantrixWindow = with(density) {
    val width = FOLDED.toPx()
    val height = HEIGHT.toPx()
    val clear = FOLD_CLEAR.toPx()
    val vertical = orientation == FoldOrientation.Vertical
    val bounds = if (vertical) {
        Rect(width / 2 - clear, 0f, width / 2 + clear, height)
    } else {
        Rect(0f, height / 2 - clear, width, height / 2 + clear)
    }
    val fold = WindowFold(
        bounds = bounds,
        orientation = orientation,
        isHalfOpened = true,
        isSeparating = true,
        isOccluding = true
    )
    PantrixWindow(DpSize(FOLDED, HEIGHT), posture = WindowPosture(listOf(fold)))
}

/**
 * Where the node tagged [tag], or the text [text], is in the window the test lays the scaffold out in, from its
 * corner: a window wider than the test's own stands partly outside it.
 */
@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.at(
    tag: String? = null,
    text: String? = null
): DpRect {
    val node = if (tag != null) onNodeWithTag(tag) else onNodeWithText(checkNotNull(text))
    val bounds = node.getBoundsInRoot()
    val window = onNodeWithTag(WINDOW).getBoundsInRoot()
    return DpRect(
        left = bounds.left - window.left,
        top = bounds.top - window.top,
        right = bounds.right - window.left,
        bottom = bounds.bottom - window.top
    )
}

/** That [actual] is [expected], within a pixel or so of rounding at any density. */
private fun assertNear(
    expected: Dp,
    actual: Dp
) = assertTrue(abs(expected.value - actual.value) <= 1f, "expected $expected, was $actual")

private const val WINDOW = "window"
private const val FORM = "ShowcaseScaffold_sign_in.Pane_form"
private const val SHOWCASE = "ShowcaseScaffold_sign_in.Pane_showcase"
private const val TOP_BAR = "ShowcaseScaffold_sign_in.Bar_top"
private const val BOTTOM_BAR = "ShowcaseScaffold_sign_in.Bar_bottom"

private val COMPACT = 360.dp
private val MEDIUM = 700.dp
private val EXPANDED = 900.dp
private val LARGE = 1300.dp
private val HEIGHT = 640.dp
private val FOLDED = 400.dp
private val FOLD_CLEAR = 10.dp

private val FORM_WIDTH = 440.dp
private val FORM_PADDING = 20.dp
private val SHOWCASE_PADDING = 30.dp
private val CARD_WIDTH = 1120.dp
private val CARD_MARGIN = 32.dp

private val PART_EDGE = 40.dp
private val PART_FORM = 100.dp
private val BAR_PADDING = 10.dp

/** The style the tests measure by: rooms of their own, and the presets' widths written out. */
private val STYLE = ShowcaseScaffoldStyle(
    formMaxWidth = FORM_WIDTH,
    formPadding = FORM_PADDING,
    showcasePadding = SHOWCASE_PADDING,
    cardMaxWidth = CARD_WIDTH,
    cardMaxHeight = 760.dp,
    cardMargin = CARD_MARGIN,
    barPadding = BAR_PADDING
)
