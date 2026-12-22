package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertLeftPositionInRootIsEqualTo
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.elements.badge.BadgeColors
import com.pantrixui.android.components.elements.badge.BadgeTone
import com.pantrixui.android.components.navigation.common.NavigationBadge
import com.pantrixui.android.components.navigation.common.NavigationIndicator
import com.pantrixui.android.components.navigation.common.NavigationItem
import com.pantrixui.android.components.navigation.common.requireOneKeyEach
import com.pantrixui.android.components.navigation.navigationbar.NavigationBarStyle
import com.pantrixui.android.components.navigation.navigationbar.PantrixNavigationBar
import com.pantrixui.android.foundation.a11y.PantrixPlatform
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.typography.PantrixTypography
import com.pantrixui.android.testing.RecordingAnalytics
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A navigation bar: which destination the app is at and what a press reports, what TalkBack is told, how the
 * destinations share the bar and what is in one, where a badge is, and the room the bar keeps clear.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class NavigationBarTest {
    @Test
    fun a_destination_is_a_tab_and_the_one_the_app_is_at_is_selected() = runComposeUiTest {
        setContent { TestTheme { Bar(selected = "inbox") } }
        MAIL.forEach { item ->
            onNodeWithTag(item(item.key)).assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))
        }
        onNodeWithTag(item("inbox")).assertIsSelected()
        onNodeWithTag(item("starred")).assertIsNotSelected()
        onNodeWithTag(item("profile")).assertIsNotSelected()
        // The bar is one group of things to choose among, read in its own order.
        onNodeWithTag(BAR)
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.SelectableGroup))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.IsTraversalGroup, true))
    }

    /**
     * A press is reported with the destination's key, and never its label. A press on the destination the app is at
     * is reported too, and says so: an app takes that destination back to its top.
     */
    @Test
    fun a_press_reports_the_destination_s_key_and_the_current_one_s_too() = runComposeUiTest {
        val pressed = mutableListOf<String>()
        val analytics = RecordingAnalytics()
        setContent {
            TestTheme(analytics = analytics) {
                TestScope("Mail") { Bar(selected = "inbox", onSelect = { pressed += it }) }
            }
        }
        onNodeWithTag("Mail.$BAR.Item_profile").performClick()
        onNodeWithTag("Mail.$BAR.Item_inbox").performClick()
        assertEquals(listOf("profile", "inbox"), pressed)
        val reported = listOf("profile" to "false", "inbox" to "true").map { (key, again) ->
            PantrixUiEvent(
                component = "NavigationBar",
                action = "select",
                testTag = "Mail.$BAR",
                screen = "Mail",
                props = mapOf("destination" to key, "reselected" to again)
            )
        }
        assertEquals(reported, analytics.events)
    }

    /** What the caller asks for can change under a bar that stays as it is: a press calls what is asked for now. */
    @Test
    fun a_press_calls_what_the_caller_asks_for_now() = runComposeUiTest {
        val asked = mutableListOf<String>()
        var later by mutableStateOf(false)
        setContent {
            val first: (String) -> Unit = { asked += "first $it" }
            val second: (String) -> Unit = { asked += "second $it" }
            TestTheme { Bar(onSelect = if (later) second else first) }
        }
        onNodeWithTag(item("starred")).performClick()
        later = true
        waitForIdle()
        onNodeWithTag(item("starred")).performClick()
        assertEquals(listOf("first starred", "second starred"), asked)
    }

    /**
     * A press is drawn in the pill's room, in the colour of the destination's icon, and not across the destination:
     * the corners of a destination under a finger are the bar's own fill.
     */
    @Test
    fun a_press_is_drawn_in_the_pill_s_room_and_not_across_the_destination() = runComposeUiTest {
        setContent { TestTheme(colors = TOLD_APART) { Bar(selected = "inbox") } }
        val resting = onNodeWithTag(item("starred")).captureToImage().toPixelMap()
        val label = onNodeWithText("Starred", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val destination = onNodeWithTag(item("starred")).fetchSemanticsNode().boundsInRoot
        val gap = with(density) { ANDROID.labelGap.roundToPx() }
        val pill = with(density) { ANDROID.indicatorHeight.roundToPx() }
        val beside = with(density) { (ANDROID.indicatorWidth / 2 - 6.dp).roundToPx() }
        val inTheRoom = (label.top - destination.top).toInt() - gap - pill / 2
        assertEquals(TOLD_APART.surface, resting[resting.width / 2 - beside, inTheRoom], "the pill's room at rest")
        onNodeWithTag(item("starred")).performTouchInput { down(center) }
        waitForIdle()
        val under = onNodeWithTag(item("starred")).captureToImage().toPixelMap()
        val pressed = TOLD_APART.textSecondary.copy(alpha = PRESS_ALPHA).compositeOver(TOLD_APART.surface)
        assertClose(pressed, under[under.width / 2 - beside, inTheRoom], "the pill's room under a finger")
        assertEquals(TOLD_APART.surface, under[2, 2], "a corner of the destination under a finger")
        assertEquals(TOLD_APART.surface, under[under.width - 3, under.height - 3], "its far corner")
        onNodeWithTag(item("starred")).performTouchInput { up() }
        // On the current destination's pill the press is in its icon's colour, and not in its label's.
        val primary = TOLD_APART.primary
        onNodeWithTag(item("inbox")).performTouchInput { down(center) }
        waitForIdle()
        val current = onNodeWithTag(item("inbox")).captureToImage().toPixelMap()
        val onThePill = primary.onContainer.copy(alpha = PRESS_ALPHA).compositeOver(primary.container)
        val inTheLabels = TOLD_APART.textPrimary.copy(alpha = PRESS_ALPHA).compositeOver(primary.container)
        assertFalse(onThePill.isCloseTo(inTheLabels), "the two tints are one colour: nothing is told")
        assertClose(onThePill, current[current.width / 2 - beside, inTheRoom], "the pill under a finger")
        onNodeWithTag(item("inbox")).performTouchInput { up() }
    }

    /**
     * With the underline, the current destination has no pill and a line of the style's size under its label, in its
     * label's colour; the others keep the line's room and draw none, so that the labels stand in one line.
     */
    @Test
    fun the_underline_marks_the_current_destination_under_its_label() = runComposeUiTest {
        setContent {
            TestTheme(colors = TOLD_APART) {
                Bar(
                    selected = "inbox",
                    style = NavigationBarStyle(
                        indicator = NavigationIndicator.Underline,
                        underlineWidth = 34.dp,
                        underlineThickness = 4.dp
                    )
                )
            }
        }
        val current = onNodeWithTag(item("inbox")).captureToImage().toPixelMap()
        val label = boundsOf("Inbox")
        val top = onNodeWithTag(item("inbox")).getUnclippedBoundsInRoot().top
        val under = with(density) { (label.bottom - top).roundToPx() }
        val below = IntRect(0, under, current.width, current.height)
        val line = assertNotNull(current.boundsOf(TOLD_APART.primary.color, within = below), "no line under the label")
        // As wide as the style says, its round ends drawn softer than the line's middle.
        val (wide, thick) = with(density) { 34.dp.roundToPx() to 4.dp.roundToPx() }
        assertTrue(line.width in wide - thick..wide && line.height == thick, "the line covers $line")
        // The pill's room beside the icon is the bar's own fill: no pill is drawn there.
        val (gap, pill) = with(density) { ANDROID.labelGap.roundToPx() to ANDROID.indicatorHeight.roundToPx() }
        val beside = with(density) { (ANDROID.indicatorWidth / 2 - 6.dp).roundToPx() }
        val inTheRoom = with(density) { (label.top - top).roundToPx() } - gap - pill / 2
        assertEquals(TOLD_APART.surface, current[current.width / 2 - beside, inTheRoom], "a pill behind the icon")
        val other = onNodeWithTag(item("starred")).captureToImage().toPixelMap()
        assertNull(other.boundsOf(TOLD_APART.primary.color), "a line under a destination that is not the current one")
        assertEquals(boundsOf("Inbox").top, boundsOf("Starred").top, "the labels in one line")
    }

    @Test
    fun a_destination_that_cannot_be_pressed_reports_nothing() = runComposeUiTest {
        val pressed = mutableListOf<String>()
        val analytics = RecordingAnalytics()
        val closed = MAIL.take(2) + NavigationItem("profile", "Profile", PantrixIcons.Person, enabled = false)
        setContent {
            TestTheme(analytics = analytics) { Bar(items = closed, onSelect = { pressed += it }) }
        }
        onNodeWithTag(item("profile")).assertIsNotEnabled().performClick().assertIsNotSelected()
        assertTrue(
            pressed.isEmpty() && analytics.events.isEmpty(),
            "a disabled destination reported $pressed and ${analytics.events}"
        )
    }

    /** A screen that belongs to no destination, a detail or a search, has none of them marked. */
    @Test
    fun the_app_can_be_at_none_of_the_destinations() = runComposeUiTest {
        var selected by mutableStateOf<String?>(null)
        setContent { TestTheme { Bar(selected = selected) } }
        MAIL.forEach { item -> onNodeWithTag(item(item.key)).assertIsNotSelected() }
        selected = "elsewhere"
        waitForIdle()
        MAIL.forEach { item -> onNodeWithTag(item(item.key)).assertIsNotSelected() }
        selected = "starred"
        waitForIdle()
        onNodeWithTag(item("starred")).assertIsSelected()
    }

    @Test
    fun two_destinations_cannot_share_a_key() {
        val twice = MAIL + NavigationItem(key = "inbox", label = "Archive", icon = PantrixIcons.Folder)
        val refused = assertFailsWith<IllegalArgumentException> { requireOneKeyEach(twice) }
        assertTrue("inbox" in refused.message.orEmpty(), "the refusal names the key: ${refused.message}")
        requireOneKeyEach(MAIL)
        requireOneKeyEach(emptyList())
    }

    /** A destination is named inside its bar by its key, or by a tag key of its own, and by itself in a bar of none. */
    @Test
    fun a_destination_is_named_by_its_key_inside_its_bar() = runComposeUiTest {
        val named = MAIL.take(2) + NavigationItem("profile", "Profile", PantrixIcons.Person, tagKey = "me")
        setContent {
            TestTheme {
                Column {
                    Bar(items = named)
                    Box(Modifier.width(WIDTH)) { PantrixNavigationBar(items = MAIL, selected = null, onSelect = {}) }
                }
            }
        }
        onNodeWithTag(BAR).assertExists()
        onNodeWithTag("$BAR.Item_inbox").assertExists()
        onNodeWithTag("$BAR.Item_me").assertExists()
        onNodeWithTag("$BAR.Item_profile").assertDoesNotExist()
        onNodeWithTag("Item_profile").assertExists()
    }

    @Test
    fun the_destinations_share_the_bar_s_width_and_are_as_tall_as_the_bar() = runComposeUiTest {
        setContent { TestTheme { Bar() } }
        onNodeWithTag(BAR).assertWidthIsEqualTo(WIDTH).assertHeightIsEqualTo(ANDROID.height)
        MAIL.forEachIndexed { index, item ->
            onNodeWithTag(item(item.key))
                .assertWidthIsEqualTo(WIDTH / MAIL.size)
                .assertHeightIsEqualTo(ANDROID.height)
                .assertLeftPositionInRootIsEqualTo(WIDTH / MAIL.size * index)
        }
    }

    /** The bar is as tall as its preset, and its style can say another height. */
    @Test
    fun the_bar_is_as_tall_as_its_style() = runComposeUiTest {
        var style by mutableStateOf<NavigationBarStyle?>(null)
        setContent { TestTheme { Bar(style = style) } }
        onNodeWithTag(BAR).assertHeightIsEqualTo(NavigationBarStyle.preset.height)
        style = NavigationBarStyle(height = 72.dp)
        waitForIdle()
        onNodeWithTag(BAR).assertHeightIsEqualTo(72.dp)
        onNodeWithTag(item("inbox")).assertHeightIsEqualTo(72.dp)
    }

    /**
     * A style, or a density, can make the bar lower than a finger needs: a destination stays as tall as that, and as
     * tall as what it holds where that is taller still.
     */
    @Test
    fun a_destination_is_never_lower_than_the_platform_s_touch_target() = runComposeUiTest {
        val finger = PantrixPlatform().minTouchTarget
        var style by mutableStateOf(NavigationBarStyle(height = 24.dp, indicatorHeight = 20.dp, labelGap = 0.dp))
        setContent { TestTheme { Bar(style = style) } }
        assertTrue(finger > 24.dp, "the touch target is no taller than the style: nothing is told")
        onNodeWithTag(item("inbox")).assertHeightIsEqualTo(finger)
        onNodeWithTag(BAR).assertHeightIsEqualTo(finger)
        // A tall pill, the gap and a label are taller than a finger's room: the bar holds them whole.
        style = NavigationBarStyle(height = 24.dp, indicatorHeight = TALL_PILL)
        waitForIdle()
        val holds = TALL_PILL + ANDROID.labelGap + boundsOf("Inbox").height
        assertTrue(holds > finger, "what a destination holds is no taller than a finger's room: nothing is told")
        assertNear(holds, bounds(item("inbox")).height, "a destination that holds more than the bar is tall")
    }

    /**
     * The bar's fill runs behind the room it is told to keep clear, along the bottom and at its sides, and its
     * destinations share what is left: a scaffold's bottom bar is drawn behind the system's own.
     */
    @Test
    fun the_bar_keeps_its_insets_clear_and_fills_behind_them() = runComposeUiTest {
        val insets = PaddingValues(start = 12.dp, end = 24.dp, bottom = 34.dp)
        setContent {
            TestTheme {
                Box(Modifier.testTag("page").background(COLOR_PAGE).padding(top = 10.dp)) { Bar(insets = insets) }
            }
        }
        val bar = bounds(BAR)
        assertEquals(WIDTH, bar.width)
        assertEquals(ANDROID.height + 34.dp, bar.height, "the bar with the room under it")
        val each = (WIDTH - 36.dp) / MAIL.size
        MAIL.forEachIndexed { index, item ->
            val destination = bounds(item(item.key))
            assertNear(12.dp + each * index, destination.left, "where ${item.key} begins")
            assertNear(each, destination.width, "how wide ${item.key} is")
            assertNear(bar.top + ANDROID.height, destination.bottom, "where ${item.key} ends, over the room")
        }
        val drawn = onNodeWithTag(BAR).captureToImage().toPixelMap()
        val fill = LIGHT_THEME.surface
        assertEquals(fill, drawn[2, drawn.height - 2], "the fill behind the room under the destinations")
        assertEquals(fill, drawn[drawn.width - 2, drawn.height / 2], "the fill behind the room at the end")
    }

    /**
     * The icon stands in the pill's room over the label, the style's gap between them, and the two are in the middle
     * of the destination, across and down.
     */
    @Test
    fun the_icon_stands_over_the_label_in_the_middle_of_the_destination() = runComposeUiTest {
        setContent { TestTheme { Bar() } }
        val destination = bounds(item("inbox"))
        val label = boundsOf("Inbox")
        val stack = ANDROID.indicatorHeight + ANDROID.labelGap + label.height
        val top = destination.top + (destination.height - stack) / 2
        assertNear(top + ANDROID.indicatorHeight + ANDROID.labelGap, label.top, "the label under the pill's room")
        assertNear(destination.left + destination.width / 2, label.left + label.width / 2, "the label's middle")
        // The badge's top is the icon's, which is in the middle of the pill's room.
        val badge = onNodeWithContentDescription("3 unread", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val iconTop = top + (ANDROID.indicatorHeight - ANDROID.iconSize.onOwnScale) / 2
        val iconEnd = destination.left + destination.width / 2 + ANDROID.iconSize.onOwnScale / 2
        assertNear(iconTop, badge.top, "the badge's top, level with the icon's")
        assertNear(iconEnd, badge.left + badge.width / 2, "the badge's middle, on the icon's far edge")
        assertTrue(badge.top >= destination.top, "the badge is over the bar's top edge")
    }

    @Test
    fun right_to_left_the_first_destination_is_at_the_right_and_a_badge_at_its_icon_s_left() = runComposeUiTest {
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { Bar() }
            }
        }
        val each = WIDTH / MAIL.size
        MAIL.forEachIndexed { index, item ->
            assertNear(WIDTH - each * (index + 1), bounds(item(item.key)).left, "where ${item.key} begins")
        }
        val destination = bounds(item("inbox"))
        val badge = onNodeWithContentDescription("3 unread", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val iconStart = destination.left + destination.width / 2 - ANDROID.iconSize.onOwnScale / 2
        assertNear(iconStart, badge.left + badge.width / 2, "the badge's middle, on the icon's left edge")
    }

    /** A label too long for its share of the bar is cut on its one line, and stays inside its destination. */
    @Test
    fun a_label_too_long_for_its_destination_is_cut_on_one_line() = runComposeUiTest {
        val long = "Everything that was starred this year"
        val items = listOf(NavigationItem("starred", long, PantrixIcons.Star)) + MAIL.drop(1)
        setContent { TestTheme { Bar(items = items) } }
        val destination = bounds(item("starred"))
        val label = boundsOf(long)
        val layout = onNodeWithText(long, useUnmergedTree = true).textLayout()
        assertEquals(1, layout.lineCount, "the lines of a long label")
        // A little clear of its destination's sides: two long labels side by side do not run into one another.
        assertNear(destination.left + LABEL_ROOM, label.left, "where a long label begins")
        assertNear(destination.right - LABEL_ROOM, label.right, "where a long label ends")
        onNodeWithTag(item("starred")).assertHeightIsEqualTo(ANDROID.height)
    }

    /** The labels are the theme's footnote unless the bar is given another type, and are drawn as it is told now. */
    @Test
    fun the_labels_are_set_in_the_footnote_type_unless_another_is_given() = runComposeUiTest {
        var given by mutableStateOf<TextStyle?>(null)
        lateinit var type: PantrixTypography
        setContent {
            TestTheme {
                type = PantrixTheme.typography
                Box(Modifier.width(WIDTH)) {
                    PantrixNavigationBar(
                        items = MAIL,
                        selected = "inbox",
                        onSelect = {},
                        labelStyle = given ?: PantrixTheme.typography.footnote,
                        tagKey = KEY
                    )
                }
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

    /**
     * A destination is one thing to TalkBack, and says its label and then what its badge says. The badge is drawn on
     * the icon, over the label, and TalkBack, which goes by where things are, would say it first: the destination says
     * the two itself, once, and what is in it says nothing more.
     */
    @Test
    fun a_destination_says_its_label_and_then_what_its_badge_says() = runComposeUiTest {
        setContent { TestTheme { Bar() } }
        onNodeWithTag(item("inbox"))
            .assertContentDescriptionEquals("Inbox, 3 unread")
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Text))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))
            .assertIsSelected()
        // The badge is a count, and the count the destination was given.
        val badge = onNodeWithContentDescription("3 unread", useUnmergedTree = true).fetchSemanticsNode()
        assertEquals(listOf("3"), badge.config.getOrNull(SemanticsProperties.Text)?.map { it.text })
    }

    /**
     * A destination whose count runs into the hundreds says how many where its badge is told to write them, as a
     * badge by itself does, and caps the count at `99+` where it is not.
     */
    @Test
    fun a_destination_s_badge_writes_its_count_up_to_its_max_count_and_99_unless_told() = runComposeUiTest {
        val jobs = NavigationBadge("186 jobs", count = 186, maxCount = 999)
        val logs = NavigationBadge("1200 logs", count = 1200, maxCount = 999)
        val items = listOf(
            NavigationItem("jobs", "Jobs", PantrixIcons.Inbox, badge = jobs),
            NavigationItem("mail", "Mail", PantrixIcons.Inbox, badge = NavigationBadge("186 mails", count = 186)),
            NavigationItem("logs", "Logs", PantrixIcons.Folder, badge = logs)
        )
        setContent { TestTheme { Bar(items, selected = "jobs") } }
        mapOf("186 jobs" to "186", "186 mails" to "99+", "1200 logs" to "999+").forEach { (said, written) ->
            val badge = onNodeWithContentDescription(said, useUnmergedTree = true).fetchSemanticsNode()
            assertEquals(listOf(written), badge.config.getOrNull(SemanticsProperties.Text)?.map { it.text }, said)
        }
    }

    /**
     * A compact badge writes its destination's count short by the thousand, and a count past what an Int holds is
     * written too; a screen reader still hears what the badge says.
     */
    @Test
    fun a_destination_s_compact_badge_writes_its_count_short() = runComposeUiTest {
        val jobs = NavigationBadge("jobs", 884_400, compact = true)
        val logs = NavigationBadge("logs", 3_200_000_000L, compact = true)
        val few = NavigationBadge("few", 999, maxCount = 9, compact = true)
        val items = listOf(
            NavigationItem("jobs", "Jobs", PantrixIcons.Inbox, badge = jobs),
            NavigationItem("logs", "Logs", PantrixIcons.Folder, badge = logs),
            NavigationItem("few", "Few", PantrixIcons.Inbox, badge = few)
        )
        setContent { TestTheme { Bar(items, selected = "jobs") } }
        mapOf("jobs" to "884.4K", "logs" to "3.2B", "few" to "999").forEach { (said, written) ->
            val badge = onNodeWithContentDescription(said, useUnmergedTree = true).fetchSemanticsNode()
            assertEquals(listOf(written), badge.config.getOrNull(SemanticsProperties.Text)?.map { it.text }, said)
        }
    }

    @Test
    fun a_destination_s_badge_takes_only_a_positive_max_count() {
        assertFailsWith<IllegalArgumentException> { NavigationBadge("3 unread", count = 3, maxCount = 0) }
        assertFailsWith<IllegalArgumentException> { NavigationBadge("3 unread", count = 3, maxCount = -1) }
        assertFailsWith<IllegalArgumentException> { NavigationBadge(contentDescription = null, maxCount = 0) }
        assertEquals(1, NavigationBadge("2 unread", count = 2, maxCount = 1).maxCount)
    }

    /** A badge that says nothing adds nothing: the destination is its label, to the letter. */
    @Test
    fun a_badge_without_a_description_adds_nothing_to_what_its_destination_says() = runComposeUiTest {
        setContent { TestTheme { Bar() } }
        listOf("starred" to "Starred", "profile" to "Profile").forEach { (key, label) ->
            onNodeWithTag(item(key))
                .assertTextEquals(label)
                .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.ContentDescription))
        }
    }

    /**
     * A destination with a second icon is drawn with it while the app is there, and with its first icon while it is
     * not: each is the picture of a destination that has that one icon alone.
     */
    @Test
    fun a_destination_is_drawn_with_its_selected_icon_where_the_app_is() = runComposeUiTest {
        val two = NavigationItem("starred", "Starred", PantrixIcons.Star, selectedIcon = PantrixIcons.Folder)
        val bars = mapOf(
            "two" to two,
            "second" to NavigationItem("starred", "Starred", PantrixIcons.Folder),
            "first" to NavigationItem("starred", "Starred", PantrixIcons.Star)
        )
        var selected by mutableStateOf<String?>("starred")
        setContent {
            TestTheme {
                Column {
                    bars.forEach { (name, item) ->
                        Box(Modifier.width(WIDTH)) {
                            PantrixNavigationBar(listOf(item), selected, onSelect = {}, tagKey = name)
                        }
                    }
                }
            }
        }

        fun drawn(bar: String) = onNodeWithTag("NavigationBar_$bar.Item_starred").captureToImage().toPixelMap()
        assertSamePixels(drawn("second"), drawn("two"), "the current destination, with its selected icon")
        assertTrue(drawn("first").differsFrom(drawn("two")), "the current destination is drawn with its first icon")
        selected = null
        waitForIdle()
        assertSamePixels(drawn("first"), drawn("two"), "a destination the app is not at, with its own icon")
    }

    /** The ring is around the pill's room, and not around the destination: a gap and a ring's width out from it. */
    @Test
    fun the_focus_ring_is_around_the_pill_s_room() = runComposeUiTest {
        // A keyboard in use: in touch mode a destination takes no focus, and no ring is drawn.
        setKeyboardContent {
            TestTheme { Box(Modifier.testTag("page").background(COLOR_PAGE)) { Bar(selected = "starred") } }
        }
        val ring = LIGHT_THEME.focusRing
        assertFalse(page().shows(ring), "a ring around a destination without the focus")
        onNodeWithTag(item("profile")).requestFocus()
        waitForIdle()
        val drawn = assertNotNull(page().boundsOf(ring), "no ring around a destination with the focus")
        val destination = bounds(item("profile"))
        val label = boundsOf("Profile")
        val stack = ANDROID.indicatorHeight + ANDROID.labelGap + label.height
        val out = PantrixPlatform().focusRingWidth * 2
        val room = DpRect(
            left = destination.left + (destination.width - ANDROID.indicatorWidth) / 2 - out,
            top = destination.top + (destination.height - stack) / 2 - out,
            right = destination.left + (destination.width + ANDROID.indicatorWidth) / 2 + out,
            bottom = destination.top + (destination.height - stack) / 2 + ANDROID.indicatorHeight + out
        )
        val expected = pixelsOf(room)
        listOf(
            expected.left to drawn.left,
            expected.top to drawn.top,
            expected.right to drawn.right,
            expected.bottom to drawn.bottom
        ).forEach { (wanted, found) -> assertTrue(abs(wanted - found) <= 1, "the ring is at $drawn, not $expected") }
    }

    @Test
    fun items_and_badges_with_the_same_values_are_equal_and_name_their_fields() {
        val badge = NavigationBadge(contentDescription = "3 unread", count = 3)
        assertEquals(badge, NavigationBadge(contentDescription = "3 unread", count = 3))
        assertEquals(badge.hashCode(), NavigationBadge(contentDescription = "3 unread", count = 3).hashCode())
        assertNotEquals(badge, NavigationBadge(contentDescription = "4 unread", count = 3))
        assertNotEquals(badge, NavigationBadge(contentDescription = "3 unread", count = 4))
        assertNotEquals(badge, NavigationBadge(contentDescription = "3 unread"))
        assertNotEquals(badge, NavigationBadge(contentDescription = "3 unread", count = 3, tone = BadgeTone.Success))
        val teal = BadgeColors(container = OWN_TEAL)
        assertNotEquals(badge, NavigationBadge(contentDescription = "3 unread", count = 3, colors = teal))
        assertNotEquals<Any>(badge, "3 unread")
        assertEquals(badge, NavigationBadge(contentDescription = "3 unread", count = 3, maxCount = 99))
        assertNotEquals(badge, NavigationBadge(contentDescription = "3 unread", count = 3, maxCount = 999))
        assertNotEquals(badge, NavigationBadge(contentDescription = "3 unread", count = 3, compact = true))
        assertEquals(badge, NavigationBadge(contentDescription = "3 unread", count = 3L), "a count as a Long")
        val named = "NavigationBadge(contentDescription=3 unread, count=3, tone=Danger, colors=null, maxCount=99, " +
            "compact=false)"
        assertEquals(named, "$badge")

        val item = NavigationItem("inbox", "Inbox", PantrixIcons.Inbox, badge = badge)
        val same = NavigationItem("inbox", "Inbox", PantrixIcons.Inbox, badge = badge)
        assertEquals(item, same)
        assertEquals(item.hashCode(), same.hashCode())
        val others = listOf(
            NavigationItem("mail", "Inbox", PantrixIcons.Inbox, badge = badge),
            NavigationItem("inbox", "Mail", PantrixIcons.Inbox, badge = badge),
            NavigationItem("inbox", "Inbox", PantrixIcons.Folder, badge = badge),
            NavigationItem("inbox", "Inbox", PantrixIcons.Inbox, selectedIcon = PantrixIcons.Folder, badge = badge),
            NavigationItem("inbox", "Inbox", PantrixIcons.Inbox),
            NavigationItem("inbox", "Inbox", PantrixIcons.Inbox, badge = badge, enabled = false),
            NavigationItem("inbox", "Inbox", PantrixIcons.Inbox, badge = badge, tagKey = "mail")
        )
        others.forEach { other -> assertNotEquals(item, other) }
        assertEquals(others.size + 1, (others + item).map { it.hashCode() }.toSet().size, "two of them hash alike")
        assertNotEquals<Any>(item, "inbox")
        assertEquals("NavigationItem(key=inbox, label=Inbox, badge=$badge, enabled=true, tagKey=null)", "$item")
    }

    private fun ComposeUiTest.bounds(tag: String): DpRect = onNodeWithTag(tag).getUnclippedBoundsInRoot()

    private fun ComposeUiTest.boundsOf(text: String): DpRect =
        onNodeWithText(text, useUnmergedTree = true).getUnclippedBoundsInRoot()

    private fun ComposeUiTest.page() = onNodeWithTag("page").captureToImage().toPixelMap()

    /** Whether any pixel of this picture is another colour than the same pixel of [other], of the same size. */
    private fun PixelMap.differsFrom(other: PixelMap): Boolean =
        (0 until height).any { y -> (0 until width).any { x -> !this[x, y].isCloseTo(other[x, y]) } }

    private fun ComposeUiTest.pixelsOf(room: DpRect): IntRect = with(density) {
        IntRect(
            left = room.left.toPx().roundToInt(),
            top = room.top.toPx().roundToInt(),
            right = room.right.toPx().roundToInt(),
            bottom = room.bottom.toPx().roundToInt()
        )
    }

    private fun assertNear(
        expected: Dp,
        actual: Dp,
        what: String
    ) {
        assertTrue(abs(expected.value - actual.value) <= 1f, "$what is at $actual, not at $expected")
    }
}

