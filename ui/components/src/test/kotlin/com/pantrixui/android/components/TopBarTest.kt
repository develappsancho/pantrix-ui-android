package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import com.pantrixui.android.components.container.topbar.BackButtonIcon
import com.pantrixui.android.components.container.topbar.PantrixBackButton
import com.pantrixui.android.components.container.topbar.PantrixTopBar
import com.pantrixui.android.components.container.topbar.TopBarColors
import com.pantrixui.android.components.container.topbar.TopBarStyle
import com.pantrixui.android.components.container.topbar.TopBarTitleAlignment
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.Light
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import com.pantrixui.android.foundation.token.style.ProvidePantrixStyles
import com.pantrixui.android.foundation.token.style.pantrixStyles
import com.pantrixui.android.testing.RecordingAnalytics
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * A top bar is the bar at the top of a screen: its title, with a navigation icon before it and actions after it. The
 * title is at the start or in the middle as its style has it, never under what is beside it, and the screen's
 * heading; the bar keeps its insets clear and grows only where what it holds needs it. A back button is its style's
 * icon, named in the theme's language.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Suppress("LargeClass") // Every behaviour of the bar, as the component that draws it.
class TopBarTest {
    @Test
    fun a_bar_is_as_wide_as_what_holds_it_and_as_tall_as_its_style_says() = runComposeUiTest {
        onEachLook(content = { look -> Screen(look) { PantrixTopBar(title = TITLE, tagKey = KEY) } }) { centred ->
            val bar = placeOf(BAR)
            assertEquals(WIDTH.value, bar.width, "the bar's width, ${told(centred)}")
            assertEquals(BAR_HEIGHT, bar.height, "the bar's height, ${told(centred)}")
            // A bar that holds a button is no taller: the button's touch target fits its height.
            assertEquals(bar.center.y, placeOfText(TITLE).center.y, "the middle of the title, ${told(centred)}")
        }
    }

    /** Without a navigation icon the title starts at the bar's inset. With one, at the gap after it. */
    @Test
    fun the_title_starts_at_the_inset_and_after_a_navigation_icon_where_there_is_one() = runComposeUiTest {
        var navigation by mutableStateOf(false)
        setContent {
            Screen {
                PantrixTopBar(
                    title = TITLE,
                    navigationIcon = if (navigation) NAVIGATION_ICON else null,
                    tagKey = KEY
                )
            }
        }
        assertEquals(16f, placeOfText(TITLE).left, "the title of a bar with nothing before it")
        navigation = true
        waitForIdle()
        // The bar's padding, the icon's 40, and the gap after it.
        assertEquals(BAR_PADDING, placeOf(NAVIGATION).left, "the navigation icon")
        assertEquals(BAR_PADDING + 40f + TITLE_GAP, placeOfText(TITLE).left, "the title after a navigation icon")
        val middle = placeOf(BAR).center.y
        assertEquals(middle, placeOf(NAVIGATION).center.y, "the middle of the navigation icon")
        assertEquals(middle, placeOfText(TITLE).center.y, "the middle of the title")
    }

    /**
     * Something of the app's own stands in the title's place: where a title starts, in the bar's middle, between the
     * navigation icon and the actions, in a bar as tall as one with a title, written in the title's colour.
     */
    @Test
    fun a_bar_s_title_can_be_something_of_the_app_s_own() = runComposeUiTest {
        var written = Color.Unspecified
        setContent {
            Screen {
                PantrixTopBar(
                    title = {
                        written = LocalPantrixContentColor.current
                        Slot(tag = OWN, width = 120.dp, height = 24.dp)
                    },
                    navigationIcon = NAVIGATION_ICON,
                    actions = WIDE_ACTIONS,
                    tagKey = KEY
                )
            }
        }
        val bar = placeOf(BAR)
        assertEquals(BAR_HEIGHT, bar.height, "the bar's height")
        assertEquals(BAR_PADDING + 40f + TITLE_GAP, placeOf(OWN).left, "where a title starts")
        assertEquals(bar.center.y, placeOf(OWN).center.y, "the middle of the bar")
        assertTrue(placeOf(OWN).right <= placeOf(ACTIONS).left - TITLE_GAP, "before the actions")
        assertEquals(PantrixColors.Light.textPrimary, written, "the title's colour")
    }

    @Test
    fun the_actions_stand_at_the_end_in_the_order_they_are_given_each_in_the_bar_s_middle() = runComposeUiTest {
        setContent {
            Screen {
                PantrixTopBar(
                    title = TITLE,
                    actions = {
                        Slot(tag = "first", width = 40.dp)
                        Slot(tag = "second", width = 30.dp, height = 30.dp)
                    },
                    tagKey = KEY
                )
            }
        }
        val first = placeOf("first")
        val second = placeOf("second")
        // The bar's padding after the last of them.
        assertEquals(WIDTH.value - BAR_PADDING, second.right, "the last action's end")
        assertEquals(second.left, first.right, "the first action's end")
        val middle = placeOf(BAR).center.y
        assertEquals(middle, first.center.y, "the middle of the first action")
        assertEquals(middle, second.center.y, "the middle of a lower action")
    }

