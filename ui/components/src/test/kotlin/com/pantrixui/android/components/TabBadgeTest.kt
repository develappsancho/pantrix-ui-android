package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.container.tab.PantrixTabs
import com.pantrixui.android.components.container.tab.TabItem
import com.pantrixui.android.components.elements.badge.BadgeColors
import com.pantrixui.android.components.elements.badge.BadgeTone
import com.pantrixui.android.components.elements.badge.ItemBadge
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.l10n.PantrixStrings
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.Light
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import com.pantrixui.android.foundation.token.typography.LocalPantrixTextStyle
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * A tab may carry a badge: a count or a dot after its label, in the middle of the tab with it. The badge is whole
 * where the tab is narrow, and the label gives way. A screen reader hears the badge's description after the tab's
 * label, as a part of the tab, and nothing of a badge that has none.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class TabBadgeTest {
    /**
     * What a tab carries of the app's own stands where its icon does and after its label, before its badge, in the
     * label's colour of the tab's state and in its type. An icon given beside a slot of the same place is not drawn.
     */
    @Test
    fun a_tab_s_slots_stand_round_its_label_in_the_label_s_colour_and_type() = runComposeUiTest {
        val inks = mutableMapOf<String, Color>()
        val types = mutableMapOf<String, TextStyle>()
        val slot: (String) -> @Composable () -> Unit = { name ->
            {
                inks[name] = LocalPantrixContentColor.current
                types[name] = LocalPantrixTextStyle.current
                PantrixText(text = name, tagKey = name)
            }
        }
        val badge = ItemBadge(contentDescription = "3 unread", count = 3)
        setContent {
            TestTheme(colors = TOLD_APART) {
                PantrixTabs(
                    tabs = listOf(
                        TabItem("Docs", PantrixIcons.File, badge = badge, leading = slot("a"), trailing = slot("beta")),
                        TabItem("Code", trailing = slot("new"))
                    ),
                    selectedIndex = 0,
                    onSelect = {},
                    scrollable = true
                )
            }
        }
        val places = listOf("a", "Docs", "beta", "3").map { boundsOf(onNodeWithText(it, useUnmergedTree = true)).left }
        assertEquals(places.sorted(), places, "the order they stand in")
        assertEquals(TOLD_APART.primary.color, inks["beta"])
        assertEquals(TOLD_APART.primary.color, inks["a"])
        assertEquals(TOLD_APART.textSecondary, inks["new"])
        assertEquals(types["a"], types["beta"])
        assertEquals(TabItem("Code").toString(), TabItem("Code", trailing = null).toString())
        assertNotEquals(TabItem("Code"), TabItem("Code", trailing = slot("new")))
        assertNotEquals(TabItem("Code"), TabItem("Code", leading = slot("new")))
    }

    @Test
    fun a_badge_comes_after_its_tab_s_label_and_the_two_are_in_the_middle_of_the_tab() = runComposeUiTest {
        setContent {
            TestTheme {
                Strip {
                    InboxTabs()
                    PantrixText(text = "Unread", style = PantrixTheme.typography.label, tagKey = "alone")
                }
            }
        }
        val tab = boundsOf(onNodeWithTag("Tabs_inbox.Tab_unread"))
        val label = boundsOf(onAllNodesWithText("Unread", useUnmergedTree = true)[0])
        val badge = boundsOf(badgeOf("Tabs_inbox.Tab_unread"))
        assertEquals(ANDROID_BADGE to ANDROID_BADGE, badge.width to badge.height, "the size of the badge")
        // The label is as wide as its words, as it is on its own, and the badge is beside the words.
        assertEquals(boundsOf(onNodeWithTag("Text_alone")).width, label.width, "the width of the label")
        assertNear(label.right + ANDROID_GAP, badge.left, "the left edge of the badge")
        assertNear((tab.top + tab.bottom) / 2, (badge.top + badge.bottom) / 2, "the middle of the badge, downwards")
        assertNear(label.left - tab.left, tab.right - badge.right, "the room after the badge, as before the label")
    }

    @Test
    fun right_to_left_the_badge_is_at_the_label_s_left() = runComposeUiTest {
        setContent { TestTheme { Strip(LayoutDirection.Rtl) { InboxTabs() } } }
        val label = boundsOf(onNodeWithText("Unread", useUnmergedTree = true))
        val badge = boundsOf(badgeOf("Tabs_inbox.Tab_unread"))
        assertNear(label.left - ANDROID_GAP, badge.right, "the right edge of the badge")
    }

    /** With an icon the order is the icon, the label and the badge. */
    @Test
    fun the_badge_is_the_last_thing_in_a_tab_that_has_an_icon_too() = runComposeUiTest {
        setContent {
            TestTheme {
                Strip {
                    PantrixTabs(
                        tabs = listOf(
                            TabItem("Inbox", PantrixIcons.Inbox, tagKey = "inbox", badge = ItemBadge("3 new", 3)),
                            TabItem("Sent", PantrixIcons.ArrowForward, tagKey = "sent")
                        ),
                        selectedIndex = 0,
                        onSelect = {}
                    )
                }
            }
        }
        val tab = boundsOf(onNodeWithTag("Tab_inbox"))
        val label = boundsOf(onNodeWithText("Inbox", useUnmergedTree = true))
        val badge = boundsOf(badgeOf("Tab_inbox"))
        assertNear(label.right + ANDROID_GAP, badge.left, "the left edge of the badge")
        // The icon, the gap and the label before it, and as much room after the badge as before the icon.
        val icon = label.left - ANDROID_GAP - ANDROID_ICON
        assertNear(icon - tab.left, tab.right - badge.right, "the room after the badge, as before the icon")
    }

    /**
     * The tab is one thing to a screen reader, which reads what is in it in order: its label, and then what its badge
     * says. The number alone is not read: "Unread, 3 unread", and not "Unread, 3 unread, 3".
     */
    @Test
    fun a_tab_says_its_badge_s_description_after_its_label() = runComposeUiTest {
        setContent { TestTheme { Strip { InboxTabs() } } }
        onNodeWithTag("Tabs_inbox.Tab_unread").assertIsSelected().assertContentDescriptionEquals("3 unread")
        val parts = onNodeWithTag("Tabs_inbox.Tab_unread", useUnmergedTree = true).onChildren()
        parts.assertCountEquals(2)
        parts[0].assertTextEquals("Unread")
        parts[1].assertContentDescriptionEquals("3 unread")
    }

    /** A badge that says nothing adds nothing: the tab is its label, to the letter. */
    @Test
    fun a_badge_without_a_description_adds_nothing_to_what_its_tab_says() = runComposeUiTest {
        setContent { TestTheme { Strip { InboxTabs() } } }
        onNodeWithTag("Tabs_inbox.Tab_flagged")
            .assertTextEquals("Flagged")
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.ContentDescription))
        onNodeWithTag("Tabs_inbox.Tab_all")
            .assertTextEquals("All")
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.ContentDescription))
    }

    @Test
    fun a_dot_and_a_capped_count_are_as_large_as_a_badge_is_by_itself() = runComposeUiTest {
        setContent { TestTheme { Strip { InboxTabs(unread = 250) } } }
        val dot = boundsOf(badgeOf("Tabs_inbox.Tab_flagged"))
        assertEquals(ANDROID_DOT to ANDROID_DOT, dot.width to dot.height, "the size of the dot")
        val capped = boundsOf(badgeOf("Tabs_inbox.Tab_unread"))
        assertEquals(ANDROID_BADGE, capped.height, "the height of a capped count")
        assertTrue(capped.width > ANDROID_BADGE * 1.5f, "a capped count is ${capped.width} wide")
        onNodeWithTag("Tabs_inbox.Tab_unread").assertTextEquals("Unread", "99+")
    }

    /**
     * A tab whose count runs into the hundreds says how many where its badge is told to write them, as a badge by
     * itself does, and caps the count at `99+` where it is not.
     */
    @Test
    fun a_tab_s_badge_writes_its_count_up_to_its_max_count_and_99_unless_told() = runComposeUiTest {
        setContent {
            TestTheme {
                Strip {
                    PantrixTabs(
                        tabs = listOf(
                            TabItem("Events", tagKey = "events", badge = ItemBadge("186 events", 186, maxCount = 999)),
                            TabItem("Screens", tagKey = "screens", badge = ItemBadge("186 screens", count = 186)),
                            TabItem("Logs", tagKey = "logs", badge = ItemBadge("1200 logs", 1200, maxCount = 999))
                        ),
                        selectedIndex = 0,
                        onSelect = {}
                    )
                }
            }
        }
        onNodeWithTag("Tab_events").assertTextEquals("Events", "186")
        onNodeWithTag("Tab_screens").assertTextEquals("Screens", "99+")
        onNodeWithTag("Tab_logs").assertTextEquals("Logs", "999+")
    }

    @Test
    fun a_tab_s_badge_takes_only_a_positive_max_count() {
        assertFailsWith<IllegalArgumentException> { ItemBadge("3 unread", count = 3, maxCount = 0) }
        assertFailsWith<IllegalArgumentException> { ItemBadge("3 unread", count = 3, maxCount = -1) }
        assertFailsWith<IllegalArgumentException> { ItemBadge(contentDescription = null, maxCount = 0) }
        assertEquals(1, ItemBadge("2 unread", count = 2, maxCount = 1).maxCount)
    }

    /** Fixed tabs share the row whatever is on them: a badge that comes and goes moves no tab. */
    @Test
    fun fixed_tabs_share_the_row_s_width_whatever_their_badges() = runComposeUiTest {
        setContent { TestTheme { Strip { InboxTabs() } } }
        listOf("all", "unread", "flagged").forEach { key ->
            val tab = boundsOf(onNodeWithTag("Tabs_inbox.Tab_$key"))
            assertEquals(ROW_WIDTH / 3, tab.width, "the width of the tab $key")
        }
    }

    /** A number cut short reads as another number, and a label cut short still reads as its label. */
    @Test
    fun a_label_too_long_for_its_tab_gives_way_and_the_badge_is_whole() = runComposeUiTest {
        setContent {
            TestTheme {
                Strip {
                    PantrixTabs(
                        tabs = listOf(
                            TabItem(LONG, tagKey = "long", badge = ItemBadge("120 new", count = 120)),
                            TabItem("B", tagKey = "b"),
                            TabItem("C", tagKey = "c")
                        ),
                        selectedIndex = 0,
                        onSelect = {}
                    )
                }
            }
        }
        val tab = boundsOf(onNodeWithTag("Tab_long"))
        val label = boundsOf(onNodeWithText(LONG, useUnmergedTree = true))
        val badge = boundsOf(badgeOf("Tab_long"))
        val alone = ANDROID_BADGE
        assertEquals(alone, badge.height, "the height of the badge")
        assertTrue(badge.width > alone, "the badge is ${badge.width} wide, which is too narrow for three signs")
        assertNear(tab.right - ANDROID_PADDING, badge.right, "the right edge of the badge")
        assertNear(tab.left + ANDROID_PADDING, label.left, "the left edge of the label")
        assertNear(badge.left - ANDROID_GAP, label.right, "the right edge of the label")
    }

    @Test
    fun a_tab_that_scrolls_is_wider_by_its_badge_and_the_room_before_it() = runComposeUiTest {
        setContent {
            TestTheme {
                Strip {
                    PantrixTabs(
                        tabs = listOf(
                            TabItem(WIDE_LABEL, tagKey = "plain"),
                            TabItem(WIDE_LABEL, tagKey = "badged", badge = ItemBadge("8 new", count = 8))
                        ),
                        selectedIndex = 0,
                        onSelect = {},
                        scrollable = true
                    )
                }
            }
        }
        val plain = onNodeWithTag("Tab_plain").getUnclippedBoundsInRoot().width
        val badged = onNodeWithTag("Tab_badged").getUnclippedBoundsInRoot().width
        assertTrue(plain > ANDROID_MIN_TAB, "the label is too short for its tab to be as wide as it")
        assertNear(plain + ANDROID_GAP + ANDROID_BADGE, badged, "the width of the tab with a badge")
    }

    /** A badge is what it counts, whatever its tab is: it is not greyed with a tab that is disabled. */
    @Test
    fun a_badge_keeps_its_tone_on_a_selected_tab_and_on_a_disabled_one() = runComposeUiTest {
        setContent {
            TestTheme {
                Strip {
                    PantrixTabs(
                        tabs = listOf(
                            TabItem("On", tagKey = "on", badge = ItemBadge("4 new", count = 4)),
                            TabItem("Off", tagKey = "off", enabled = false, badge = ItemBadge("2 failed", count = 2)),
                            TabItem("Done", tagKey = "done", badge = ItemBadge("5 done", count = 5, tone = DONE))
                        ),
                        selectedIndex = 0,
                        onSelect = {}
                    )
                }
            }
        }
        val colors = PantrixColors.Light
        mapOf("on" to colors.danger, "off" to colors.danger, "done" to colors.success).forEach { (key, role) ->
            val pixels = badgeOf("Tab_$key").captureToImage().toPixelMap()
            assertClose(role.color, pixels[2, pixels.height / 2], "the fill of the badge on the tab $key")
        }
    }

    @Test
    fun tab_badges_with_the_same_values_are_equal_and_name_their_fields() {
        val badge = ItemBadge(contentDescription = "3 unread", count = 3, tone = BadgeTone.Info)
        val same = ItemBadge(contentDescription = "3 unread", count = 3, tone = BadgeTone.Info)
        assertEquals(badge, same)
        assertEquals(badge.hashCode(), same.hashCode())
        assertNotEquals(badge, ItemBadge(contentDescription = "4 unread", count = 3, tone = BadgeTone.Info))
        assertNotEquals(badge, ItemBadge(contentDescription = "3 unread", count = 4, tone = BadgeTone.Info))
        assertNotEquals(badge, ItemBadge(contentDescription = "3 unread", count = 3))
        assertNotEquals<Any>(badge, "3 unread")
        val own = BadgeColors(container = Color.Black)
        assertNotEquals(badge, ItemBadge("3 unread", count = 3, tone = BadgeTone.Info, colors = own))
        assertEquals(badge, ItemBadge("3 unread", count = 3, tone = BadgeTone.Info, maxCount = 99))
        assertNotEquals(badge, ItemBadge("3 unread", count = 3, tone = BadgeTone.Info, maxCount = 999))
        assertNotEquals(badge, ItemBadge("3 unread", count = 3, tone = BadgeTone.Info, compact = true))
        assertEquals(badge, ItemBadge("3 unread", count = 3L, tone = BadgeTone.Info), "a count as a Long")
        val named = "ItemBadge(contentDescription=null, count=null, tone=Danger, colors=null, maxCount=99, " +
            "compact=false)"
        assertEquals(named, ItemBadge(null).toString())
    }

    /**
     * A compact badge writes its count short by the thousand, as a card writes its figure, and whole below a thousand;
     * its largest number does not cut it, and a count past what an Int holds is written as well. A screen reader
     * still hears what the badge says.
     */
    @Test
    fun a_compact_badge_writes_its_count_short_by_the_thousand() = runComposeUiTest {
        setContent {
            TestTheme {
                Strip {
                    PantrixTabs(
                        tabs = listOf(
                            TabItem(
                                "Logs",
                                tagKey = "logs",
                                badge = ItemBadge("884,400 logs", 884_400, compact = true)
                            ),
                            TabItem(
                                "Few",
                                tagKey = "few",
                                badge = ItemBadge("999 logs", 999, maxCount = 9, compact = true)
                            ),
                            TabItem("All", tagKey = "all", badge = ItemBadge("All", 3_200_000_000L, compact = true))
                        ),
                        selectedIndex = 0,
                        onSelect = {}
                    )
                }
            }
        }
        onNodeWithTag("Tab_logs").assertTextEquals("Logs", "884.4K")
        onNodeWithTag("Tab_few").assertTextEquals("Few", "999")
        onNodeWithTag("Tab_all").assertTextEquals("All", "3.2B")
        onNodeWithTag("Tab_logs").assertContentDescriptionEquals("884,400 logs")
    }

    /** In Turkish the count is written as Turkish writes a quantity short, and in Arabic in Arabic's digits. */
    @Test
    fun a_compact_badge_writes_its_count_in_the_theme_s_language() = runComposeUiTest {
        var locale by mutableStateOf(PantrixLocale.Turkish)
        setContent {
            TestTheme(locale = locale) {
                Strip {
                    PantrixTabs(
                        tabs = listOf(
                            TabItem("Logs", tagKey = "logs", badge = ItemBadge("logs", 884_400, compact = true)),
                            TabItem("Few", tagKey = "few", badge = ItemBadge("few", 12, compact = true)),
                            TabItem("Many", tagKey = "many", badge = ItemBadge("many", 186, maxCount = 99))
                        ),
                        selectedIndex = 0,
                        onSelect = {}
                    )
                }
            }
        }
        onNodeWithTag("Tab_logs").assertTextEquals("Logs", "884,4\u00A0B")
        onNodeWithTag("Tab_few").assertTextEquals("Few", "12")
        locale = PantrixLocale.Arabic
        waitForIdle()
        val arabic = PantrixStrings.Arabic
        onNodeWithTag("Tab_logs").assertTextEquals("Logs", arabic.compact(884_400))
        onNodeWithTag("Tab_few").assertTextEquals("Few", "\u0661\u0662")
        onNodeWithTag("Tab_many").assertTextEquals("Many", "\u0669\u0669+")
        assertTrue(arabic.compact(884_400).none { it in '0'..'9' }, "Arabic's digits")
    }

    /** A count below nought is drawn as nought, written short or whole. */
    @Test
    fun a_count_below_nought_is_nought() = runComposeUiTest {
        setContent {
            TestTheme {
                Strip {
                    PantrixTabs(
                        tabs = listOf(
                            TabItem("Short", tagKey = "short", badge = ItemBadge("short", -4, compact = true)),
                            TabItem("Whole", tagKey = "whole", badge = ItemBadge("whole", -4L))
                        ),
                        selectedIndex = 0,
                        onSelect = {}
                    )
                }
            }
        }
        onNodeWithTag("Tab_short").assertTextEquals("Short", "0")
        onNodeWithTag("Tab_whole").assertTextEquals("Whole", "0")
    }

    @Test
    fun a_tab_with_a_badge_is_another_tab_than_one_without() {
        val badge = ItemBadge(contentDescription = "3 unread", count = 3)
        val item = TabItem(label = "Unread", tagKey = "unread", badge = badge)
        assertEquals(item, TabItem(label = "Unread", tagKey = "unread", badge = ItemBadge("3 unread", count = 3)))
        assertEquals(item.hashCode(), TabItem(label = "Unread", tagKey = "unread", badge = badge).hashCode())
        assertNotEquals(item, TabItem(label = "Unread", tagKey = "unread"))
        assertNotEquals(item, TabItem(label = "Unread", tagKey = "unread", badge = ItemBadge("4 unread", count = 4)))
        val said = "TabItem(label=Unread, icon=null, enabled=true, badge=$badge, closes=false, unsaved=false, " +
            "leading=null, trailing=null, tagKey=unread)"
        assertEquals(said, item.toString())
    }

    /**
     * The badge of the tab tagged [tab]: the last thing in it. It has no tag of its own, and is found as the tab's last
     * child, in the tree that is not merged.
     */
    private fun ComposeUiTest.badgeOf(tab: String): SemanticsNodeInteraction {
        val parts = onNodeWithTag(tab, useUnmergedTree = true).onChildren()
        return parts[parts.fetchSemanticsNodes().lastIndex]
    }

    private fun boundsOf(node: SemanticsNodeInteraction): DpRect = node.getUnclippedBoundsInRoot()

    private fun assertNear(
        expected: Dp,
        actual: Dp,
        what: String
    ) {
        assertTrue(abs(expected.value - actual.value) <= 1f, "$what is at $actual, not at $expected")
    }
}

