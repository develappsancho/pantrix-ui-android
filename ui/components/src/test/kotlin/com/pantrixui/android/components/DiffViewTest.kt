package com.pantrixui.android.components

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import com.pantrixui.android.components.data.codeblock.CodeMark
import com.pantrixui.android.components.data.codeblock.CodeMarkAction
import com.pantrixui.android.components.data.codeblock.CodeTone
import com.pantrixui.android.components.data.diffview.DiffKind
import com.pantrixui.android.components.data.diffview.DiffLayout
import com.pantrixui.android.components.data.diffview.DiffLine
import com.pantrixui.android.components.data.diffview.DiffViewState
import com.pantrixui.android.components.data.diffview.PantrixDiffView
import com.pantrixui.android.components.data.diffview.diffLines
import com.pantrixui.android.testing.RecordingAnalytics
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A comparison view: its rows side by side or in one column by its own width, the unchanged runs folded and opened at
 * a press, the changes brought into view and gone to by their keys, what a screen reader is told of each side, the
 * titles' summary, a comparison its caller made, texts long enough to be compared away from the main thread, and the
 * marks of a line's sides: their messages and actions, and lines that never fold.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class DiffViewTest {
    private lateinit var scope: CoroutineScope

    /** Side by side, each line is a row, the line of the text before across from the line that stands for it. */
    @Test
    fun side_by_side_each_line_is_a_row() = runComposeUiTest {
        setContent { TestTheme { Doc(layout = DiffLayout.SideBySide) } }
        (0..6).forEach { onNodeWithTag(row("$it")).assertExists() }
        val city = onNode(hasText(CITY), useUnmergedTree = true).getUnclippedBoundsInRoot()
        val row = onNodeWithTag(row("3")).getUnclippedBoundsInRoot()
        assertTrue(city.right < (row.left + row.right) / 2, "the line taken out stands in the first column")
        val team = onNode(hasText(TEAM), useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue(team.left > (row.left + row.right) / 2, "the line put in stands in the second column")
    }

    /** In one column, each change's lines of the text before come first, and its lines of the text after under them. */
    @Test
    fun in_one_column_a_change_s_lines_taken_out_come_first() = runComposeUiTest {
        setContent { TestTheme { Doc(layout = DiffLayout.Unified) } }
        val order = listOf("1", "2_before", "3_before", "4_before", "2_after", "4_after", "5_after", "6")
        val tops = order.map { onNodeWithTag(row(it)).getUnclippedBoundsInRoot().top }
        assertEquals(tops.sorted(), tops, "the rows in one column: $order")
    }

    /** By default a view sets its texts out by its own width: side by side from the medium breakpoint, else in one. */
    @Test
    fun a_view_sets_its_texts_out_by_its_own_width() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    Box(Modifier.width(NARROW)) { Doc(key = "narrow") }
                    Box(Modifier.width(WIDE)) { Doc(key = "wide") }
                }
            }
        }
        onNodeWithTag("DiffView_narrow.Row_2_before").assertExists()
        onNodeWithTag("DiffView_wide.Row_2").assertExists()
    }

    /**
     * Unchanged lines further than the context from every change fold into a row that says how many it holds; a press
     * opens it, reported with how many lines it held, and a view of no context folds none.
     */
    @Test
    fun unchanged_runs_fold_and_a_press_opens_them() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        setContent {
            TestTheme(analytics = analytics) {
                Column {
                    Doc(before = LONG_BEFORE, after = LONG_AFTER, layout = DiffLayout.SideBySide)
                    Doc(LONG_BEFORE, LONG_AFTER, layout = DiffLayout.SideBySide, context = null, key = "all")
                }
            }
        }
        onNodeWithTag(fold("0")).assertExists()
        onNode(hasText("Unchanged lines: 16"), useUnmergedTree = true).assertExists()
        onNodeWithTag(row("0")).assertDoesNotExist()
        onNodeWithTag(row("16")).assertExists()
        onNodeWithTag(fold("23")).assertExists()
        onNodeWithTag(fold("0")).performClick()
        waitForIdle()
        onNodeWithTag(row("0")).assertExists()
        onNodeWithTag(fold("0")).assertDoesNotExist()
        assertEquals(listOf("expand" to mapOf("lines" to "16")), analytics.events.map { it.action to it.props })
        onNodeWithTag("DiffView_all.Row_0").assertExists()
        assertEquals(
            0,
            onAllNodes(
                SemanticsMatcher("a row of folded lines") { node ->
                    node.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("DiffView_all.Fold_") == true
                }
            ).fetchSemanticsNodes().size
        )
    }

    /**
     * The state holds the changes; one is brought into view by its place and shown, and a place no change has brings
     * nothing.
     */
    @Test
    fun a_change_is_brought_into_view_and_shown() = runComposeUiTest {
        val state = DiffViewState()
        setContent { TestTheme { Far(state) } }
        assertEquals(3, state.changes.size)
        onNodeWithTag(row("290")).assertDoesNotExist()
        assertTrue(scrollTo(state, 2))
        onNodeWithTag(row("290")).assertIsDisplayed()
        assertEquals(2, state.shownChange)
        assertEquals(false, scrollTo(state, 3))
        assertEquals(2, state.shownChange, "a place no change has shows another")
        state.shownChange = null
        waitForIdle()
        assertNull(state.shownChange)
    }

    /**
     * With the focus in the view, on a row of folded lines, Alt and the down arrow show the next change and Alt and the
     * up arrow the one before, each reported with its place; a screen reader is told which it is.
     */
    @Test
    fun alt_and_the_arrows_go_from_change_to_change() = runComposeUiTest {
        val state = DiffViewState()
        val analytics = RecordingAnalytics()
        setKeyboardContent { TestTheme(analytics = analytics) { Far(state) } }
        val fold = SemanticsMatcher("a row of folded lines") { node ->
            node.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("$VIEW.Fold_") == true
        }
        onAllNodes(fold).onFirst().requestFocus()
        val alt = { key: Key ->
            onNode(isFocused()).performKeyInput { withKeyDown(Key.AltLeft) { pressKey(key) } }
            waitForIdle()
        }
        alt(Key.DirectionDown)
        assertEquals(0, state.shownChange)
        alt(Key.DirectionDown)
        alt(Key.DirectionDown)
        alt(Key.DirectionDown)
        assertEquals(2, state.shownChange, "the last change stays shown")
        onNodeWithTag(row("290")).assertIsDisplayed()
        alt(Key.DirectionUp)
        assertEquals(1, state.shownChange)
        assertEquals(listOf("0", "1", "2", "2", "1"), analytics.events.map { it.props["index"] })
        val said = SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf("Change, 2 of 3"))
        onNode(said).assertExists()
    }

    /**
     * A screen reader hears each side of a change with which side it is and its line, and an unchanged line once: its
     * second column is passed over.
     */
    @Test
    fun a_screen_reader_hears_which_side_and_which_line() = runComposeUiTest {
        setContent { TestTheme { Doc(layout = DiffLayout.SideBySide) } }
        val said = { words: String ->
            val matcher = SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, words)
            onAllNodes(matcher, useUnmergedTree = true).fetchSemanticsNodes().size
        }
        assertEquals(1, said("Removed, line 4"))
        assertEquals(1, said("Added, line 5"))
        assertEquals(1, said("Removed, line 3"))
        assertEquals(1, said("Added, line 3"))
        val name = hasText(NAME)
        assertEquals(1, onAllNodes(name and hiddenFromScreenReaders).fetchSemanticsNodes().size, "read twice")
        assertEquals(1, onAllNodes(name and !hiddenFromScreenReaders).fetchSemanticsNodes().size, "not read")
    }

    /** The titles name the two texts and say, in the theme's words, how many lines were put in and taken out. */
    @Test
    fun the_titles_name_the_texts_and_sum_the_changes_up() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    Doc(layout = DiffLayout.SideBySide, titled = true)
                    Doc(before = BEFORE, after = BEFORE, layout = DiffLayout.SideBySide, titled = true, key = "same")
                }
            }
        }
        val inTheView = hasAnyAncestor(hasTestTag("$VIEW.Header_titles"))
        onNode(hasText("saved.json") and inTheView, useUnmergedTree = true).assertExists()
        onNode(hasText("edited.json") and inTheView, useUnmergedTree = true).assertExists()
        onNode(hasText("+3 −3"), useUnmergedTree = true).assertExists()
        val words = listOf("Added: 3, removed: 3")
        val summary = SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, words)
        onNode(summary, useUnmergedTree = true).assertExists()
        onNodeWithTag("DiffView_same.Header_titles").assertExists()
        onNode(hasText("No changes"), useUnmergedTree = true).assertExists()
    }

    /** A comparison its caller made is shown as it is given, its changes the runs of lines that are not unchanged. */
    @Test
    fun a_comparison_its_caller_made_is_shown_as_it_is() = runComposeUiTest {
        val state = DiffViewState()
        val lines = listOf(
            DiffLine(DiffKind.Unchanged, "a", "a", 1, 1),
            DiffLine(DiffKind.Changed, "b", "B", 2, 2),
            DiffLine(DiffKind.Added, null, "c", afterNumber = 3)
        )
        setContent {
            TestTheme {
                PantrixDiffView(lines = lines, layout = DiffLayout.SideBySide, state = state, tagKey = KEY)
            }
        }
        (0..2).forEach { onNodeWithTag(row("$it")).assertExists() }
        assertEquals(listOf(1..2), state.changes.map { it.firstLine until it.firstLine + it.lineCount })
    }

    /** Texts too long to be compared in the composition are compared away from it, and shown once they are. */
    @Test
    fun long_texts_are_compared_away_and_shown() = runComposeUiTest {
        val before = List(HUGE) { "a line of the log, number $it" }.joinToString("\n")
        val after = before.replace("number 4000", "number four thousand")
        setContent { TestTheme { Doc(before = before, after = after, modifier = Modifier.height(ROOM)) } }
        val shown = {
            onAllNodes(hasTestTag(row("4000"))).fetchSemanticsNodes().isNotEmpty() ||
                onAllNodes(hasTestTag(row("4000_before"))).fetchSemanticsNodes().isNotEmpty()
        }
        // The comparison runs on another dispatcher, which a browser's one thread comes to only while the test waits
        // in real time and not on the test's clock.
        var tries = 0
        while (!shown() && tries++ < TRIES) {
            withContext(Dispatchers.Default) { delay(STEP_MILLIS) }
            waitForIdle()
        }
        assertTrue(shown(), "the long texts were not shown after ${tries * STEP_MILLIS} ms")
    }

    /**
     * A line too long for its column goes on under itself, and its row is as tall on both sides; without soft wrap it
     * stays one line, as tall as a short line's row.
     */
    @Test
    fun a_long_line_goes_on_under_itself_unless_told_not_to() = runComposeUiTest {
        val long = "x".repeat(LONG_LINE)
        setContent {
            TestTheme {
                Column {
                    Box(Modifier.width(WIDE)) {
                        Doc(before = "a\n$long", after = "a\n${long}y", layout = DiffLayout.SideBySide, key = "wraps")
                    }
                    Box(Modifier.width(WIDE)) {
                        Doc(
                            before = "a\n$long",
                            after = "a\n${long}y",
                            layout = DiffLayout.SideBySide,
                            softWrap = false,
                            key = "flat"
                        )
                    }
                }
            }
        }
        val short = onNodeWithTag("DiffView_wraps.Row_0").getUnclippedBoundsInRoot().height
        assertTrue(onNodeWithTag("DiffView_wraps.Row_1").getUnclippedBoundsInRoot().height > short * 2)
        assertEquals(short, onNodeWithTag("DiffView_flat.Row_1").getUnclippedBoundsInRoot().height)
    }

    /**
     * A mark's message stands under its line with what said so, its action is a button that runs, and what the mark
     * tells a screen reader is read with the line's side.
     */
    @Test
    fun a_marked_line_says_its_message_under_it_and_its_actions_run() = runComposeUiTest {
        var opened = 0
        val finding = CodeMark(
            CodeTone.Danger,
            message = FINDING,
            source = "lint",
            description = "A finding",
            actions = listOf(CodeMarkAction("Open") { opened++ })
        )
        val lines = diffLines(BEFORE, AFTER).map { if (it.afterNumber == 5) it.copy(afterMark = finding) else it }
        val at = lines.indexOfFirst { it.afterNumber == 5 }
        setContent { TestTheme { PantrixDiffView(lines = lines, layout = DiffLayout.SideBySide, tagKey = KEY) } }
        onNodeWithTag("$VIEW.Note_${at}_after").assertExists()
        onNode(hasText(FINDING), useUnmergedTree = true).assertExists()
        onNode(hasText("lint"), useUnmergedTree = true).assertExists()
        onNodeWithTag("$VIEW.NoteAction_${at}_after_1").performClick()
        waitForIdle()
        assertEquals(1, opened, "the action ran")
        val said = SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Added, line 5, A finding")
        assertEquals(1, onAllNodes(said, useUnmergedTree = true).fetchSemanticsNodes().size)
    }

    /** A marked line is never folded away: it stands with the context around it, and the rest folds as it did. */
    @Test
    fun a_marked_line_is_never_folded() = runComposeUiTest {
        val lines = diffLines(LONG_BEFORE, LONG_AFTER).map {
            if (it.afterNumber == 6) it.copy(afterMark = CodeMark(CodeTone.Primary)) else it
        }
        setContent { TestTheme { PantrixDiffView(lines = lines, layout = DiffLayout.SideBySide, tagKey = KEY) } }
        (2..8).forEach { onNodeWithTag(row("$it")).assertExists() }
        onNodeWithTag(fold("0")).assertExists()
        onNodeWithTag(fold("9")).assertExists()
        onNodeWithTag(row("9")).assertDoesNotExist()
        onNodeWithTag(row("16")).assertExists()
    }

    /** In one column an unchanged line is shown once, with its mark of the text before where it has no other. */
    @Test
    fun in_one_column_an_unchanged_line_carries_either_side_s_mark() = runComposeUiTest {
        val read = CodeMark(CodeTone.Info, message = "Read before")
        val lines = diffLines(BEFORE, AFTER).map { if (it.beforeNumber == 2) it.copy(beforeMark = read) else it }
        setContent { TestTheme { PantrixDiffView(lines = lines, layout = DiffLayout.Unified, tagKey = KEY) } }
        onNodeWithTag("$VIEW.Note_1_before").assertExists()
        onNode(hasText("Read before"), useUnmergedTree = true).assertExists()
    }

    /** Side by side, an unchanged line's second column is read once, and the message under it is read all the same. */
    @Test
    fun a_message_under_an_unchanged_line_is_read() = runComposeUiTest {
        val check = CodeMark(CodeTone.Warning, message = "Check the name")
        val lines = diffLines(BEFORE, AFTER).map { if (it.afterNumber == 2) it.copy(afterMark = check) else it }
        setContent { TestTheme { PantrixDiffView(lines = lines, layout = DiffLayout.SideBySide, tagKey = KEY) } }
        onNodeWithTag("$VIEW.Note_1_after").assertExists()
        assertEquals(1, onAllNodes(hasText("Check the name") and !hiddenFromScreenReaders).fetchSemanticsNodes().size)
    }

    /** Shows the change at [index] as a screen does, from a coroutine of its own, and says what it said. */
    private fun ComposeUiTest.scrollTo(
        state: DiffViewState,
        index: Int
    ): Boolean {
        var brought: Boolean? = null
        scope.launch { brought = state.scrollToChange(index) }
        waitForIdle()
        return brought ?: error("the change $index was not shown")
    }

    /** [FAR_BEFORE] against [FAR_AFTER] in a room that shows a few of its rows, given [state]. */
    @Composable
    private fun Far(state: DiffViewState) {
        scope = rememberCoroutineScope()
        PantrixDiffView(
            before = FAR_BEFORE,
            after = FAR_AFTER,
            modifier = Modifier.height(ROOM),
            layout = DiffLayout.SideBySide,
            state = state,
            tagKey = KEY
        )
    }

    @Composable
    @Suppress("LongParameterList") // A test's one place to make the view, with what each test says of it.
    @SuppressLint("ModifierParameter") // The helper's own modifier, given by name where a test needs it.
    private fun Doc(
        before: String = BEFORE,
        after: String = AFTER,
        modifier: Modifier = Modifier,
        layout: DiffLayout = DiffLayout.Adaptive,
        context: Int? = 3,
        softWrap: Boolean = true,
        titled: Boolean = false,
        key: String = KEY
    ) {
        PantrixDiffView(
            before = before,
            after = after,
            modifier = modifier,
            layout = layout,
            context = context,
            softWrap = softWrap,
            beforeTitle = "saved.json".takeIf { titled },
            afterTitle = "edited.json".takeIf { titled },
            tagKey = key
        )
    }

    private companion object {
        const val KEY = "doc"
        const val VIEW = "DiffView_$KEY"
        const val CITY = "  \"city\": \"London\","
        const val TEAM = "  \"team\": \"engines\""
        const val NAME = "  \"name\": \"Ada\","
        const val FINDING = "This line was put in without a review."
        const val BEFORE = "{\n$NAME\n  \"age\": 36,\n$CITY\n  \"active\": true\n}"
        const val AFTER = "{\n$NAME\n  \"age\": 37,\n  \"active\": true,\n$TEAM\n}"
        val NARROW = 400.dp
        val WIDE = 900.dp
        val ROOM: Dp = 240.dp
        const val HUGE = 6000
        const val LONG_LINE = 400
        const val TRIES = 400
        const val STEP_MILLIS = 50L

        /** Forty lines, one written otherwise at the twentieth. */
        val LONG_BEFORE = List(40) { "line $it" }.joinToString("\n")
        val LONG_AFTER = LONG_BEFORE.replace("line 19", "line nineteen")

        /** Three hundred lines, three of them written otherwise: the tenth, the 150th and the 290th. */
        val FAR_BEFORE = List(300) { "line $it" }.joinToString("\n")
        val FAR_AFTER = FAR_BEFORE.replace("line 10\n", "line ten\n")
            .replace("line 150\n", "line 150!\n")
            .replace("line 290\n", "line two ninety\n")

        fun row(key: String) = "$VIEW.Row_$key"

        fun fold(key: String) = "$VIEW.Fold_$key"
    }
}