    /** A title put in the middle of the bar stays there whatever stands beside it, while it fits. */
    @Test
    fun a_title_in_the_middle_stays_there_whatever_is_beside_it() = runComposeUiTest {
        var beside by mutableStateOf(Beside.Neither)
        setContent {
            Screen(CENTRED) {
                PantrixTopBar(
                    title = TITLE,
                    navigationIcon = if (beside.navigation) NAVIGATION_ICON else null,
                    actions = if (beside.actions) WIDE_ACTIONS else null,
                    tagKey = KEY
                )
            }
        }
        Beside.entries.forEach { next ->
            beside = next
            waitForIdle()
            assertEquals(WIDTH.value / 2, placeOfText(TITLE).center.x, HALF_A_PIXEL, "the title's middle, $next")
        }
    }

    /**
     * A title in the middle that is too wide to be there, and fits the room between what is beside it, moves over:
     * it is whole, as near the middle as the wider side lets it, and the same at the start as at the end.
     */
    @Test
    fun a_title_too_wide_for_the_middle_moves_over_before_it_is_cut() = runComposeUiTest {
        var atTheStart by mutableStateOf(false)
        setContent {
            Screen(CENTRED) {
                PantrixTopBar(
                    title = MIDDLING,
                    navigationIcon = if (atTheStart) WIDE_ICON else null,
                    actions = if (atTheStart) null else WIDE_ACTION,
                    tagKey = KEY
                )
            }
        }
        val written = onNodeWithText(MIDDLING, useUnmergedTree = true).textLayout()
        assertTrue(written.isWhole(), "the title is cut short")
        // 8 of the bar's padding, the 100 beside the title and 8 of the gap on the one side; the inset of 16 on the
        // other.
        val title = placeOfText(MIDDLING)
        val inTheMiddle = WIDTH.value - 2 * 116f
        val between = WIDTH.value - 116f - 16f
        assertTrue(title.width > inTheMiddle && title.width <= between, "the title is no test of this: $title")
        assertEquals(placeOf(WIDE).left - 8f, title.right, "the title's end, before what is at the bar's end")
        atTheStart = true
        waitForIdle()
        assertEquals(placeOf(WIDE).right + 8f, placeOfText(MIDDLING).left, "the title's start, after the icon")
    }

    /** A title too long for the room between what is beside it is cut short there, on one line, wherever it stands. */
    @Test
    fun a_title_too_long_for_its_room_is_cut_short_before_what_is_beside_it() = runComposeUiTest {
        onEachLook(
            content = { look ->
                Screen(look) {
                    PantrixTopBar(title = LONG, navigationIcon = NAVIGATION_ICON, actions = WIDE_ACTIONS, tagKey = KEY)
                }
            }
        ) { centred ->
            val gap = TITLE_GAP
            val written = onNodeWithText(LONG, useUnmergedTree = true).textLayout()
            assertFalse(written.isWhole(), "the title is whole, ${told(centred)}")
            assertEquals(1, written.lineCount, "the title's lines, ${told(centred)}")
            val title = placeOfText(LONG)
            val actions = placeOf(ACTIONS)
            assertEquals(actions.left - gap, title.right, "where the title ends, ${told(centred)}")
            assertEquals(placeOf(NAVIGATION).right + gap, title.left, "where the title starts, ${told(centred)}")
        }
    }

    /**
     * The title and the subtitle are set in the types they are given, and in the theme's title and footnote where
     * they are given none. A bar that is told other types, another title or another colour as it stands is drawn as it
     * is told now.
     */
    @Test
    fun the_title_and_the_subtitle_are_set_in_the_types_they_are_given() = runComposeUiTest {
        var own by mutableStateOf(false)
        var written by mutableStateOf(TITLE)
        var colors by mutableStateOf<TopBarColors?>(null)
        var theme = emptyList<TextStyle>()
        setContent {
            Screen {
                val type = PantrixTheme.typography
                theme = listOf(type.title, type.footnote, type.callout, type.caption)
                PantrixTopBar(
                    title = written,
                    subtitle = SUBTITLE,
                    titleStyle = if (own) type.callout else type.title,
                    subtitleStyle = if (own) type.caption else type.footnote,
                    colors = colors
                )
            }
        }

        fun TextStyle.set(): List<Any?> = listOf(fontSize, lineHeight, fontWeight)

        @Suppress("DestructuringDeclarationWithTooManyEntries") // The four types, by name.
            val (title, footnote, callout, caption) = theme
        assertEquals(title.set() to footnote.set(), styleOf(TITLE).set() to styleOf(SUBTITLE).set(), "no types given")
        own = true
        waitForIdle()
        assertEquals(callout.set() to caption.set(), styleOf(TITLE).set() to styleOf(SUBTITLE).set(), "given types")
        assertTrue(title.set() != callout.set() && footnote.set() != caption.set(), "the types given are the theme's")
        written = MIDDLING
        colors = TopBarColors(content = Color.Red)
        waitForIdle()
        assertEquals(callout.set(), styleOf(MIDDLING).set(), "another title, in the type the bar was given")
        assertEquals(Color.Red to Color.Red, styleOf(MIDDLING).color to styleOf(SUBTITLE).color, "another colour")
    }