/**
 * Three tabs of an inbox, the second one selected: one without a badge, one with a count of [unread] that says so,
 * and one with a dot that says nothing.
 */
@Composable
private fun InboxTabs(unread: Int = 3) {
    PantrixTabs(
        tabs = listOf(
            TabItem("All", tagKey = "all"),
            TabItem("Unread", tagKey = "unread", badge = ItemBadge("$unread unread", count = unread)),
            TabItem("Flagged", tagKey = "flagged", badge = ItemBadge(contentDescription = null))
        ),
        selectedIndex = 1,
        onSelect = {},
        tagKey = "inbox"
    )
}

/** A strip of the surface colour, [ROW_WIDTH] wide, laid out in [direction], with [content] on it. */
@Composable
private fun Strip(
    direction: LayoutDirection = LayoutDirection.Ltr,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides direction) {
        Box(Modifier.width(ROW_WIDTH).background(PantrixTheme.colors.surface)) { Column { content() } }
    }
}

/** Three tabs share it evenly: 120 pixels each, where a dp is a pixel. */
private val ROW_WIDTH = 360.dp

/** The Android presets: a tab's padding, the gap between its parts, its icon and the least it is wide; a badge. */
private val ANDROID_PADDING = 16.dp
private val ANDROID_GAP = 8.dp
private val ANDROID_ICON = 24.dp
private val ANDROID_MIN_TAB = 90.dp
private val ANDROID_BADGE = 16.dp
private val ANDROID_DOT = 6.dp

/** A tone that is not a badge's own, for a tab whose badge is given one. */
private val DONE = BadgeTone.Success

/** A label far wider than a third of the row. */
private const val LONG = "A label that is far too long for a third of the row"

/** A label wider than the least a tab is wide, so that its tab is as wide as it. */
private const val WIDE_LABEL = "Notifications"
