package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.statusbar.PantrixStatusBar
import com.pantrixui.android.components.container.statusbar.StatusBarStyle
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.diagnostics.PantrixCheck
import com.pantrixui.android.foundation.diagnostics.PantrixFindings
import com.pantrixui.android.testing.advanceTimeBy
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A status bar: its items stand at its two ends by their tags; TalkBack hears it named; a button runs what it
 * runs, inside what it draws and past it up to the touch target, and not farther; words given `live` are a polite live
 * region; what has no room folds into the menu by priority, a button a row that runs it and words a row that is only
 * read; and the diagnostics find a button its neighbours leave too little room beside.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class StatusBarTest {
    @Test
    fun the_items_stand_at_the_two_ends_by_their_tags() = runComposeUiTest {
        setContent { Bar(width = WIDE) }
        listOf("valid", "size", "caret", "layout").forEach { onNodeWithTag(item(it)).assertExists() }
        onNodeWithTag(MORE).assertDoesNotExist()
        val start = onNodeWithTag(item("size")).fetchSemanticsNode().boundsInRoot.right
        val end = onNodeWithTag(item("caret")).fetchSemanticsNode().boundsInRoot.left
        assertTrue(end - start > 100f, "the end's items stand at the end: $start, $end")
    }

    @Test
    fun a_screen_reader_hears_the_bar_named_by_the_theme_or_the_caller() = runComposeUiTest {
        var name by mutableStateOf<String?>(null)
        setContent { Bar(width = WIDE, name = name) }
        onNodeWithTag(BAR).assert(named("Status"))
        name = "Document"
        waitForIdle()
        onNodeWithTag(BAR).assert(named("Document"))
    }

    @Test
    fun a_button_runs_what_it_runs_and_says_it_is_selected() = runComposeUiTest {
        var pressed = 0
        setContent { Bar(width = WIDE, onSize = { pressed++ }, selected = true) }
        onNodeWithTag(item("size")).assertIsSelected().performClick()
        waitForIdle()
        assertEquals(1, pressed)
    }

    /**
     * On a phone the 24dp button is pressed up to the 48dp target: a touch 10dp over it, outside what it draws and
     * above the bar, runs it; one 14dp over it does not.
     */
    @Test
    fun a_button_is_pressed_past_what_it_draws_up_to_the_touch_target() = runComposeUiTest {
        var pressed = 0
        setContent { Bar(width = WIDE, onSize = { pressed++ }) }
        val button = onNodeWithTag(item("size")).fetchSemanticsNode().boundsInRoot
        val over = { distance: Dp ->
            onRoot().performTouchInput { click(Offset(button.center.x, button.top - distance.toPx())) }
            waitForIdle()
        }
        over(10.dp)
        assertEquals(1, pressed, "a touch inside its reach")
        over(14.dp)
        assertEquals(1, pressed, "a touch past its reach")
    }

    @Test
    fun words_given_live_are_a_polite_live_region_and_others_are_not() = runComposeUiTest {
        setContent { Bar(width = WIDE) }
        assertEquals(LiveRegionMode.Polite, liveOf(item("valid_text")))
        assertNull(liveOf(item("caret")))
    }

    /**
     * As the bar narrows, its items fold into the menu by priority, the lowest first and of two alike the later one,
     * whatever the width of their words; in the menu a folded button is a row that runs it, and folded words a row that
     * is only read.
     */
    @Test
    fun what_has_no_room_folds_into_the_menu_by_priority() = runComposeUiTest {
        var pressed = 0
        var width by mutableStateOf(WIDE)
        setContent { Bar(width = width, onSize = { pressed++ }) }
        val foldedAt = mutableMapOf<String, Dp>()
        while (width > NARROWEST) {
            waitForIdle()
            ORDER.filter { it !in foldedAt && onAllNodesWithTagCount(item(it)) == 0 }.forEach { foldedAt[it] = width }
            width -= STEP
        }
        assertEquals(ORDER, ORDER.filter { it in foldedAt }, "every item folds: $foldedAt")
        val widths = ORDER.map { foldedAt.getValue(it) }
        assertEquals(widths.sortedDescending(), widths, "they fold in the order of their priority: $foldedAt")
        onNodeWithTag(MORE).performClick()
        waitForIdle()
        val layout = onNodeWithTag(item("layout")).fetchSemanticsNode()
        assertNull(layout.config.getOrNull(SemanticsActions.OnClick), "folded words are read, not pressed")
        assertEquals(1, onAllNodesWithTagCount(item("size")), "an item stands in one place at a time")
        onNodeWithTag(item("size")).performClick()
        waitForIdle()
        assertEquals(1, pressed, "a folded button runs what it runs")
    }

    @Test
    fun a_button_its_neighbours_leave_too_little_beside_it_is_found() = runComposeUiTest {
        val findings = PantrixFindings()
        setContent {
            TestTheme(diagnostics = findings) {
                PantrixStatusBar(
                    start = { button(key = "a", text = "A", onClick = {}) },
                    style = StatusBarStyle(gap = 0.dp),
                    tagKey = KEY
                )
            }
        }
        advanceTimeBy(A_SECOND)
        assertEquals(listOf(PantrixCheck.SmallTouchTarget), findings.all.map { it.check })
        assertEquals(item("a"), findings.all.single().testTag)
    }

    /**
     * On a phone the "…" button at the bar's end is drawn wide enough to be pressed in the 48dp target with half the
     * room beside it on either side, which an icon alone is not: the diagnostics find nothing in a bar that folds.
     */
    @Test
    fun the_more_button_reaches_the_touch_target_on_a_phone() = runComposeUiTest {
        val findings = PantrixFindings()
        setContent {
            TestTheme(diagnostics = findings) {
                Box(Modifier.width(NARROW_PHONE)) {
                    PantrixStatusBar(
                        start = {
                            text(key = "a", text = "Valid JSON")
                            text(key = "b", text = "41 lines · 742 B", priority = 1)
                        },
                        end = { text(key = "c", text = "Ln 12, Col 4") },
                        tagKey = KEY
                    )
                }
            }
        }
        advanceTimeBy(A_SECOND)
        onNodeWithTag(MORE).assertExists()
        assertEquals(emptyList(), findings.all.map { it.message })
        assertTrue(onNodeWithTag(MORE).fetchSemanticsNode().size.width >= MORE_ON_A_PHONE.value * density.density)
    }

    @Test
    fun a_button_given_room_beside_it_is_no_finding() = runComposeUiTest {
        val findings = PantrixFindings()
        setContent {
            TestTheme(diagnostics = findings) {
                PantrixStatusBar(start = { button(key = "size", text = "742 B", onClick = {}) }, tagKey = KEY)
            }
        }
        advanceTimeBy(A_SECOND)
        assertEquals(emptyList(), findings.all)
    }

    @Test
    fun two_items_with_one_key_are_refused() = runComposeUiTest {
        val refused = assertFailsWith<IllegalArgumentException> {
            setContent {
                TestTheme { PantrixStatusBar(start = { text("a", "A") }, end = { text("a", "B") }) }
            }
        }
        assertEquals("No two items of a status bar have one key: [a]", refused.message)
    }

    private fun ComposeUiTest.liveOf(tag: String): LiveRegionMode? =
        onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().config.getOrNull(SemanticsProperties.LiveRegion)

    private fun ComposeUiTest.onAllNodesWithTagCount(tag: String): Int =
        onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.TestTag, tag)).fetchSemanticsNodes().size

    private fun named(name: String) = SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf(name))

    @Composable
    private fun Bar(
        width: Dp,
        onSize: () -> Unit = {},
        selected: Boolean = false,
        name: String? = null
    ) {
        TestTheme {
            Column(Modifier.width(width)) {
                // Room above the bar, which a press past its buttons reaches into.
                Spacer(Modifier.height(80.dp))
                Box {
                    PantrixStatusBar(
                        start = {
                            item(key = "valid", label = "Valid", priority = 3) {
                                PantrixText(text = "Valid")
                            }
                            text(key = "valid_text", text = "No problems", live = true, priority = 3)
                            button(key = "size", text = "742 B", onClick = onSize, selected = selected, priority = 2)
                        },
                        end = {
                            text(key = "caret", text = "Ln 12, Col 4", priority = 1)
                            text(key = "layout", text = "UTF-8 · LF")
                        },
                        contentDescription = name,
                        tagKey = KEY
                    )
                }
            }
        }
    }

    private companion object {
        const val KEY = "doc"
        const val BAR = "StatusBar_$KEY"
        const val MORE = "$BAR.More_items"
        val WIDE = 700.dp
        val NARROWEST = 40.dp
        val NARROW_PHONE = 200.dp

        /** The 48dp target less half of the 16dp gap on either side. */
        val MORE_ON_A_PHONE = 32.dp
        val STEP = 6.dp

        /** The items, the first to fold first: by their priority, and of two alike the later first. */
        val ORDER = listOf("layout", "caret", "size", "valid_text", "valid")
        const val A_SECOND = 1_000L

        fun item(key: String) = "$BAR.Item_$key"
    }
}