    /** A subtitle is a line under the title, where the title starts, and the two are in the bar's middle together. */
    @Test
    fun a_subtitle_stands_under_the_title_where_the_title_starts() = runComposeUiTest {
        lateinit var title: TextStyle
        lateinit var subtitle: TextStyle
        setContent {
            Screen {
                title = PantrixTheme.typography.title
                subtitle = PantrixTheme.typography.footnote
                PantrixTopBar(title = TITLE, subtitle = SUBTITLE, tagKey = KEY)
            }
        }
        val above = placeOfText(TITLE)
        val below = placeOfText(SUBTITLE)
        assertEquals(above.left, below.left, "where the subtitle starts")
        assertEquals(above.bottom, below.top, "the subtitle's top")
        val bar = placeOf(BAR)
        // Two lines and the room over and under them are just what the bar's height has.
        val lines = above.height + below.height + 8f
        assertEquals(maxOf(BAR_HEIGHT, lines), bar.height, "a bar of two lines that fit its height")
        assertEquals(bar.center.y, (above.top + below.bottom) / 2, HALF_A_PIXEL, "the middle of the two lines")
        assertEquals(title.fontSize, styleOf(TITLE).fontSize, "the title's type")
        assertEquals(title.fontWeight, styleOf(TITLE).fontWeight, "the title's weight")
        assertEquals(subtitle.fontSize, styleOf(SUBTITLE).fontSize, "the subtitle's type")
    }

    /**
     * Under a title in the middle the subtitle is in the middle too. A bar too low for the two lines grows to hold
     * them, and they keep a little clear of its top and its bottom. The bar here is lower than any two lines are,
     * whatever Android's own measure of a line is.
     */
    @Test
    fun under_a_title_in_the_middle_the_subtitle_is_in_the_middle_too() = runComposeUiTest {
        setContent {
            Screen(CENTRED) {
                PantrixTopBar(title = TITLE, subtitle = SUBTITLE, style = TopBarStyle(height = LOW), tagKey = KEY)
            }
        }
        val above = placeOfText(TITLE)
        val below = placeOfText(SUBTITLE)
        assertEquals(WIDTH.value / 2, above.center.x, HALF_A_PIXEL, "the title's middle")
        assertEquals(WIDTH.value / 2, below.center.x, HALF_A_PIXEL, "the subtitle's middle")
        assertTrue(below.width < above.width, "the subtitle is the wider line: the two are in no middle of each other")
        val bar = placeOf(BAR)
        assertTrue(above.height + below.height > LOW.value, "the two lines fit the bar: this is no test of it")
        assertEquals(above.height + below.height + 8f, bar.height, "the bar's height")
        assertEquals(4f, above.top - bar.top, "the room over the title")
        assertEquals(4f, bar.bottom - below.bottom, "the room under the subtitle")
    }

    @Test
    fun a_subtitle_too_long_for_its_room_is_cut_short_on_one_line() = runComposeUiTest {
        setContent { Screen { PantrixTopBar(title = TITLE, subtitle = LONG, actions = WIDE_ACTIONS, tagKey = KEY) } }
        val written = onNodeWithText(LONG, useUnmergedTree = true).textLayout()
        assertFalse(written.isWhole(), "the subtitle is whole")
        assertEquals(1, written.lineCount, "the subtitle's lines")
        assertEquals(placeOf(ACTIONS).left - TITLE_GAP, placeOfText(LONG).right, "where the subtitle ends")
        val lines = placeOfText(TITLE).height + placeOfText(LONG).height + 8f
        assertEquals(maxOf(BAR_HEIGHT, lines), placeOf(BAR).height, "the bar's height")
    }

    /** The bar's fill runs behind the room it keeps clear, and what it holds stands inside that room. */
    @Test
    fun the_bar_keeps_its_insets_clear_and_is_taller_for_the_one_at_its_top() = runComposeUiTest {
        var navigation by mutableStateOf(true)
        setContent {
            Screen {
                PantrixTopBar(
                    title = TITLE,
                    navigationIcon = if (navigation) NAVIGATION_ICON else null,
                    actions = WIDE_ACTIONS,
                    insets = PaddingValues(start = 10.dp, top = 24.dp, end = 30.dp),
                    tagKey = KEY
                )
            }
        }
        val bar = placeOf(BAR)
        assertEquals(WIDTH.value, bar.width, "the bar's width")
        assertEquals(24f + BAR_HEIGHT, bar.height, "the bar's height")
        assertEquals(10f + BAR_PADDING, placeOf(NAVIGATION).left, "the navigation icon, after the start's inset")
        val middle = 24f + BAR_HEIGHT / 2
        assertEquals(middle, placeOf(NAVIGATION).center.y, HALF_A_PIXEL, "the middle of the navigation icon")
        assertEquals(middle, placeOfText(TITLE).center.y, HALF_A_PIXEL, "the middle of the title")
        assertEquals(WIDTH.value - 30f - BAR_PADDING, placeOf(ACTIONS).right, "the actions, before the end's inset")
        val after = 10f + BAR_PADDING + 40f + TITLE_GAP
        assertEquals(after, placeOfText(TITLE).left, "the title after the navigation icon")
        navigation = false
        waitForIdle()
        assertEquals(10f + 16f, placeOfText(TITLE).left, "the title at the bar's inset")
    }