/** A bar of [WIDTH] with the mail's three destinations, the second with a count that says what it counts. */
@Composable
private fun Bar(
    items: List<NavigationItem> = MAIL,
    selected: String? = "inbox",
    onSelect: (String) -> Unit = {},
    style: NavigationBarStyle? = null,
    insets: PaddingValues = PaddingValues()
) {
    Box(Modifier.width(WIDTH)) {
        PantrixNavigationBar(
            items = items,
            selected = selected,
            onSelect = onSelect,
            style = style,
            insets = insets,
            tagKey = KEY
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
    NavigationItem(
        key = "profile",
        label = "Profile",
        icon = PantrixIcons.Person,
        badge = NavigationBadge(contentDescription = null)
    )
)

private fun item(key: String): String = "$BAR.Item_$key"

private const val KEY = "main"
private const val BAR = "NavigationBar_main"

/** A phone's width, which three destinations share in whole dps. */
private val WIDTH = 360.dp

/** Android's preset, which the tests' theme has unless one says another platform. */
private val ANDROID = NavigationBarStyle.preset

/** A pill taller than any preset's, which with its gap and a label is taller than a finger's room. */
private val TALL_PILL = 40.dp

/** How far a label keeps from its destination's sides: the theme's smallest step. */
private val LABEL_ROOM = 4.dp

/** How much of a mark's colour a press lays over what is under it. */
private const val PRESS_ALPHA = 0.1f
