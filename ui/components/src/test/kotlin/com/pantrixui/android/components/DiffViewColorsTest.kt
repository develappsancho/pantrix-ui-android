package com.pantrixui.android.components

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.diffview.DiffLayout
import com.pantrixui.android.components.data.diffview.DiffSidePaint
import com.pantrixui.android.components.data.diffview.DiffViewColors
import com.pantrixui.android.components.data.diffview.DiffViewPaint
import com.pantrixui.android.components.data.diffview.DiffViewState
import com.pantrixui.android.components.data.diffview.PantrixDiffView
import com.pantrixui.android.components.data.diffview.orTheme
import com.pantrixui.android.foundation.diagnostics.PantrixCheck
import com.pantrixui.android.foundation.diagnostics.PantrixFindings
import com.pantrixui.android.foundation.token.color.Dark
import com.pantrixui.android.foundation.token.color.Light
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.color.contrastRatio
import com.pantrixui.android.testing.advanceTimeBy
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * What a comparison view is painted with, in [TOLD_APART]: a line taken out on the danger role's soft fill and one
 * put in on the success role's, each written in the role's pair, its changed words on a stronger share; the side one
 * text has no line on crossed in the divider's colour; a row of folded lines a step from the fill; the change shown
 * barred in the primary role; and each colour given used in its place.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class DiffViewColorsTest {
    @Test
    fun a_view_given_no_colours_is_drawn_in_the_theme_s() = runComposeUiTest {
        lateinit var paint: DiffViewPaint
        setContent { TestTheme(colors = TOLD_APART) { paint = (null as DiffViewColors?).orTheme() } }
        val danger = TOLD_APART.danger
        val success = TOLD_APART.success
        assertEquals(
            DiffSidePaint(danger.container, danger.onContainer, word(danger.color, danger.container)),
            paint.removed
        )
        assertEquals(
            DiffSidePaint(success.container, success.onContainer, word(success.color, success.container)),
            paint.added
        )
        assertEquals(TOLD_APART.surface, paint.code.container)
        assertEquals(TOLD_APART.textPrimary, paint.code.text)
        assertEquals(TOLD_APART.textSecondary, paint.code.lineNumber)
        assertEquals(TOLD_APART.divider, paint.border)
        assertEquals(TOLD_APART.divider, paint.gap)
        assertEquals(TOLD_APART.background, paint.fold)
        assertEquals(TOLD_APART.textSecondary, paint.foldContent)
        assertEquals(TOLD_APART.primary.color, paint.shown)
    }

    /** Each colour given is used where it is for, and the rest stay the theme's; a role's fill brings its pair. */
    @Test
    fun a_colour_that_is_set_is_used_and_the_rest_stay_the_theme_s() = runComposeUiTest {
        val info = TOLD_APART.info
        lateinit var own: DiffViewPaint
        lateinit var role: DiffViewPaint
        setContent {
            TestTheme(colors = TOLD_APART) {
                own = DiffViewColors(
                    removed = OWN_PINK,
                    removedContent = OWN_AMBER,
                    removedWord = OWN_BROWN,
                    gap = OWN_TEAL,
                    fold = OWN_ORANGE,
                    foldContent = OWN_PURPLE,
                    shown = OWN_TEAL,
                    keyword = OWN_PURPLE
                ).orTheme()
                role = DiffViewColors(added = info.container).orTheme()
            }
        }
        assertEquals(DiffSidePaint(OWN_PINK, OWN_AMBER, OWN_BROWN), own.removed)
        assertEquals(
            listOf(OWN_TEAL, OWN_ORANGE, OWN_PURPLE, OWN_TEAL),
            listOf(own.gap, own.fold, own.foldContent, own.shown)
        )
        assertEquals(OWN_PURPLE, own.code.keyword)
        assertEquals(TOLD_APART.success.container, own.added.fill, "a side given nothing stays the theme's")
        assertEquals(info.onContainer, role.added.content, "a role's fill is written in the role's pair")
        // On a fill of the caller's own a changed word is laid on a share of what is written there.
        assertEquals(info.onContainer.copy(alpha = OWN_WORD_SHARE).compositeOver(info.container), role.added.word)
    }

    /**
     * Side by side, a line taken out is drawn on its fill in its column, its changed words on the stronger share and
     * its words in the role's pair; across from it, where the text after has no line, the column is crossed; a line
     * put in is on the success role's fill in the second column.
     */
    @Test
    fun the_sides_of_a_change_are_drawn_in_their_colours() = runComposeUiTest {
        var colors by mutableStateOf<DiffViewColors?>(null)
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixDiffView(
                    before = BEFORE,
                    after = AFTER,
                    modifier = Modifier.width(WIDTH),
                    layout = DiffLayout.SideBySide,
                    // A line to a row: a colour page is a small window, and every row stands in it.
                    softWrap = false,
                    lineNumbers = false,
                    colors = colors,
                    tagKey = KEY
                )
            }
        }
        val danger = TOLD_APART.danger
        val success = TOLD_APART.success
        val removed = drawnAs(row("3"))
        val crossed = removed.boundsOf(TOLD_APART.divider, within = right(removed.width, removed.height))
        assertTrue(crossed != null, "crossed")
        val changed = drawnAs(row("2"))
        assertTrue(changed.shows(word(danger.color, danger.container)), "the changed word taken out")
        assertTrue(changed.shows(word(success.color, success.container)), "the changed word put in")
        assertEquals(danger.onContainer, inkOf(CITY, within = row("3")))
        assertEquals(success.onContainer, inkOf(TEAM, within = row("5")))
        // An unchanged line stands on both sides.
        val unchanged = onAllNodes(hasText(NAME) and hasAnyAncestor(hasTestTag(row("1"))), useUnmergedTree = true)
        assertEquals(TOLD_APART.textPrimary, unchanged[0].textLayout().layoutInput.style.color)
        // The theme's soft fills are near the surface; fills of the test's own tell each side's room.
        colors = DiffViewColors(removed = OWN_PINK, added = OWN_TEAL)
        waitForIdle()
        val own = drawnAs(row("3"))
        assertClose(OWN_PINK, own[PROBE, PROBE], "the fill of a line taken out")
        val across = own.boundsOf(OWN_PINK, within = right(own.width, own.height))
        assertTrue(across == null, "its fill in the other column")
        val put = drawnAs(row("5"))
        assertClose(OWN_TEAL, put[put.width - PROBE, PROBE], "the fill of a line put in")
        assertTrue(put.boundsOf(OWN_TEAL, within = left(put.width, put.height)) == null, "its fill in the other column")
        assertClose(TOLD_APART.surface, drawnAs(row("1"))[PROBE, PROBE], "an unchanged line has the view's fill")
    }

    /** The change shown has a bar down its rows' start in the primary role, and no other row has one. */
    @Test
    fun the_change_shown_has_a_bar_in_the_primary_role() = runComposeUiTest {
        val state = DiffViewState()
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixDiffView(
                    before = BEFORE,
                    after = AFTER,
                    layout = DiffLayout.SideBySide,
                    state = state,
                    tagKey = KEY
                )
            }
        }
        val primary = TOLD_APART.primary.color
        assertTrue(!drawnAs(row("2")).shows(primary), "a bar before a change is shown")
        state.shownChange = 0
        waitForIdle()
        val bar = drawnAs(row("2")).boundsOf(primary)
        assertTrue(bar != null && bar.left == 0 && bar.width == BAR_PX, "the bar: $bar")
        assertTrue(!drawnAs(row("1")).shows(primary), "an unchanged row has no bar")
    }

    /** A row of folded lines is a step from the view's fill, its words and icon in the quieter text colour. */
    @Test
    fun a_row_of_folded_lines_is_a_step_from_the_fill() = runComposeUiTest {
        var colors by mutableStateOf<DiffViewColors?>(null)
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixDiffView(before = LONG, after = LONG_CHANGED, colors = colors, tagKey = KEY)
            }
        }
        assertClose(TOLD_APART.background, drawnAs(fold("0"))[PROBE, PROBE], "the fold's fill")
        val words = hasText("Unchanged lines: 16") and hasAnyAncestor(hasTestTag(fold("0")))
        val written = onNode(words, useUnmergedTree = true).textLayout().layoutInput.style.color
        assertEquals(TOLD_APART.textSecondary, written)
        colors = DiffViewColors(fold = OWN_ORANGE)
        waitForIdle()
        assertClose(OWN_ORANGE, drawnAs(fold("0"))[PROBE, PROBE], "the fold's own fill")
    }

    /** The theme's sides of a change read, their changed words too, in the light theme and the dark. */
    @Test
    fun the_theme_s_changes_read_in_both_themes() {
        val failures = mapOf("light" to PantrixColors.Light, "dark" to PantrixColors.Dark).flatMap { (mode, theme) ->
            listOf("danger" to theme.danger, "success" to theme.success).flatMap { (name, role) ->
                listOf(role.container, word(role.color, role.container)).mapNotNull { fill ->
                    val ratio = contrastRatio(role.onContainer, fill)
                    "$mode: $name's words on $fill are $ratio to 1".takeIf { ratio < TEXT_CONTRAST }
                }
            }
        }
        assertTrue(failures.isEmpty(), failures.joinToString("\n"))
    }

    /** The diagnostics measure what a change is written in on its fill: a pair given that does not read is found. */
    @Test
    fun a_change_that_does_not_read_is_found() = runComposeUiTest {
        val findings = PantrixFindings()
        val pale = DiffViewColors(added = Color(0xFFEEEEEE), addedContent = Color(0xFFDDDDDD))
        setContent {
            TestTheme(diagnostics = findings) {
                PantrixDiffView(before = BEFORE, after = AFTER, colors = pale, tagKey = KEY)
            }
        }
        advanceTimeBy(DIAGNOSED_MILLIS)
        val found = findings.all
        assertEquals(
            setOf(listOf(PantrixCheck.LowContrast, "DiffView", VIEW)),
            found.map {
                listOf(it.check, it.component, it.testTag)
            }.toSet()
        )
        assertTrue(found.any { "addedContent on added " in it.message + " " }, found.joinToString { it.message })
    }

    /** What is laid behind a changed word: the role's colour at its share over the line's fill. */
    private fun word(
        role: Color,
        fill: Color
    ): Color = role.copy(alpha = WORD_SHARE).compositeOver(fill)

    /** The first half of an image [width] wide, before the line between the two columns. */
    private fun left(
        width: Int,
        height: Int
    ) = androidx.compose.ui.unit.IntRect(0, 0, width / 2 - MIDDLE_PX, height)

    /** The second half of an image [width] wide, past the line between the two columns. */
    private fun right(
        width: Int,
        height: Int
    ) = androidx.compose.ui.unit.IntRect(width / 2 + MIDDLE_PX, 0, width, height)

    private companion object {
        const val KEY = "doc"
        const val VIEW = "DiffView_$KEY"
        const val NAME = "  \"name\": \"Ada\","
        const val CITY = "  \"city\": \"London\","
        const val TEAM = "  \"team\": \"engines\""
        const val BEFORE = "{\n$NAME\n  \"age\": 36,\n$CITY\n  \"active\": true\n}"
        const val AFTER = "{\n$NAME\n  \"age\": 37,\n  \"active\": true,\n$TEAM\n}"
        val LONG = List(40) { "line $it" }.joinToString("\n")
        val LONG_CHANGED = LONG.replace("line 19", "line nineteen")
        val WIDTH = 240.dp
        const val PROBE = 4
        const val MIDDLE_PX = 8
        const val BAR_PX = 12
        const val WORD_SHARE = 0.3f
        const val OWN_WORD_SHARE = 0.18f
        const val TEXT_CONTRAST = 4.5f
        const val DIAGNOSED_MILLIS = 2_000L

        fun row(key: String) = "$VIEW.Row_$key"

        fun fold(key: String) = "$VIEW.Fold_$key"
    }
}