    @Test
    fun right_to_left_the_navigation_icon_is_at_the_right_and_the_actions_at_the_left() = runComposeUiTest {
        var navigation by mutableStateOf(true)
        setContent {
            Screen(direction = LayoutDirection.Rtl) {
                PantrixTopBar(
                    title = TITLE,
                    navigationIcon = if (navigation) NAVIGATION_ICON else null,
                    actions = WIDE_ACTIONS,
                    insets = PaddingValues(start = 10.dp),
                    tagKey = KEY
                )
            }
        }
        assertEquals(WIDTH.value - 10f - BAR_PADDING, placeOf(NAVIGATION).right, "the navigation icon")
        assertEquals(BAR_PADDING, placeOf(ACTIONS).left, "the actions")
        val beside = placeOf(NAVIGATION).left - TITLE_GAP
        assertEquals(beside, placeOfText(TITLE).right, "the title beside the navigation icon")
        navigation = false
        waitForIdle()
        assertEquals(WIDTH.value - 10f - 16f, placeOfText(TITLE).right, "the title at the bar's inset")
    }

    @Test
    fun the_title_is_the_screen_s_heading_and_the_bar_is_read_as_one() = runComposeUiTest {
        setContent { Screen { PantrixTopBar(title = TITLE, subtitle = SUBTITLE, tagKey = KEY) } }
        onNodeWithText(TITLE).assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
        onNodeWithText(SUBTITLE).assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Heading))
        onNodeWithTag(BAR).assert(SemanticsMatcher.expectValue(SemanticsProperties.IsTraversalGroup, true))
    }

    /**
     * The title and the subtitle are read one after the other, as one place in the bar: TalkBack, going along the
     * row, would come to the subtitle after the actions, which stand beside the title and over it.
     */
    @Test
    fun the_subtitle_is_read_after_the_title_and_before_the_actions() = runComposeUiTest {
        setContent {
            Screen { PantrixTopBar(title = TITLE, subtitle = SUBTITLE, actions = WIDE_ACTIONS, tagKey = KEY) }
        }
        val lines = onNodeWithText(TITLE, useUnmergedTree = true).fetchSemanticsNode().parent
        assertEquals(true, lines?.config?.getOrNull(SemanticsProperties.IsTraversalGroup), "the lines' own group")
        val read = lines?.children.orEmpty().map { it.config[SemanticsProperties.Text].single().text }
        assertEquals(listOf(TITLE, SUBTITLE), read, "what the lines' group holds, in order")
    }

    /**
     * A larger type makes the bar as tall as its title needs, with a little room over it and under it, and what is
     * beside the title stays in the bar's middle. Android scales a large type less than a small one, its nonlinear
     * font scaling: the title here is set in the display's type, which the doubled font scale makes taller than the
     * bar.
     */
    @Test
    fun a_larger_type_makes_the_bar_as_tall_as_its_title_needs() = runComposeUiTest {
        setContent {
            Screen(CENTRED, fontScale = LARGE_TYPE) {
                PantrixTopBar(
                    title = TITLE,
                    titleStyle = PantrixTheme.typography.display,
                    navigationIcon = NAVIGATION_ICON,
                    actions = WIDE_ACTIONS,
                    tagKey = KEY
                )
            }
        }
        val bar = placeOf(BAR)
        val title = placeOfText(TITLE)
        assertTrue(title.height + 8f > 54f, "the title at this size fits the bar: ${title.height}")
        assertEquals(title.height + 8f, bar.height, "the bar's height")
        assertEquals(bar.center.y, title.center.y, "the middle of the title")
        // To the half pixel that a bar of an odd height leaves beside what is of an even one.
        val middle = bar.center.y
        assertEquals(middle, placeOf(NAVIGATION).center.y, HALF_A_PIXEL, "the middle of the navigation icon")
        assertEquals(middle, placeOf(ACTIONS).center.y, HALF_A_PIXEL, "the middle of the actions")
    }

    /** What is beside the title makes the bar taller too, where it is taller than the bar. */
    @Test
    fun a_bar_is_as_tall_as_the_tallest_of_what_it_holds() = runComposeUiTest {
        var tall by mutableStateOf(Beside.Navigation)
        setContent {
            Screen {
                PantrixTopBar(
                    title = TITLE,
                    navigationIcon = {
                        Slot(tag = NAVIGATION, width = 40.dp, height = if (tall.navigation) 90.dp else 40.dp)
                    },
                    actions = { Slot(tag = ACTIONS, width = 40.dp, height = if (tall.actions) 80.dp else 40.dp) },
                    tagKey = KEY
                )
            }
        }
        assertEquals(90f, placeOf(BAR).height, "a bar with a tall navigation icon")
        assertEquals(45f, placeOf(ACTIONS).center.y, "the middle of the actions beside it")
        tall = Beside.Actions
        waitForIdle()
        assertEquals(80f, placeOf(BAR).height, "a bar with tall actions")
        assertEquals(40f, placeOfText(TITLE).center.y, "the middle of the title beside them")
    }

    /**
     * Each of what the bar holds is in the middle of the bar, and not of the tallest of them: beside something of an
     * odd height the title is where it is by itself, to the pixel.
     */
    @Test
    fun the_title_is_in_the_bar_s_own_middle_beside_something_of_an_odd_height() = runComposeUiTest {
        var odd by mutableStateOf(false)
        setContent {
            Screen {
                PantrixTopBar(
                    title = TITLE,
                    navigationIcon = { Slot(tag = NAVIGATION, width = 40.dp, height = if (odd) 45.dp else 40.dp) },
                    tagKey = KEY
                )
            }
        }
        val alone = placeOfText(TITLE).top
        odd = true
        waitForIdle()
        assertEquals(alone, placeOfText(TITLE).top, "the title's top beside an icon of an odd height")
        assertEquals(BAR_HEIGHT, placeOf(BAR).height, "the bar's height")
    }

    /** A bar told to be taller, by an odd height, has what it holds in its own middle to the pixel. */
    @Test
    fun a_bar_made_taller_by_an_odd_height_keeps_what_it_holds_in_its_own_middle() = runComposeUiTest {
        setContent {
            Screen {
                PantrixTopBar(
                    title = TITLE,
                    modifier = Modifier.height(ODD),
                    navigationIcon = { Slot(tag = NAVIGATION, width = 40.dp, height = 45.dp) },
                    tagKey = KEY
                )
            }
        }
        // 101 less the icon's 45, halved and rounded down as a layout rounds it.
        assertEquals(28f, placeOf(NAVIGATION).top, "the navigation icon's top")
        assertEquals(ODD.value, placeOf(BAR).height, "the bar's height")
    }

    /**
     * Where the width has no end, in a row that scrolls sideways, the bar is as wide as what it holds: the title
     * whole, with the room its place needs beside it.
     */
    @Test
    fun in_what_scrolls_sideways_the_bar_is_as_wide_as_what_it_holds() = runComposeUiTest {
        onEachLook(
            content = { look ->
                Screen(look) {
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        PantrixTopBar(title = LONG, navigationIcon = NAVIGATION_ICON, tagKey = KEY)
                    }
                }
            }
        ) { centred ->
            val (padding, gap) = BAR_PADDING to TITLE_GAP
            val written = onNodeWithText(LONG, useUnmergedTree = true).textLayout()
            assertTrue(written.isWhole(), "the title is cut short, ${told(centred)}")
            val title = placeOfText(LONG)
            // The icon's 40 and the gap before the title; after it, what is left of the inset of 16 inside the padding.
            val before = 40f + gap
            val after = if (centred) before else 16f - padding
            assertEquals(padding + before, title.left, "where the title starts, ${told(centred)}")
            assertEquals(title.right + after + padding, placeOf(BAR).width, "the bar's width, ${told(centred)}")
        }
    }

    /**
     * A bar that is to be at least so wide is, where the width has no end, and what it holds is laid out in all of
     * that: the title at its start or in its middle, and the actions at its end.
     */
    @Test
    fun a_bar_with_a_least_width_keeps_it_where_the_width_has_no_end() = runComposeUiTest {
        onEachLook(
            content = { look ->
                Screen(look) {
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        PantrixTopBar(
                            title = TITLE,
                            modifier = Modifier.widthIn(min = LEAST),
                            actions = WIDE_ACTIONS,
                            tagKey = KEY
                        )
                    }
                }
            }
        ) { centred ->
            val padding = BAR_PADDING
            assertEquals(LEAST.value, placeOf(BAR).width, "the bar's width, ${told(centred)}")
            assertEquals(LEAST.value - padding, placeOf(ACTIONS).right, "the actions' end, ${told(centred)}")
            val title = placeOfText(TITLE)
            if (centred) {
                assertEquals(LEAST.value / 2, title.center.x, HALF_A_PIXEL, "the title's middle, ${told(centred)}")
            } else {
                assertEquals(16f, title.left, "the title's start, ${told(centred)}")
            }
        }
    }

    /** A bar that is told to be taller than what it holds keeps what it holds in its middle. */
    @Test
    fun a_bar_made_taller_by_its_modifier_keeps_what_it_holds_in_its_middle() = runComposeUiTest {
        setContent {
            Screen {
                PantrixTopBar(
                    title = TITLE,
                    modifier = Modifier.height(TALL),
                    navigationIcon = NAVIGATION_ICON,
                    actions = WIDE_ACTIONS,
                    tagKey = KEY
                )
            }
        }
        assertEquals(TALL.value, placeOf(BAR).height, "the bar's height")
        listOf(placeOf(NAVIGATION), placeOfText(TITLE), placeOf(ACTIONS)).forEach { part ->
            assertEquals(TALL.value / 2, part.center.y, "the middle of what the bar holds, at $part")
        }
    }

    /** A bar with no room between what is beside its title gives the title none, and is as wide as it is told. */
    @Test
    fun a_bar_too_narrow_for_what_is_beside_its_title_gives_the_title_no_room() = runComposeUiTest {
        onEachLook(
            content = { look ->
                Screen(look, width = NARROW) {
                    PantrixTopBar(title = TITLE, navigationIcon = NAVIGATION_ICON, actions = WIDE_ACTIONS, tagKey = KEY)
                }
            }
        ) { centred ->
            assertEquals(NARROW.value, placeOf(BAR).width, "the bar's width, ${told(centred)}")
            assertEquals(0f, placeOfText(TITLE).width, "the title's room, ${told(centred)}")
        }
    }

    /** A bar's own style changes what it sets, and leaves the rest the theme's. */
    @Test
    fun a_bar_s_own_style_changes_only_what_it_sets() = runComposeUiTest {
        var style by mutableStateOf(TopBarStyle(height = 80.dp))
        setContent {
            Screen { PantrixTopBar(title = TITLE, navigationIcon = NAVIGATION_ICON, style = style, tagKey = KEY) }
        }
        assertEquals(80f, placeOf(BAR).height, "a bar with a height of its own")
        assertEquals(BAR_PADDING + 40f + TITLE_GAP, placeOfText(TITLE).left, "its title, where the theme has it")
        style = TopBarStyle(titleGap = 20.dp)
        waitForIdle()
        assertEquals(BAR_HEIGHT, placeOf(BAR).height, "a bar with a gap of its own")
        assertEquals(BAR_PADDING + 40f + 20f, placeOfText(TITLE).left, "its title")
        style = TopBarStyle(horizontalPadding = 12.dp)
        waitForIdle()
        assertEquals(12f, placeOf(NAVIGATION).left, "the navigation icon of a bar with a padding of its own")
        style = TopBarStyle(titleAlignment = TopBarTitleAlignment.Center)
        waitForIdle()
        assertEquals(WIDTH.value / 2, placeOfText(TITLE).center.x, HALF_A_PIXEL, "a title put in the middle")
    }

    /** The inset is from the bar's edge. A title is never nearer an edge than the bar's padding all the same. */
    @Test
    fun the_title_s_inset_is_from_the_bar_s_edge_and_never_inside_the_bar_s_padding() = runComposeUiTest {
        var style by mutableStateOf(TopBarStyle(horizontalPadding = 12.dp, titleInset = 30.dp))
        setContent { Screen { PantrixTopBar(title = LONG, style = style, tagKey = KEY) } }
        assertEquals(30f, placeOfText(LONG).left, "the title's start")
        assertEquals(WIDTH.value - 30f, placeOfText(LONG).right, "the title's end")
        style = TopBarStyle(horizontalPadding = 20.dp, titleInset = 6.dp)
        waitForIdle()
        assertEquals(20f, placeOfText(LONG).left, "the start of a title whose inset is under the padding")
        assertEquals(WIDTH.value - 20f, placeOfText(LONG).right, "its end")
    }

    @Test
    fun the_back_button_is_named_in_the_theme_s_language() = runComposeUiTest {
        var locale by mutableStateOf(PantrixLocale.English)
        setContent { Screen(locale = locale) { PantrixBackButton(onClick = {}, tagKey = "back") } }
        onNodeWithTag(BACK).assert(hasContentDescription("Back"))
        locale = PantrixLocale.Turkish
        waitForIdle()
        onNodeWithTag(BACK).assert(hasContentDescription("Geri"))
    }

    /** It is an icon button: tagged as one, and a press is reported as one's, once. */
    @Test
    fun the_back_button_goes_back_at_a_press_and_reports_an_icon_button_s_click() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        var went = 0
        setContent {
            TestTheme(analytics = analytics) {
                PantrixTopBar(
                    title = TITLE,
                    navigationIcon = { PantrixBackButton(onClick = { went++ }, tagKey = "back") },
                    tagKey = KEY
                )
            }
        }
        onNodeWithTag(BACK).assertHasClickAction().assertIsEnabled().performClick()
        assertEquals(1, went, "the times it went back")
        val told = analytics.events.map { Triple(it.component, it.action, it.testTag) }
        assertEquals(listOf(Triple("IconButton", "click", BACK)), told)
    }

    @Test
    fun a_back_button_that_cannot_be_pressed_goes_nowhere() = runComposeUiTest {
        var went = 0
        setContent { Screen { PantrixBackButton(onClick = { went++ }, enabled = false, tagKey = "back") } }
        onNodeWithTag(BACK).assertIsNotEnabled().performClick()
        assertEquals(0, went, "the times it went back")
    }

    @Test
    fun a_back_button_stands_where_its_modifier_puts_it() = runComposeUiTest {
        var moved by mutableStateOf(false)
        setContent {
            Screen {
                PantrixBackButton(
                    onClick = {},
                    modifier = if (moved) Modifier.padding(start = 30.dp) else Modifier,
                    tagKey = "back"
                )
            }
        }
        val before = placeOf(BACK)
        moved = true
        waitForIdle()
        assertEquals(before.left + 30f, placeOf(BACK).left, "the button after its modifier's padding")
    }

    /** Android's arrow, and a chevron where the theme's style asks for one: each drawn as an icon button draws it. */
    @Test
    fun the_back_button_draws_the_style_s_icon() = runComposeUiTest {
        onEachLook(
            content = { look ->
                TestTheme {
                    Looking(look) {
                        Row {
                            PantrixBackButton(onClick = {}, tagKey = "back")
                            References()
                        }
                    }
                }
            }
        ) { centred ->
            val (icon, other) = if (centred) CHEVRON to ARROW else ARROW to CHEVRON
            val drawn = drawnAs(BACK)
            assertSamePixels(drawnAs(icon), drawn, "the back button, ${told(centred)}")
            assertTrue(drawn.differsFrom(drawnAs(other)), "the back button is the other icon too, ${told(centred)}")
        }
    }

    /**
     * In a bar's navigation icon the button takes the style that bar was given, over the theme's. By itself it has
     * the theme's alone.
     */
    @Test
    fun a_back_button_draws_the_icon_of_the_style_its_bar_was_given() = runComposeUiTest {
        val chevron = TopBarStyle(backIcon = BackButtonIcon.Chevron)
        setContent {
            TestTheme {
                // On the bars' own ground, so that a button in a bar and one beside it are drawn on the same.
                Column(modifier = Modifier.background(PantrixTheme.colors.surface)) {
                    PantrixTopBar(
                        title = TITLE,
                        navigationIcon = { PantrixBackButton(onClick = {}, tagKey = "styled") },
                        style = chevron
                    )
                    PantrixTopBar(
                        title = TITLE,
                        navigationIcon = { PantrixBackButton(onClick = {}, tagKey = "plain") },
                        style = TopBarStyle(height = 80.dp)
                    )
                    PantrixTopBar(title = TITLE, style = chevron)
                    PantrixBackButton(onClick = {}, tagKey = "after")
                    ProvidePantrixStyles(pantrixStyles(TopBarStyle.override(chevron))) {
                        PantrixBackButton(onClick = {}, tagKey = "themed")
                        PantrixTopBar(
                            title = TITLE,
                            navigationIcon = { PantrixBackButton(onClick = {}, tagKey = "over") },
                            style = TopBarStyle(backIcon = BackButtonIcon.Arrow)
                        )
                    }
                    Row { References() }
                }
            }
        }
        assertSamePixels(drawnAs(CHEVRON), drawnAs("IconButton_styled"), "in a bar that was given a chevron")
        assertSamePixels(drawnAs(ARROW), drawnAs("IconButton_plain"), "in a bar whose style says no icon")
        assertSamePixels(drawnAs(ARROW), drawnAs("IconButton_after"), "after a bar that was given a chevron")
        assertSamePixels(drawnAs(CHEVRON), drawnAs("IconButton_themed"), "in a theme that has a chevron")
        assertSamePixels(drawnAs(ARROW), drawnAs("IconButton_over"), "in a bar given an arrow over the theme's")
    }

    /** Back is towards the start: left where a language is read from the left, and right where it is not. */
    @Test
    fun right_to_left_the_back_button_points_the_other_way() = runComposeUiTest {
        setContent {
            TestTheme {
                Row {
                    PantrixBackButton(onClick = {}, tagKey = "ltr")
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        PantrixBackButton(onClick = {}, tagKey = "rtl")
                    }
                }
            }
        }
        val ltr = drawnAs("IconButton_ltr")
        val rtl = drawnAs("IconButton_rtl")
        // The arrow's head is where it points: more of the icon is drawn on that side of the button.
        assertTrue(ltr.inkOnTheLeft() > ltr.inkOnTheRight(), "left to right, the arrow's head is not at the left")
        assertTrue(rtl.inkOnTheRight() > rtl.inkOnTheLeft(), "right to left, the arrow's head is not at the right")
    }

    private fun ComposeUiTest.placeOf(tag: String): Rect =
        onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().place()

    private fun ComposeUiTest.placeOfText(text: String): Rect =
        onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().place()

    private fun ComposeUiTest.styleOf(text: String): TextStyle =
        onNodeWithText(text, useUnmergedTree = true).textLayout().layoutInput.style
}

