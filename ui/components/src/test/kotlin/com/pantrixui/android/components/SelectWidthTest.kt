package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.overlay.multiselect.PantrixMultiSelect
import com.pantrixui.android.components.overlay.select.PantrixSelect
import com.pantrixui.android.components.overlay.select.SelectOption
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.token.density.PantrixDensity
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.ceil
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * How wide a select is. By itself it is a text field's width, and wider with a choice longer than that. Asked how
 * wide it would be, as `Modifier.width(IntrinsicSize.Max)` asks, it answers with what the longest of its options
 * needs, in its box and in a row of its list: no wider than its options, and as wide whichever of them is chosen.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class SelectWidthTest {
    @Test
    fun asked_how_wide_it_would_be_a_select_is_as_wide_as_its_longest_option_needs() = runComposeUiTest {
        var asked by mutableStateOf(false)
        var chosen by mutableStateOf<String?>("pe")
        setContent {
            TestTheme {
                PantrixSelect(
                    options = COUNTRIES,
                    selected = chosen,
                    onSelect = {},
                    modifier = if (asked) Modifier.width(IntrinsicSize.Max) else Modifier,
                    tagKey = "country"
                )
            }
        }
        // A text field is 280dp wide at the least on Android, and so is a select that is only measured.
        assertEquals(280.dp, width(SELECT))
        asked = true
        waitForIdle()
        val asWide = width(SELECT)
        assertTrue(asWide < 150.dp, "the select of three short names is $asWide wide")
        // It stands still as the choice changes, to the longest, to the shortest and to none.
        listOf("tr", "td", null).forEach { now ->
            chosen = now
            waitForIdle()
            assertEquals(asWide, width(SELECT), "with $now chosen")
        }
        chosen = "tr"
        waitForIdle()
        assertTrue(wholeIn(SELECT, "Türkiye"), "the longest name in the box")
        onNodeWithTag(SELECT).performClick()
        COUNTRIES.forEach { country ->
            assertTrue(wholeIn(option(country.value), country.label), "${country.label} in the list")
        }
        assertEquals(asWide, width(LIST), "the list is as wide as the box")
    }

    /** What its options need is what it answers, where that is more than a text field's width too. */
    @Test
    fun a_select_of_a_long_option_is_wider_than_a_text_field_and_holds_it_whole() = runComposeUiTest {
        val long = LONG_NAME
        setContent {
            TestTheme {
                PantrixSelect(
                    options = COUNTRIES + SelectOption(value = "uk", label = long, tagKey = "uk"),
                    selected = "pe",
                    onSelect = {},
                    modifier = Modifier.width(IntrinsicSize.Max),
                    tagKey = "country"
                )
            }
        }
        assertTrue(width(SELECT) > 240.dp, "the select is ${width(SELECT)} wide")
        onNodeWithTag(SELECT).performClick()
        assertTrue(wholeIn(option("uk"), long), "the long name in the list")
        onNodeWithTag(option("uk")).performClick()
        waitForIdle()
    }

    /** A mark of an option's own has the room of an icon in the answer, before the label in the box and in the row. */
    @Test
    fun an_option_s_own_mark_counts_as_an_icon_and_leaves_the_longest_name_whole() = runComposeUiTest {
        var marked by mutableStateOf(false)
        setContent {
            TestTheme {
                PantrixSelect(
                    options = COUNTRIES.map { country ->
                        SelectOption(
                            value = country.value,
                            label = country.label,
                            leading = if (marked) ({ Box(Modifier.size(MARK)) }) else null,
                            tagKey = country.tagKey
                        )
                    },
                    selected = "tr",
                    onSelect = {},
                    modifier = Modifier.width(IntrinsicSize.Max),
                    tagKey = "country"
                )
            }
        }
        val unmarked = width(SELECT)
        marked = true
        waitForIdle()
        assertTrue(width(SELECT) >= unmarked + MARK, "${width(SELECT)} with a mark, $unmarked without")
        assertTrue(wholeIn(SELECT, "Türkiye"), "the longest name in the box")
        onNodeWithTag(SELECT).performClick()
        assertTrue(wholeIn(option("tr"), "Türkiye"), "the longest name in the list")
    }

    /**
     * A row of the list holds more beside a label than the box does: an option's icon before it and the tick of
     * the chosen row after it. With labels of a letter it is the row that says how wide the select is, at every
     * density.
     */
    @Test
    fun an_option_s_icon_and_the_chosen_row_s_tick_have_their_room_in_the_list() = runComposeUiTest {
        var density by mutableStateOf(PantrixDensity.Comfortable)
        val letters = listOf("a", "b", "c").map { letter ->
            SelectOption(value = letter, label = letter.uppercase(), icon = PantrixIcons.Folder, tagKey = letter)
        }
        setContent {
            TestTheme(density = density) {
                PantrixSelect(
                    options = letters,
                    selected = "b",
                    onSelect = {},
                    modifier = Modifier.width(IntrinsicSize.Max),
                    tagKey = "country"
                )
            }
        }
        PantrixDensity.entries.forEach { now ->
            density = now
            waitForIdle()
            onNodeWithTag(SELECT).performClick()
            letters.forEach { letter ->
                assertTrue(wholeIn(option(letter.value), letter.label), "${letter.label} at $now")
            }
            assertEquals(width(SELECT), width(LIST), "the list is as wide as the box at $now")
            onNodeWithTag(option("b")).performClick()
            waitForIdle()
        }
    }

    /**
     * It is no wider than its options need either. Where a row of the list is what needs the most, the chosen row's
     * label has its own width between the row's padding and its tick, to the pixel; where the box is, the choice has
     * its own width between the box's padding and the chevron.
     */
    @Test
    fun a_select_is_no_wider_than_its_options_need() = runComposeUiTest {
        var options by mutableStateOf(listOf(SelectOption(value = "a", label = "A", tagKey = "a")))
        var chosen by mutableStateOf("a")
        setContent {
            TestTheme {
                PantrixSelect(
                    options = options,
                    selected = chosen,
                    onSelect = {},
                    modifier = Modifier.width(IntrinsicSize.Max),
                    tagKey = "country"
                )
            }
        }
        // A letter: the row of the list, with its tick, needs more than the box does.
        options = listOf(SelectOption(value = "a", label = "A", tagKey = "a"))
        chosen = "a"
        waitForIdle()
        onNodeWithTag(SELECT).performClick()
        assertEquals(0, roomToSpare(option("a"), "A"), "beside the letter in its row of the list")
        onNodeWithTag(option("a")).performClick()
        waitForIdle()
        // A long name: the box writes it larger than a row of the list, and needs more than the row does.
        options = COUNTRIES + SelectOption(value = "uk", label = LONG_NAME, tagKey = "uk")
        chosen = "uk"
        waitForIdle()
        assertEquals(0, roomToSpare(SELECT, LONG_NAME), "beside the long name in the box")
    }

    /** A list of several has a box to tick before each label, and its select makes room for that. */
    @Test
    fun a_select_of_several_is_as_wide_as_its_longest_option_and_the_box_before_it_need() = runComposeUiTest {
        var chosen by mutableStateOf(setOf("a"))
        val letters = listOf("a", "b").map { SelectOption(value = it, label = it.uppercase(), tagKey = it) }
        setContent {
            TestTheme {
                PantrixMultiSelect(
                    options = letters,
                    selected = chosen,
                    onSelectionChange = { chosen = it },
                    modifier = Modifier.width(IntrinsicSize.Max),
                    tagKey = "letters"
                )
            }
        }
        val asWide = width(SEVERAL)
        assertTrue(asWide < 150.dp, "the select of two letters is $asWide wide")
        onNodeWithTag(SEVERAL).performClick()
        letters.forEach { letter ->
            val row = "$SEVERAL.MultiSelectOption_${letter.value}"
            assertTrue(wholeIn(row, letter.label), "${letter.label} in the list")
        }
        // Ticking another changes what the box says, and not how wide it is.
        onNodeWithTag("$SEVERAL.MultiSelectOption_b").performClick()
        waitForIdle()
        assertEquals(asWide, width(SEVERAL), "with two chosen")
        onNodeWithTag("$SEVERAL.MultiSelectOption_b").performClick()
        waitForIdle()
    }

    /** The words a select shows that are no option's have their room as well: its placeholder, and its label. */
    @Test
    fun the_placeholder_and_the_label_have_their_room() = runComposeUiTest {
        var label by mutableStateOf<String?>(null)
        setContent {
            TestTheme {
                PantrixSelect(
                    options = listOf(SelectOption(value = "a", label = "A", tagKey = "a")),
                    selected = null,
                    onSelect = {},
                    modifier = Modifier.width(IntrinsicSize.Max),
                    label = label,
                    placeholder = "Choose a letter",
                    tagKey = "country"
                )
            }
        }
        val byThePlaceholder = width(SELECT)
        assertTrue(wholeIn(SELECT, "Choose a letter"), "the placeholder in the box")
        label = "The letter the name of the folder starts with"
        waitForIdle()
        assertTrue(width(SELECT) > byThePlaceholder, "the select under a long label is ${width(SELECT)} wide")
        assertTrue(wholeIn(SELECT, "The letter the name of the folder starts with"), "the label over the box")
    }

    /** A place that is as wide as what it holds asks the select, and is as wide as the select's options need. */
    @Test
    fun a_place_that_is_as_wide_as_what_it_holds_is_as_wide_as_the_select_s_options_need() = runComposeUiTest {
        var chosen by mutableStateOf<String?>("td")
        setContent {
            TestTheme {
                Column(modifier = Modifier.testTag(PLACE).width(IntrinsicSize.Max)) {
                    PantrixSelect(options = COUNTRIES, selected = chosen, onSelect = {}, tagKey = "country")
                }
            }
        }
        val asWide = width(PLACE)
        assertTrue(asWide < 150.dp, "the place is $asWide wide")
        assertEquals(asWide, width(SELECT))
        chosen = "tr"
        waitForIdle()
        assertEquals(asWide to asWide, width(PLACE) to width(SELECT))
    }

    private fun ComposeUiTest.width(tag: String): Dp = onNodeWithTag(tag).getBoundsInRoot().width

    /** How many pixels more than it asks for [text] has inside the node tagged [tag]: none where it just fits. */
    private fun ComposeUiTest.roomToSpare(
        tag: String,
        text: String
    ): Int {
        val layout = onNode(hasText(text) and hasAnyAncestor(hasTestTag(tag)), useUnmergedTree = true).textLayout()
        return layout.size.width - ceil(layout.multiParagraph.maxIntrinsicWidth).toInt()
    }

    /** Whether [text] is drawn whole inside the node tagged [tag]: on its one line, in no less room than it asks. */
    private fun ComposeUiTest.wholeIn(
        tag: String,
        text: String
    ): Boolean {
        val layout = onNode(hasText(text) and hasAnyAncestor(hasTestTag(tag)), useUnmergedTree = true).textLayout()
        val hasItsRoom = layout.multiParagraph.maxIntrinsicWidth <= layout.size.width
        return hasItsRoom && layout.lineCount == 1 && !layout.isLineEllipsized(0)
    }

    private companion object {
        const val SELECT = "Select_country"
        const val LIST = "SelectList_country"
        const val SEVERAL = "MultiSelect_letters"
        const val PLACE = "place"
        const val LONG_NAME = "The United Kingdom of Great Britain and Northern Ireland"

        /** An option's own mark, no wider than an icon of the list. */
        val MARK = 16.dp

        val COUNTRIES = listOf(
            SelectOption(value = "pe", label = "Peru", tagKey = "pe"),
            SelectOption(value = "tr", label = "Türkiye", tagKey = "tr"),
            SelectOption(value = "td", label = "Chad", tagKey = "td")
        )

        fun option(key: String): String = "$SELECT.SelectOption_$key"
    }
}