/** What can stand beside a bar's title. */
private enum class Beside(
    val navigation: Boolean,
    val actions: Boolean
) {
    Neither(navigation = false, actions = false),
    Navigation(navigation = true, actions = false),
    Actions(navigation = false, actions = true),
    Both(navigation = true, actions = true)
}

/**
 * A screen [width] wide for a bar to stand in, at a pixel to a dp, so that a place in pixels is the place in dp.
 */
@Composable
private fun Screen(
    look: TopBarStyle? = null,
    width: Dp = WIDTH,
    direction: LayoutDirection = LayoutDirection.Ltr,
    fontScale: Float = 1f,
    locale: PantrixLocale = PantrixLocale.English,
    content: @Composable () -> Unit
) {
    TestTheme(locale = locale) {
        Looking(look) {
            CompositionLocalProvider(
                LocalDensity provides Density(density = 1f, fontScale = fontScale),
                LocalLayoutDirection provides direction
            ) {
                Box(modifier = Modifier.width(width)) { content() }
            }
        }
    }
}

/** [content] under the theme's top bar style, or under [look] over it where one is given. */
@Composable
private fun Looking(
    look: TopBarStyle?,
    content: @Composable () -> Unit
) {
    if (look == null) content() else ProvidePantrixStyles(pantrixStyles(TopBarStyle.override(look)), content)
}

/**
 * Runs [check] on what [content] draws as the theme's top bar style has it, and again with its title in the middle
 * and its back button a chevron: the other way a brand may have its bars.
 */
@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.onEachLook(
    content: @Composable (TopBarStyle?) -> Unit,
    check: (centred: Boolean) -> Unit
) {
    var look by mutableStateOf<TopBarStyle?>(null)
    setContent { content(look) }
    check(false)
    look = CENTRED
    waitForIdle()
    check(true)
}

/** Which look a check ran in, for its message. */
private fun told(centred: Boolean): String = if (centred) "the title in the middle" else "the title at the start"

/** A bar's look with its title in the middle and its back button a chevron. */
private val CENTRED = TopBarStyle(titleAlignment = TopBarTitleAlignment.Center, backIcon = BackButtonIcon.Chevron)

/** Something of a known size in a slot, found by its [tag]: as tall as an icon button unless it is told. */
@Composable
private fun Slot(
    tag: String,
    width: Dp,
    height: Dp = 40.dp
) {
    Box(modifier = Modifier.testTag(tag).width(width).height(height))
}

/** The two icons a back button can draw, each as an icon button draws it. */
@Composable
private fun References() {
    Reference(icon = PantrixIcons.ArrowBack, key = "arrow")
    Reference(icon = PantrixIcons.ChevronBack, key = "chevron")
}

@Composable
private fun Reference(
    icon: ImageVector,
    key: String
) {
    PantrixIconButton(imageVector = icon, contentDescription = "Back", onClick = {}, tagKey = key)
}

/** Where the node is in the root and how large, whatever of it shows: a bar wider than the window is not cut. */
private fun SemanticsNode.place(): Rect = Rect(positionInRoot, size.toSize())

/**
 * Whether the text is written whole: as wide as its words need, and not cut to a narrower room. A layout's own word
 * on its overflow is no help here, since it compares the text with the room it was offered.
 */
private fun TextLayoutResult.isWhole(): Boolean = multiParagraph.maxIntrinsicWidth <= size.width

/** Whether the two are drawn differently anywhere. */
private fun PixelMap.differsFrom(other: PixelMap): Boolean = width != other.width ||
    height != other.height ||
    (0 until height).any { y -> (0 until width).any { x -> !this[x, y].isCloseTo(other[x, y]) } }

/** How many pixels of the left half are not what the corner is: how much of an icon is drawn there. */
private fun PixelMap.inkOnTheLeft(): Int = ink(0 until width / 2)

private fun PixelMap.inkOnTheRight(): Int = ink(width - width / 2 until width)

private fun PixelMap.ink(columns: IntRange): Int =
    (0 until height).sumOf { y -> columns.count { x -> !this[x, y].isCloseTo(this[0, 0]) } }

private val NAVIGATION_ICON: @Composable () -> Unit = { Slot(tag = NAVIGATION, width = 40.dp) }
private val WIDE_ACTIONS: @Composable RowScope.() -> Unit = { Slot(tag = ACTIONS, width = 100.dp) }

/** The one wide thing beside a title in the middle, before it or after it. */
private val WIDE_ICON: @Composable () -> Unit = { Slot(tag = WIDE, width = 100.dp) }
private val WIDE_ACTION: @Composable RowScope.() -> Unit = { Slot(tag = WIDE, width = 100.dp) }

private const val KEY = "inbox"
private const val BAR = "TopBar_inbox"
private const val BACK = "IconButton_back"
private const val ARROW = "IconButton_arrow"
private const val CHEVRON = "IconButton_chevron"
private const val NAVIGATION = "navigation"
private const val ACTIONS = "actions"
private const val TITLE = "Inbox"
private const val SUBTITLE = "3 unread"
private const val MIDDLING = "Conversation"
private const val WIDE = "wide"
private const val OWN = "own"
private const val LONG = "The reports of the third quarter, as they were sent to the board in the spring"

/** The screen's width, which no test window is narrower than. */
private val WIDTH = 320.dp
private val NARROW = 100.dp
private val LEAST = 900.dp
private val TALL = 100.dp
private val ODD = 101.dp
private val LOW = 20.dp
private const val LARGE_TYPE = 2f

/**
 * Android's preset: the bar's height, the room at its edges and the gap beside its title.
 */
private const val BAR_HEIGHT = 54f
private const val BAR_PADDING = 8f
private const val TITLE_GAP = 8f
private const val HALF_A_PIXEL = 0.5f
